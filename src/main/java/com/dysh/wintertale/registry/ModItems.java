package com.dysh.wintertale.registry;

import com.dysh.wintertale.WinterTaleMod;
import com.dysh.wintertale.item.BowlFoodItem;
import com.dysh.wintertale.item.FrostPickaxeItem;
import com.dysh.wintertale.item.FrostStaffItem;
import com.dysh.wintertale.item.FrostSwordItem;
import com.dysh.wintertale.item.ModArmorMaterials;
import com.dysh.wintertale.item.ModFoods;
import com.dysh.wintertale.item.ModTiers;
import com.dysh.wintertale.item.WarmDrinkItem;
import com.dysh.wintertale.item.WarmWinterArmorItem;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SpawnEggItem;

public final class ModItems {
    // Материалы
    public static final Item FROST_CRYSTAL = register("frost_crystal", new Item(new Item.Properties()));
    public static final Item WINTER_HEART = register("winter_heart", new Item(new Item.Properties().rarity(Rarity.RARE).stacksTo(16)));
    public static final Item FROST_BOLT = register("frost_bolt", new Item(new Item.Properties().stacksTo(16)));

    // Зимняя еда и напитки
    public static final Item TANGERINE = register("tangerine", new Item(new Item.Properties().food(ModFoods.TANGERINE)));
    public static final Item GINGERBREAD_COOKIE = register("gingerbread_cookie", new Item(new Item.Properties().food(ModFoods.GINGERBREAD_COOKIE)));
    public static final Item OLIVIER_SALAD = register("olivier_salad", new BowlFoodItem(new Item.Properties().stacksTo(16).food(ModFoods.OLIVIER_SALAD)));
    public static final Item FESTIVE_MUG = register("festive_mug", new Item(new Item.Properties().stacksTo(16)));
    public static final Item HOT_COCOA = register("hot_cocoa", new WarmDrinkItem(new Item.Properties().stacksTo(16).food(ModFoods.HOT_COCOA)));
    public static final Item SPICED_BERRY_PUNCH = register("spiced_berry_punch", new WarmDrinkItem(new Item.Properties().stacksTo(16).food(ModFoods.SPICED_BERRY_PUNCH)));

    // Тёплая зимняя одежда / броня
    public static final Item WINTER_HAT = register("winter_hat", new WarmWinterArmorItem(ModArmorMaterials.WARM_FUR, ArmorItem.Type.HELMET, new Item.Properties()));
    public static final Item WINTER_COAT = register("winter_coat", new WarmWinterArmorItem(ModArmorMaterials.WARM_FUR, ArmorItem.Type.CHESTPLATE, new Item.Properties()));
    public static final Item WINTER_LEGGINGS = register("winter_leggings", new WarmWinterArmorItem(ModArmorMaterials.WARM_FUR, ArmorItem.Type.LEGGINGS, new Item.Properties()));
    public static final Item WINTER_BOOTS = register("winter_boots", new WarmWinterArmorItem(ModArmorMaterials.WARM_FUR, ArmorItem.Type.BOOTS, new Item.Properties()));

    // Ледяное снаряжение и инструменты
    public static final Item FROST_SWORD = register("frost_sword", new FrostSwordItem(ModTiers.FROST_CRYSTAL, 3, -2.4F, new Item.Properties()));
    public static final Item FROST_PICKAXE = register("frost_pickaxe", new FrostPickaxeItem(ModTiers.FROST_CRYSTAL, 1, -2.8F, new Item.Properties()));
    public static final Item FROST_AXE = register("frost_axe", new AxeItem(ModTiers.FROST_CRYSTAL, 6.0F, -3.1F, new Item.Properties()));
    public static final Item FROST_SHOVEL = register("frost_shovel", new ShovelItem(ModTiers.FROST_CRYSTAL, 1.5F, -3.0F, new Item.Properties()));
    public static final Item FROST_STAFF = register("frost_staff", new FrostStaffItem(new Item.Properties().durability(250).rarity(Rarity.RARE)));

    // Яйцо призыва
    public static final Item FROST_SPIRIT_SPAWN_EGG = register(
            "frost_spirit_spawn_egg",
            new SpawnEggItem(ModEntities.FROST_SPIRIT, 0x7FD4FF, 0xE6F8FF, new Item.Properties())
    );

    private static <T extends Item> T register(String name, T item) {
        return Registry.register(BuiltInRegistries.ITEM, new ResourceLocation(WinterTaleMod.MOD_ID, name), item);
    }

    public static void register() {
        // Инициализация статических полей
    }

    private ModItems() {
    }
}
