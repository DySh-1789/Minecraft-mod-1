package com.dysh.wintertale.registry;

import com.dysh.wintertale.WinterTaleMod;
import com.dysh.wintertale.entity.FrostBoltEntity;
import com.dysh.wintertale.entity.FrostSpiritEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, WinterTaleMod.MOD_ID);

    public static final RegistryObject<EntityType<FrostBoltEntity>> FROST_BOLT =
            ENTITY_TYPES.register("frost_bolt", () -> EntityType.Builder
                    .<FrostBoltEntity>of(FrostBoltEntity::new, MobCategory.MISC)
                    .sized(0.35F, 0.35F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("frost_bolt"));

    public static final RegistryObject<EntityType<FrostSpiritEntity>> FROST_SPIRIT =
            ENTITY_TYPES.register("frost_spirit", () -> EntityType.Builder
                    .of(FrostSpiritEntity::new, MobCategory.MONSTER)
                    .sized(0.75F, 1.85F)
                    .clientTrackingRange(8)
                    .build("frost_spirit"));

    private ModEntities() {
    }
}
