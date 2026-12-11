package com.ginka.explainstone;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.ginka.explainstone.block.SongmelynBlock;
import com.ginka.explainstone.block.SpeakerBlock;
import com.ginka.explainstone.tile.SpeakerTileEntity;

import dev.architectury.registry.CreativeTabRegistry;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** 方块、物品、方块实体与创造模式标签页的注册。 */
public final class ModBlocks {

    private static final DeferredRegister<Block> BLOCKS =
        DeferredRegister.create(Explainstone.MODID, Registries.BLOCK);
    private static final DeferredRegister<Item> ITEMS =
        DeferredRegister.create(Explainstone.MODID, Registries.ITEM);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
        DeferredRegister.create(Explainstone.MODID, Registries.BLOCK_ENTITY_TYPE);
    private static final DeferredRegister<CreativeModeTab> TABS =
        DeferredRegister.create(Explainstone.MODID, Registries.CREATIVE_MODE_TAB);

    private static final List<RegistrySupplier<Block>> ALL = new ArrayList<>();

    public static RegistrySupplier<Block> SONGMELYN;
    public static RegistrySupplier<BlockEntityType<SpeakerTileEntity>> SPEAKER_BE;

    private ModBlocks() {
    }

    private static BlockBehaviour.Properties props() {
        // noOcclusion：模型不是满立方体，不能遮挡邻面、不能挡光
        return BlockBehaviour.Properties.of().strength(2.0F, 6.0F).sound(SoundType.STONE).noOcclusion();
    }

    private static RegistrySupplier<Block> block(String name, java.util.function.Supplier<Block> factory) {
        RegistrySupplier<Block> block = BLOCKS.register(name, factory);
        ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties().arch$tab(TAB)));
        ALL.add(block);
        return block;
    }

    private static RegistrySupplier<CreativeModeTab> TAB_SUPPLIER;
    private static net.minecraft.resources.ResourceKey<CreativeModeTab> TAB;

    public static void register() {
        if (!ALL.isEmpty()) {
            return;
        }
        TAB = net.minecraft.resources.ResourceKey.create(Registries.CREATIVE_MODE_TAB,
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Explainstone.MODID, "main"));
        TAB_SUPPLIER = TABS.register("main", () -> CreativeTabRegistry.create(
            Component.translatable("itemGroup.explainstone"),
            () -> new ItemStack(iconBlock())));
        for (SpeakerVariant variant : SpeakerVariant.ACTIVE) {
            // 四个变体共用同一套几何与判定，差异只在贴图
            block(variant.registryName, () -> new SpeakerBlock(props()));
        }
        SONGMELYN = block("songmelyn_block", () -> new SongmelynBlock(props()));

        SPEAKER_BE = BLOCK_ENTITIES.register("speaker", () -> {
            Block[] blocks = new Block[ALL.size()];
            for (int i = 0; i < blocks.length; i++) {
                blocks[i] = ALL.get(i).get();
            }
            return BlockEntityType.Builder.of(SpeakerTileEntity::new, blocks).build(null);
        });

        BLOCKS.register();
        ITEMS.register();
        BLOCK_ENTITIES.register();
        TABS.register();
    }

    public static List<RegistrySupplier<Block>> allBlocks() {
        return Collections.unmodifiableList(ALL);
    }

    /** 创造模式标签页图标用第一个启用的讲解石。 */
    public static Block iconBlock() {
        return ALL.get(0).get();
    }
}
