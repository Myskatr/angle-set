package com.myskat.client;

import com.myskat.CameraController;
import com.myskat.ModSettings;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.Locale;

/**
 * Индикатор наведения: отсчёт времени под прицелом.
 */
public class AimIndicator implements HudElement {

    private static final int BACKGROUND = 0xC8101010;
    private static final int BORDER = 0xFF000000;
    private static final int BAR_BACKGROUND = 0xFF303030;
    private static final int BAR_AIMING = 0xFF4CAF50;
    private static final int BAR_WAITING = 0xFFFFB300;
    private static final int TEXT_COLOR = 0xFFFFFFFF;

    private static final int WIDTH = 72;
    private static final int HEIGHT = 22;

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        if (!CameraController.isActive()) {
            return;
        }
        ModSettings settings = ModSettings.get();
        if (!settings.showCountdown) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }

        int screenWidth = mc.getWindow().getGuiScaledWidth();
        int screenHeight = mc.getWindow().getGuiScaledHeight();

        int x = screenWidth / 2 + settings.countdownOffsetX - WIDTH / 2;
        int y = screenHeight / 2 + settings.countdownOffsetY;

        graphics.fill(x, y, x + WIDTH, y + HEIGHT, BACKGROUND);
        graphics.fill(x, y, x + WIDTH, y + 1, BORDER);
        graphics.fill(x, y + HEIGHT - 1, x + WIDTH, y + HEIGHT, BORDER);
        graphics.fill(x, y, x + 1, y + HEIGHT, BORDER);
        graphics.fill(x + WIDTH - 1, y, x + WIDTH, y + HEIGHT, BORDER);

        Font font = mc.font;

        String label = String.format(Locale.ROOT, "%.1f с", CameraController.getRemainingMs() / 1000.0f);
        graphics.text(font, label, x + (WIDTH - font.width(label)) / 2, y + 4, TEXT_COLOR);

        int barX = x + 6;
        int barY = y + HEIGHT - 7;
        int barWidth = WIDTH - 12;
        graphics.fill(barX, barY, barX + barWidth, barY + 3, BAR_BACKGROUND);

        int filled = Math.round(barWidth * CameraController.getTotalProgress());
        int barColor = CameraController.isWaiting() ? BAR_WAITING : BAR_AIMING;
        if (filled > 0) {
            graphics.fill(barX, barY, barX + filled, barY + 3, barColor);
        }
    }
}
