package com.myskat.client;

import com.myskat.ModSettings;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Locale;

/**
 * Глобальные настройки мода.
 */
public class ModSettingsScreen extends Screen {

    private static final int PANEL_WIDTH = 400;
    private static final int ROW_HEIGHT = 24;
    private static final int HEADER_HEIGHT = 30;
    private static final int FOOTER_HEIGHT = 34;

    private static final int PANEL_BG = 0xF0121212;
    private static final int PANEL_BORDER = 0xFF000000;
    private static final int HEADER_BG = 0xFF1B1B1B;
    private static final int FOOTER_BG = 0xFF1B1B1B;
    private static final int ROW_BG = 0xFF1E1E1E;
    private static final int ROW_BG_ALT = 0xFF232323;
    private static final int TEXT = 0xFFFFFFFF;
    private static final int TEXT_LABEL = 0xFFB8B8B8;

    private final Screen parent;
    private final Runnable onClosed;

    public ModSettingsScreen(Screen parent, Runnable onClosed) {
        super(Component.translatable("angleset.settings.title"));
        this.parent = parent;
        this.onClosed = onClosed;
    }

    private int panelX() {
        return (this.width - PANEL_WIDTH) / 2;
    }

    private int rowsTop() {
        return panelY() + HEADER_HEIGHT + 6;
    }

    private int panelY() {
        int contentHeight = HEADER_HEIGHT + 6 + rowCount() * ROW_HEIGHT + 6 + FOOTER_HEIGHT;
        return Math.max(12, (this.height - contentHeight) / 2);
    }

    private int panelHeight() {
        return HEADER_HEIGHT + 6 + rowCount() * ROW_HEIGHT + 6 + FOOTER_HEIGHT;
    }

    private static int rowCount() {
        return 11;
    }

    @Override
    protected void init() {
        rebuild();
    }

    private void rebuild() {
        clearWidgets();

        ModSettings settings = ModSettings.get();
        int left = panelX();
        int right = left + PANEL_WIDTH;
        int controlX = right - 110;
        int y = rowsTop();

        // 1. Длительность наводки
        addNumberRow(left, y, controlX, Component.translatable("angleset.settings.aimDuration").getString(),
                settings.aimDurationMs, value -> settings.aimDurationMs = value);
        y += ROW_HEIGHT;

        // 2. Пауза
        addNumberRow(left, y, controlX, Component.translatable("angleset.settings.delay").getString(),
                settings.delayMs, value -> settings.delayMs = value);
        y += ROW_HEIGHT;

        // 3. Плавное наведение
        addToggleRow(left, y, controlX, Component.translatable("angleset.settings.smooth").getString(),
                () -> settings.smoothAiming, value -> settings.smoothAiming = value);
        y += ROW_HEIGHT;

        // 4. Смотреть вверх
        addToggleRow(left, y, controlX, Component.translatable("angleset.settings.lookUp").getString(),
                () -> settings.lookUpEnabled, value -> settings.lookUpEnabled = value);
        y += ROW_HEIGHT;

        // 5. Угол взгляда вверх
        addFloatRow(left, y, controlX, Component.translatable("angleset.settings.lookUpPitch").getString(),
                settings.lookUpPitch, value -> settings.lookUpPitch = value);
        y += ROW_HEIGHT;

        // 6. Показывать отсчёт
        addToggleRow(left, y, controlX, Component.translatable("angleset.settings.showCountdown").getString(),
                () -> settings.showCountdown, value -> settings.showCountdown = value);
        y += ROW_HEIGHT;

        // 7. Смещение X
        addNumberRow(left, y, controlX, Component.translatable("angleset.settings.countdownX").getString(),
                settings.countdownOffsetX, value -> settings.countdownOffsetX = value);
        y += ROW_HEIGHT;

        // 8. Смещение Y
        addNumberRow(left, y, controlX, Component.translatable("angleset.settings.countdownY").getString(),
                settings.countdownOffsetY, value -> settings.countdownOffsetY = value);
        y += ROW_HEIGHT;

        // 9. Хоткеи
        addToggleRow(left, y, controlX, Component.translatable("angleset.settings.hotkeys").getString(),
                () -> settings.hotkeysEnabled, value -> settings.hotkeysEnabled = value);
        y += ROW_HEIGHT;

        // 10. Модификатор хоткеев
        addCycleRow(left, y, controlX, Component.translatable("angleset.settings.hotkeyModifier").getString(),
                () -> settings.hotkeyModifier.getLabel(),
                () -> {
                    settings.hotkeyModifier = settings.hotkeyModifier.next();
                    rebuild();
                });
        y += ROW_HEIGHT;

        // 11. Отмена при движении мыши
        addToggleRow(left, y, controlX, Component.translatable("angleset.settings.cancelOnMouse").getString(),
                () -> settings.cancelOnMouseMove, value -> settings.cancelOnMouseMove = value);

        // подвал: сброс и готово
        int footerY = panelY() + panelHeight() - FOOTER_HEIGHT + 7;
        addRenderableWidget(new FlatButton(left + 12, footerY, 110, 20,
                Component.translatable("angleset.settings.reset"), event -> {
            resetToDefaults();
            rebuild();
        }).colors(0xFF5A2020, 0xFF7A2A2A, TEXT));

        addRenderableWidget(new FlatButton(right - 122, footerY, 110, 20,
                Component.translatable("angleset.button.done"), event -> this.onClose())
                .colors(0xFF2E7D32, 0xFF3D9142, TEXT));
    }

