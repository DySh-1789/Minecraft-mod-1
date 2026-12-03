package com.dysh.wintertale.worldgen.structure;

import com.dysh.wintertale.WinterTaleMod;
import com.dysh.wintertale.entity.FrostSpiritEntity;
import com.dysh.wintertale.registry.ModBlocks;
import com.dysh.wintertale.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.ScatteredFeaturePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraftforge.event.ForgeEventFactory;

/**
 * Программная генерация Ледяного святилища:
 * ледяной алтарь с колоннами из плотного льда, открытым сводом,
 * залежами морозных кристаллов, сундуком сокровищ и Ледяным стражем.
 */
public class FrostShrinePiece extends ScatteredFeaturePiece {
    public static final int WIDTH = 9;
    public static final int HEIGHT = 10;
    public static final int DEPTH = 9;

    public static final ResourceLocation CHEST_LOOT =
            new ResourceLocation(WinterTaleMod.MOD_ID, "chests/frost_shrine");

    private static final int[][] CORNERS = {{1, 1}, {7, 1}, {1, 7}, {7, 7}};

    private boolean spawnedGuardian;

    public FrostShrinePiece(int x, int y, int z, Direction orientation) {
        super(ModStructures.FROST_SHRINE_PIECE.get(), x, y, z, WIDTH, HEIGHT, DEPTH, orientation);
    }

    public FrostShrinePiece(CompoundTag tag) {
        super(ModStructures.FROST_SHRINE_PIECE.get(), tag);
        this.spawnedGuardian = tag.getBoolean("SpawnedGuardian");
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        super.addAdditionalSaveData(context, tag);
        tag.putBoolean("SpawnedGuardian", this.spawnedGuardian);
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

        BlockState packedIce = Blocks.PACKED_ICE.defaultBlockState();
        BlockState blueIce = Blocks.BLUE_ICE.defaultBlockState();
        BlockState snowBlock = Blocks.SNOW_BLOCK.defaultBlockState();
        BlockState crystalBlock = ModBlocks.FROST_CRYSTAL_BLOCK.get().defaultBlockState();
        BlockState crystalOre = ModBlocks.FROST_CRYSTAL_ORE.get().defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        // Очищаем пространство внутри беседки
        this.generateBox(level, box, 0, 1, 0, 8, 9, 8, air, air, false);

        // Фундамент (y = -1 и ниже) + цельная ледяная платформа (y = 0) со снежным обрамлением
        for (int x = 0; x <= 8; x++) {
            for (int z = 0; z <= 8; z++) {
                this.fillColumnDown(level, packedIce, x, -1, z, box);
            }
        }
        this.generateBox(level, box, 0, 0, 0, 8, 0, 8, packedIce, packedIce, false);
        this.generateBox(level, box, 1, 0, 1, 7, 0, 7, snowBlock, snowBlock, false);
        this.generateBox(level, box, 2, 0, 2, 6, 0, 6, packedIce, packedIce, false);

        // Вкрапления руды морозного кристалла в основании
        this.placeBlock(level, crystalOre, 2, 0, 2, box);
        this.placeBlock(level, crystalOre, 6, 0, 2, box);
        this.placeBlock(level, crystalOre, 2, 0, 6, box);
        this.placeBlock(level, crystalOre, 6, 0, 6, box);

        // Четыре ледяные колонны по углам
        for (int[] corner : CORNERS) {
            for (int y = 1; y <= 6; y++) {
                this.placeBlock(level, y == 3 ? blueIce : packedIce, corner[0], y, corner[1], box);
            }
        }

        // Открытый ступенчатый ледяной купол (y = 6..8) + звезда на вершине (y = 9)
        this.generateBox(level, box, 1, 6, 1, 7, 6, 7, packedIce, packedIce, false);
        this.generateBox(level, box, 2, 6, 2, 6, 6, 6, air, air, false);

        this.generateBox(level, box, 2, 7, 2, 6, 7, 6, snowBlock, snowBlock, false);
        this.generateBox(level, box, 3, 7, 3, 5, 7, 5, packedIce, packedIce, false);

        this.generateBox(level, box, 3, 8, 3, 5, 8, 5, blueIce, blueIce, false);
        this.placeBlock(level, crystalBlock, 4, 8, 4, box);
        this.placeBlock(level, ModBlocks.FESTIVE_STAR.get().defaultBlockState(), 4, 9, 4, box);

        // Центральный алтарь и сундук с сокровищами
        this.placeBlock(level, blueIce, 4, 1, 4, box);
        this.placeBlock(level, crystalBlock, 4, 2, 4, box);
        this.createChest(level, box, random, 4, 1, 3, CHEST_LOOT);

        // Спавн Ледяного стража (однократно, с сохранением флага в NBT и привязкой к святилищу)
        BlockPos guardianPos = this.getWorldPos(4, 1, 5);
        if (!this.spawnedGuardian && box.isInside(guardianPos)) {
            this.spawnedGuardian = true;
            FrostSpiritEntity guardian = ModEntities.FROST_SPIRIT.get().create(level.getLevel());
            if (guardian != null) {
                guardian.setPersistenceRequired();
                guardian.restrictTo(guardianPos, 12);
                guardian.moveTo(
                        guardianPos.getX() + 0.5D,
                        guardianPos.getY(),
                        guardianPos.getZ() + 0.5D,
                        0.0F,
                        0.0F
                );
                ForgeEventFactory.onFinalizeSpawn(
                        guardian,
                        level,
                        level.getCurrentDifficultyAt(guardianPos),
                        MobSpawnType.STRUCTURE,
                        null,
                        null
                );
                level.addFreshEntityWithPassengers(guardian);
            }
        }
    }
}
