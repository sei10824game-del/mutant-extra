package io.github.mutantextra.entity;

import net.minecraft.world.entity.player.Player;
import io.github.mutantextra.item.MutantItems;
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

/** A pillar of ice, magma or rift crystal that waits, bursts out of the ground and shatters. Usually part of a line. */
public class Spike extends Projectile {
    public static final int LIFE = 26;
    private static final EntityDataAccessor<Integer> DELAY = SynchedEntityData.defineId(Spike.class, EntityDataSerializers.INT);
    private float damage;

    public Spike(EntityType<? extends Spike> type, Level level) { super(type, level); }

    /** Spikes marching away from {@code from}, one block and one tick after another, following the ground up and down. */
    public static void line(EntityType<Spike> type, ServerLevel level, LivingEntity owner, Vec3 from, float yaw, int count, float damage) {
        Vec3 step = Vec3.directionFromRotation(0, yaw).scale(1.15);
        double y = from.y;
        for (int i = 0; i < count; i++) {
            Vec3 at = from.add(step.scale(i));
            double floor = floor(level, at.x, y, at.z);
            if (Double.isNaN(floor)) return;
            y = floor;
            place(new Spike(type, level), owner, new Vec3(at.x, y, at.z), level.random.nextFloat() * 360, i, damage);
        }
    }

    /** The top of the ground around {@code y}, or NaN where there is a wall or an abyss. */
    protected static double floor(Level level, double x, double y, double z) {
        for (BlockPos pos = BlockPos.containing(x, y + 1.2, z); pos.getY() >= y - 3; pos = pos.below()) {
            if (level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP) && level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()) return pos.getY();
        }
        return Double.NaN;
    }

    protected static void place(Spike spike, LivingEntity owner, Vec3 at, float yaw, int delay, float damage) {
        spike.setOwner(owner);
        spike.damage = damage;
        spike.entityData.set(DELAY, delay);
        spike.moveTo(at.x, at.y, at.z, yaw, 0);
        owner.level().addFreshEntity(spike);
    }

    /** When it hurts, and when it is gone, in ticks since it broke the surface. */
    protected int sting() { return 2; }

    protected int life() { return LIFE; }

    /** Whatever happens to its victims besides the damage. */
    protected void touch(LivingEntity e) {
        MutantMob.push(e, e.position().subtract(position()), 0.25, 0.55);
        if (isMagma()) e.setSecondsOnFire(5);
        else if (isRift()) e.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 25, 1));
        else if (getType() == MutantExtra.TORCHFLOWER.get()) e.setSecondsOnFire(5);
        else if (getType() == MutantExtra.PITCHER_PLANT.get()) e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 4));
        else if (isGrave()) e.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 1));
        else if (isSculk()) e.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100));
        else if (isToadstool()) {
            e.addEffect(new MobEffectInstance(MobEffects.POISON, 80));
            MutantMob.push(e, Vec3.ZERO, 0, 0.9); // springy
        } else if (!isStone()) chill(e, 100);
    }

    protected void crack() { playSound(isMagma() ? SoundEvents.LAVA_EXTINGUISH : isRift() ? SoundEvents.AMETHYST_CLUSTER_BREAK : isStone() ? SoundEvents.GILDED_BLACKSTONE_BREAK : isToadstool() ? SoundEvents.FUNGUS_BREAK : isPlant() ? SoundEvents.CROP_BREAK : isSculk() ? SoundEvents.SCULK_BLOCK_BREAK : isGrave() ? SoundEvents.BONE_BLOCK_BREAK : SoundEvents.GLASS_BREAK, isMagma() ? 0.3F : 0.7F, 0.6F + random.nextFloat() * 0.3F); }

    private boolean isMagma() { return getType() == MutantExtra.MAGMA_SPIKE.get(); }

    private boolean isStone() { return getType() == MutantExtra.BLACKSTONE_SPIKE.get(); }

    private boolean isPlant() { return getType() == MutantExtra.TORCHFLOWER.get() || getType() == MutantExtra.PITCHER_PLANT.get(); }

    private boolean isGrave() { return getType() == MutantExtra.GRAVE_RIB.get(); }

    private boolean isSculk() { return getType() == MutantExtra.SCULK_SPIKE.get(); }

    private boolean isToadstool() { return getType() == MutantExtra.TOADSTOOL.get(); }

    private boolean isRift() { return getType() == MutantExtra.RIFT_SPIKE.get(); }

    /** Ticks since it broke the surface, negative while still waiting. */
    public int age() { return tickCount - entityData.get(DELAY); }

    @Override
    protected void defineSynchedData() { entityData.define(DELAY, 0); }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel server)) return;
        if (age() == sting()) {
            crack();
            shatter(server, 8);
            Entity owner = getOwner();
            for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(0.35, 0, 0.35), x -> x != owner && x.isAlive() && !(owner instanceof MutantMob m && !m.canStrike(x)) && !(owner instanceof Player player && !MutantItems.mayHarm(player, x)) && !(owner != null && owner.isPassengerOfSameVehicle(x)))) {
                if (e.hurt(damageSources().mobProjectile(this, owner instanceof LivingEntity l ? l : null), damage)) {
                    touch(e);
                }
            }
        } else if (age() > life()) {
            shatter(server, 14);
            discard();
        }
    }

    /** The common touch of frost: slowed, and shivering as if stuck in powder snow. */
    public static void chill(LivingEntity e, int ticks) {
        e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, 1));
        if (e.canFreeze()) e.setTicksFrozen(Math.min(e.getTicksRequiredToFreeze() * 2, e.getTicksFrozen() + ticks));
    }

    protected void shatter(ServerLevel level, int count) { level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, (isMagma() ? Blocks.MAGMA_BLOCK : isRift() ? Blocks.AMETHYST_BLOCK : isStone() ? Blocks.GILDED_BLACKSTONE : isToadstool() ? Blocks.RED_MUSHROOM_BLOCK : isPlant() ? Blocks.ROOTED_DIRT : Blocks.PACKED_ICE).defaultBlockState()), getX(), getY() + 0.6, getZ(), count, 0.25, 0.5, 0.25, 0.1); }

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
