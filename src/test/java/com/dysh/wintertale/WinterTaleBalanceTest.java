package com.dysh.wintertale;

import com.dysh.wintertale.effect.WarmthEffect;
import com.dysh.wintertale.item.FrostStaffItem;
import com.dysh.wintertale.item.ModArmorMaterials;
import com.dysh.wintertale.item.ModFoods;
import com.dysh.wintertale.worldgen.structure.FrostShrinePiece;
import com.dysh.wintertale.worldgen.structure.SantaCabinPiece;
import net.minecraft.world.item.ArmorItem;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WinterTaleBalanceTest {

    @Test
    void modIdIsValidNamespace() {
        assertEquals("wintertale", WinterTaleMod.MOD_ID);
        assertTrue(WinterTaleMod.MOD_ID.matches("[a-z0-9_.-]+"));
    }

    @Test
    void festiveFoodsHaveExpectedNutritionProgression() {
        assertTrue(ModFoods.TANGERINE.isFastFood());
        assertTrue(ModFoods.OLIVIER_SALAD.getNutrition() > ModFoods.GINGERBREAD_COOKIE.getNutrition());
        assertTrue(ModFoods.GINGERBREAD_COOKIE.getNutrition() > ModFoods.TANGERINE.getNutrition());
        assertTrue(ModFoods.HOT_COCOA.canAlwaysEat());
        assertTrue(ModFoods.SPICED_BERRY_PUNCH.canAlwaysEat());
    }

    @Test
    void warmArmorMaterialStatsAreBalanced() {
        ModArmorMaterials mat = ModArmorMaterials.WARM_FUR;
        assertEquals("wintertale:warm_fur", mat.getName());
        assertEquals(2, mat.getDefenseForType(ArmorItem.Type.HELMET));
        assertEquals(6, mat.getDefenseForType(ArmorItem.Type.CHESTPLATE));
        assertEquals(5, mat.getDefenseForType(ArmorItem.Type.LEGGINGS));
        assertEquals(2, mat.getDefenseForType(ArmorItem.Type.BOOTS));
        assertTrue(mat.getDurabilityForType(ArmorItem.Type.CHESTPLATE) > 200);
    }

    @Test
    void frostStaffAndWarmthConstantsAreSensible() {
        assertEquals(0xFF9E3D, WarmthEffect.EFFECT_COLOR);
        assertTrue(FrostStaffItem.NOVA_COOLDOWN_TICKS > FrostStaffItem.BOLT_COOLDOWN_TICKS);
        assertTrue(FrostStaffItem.NOVA_RADIUS >= 4.0D);
    }

    @Test
    void structureDimensionsArePositiveAndFitSingleChunk() {
        assertTrue(SantaCabinPiece.WIDTH > 0 && SantaCabinPiece.WIDTH <= 16);
        assertTrue(SantaCabinPiece.DEPTH > 0 && SantaCabinPiece.DEPTH <= 16);
        assertTrue(FrostShrinePiece.WIDTH > 0 && FrostShrinePiece.WIDTH <= 16);
        assertTrue(FrostShrinePiece.DEPTH > 0 && FrostShrinePiece.DEPTH <= 16);
    }
}
