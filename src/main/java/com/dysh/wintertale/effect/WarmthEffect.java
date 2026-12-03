package com.dysh.wintertale.effect;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

/**
 * Статус-эффект «Согревание»: защищает от замерзания и мягко восстанавливает здоровье в холодных биомах.
 */
public class WarmthEffect extends MobEffect {
    public static final int EFFECT_COLOR = 0xFF9E3D;

    public WarmthEffect() {
        super(MobEffectCategory.BENEFICIAL, EFFECT_COLOR);
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.getTicksFrozen() > 0) {
            entity.setTicksFrozen(0);
        }

        Level level = entity.level();
        if (level.isClientSide()) {
            if (entity.getRandom().nextInt(14) == 0) {
                level.addParticle(
                        ParticleTypes.SMALL_FLAME,
                        entity.getRandomX(0.6D),
                        entity.getY() + 0.6D + entity.getRandom().nextDouble() * 0.8D,
                        entity.getRandomZ(0.6D),
                        0.0D, 0.02D, 0.0D
                );
            }
            return;
        }

        int healInterval = amplifier >= 1 ? 60 : 100;
        if (entity.tickCount % healInterval == 0 && entity.getHealth() < entity.getMaxHealth()) {
            BlockPos pos = entity.blockPosition();
            Biome biome = level.getBiome(pos).value();
            if (biome.coldEnoughToSnow(pos)) {
                entity.heal(1.0F);
            }
        }
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return true;
    }
}
