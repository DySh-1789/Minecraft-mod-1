package com.dysh.wintertale.registry;

import com.dysh.wintertale.WinterTaleMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, WinterTaleMod.MOD_ID);

    public static final RegistryObject<CreativeModeTab> WINTERTALE_TAB = CREATIVE_MODE_TABS.register(
            "wintertale_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.wintertale"))
                    .icon(() -> new ItemStack(ModBlocks.GIFT_BOX_RED.get()))
                    .displayItems((parameters, output) -> {
                        // Блоки и декор
                        output.accept(ModBlocks.GIFT_BOX_RED.get());
                        output.accept(ModBlocks.GIFT_BOX_BLUE.get());
                        output.accept(ModBlocks.GIFT_BOX_GOLD.get());
                        output.accept(ModBlocks.FESTIVE_STAR.get());
                        output.accept(ModBlocks.FESTIVE_GARLAND.get());
                        output.accept(ModBlocks.FESTIVE_SPRUCE_LEAVES.get());
                        output.accept(ModBlocks.FESTIVE_SPRUCE_SAPLING.get());
                        output.accept(ModBlocks.FROST_CRYSTAL_ORE.get());
                        output.accept(ModBlocks.DEEPSLATE_FROST_CRYSTAL_ORE.get());
                        output.accept(ModBlocks.FROST_CRYSTAL_BLOCK.get());

                        // Материалы
                        output.accept(ModItems.FROST_CRYSTAL.get());
                        output.accept(ModItems.WINTER_HEART.get());

                        // Зимняя еда и напитки
                        output.accept(ModItems.TANGERINE.get());
                        output.accept(ModItems.GINGERBREAD_COOKIE.get());
                        output.accept(ModItems.OLIVIER_SALAD.get());
                        output.accept(ModItems.FESTIVE_MUG.get());
                        output.accept(ModItems.HOT_COCOA.get());
                        output.accept(ModItems.SPICED_BERRY_PUNCH.get());

                        // Тёплая зимняя одежда
                        output.accept(ModItems.WINTER_HAT.get());
                        output.accept(ModItems.WINTER_COAT.get());
                        output.accept(ModItems.WINTER_LEGGINGS.get());
                        output.accept(ModItems.WINTER_BOOTS.get());

                        // Ледяное оружие и инструменты
                        output.accept(ModItems.FROST_SWORD.get());
                        output.accept(ModItems.FROST_PICKAXE.get());
                        output.accept(ModItems.FROST_AXE.get());
                        output.accept(ModItems.FROST_SHOVEL.get());
                        output.accept(ModItems.FROST_STAFF.get());

                        // Существа
                        output.accept(ModItems.FROST_SPIRIT_SPAWN_EGG.get());
                    })
                    .build()
    );

    private ModCreativeTabs() {
    }
}
