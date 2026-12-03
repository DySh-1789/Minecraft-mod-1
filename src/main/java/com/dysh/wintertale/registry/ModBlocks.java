package com.dysh.wintertale.registry;

import com.dysh.wintertale.WinterTaleMod;
import com.dysh.wintertale.block.FestiveGarlandBlock;
import com.dysh.wintertale.block.FestiveStarBlock;
import com.dysh.wintertale.block.GiftBoxBlock;
import com.dysh.wintertale.worldgen.FestiveSpruceTreeGrower;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public final class ModBlocks {
    public static final Block FROST_CRYSTAL_ORE = registerBlock(
            "frost_crystal_ore",
            new DropExperienceBlock(
                    BlockBehaviour.Properties.copy(Blocks.IRON_ORE)
                            .strength(3.0F, 3.0F)
                            .requiresCorrectToolForDrops()
                            .lightLevel(state -> 4),
                    UniformInt.of(2, 5)
            )
    );

    public static final Block DEEPSLATE_FROST_CRYSTAL_ORE = registerBlock(
            "deepslate_frost_crystal_ore",
            new DropExperienceBlock(
                    BlockBehaviour.Properties.copy(Blocks.DEEPSLATE_IRON_ORE)
                            .strength(4.5F, 3.0F)
                            .requiresCorrectToolForDrops()
                            .lightLevel(state -> 4),
                    UniformInt.of(3, 6)
            )
    );

    public static final Block FROST_CRYSTAL_BLOCK = registerBlock(
            "frost_crystal_block",
            new Block(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.ICE)
                            .strength(3.5F, 6.0F)
                            .sound(SoundType.AMETHYST)
                            .requiresCorrectToolForDrops()
                            .lightLevel(state -> 7)
            )
    );

    public static final Block FESTIVE_SPRUCE_LEAVES = registerBlock(
            "festive_spruce_leaves",
            new LeavesBlock(
                    BlockBehaviour.Properties.copy(Blocks.SPRUCE_LEAVES)
                            .lightLevel(state -> 8)
            )
    );

    public static final Block FESTIVE_SPRUCE_SAPLING = registerBlock(
            "festive_spruce_sapling",
            new SaplingBlock(
                    new FestiveSpruceTreeGrower(),
                    BlockBehaviour.Properties.copy(Blocks.SPRUCE_SAPLING)
                            .lightLevel(state -> 4)
            )
    );

    public static final Block FESTIVE_GARLAND = registerBlock(
            "festive_garland",
            new FestiveGarlandBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_YELLOW)
                            .noCollission()
                            .noOcclusion()
                            .instabreak()
                            .pushReaction(PushReaction.DESTROY)
                            .sound(SoundType.GLASS)
                            .lightLevel(state -> 12)
            )
    );

    public static final Block FESTIVE_STAR = registerBlock(
            "festive_star",
            new FestiveStarBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.GOLD)
                            .strength(0.5F)
                            .sound(SoundType.AMETHYST)
                            .noOcclusion()
                            .pushReaction(PushReaction.DESTROY)
                            .lightLevel(state -> 15)
            )
    );

    public static final Block GIFT_BOX_RED = registerBlock(
            "gift_box_red",
            new GiftBoxBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_RED)
                            .strength(0.6F)
                            .sound(SoundType.WOOL)
                            .noOcclusion()
                            .pushReaction(PushReaction.DESTROY),
                    new ResourceLocation(WinterTaleMod.MOD_ID, "gameplay/gift_loot")
            )
    );

    public static final Block GIFT_BOX_BLUE = registerBlock(
            "gift_box_blue",
            new GiftBoxBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_BLUE)
                            .strength(0.6F)
                            .sound(SoundType.WOOL)
                            .noOcclusion()
                            .pushReaction(PushReaction.DESTROY),
                    new ResourceLocation(WinterTaleMod.MOD_ID, "gameplay/gift_loot")
            )
    );

    public static final Block GIFT_BOX_GOLD = registerBlock(
            "gift_box_gold",
            new GiftBoxBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.GOLD)
                            .strength(0.8F)
                            .sound(SoundType.WOOL)
                            .noOcclusion()
                            .pushReaction(PushReaction.DESTROY)
                            .lightLevel(state -> 6),
                    new ResourceLocation(WinterTaleMod.MOD_ID, "gameplay/gold_gift_loot")
            )
    );

    private static <T extends Block> T registerBlock(String name, T block) {
        ResourceLocation id = new ResourceLocation(WinterTaleMod.MOD_ID, name);
        T registered = Registry.register(BuiltInRegistries.BLOCK, id, block);
        Registry.register(BuiltInRegistries.ITEM, id, new BlockItem(registered, new Item.Properties()));
        return registered;
    }

    public static void register() {
        // Инициализация статических полей
    }

    private ModBlocks() {
    }
}
