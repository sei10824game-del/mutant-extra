package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** A pillar of ice that waits, bursts out of the ground and shatters. Usually part of a line. */
public class IceSpike extends Projectile {
    public static final int LIFE = 26;
    private static final EntityDataAccessor<Integer> DELAY = SynchedEntityData.defineId(IceSpike.class, EntityDataSerializers.INT);
    private float damage;

    public IceSpike(EntityType<? extends IceSpike> type, Level level) { super(type, level); }

    /** Spikes marching away from {@code from}, one block and one tick after another, following the ground up and down. */
    public static void line(ServerLevel level, LivingEntity owner, Vec3 from, float yaw, int count, float damage) {
        Vec3 step = Vec3.directionFromRotation(0, yaw).scale(1.15);
        double y = from.y;
        for (int i = 0; i < count; i++) {
            Vec3 at = from.add(step.scale(i));
            double floor = Double.NaN;
            for (BlockPos pos = BlockPos.containing(at.x, y + 1.2, at.z); pos.getY() >= y - 3 && Double.isNaN(floor); pos = pos.below()) {
                if (level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP) && level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()) floor = pos.getY();
            }
            if (Double.isNaN(floor)) return;
            y = floor;
            IceSpike spike = new IceSpike(MutantExtra.ICE_SPIKE.get(), level);
            spike.setOwner(owner);
            spike.damage = damage;
            spike.entityData.set(DELAY, i);
            spike.moveTo(at.x, y, at.z, level.random.nextFloat() * 360, 0);
            level.addFreshEntity(spike);
        }
    }

    /** Ticks since it broke the surface, negative while still waiting. */
    public int age() { return tickCount - entityData.get(DELAY); }

    @Override
    protected void defineSynchedData() { entityData.define(DELAY, 0); }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel server)) return;
        if (age() == 2) {
            playSound(SoundEvents.GLASS_BREAK, 0.7F, 0.6F + random.nextFloat() * 0.3F);
            shatter(server, 8);
            Entity owner = getOwner();
            for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(0.35, 0, 0.35), x -> x != owner && x.isAlive() && !(owner instanceof MutantMob m && !m.canStrike(x)) && !(owner != null && owner.isPassengerOfSameVehicle(x)))) {
                if (e.hurt(damageSources().mobProjectile(this, owner instanceof LivingEntity l ? l : null), damage)) {
                    MutantMob.push(e, e.position().subtract(position()), 0.25, 0.55);
                    chill(e, 100);
                }
            }
        } else if (age() > LIFE) {
            shatter(server, 14);
            discard();
        }
    }

    /** The common touch of frost: slowed, and shivering as if stuck in powder snow. */
    public static void chill(LivingEntity e, int ticks) {
        e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, 1));
        if (e.canFreeze()) e.setTicksFrozen(Math.min(e.getTicksRequiredToFreeze() * 2, e.getTicksFrozen() + ticks));
    }

    private void shatter(ServerLevel level, int count) { level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_ICE.defaultBlockState()), getX(), getY() + 0.6, getZ(), count, 0.25, 0.5, 0.25, 0.1); }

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
