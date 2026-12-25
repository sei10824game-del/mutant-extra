package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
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

/** The small missiles: guardian spines, scalding tears, silverfish scales, rift orbs and magma bombs. None of them cares about water. */
public class Shard extends Projectile {
    public static final double BOMB_GRAVITY = 0.05;

    private record Kind(float damage, double gravity, int life, ParticleOptions trail, ParticleOptions burst, SoundEvent sound) {}

    private static final Kind SPINE = new Kind(7, 0.006, 30, ParticleTypes.CRIT, ParticleTypes.CRIT, SoundEvents.TRIDENT_HIT_GROUND), TEAR = new Kind(5, 0.04, 100, ParticleTypes.CLOUD, ParticleTypes.CLOUD, SoundEvents.FIRE_EXTINGUISH),
            SCALE = new Kind(6, 0.02, 40, ParticleTypes.CRIT, ParticleTypes.CRIT, SoundEvents.DEEPSLATE_TILES_HIT), ORB = new Kind(6, 0, 60, ParticleTypes.PORTAL, ParticleTypes.REVERSE_PORTAL, SoundEvents.CHORUS_FRUIT_TELEPORT),
            BOMB = new Kind(7, BOMB_GRAVITY, 120, ParticleTypes.FLAME, ParticleTypes.LAVA, SoundEvents.GENERIC_EXPLODE);

    public Shard(EntityType<? extends Shard> type, Level level) { super(type, level); }

    public Shard(EntityType<? extends Shard> type, Level level, LivingEntity owner) {
        this(type, level);
        setOwner(owner);
    }

    private Kind kind() {
        EntityType<?> type = getType();
        return type == MutantExtra.TEAR.get() ? TEAR : type == MutantExtra.SCALE.get() ? SCALE : type == MutantExtra.RIFT_ORB.get() ? ORB : type == MutantExtra.MAGMA_BOMB.get() ? BOMB : SPINE;
    }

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
        Kind kind = kind();
        setDeltaMovement(getDeltaMovement().add(0, -kind.gravity, 0));
        if (level().isClientSide) level().addParticle(kind == SPINE && isInWater() ? ParticleTypes.BUBBLE : kind.trail, getX(), getY(), getZ(), 0, 0, 0);
        else if (tickCount > kind.life) discard();
    }

    @Override
    protected boolean canHitEntity(Entity e) { return super.canHitEntity(e) && !(getOwner() instanceof MutantMob m && !m.canStrike(e)); }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        Kind kind = kind();
        if (kind == BOMB) return; // bursts instead
        LivingEntity owner = getOwner() instanceof LivingEntity l ? l : null;
        if (!result.getEntity().hurt(damageSources().mobProjectile(this, owner), kind.damage) || !(result.getEntity() instanceof LivingEntity e)) return;
        if (kind == TEAR) e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120), owner);
        else if (kind == ORB) displace(e);
        else MutantMob.push(e, getDeltaMovement(), 0.6, 0.1);
    }

    /** Like a bite of chorus fruit. Bosses stay where they are. */
    private void displace(LivingEntity e) {
        if (!e.canChangeDimensions() || !e.isAlive()) return;
        for (int i = 0; i < 16; i++) if (MutantEndermite.teleport(e, e.position().add((random.nextDouble() - 0.5) * 16, random.nextInt(9) - 4, (random.nextDouble() - 0.5) * 16))) return;
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        Kind kind = kind();
        if (kind == BOMB) {
            Entity owner = getOwner();
            for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(1.5), x -> x != owner && canHitEntity(x))) {
                if (e.hurt(damageSources().mobProjectile(this, owner instanceof LivingEntity l ? l : null), kind.damage)) e.setSecondsOnFire(4);
            }
        }
        if (level() instanceof ServerLevel server) server.sendParticles(kind.burst, getX(), getY(), getZ(), kind == BOMB || kind == ORB ? 14 : 5, 0.15, 0.1, 0.15, 0.03);
        playSound(kind.sound, 0.4F, 1.6F);
        discard();
    }
}
