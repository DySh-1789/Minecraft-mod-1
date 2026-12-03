package com.dysh.wintertale.item;

import com.dysh.wintertale.registry.ModItems;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/**
 * Горячий зимний напиток: пьётся из кружки, снимает обморожение и обычное замедление, возвращает пустую кружку.
 */
public class WarmDrinkItem extends Item {
    public WarmDrinkItem(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (!level.isClientSide()) {
            if (entity.getTicksFrozen() > 0) {
                entity.setTicksFrozen(0);
            }
            MobEffectInstance slowness = entity.getEffect(MobEffects.MOVEMENT_SLOWDOWN);
            if (slowness != null && slowness.getAmplifier() <= 2) {
                entity.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
            }
        }

        if (entity instanceof Player player && player.getAbilities().instabuild) {
            return result;
        }

        ItemStack emptyMug = new ItemStack(ModItems.FESTIVE_MUG.get());
        if (result.isEmpty()) {
            return emptyMug;
        }
        if (entity instanceof Player player && !level.isClientSide()) {
            if (!player.getInventory().add(emptyMug)) {
                player.drop(emptyMug, false);
            }
        }
        return result;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 32;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public SoundEvent getDrinkingSound() {
        return SoundEvents.GENERIC_DRINK;
    }

    @Override
    public SoundEvent getEatingSound() {
        return SoundEvents.GENERIC_DRINK;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return ItemUtils.startUsingInstantly(level, player, hand);
    }
}
