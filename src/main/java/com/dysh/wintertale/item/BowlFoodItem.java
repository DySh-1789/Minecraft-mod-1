package com.dysh.wintertale.item;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/**
 * Праздничное блюдо в миске (например, салат «Оливье»), возвращающее пустую миску после еды.
 */
public class BowlFoodItem extends Item {
    public BowlFoodItem(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (entity instanceof Player player && player.getAbilities().instabuild) {
            return result;
        }
        ItemStack bowl = new ItemStack(Items.BOWL);
        if (result.isEmpty()) {
            return bowl;
        }
        if (entity instanceof Player player && !level.isClientSide()) {
            if (!player.getInventory().add(bowl)) {
                player.drop(bowl, false);
            }
        }
        return result;
    }
}
