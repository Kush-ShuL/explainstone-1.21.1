package com.ginka.explainstone.client.gui;

import net.minecraft.client.gui.GuiGraphics;

/**
 * 当前这一帧的绘制句柄。
 *
 * <p>界面代码是"立即模式"写的（每帧自己画矩形、文字、按钮），1.21 的绘制都要经过
 * {@link GuiGraphics}。{@link LegacyScreen} 在每帧开始时把它放到这里，整套界面代码就不用
 * 逐个方法传参。只在渲染线程、渲染调用期间有效。
 */
public final class Gfx {

    private static GuiGraphics current;

    private Gfx() {
    }

    static void begin(GuiGraphics graphics) {
        current = graphics;
    }

    static void end() {
        current = null;
    }

    public static GuiGraphics current() {
        return current;
    }

    /** 填充矩形；颜色缺少 alpha 位时当作不透明。 */
    public static void fill(int left, int top, int right, int bottom, int color) {
        if (current == null) {
            return;
        }
        int argb = (color >>> 24) == 0 ? color | 0xFF000000 : color;
        current.fill(left, top, right, bottom, argb);
    }
}
