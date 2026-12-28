package io.github.mutantextra.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/** Two in one. Beaten to half its strength the rider jumps off and both go on alone; only the last of them leaves anything behind. */
public abstract class MutantJockey extends MutantMob {
    public static final int BOTH = 0, MOUNT = 1, RIDER = 2;
    public static final int SPLIT = 6, GRIEF = 7;
    private static final float SHARE = 0.35F;
    private static final EntityDataAccessor<Byte> HALF = SynchedEntityData.defineId(MutantJockey.class, EntityDataSerializers.BYTE);
    private final EntityDimensions mount, rider;
    @Nullable
    private UUID other;

    protected MutantJockey(EntityType<? extends MutantJockey> type, Level level, EntityDimensions mount, EntityDimensions rider, Attack... attacks) {
        super(type, level, attacks);
        this.mount = mount;
        this.rider = rider;
        exposedIn(GRIEF);
    }

    public int half() { return entityData.get(HALF); }

    /** Splitting up and mourning, for the attacks of either kind. */
    protected void tickHalves(int id, int tick, @Nullable LivingEntity target) {
        if (id == GRIEF) reel(tick, 60, getBbHeight());
        if (id != SPLIT || tick != 12 || half() != BOTH || !(level() instanceof ServerLevel server) || !(getType().create(server) instanceof MutantJockey fallen)) return;
        fallen.moveTo(getX(), getY() + mount.height, getZ(), getYRot(), 0);
        fallen.setCustomName(getCustomName());
        if (isPersistenceRequired()) fallen.setPersistenceRequired();
        become(MOUNT, fallen);
        fallen.become(RIDER, this);
        fallen.setTarget(target);
        fallen.setDeltaMovement(forward().scale(-0.6).add(0, 0.5, 0));
        server.addFreshEntity(fallen);
        particles(ParticleTypes.POOF, fallen.position(), 30, 0.8, 0.1);
    }

    protected void become(int half, MutantJockey partner) {
        entityData.set(HALF, (byte) half);
        other = partner.getUUID();
        var health = getAttribute(Attributes.MAX_HEALTH);
        health.setBaseValue(health.getBaseValue() * SHARE);
        setHealth(getMaxHealth());
    }

    /** The other half, while it lives. */
    @Nullable
    public MutantJockey other() { return other != null && level() instanceof ServerLevel server && server.getEntity(other) instanceof MutantJockey one && one.isAlive() ? one : null; }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (attack() == SPLIT && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || !super.hurt(source, amount)) return false;
        if (!level().isClientSide && isAlive() && half() == BOTH && getHealth() < getMaxHealth() / 2) queueAttack(SPLIT);
        return true;
    }

    @Override
    public void die(DamageSource source) {
        MutantJockey left = other();
        super.die(source);
        if (left == null) return;
        left.queueAttack(GRIEF);
        left.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, MobEffectInstance.INFINITE_DURATION));
        left.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, MobEffectInstance.INFINITE_DURATION));
    }

    @Override
    protected boolean shouldDropLoot() { return other() == null; }

    @Override
    public boolean shouldDropExperience() { return other() == null; }

    @Override
    public EntityDimensions getDimensions(Pose pose) { return half() == MOUNT ? mount : half() == RIDER ? rider : super.getDimensions(pose); }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(HALF, (byte) BOTH);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (HALF.equals(key)) refreshDimensions();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putByte("Half", (byte) half());
        if (other != null) tag.putUUID("Other", other);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(HALF, tag.getByte("Half"));
        other = tag.hasUUID("Other") ? tag.getUUID("Other") : null;
    }
}
