package com.ginka.explainstone.net;

import net.minecraft.server.level.ServerPlayer;

/** 处理消息时的上下文：服务端侧只关心是哪位玩家发来的。 */
public final class MessageContext {

    public static final class ServerHandler {
        public final ServerPlayer player;

        ServerHandler(ServerPlayer player) {
            this.player = player;
        }
    }

    private final ServerHandler serverHandler;

    MessageContext(ServerPlayer player) {
        this.serverHandler = player == null ? null : new ServerHandler(player);
    }

    public ServerHandler getServerHandler() {
        return serverHandler;
    }
}
