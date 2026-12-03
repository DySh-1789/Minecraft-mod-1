package com.dysh.wintertale.entity;

import com.dysh.wintertale.registry.ModEntities;
import com.dysh.wintertale.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * Ледяной заряд, выпускаемый Посохом Мороза или Ледяным стражем.
 */
public class FrostBoltEntity extends ThrowableItemProjectile {
    public FrostBoltEntity(EntityType<? extends FrostBoltEntity> entityType, Level level) {
        super(entityType, level);
    }

    public FrostBoltEntity(Level level, LivingEntity shooter) {
        super(ModEntities.FROST_BOLT.get(), shooter, level);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.FROST_BOLT.get();
    }

    @Override
    protected float getGravity() {
        return 0.015F;
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        if (!super.canHitEntity(target)) {
            return false;
        }
        Entity owner = this.getOwner();
        if (owner instanceof FrostSpiritEntity && target instanceof FrostSpiritEntity) {
            return false;
        }
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.level().addParticle(
                    ParticleTypes.SNOWFLAKE,
                    this.getX(),
                    this.getY(),
                    this.getZ(),
                    0.0D, 0.0D, 0.0D
            );
            return;
        }

        // ThrowableItemProjectile проходит сквозь жидкости при raycast — замораживаем поверхность воды при контакте
        if (this.isInWater()) {
            BlockPos center = this.blockPosition();
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    freezeWaterAt(center.offset(dx, 0, dz));
                }
            }
            spawnBurstAndDiscard();
            return;
        }

        if (this.tickCount > 100) {
            this.discard();
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        Entity target = result.getEntity();
        Entity owner = this.getOwner();
        if (target == owner) {
            return;
        }

        float damage = owner instanceof FrostSpiritEntity ? 5.0F : 6.0F;
        target.hurt(this.damageSources().thrown(this, owner), damage);
        if (target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 2));
            if (living.canFreeze()) {
                living.setTicksFrozen(living.getTicksRequiredToFreeze() + 100);
            }
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (!this.level().isClientSide()) {
            BlockPos hitPos = result.getBlockPos();
            BlockPos adjacent = hitPos.relative(result.getDirection());

            freezeWaterAt(hitPos);
            freezeWaterAt(adjacent);

            if (this.level().getBlockState(adjacent).isAir()
                    && Blocks.SNOW.defaultBlockState().canSurvive(this.level(), adjacent)) {
                this.level().setBlockAndUpdate(adjacent, Blocks.SNOW.defaultBlockState());
            }
        }
    }

    private void freezeWaterAt(BlockPos pos) {
        BlockState state = this.level().getBlockState(pos);
        if (state.is(Blocks.WATER) && state.getFluidState().isSource()) {
            this.level().setBlockAndUpdate(pos, Blocks.FROSTED_ICE.defaultBlockState());
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!this.level().isClientSide()) {
            spawnBurstAndDiscard();
        }
    }

    private void spawnBurstAndDiscard() {
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    ParticleTypes.SNOWFLAKE,
                    this.getX(),
                    this.getY(),
                    this.getZ(),
                    16,
                    0.3D, 0.3D, 0.3D,
                    0.08D
            );
        }
        this.level().playSound(
                null,
                this.getX(),
                this.getY(),
                this.getZ(),
                SoundEvents.GLASS_BREAK,
                SoundSource.NEUTRAL,
                0.5F,
                1.6F
        );
        this.discard();
    }
}
