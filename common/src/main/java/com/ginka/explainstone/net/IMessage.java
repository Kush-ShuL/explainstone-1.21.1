package com.ginka.explainstone.net;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * 本模组所有网络消息的基类接口。线上格式仍由各消息自己的 fromBytes/toBytes 决定，
 * 注册与分发统一走 {@link ModNetwork}。
 */
public interface IMessage extends CustomPacketPayload {

    void fromBytes(ByteBuf buffer);

    void toBytes(ByteBuf buffer);

    @Override
    default Type<? extends CustomPacketPayload> type() {
        return ModNetwork.typeOf(getClass());
    }
}
