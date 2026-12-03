package com.dysh.wintertale.registry;

import com.dysh.wintertale.WinterTaleMod;
import com.dysh.wintertale.entity.FrostBoltEntity;
import com.dysh.wintertale.entity.FrostSpiritEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class ModEntities {
    public static final EntityType<FrostBoltEntity> FROST_BOLT = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            new ResourceLocation(WinterTaleMod.MOD_ID, "frost_bolt"),
            FabricEntityTypeBuilder.<FrostBoltEntity>create(MobCategory.MISC, FrostBoltEntity::new)
                    .dimensions(EntityDimensions.fixed(0.35F, 0.35F))
                    .trackRangeChunks(4)
                    .trackedUpdateRate(10)
                    .build()
    );

    public static final EntityType<FrostSpiritEntity> FROST_SPIRIT = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            new ResourceLocation(WinterTaleMod.MOD_ID, "frost_spirit"),
            FabricEntityTypeBuilder.create(MobCategory.MONSTER, FrostSpiritEntity::new)
                    .dimensions(EntityDimensions.fixed(0.75F, 1.85F))
                    .trackRangeChunks(8)
                    .build()
    );

    public static void register() {
        // Инициализация статических полей
    }

    private ModEntities() {
    }
}
