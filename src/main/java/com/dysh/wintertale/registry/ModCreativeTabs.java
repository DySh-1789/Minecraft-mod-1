package com.dysh.wintertale.registry;

import com.dysh.wintertale.WinterTaleMod;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public final class ModCreativeTabs {
    public static final CreativeModeTab WINTERTALE_TAB = Registry.register(
            BuiltInRegistries.CREATIVE_MODE_TAB,
            new ResourceLocation(WinterTaleMod.MOD_ID, "wintertale_tab"),
            FabricItemGroup.builder()
                    .title(Component.translatable("itemGroup.wintertale"))
                    .icon(() -> new ItemStack(ModBlocks.GIFT_BOX_RED))
                    .displayItems((parameters, output) -> {
                        // Блоки и декор
                        output.accept(ModBlocks.GIFT_BOX_RED);
                        output.accept(ModBlocks.GIFT_BOX_BLUE);
                        output.accept(ModBlocks.GIFT_BOX_GOLD);
                        output.accept(ModBlocks.FESTIVE_STAR);
                        output.accept(ModBlocks.FESTIVE_GARLAND);
                        output.accept(ModBlocks.FESTIVE_SPRUCE_LEAVES);
                        output.accept(ModBlocks.FESTIVE_SPRUCE_SAPLING);
                        output.accept(ModBlocks.FROST_CRYSTAL_ORE);
                        output.accept(ModBlocks.DEEPSLATE_FROST_CRYSTAL_ORE);
                        output.accept(ModBlocks.FROST_CRYSTAL_BLOCK);

                        // Материалы
                        output.accept(ModItems.FROST_CRYSTAL);
                        output.accept(ModItems.WINTER_HEART);

                        // Зимняя еда и напитки
                        output.accept(ModItems.TANGERINE);
                        output.accept(ModItems.GINGERBREAD_COOKIE);
                        output.accept(ModItems.OLIVIER_SALAD);
                        output.accept(ModItems.FESTIVE_MUG);
                        output.accept(ModItems.HOT_COCOA);
                        output.accept(ModItems.SPICED_BERRY_PUNCH);

                        // Тёплая зимняя одежда
                        output.accept(ModItems.WINTER_HAT);
                        output.accept(ModItems.WINTER_COAT);
                        output.accept(ModItems.WINTER_LEGGINGS);
                        output.accept(ModItems.WINTER_BOOTS);

                        // Ледяное оружие и инструменты
                        output.accept(ModItems.FROST_SWORD);
                        output.accept(ModItems.FROST_PICKAXE);
                        output.accept(ModItems.FROST_AXE);
                        output.accept(ModItems.FROST_SHOVEL);
                        output.accept(ModItems.FROST_STAFF);

                        // Существа
                        output.accept(ModItems.FROST_SPIRIT_SPAWN_EGG);
                    })
                    .build()
    );

    public static void register() {
        // Инициализация статических полей
    }

    private ModCreativeTabs() {
    }
}
