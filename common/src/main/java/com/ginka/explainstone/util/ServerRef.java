package com.ginka.explainstone.util;

import net.minecraft.server.MinecraftServer;

/** 当前运行中的服务端实例（单人时是集成服务端）。启动时设置、关停时清空。 */
public final class ServerRef {

    private static volatile MinecraftServer server;

    private ServerRef() {
    }

    public static MinecraftServer get() {
        return server;
    }

    public static void set(MinecraftServer value) {
        server = value;
    }
}
