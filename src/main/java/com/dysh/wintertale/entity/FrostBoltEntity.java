package com.dysh.wintertale.entity;

import com.dysh.wintertale.registry.ModEntities;
import com.dysh.wintertale.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;

/**
 * Ледяной заряд, выпускаемый Посохом Мороза или Ледяным стражем.
 */
public class FrostBoltEntity extends ThrowableItemProjectile {
    private static final int MAX_LIFETIME_TICKS = 100;

    private boolean fromSpirit;
    private int life;

    public FrostBoltEntity(EntityType<? extends FrostBoltEntity> entityType, Level level) {
        super(entityType, level);
    }

    public FrostBoltEntity(Level level, LivingEntity shooter) {
        super(ModEntities.FROST_BOLT, shooter, level);
        this.fromSpirit = shooter instanceof FrostSpiritEntity;
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.FROST_BOLT;
    }

    @Override
    protected float getGravity() {
        return 0.015F;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("FromSpirit", this.fromSpirit);
        tag.putInt("Life", this.life);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.fromSpirit = tag.getBoolean("FromSpirit");
        this.life = tag.getInt("Life");
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        if (!super.canHitEntity(target)) {
            return false;
        }
        if (this.fromSpirit && target instanceof FrostSpiritEntity) {
            return false;
        }
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.isRemoved()) {
            return;
        }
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

        // Замораживаем только открытую поверхность воды (не под водой и не внутри сущностей)
        if (this.isInWater()) {
            BlockPos center = this.blockPosition();
            BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    cursor.set(center.getX() + dx, center.getY(), center.getZ() + dz);
                    if (canModifyTerrain(cursor)) {
                        freezeSurfaceWaterAt(cursor);
                    }
                }
            }
            spawnBurstAndDiscard();
            return;
        }

        if (++this.life > MAX_LIFETIME_TICKS) {
            this.discard();
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (this.level().isClientSide()) {
            return;
        }
        Entity target = result.getEntity();
        Entity owner = this.getOwner();
        if (target == owner) {
            return;
        }

        float damage = this.fromSpirit ? 5.0F : 6.0F;
        if (target.hurt(this.damageSources().thrown(this, owner), damage) && target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 2));
            if (living.canFreeze()) {
                living.setTicksFrozen(Math.max(living.getTicksFrozen(), living.getTicksRequiredToFreeze() + 100));
            }
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (this.level().isClientSide()) {
            return;
        }
        BlockPos hitPos = result.getBlockPos();
        BlockPos adjacent = hitPos.relative(result.getDirection());

        if (canModifyTerrain(hitPos)) {
            freezeSurfaceWaterAt(hitPos);
        }
        if (canModifyTerrain(adjacent)) {
            freezeSurfaceWaterAt(adjacent);

            if (!this.level().dimensionType().ultraWarm()
                    && !this.level().getBiome(adjacent).value().warmEnoughToRain(adjacent)
                    && this.level().getBlockState(adjacent).isAir()
                    && Blocks.SNOW.defaultBlockState().canSurvive(this.level(), adjacent)) {
                this.level().setBlockAndUpdate(adjacent, Blocks.SNOW.defaultBlockState());
            }
        }
    }

    private boolean canModifyTerrain(BlockPos pos) {
        Entity owner = this.getOwner();
        if (!this.fromSpirit && owner instanceof Player player) {
            return player.mayBuild() && this.level().mayInteract(player, pos);
        }
        return this.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
    }

    private void freezeSurfaceWaterAt(BlockPos pos) {
        BlockState state = this.level().getBlockState(pos);
        if (!state.is(Blocks.WATER) || !state.getFluidState().isSource()) {
            return;
        }
        if (!this.level().getBlockState(pos.above()).isAir()) {
            return;
        }
        BlockState frostedIce = Blocks.FROSTED_ICE.defaultBlockState();
        if (!this.level().isUnobstructed(frostedIce, pos, CollisionContext.empty())) {
            return;
        }
        this.level().setBlockAndUpdate(pos, frostedIce);
        this.level().scheduleTick(pos, Blocks.FROSTED_ICE, Mth.nextInt(this.random, 60, 120));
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
