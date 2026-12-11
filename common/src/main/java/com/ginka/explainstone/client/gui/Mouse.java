package com.ginka.explainstone.client.gui;

/** 滚轮：{@link LegacyScreen} 在派发滚动事件时填上，每格 120。 */
public final class Mouse {

    private static int wheel;

    private Mouse() {
    }

    static void setEventDWheel(int value) {
        wheel = value;
    }

    public static int getEventDWheel() {
        return wheel;
    }
}
