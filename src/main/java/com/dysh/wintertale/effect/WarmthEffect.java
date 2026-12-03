package com.dysh.wintertale.effect;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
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
        // Все периодические проверки (4, 16, 60, 100) кратны 4 — пропускаем 75% тиков
        if ((entity.tickCount & 3) != 0) {
            return;
        }
        if (entity.getTicksFrozen() > 0) {
            entity.setTicksFrozen(0);
        }

        Level level = entity.level();
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        // Частицы отправляются с сервера для видимого эффекта (напитки), не спамя при пассивном эффекте брони
        if (entity.tickCount % 16 == 0) {
            MobEffectInstance instance = entity.getEffect(this);
            if (instance != null && instance.isVisible()) {
                serverLevel.sendParticles(
                        ParticleTypes.SMALL_FLAME,
                        entity.getX(),
                        entity.getY() + 0.9D,
                        entity.getZ(),
                        1,
                        0.3D, 0.35D, 0.3D,
                        0.01D
                );
            }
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