    private void addNumberRow(int left, int y, int controlX, String label, int value, java.util.function.IntConsumer setter) {
        EditBox box = new EditBox(this.font, controlX, y + 2, 100, 18, Component.empty());
        box.setValue(String.valueOf(value));
        box.setResponder(text -> {
            try {
                setter.accept(Integer.parseInt(text.trim()));
            } catch (NumberFormatException ignored) {
                // промежуточный ввод
            }
        });
        box.setMaxLength(7);
        addRenderableWidget(box);
    }

    private void addFloatRow(int left, int y, int controlX, String label, float value, java.util.function.Consumer<Float> setter) {
        EditBox box = new EditBox(this.font, controlX, y + 2, 100, 18, Component.empty());
        box.setValue(String.format(Locale.ROOT, "%.1f", value));
        box.setResponder(text -> {
            try {
                setter.accept(Float.parseFloat(text.trim()));
            } catch (NumberFormatException ignored) {
                // промежуточный ввод
            }
        });
        box.setMaxLength(7);
        addRenderableWidget(box);
    }

    private void addToggleRow(int left, int y, int controlX, String label,
                              java.util.function.BooleanSupplier getter,
                              java.util.function.Consumer<Boolean> setter) {
        FlatButton button = new FlatButton(controlX, y + 2, 100, 18, toggleLabel(getter.getAsBoolean()), event -> {
            setter.accept(!getter.getAsBoolean());
            ModSettings.save();
            rebuild();
        });
        button.colors(0xFF2A2A2A, 0xFF3C3C3C, TEXT);
        addRenderableWidget(button);
    }

    private void addCycleRow(int left, int y, int controlX, String label,
                             java.util.function.Supplier<String> getter, Runnable onPress) {
        addRenderableWidget(new FlatButton(controlX, y + 2, 100, 18, Component.literal(getter.get()), event -> onPress.run())
                .colors(0xFF333A44, 0xFF445060, TEXT));
    }

    private static Component toggleLabel(boolean value) {
        return Component.translatable(value ? "angleset.value.on" : "angleset.value.off");
    }

    private void resetToDefaults() {
        ModSettings settings = ModSettings.get();
        ModSettings defaults = new ModSettings();
        settings.aimDurationMs = defaults.aimDurationMs;
        settings.delayMs = defaults.delayMs;
        settings.smoothAiming = defaults.smoothAiming;
        settings.lookUpEnabled = defaults.lookUpEnabled;
        settings.lookUpPitch = defaults.lookUpPitch;
        settings.showCountdown = defaults.showCountdown;
        settings.countdownOffsetX = defaults.countdownOffsetX;
        settings.countdownOffsetY = defaults.countdownOffsetY;
        settings.hotkeysEnabled = defaults.hotkeysEnabled;
        settings.hotkeyModifier = defaults.hotkeyModifier;
        settings.cancelOnMouseMove = defaults.cancelOnMouseMove;
        ModSettings.save();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, this.width, this.height, 0xA0000000);

        int left = panelX();
        int top = panelY();
        int right = left + PANEL_WIDTH;
        int bottom = top + panelHeight();

        graphics.fill(left, top, right, bottom, PANEL_BG);
        graphics.fill(left, top, right, top + 1, PANEL_BORDER);
        graphics.fill(left, bottom - 1, right, bottom, PANEL_BORDER);
        graphics.fill(left, top, left + 1, bottom, PANEL_BORDER);
        graphics.fill(right - 1, top, right, bottom, PANEL_BORDER);

        graphics.fill(left + 1, top + 1, right - 1, top + HEADER_HEIGHT, HEADER_BG);
        graphics.text(this.font, this.title.getString(), left + 12,
                top + (HEADER_HEIGHT - this.font.lineHeight) / 2 + 1, TEXT);

        int footerTop = bottom - FOOTER_HEIGHT;
        graphics.fill(left + 1, footerTop, right - 1, bottom - 1, FOOTER_BG);
        graphics.fill(left, footerTop, right, footerTop + 1, PANEL_BORDER);

        // фон строк и подписи
        int y = rowsTop();
        String[] labels = {
                Component.translatable("angleset.settings.aimDuration").getString(),
                Component.translatable("angleset.settings.delay").getString(),
                Component.translatable("angleset.settings.smooth").getString(),
                Component.translatable("angleset.settings.lookUp").getString(),
                Component.translatable("angleset.settings.lookUpPitch").getString(),
                Component.translatable("angleset.settings.showCountdown").getString(),
                Component.translatable("angleset.settings.countdownX").getString(),
                Component.translatable("angleset.settings.countdownY").getString(),
                Component.translatable("angleset.settings.hotkeys").getString(),
                Component.translatable("angleset.settings.hotkeyModifier").getString(),
                Component.translatable("angleset.settings.cancelOnMouse").getString()
        };

        for (int i = 0; i < labels.length; i++) {
            int rowY = y + i * ROW_HEIGHT;
            graphics.fill(left + 1, rowY, right - 1, rowY + ROW_HEIGHT, (i % 2 == 0) ? ROW_BG : ROW_BG_ALT);
            graphics.text(this.font, labels[i], left + 12, rowY + (ROW_HEIGHT - this.font.lineHeight) / 2 + 1, TEXT_LABEL);
        }

        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() {
        ModSettings.save();
        if (onClosed != null) {
            onClosed.run();
        }
        if (this.minecraft != null) {
            this.minecraft.gui.setScreen(parent);
        }
    }
}
