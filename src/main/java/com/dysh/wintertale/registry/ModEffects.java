package com.dysh.wintertale.registry;

import com.dysh.wintertale.WinterTaleMod;
import com.dysh.wintertale.effect.WarmthEffect;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;

public final class ModEffects {
    public static final MobEffect WARMTH = new WarmthEffect();

    public static void register() {
        Registry.register(
                BuiltInRegistries.MOB_EFFECT,
                new ResourceLocation(WinterTaleMod.MOD_ID, "warmth"),
                WARMTH
        );
    }

    private ModEffects() {
    }
}
