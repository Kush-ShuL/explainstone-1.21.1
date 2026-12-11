package com.ginka.explainstone.block;

import com.mojang.serialization.MapCodec;

import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * 颂美铃：壁挂式音响。
 *
 * <p>朝向与 playing 状态都在父类里，这里只把判定盒换成薄片。薄片数值由
 * {@link SpeakerShape#wallBounds(int)} 给出（朝北：x 2.5–13.5、y 0–15、z 11.2–15.9，
 * 单位 1/16 格），与 {@code models/block/songmelyn_block.json} 同源——改模型就要改它，
 * 单测会拦住漏改。
 */
public class SongmelynBlock extends SpeakerBlock {

    public static final MapCodec<SongmelynBlock> CODEC = simpleCodec(SongmelynBlock::new);

    public SongmelynBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected double[] bounds(int quarterTurns) {
        return SpeakerShape.wallBounds(quarterTurns);
    }
}
