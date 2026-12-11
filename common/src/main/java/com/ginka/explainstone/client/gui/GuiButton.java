package com.ginka.explainstone.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;

/** 立即模式的按钮：位置、文字、可用状态，自己画、自己判点击。 */
public class GuiButton {

    private static final ResourceLocation SPRITE = ResourceLocation.withDefaultNamespace("widget/button");
    private static final ResourceLocation SPRITE_HOVER =
        ResourceLocation.withDefaultNamespace("widget/button_highlighted");
    private static final ResourceLocation SPRITE_OFF = ResourceLocation.withDefaultNamespace("widget/button_disabled");

    public final int id;
    public int x;
    public int y;
    public int width;
    public int height;
    public String displayString;
    public boolean enabled = true;
    public boolean visible = true;
    public boolean hovered;
    /** 非 0 时覆盖文字颜色。 */
    public int packedFGColour;

    public GuiButton(int id, int x, int y, int width, int height, String label) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.displayString = label;
    }

    /** 0 = 不可用，1 = 普通，2 = 悬停。 */
    protected int getHoverState(boolean mouseOver) {
        return !enabled ? 0 : mouseOver ? 2 : 1;
    }

    protected static ResourceLocation spriteFor(int state) {
        return state == 0 ? SPRITE_OFF : state == 2 ? SPRITE_HOVER : SPRITE;
    }

    public void drawButton(Minecraft mc, int mouseX, int mouseY, float partialTicks) {
        if (!visible) {
            return;
        }
        hovered = mouseX >= x && mouseY >= y && mouseX < x + width && mouseY < y + height;
        GuiGraphics g = Gfx.current();
        g.blitSprite(spriteFor(getHoverState(hovered)), x, y, width, height);
        int color = packedFGColour != 0 ? packedFGColour
            : !enabled ? 0xA0A0A0 : hovered ? 0xFFFFA0 : 0xE0E0E0;
        g.drawCenteredString(mc.font, displayString, x + width / 2, y + (height - 8) / 2, color | 0xFF000000);
    }

    public boolean mousePressed(Minecraft mc, int mouseX, int mouseY) {
        return enabled && visible && mouseX >= x && mouseY >= y && mouseX < x + width && mouseY < y + height;
    }

    public void playPressSound() {
        Minecraft.getInstance().getSoundManager().play(
            SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }
}
