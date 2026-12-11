package com.ginka.explainstone.client.gui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * 立即模式界面基类：把 1.21 的 {@link Screen} 事件翻译成界面代码熟悉的那一套
 * （{@code initGui / drawScreen / mouseClicked / keyTyped / actionPerformed}）。
 *
 * <p>按钮不是原版控件，而是 {@link GuiButton}：放进 {@link #buttonList}，由本类负责画与点击派发。
 */
public abstract class LegacyScreen extends Screen {

    protected Minecraft mc;
    protected FontRenderer fontRenderer;
    protected final List<GuiButton> buttonList = new ArrayList<GuiButton>();

    protected LegacyScreen() {
        super(Component.empty());
    }

    // ------------------------------------------------------------------ 子类实现的钩子

    public void initGui() {
    }

    public void updateScreen() {
    }

    public void onGuiClosed() {
    }

    public boolean doesGuiPauseGame() {
        return true;
    }

    protected void actionPerformed(GuiButton button) {
    }

    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        if (mouseButton != 0) {
            return;
        }
        for (GuiButton button : new ArrayList<GuiButton>(buttonList)) {
            if (button.mousePressed(mc, mouseX, mouseY)) {
                button.playPressSound();
                actionPerformed(button);
                return;
            }
        }
    }

    protected void keyTyped(char typedChar, int keyCode) {
        if (keyCode == Keyboard.KEY_ESCAPE) {
            mc.setScreen(null);
        }
    }

    public void handleMouseInput() {
    }

    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        for (GuiButton button : buttonList) {
            button.drawButton(mc, mouseX, mouseY, partialTicks);
        }
    }

    protected void drawDefaultBackground() {
        Gfx.fill(0, 0, width, height, 0xC0101010);
    }

    protected void drawRect(int left, int top, int right, int bottom, int color) {
        Gfx.fill(left, top, right, bottom, color);
    }

    protected void drawCenteredString(FontRenderer font, String text, int centerX, int y, int color) {
        font.drawString(text, centerX - font.getStringWidth(text) / 2, y, color);
    }

    // ------------------------------------------------------------------ 与原版 Screen 的衔接

    @Override
    protected void init() {
        this.mc = minecraft;
        this.fontRenderer = new FontRenderer(font);
        initGui();
    }

    @Override
    public void tick() {
        updateScreen();
    }

    @Override
    public void removed() {
        onGuiClosed();
    }

    @Override
    public boolean isPauseScreen() {
        return doesGuiPauseGame();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        Gfx.begin(graphics);
        try {
            drawScreen(mouseX, mouseY, partialTick);
        } finally {
            Gfx.end();
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        mouseClicked((int) mouseX, (int) mouseY, button);
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        Mouse.setEventDWheel((int) Math.round(scrollY * 120.0D));
        try {
            handleMouseInput();
        } finally {
            Mouse.setEventDWheel(0);
        }
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        keyTyped('\0', keyCode);
        return true;
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        keyTyped(codePoint, 0);
        return true;
    }
}
