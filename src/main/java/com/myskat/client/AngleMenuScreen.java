package com.myskat.client;

import com.myskat.AngleRecord;
import com.myskat.AngleStorage;
import com.myskat.CameraController;
import com.myskat.ModSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Компактный список углов: строка = название + кнопка наводки, поля правки раскрываются по клику.
 */
public class AngleMenuScreen extends Screen {

    private static final int PANEL_WIDTH = 420;
    private static final int PANEL_MARGIN_TOP = 30;
    private static final int PANEL_MARGIN_BOTTOM = 30;
    private static final int HEADER_HEIGHT = 30;
    private static final int FOOTER_HEIGHT = 34;
    private static final int ROW_HEIGHT = 26;
    private static final int EXPANDED_EXTRA = 78;
    private static final int LIST_PADDING = 6;
    private static final int MIN_PANEL_HEIGHT = 130;

    private static final int PANEL_BG = 0xF0121212;
    private static final int PANEL_BORDER = 0xFF000000;
    private static final int HEADER_BG = 0xFF1B1B1B;
    private static final int FOOTER_BG = 0xFF1B1B1B;
    private static final int ROW_BG = 0xFF1E1E1E;
    private static final int ROW_BG_ALT = 0xFF232323;
    private static final int ROW_BG_EXPANDED = 0xFF232823;
    private static final int ROW_HOVER = 0xFF2E2E2E;
    private static final int ROW_DRAGGING = 0xFF354035;
    private static final int TEXT = 0xFFFFFFFF;
    private static final int TEXT_DIM = 0xFF9A9A9A;
    private static final int TEXT_LABEL = 0xFFB8B8B8;
    private static final int ACCENT = 0xFF2E7D32;
    private static final int ACCENT_HOVER = 0xFF3D9142;
    private static final int DANGER = 0xFF7A2020;
    private static final int DANGER_HOVER = 0xFF9A2A2A;
    private static final int CHROME_BG = 0xFF2A2A2A;
    private static final int CHROME_HOVER = 0xFF3C3C3C;
    private static final int SCROLL_TRACK = 0xFF2A2A2A;
    private static final int SCROLL_THUMB = 0xFF5A5A5A;

    private static final int SETTINGS_BUTTON_WIDTH = 70;
    private static final int SETTINGS_BUTTON_HEIGHT = 20;
    private static final int ADD_BUTTON_WIDTH = 120;
    private static final int ADD_BUTTON_HEIGHT = 20;

    private final Map<String, EditBox> editBoxes = new LinkedHashMap<>();
    private final Map<String, String> rawText = new LinkedHashMap<>();

    private int scrollOffset = 0;
    private int expandedIndex = -1;
    private int draggingIndex = -1;
    private String focusedKey = null;

    public AngleMenuScreen() {
        super(Component.translatable("angleset.menu.title"));
    }

    // ------------------------------------------------------------------ геометрия

    private int panelX() {
        return (this.width - PANEL_WIDTH) / 2;
    }

    private int panelY() {
        return PANEL_MARGIN_TOP;
    }

    /** Панель занимает столько места, сколько нужно содержимому, но не больше экрана. */
    private int panelHeight() {
        int content = HEADER_HEIGHT + LIST_PADDING * 2 + contentHeight() + FOOTER_HEIGHT;
        int available = Math.max(MIN_PANEL_HEIGHT, this.height - PANEL_MARGIN_TOP - PANEL_MARGIN_BOTTOM);
        return Math.max(MIN_PANEL_HEIGHT, Math.min(content, available));
    }

    private int listTop() {
        return panelY() + HEADER_HEIGHT;
    }

    private int listBottom() {
        return panelY() + panelHeight() - FOOTER_HEIGHT;
    }

    private int listHeight() {
        return listBottom() - listTop();
    }

    private int rowHeight(int index) {
        return ROW_HEIGHT + (expandedIndex == index ? EXPANDED_EXTRA : 0);
    }

    private int contentHeight() {
        int total = 0;
        for (int i = 0; i < AngleStorage.size(); i++) {
            total += rowHeight(i);
        }
        return total;
    }

    private int rowTopInContent(int index) {
        int top = 0;
        for (int i = 0; i < index; i++) {
            top += rowHeight(i);
        }
        return top;
    }

