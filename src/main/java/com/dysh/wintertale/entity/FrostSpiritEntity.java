package com.dysh.wintertale.entity;

import com.dysh.wintertale.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * Ледяной страж: парящий дух зимы, охраняющий Ледяные святилища,
 * метающий ледяные заряды и атакующий в ближнем бою при сближении.
 */
public class FrostSpiritEntity extends Monster implements RangedAttackMob {
    public FrostSpiritEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 10;
        this.setPathfindingMalus(BlockPathTypes.WATER, -1.0F);
        this.setPathfindingMalus(BlockPathTypes.DANGER_FIRE, 16.0F);
        this.setPathfindingMalus(BlockPathTypes.DAMAGE_FIRE, -1.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 30.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.ATTACK_DAMAGE, 5.0D)
                .add(Attributes.FOLLOW_RANGE, 24.0D)
                .add(Attributes.ARMOR, 4.0D);
    }

    public static boolean checkFrostSpiritSpawnRules(
            EntityType<FrostSpiritEntity> entityType,
            ServerLevelAccessor level,
            MobSpawnType spawnType,
            BlockPos pos,
            RandomSource random
    ) {
        return level.getDifficulty() != Difficulty.PEACEFUL
                && Monster.checkMonsterSpawnRules(entityType, level, spawnType, pos, random);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new FrostCombatGoal(this));
        this.goalSelector.addGoal(4, new MoveTowardsRestrictionGoal(this, 1.0D));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.9D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (this.hasRestriction()) {
            BlockPos center = this.getRestrictCenter();
            tag.putInt("HomeX", center.getX());
            tag.putInt("HomeY", center.getY());
            tag.putInt("HomeZ", center.getZ());
            tag.putInt("HomeRadius", Math.round(this.getRestrictRadius()));
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("HomeRadius", Tag.TAG_ANY_NUMERIC)
                && tag.contains("HomeX", Tag.TAG_ANY_NUMERIC)
                && tag.contains("HomeY", Tag.TAG_ANY_NUMERIC)
                && tag.contains("HomeZ", Tag.TAG_ANY_NUMERIC)) {
            int radius = tag.getInt("HomeRadius");
            if (radius >= 0) {
                this.restrictTo(
                        new BlockPos(tag.getInt("HomeX"), tag.getInt("HomeY"), tag.getInt("HomeZ")),
                        radius
                );
            }
        }
    }

    @Override
    public void aiStep() {
        Vec3 velocity = this.getDeltaMovement();
        if (!this.onGround() && velocity.y < 0.0D) {
            this.setDeltaMovement(velocity.multiply(1.0D, 0.65D, 1.0D));
        }

        if (this.level().isClientSide() && this.random.nextInt(4) == 0) {
            this.level().addParticle(
                    ParticleTypes.SNOWFLAKE,
                    this.getRandomX(0.5D),
                    this.getY() + 0.4D + this.random.nextDouble() * 1.1D,
                    this.getRandomZ(0.5D),
                    0.0D, 0.02D, 0.0D
            );
        }

        super.aiStep();
    }

    @Override
    public void performRangedAttack(LivingEntity target, float velocity) {
        FrostBoltEntity bolt = new FrostBoltEntity(this.level(), this);
        bolt.setItem(new ItemStack(ModItems.FROST_BOLT));
        double dx = target.getX() - this.getX();
        double dy = target.getEyeY() - 0.35D - bolt.getY();
        double dz = target.getZ() - this.getZ();
        double horizDist = Math.sqrt(dx * dx + dz * dz) * 0.05D;
        bolt.shoot(dx, dy + horizDist, dz, 1.35F, 4.0F);
        this.playSound(SoundEvents.SNOW_GOLEM_SHOOT, 1.0F, 0.85F + this.random.nextFloat() * 0.3F);
        this.level().addFreshEntity(bolt);
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        if (effect.getEffect() == MobEffects.MOVEMENT_SLOWDOWN) {
            return false;
        }
        return super.canBeAffected(effect);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypeTags.IS_FREEZING)) {
            return false;
        }
        if (source.is(DamageTypeTags.IS_FIRE)) {
            amount *= 1.5F;
        }
        return super.hurt(source, amount);
    }

    @Override
    public boolean canFreeze() {
        return false;
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.STRAY_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.STRAY_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.GLASS_BREAK;
    }

    /**
     * Комбинированный ИИ боя: на средней дистанции стреляет ледяными зарядами со стрейфом,
     * а вплотную наносит морозный удар ближнего боя.
     */
    private static class FrostCombatGoal extends Goal {
        private final FrostSpiritEntity spirit;
        private int attackCooldown;
        private int strafeTime;
        private int repathCooldown;
        private boolean strafeClockwise;

        FrostCombatGoal(FrostSpiritEntity spirit) {
            this.spirit = spirit;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.spirit.getTarget();
            return target != null && target.isAlive();
        }

        @Override
        public void start() {
            this.repathCooldown = 0;
        }

        @Override
        public void stop() {
            this.attackCooldown = 0;
            this.strafeTime = 0;
            this.repathCooldown = 0;
            this.spirit.getMoveControl().strafe(0.0F, 0.0F);
            this.spirit.getNavigation().stop();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity target = this.spirit.getTarget();
            if (target == null) {
                return;
            }
            double distSq = this.spirit.distanceToSqr(target);
            boolean canSee = this.spirit.getSensing().hasLineOfSight(target);
            this.spirit.getLookControl().setLookAt(target, 30.0F, 30.0F);

            if (this.attackCooldown > 0) {
                this.attackCooldown--;
            }
            if (this.repathCooldown > 0) {
                this.repathCooldown--;
            }

            if (distSq <= 6.25D && canSee) {
                // Ближний бой — используем ATTACK_DAMAGE и слегка отступаем
                this.repathCooldown = 0;
                this.spirit.getNavigation().stop();
                this.spirit.getMoveControl().strafe(-0.4F, this.strafeClockwise ? 0.35F : -0.35F);
                if (this.attackCooldown <= 0) {
                    if (this.spirit.doHurtTarget(target)) {
                        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
                    }
                    this.attackCooldown = 24;
                }
            } else if (distSq <= 256.0D && canSee) {
                // Средняя дистанция — стрейф и стрельба ледяными зарядами
                this.repathCooldown = 0;
                this.spirit.getNavigation().stop();
                if (++this.strafeTime >= 25) {
                    if (this.spirit.getRandom().nextFloat() < 0.4F) {
                        this.strafeClockwise = !this.strafeClockwise;
                    }
                    this.strafeTime = 0;
                }
                float forward = distSq < 49.0D ? -0.35F : (distSq > 144.0D ? 0.45F : 0.0F);
                this.spirit.getMoveControl().strafe(forward, this.strafeClockwise ? 0.5F : -0.5F);
                if (this.attackCooldown <= 0) {
                    this.spirit.performRangedAttack(target, 1.0F);
                    this.attackCooldown = 35;
                }
            } else {
                // Преследование цели вне прямой видимости или дальше 16 блоков:
                // сбрасываем стрейф и троттлим перерасчёт A*-пути
                this.spirit.getMoveControl().strafe(0.0F, 0.0F);
                if (this.repathCooldown <= 0) {
                    boolean moved = this.spirit.getNavigation().moveTo(target, 1.1D);
                    int delay = 6 + this.spirit.getRandom().nextInt(5);
                    if (distSq > 256.0D) {
                        delay += 5;
                    }
                    if (!moved) {
                        delay += 10;
                    }
                    this.repathCooldown = delay;
                }
            }
        }
    }
}
