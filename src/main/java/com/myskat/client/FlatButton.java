package com.myskat.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/**
 * Плоская кнопка с настраиваемыми цветами — для аккуратного вида меню.
 */
public class FlatButton extends AbstractWidget {

    /** Обработчик нажатия. Получает событие, чтобы различать левую и правую кнопку. */
    public interface Handler {
        void onPress(MouseButtonEvent event);
    }

    private final Handler handler;

    private int background = 0xFF2A2A2A;
    private int backgroundHover = 0xFF3C3C3C;
    private int border = 0xFF101010;
    private int textColor = 0xFFFFFFFF;
    private boolean centered = true;
    private boolean drawBorder = true;

    public FlatButton(int x, int y, int width, int height, Component message, Handler handler) {
        super(x, y, width, height, message);
        this.handler = handler;
    }

    public FlatButton colors(int background, int backgroundHover, int textColor) {
        this.background = background;
        this.backgroundHover = backgroundHover;
        this.textColor = textColor;
        return this;
    }

    public FlatButton border(boolean drawBorder, int borderColor) {
        this.drawBorder = drawBorder;
        this.border = borderColor;
        return this;
    }

    public FlatButton centered(boolean centered) {
        this.centered = centered;
        return this;
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        if (handler != null) {
            handler.onPress(event);
        }
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        boolean highlighted = isHoveredOrFocused() && active;
        int fillColor = highlighted ? backgroundHover : background;

        int x = getX();
        int y = getY();
        int w = getWidth();
        int h = getHeight();

        graphics.fill(x, y, x + w, y + h, fillColor);

        if (drawBorder) {
            graphics.fill(x, y, x + w, y + 1, border);
            graphics.fill(x, y + h - 1, x + w, y + h, border);
            graphics.fill(x, y, x + 1, y + h, border);
            graphics.fill(x + w - 1, y, x + w, y + h, border);
        }

        Font font = Minecraft.getInstance().font;
        String label = getMessage().getString();
        int color = active ? textColor : 0xFF707070;
        int textY = y + (h - font.lineHeight) / 2 + 1;
        int textX = centered ? x + (w - font.width(label)) / 2 : x + 4;
        graphics.text(font, label, textX, textY, color);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, createNarrationMessage());
    }
}
