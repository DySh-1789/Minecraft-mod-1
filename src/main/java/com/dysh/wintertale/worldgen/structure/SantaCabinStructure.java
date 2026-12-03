package com.dysh.wintertale.worldgen.structure;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

import java.util.Optional;

public class SantaCabinStructure extends Structure {
    public static final Codec<SantaCabinStructure> CODEC = simpleCodec(SantaCabinStructure::new);

    public SantaCabinStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int minX = context.chunkPos().getMinBlockX();
        int minZ = context.chunkPos().getMinBlockZ();
        int w = SantaCabinPiece.WIDTH - 1;
        int d = SantaCabinPiece.DEPTH - 1;

        int[][] samples = {
                {minX, minZ},
                {minX + w, minZ},
                {minX, minZ + d},
                {minX + w, minZ + d},
                {minX + w / 2, minZ + d / 2}
        };

        int seaLevel = context.chunkGenerator().getSeaLevel();
        int minY = Integer.MAX_VALUE;
        int maxY = Integer.MIN_VALUE;
        int sumY = 0;

        for (int[] pt : samples) {
            int surface = context.chunkGenerator().getFirstOccupiedHeight(
                    pt[0], pt[1], Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
            int oceanFloor = context.chunkGenerator().getFirstOccupiedHeight(
                    pt[0], pt[1], Heightmap.Types.OCEAN_FLOOR_WG, context.heightAccessor(), context.randomState());

            // Отклоняем воду и участки ниже уровня моря
            if (oceanFloor < surface || surface < seaLevel) {
                return Optional.empty();
            }
            minY = Math.min(minY, surface);
            maxY = Math.max(maxY, surface);
            sumY += surface;
        }

        // Отклоняем слишком крутые склоны и обрывы
        if (maxY - minY > 4) {
            return Optional.empty();
        }

        int avgY = sumY / samples.length;
        Direction orientation = Direction.Plane.HORIZONTAL.getRandomDirection(context.random());
        return Optional.of(new GenerationStub(
                new BlockPos(minX + w / 2, avgY, minZ + d / 2),
                builder -> builder.addPiece(new SantaCabinPiece(minX, avgY, minZ, orientation))
        ));
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.SANTA_CABIN.get();
    }
}
