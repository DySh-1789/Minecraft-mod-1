package com.dysh.wintertale.worldgen.structure;

import com.mojang.serialization.Codec;
import net.minecraft.core.Direction;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;

import java.util.Optional;

public class SantaCabinStructure extends Structure {
    public static final Codec<SantaCabinStructure> CODEC = simpleCodec(SantaCabinStructure::new);

    public SantaCabinStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        return onTopOfChunkCenter(context, Heightmap.Types.WORLD_SURFACE_WG, builder -> generatePieces(builder, context));
    }

    private static void generatePieces(StructurePiecesBuilder builder, GenerationContext context) {
        int x = context.chunkPos().getMinBlockX();
        int z = context.chunkPos().getMinBlockZ();
        Direction orientation = Direction.Plane.HORIZONTAL.getRandomDirection(context.random());
        builder.addPiece(new SantaCabinPiece(x, 64, z, orientation));
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.SANTA_CABIN.get();
    }
}
