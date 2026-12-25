package com.thesummoner.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.UUID;

public class SalamanderEntity extends PathfinderMob {

    @Nullable
    private UUID ownerUUID;
    private boolean staying = false;
    private int flameCooldown = 0;

    public SalamanderEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new SalamanderFlameGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.35D, false));
        this.goalSelector.addGoal(3, new FollowSummonerGoal(this, 1.25D, 4.0F, 18.0F));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new DefendSummonerGoal(this));
        this.targetSelector.addGoal(2, new HurtByTargetGoal(this));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.35D)
                .add(Attributes.ATTACK_DAMAGE, 5.0D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    public void setOwner(@Nullable Player player) {
        this.ownerUUID = player != null ? player.getUUID() : null;
    }

    @Nullable
    public UUID getOwnerUUID() {
        return this.ownerUUID;
    }

    public boolean isTamed() {
        return this.ownerUUID != null;
    }

    public boolean isOwnedBy(Player player) {
        return this.ownerUUID != null && this.ownerUUID.equals(player.getUUID());
    }

    @Nullable
    public ServerPlayer getServerOwner() {
        if (this.ownerUUID != null && this.level() instanceof ServerLevel serverLevel) {
            return serverLevel.getServer().getPlayerList().getPlayer(this.ownerUUID);
        }
        return null;
    }

    public boolean isStaying() {
        return this.staying;
    }

    public void setStaying(boolean staying) {
        this.staying = staying;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.flameCooldown > 0) {
            this.flameCooldown--;
        }
        if (!this.level().isClientSide() && this.tickCount % 15 == 0 && this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    ParticleTypes.SMALL_FLAME,
                    this.getX(),
                    this.getY() + 0.35D,
                    this.getZ(),
                    1,
                    0.12D,
                    0.08D,
                    0.12D,
                    0.005D
            );
        }
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.getEntity() instanceof Player player && isOwnedBy(player)) {
            return false;
        }
        return super.hurtServer(level, source, amount);
    }

    private static class SalamanderFlameGoal extends Goal {
        private final SalamanderEntity salamander;

        public SalamanderFlameGoal(SalamanderEntity salamander) {
            this.salamander = salamander;
        }

        @Override
        public boolean canUse() {
            LivingEntity target = salamander.getTarget();
            if (target == null || !target.isAlive() || salamander.flameCooldown > 0) {
                return false;
            }
            double distSq = salamander.distanceToSqr(target);
            return distSq >= 9.0D && distSq <= 144.0D && salamander.hasLineOfSight(target);
        }

        @Override
        public void start() {
            LivingEntity target = salamander.getTarget();
            if (target != null && salamander.level() instanceof ServerLevel serverLevel) {
                Vec3 dir = new Vec3(
                        target.getX() - salamander.getX(),
                        target.getY(0.5D) - salamander.getEyeY(),
                        target.getZ() - salamander.getZ()
                ).normalize();

                SmallFireball fireball = new SmallFireball(
                        serverLevel,
                        salamander,
                        dir
                );
                fireball.setPos(
                        salamander.getX() + dir.x * 0.6D,
                        salamander.getEyeY(),
                        salamander.getZ() + dir.z * 0.6D
                );
                serverLevel.addFreshEntity(fireball);
                serverLevel.playSound(null, salamander.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.NEUTRAL, 0.7F, 1.35F);
                salamander.flameCooldown = 60;
            }
        }
    }

    private static class FollowSummonerGoal extends Goal {
        private final SalamanderEntity salamander;
        private final double speedModifier;
        private final float stopDistance;
        private final float teleportDistance;

        public FollowSummonerGoal(SalamanderEntity salamander, double speed, float stopDist, float teleportDist) {
            this.salamander = salamander;
            this.speedModifier = speed;
            this.stopDistance = stopDist;
            this.teleportDistance = teleportDist;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (!salamander.isTamed() || salamander.isStaying() || salamander.getTarget() != null) {
                return false;
            }
            ServerPlayer owner = salamander.getServerOwner();
            return owner != null && owner.level() == salamander.level()
                    && salamander.distanceToSqr(owner) > (stopDistance * stopDistance);
        }

        @Override
        public void tick() {
            ServerPlayer owner = salamander.getServerOwner();
            if (owner == null) return;

            double distSq = salamander.distanceToSqr(owner);
            if (distSq > (teleportDistance * teleportDistance)) {
                salamander.teleportTo(owner.getX() + 1.0D, owner.getY(), owner.getZ() + 1.0D);
                salamander.getNavigation().stop();
            } else {
                salamander.getNavigation().moveTo(owner, speedModifier);
            }
        }
    }

    private static class DefendSummonerGoal extends Goal {
        private final SalamanderEntity salamander;
        @Nullable
        private LivingEntity target;

        public DefendSummonerGoal(SalamanderEntity salamander) {
            this.salamander = salamander;
            this.setFlags(EnumSet.of(Flag.TARGET));
        }

        @Override
        public boolean canUse() {
            ServerPlayer owner = salamander.getServerOwner();
            if (owner == null || salamander.isStaying()) return false;

            LivingEntity attacker = owner.getLastHurtByMob();
            if (attacker != null && attacker.isAlive() && attacker != salamander) {
                this.target = attacker;
                return true;
            }
            LivingEntity victim = owner.getLastHurtMob();
            if (victim != null && victim.isAlive() && victim != salamander) {
                this.target = victim;
                return true;
            }
            return false;
        }

        @Override
        public void start() {
            salamander.setTarget(this.target);
            super.start();
        }
    }
}
