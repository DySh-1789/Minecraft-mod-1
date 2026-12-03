package com.dysh.wintertale.item;

import com.dysh.wintertale.registry.ModEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;

public final class ModFoods {
    public static final FoodProperties TANGERINE = new FoodProperties.Builder()
            .nutrition(3)
            .saturationMod(0.4F)
            .fast()
            .effect(() -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100, 0), 1.0F)
            .build();

    public static final FoodProperties GINGERBREAD_COOKIE = new FoodProperties.Builder()
            .nutrition(4)
            .saturationMod(0.5F)
            .effect(() -> new MobEffectInstance(MobEffects.DIG_SPEED, 300, 0), 1.0F)
            .build();

    public static final FoodProperties OLIVIER_SALAD = new FoodProperties.Builder()
            .nutrition(10)
            .saturationMod(0.9F)
            .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 200, 0), 1.0F)
            .effect(() -> new MobEffectInstance(MobEffects.ABSORPTION, 600, 0), 1.0F)
            .build();

    public static final FoodProperties HOT_COCOA = new FoodProperties.Builder()
            .nutrition(4)
            .saturationMod(0.6F)
            .alwaysEat()
            .effect(() -> new MobEffectInstance(ModEffects.WARMTH.get(), 3600, 0), 1.0F)
            .build();

    public static final FoodProperties SPICED_BERRY_PUNCH = new FoodProperties.Builder()
            .nutrition(5)
            .saturationMod(0.7F)
            .alwaysEat()
            .effect(() -> new MobEffectInstance(ModEffects.WARMTH.get(), 4800, 1), 1.0F)
            .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 600, 0), 1.0F)
            .build();

    private ModFoods() {
    }
}