    private int rowScreenY(int index) {
        return listTop() + rowTopInContent(index) - scrollOffset;
    }

    private int maxScroll() {
        return Math.max(0, contentHeight() - listHeight());
    }

    private int indexAtScreenY(double mouseY) {
        int contentY = (int) mouseY - listTop() + scrollOffset;
        int running = 0;
        for (int i = 0; i < AngleStorage.size(); i++) {
            int h = rowHeight(i);
            if (contentY >= running && contentY < running + h) {
                return i;
            }
            running += h;
        }
        return AngleStorage.size() - 1;
    }

    private int settingsButtonX() {
        return panelX() + PANEL_WIDTH - SETTINGS_BUTTON_WIDTH - 8;
    }

    private int settingsButtonY() {
        return panelY() + (HEADER_HEIGHT - SETTINGS_BUTTON_HEIGHT) / 2;
    }

    private int addButtonX() {
        return panelX() + PANEL_WIDTH / 2 - ADD_BUTTON_WIDTH / 2;
    }

    private int addButtonY() {
        return listBottom() + (FOOTER_HEIGHT - ADD_BUTTON_HEIGHT) / 2;
    }

    private static boolean hit(double mouseX, double mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }

    private boolean inListArea(double mouseX, double mouseY) {
        return mouseX >= panelX() && mouseX <= panelX() + PANEL_WIDTH
                && mouseY >= listTop() && mouseY < listBottom();
    }

    // ------------------------------------------------------------------ инициализация

    @Override
    protected void init() {
        rebuild();
    }

    /** Пересоздаёт виджеты списка. Шапка и подвал рисуются вручную, чтобы их не обрезало. */
    public void rebuild() {
        focusedKey = null;
        for (Map.Entry<String, EditBox> entry : editBoxes.entrySet()) {
            if (entry.getValue().isFocused()) {
                focusedKey = entry.getKey();
                break;
            }
        }

        clearWidgets();
        editBoxes.clear();

        if (expandedIndex >= AngleStorage.size()) {
            expandedIndex = -1;
        }
        scrollOffset = Math.max(0, Math.min(scrollOffset, maxScroll()));

        int left = panelX();
        int right = left + PANEL_WIDTH;

        for (int i = 0; i < AngleStorage.size(); i++) {
            int rowY = rowScreenY(i);
            int height = rowHeight(i);
            if (rowY + height < listTop() || rowY > listBottom()) {
                continue;
            }

            final int index = i;
            AngleRecord record = AngleStorage.get(i);

            addRenderableWidget(new FlatButton(right - 96, rowY + 3, 88, 20,
                    Component.translatable("angleset.button.aim"), event -> aim(index))
                    .colors(ACCENT, ACCENT_HOVER, TEXT));

            if (expandedIndex == i) {
                buildExpandedWidgets(index, record, rowY, left);
            }
        }

        if (focusedKey != null && editBoxes.containsKey(focusedKey)) {
            editBoxes.get(focusedKey).setFocused(true);
        }
    }

