package com.dysh.wintertale.worldgen.structure;

import com.dysh.wintertale.WinterTaleMod;
import com.dysh.wintertale.block.FestiveGarlandBlock;
import com.dysh.wintertale.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.ScatteredFeaturePiece;

/**
 * Программная генерация уютного Домика Деда Мороза:
 * сруб из ели, герметичная заснеженная крыша, камин, гирлянды,
 * наряженная ёлка со звездой, подарки и праздничный сундук.
 */
public class SantaCabinPiece extends ScatteredFeaturePiece {
    public static final int WIDTH = 11;
    public static final int HEIGHT = 11;
    public static final int DEPTH = 11;

    public static final ResourceLocation CHEST_LOOT =
            new ResourceLocation(WinterTaleMod.MOD_ID, "chests/santa_cabin");

    public SantaCabinPiece(int x, int y, int z, Direction orientation) {
        super(ModStructures.SANTA_CABIN_PIECE.get(), x, y, z, WIDTH, HEIGHT, DEPTH, orientation);
    }

    public SantaCabinPiece(CompoundTag tag) {
        super(ModStructures.SANTA_CABIN_PIECE.get(), tag);
    }

    @Override
    public void postProcess(
            WorldGenLevel level,
            StructureManager structureManager,
            ChunkGenerator generator,
            RandomSource random,
            BoundingBox box,
            ChunkPos chunkPos,
            BlockPos pos
    ) {
        if (!this.updateAverageGroundHeight(level, box, 0)) {
            return;
        }

        BlockState log = Blocks.SPRUCE_LOG.defaultBlockState();
        BlockState planks = Blocks.SPRUCE_PLANKS.defaultBlockState();
        BlockState cobble = Blocks.COBBLESTONE.defaultBlockState();
        BlockState bricks = Blocks.BRICKS.defaultBlockState();
        BlockState glass = Blocks.GLASS_PANE.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState snowLayer = Blocks.SNOW.defaultBlockState();
        BlockState redCarpet = Blocks.RED_CARPET.defaultBlockState();
        BlockState festiveLeaves = ModBlocks.FESTIVE_SPRUCE_LEAVES.get().defaultBlockState()
                .setValue(LeavesBlock.PERSISTENT, true);

        // Фундамент до земли
        for (int x = 1; x <= 9; x++) {
            for (int z = 1; z <= 9; z++) {
                this.fillColumnDown(level, cobble, x, 0, z, box);
            }
        }

        // Очищаем внутренний объём и площадку перед входом
        this.generateBox(level, box, 1, 1, 1, 9, 8, 9, air, air, false);
        this.generateBox(level, box, 4, 1, 0, 6, 3, 0, air, air, false);

        // Пол из еловых досок и каменная окантовка
        this.generateBox(level, box, 1, 0, 1, 9, 0, 9, cobble, planks, false);

        // Стены (y = 1..4)
        this.generateBox(level, box, 1, 1, 1, 9, 4, 9, planks, air, false);

        // Угловые брёвна
        for (int y = 1; y <= 5; y++) {
            this.placeBlock(level, log, 1, y, 1, box);
            this.placeBlock(level, log, 9, y, 1, box);
            this.placeBlock(level, log, 1, y, 9, box);
            this.placeBlock(level, log, 9, y, 9, box);
        }

        // Окна сбоку и спереди
        for (int y = 2; y <= 3; y++) {
            this.placeBlock(level, glass, 3, y, 1, box);
            this.placeBlock(level, glass, 7, y, 1, box);
            this.placeBlock(level, glass, 1, y, 4, box);
            this.placeBlock(level, glass, 1, y, 6, box);
            this.placeBlock(level, glass, 9, y, 4, box);
            this.placeBlock(level, glass, 9, y, 6, box);
        }

        // Входная дверь (z = 1, x = 5) + порог
        BlockState doorBase = Blocks.SPRUCE_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.SOUTH);
        this.placeBlock(level, doorBase.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER), 5, 1, 1, box);
        this.placeBlock(level, doorBase.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER), 5, 2, 1, box);
        this.placeBlock(level, planks, 5, 0, 0, box);
        this.fillColumnDown(level, cobble, 5, -1, 0, box);

        // Гирлянды на фасаде
        BlockState frontGarland = ModBlocks.FESTIVE_GARLAND.get().defaultBlockState()
                .setValue(FestiveGarlandBlock.FACING, Direction.NORTH);
        this.placeBlock(level, frontGarland, 3, 4, 0, box);
        this.placeBlock(level, frontGarland, 5, 4, 0, box);
        this.placeBlock(level, frontGarland, 7, 4, 0, box);

        // Двускатная крыша + герметичный конёк (x = 5) + снежный покров
        for (int step = 0; step <= 4; step++) {
            int y = 5 + step;
            int minX = step;
            int maxX = 10 - step;
            for (int z = 0; z <= 10; z++) {
                this.placeBlock(level, planks, minX, y, z, box);
                this.placeBlock(level, planks, maxX, y, z, box);
                this.placeBlock(level, snowLayer, minX, y + 1, z, box);
                this.placeBlock(level, snowLayer, maxX, y + 1, z, box);
            }
            // Фронтоны спереди и сзади
            if (minX + 1 <= maxX - 1) {
                this.generateBox(level, box, minX + 1, y, 1, maxX - 1, y, 1, planks, planks, false);
                this.generateBox(level, box, minX + 1, y, 9, maxX - 1, y, 9, planks, planks, false);
            }
        }
        // Центральный конёк крыши (x = 5, y = 9) и снег сверху (y = 10)
        for (int z = 0; z <= 10; z++) {
            this.placeBlock(level, planks, 5, 9, z, box);
            this.placeBlock(level, snowLayer, 5, 10, z, box);
        }

        // Камин у задней стены (x = 4..6, z = 8..9) с кирпичным основанием и дымоходом
        this.placeBlock(level, bricks, 5, 0, 8, box);
        for (int y = 1; y <= 4; y++) {
            this.placeBlock(level, bricks, 4, y, 8, box);
            this.placeBlock(level, bricks, 6, y, 8, box);
            this.placeBlock(level, bricks, 5, y, 9, box);
        }
        this.placeBlock(level, bricks, 5, 3, 8, box);
        this.placeBlock(level, bricks, 5, 4, 8, box);
        this.placeBlock(level, Blocks.CAMPFIRE.defaultBlockState(), 5, 1, 8, box);
        for (int y = 5; y <= 10; y++) {
            this.placeBlock(level, bricks, 5, y, 8, box);
        }

        // Красный ковёр в центре комнаты (x = 5..6, z = 3..6 — не пересекается с ёлкой)
        this.generateBox(level, box, 5, 1, 3, 6, 1, 6, redCarpet, redCarpet, false);

        // Наряженная новогодняя ёлка (центр x = 3, z = 6 — без пересечения со стенами и камином)
        this.placeBlock(level, log, 3, 1, 6, box);
        this.placeBlock(level, log, 3, 2, 6, box);
        this.placeBlock(level, log, 3, 3, 6, box);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) {
                    continue;
                }
                this.placeBlock(level, festiveLeaves, 3 + dx, 2, 6 + dz, box);
            }
        }
        this.placeBlock(level, festiveLeaves, 3, 3, 5, box);
        this.placeBlock(level, festiveLeaves, 3, 3, 7, box);
        this.placeBlock(level, festiveLeaves, 2, 3, 6, box);
        this.placeBlock(level, festiveLeaves, 4, 3, 6, box);
        this.placeBlock(level, festiveLeaves, 3, 4, 6, box);
        this.placeBlock(level, ModBlocks.FESTIVE_STAR.get().defaultBlockState(), 3, 5, 6, box);

        // Подарочные коробки под ёлкой
        this.placeBlock(level, ModBlocks.GIFT_BOX_RED.get().defaultBlockState(), 2, 1, 5, box);
        this.placeBlock(level, ModBlocks.GIFT_BOX_BLUE.get().defaultBlockState(), 2, 1, 6, box);
        this.placeBlock(level, ModBlocks.GIFT_BOX_GOLD.get().defaultBlockState(), 2, 1, 7, box);

        // Праздничный сундук с лутом справа (x = 8, z = 7)
        this.createChest(level, box, random, 8, 1, 7, CHEST_LOOT);

        // Верстак и фонарь на цепи от конька крыши
        this.placeBlock(level, Blocks.CRAFTING_TABLE.defaultBlockState(), 8, 1, 3, box);
        for (int y = 6; y <= 8; y++) {
            this.placeBlock(level, Blocks.CHAIN.defaultBlockState(), 5, y, 5, box);
        }
        this.placeBlock(level, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true), 5, 5, 5, box);
    }
}
