package com.dysh.wintertale.item;

import net.fabricmc.fabric.api.mininglevel.v1.MiningLevelManager;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Ледяная кирка: ускоренно добывает лёд и снежные блоки с корректным выпадением дропа.
 */
public class FrostPickaxeItem extends PickaxeItem {
    public FrostPickaxeItem(Tier tier, int attackDamageModifier, float attackSpeedModifier, Properties properties) {
        super(tier, attackDamageModifier, attackSpeedModifier, properties);
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        float base = super.getDestroySpeed(stack, state);
        if (state.is(BlockTags.ICE) || state.is(BlockTags.SNOW)) {
            return Math.max(base, this.speed) * 2.5F;
        }
        return base;
    }

    @Override
    public boolean isCorrectToolForDrops(BlockState state) {
        if ((state.is(BlockTags.SNOW) || state.is(BlockTags.ICE))
                && this.getTier().getLevel() >= MiningLevelManager.getRequiredMiningLevel(state)) {
            return true;
        }
        return super.isCorrectToolForDrops(state);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.wintertale.frost_pickaxe").withStyle(ChatFormatting.AQUA));
        super.appendHoverText(stack, level, tooltip, flag);
    }
}
