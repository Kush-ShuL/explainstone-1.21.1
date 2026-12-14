package com.ginka.explainstone.client.gui;

import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

/** 单行输入框：包一层原版 {@link EditBox}，保留界面代码熟悉的方法名。 */
public class GuiTextField {

    private final EditBox box;
    public final int id;

    public GuiTextField(int id, FontRenderer font, int x, int y, int width, int height) {
        this.id = id;
        this.box = new EditBox(font.font(), x, y, width, height, Component.empty());
    }

    public void setMaxStringLength(int length) {
        box.setMaxLength(length);
    }

    public void setText(String text) {
        box.setValue(text == null ? "" : text);
    }

    public String getText() {
        return box.getValue();
    }

    public void setFocused(boolean focused) {
        box.setFocused(focused);
    }

    public boolean isFocused() {
        return box.isFocused();
    }

    public void setEnabled(boolean enabled) {
        box.setEditable(enabled);
    }

    /** 字符（{@code typedChar != 0}）或功能键（{@code keyCode}）。返回是否被输入框吃掉。 */
    public boolean textboxKeyTyped(char typedChar, int keyCode) {
        if (!box.isFocused()) {
            return false;
        }
        if (typedChar != 0) {
            return box.charTyped(typedChar, 0);
        }
        return box.keyPressed(keyCode, 0, 0);
    }

    public boolean mouseClicked(int mouseX, int mouseY, int mouseButton) {
        // 1.21 的 EditBox 不会自己抢焦点（焦点由 Screen 管），这里自己判命中并设焦点
        boolean hit = mouseX >= box.getX() && mouseX < box.getX() + box.getWidth()
            && mouseY >= box.getY() && mouseY < box.getY() + box.getHeight();
        box.setFocused(hit);
        if (hit && mouseButton == 0) {
            box.onClick(mouseX, mouseY);
        }
        return hit;
    }

    public void updateCursorCounter() {
        // 1.21 的输入框光标按系统时钟闪，不需要逐 tick 推进
    }

    public void drawTextBox() {
        if (Gfx.current() != null) {
            box.render(Gfx.current(), -1, -1, 0.0F);
        }
    }
}
