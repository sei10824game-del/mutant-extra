package io.github.mutantextra.entity;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.WebBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Goes up walls, through webs, and is not bothered by poison. */
public abstract class MutantArachnid extends MutantMob {
    private static final EntityDataAccessor<Boolean> CLIMBING = SynchedEntityData.defineId(MutantArachnid.class, EntityDataSerializers.BOOLEAN);

    protected MutantArachnid(EntityType<? extends MutantArachnid> type, Level level, Attack... attacks) { super(type, level, attacks); }

    /** Not in the middle of a leap. */
    protected abstract boolean climbs();

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(CLIMBING, false);
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide) entityData.set(CLIMBING, horizontalCollision && climbs());
    }

    @Override
    public boolean onClimbable() { return entityData.get(CLIMBING); }

    @Override
    protected PathNavigation createNavigation(Level level) { return new WallClimberNavigation(this, level); }

    @Override
    public void makeStuckInBlock(BlockState state, Vec3 motion) { if (!(state.getBlock() instanceof WebBlock)) super.makeStuckInBlock(state, motion); }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) { return effect.getEffect() != MobEffects.POISON && super.canBeAffected(effect); }

    @Override
    public boolean isAlliedTo(Entity e) { return e instanceof Spider || e instanceof MutantArachnid || super.isAlliedTo(e); }

    @Override
    public MobType getMobType() { return MobType.ARTHROPOD; }

    @Override
    protected SoundEvent getAmbientSound() { return SoundEvents.SPIDER_AMBIENT; }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.SPIDER_HURT; }

    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.SPIDER_DEATH; }
}
