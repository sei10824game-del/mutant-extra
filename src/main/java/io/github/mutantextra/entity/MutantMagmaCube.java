package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** A walking volcano. Hops, splits and squashes like the mutant slime, but answers with fire. Snowballs, powder snow and water cool it until it sets. */
public class MutantMagmaCube extends MutantSlime {
    public static final int SMASH = 0, LEAP = 1, ERUPT = 2, SPIKES = 3, COOLED = 4;
    private static final int BOMB_FLIGHT = 34;
    private static final float SETTING_POINT = 4.5F; // five snowballs in a row

    private float cold;

    public MutantMagmaCube(EntityType<? extends MutantMagmaCube> type, Level level) {
        super(type, level, new Attack(22, 14, 0, 2.8), new Attack(80, 120, 4, 17), new Attack(62, 170, 5, 26), new Attack(34, 100, 0, 14), new Attack(90, 0, 99, 0));
        for (BlockPathTypes hot : new BlockPathTypes[]{BlockPathTypes.LAVA, BlockPathTypes.DANGER_FIRE, BlockPathTypes.DAMAGE_FIRE}) setPathfindingMalus(hot, 0);
    }

    public static AttributeSupplier.Builder attributes() { return stats(190, 11, 0.5, 6); }

    @Override
    protected boolean canStart(int id, LivingEntity target) { return id != LEAP || onGround(); }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case SMASH -> {
                if (tick < 9) face(target, 20);
                if (tick == 10) {
                    strike(ahead(2.5, 0.8), 2.5, 1, 1, 0.4, e -> e.setSecondsOnFire(4));
                    particles(ParticleTypes.LAVA, ahead(2.6, 0.4), 20, 0.8, 0.1);
                    sound(SoundEvents.ANVIL_LAND, 1, 0.5F);
                }
            }
            case LEAP -> {
                if (tick < 10) face(target, 20);
                if (tick == 10) {
                    leap(target);
                    sound(SoundEvents.MAGMA_CUBE_JUMP, 2.5F, 0.4F);
                }
                if (tick > 14 && (onGround() || isInWater() || isInLava())) {
                    strike(position(), 4.4, 1.2F, 0.8, 0.6, e -> e.setSecondsOnFire(4));
                    if (level() instanceof ServerLevel server) for (int i = 0; i < 8; i++) Spike.line(MutantExtra.MAGMA_SPIKE.get(), server, this, position().add(Vec3.directionFromRotation(0, getYRot() + i * 45).scale(3)), getYRot() + i * 45, 4, 7);
                    particles(ParticleTypes.LAVA, position().add(0, 0.3, 0), 60, 2.2, 0.3);
                    sound(SoundEvents.GENERIC_EXPLODE, 1.5F, 0.6F);
                    endAttack();
                }
            }
            case ERUPT -> {
                face(target, 12);
                if (tick == 4) sound(SoundEvents.LAVA_AMBIENT, 3, 0.4F);
                if (tick < 16 || tick > 44) return;
                particles(ParticleTypes.LAVA, position().add(0, 3.1, 0), 3, 0.3, 0.1);
                if (tick % 2 != 0) return;
                Vec3 at = target == null ? ahead(8, 0) : target.position();
                double r = 5 * Math.sqrt(random.nextDouble()), a = random.nextDouble() * Mth.TWO_PI;
                bomb(level(), this, position().add(0, 3.2, 0), at.add(Math.cos(a) * r, 0, Math.sin(a) * r), BOMB_FLIGHT);
                sound(SoundEvents.FIRECHARGE_USE, 1.4F, 0.6F);
            }
            case SPIKES -> {
                if (tick < 11) face(target, 20);
                if (tick != 13 || !(level() instanceof ServerLevel server)) return;
                for (int i = -1; i <= 1; i++) Spike.line(MutantExtra.MAGMA_SPIKE.get(), server, this, position().add(Vec3.directionFromRotation(0, getYRot() + i * 24).scale(2.2)), getYRot() + i * 24, i == 0 ? 14 : 10, 9);
                sound(SoundEvents.ANVIL_LAND, 1, 0.4F);
                sound(SoundEvents.GENERIC_EXPLODE, 0.8F, 0.6F);
            }
            case COOLED -> {
                if (tick % 5 == 0) particles(ParticleTypes.LARGE_SMOKE, position().add(0, 2.4, 0), 6, 0.8, 0.02);
            }
            default -> {}
        }
    }

    /** Lobs a bomb that lands on {@code to} after {@code flight} ticks. */
    public static void bomb(Level level, LivingEntity owner, Vec3 from, Vec3 to, int flight) {
        Shard bomb = new Shard(MutantExtra.MAGMA_BOMB.get(), level, owner);
        bomb.setPos(from);
        Vec3 d = to.subtract(from);
        bomb.setDeltaMovement(d.x / flight, d.y / flight + Shard.BOMB_GRAVITY * (flight - 1) / 2, d.z / flight);
        level.addFreshEntity(bomb);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean snowball = source.getDirectEntity() instanceof Snowball;
        if (!level().isClientSide && (snowball || source.is(DamageTypeTags.IS_FREEZING))) cool(snowball ? 1 : SETTING_POINT);
        if (snowball) amount = Math.max(amount, 6); // the same bonus blazes suffer, halved again like every missile
        return super.hurt(source, attack() == COOLED ? amount * 1.75F : amount);
    }

    private void cool(float by) {
        if (attack() == COOLED || !isAlive()) return;
        cold += by;
        particles(ParticleTypes.CLOUD, position().add(0, 1.6, 0), 8, 0.9, 0.02);
        if (cold < SETTING_POINT) return;
        cold = 0;
        queueAttack(COOLED);
        sound(SoundEvents.LAVA_EXTINGUISH, 3, 0.5F);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;
        if (cold > 0) cold = Math.max(0, cold - 0.01F);
        if (tickCount % 10 == 0 && isInWaterOrBubble()) cool(1);
    }

    @Override
    public boolean fireImmune() { return true; }

    @Override
    protected EntityType<? extends Slime> young() { return EntityType.MAGMA_CUBE; }

    @Override
    protected ParticleOptions goo() { return ParticleTypes.LAVA; }

    @Override
    protected SoundEvent getAmbientSound() { return SoundEvents.MAGMA_CUBE_SQUISH; }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.MAGMA_CUBE_HURT; }

    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.MAGMA_CUBE_DEATH; }
}
