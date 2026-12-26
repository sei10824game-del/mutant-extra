package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Went through a door once and still wears it, as armor. Without the door there is nothing left that holds it back. */
public class MutantVindicator extends MutantRaider {
    public static final int CHOP = 0, HATCHETS = 1, LEAP = 2, RUSH = 3, RAGE = 4, STUNNED = 5;
    private static final float DOOR = 45;
    private static final EntityDataAccessor<Boolean> DOORLESS = SynchedEntityData.defineId(MutantVindicator.class, EntityDataSerializers.BOOLEAN);

    private float door = DOOR;
    private boolean landed;

    public MutantVindicator(EntityType<? extends MutantVindicator> type, Level level) {
        super(type, level, new Attack(28, 8, 0, 3), new Attack(40, 120, 5, 20), new Attack(50, 140, 5, 16), new Attack(48, 150, 2, 9), new Attack(44, 0, 0, -1), new Attack(70, 0, 0, -1));
    }

    public static AttributeSupplier.Builder attributes() { return stats(160, 11, 0.31, 4); }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(DOORLESS, false);
    }

    public boolean isDoorless() { return entityData.get(DOORLESS); }

    /** The old joke works on the big one, too. */
    private boolean isJohnny() { return hasCustomName() && getCustomName().getString().equals("Johnny"); }

    @Override
    protected void addTargetGoals() {
        super.addTargetGoals();
        targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 5, true, false, e -> isJohnny()));
    }

    @Override
    public boolean canStrike(Entity e) { return super.canStrike(e) || isJohnny() && e instanceof LivingEntity && e != this && e.isAlive() && !isAlliedTo(e); }

    /** All of them do, it comes with the axe. */
    @Override
    public boolean canDisableShield() { return true; }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case CHOP -> {
                if (tick < 16) face(target, 18);
                if (tick == 8 || tick == 17) cut(tick == 8 ? 0.8F : 1);
            }
            case HATCHETS -> {
                if (tick < 28) face(target, 20);
                if (tick != 10 && tick != 18 && tick != 26) return;
                shoot(MutantExtra.HATCHET.get(), ahead(1.2, 2.2), target, 0, 1.6F, 2);
                sound(SoundEvents.TRIDENT_THROW, 2, 0.6F);
            }
            case LEAP -> leap(tick, target);
            case RUSH -> {
                if (tick < 34) face(target, 25);
                if ((tick == 5 || tick == 13 || tick == 21 || tick == 31) && target != null) {
                    Vec3 d = target.position().subtract(position());
                    setDeltaMovement(new Vec3(d.x, 0, d.z).normalize().scale(Math.min(1, gapTo(target) * 0.3)).add(0, getDeltaMovement().y, 0));
                }
                if (tick == 8 || tick == 16 || tick == 24) cut(0.6F);
                if (tick == 34) cut(1.4F);
            }
            case RAGE -> {
                if (tick < 12) sound(SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, 0.6F, 0.8F);
                if (tick == 12) {
                    entityData.set(DOORLESS, true);
                    addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, MobEffectInstance.INFINITE_DURATION));
                    strike(ahead(1.6, 1.5), 2.8, 0.6F, 1.2, 0.4);
                    particles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DARK_OAK_PLANKS.defaultBlockState()), ahead(1.2, 1.8), 90, 0.8, 0.3);
                    sound(SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 2, 0.8F);
                }
                if (tick == 20) sound(SoundEvents.VINDICATOR_CELEBRATE, 4, 0.5F);
                if (tick > 14 && tick % 4 == 0) particles(ParticleTypes.ANGRY_VILLAGER, position().add(0, 2.8, 0), 3, 0.6, 0);
                if (tick == 28) reinforce(EntityType.VINDICATOR, 2);
            }
            case STUNNED -> {
                if (tick == 1) sound(SoundEvents.VINDICATOR_HURT, 3, 0.4F);
                if (tick % 6 == 0 && tick < 62) particles(ParticleTypes.CRIT, position().add(0, 3, 0), 5, 0.4, 0.05);
            }
            default -> {}
        }
    }

    private void cut(float power) {
        strike(ahead(2.5, 1.3), 2.4, power, power, 0.2);
        sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2, 0.6F);
    }

    private void leap(int tick, @Nullable LivingEntity target) {
        if (tick < 10) face(target, 25);
        if (tick == 3) sound(SoundEvents.VINDICATOR_AMBIENT, 3, 0.5F);
        if (tick == 10) {
            landed = false;
            Vec3 d = target == null ? forward().scale(7) : target.position().subtract(position()), flat = new Vec3(d.x, 0, d.z);
            setDeltaMovement(flat.normalize().scale(Math.min(1.7, Math.max(0, flat.length() - 1.5) * 0.105)).add(0, 0.9, 0));
        }
        if (tick <= 14 || landed || !onGround() && !isInWater()) return;
        landed = true;
        attackTick = Math.max(tick, 32); // the pose of the landing starts here
        strike(ahead(1.8, 0.4), 3.2, 1.6F, 0.7, 0.5);
        particles(new BlockParticleOption(ParticleTypes.BLOCK, getBlockStateOn()), ahead(1.8, 0.1), 80, 1.4, 0.3);
        sound(SoundEvents.GENERIC_EXPLODE, 1.2F, 0.8F);
        sound(SoundEvents.ANVIL_LAND, 1, 0.6F);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurt(source, amount);
        Vec3 from = source.getSourcePosition();
        boolean covered = !isDoorless() && from != null && inFront(from);
        if (!super.hurt(source, (attack() == STUNNED ? 1.75F : 1) * (covered ? amount / 2 : amount))) return false;
        if (covered) {
            door -= source.getDirectEntity() instanceof LivingEntity e && e.canDisableShield() ? amount * 3 : amount;
            particles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DARK_OAK_PLANKS.defaultBlockState()), ahead(1, 1.7), 12, 0.4, 0.1);
            sound(SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, 0.7F, 1);
        }
        if (!isAlive()) return true;
        if (attack() == LEAP && !onGround() && source.is(DamageTypeTags.IS_PROJECTILE)) { // shot out of the sky
            setDeltaMovement(0, -0.5, 0);
            queueAttack(STUNNED);
        } else if (!isDoorless() && attack() != RAGE && (door <= 0 || getHealth() < getMaxHealth() * 0.4F)) queueAttack(RAGE);
        return true;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("Door", isDoorless() ? 0 : Math.max(1, door));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Door")) door = tag.getFloat("Door");
        entityData.set(DOORLESS, door == 0);
    }

    @Override
    public boolean glows() { return isDoorless(); }

    @Override
    protected SoundEvent getAmbientSound() { return SoundEvents.VINDICATOR_AMBIENT; }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.VINDICATOR_HURT; }

    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.VINDICATOR_DEATH; }
}
