package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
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
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Homing curse. Slow enough to outrun around a corner, and it can be swatted out of the air. */
public class HexBolt extends Projectile {
    @Nullable
    private LivingEntity prey;

    public HexBolt(EntityType<? extends HexBolt> type, Level level) { super(type, level); }

    public HexBolt(Level level, LivingEntity owner, LivingEntity prey) {
        this(MutantExtra.HEX_BOLT.get(), level);
        setOwner(owner);
        this.prey = prey;
    }

    @Override
    protected void defineSynchedData() {}

    @Override
    public void tick() {
        super.tick();
        HitResult result = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (!level().isClientSide && result.getType() != HitResult.Type.MISS) onHit(result);
        if (isRemoved()) return;
        Vec3 v = getDeltaMovement();
        setPos(position().add(v));
        if (level().isClientSide) level().addParticle(ParticleTypes.WITCH, getX(), getY() + 0.2, getZ(), 0, 0, 0);
        else {
            if (prey != null && prey.isAlive() && tickCount > 4) {
                Vec3 want = prey.getEyePosition().subtract(0, 0.4, 0).subtract(position()).normalize().scale(0.5);
                setDeltaMovement(v.lerp(want, 0.14));
                hasImpulse = true;
            }
            if (tickCount > 100) discard();
        }
        updateRotation();
    }

    @Override
    protected boolean canHitEntity(Entity e) { return super.canHitEntity(e) && !(e instanceof HexBolt) && !(getOwner() instanceof MutantMob m && !m.canStrike(e)); }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        Entity owner = getOwner();
        if (!result.getEntity().hurt(damageSources().indirectMagic(this, owner), 5) || !(result.getEntity() instanceof LivingEntity e)) return;
        e.addEffect(switch (random.nextInt(5)) {
            case 0 -> new MobEffectInstance(MobEffects.LEVITATION, 50, 1);
            case 1 -> new MobEffectInstance(MobEffects.BLINDNESS, 100);
            case 2 -> new MobEffectInstance(MobEffects.WITHER, 100);
            case 3 -> new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 160, 2);
            default -> new MobEffectInstance(MobEffects.CONFUSION, 160);
        }, owner);
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        pop();
    }

    private void pop() {
        if (level() instanceof net.minecraft.server.level.ServerLevel server) server.sendParticles(ParticleTypes.WITCH, getX(), getY(), getZ(), 20, 0.2, 0.2, 0.2, 0.1);
        playSound(SoundEvents.SHULKER_BULLET_HIT, 1, 1.4F);
        discard();
    }

    @Override
    public boolean isPickable() { return true; }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!level().isClientSide && !isRemoved() && source.getEntity() != getOwner()) pop();
        return true;
    }
}
