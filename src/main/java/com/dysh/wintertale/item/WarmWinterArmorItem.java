package com.dysh.wintertale.item;

import com.dysh.wintertale.registry.ModEffects;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Тёплая зимняя одежда: валенки позволяют ходить по рыхлому снегу (через PowderSnowBlockMixin),
 * а полный комплект даёт пассивное «Согревание».
 */
public class WarmWinterArmorItem extends ArmorItem {
    public WarmWinterArmorItem(ArmorMaterial material, Type type, Properties properties) {
        super(material, type, properties);
    }

    public static void tickWarmArmor(ServerPlayer player) {
        if (player.tickCount % 20 != 0 || !player.isAlive() || player.isSpectator()) {
            return;
        }
        if (hasFullWarmArmor(player)) {
            if (player.getTicksFrozen() > 0) {
                player.setTicksFrozen(0);
            }
            MobEffectInstance current = player.getEffect(ModEffects.WARMTH);
            if (current == null || current.getDuration() < 40) {
                player.addEffect(new MobEffectInstance(ModEffects.WARMTH, 80, 0, true, false, true));
            }
        }
    }

    public static boolean hasFullWarmArmor(Player player) {
        return player.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof WarmWinterArmorItem
                && player.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof WarmWinterArmorItem
                && player.getItemBySlot(EquipmentSlot.LEGS).getItem() instanceof WarmWinterArmorItem
                && player.getItemBySlot(EquipmentSlot.FEET).getItem() instanceof WarmWinterArmorItem;
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return repair.is(ItemTags.WOOL);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        if (this.type == Type.BOOTS) {
            tooltip.add(Component.translatable("tooltip.wintertale.winter_boots").withStyle(ChatFormatting.AQUA));
        }
        tooltip.add(Component.translatable("tooltip.wintertale.warm_armor_set").withStyle(ChatFormatting.GOLD));
        super.appendHoverText(stack, level, tooltip, flag);
    }
}
