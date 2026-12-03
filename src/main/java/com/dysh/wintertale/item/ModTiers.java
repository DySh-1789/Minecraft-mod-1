package com.dysh.wintertale.item;

import com.dysh.wintertale.registry.ModItems;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.ForgeTier;

public final class ModTiers {
    public static final Tier FROST_CRYSTAL = new ForgeTier(
            2,
            650,
            7.0F,
            2.5F,
            16,
            BlockTags.NEEDS_IRON_TOOL,
            () -> Ingredient.of(ModItems.FROST_CRYSTAL.get())
    );

    private ModTiers() {
    }
}
