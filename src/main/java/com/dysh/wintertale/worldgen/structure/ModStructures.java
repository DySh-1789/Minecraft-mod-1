package com.dysh.wintertale.worldgen.structure;

import com.dysh.wintertale.WinterTaleMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;

public final class ModStructures {
    public static final StructureType<SantaCabinStructure> SANTA_CABIN = Registry.register(
            BuiltInRegistries.STRUCTURE_TYPE,
            new ResourceLocation(WinterTaleMod.MOD_ID, "santa_cabin"),
            () -> SantaCabinStructure.CODEC
    );

    public static final StructureType<FrostShrineStructure> FROST_SHRINE = Registry.register(
            BuiltInRegistries.STRUCTURE_TYPE,
            new ResourceLocation(WinterTaleMod.MOD_ID, "frost_shrine"),
            () -> FrostShrineStructure.CODEC
    );

    public static final StructurePieceType SANTA_CABIN_PIECE = Registry.register(
            BuiltInRegistries.STRUCTURE_PIECE,
            new ResourceLocation(WinterTaleMod.MOD_ID, "santa_cabin_piece"),
            (StructurePieceType.ContextlessType) SantaCabinPiece::new
    );

    public static final StructurePieceType FROST_SHRINE_PIECE = Registry.register(
            BuiltInRegistries.STRUCTURE_PIECE,
            new ResourceLocation(WinterTaleMod.MOD_ID, "frost_shrine_piece"),
            (StructurePieceType.ContextlessType) FrostShrinePiece::new
    );

    public static void register() {
        // Инициализация статических полей
    }

    private ModStructures() {
    }
}
