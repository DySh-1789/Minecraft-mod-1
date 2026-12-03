package com.dysh.wintertale.item;

import com.dysh.wintertale.entity.FrostBoltEntity;
import com.dysh.wintertale.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Посох Мороза:
 * - ПКМ: выпускает ледяной заряд, замораживающий врагов и поверхность воды.
 * - Shift + ПКМ: создаёт морозную волну вокруг игрока, отбрасывающую и замедляющую врагов.
 */
public class FrostStaffItem extends Item {
    public static final int BOLT_COOLDOWN_TICKS = 30;
    public static final int NOVA_COOLDOWN_TICKS = 160;
    public static final double NOVA_RADIUS = 5.0D;
    private static final int NOVA_PARTICLE_POINTS = 16;

    public FrostStaffItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (player.isShiftKeyDown()) {
            castFrostNova(level, player, stack, hand);
            if (!level.isClientSide()) {
                player.getCooldowns().addCooldown(this, NOVA_COOLDOWN_TICKS);
            }
        } else {
            castFrostBolt(level, player, stack, hand);
            if (!level.isClientSide()) {
                player.getCooldowns().addCooldown(this, BOLT_COOLDOWN_TICKS);
            }
        }

        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    private void castFrostBolt(Level level, Player player, ItemStack stack, InteractionHand hand) {
        level.playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.SNOW_GOLEM_SHOOT,
                SoundSource.PLAYERS,
                0.8F,
                0.9F + level.getRandom().nextFloat() * 0.25F
        );

        if (!level.isClientSide()) {
            FrostBoltEntity bolt = new FrostBoltEntity(level, player);
            bolt.setItem(new ItemStack(ModItems.FROST_BOLT.get()));
            bolt.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.65F, 0.8F);
            level.addFreshEntity(bolt);

            if (!player.getAbilities().instabuild) {
                stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
            }
        }
    }

    private void castFrostNova(Level level, Player player, ItemStack stack, InteractionHand hand) {
        level.playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.PLAYER_HURT_FREEZE,
                SoundSource.PLAYERS,
                1.0F,
                0.85F
        );

        if (level instanceof ServerLevel serverLevel) {
            AABB area = player.getBoundingBox().inflate(NOVA_RADIUS, 2.5D, NOVA_RADIUS);
            List<LivingEntity> targets = serverLevel.getEntitiesOfClass(
                    LivingEntity.class,
                    area,
                    entity -> isValidNovaTarget(player, entity)
            );

            int hitCount = 0;
            for (LivingEntity target : targets) {
                if (target.hurt(level.damageSources().indirectMagic(player, player), 4.0F)) {
                    hitCount++;
                    target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 2));
                    if (target.canFreeze()) {
                        target.setTicksFrozen(target.getTicksRequiredToFreeze() + 120);
                    }
                    double dx = target.getX() - player.getX();
                    double dz = target.getZ() - player.getZ();
                    double horizLenSq = dx * dx + dz * dz;
                    if (horizLenSq < 1.0E-4D) {
                        Vec3 look = player.getLookAngle();
                        dx = look.x;
                        dz = look.z;
                        horizLenSq = dx * dx + dz * dz;
                    }
                    double invLen = horizLenSq > 1.0E-4D ? (0.9D / Math.sqrt(horizLenSq)) : 0.0D;
                    target.push(dx * invLen, 0.35D, dz * invLen);
                    target.hurtMarked = true;
                }
            }

            for (int i = 0; i < NOVA_PARTICLE_POINTS; i++) {
                double angle = (Math.PI * 2.0D * i) / NOVA_PARTICLE_POINTS;
                double rx = player.getX() + Math.cos(angle) * 2.6D;
                double rz = player.getZ() + Math.sin(angle) * 2.6D;
                serverLevel.sendParticles(
                        ParticleTypes.SNOWFLAKE,
                        rx,
                        player.getY() + 0.8D,
                        rz,
                        5,
                        0.3D, 0.25D, 0.3D,
                        0.08D
                );
            }

            if (!player.getAbilities().instabuild) {
                int durabilityCost = hitCount > 0 ? 3 : 1;
                stack.hurtAndBreak(durabilityCost, player, p -> p.broadcastBreakEvent(hand));
            }
        }
    }

    private static boolean isValidNovaTarget(Player caster, LivingEntity entity) {
        if (entity == caster || !entity.isAlive() || entity.isSpectator() || entity instanceof ArmorStand) {
            return false;
        }
        if (entity.isAlliedTo(caster)) {
            return false;
        }
        if (entity instanceof OwnableEntity ownable && caster.getUUID().equals(ownable.getOwnerUUID())) {
            return false;
        }
        if (entity instanceof Player otherPlayer) {
            return !otherPlayer.isCreative() && caster.canHarmPlayer(otherPlayer);
        }
        return entity instanceof Enemy;
    }

    @Override
    public int getEnchantmentValue() {
        return 14;
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return repair.is(ModItems.FROST_CRYSTAL.get()) || super.isValidRepairItem(toRepair, repair);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.wintertale.frost_staff.bolt").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.wintertale.frost_staff.nova").withStyle(ChatFormatting.BLUE));
        super.appendHoverText(stack, level, tooltip, flag);
    }
}
