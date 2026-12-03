package com.dysh.wintertale.mixin;

import com.dysh.wintertale.registry.ModItems;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.PowderSnowBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Позволяет ходить по рыхлому снегу в валенках (winter_boots), как в кожаных ботинках.
 */
@Mixin(PowderSnowBlock.class)
public abstract class PowderSnowBlockMixin {
    @WrapOperation(
            method = "canEntityWalkOnPowderSnow",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z")
    )
    private static boolean wintertale$allowWinterBoots(ItemStack instance, Item item, Operation<Boolean> original) {
        return original.call(instance, item) || instance.is(ModItems.WINTER_BOOTS);
    }
}
