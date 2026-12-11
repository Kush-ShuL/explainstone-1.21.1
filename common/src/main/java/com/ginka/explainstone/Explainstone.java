package com.ginka.explainstone;

import java.io.File;

import com.ginka.explainstone.net.ModNetwork;
import com.ginka.explainstone.server.CatalogStore;
import com.ginka.explainstone.server.CatalogTicker;
import com.ginka.explainstone.server.ServerState;
import com.ginka.explainstone.server.TimelineTicker;
import com.ginka.explainstone.util.ServerRef;
import com.ginka.explainstone.server.command.CommandExplainstoneServer;

import dev.architectury.event.events.common.CommandRegistrationEvent;
import dev.architectury.event.events.common.LifecycleEvent;
import dev.architectury.platform.Platform;

/**
 * Explainstone and Songmelyn —— 1.21.1 的 Fabric + NeoForge 双平台版本（Architectury）。
 *
 * <p>代码分层：{@code logic} / {@code media} / {@code playback} / {@code audio} 是纯逻辑
 * （不引用 {@code net.minecraft}、带单测），{@code server} 与 {@code client} 各自接游戏 API，
 * {@code net} 只走本模组自己的通道。真正出声的实现是 {@code audio.openal}
 * （自建 OpenAL 流式音源，只能在客户端加载）。
 *
 * <p>联机版本门槛由登录握手里的协议号把关（见 {@link com.ginka.explainstone.net.Protocol}）。
 */
public final class Explainstone {

    public static final String MODID = "explainstone";
    public static final String NAME = "Explainstone and Songmelyn";
    public static final String VERSION = "4.4.13";

    /** 客户端聊天行首的标识。**不翻译**：它是标识不是句子；放在一处，免得两处各写一遍。 */
    public static final String CHAT_PREFIX = "\u00A7b[Explainstone] \u00A7r";

    /** {@link #init} 时记录：游戏配置目录。 */
    public static File configDir;

    /**
     * 投放口目录名：{@code config/explainstone/music/}。**两端同名**（单人存档里是同一个目录）。
     *
     * <p>它只负责"发现"：管理员/玩家把 {@code .ogg} 放进去，扫描按名字登记；播放一律按内容 id
     * 从曲库取（见 {@link com.ginka.explainstone.logic.LibraryFiles}）。**客户端不把它当播放源**：
     * 那里面是名字，按名字播会让"同名换了内容"播错，也会让"原件删了、库里明明还有"看不见。
     */
    public static final String MUSIC_DIR = "music";

    /**
     * 内容实体库目录名：{@code config/explainstone/store/}，文件是 {@code <sha1>.ogg}。
     *
     * <p>**客户端也会读它**：单人存档里服务端与客户端共用同一个 {@code config/}，那就是本机曲库。
     * 这个常量放在这里就是为了让两端拼路径只有一处取值——两边各写一个 {@code "store"} 字面量，
     * 迟早会有一边改名字。
     */
    public static final String STORE_DIR = "store";

    /**
     * 下载缓存目录名：{@code config/explainstone/cache/}，文件同样是 {@code <sha1>.ogg}。
     *
     * <p>它只在客户端有意义（服务端从不读它）：从别人的服取回来的内容先落这里，按 id 校验过
     * 才留下。{@code /es adoptcache} 会把这些内容收进 {@code store/}——两处拼路径读同一个常量，
     * 免得命令里的目录名与初始化时建的那个对不上。
     */
    public static final String CACHE_DIR = "cache";

    private Explainstone() {
    }

    /** 两端共用的初始化，由各平台入口调用。 */
    public static void init() {
        configDir = Platform.getConfigFolder().toFile();
        ModBlocks.register();
        ModNetwork.initCommon();

        // 服务端启动：清扫一次 store/——残片与没有任何条目引用的实体挪进 rejected/（不是删）
        LifecycleEvent.SERVER_STARTING.register(server -> {
            ServerRef.set(server);
            CatalogStore.sweepOrphans("startup");
        });
        LifecycleEvent.SERVER_STOPPED.register(server -> ServerRef.set(null));
        TimelineTicker.register();
        CatalogTicker.register();
        // 服务端关停：清掉所有 static 运行时状态；只清内存，不动磁盘。单人退出存档也走这里
        LifecycleEvent.SERVER_STOPPING.register(server -> ServerState.reset());
        // 管理命令：控制台 / RCON / 命令方块用，玩家侧走 /es server … 的包通道
        CommandRegistrationEvent.EVENT.register((dispatcher, registry, selection) ->
            CommandExplainstoneServer.register(dispatcher));
    }
}
