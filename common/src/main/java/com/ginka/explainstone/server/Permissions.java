package com.ginka.explainstone.server;

import com.ginka.explainstone.logic.AdminAction;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;

/**
 * 服务端的权限判定：**只回答"这个人几级"**，不决定任何具体操作。
 *
 * <p>口径与命令层一致：{@code hasPermission(2)} 为真即 OP。等级取的是"能满足的
 * 最高值"，不是"恰好等于"——服务器可以用 {@code op-permission-level} 把默认值改成 3 或 4。
 *
 * <p>为什么参数是 {@link CommandSourceStack} 而不是玩家：命令的来源不止玩家，控制台、命令方块、RCON
 * 都要走同一套判定。它们各自实现了 {@code canUseCommand}，直接问来源本身比"是玩家就看 op 列表、
 * 否则一律放行"正确——命令方块该受它自己的等级限制。
 *
 * <p>所有需要权限的地方（命令、以后控制台方块的三道判定）都从这里取等级，不要在各处写
 * {@code player.canUseCommand} 的副本：等级口径一旦分叉，就会出现"命令能跑、方块点不开"。
 */
public final class Permissions {

    /** OP 门槛：与 {@link AdminAction#OP_LEVEL} 是同一个值，只在这里引用一次。 */
    public static final int OP_LEVEL = AdminAction.OP_LEVEL;

    private Permissions() {
    }

    /** 0–4；无权限得 0。 */
    public static int level(CommandSourceStack sender) {
        if (sender == null) {
            return 0;
        }
        for (int level = 4; level >= 1; level--) {
            if (sender.hasPermission(level)) {
                return level;
            }
        }
        return 0;
    }

    /** 玩家侧的便捷入口；null 视为 0 级（离线玩家的残留引用不该被当成管理员）。 */
    public static int level(ServerPlayer player) {
        return player == null ? 0 : level(player.createCommandSourceStack());
    }

    /** 够不够 OP 门槛。 */
    public static boolean isOp(CommandSourceStack sender) {
        return level(sender) >= OP_LEVEL;
    }

    /** 够不够某个具体等级。 */
    public static boolean can(CommandSourceStack sender, int requiredLevel) {
        return level(sender) >= requiredLevel;
    }

    /**
     * 审计与提示里用的名字。
     *
     * <p>非玩家来源统一记 {@code console}：控制台、命令方块、RCON 在日志里都叫这个名字有点粗，
     * 但它们共同的特征是"没有身份"，分开记反而会让 {@code grep actor=} 失效；真要区分，来源类型
     * 可以另开字段，不该塞进名字里。
     */
    public static String label(CommandSourceStack sender) {
        return sender != null && sender.isPlayer() ? sender.getTextName() : "console";
    }
}
