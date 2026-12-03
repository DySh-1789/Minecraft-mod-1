package com.dysh.wintertale;

import com.dysh.wintertale.entity.FrostSpiritEntity;
import com.dysh.wintertale.item.WarmWinterArmorItem;
import com.dysh.wintertale.registry.ModBlocks;
import com.dysh.wintertale.registry.ModCreativeTabs;
import com.dysh.wintertale.registry.ModEffects;
import com.dysh.wintertale.registry.ModEntities;
import com.dysh.wintertale.registry.ModItems;
import com.dysh.wintertale.worldgen.structure.ModStructures;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.registry.CompostingChanceRegistry;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.minecraft.core.BlockSource;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class WinterTaleMod implements ModInitializer {
    public static final String MOD_ID = "wintertale";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final TagKey<Biome> COLD_BIOMES = TagKey.create(
            Registries.BIOME,
            new ResourceLocation(MOD_ID, "cold_biomes")
    );

    private static final ResourceKey<PlacedFeature> FROST_CRYSTAL_ORE_PLACED = ResourceKey.create(
            Registries.PLACED_FEATURE,
            new ResourceLocation(MOD_ID, "frost_crystal_ore")
    );

    private static final ResourceKey<PlacedFeature> FESTIVE_SPRUCE_TREE_PLACED = ResourceKey.create(
            Registries.PLACED_FEATURE,
            new ResourceLocation(MOD_ID, "festive_spruce_tree")
    );

    @Override
    public void onInitialize() {
        ModEffects.register();
        ModBlocks.register();
        ModEntities.register();
        ModItems.register();
        ModStructures.register();
        ModCreativeTabs.register();

        registerEntityBehavior();
        registerWorldgen();
        registerBlockInteractions();
        registerTickEvents();

        LOGGER.info("Зимняя Сказка ({}, Fabric) инициализирована!", MOD_ID);
    }

    private static void registerEntityBehavior() {
        FabricDefaultAttributeRegistry.register(ModEntities.FROST_SPIRIT, FrostSpiritEntity.createAttributes());
        SpawnPlacements.register(
                ModEntities.FROST_SPIRIT,
                SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                FrostSpiritEntity::checkFrostSpiritSpawnRules
        );
    }

    private static void registerWorldgen() {
        BiomeModifications.addFeature(
                BiomeSelectors.tag(COLD_BIOMES),
                GenerationStep.Decoration.UNDERGROUND_ORES,
                FROST_CRYSTAL_ORE_PLACED
        );
        BiomeModifications.addFeature(
                BiomeSelectors.tag(COLD_BIOMES),
                GenerationStep.Decoration.VEGETAL_DECORATION,
                FESTIVE_SPRUCE_TREE_PLACED
        );
        BiomeModifications.addSpawn(
                BiomeSelectors.tag(COLD_BIOMES),
                MobCategory.MONSTER,
                ModEntities.FROST_SPIRIT,
                20,
                1,
                2
        );
    }

    private static void registerBlockInteractions() {
        FlammableBlockRegistry.getDefaultInstance().add(ModBlocks.FESTIVE_SPRUCE_LEAVES, 30, 60);

        CompostingChanceRegistry.INSTANCE.add(ModBlocks.FESTIVE_SPRUCE_LEAVES.asItem(), 0.3F);
        CompostingChanceRegistry.INSTANCE.add(ModBlocks.FESTIVE_SPRUCE_SAPLING.asItem(), 0.3F);
        CompostingChanceRegistry.INSTANCE.add(ModItems.TANGERINE, 0.65F);
        CompostingChanceRegistry.INSTANCE.add(ModItems.GINGERBREAD_COOKIE, 0.85F);

        DispenserBlock.registerBehavior(ModItems.FROST_SPIRIT_SPAWN_EGG, new DefaultDispenseItemBehavior() {
            @Override
            public ItemStack execute(BlockSource source, ItemStack stack) {
                Direction direction = source.getBlockState().getValue(DispenserBlock.FACING);
                EntityType<?> entityType = ((SpawnEggItem) stack.getItem()).getType(stack.getTag());
                try {
                    entityType.spawn(
                            source.getLevel(),
                            stack,
                            null,
                            source.getPos().relative(direction),
                            MobSpawnType.DISPENSER,
                            direction != Direction.UP,
                            false
                    );
                } catch (Exception e) {
                    LOGGER.error("Ошибка при спавне Ледяного стража из раздатчика в позиции {}", source.getPos(), e);
                    return ItemStack.EMPTY;
                }
                stack.shrink(1);
                source.getLevel().gameEvent(null, GameEvent.ENTITY_PLACE, source.getPos());
                return stack;
            }
        });
    }

    private static void registerTickEvents() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            List<ServerPlayer> players = server.getPlayerList().getPlayers();
            for (int i = 0, size = players.size(); i < size; i++) {
                WarmWinterArmorItem.tickWarmArmor(players.get(i));
            }
        });
    }
}
