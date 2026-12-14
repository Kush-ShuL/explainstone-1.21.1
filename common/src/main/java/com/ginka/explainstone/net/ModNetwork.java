package com.ginka.explainstone.net;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Locale;
import java.util.Map;

import com.ginka.explainstone.Explainstone;
import com.ginka.explainstone.tile.SpeakerTileEntity;

import dev.architectury.networking.NetworkManager;
import dev.architectury.platform.Platform;
import dev.architectury.utils.Env;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * 本模组唯一的网络通道，建在 Architectury 的 NetworkManager 上。
 *
 * <p>新增消息只需两件事：写一个实现 {@link IMessage} 的类（带无参构造与 {@code Handler}），
 * 再在 {@link #initCommon} / {@link #initClient} 里各加一行。服务端要处理的消息（C→S）在
 * {@code initCommon} 注册；客户端要处理的消息（S→C）在 {@code initCommon} 里只登记载荷类型，
 * 处理器放到 {@code initClient}，这样专用服务器不会去加载任何客户端类。
 */
public final class ModNetwork {

    private static final Map<Class<?>, CustomPacketPayload.Type<?>> TYPES = new IdentityHashMap<>();

    /** 可见半径：64 格，够覆盖可听范围上限 48。 */
    private static final double VISIBLE_SQ = 64.0D * 64.0D;

    private ModNetwork() {
    }

    @SuppressWarnings("unchecked")
    static <T extends IMessage> CustomPacketPayload.Type<T> typeOf(Class<?> cls) {
        CustomPacketPayload.Type<?> type = TYPES.get(cls);
        if (type == null) {
            throw new IllegalStateException("消息未注册: " + cls.getName());
        }
        return (CustomPacketPayload.Type<T>) type;
    }

    private static <T extends IMessage> StreamCodec<RegistryFriendlyByteBuf, T> codec(final Class<T> cls) {
        return StreamCodec.of(
            (buf, msg) -> msg.toBytes(buf),
            buf -> {
                T msg = newInstance(cls);
                msg.fromBytes(buf);
                return msg;
            });
    }

    private static <T> T newInstance(Class<T> cls) {
        try {
            java.lang.reflect.Constructor<T> ctor = cls.getDeclaredConstructor();
            ctor.setAccessible(true);
            return ctor.newInstance();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("缺少无参构造: " + cls.getName(), e);
        }
    }

    private static <T extends IMessage> CustomPacketPayload.Type<T> declare(Class<T> cls) {
        String path = cls.getSimpleName().replaceFirst("^Packet", "")
            .replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase(Locale.ROOT);
        CustomPacketPayload.Type<T> type = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(Explainstone.MODID, path));
        TYPES.put(cls, type);
        return type;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static <T extends IMessage> void toServer(Class<T> cls, Class<? extends IMessageHandler> handler) {
        CustomPacketPayload.Type<T> type = declare(cls);
        final IMessageHandler<T, ?> h = (IMessageHandler<T, ?>) newInstance(handler);
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, type, codec(cls),
            (msg, ctx) -> h.onMessage(msg, new MessageContext((ServerPlayer) ctx.getPlayer())));
    }

    /**
     * S→C 消息：两端都先声明类型（发包要用），但载荷类型只在专用服务器上单独登记——
     * 客户端的 {@code registerReceiver(S2C)} 自己就会登记，两处都调会报"已注册"。
     */
    private static <T extends IMessage> void toClientType(Class<T> cls) {
        CustomPacketPayload.Type<T> type = declare(cls);
        if (Platform.getEnvironment() == Env.SERVER) {
            NetworkManager.registerS2CPayloadType(type, codec(cls));
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static <T extends IMessage> void toClientReceiver(Class<T> cls, Class<? extends IMessageHandler> handler) {
        CustomPacketPayload.Type<T> type = typeOf(cls);
        final IMessageHandler<T, ?> h = (IMessageHandler<T, ?>) newInstance(handler);
        NetworkManager.registerReceiver(NetworkManager.Side.S2C, type, codec(cls),
            (msg, ctx) -> h.onMessage(msg, new MessageContext(null)));
    }

    /** 两端都要调：登记全部消息类型，并挂上服务端处理器。 */
    public static void initCommon() {
        toServer(PacketSpeakerAction.class, PacketSpeakerAction.Handler.class);
        toServer(PacketFileRequest.class, PacketFileRequest.Handler.class);
        toServer(PacketCatalogRequest.class, PacketCatalogRequest.Handler.class);
        toServer(PacketUploadQuery.class, PacketUploadQuery.Handler.class);
        toServer(PacketUploadChunk.class, PacketUploadChunk.Handler.class);
        toServer(PacketUploadDone.class, PacketUploadDone.Handler.class);
        toServer(PacketSyncRequest.class, PacketSyncRequest.Handler.class);
        toServer(PacketClientHello.class, PacketClientHello.Handler.class);
        toServer(PacketAdminAction.class, PacketAdminAction.Handler.class);
        toServer(PacketDeletedRequest.class, PacketDeletedRequest.Handler.class);

        toClientType(PacketSpeakerState.class);
        toClientType(PacketSpeakerList.class);
        toClientType(PacketFileChunk.class);
        toClientType(PacketCatalogDigest.class);
        toClientType(PacketOpenSpeaker.class);
        toClientType(PacketPlaylistCommitted.class);
        toClientType(PacketUploadReply.class);
        toClientType(PacketSyncState.class);
        toClientType(PacketServerHello.class);
        toClientType(PacketRejected.class);
        toClientType(PacketDeletedList.class);
    }

    /** 只在客户端调：挂上 S→C 消息的处理器。 */
    public static void initClient() {
        toClientReceiver(PacketSpeakerState.class, PacketSpeakerState.Handler.class);
        toClientReceiver(PacketSpeakerList.class, PacketSpeakerList.Handler.class);
        toClientReceiver(PacketFileChunk.class, PacketFileChunk.Handler.class);
        toClientReceiver(PacketCatalogDigest.class, PacketCatalogDigest.Handler.class);
        toClientReceiver(PacketOpenSpeaker.class, PacketOpenSpeaker.Handler.class);
        toClientReceiver(PacketPlaylistCommitted.class, PacketPlaylistCommitted.Handler.class);
        toClientReceiver(PacketUploadReply.class, PacketUploadReply.Handler.class);
        toClientReceiver(PacketSyncState.class, PacketSyncState.Handler.class);
        toClientReceiver(PacketServerHello.class, PacketServerHello.Handler.class);
        toClientReceiver(PacketRejected.class, PacketRejected.Handler.class);
        toClientReceiver(PacketDeletedList.class, PacketDeletedList.Handler.class);
    }

    public static void sendToServer(IMessage message) {
        NetworkManager.sendToServer(message);
    }

    public static void sendTo(ServerPlayer player, IMessage message) {
        NetworkManager.sendToPlayer(player, message);
    }

    /** 在服务端主线程上跑（已经在主线程就直接跑）。 */
    public static void runOnServer(ServerPlayer player, Runnable task) {
        player.server.execute(task);
    }

    private static Iterable<ServerPlayer> nearby(Level world, BlockPos pos) {
        ArrayList<ServerPlayer> out = new ArrayList<ServerPlayer>();
        if (!(world instanceof ServerLevel)) {
            return out;
        }
        Vec3 center = Vec3.atCenterOf(pos);
        for (ServerPlayer p : ((ServerLevel) world).players()) {
            if (p.distanceToSqr(center) <= VISIBLE_SQ) {
                out.add(p);
            }
        }
        return out;
    }

    /** 把状态快照推给"能看到这个方块"的玩家。 */
    public static void broadcastSpeakerState(Level world, BlockPos pos, IMessage message) {
        for (ServerPlayer p : nearby(world, pos)) {
            sendTo(p, message);
        }
    }

    /** 名单变了：推给附近玩家。每个玩家单独分批——{@code PacketSpeakerList} 是按人发的包。 */
    public static void broadcastSpeakerList(Level world, BlockPos pos, SpeakerTileEntity tile) {
        if (tile == null) {
            return;
        }
        for (ServerPlayer p : nearby(world, pos)) {
            PacketSpeakerList.sendTo(p, tile);
        }
    }
}
