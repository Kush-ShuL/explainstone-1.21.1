package com.ginka.explainstone.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.ginka.explainstone.Explainstone;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;

/**
 * 单人 / 多人两套说法的键名选择：发之前先查语言文件里到底有没有带后缀的那个键，没有就退回原键。
 *
 * <p>查错的代价很直接：发一个不存在的键，聊天里就是一串键名。所以后缀只在语言文件里确实存在时才加。
 * 单人（集成服务端）用 {@code .sp}；专用服务器用原键（{@code .mp} 4.4.8 起不再留）。
 */
public final class MsgKey {

    private static final Pattern KEY_LINE = Pattern.compile("^\\s*\"([^\"]+)\"\\s*:");

    private static volatile Set<String> KEYS;

    private MsgKey() {
    }

    /** 给某个命令来源挑键：只有玩家分单人 / 多人，控制台一律原键。 */
    public static String of(CommandSourceStack source, String key) {
        if (source == null || !source.isPlayer()) {
            return key;
        }
        String suffixed = key + suffix();
        return hasKey(suffixed) ? suffixed : key;
    }

    public static String of(net.minecraft.server.level.ServerPlayer player, String key) {
        return player == null ? key : of(player.createCommandSourceStack(), key);
    }

    static boolean hasKey(String key) {
        return keys().contains(key);
    }

    static Set<String> keys() {
        Set<String> cached = KEYS;
        if (cached == null) {
            cached = readKeys();
            KEYS = cached;
        }
        return cached;
    }

    private static Set<String> readKeys() {
        InputStream in = Explainstone.class.getResourceAsStream("/assets/explainstone/lang/en_us.json");
        if (in == null) {
            return Collections.emptySet();
        }
        Set<String> out = new HashSet<String>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                Matcher m = KEY_LINE.matcher(line);
                if (m.find()) {
                    out.add(m.group(1));
                }
            }
        } catch (IOException e) {
            return Collections.emptySet();
        }
        return Collections.unmodifiableSet(out);
    }

    /** 当前这侧的后缀：集成服务端（单人）是 {@code .sp}，专用服务器是 {@code .mp}。 */
    public static String suffix() {
        MinecraftServer server = ServerRef.get();
        boolean dedicated = server != null && server.isDedicatedServer();
        return dedicated ? ".mp" : ".sp";
    }
}
