package com.dysh.wintertale.worldgen.structure;

import com.dysh.wintertale.WinterTaleMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModStructures {
    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_TYPE, WinterTaleMod.MOD_ID);

    public static final DeferredRegister<StructurePieceType> STRUCTURE_PIECES =
            DeferredRegister.create(Registries.STRUCTURE_PIECE, WinterTaleMod.MOD_ID);

    public static final RegistryObject<StructureType<SantaCabinStructure>> SANTA_CABIN =
            STRUCTURE_TYPES.register("santa_cabin", () -> () -> SantaCabinStructure.CODEC);

    public static final RegistryObject<StructureType<FrostShrineStructure>> FROST_SHRINE =
            STRUCTURE_TYPES.register("frost_shrine", () -> () -> FrostShrineStructure.CODEC);

    public static final RegistryObject<StructurePieceType> SANTA_CABIN_PIECE =
            STRUCTURE_PIECES.register("santa_cabin_piece", () -> (StructurePieceType.ContextlessType) SantaCabinPiece::new);

    public static final RegistryObject<StructurePieceType> FROST_SHRINE_PIECE =
            STRUCTURE_PIECES.register("frost_shrine_piece", () -> (StructurePieceType.ContextlessType) FrostShrinePiece::new);

    private ModStructures() {
    }
}
