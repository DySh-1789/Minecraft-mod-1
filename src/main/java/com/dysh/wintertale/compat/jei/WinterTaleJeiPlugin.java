package com.dysh.wintertale.compat.jei;

import com.dysh.wintertale.WinterTaleMod;
import com.dysh.wintertale.registry.ModBlocks;
import com.dysh.wintertale.registry.ModItems;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Опциональная интеграция с Just Enough Items (JEI):
 * добавляет русские инфо-страницы для некрафтовых предметов и особых механик,
 * а также скрывает служебный предмет-снаряд frost_bolt из списка ингредиентов.
 */
@JeiPlugin
public class WinterTaleJeiPlugin implements IModPlugin {
    private static final ResourceLocation PLUGIN_UID =
            new ResourceLocation(WinterTaleMod.MOD_ID, "jei_plugin");

    @Override
    public ResourceLocation getPluginUid() {
        return PLUGIN_UID;
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addIngredientInfo(
                new ItemStack(ModItems.TANGERINE.get()),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei.wintertale.tangerine.info")
        );

        registration.addIngredientInfo(
                new ItemStack(ModItems.WINTER_HEART.get()),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei.wintertale.winter_heart.info")
        );

        registration.addIngredientInfo(
                List.of(
                        new ItemStack(ModItems.FROST_CRYSTAL.get()),
                        new ItemStack(ModBlocks.FROST_CRYSTAL_ORE.get()),
                        new ItemStack(ModBlocks.DEEPSLATE_FROST_CRYSTAL_ORE.get())
                ),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei.wintertale.frost_crystal.info")
        );

        registration.addIngredientInfo(
                List.of(
                        new ItemStack(ModBlocks.GIFT_BOX_RED.get()),
                        new ItemStack(ModBlocks.GIFT_BOX_BLUE.get()),
                        new ItemStack(ModBlocks.GIFT_BOX_GOLD.get())
                ),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei.wintertale.gift_box.info")
        );

        registration.addIngredientInfo(
                new ItemStack(ModItems.FROST_STAFF.get()),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei.wintertale.frost_staff.info")
        );

        registration.addIngredientInfo(
                List.of(
                        new ItemStack(ModItems.WINTER_HAT.get()),
                        new ItemStack(ModItems.WINTER_COAT.get()),
                        new ItemStack(ModItems.WINTER_LEGGINGS.get()),
                        new ItemStack(ModItems.WINTER_BOOTS.get())
                ),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei.wintertale.warm_armor.info")
        );

        registration.addIngredientInfo(
                List.of(
                        new ItemStack(ModItems.HOT_COCOA.get()),
                        new ItemStack(ModItems.SPICED_BERRY_PUNCH.get())
                ),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei.wintertale.warm_drinks.info")
        );
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
        jeiRuntime.getIngredientManager().removeIngredientsAtRuntime(
                VanillaTypes.ITEM_STACK,
                List.of(new ItemStack(ModItems.FROST_BOLT.get()))
        );
    }
}
