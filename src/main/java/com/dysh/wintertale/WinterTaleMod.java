package com.dysh.wintertale;

import com.dysh.wintertale.entity.FrostSpiritEntity;
import com.dysh.wintertale.registry.ModBlocks;
import com.dysh.wintertale.registry.ModCreativeTabs;
import com.dysh.wintertale.registry.ModEffects;
import com.dysh.wintertale.registry.ModEntities;
import com.dysh.wintertale.registry.ModItems;
import com.dysh.wintertale.worldgen.structure.ModStructures;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(WinterTaleMod.MOD_ID)
public class WinterTaleMod {
    public static final String MOD_ID = "wintertale";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public WinterTaleMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModEffects.EFFECTS.register(modEventBus);
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModEntities.ENTITY_TYPES.register(modEventBus);
        ModStructures.STRUCTURE_TYPES.register(modEventBus);
        ModStructures.STRUCTURE_PIECES.register(modEventBus);
        ModCreativeTabs.CREATIVE_MODE_TABS.register(modEventBus);

        modEventBus.addListener(this::onCommonSetup);
        modEventBus.addListener(this::registerEntityAttributes);
        modEventBus.addListener(this::registerSpawnPlacements);

        LOGGER.info("Зимняя Сказка ({}) инициализирована!", MOD_ID);
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            ComposterBlock.COMPOSTABLES.put(ModBlocks.FESTIVE_SPRUCE_LEAVES.get().asItem(), 0.3F);
            ComposterBlock.COMPOSTABLES.put(ModBlocks.FESTIVE_SPRUCE_SAPLING.get().asItem(), 0.3F);
            ComposterBlock.COMPOSTABLES.put(ModItems.TANGERINE.get(), 0.65F);
            ComposterBlock.COMPOSTABLES.put(ModItems.GINGERBREAD_COOKIE.get(), 0.85F);
        });
    }

    private void registerEntityAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.FROST_SPIRIT.get(), FrostSpiritEntity.createAttributes().build());
    }

    private void registerSpawnPlacements(SpawnPlacementRegisterEvent event) {
        event.register(
                ModEntities.FROST_SPIRIT.get(),
                SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                FrostSpiritEntity::checkFrostSpiritSpawnRules,
                SpawnPlacementRegisterEvent.Operation.REPLACE
        );
    }
}
