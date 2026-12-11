package com.ginka.explainstone.net;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.FriendlyByteBuf;

/** 字符串读写：VarInt 长度前缀 + UTF-8，与 {@link FriendlyByteBuf} 一致。 */
public final class ByteBufUtils {

    private static final int MAX_CHARS = 32767;

    private ByteBufUtils() {
    }

    public static String readUTF8String(ByteBuf buf) {
        return new FriendlyByteBuf(buf).readUtf(MAX_CHARS);
    }

    public static void writeUTF8String(ByteBuf buf, String value) {
        new FriendlyByteBuf(buf).writeUtf(value == null ? "" : value, MAX_CHARS);
    }
}
