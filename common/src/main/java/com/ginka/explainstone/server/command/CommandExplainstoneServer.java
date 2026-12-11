package com.ginka.explainstone.server.command;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import com.ginka.explainstone.media.TrackEntry;
import com.ginka.explainstone.server.AdminService;
import com.ginka.explainstone.server.CatalogStore;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.suggestion.SuggestionProvider;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;

/**
 * 服务端的 {@code /explainstone}（别名 {@code /es}）：给控制台、RCON、命令方块用的管理入口。
 *
 * <p>装了模组的玩家在聊天栏里敲同名命令会先被客户端那一份拦住，不会发到服务端；玩家侧走
 * {@code /es server …}，由 {@code PacketAdminAction} 送到同一个 {@link AdminService}。两条入口
 * 共用裁决与执行，这里只负责把参数翻译成动作。
 *
 * <p>权限不在本类判：动作层按 {@code Permissions} 问来源的等级。命令对所有人可见，
 * "命令可见但执行被拒"比"命令直接消失"更容易让服主看懂发生了什么。
 */
public final class CommandExplainstoneServer {

    private static final String USAGE =
        "/explainstone <whoami|usage|purge|rescan|adopt|del <name|sha1>>";

    private static final String[] ACTIONS = {"whoami", "usage", "purge", "rescan", "adopt", "del", "delete"};

    private CommandExplainstoneServer() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        for (String root : new String[] {"explainstone", "es"}) {
            LiteralArgumentBuilder<CommandSourceStack> node = Commands.literal(root)
                .executes(ctx -> {
                    ctx.getSource().sendSuccess(() -> Component.literal(USAGE), false);
                    return 0;
                });
            for (String action : ACTIONS) {
                node.then(actionNode(action));
            }
            // 允许 `/explainstone server purge`：与玩家侧写法一致
            LiteralArgumentBuilder<CommandSourceStack> server = Commands.literal("server");
            for (String action : ACTIONS) {
                server.then(actionNode(action));
            }
            node.then(server);
            dispatcher.register(node);
        }
    }

    private static LiteralArgumentBuilder<CommandSourceStack> actionNode(final String action) {
        // 动作名之后的词整体当一个参数：曲目名里可以有空格
        SuggestionProvider<CommandSourceStack> names = (ctx, builder) -> {
            if (isDelete(action)) {
                List<String> list = new ArrayList<String>();
                for (TrackEntry entry : CatalogStore.entries()) {
                    list.add(entry.name());
                }
                Collections.sort(list, String.CASE_INSENSITIVE_ORDER);
                return SharedSuggestionProvider.suggest(list, builder);
            }
            return builder.buildFuture();
        };
        return Commands.literal(action)
            .executes(ctx -> {
                AdminService.run(ctx.getSource(), action, new String[0]);
                return 1;
            })
            .then(Commands.argument("target", StringArgumentType.greedyString())
                .suggests(names)
                .executes(ctx -> {
                    String rest = StringArgumentType.getString(ctx, "target");
                    AdminService.run(ctx.getSource(), action,
                        rest.isEmpty() ? new String[0] : new String[] {rest});
                    return 1;
                }));
    }

    /** {@code del} 与 {@code delete} 是同一个动作。 */
    private static boolean isDelete(String word) {
        String w = word.toLowerCase(Locale.ROOT);
        return "delete".equals(w) || "del".equals(w);
    }
}
