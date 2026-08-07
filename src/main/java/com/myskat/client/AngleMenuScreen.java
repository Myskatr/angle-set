package com.myskat.client;

import com.myskat.AngleRecord;
import com.myskat.AngleStorage;
import com.myskat.CameraController;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class AngleMenuScreen extends Screen {
    private static final int BG_COLOR = 0x80000000;
    private static final int RECORD_HEIGHT = 60;
    private static final int RECORD_WIDTH = 350; // увеличено с 300 до 350
    private static final int START_Y = 50;

    private int scrollOffset = 0;

    public AngleMenuScreen() {
        super(Component.literal("Angle Set Menu"));
    }

    @Override
    protected void init() {
        super.init();
        rebuildWidgets();
    }

    protected void rebuildWidgets() {
        this.clearWidgets();

        int y = START_Y - scrollOffset;
        int centerX = this.width / 2;
        int left = centerX - RECORD_WIDTH / 2; // левая граница записи

        for (int i = 0; i < AngleStorage.getRecords().size(); i++) {
            final int index = i;
            AngleRecord record = AngleStorage.getRecords().get(i);

            int recordY = y;

            // Поле имени (ширина 100)
            EditBox nameBox = new EditBox(this.font, left + 10, recordY + 5, 100, 20, Component.literal("Name"));
            nameBox.setValue(record.getName());
            nameBox.setResponder(newValue -> {
                record.setName(newValue);
                AngleStorage.updateRecord(index, record);
            });
            this.addRenderableWidget(nameBox);

            // Поле Yaw (горизонталь) – первое, ширина 50
            EditBox yawBox = new EditBox(this.font, left + 120, recordY + 5, 50, 20, Component.literal("Yaw"));
            yawBox.setValue(String.valueOf(record.getYaw()));
            yawBox.setResponder(newValue -> {
                try {
                    record.setYaw(Float.parseFloat(newValue));
                    AngleStorage.updateRecord(index, record);
                } catch (NumberFormatException e) {
                    // ignore
                }
            });
            this.addRenderableWidget(yawBox);

            // Поле Pitch (вертикаль) – второе, ширина 50
            EditBox pitchBox = new EditBox(this.font, left + 180, recordY + 5, 50, 20, Component.literal("Pitch"));
            pitchBox.setValue(String.valueOf(record.getPitch()));
            pitchBox.setResponder(newValue -> {
                try {
                    record.setPitch(Float.parseFloat(newValue));
                    AngleStorage.updateRecord(index, record);
                } catch (NumberFormatException e) {
                    // ignore
                }
            });
            this.addRenderableWidget(pitchBox);

            // Кнопка "Навестись" – увеличена до 80 пикселей
            Button aimButton = Button.builder(Component.literal("Навестись"), button -> {
                CameraController.startAiming(record.getPitch(), record.getYaw());
                Minecraft.getInstance().gui.setScreen(null);
            }).bounds(left + 240, recordY + 5, 80, 20).build();
            this.addRenderableWidget(aimButton);

            // Кнопка удаления – сдвинута вправо, ширина 20
            Button deleteButton = Button.builder(Component.literal("X"), button -> {
                AngleStorage.removeRecord(index);
                rebuildWidgets();
            }).bounds(left + RECORD_WIDTH - 30, recordY + 5, 20, 20).build(); // отступ 30 от правого края
            this.addRenderableWidget(deleteButton);

            y += RECORD_HEIGHT;
        }

        Button addButton = Button.builder(Component.literal("Добавить запись"), button -> {
            AngleStorage.addRecord(new AngleRecord("New", 0, 0));
            rebuildWidgets();
        }).bounds(centerX - 50, y + 10, 100, 20).build();
        this.addRenderableWidget(addButton);
    }

    public void render(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(guiGraphics, mouseX, mouseY, partialTick);

        int centerX = this.width / 2;
        int left = centerX - RECORD_WIDTH / 2;
        int y = START_Y - scrollOffset;

        for (int i = 0; i < AngleStorage.getRecords().size(); i++) {
            // Рисуем фон записи с новой шириной
            guiGraphics.fill(left, y, left + RECORD_WIDTH, y + RECORD_HEIGHT, 0xFF404040);
            guiGraphics.fill(left, y, left + 1, y + RECORD_HEIGHT, 0xFF000000);
            guiGraphics.fill(left + RECORD_WIDTH - 1, y, left + RECORD_WIDTH, y + RECORD_HEIGHT, 0xFF000000);
            guiGraphics.fill(left, y, left + RECORD_WIDTH, y + 1, 0xFF000000);
            guiGraphics.fill(left, y + RECORD_HEIGHT - 1, left + RECORD_WIDTH, y + RECORD_HEIGHT, 0xFF000000);

            y += RECORD_HEIGHT;
        }
    }

    public void renderBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        guiGraphics.fill(0, 0, this.width, this.height, BG_COLOR);
    }

    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        scrollOffset += verticalAmount * 20;
        int maxScroll = Math.max(0, AngleStorage.getRecords().size() * RECORD_HEIGHT - (this.height - START_Y - 100));
        scrollOffset = Math.max(0, Math.min(scrollOffset, maxScroll));
        rebuildWidgets();
        return true;
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256) {
            this.onClose();
            return true;
        }
        return false;
    }
}