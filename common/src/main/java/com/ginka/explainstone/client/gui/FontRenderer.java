package com.ginka.explainstone.client.gui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;

/** 对 {@link Font} 的薄包装：保留界面代码熟悉的那几个文字方法。 */
public final class FontRenderer {

    public final int FONT_HEIGHT = 9;

    private final Font font;

    public FontRenderer(Font font) {
        this.font = font;
    }

    public Font font() {
        return font;
    }

    public int drawString(String text, int x, int y, int color) {
        if (Gfx.current() == null || text == null) {
            return 0;
        }
        return Gfx.current().drawString(font, text, x, y, color, false);
    }

    public int getStringWidth(String text) {
        return text == null ? 0 : font.width(text);
    }

    public String trimStringToWidth(String text, int width) {
        return font.plainSubstrByWidth(text, width);
    }

    public List<String> listFormattedStringToWidth(String text, int width) {
        List<String> out = new ArrayList<String>();
        for (FormattedText line : font.getSplitter().splitLines(text, Math.max(1, width), Style.EMPTY)) {
            out.add(line.getString());
        }
        return out;
    }
}