    private void buildExpandedWidgets(int index, AngleRecord record, int rowY, int left) {
        int expY = rowY + ROW_HEIGHT + 4;

        EditBox nameBox = createEditBox("name:" + index, left + 80, expY, 140, 18,
                record.getName(), record::setName);
        nameBox.setMaxLength(64);

        addRenderableWidget(new FlatButton(left + 226, expY, 118, 18,
                Component.translatable("angleset.button.takeCurrent"), event -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null) {
                record.setPitch(mc.player.getXRot());
                record.setYaw(CameraController.normalizeAngle(mc.player.getYRot()));
                clearRawText();
                AngleStorage.save();
                rebuild();
            }
        }).colors(0xFF333A44, 0xFF445060, 0xFFDDDDDD));

        int line2 = expY + 24;

        createEditBox("yaw:" + index, left + 40, line2, 58, 18,
                formatFloat(record.getYaw()), value -> parseFloat(value, record::setYaw));
        createEditBox("pitch:" + index, left + 142, line2, 58, 18,
                formatFloat(record.getPitch()), value -> parseFloat(value, record::setPitch));

        String durationFallback = record.hasCustomDuration()
                ? String.valueOf(record.getAimDurationMs()) : "";
        createEditBox("duration:" + index, left + 252, line2, 58, 18, durationFallback, value -> {
            String trimmed = value.trim();
            if (trimmed.isEmpty()) {
                record.setAimDurationMs(AngleRecord.USE_GLOBAL_DURATION);
            } else {
                parseInt(trimmed, record::setAimDurationMs);
            }
        });

        int line3 = expY + 48;
        addRenderableWidget(new FlatButton(left + 10, line3, 100, 18,
                Component.translatable("angleset.button.delete"), event -> {
            AngleStorage.removeRecord(index);
            expandedIndex = -1;
            clearRawText();
            rebuild();
        }).colors(DANGER, DANGER_HOVER, TEXT));
    }

    private EditBox createEditBox(String key, int x, int y, int width, int height,
                                  String value, java.util.function.Consumer<String> onChanged) {
        EditBox box = new EditBox(this.font, x, y, width, height, Component.empty());
        // сохраняем недописанный текст, чтобы перестроение не сбрасывало ввод
        box.setValue(rawText.getOrDefault(key, value));
        // responder подключается после setValue, чтобы первичное заполнение не дёргало запись
        box.setResponder(newValue -> {
            rawText.put(key, newValue);
            onChanged.accept(newValue);
        });
        box.setMaxLength(32);
        editBoxes.put(key, box);
        addRenderableWidget(box);
        return box;
    }

    private void clearRawText() {
        rawText.clear();
    }

    private static String formatFloat(float value) {
        if (value == Math.round(value)) {
            return String.valueOf((int) value);
        }
        return String.format(Locale.ROOT, "%.1f", value);
    }

    private static void parseFloat(String value, java.util.function.Consumer<Float> setter) {
        try {
            setter.accept(Float.parseFloat(value.trim()));
        } catch (NumberFormatException ignored) {
            // промежуточный ввод — оставляем как есть
        }
    }

    private static void parseInt(String value, java.util.function.IntConsumer setter) {
        try {
            setter.accept(Integer.parseInt(value.trim()));
        } catch (NumberFormatException ignored) {
            // промежуточный ввод — оставляем как есть
        }
    }

    // ------------------------------------------------------------------ действия

    private void aim(int index) {
        AngleRecord record = AngleStorage.get(index);
        if (record == null) {
            return;
        }
        AngleStorage.save();
        ModSettings.save();
        CameraController.startAiming(record);
        Minecraft.getInstance().gui.setScreen(null);
    }

    private void openSettings() {
        AngleStorage.save();
        Minecraft.getInstance().gui.setScreen(new ModSettingsScreen(this, this::rebuild));
    }

    private void addRecord() {
        AngleStorage.addRecord(new AngleRecord("New", 0.0f, 0.0f));
        expandedIndex = AngleStorage.size() - 1;
        clearRawText();
        rebuild();
    }

    // ------------------------------------------------------------------ отрисовка

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, this.width, this.height, 0xA0000000);

        int left = panelX();
        int top = panelY();
        int right = left + PANEL_WIDTH;
        int bottom = top + panelHeight();

        graphics.fill(left, top, right, bottom, PANEL_BG);
        drawBorder(graphics, left, top, right, bottom, PANEL_BORDER);

        graphics.fill(left + 1, top + 1, right - 1, top + HEADER_HEIGHT, HEADER_BG);
        graphics.text(this.font, this.title.getString(), left + 12,
                top + (HEADER_HEIGHT - this.font.lineHeight) / 2 + 1, TEXT);

        graphics.fill(left + 1, listBottom(), right - 1, bottom - 1, FOOTER_BG);
        graphics.fill(left, listBottom(), right, listBottom() + 1, PANEL_BORDER);

        // Список и его виджеты обрезаются по области списка, чтобы не вылезать на шапку и подвал.
        graphics.enableScissor(left + 1, listTop(), right - 1, listBottom());
        drawRows(graphics, mouseX, mouseY);
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.disableScissor();

        drawScrollbar(graphics, left, right);

        // Кнопки шапки и подвала рисуются поверх, вне обрезки.
        drawChromeButton(graphics, settingsButtonX(), settingsButtonY(),
                SETTINGS_BUTTON_WIDTH, SETTINGS_BUTTON_HEIGHT,
                Component.translatable("angleset.button.settings").getString(),
                mouseX, mouseY, 0xFFDDDDDD);
        drawChromeButton(graphics, addButtonX(), addButtonY(),
                ADD_BUTTON_WIDTH, ADD_BUTTON_HEIGHT,
                Component.translatable("angleset.button.add").getString(),
                mouseX, mouseY, TEXT);
    }

    private void drawRows(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        int left = panelX();
        int right = left + PANEL_WIDTH;

        if (AngleStorage.size() == 0) {
            String hint = Component.translatable("angleset.menu.empty").getString();
            graphics.text(this.font, hint, left + (PANEL_WIDTH - this.font.width(hint)) / 2,
                    listTop() + listHeight() / 2 - 4, TEXT_DIM);
            return;
        }

        for (int i = 0; i < AngleStorage.size(); i++) {
            AngleRecord record = AngleStorage.get(i);
            int rowY = rowScreenY(i);
            int height = rowHeight(i);
            if (rowY + height < listTop() || rowY > listBottom()) {
                continue;
            }

            boolean expanded = expandedIndex == i;
            boolean dragging = draggingIndex == i;
            boolean hovered = mouseX >= left && mouseX <= right
                    && mouseY >= rowY && mouseY < rowY + ROW_HEIGHT;

            int background;
            if (dragging) {
                background = ROW_DRAGGING;
            } else if (expanded) {
                background = ROW_BG_EXPANDED;
            } else if (hovered) {
                background = ROW_HOVER;
            } else {
                background = (i % 2 == 0) ? ROW_BG : ROW_BG_ALT;
            }

            graphics.fill(left + 1, rowY, right - 1, rowY + height, background);
            graphics.fill(left + 1, rowY + height - 1, right - 1, rowY + height, 0xFF141414);

            drawDragHandle(graphics, left + 10, rowY);
            drawExpandArrow(graphics, left + 28, rowY + ROW_HEIGHT / 2, expanded);

            String name = record.getName().isEmpty()
                    ? Component.translatable("angleset.field.unnamed").getString()
                    : record.getName();
            graphics.text(this.font, name, left + 44, rowY + (ROW_HEIGHT - this.font.lineHeight) / 2 + 1, TEXT);

            String summary = String.format(Locale.ROOT, "%s / %s",
                    formatFloat(record.getYaw()), formatFloat(record.getPitch()));
            int summaryX = left + 44 + this.font.width(name) + 10;
            int aimButtonX = left + PANEL_WIDTH - 96;
            if (summaryX + this.font.width(summary) < aimButtonX - 8) {
                graphics.text(this.font, summary, summaryX,
                        rowY + (ROW_HEIGHT - this.font.lineHeight) / 2 + 1, TEXT_DIM);
            }

            if (expanded) {
                drawExpandedLabels(graphics, left, rowY);
            }
        }
    }

    private void drawExpandedLabels(GuiGraphicsExtractor graphics, int left, int rowY) {
        int expY = rowY + ROW_HEIGHT + 4;
        int line2 = expY + 24;

        graphics.text(this.font, Component.translatable("angleset.field.name").getString(),
                left + 10, expY + 5, TEXT_LABEL);
        graphics.text(this.font, Component.translatable("angleset.field.yaw").getString(),
                left + 10, line2 + 5, TEXT_LABEL);
        graphics.text(this.font, Component.translatable("angleset.field.pitch").getString(),
                left + 104, line2 + 5, TEXT_LABEL);
        graphics.text(this.font, Component.translatable("angleset.field.duration").getString(),
                left + 206, line2 + 5, TEXT_LABEL);

        String globalHint = Component.translatable("angleset.field.durationHint",
                ModSettings.get().aimDurationMs).getString();
        graphics.text(this.font, globalHint, left + 316, line2 + 5, TEXT_DIM);
    }

    private void drawDragHandle(GuiGraphicsExtractor graphics, int x, int rowY) {
        int y = rowY + ROW_HEIGHT / 2 - 3;
        for (int k = 0; k < 3; k++) {
            graphics.fill(x, y + k * 3, x + 9, y + k * 3 + 1, TEXT_DIM);
        }
    }

    private void drawExpandArrow(GuiGraphicsExtractor graphics, int x, int centerY, boolean expanded) {
        if (expanded) {
            for (int k = 0; k < 4; k++) {
                graphics.fill(x + k, centerY - 2 + k, x + 9 - k, centerY - 1 + k, TEXT_LABEL);
            }
        } else {
            for (int k = 0; k < 4; k++) {
                graphics.fill(x + k, centerY - 4 + k, x + 1 + k, centerY + 5 - k, TEXT_LABEL);
            }
        }
    }

    private void drawScrollbar(GuiGraphicsExtractor graphics, int left, int right) {
        int max = maxScroll();
        if (max <= 0) {
            return;
        }
        int trackX = right - 7;
        int trackTop = listTop() + 2;
        int trackHeight = listHeight() - 4;
        graphics.fill(trackX, trackTop, trackX + 4, trackTop + trackHeight, SCROLL_TRACK);

        float ratio = (float) listHeight() / contentHeight();
        int thumbHeight = Math.max(16, (int) (trackHeight * ratio));
        int thumbY = trackTop + (int) ((trackHeight - thumbHeight) * ((float) scrollOffset / max));
        graphics.fill(trackX, thumbY, trackX + 4, thumbY + thumbHeight, SCROLL_THUMB);
    }

    private void drawChromeButton(GuiGraphicsExtractor graphics, int x, int y, int width, int height,
                                  String label, int mouseX, int mouseY, int textColor) {
        boolean hovered = hit(mouseX, mouseY, x, y, width, height);
        graphics.fill(x, y, x + width, y + height, hovered ? CHROME_HOVER : CHROME_BG);
        drawBorder(graphics, x, y, x + width, y + height, PANEL_BORDER);
        graphics.text(this.font, label, x + (width - this.font.width(label)) / 2,
                y + (height - this.font.lineHeight) / 2 + 1, textColor);
    }

    private static void drawBorder(GuiGraphicsExtractor graphics, int left, int top, int right, int bottom, int color) {
        graphics.fill(left, top, right, top + 1, color);
        graphics.fill(left, bottom - 1, right, bottom, color);
        graphics.fill(left, top, left + 1, bottom, color);
        graphics.fill(right - 1, top, right, bottom, color);
    }

    // ------------------------------------------------------------------ ввод

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0) {
            return false;
        }

        double mouseX = event.x();
        double mouseY = event.y();

        // Кнопки шапки и подвала обрабатываются первыми: они лежат вне области списка.
        if (hit(mouseX, mouseY, settingsButtonX(), settingsButtonY(),
                SETTINGS_BUTTON_WIDTH, SETTINGS_BUTTON_HEIGHT)) {
            clearFocus();
            openSettings();
            return true;
        }
        if (hit(mouseX, mouseY, addButtonX(), addButtonY(), ADD_BUTTON_WIDTH, ADD_BUTTON_HEIGHT)) {
            clearFocus();
            addRecord();
            return true;
        }

        // Виджеты списка получают клик только внутри области списка, иначе обрезанная
        // кнопка перехватывала бы нажатия по шапке и подвалу.
        if (!inListArea(mouseX, mouseY)) {
            return false;
        }

        if (super.mouseClicked(event, doubleClick)) {
            return true;
        }

        int left = panelX();

        for (int i = 0; i < AngleStorage.size(); i++) {
            int rowY = rowScreenY(i);
            if (mouseY < rowY || mouseY >= rowY + ROW_HEIGHT) {
                continue;
            }
            if (mouseX >= left + 6 && mouseX <= left + 22) {
                draggingIndex = i;
                return true;
            }
            if (mouseX >= left + 24 && mouseX <= left + PANEL_WIDTH - 100) {
                expandedIndex = (expandedIndex == i) ? -1 : i;
                clearRawText();
                rebuild();
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (draggingIndex >= 0) {
            int target = indexAtScreenY(event.y());
            if (target != draggingIndex && target >= 0) {
                AngleStorage.moveRecord(draggingIndex, target);
                draggingIndex = target;
                clearRawText();
                rebuild();
            }
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (draggingIndex >= 0) {
            draggingIndex = -1;
            AngleStorage.save();
            rebuild();
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int max = maxScroll();
        if (max <= 0) {
            return false;
        }
        scrollOffset = Math.max(0, Math.min(max, scrollOffset - (int) (verticalAmount * 24)));
        rebuild();
        return true;
    }

    @Override
    public void removed() {
        AngleStorage.save();
        ModSettings.save();
        super.removed();
    }
}
