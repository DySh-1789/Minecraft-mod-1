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
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ShovelItem;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, WinterTaleMod.MOD_ID);

    // Материалы
    public static final RegistryObject<Item> FROST_CRYSTAL = ITEMS.register(
            "frost_crystal",
            () -> new Item(new Item.Properties())
    );

    public static final RegistryObject<Item> WINTER_HEART = ITEMS.register(
            "winter_heart",
            () -> new Item(new Item.Properties().rarity(Rarity.RARE).stacksTo(16))
    );

    public static final RegistryObject<Item> FROST_BOLT = ITEMS.register(
            "frost_bolt",
            () -> new Item(new Item.Properties().stacksTo(16))
    );

    // Зимняя еда и напитки
    public static final RegistryObject<Item> TANGERINE = ITEMS.register(
            "tangerine",
            () -> new Item(new Item.Properties().food(ModFoods.TANGERINE))
    );

    public static final RegistryObject<Item> GINGERBREAD_COOKIE = ITEMS.register(
            "gingerbread_cookie",
            () -> new Item(new Item.Properties().food(ModFoods.GINGERBREAD_COOKIE))
    );

    public static final RegistryObject<Item> OLIVIER_SALAD = ITEMS.register(
            "olivier_salad",
            () -> new BowlFoodItem(new Item.Properties().stacksTo(16).food(ModFoods.OLIVIER_SALAD))
    );

    public static final RegistryObject<Item> FESTIVE_MUG = ITEMS.register(
            "festive_mug",
            () -> new Item(new Item.Properties().stacksTo(16))
    );

    public static final RegistryObject<Item> HOT_COCOA = ITEMS.register(
            "hot_cocoa",
            () -> new WarmDrinkItem(new Item.Properties().stacksTo(16).food(ModFoods.HOT_COCOA))
    );

    public static final RegistryObject<Item> SPICED_BERRY_PUNCH = ITEMS.register(
            "spiced_berry_punch",
            () -> new WarmDrinkItem(new Item.Properties().stacksTo(16).food(ModFoods.SPICED_BERRY_PUNCH))
    );

    // Тёплая зимняя одежда / броня
    public static final RegistryObject<Item> WINTER_HAT = ITEMS.register(
            "winter_hat",
            () -> new WarmWinterArmorItem(ModArmorMaterials.WARM_FUR, ArmorItem.Type.HELMET, new Item.Properties())
    );

    public static final RegistryObject<Item> WINTER_COAT = ITEMS.register(
            "winter_coat",
            () -> new WarmWinterArmorItem(ModArmorMaterials.WARM_FUR, ArmorItem.Type.CHESTPLATE, new Item.Properties())
    );

    public static final RegistryObject<Item> WINTER_LEGGINGS = ITEMS.register(
            "winter_leggings",
            () -> new WarmWinterArmorItem(ModArmorMaterials.WARM_FUR, ArmorItem.Type.LEGGINGS, new Item.Properties())
    );

    public static final RegistryObject<Item> WINTER_BOOTS = ITEMS.register(
            "winter_boots",
            () -> new WarmWinterArmorItem(ModArmorMaterials.WARM_FUR, ArmorItem.Type.BOOTS, new Item.Properties())
    );

    // Ледяное снаряжение и инструменты
    public static final RegistryObject<Item> FROST_SWORD = ITEMS.register(
            "frost_sword",
            () -> new FrostSwordItem(ModTiers.FROST_CRYSTAL, 3, -2.4F, new Item.Properties())
    );

    public static final RegistryObject<Item> FROST_PICKAXE = ITEMS.register(
            "frost_pickaxe",
            () -> new FrostPickaxeItem(ModTiers.FROST_CRYSTAL, 1, -2.8F, new Item.Properties())
    );

    public static final RegistryObject<Item> FROST_AXE = ITEMS.register(
            "frost_axe",
            () -> new AxeItem(ModTiers.FROST_CRYSTAL, 6.0F, -3.1F, new Item.Properties())
    );

    public static final RegistryObject<Item> FROST_SHOVEL = ITEMS.register(
            "frost_shovel",
            () -> new ShovelItem(ModTiers.FROST_CRYSTAL, 1.5F, -3.0F, new Item.Properties())
    );

    public static final RegistryObject<Item> FROST_STAFF = ITEMS.register(
            "frost_staff",
            () -> new FrostStaffItem(new Item.Properties().durability(250).rarity(Rarity.RARE))
    );

    // Яйцо призыва
    public static final RegistryObject<Item> FROST_SPIRIT_SPAWN_EGG = ITEMS.register(
            "frost_spirit_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.FROST_SPIRIT, 0x7FD4FF, 0xE6F8FF, new Item.Properties())
    );

    private ModItems() {
    }
}
