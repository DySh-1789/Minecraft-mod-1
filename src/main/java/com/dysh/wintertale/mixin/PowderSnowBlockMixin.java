package com.dysh.wintertale.mixin;

import com.dysh.wintertale.registry.ModItems;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.PowderSnowBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Позволяет ходить по рыхлому снегу в валенках (winter_boots), как в кожаных ботинках.
 */
@Mixin(PowderSnowBlock.class)
public abstract class PowderSnowBlockMixin {
    @Inject(method = "canEntityWalkOnPowderSnow", at = @At("RETURN"), cancellable = true)
    private static void wintertale$allowWinterBoots(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue()
                && entity instanceof LivingEntity living
                && living.getItemBySlot(EquipmentSlot.FEET).is(ModItems.WINTER_BOOTS)) {
            cir.setReturnValue(true);
        }
    }
}
