package com.ginka.explainstone.block;

import java.util.Locale;

import com.ginka.explainstone.net.PacketOpenSpeaker;
import com.ginka.explainstone.net.Protocol;
import com.ginka.explainstone.tile.SpeakerTileEntity;
import com.ginka.explainstone.util.Log;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 讲解石：一个带方块实体的石头音箱。
 *
 * <p>状态只有两个：朝向 {@code facing}（四个水平方向）与是否在响 {@code playing}。
 * 判定盒只有一个，数值来自 {@link SpeakerShape}（与模型同源）；颂美铃只换这个盒子。
 * 右键只做校验并让服务端通知客户端开界面，真正的读写都走网络包。
 */
public class SpeakerBlock extends BaseEntityBlock {

    public static final MapCodec<SpeakerBlock> CODEC = simpleCodec(SpeakerBlock::new);

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty PLAYING = BooleanProperty.create("playing");

    /** 按朝向（北东南西）预先建好，判定路径上不做分配。 */
    private final VoxelShape[] shapes = new VoxelShape[4];

    public SpeakerBlock(BlockBehaviour.Properties properties) {
        super(properties);
        for (int turns = 0; turns < 4; turns++) {
            double[] b = bounds(turns);
            shapes[turns] = Shapes.box(b[0], b[1], b[2], b[3], b[4], b[5]);
        }
        registerDefaultState(stateDefinition.any()
            .setValue(FACING, Direction.NORTH)
            .setValue(PLAYING, Boolean.FALSE));
    }

    /** 本方块某个朝向（圈数）的盒子，单位是方块。颂美铃覆写它换成薄片。 */
    protected double[] bounds(int quarterTurns) {
        return SpeakerShape.singleBox(quarterTurns);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        builder.add(FACING, PLAYING);
    }

    private VoxelShape shapeOf(BlockState state) {
        return shapes[SpeakerShape.quarterTurns(state.getValue(FACING).getName())];
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapeOf(state);
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos,
                                           CollisionContext context) {
        return shapeOf(state);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SpeakerTileEntity(pos, state);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide()) {
            BlockEntity raw = level.getBlockEntity(pos);
            if (raw instanceof SpeakerTileEntity) {
                ((SpeakerTileEntity) raw).broadcastState();
            }
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (!(player instanceof ServerPlayer)) {
            return InteractionResult.CONSUME;
        }
        ServerPlayer serverPlayer = (ServerPlayer) player;
        String name = serverPlayer.getGameProfile().getName();
        if (!(level.getBlockEntity(pos) instanceof SpeakerTileEntity)) {
            // 方块在、实体不在（区块刚加载 / 被别的模组动过）：明说，别让玩家对着空气右键
            serverPlayer.sendSystemMessage(Component.translatable("gui.explainstone.block_missing"));
            Log.warn("open rejected tile-missing player=" + name + " pos=" + pos);
            return InteractionResult.CONSUME;
        }
        // 与界面里的写操作同一道门槛：8 格。远处右键会被明确拒掉，而不是开出一个改不动的界面
        double distSq = serverPlayer.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(pos));
        if (distSq > 64.0D) {
            String dist = String.format(Locale.ROOT, "%.1f", Double.valueOf(Math.sqrt(distSq)));
            serverPlayer.sendSystemMessage(Component.translatable("msg.explainstone.too_far", dist, "8"));
            Log.warn("open rejected too-far player=" + name + " pos=" + pos + " dist=" + dist);
            return InteractionResult.CONSUME;
        }
        // 统一的入口发送点：未实现的来源在那一处拒收并留痕
        PacketOpenSpeaker.sendEntry(serverPlayer, pos, Protocol.SOURCE_BLOCK);
        return InteractionResult.CONSUME;
    }
}
