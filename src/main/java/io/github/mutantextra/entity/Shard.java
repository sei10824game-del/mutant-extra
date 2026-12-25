package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** Small missiles that ignore water: the spines of the mutant guardian and the scalding tears of the mutant ghast. */
public class Shard extends Projectile {
    public Shard(EntityType<? extends Shard> type, Level level) { super(type, level); }

    public Shard(EntityType<? extends Shard> type, Level level, LivingEntity owner) {
        this(type, level);
        setOwner(owner);
    }

    private boolean isTear() { return getType() == MutantExtra.TEAR.get(); }

    @Override
    protected void defineSynchedData() {}

    @Override
    public void tick() {
        super.tick();
        HitResult result = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (!level().isClientSide && result.getType() != HitResult.Type.MISS) onHit(result);
        if (isRemoved()) return;
        setPos(position().add(getDeltaMovement()));
        updateRotation();
        setDeltaMovement(getDeltaMovement().add(0, isTear() ? -0.04 : -0.006, 0));
        if (level().isClientSide) level().addParticle(isTear() ? ParticleTypes.CLOUD : isInWater() ? ParticleTypes.BUBBLE : ParticleTypes.CRIT, getX(), getY(), getZ(), 0, 0, 0);
        else if (tickCount > (isTear() ? 100 : 30)) discard();
    }

    @Override
    protected boolean canHitEntity(Entity e) { return super.canHitEntity(e) && !(getOwner() instanceof MutantMob m && !m.canStrike(e)); }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        LivingEntity owner = getOwner() instanceof LivingEntity l ? l : null;
        if (!result.getEntity().hurt(damageSources().mobProjectile(this, owner), isTear() ? 5 : 7) || !(result.getEntity() instanceof LivingEntity e)) return;
        if (isTear()) e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120), owner);
        else MutantMob.push(e, getDeltaMovement(), 0.6, 0.1);
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (level() instanceof ServerLevel server) server.sendParticles(isTear() ? ParticleTypes.CLOUD : ParticleTypes.CRIT, getX(), getY(), getZ(), 5, 0.15, 0.1, 0.15, 0.03);
        playSound(isTear() ? SoundEvents.FIRE_EXTINGUISH : SoundEvents.TRIDENT_HIT_GROUND, 0.4F, 1.6F);
        discard();
    }
}
