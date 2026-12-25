package io.github.mutantextra.entity;

import io.github.mutantextra.item.MutantItems;
import net.minecraft.world.entity.player.Player;
import io.github.mutantextra.MutantExtra;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;

/** A wall of water that rolls along the ground, climbs single blocks and sweeps everything away once. */
public class TidalWave extends Projectile {
    public static final int LIFE = 30;
    private final Set<Entity> swept = new HashSet<>();
    private float damage;

    public TidalWave(EntityType<? extends TidalWave> type, Level level) {
        super(type, level);
        setMaxUpStep(1.1F);
    }

    public TidalWave(Level level, LivingEntity owner, float damage) {
        this(MutantExtra.TIDAL_WAVE.get(), level);
        own(owner, damage);
    }

    protected void own(LivingEntity owner, float damage) {
        setOwner(owner);
        this.damage = damage;
    }

    /** What it leaves behind, on the client. */
    protected void trail(Vec3 v) { for (int i = 0; i < 5; i++) level().addParticle(ParticleTypes.SPLASH, getRandomX(1), getY() + random.nextFloat() * 1.8, getRandomZ(1), v.x, 0.2, v.z); }

    public void launch(Vec3 from, float yaw) {
        moveTo(from.x, from.y, from.z, yaw, 0);
        setDeltaMovement(Vec3.directionFromRotation(0, yaw).scale(0.55));
    }

    @Override
    protected void defineSynchedData() {}

    /** The base class would turn the wave to its velocity with a flipped yaw; the renderer wants the entity convention. */
    @Override
    public void lerpMotion(double x, double y, double z) { setDeltaMovement(x, y, z); }

    @Override
    public void tick() {
        super.tick();
        Vec3 v = getDeltaMovement();
        move(MoverType.SELF, new Vec3(v.x, -0.35, v.z));
        setDeltaMovement(v.x, 0, v.z);
        if (level().isClientSide) {
            trail(v);
            return;
        }
        Entity owner = getOwner();
        for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(0.3), x -> x != owner && x.isAlive() && !(owner instanceof MutantMob m && !m.canStrike(x)) && !(owner instanceof Player player && !MutantItems.mayHarm(player, x)) && !(owner != null && owner.isPassengerOfSameVehicle(x)))) {
            if (!swept.add(e)) continue;
            e.clearFire();
            if (e.hurt(damageSources().mobProjectile(this, owner instanceof LivingEntity l ? l : null), damage)) MutantMob.push(e, v, 1.5, 0.45);
        }
        if (tickCount > LIFE || horizontalCollision) discard();
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("Damage", damage);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        damage = tag.getFloat("Damage");
    }
}
