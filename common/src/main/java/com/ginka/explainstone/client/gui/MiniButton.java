package com.ginka.explainstone.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/**
 * 小号按钮：与普通按钮同一套底图，文字走 {@link ChromeText} 的缩放字号，
 * 因此在窄格子里不会被撑破。
 */
public class MiniButton extends GuiButton {

    public MiniButton(int buttonId, int x, int y, int width, int height, String label) {
        super(buttonId, x, y, width, height, label);
    }

    @Override
    public void drawButton(Minecraft mc, int mouseX, int mouseY, float partialTicks) {
        if (!visible) {
            return;
        }
        hovered = mouseX >= x && mouseY >= y && mouseX < x + width && mouseY < y + height;
        GuiGraphics g = Gfx.current();
        g.blitSprite(spriteFor(getHoverState(hovered)), x, y, width, height);

        int color = packedFGColour != 0 ? packedFGColour
            : !enabled ? 0xA0A0A0 : hovered ? 0xFFFFA0 : 0xE0E0E0;
        // 横向中心给 float（x + 宽/2），纵向按"字高"居中（见 ChromeText#drawCentered）
        ChromeText.drawCentered(new FontRenderer(mc.font), displayString, x + width / 2.0F,
            Math.round(y + (height - 9 * Chrome.SCALE) / 2.0F), color | 0xFF000000);
    }
}
