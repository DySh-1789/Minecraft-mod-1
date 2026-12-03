package com.dysh.wintertale.registry;

import com.dysh.wintertale.WinterTaleMod;
import com.dysh.wintertale.entity.FrostBoltEntity;
import com.dysh.wintertale.entity.FrostSpiritEntity;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class ModEntities {
    public static final EntityType<FrostBoltEntity> FROST_BOLT = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            new ResourceLocation(WinterTaleMod.MOD_ID, "frost_bolt"),
            EntityType.Builder.<FrostBoltEntity>of(FrostBoltEntity::new, MobCategory.MISC)
                    .sized(0.35F, 0.35F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("frost_bolt")
    );

    public static final EntityType<FrostSpiritEntity> FROST_SPIRIT = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            new ResourceLocation(WinterTaleMod.MOD_ID, "frost_spirit"),
            EntityType.Builder.of(FrostSpiritEntity::new, MobCategory.MONSTER)
                    .sized(0.75F, 1.85F)
                    .clientTrackingRange(8)
                    .build("frost_spirit")
    );

    public static void register() {
        // Инициализация статических полей
    }

    private ModEntities() {
    }
}
