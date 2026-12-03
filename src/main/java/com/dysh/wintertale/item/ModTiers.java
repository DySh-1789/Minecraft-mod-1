package com.dysh.wintertale.item;

import com.dysh.wintertale.WinterTaleMod;
import com.dysh.wintertale.registry.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.ForgeTier;
import net.minecraftforge.common.TierSortingRegistry;
import net.minecraftforge.common.util.Lazy;

import java.util.List;

public final class ModTiers {
    public static final Tier FROST_CRYSTAL = TierSortingRegistry.registerTier(
            new ForgeTier(
                    2,
                    650,
                    7.0F,
                    2.5F,
                    16,
                    BlockTags.NEEDS_IRON_TOOL,
                    Lazy.concurrentOf(() -> Ingredient.of(ModItems.FROST_CRYSTAL.get()))
            ),
            new ResourceLocation(WinterTaleMod.MOD_ID, "frost_crystal"),
            List.of(Tiers.IRON),
            List.of(Tiers.DIAMOND)
    );

    private ModTiers() {
    }
}
