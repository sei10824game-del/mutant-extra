package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;
import java.util.function.Predicate;

/** Sweeps a slow, terrible beam. The bare eye can be struck shut while it charges, and on dry land it is half as tough. */
public class MutantGuardian extends MutantMob {
    public static final int BEAM = 0, SPINES = 1, CHARGE = 2, CURSE = 3, TAIL = 4, STUN = 5;
    public static final int BEAM_START = 30, BEAM_END = 80;
    public static final double BEAM_RANGE = 26;
    private static final float EYE_BREAK_DAMAGE = 14;

    private float eyeDamage;
    /** Client side: how far the spines stand out, 0 to 1. */
    public float spines = 1, spinesO = 1;

    public MutantGuardian(EntityType<? extends MutantGuardian> type, Level level) {
        this(type, level, new Attack(90, 110, 2.5, 24), new Attack(34, 90, 0, 11), new Attack(36, 80, 3, 16), new Attack(50, 340, 0, 22), new Attack(20, 24, 0, 2.6), new Attack(70, 0, 0, -1));
    }

    protected MutantGuardian(EntityType<? extends MutantGuardian> type, Level level, Attack... attacks) {
        super(type, level, attacks);
        moveControl = new SwimControl(this);
        lookControl = new LookControl(this) {
            @Override
            protected boolean resetXRotOnTick() { return attack() != BEAM; } // the beam aims by hand
        };
        setPathfindingMalus(BlockPathTypes.WATER, 0);
    }

    public static AttributeSupplier.Builder attributes() { return stats(170, 10, 0.32, 8); }

    @Override
    protected boolean canStart(int id, LivingEntity target) { return id != CHARGE || isInWater(); }

    @Override
    protected double preferredGap() { return 6; }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case BEAM -> {
                if (tick == 0) {
                    eyeDamage = 0;
                    sound(SoundEvents.GUARDIAN_ATTACK, 5, 0.5F);
                }
                if (target != null) aim(target, tick < BEAM_START ? 9 : 2.4F); // slow enough to be outrun once it burns
                if (tick < BEAM_START || tick > BEAM_END) return;
                if (tick == BEAM_START) sound(SoundEvents.ELDER_GUARDIAN_CURSE, 1.5F, 1.8F);
                if (tick % 10 == 0) sound(SoundEvents.BEACON_AMBIENT, 5, 1.9F);
                for (float yaw : beams()) {
                    Vec3 end = beam(this, getEyePosition(), getLookAngle().yRot(yaw), BEAM_RANGE, this::canStrike, e -> {
                        if (e.hurt(damageSources().indirectMagic(this, this), 7)) e.setSecondsOnFire(e.isInWater() ? 0 : 2);
                    });
                    particles(isInWater() ? ParticleTypes.BUBBLE : ParticleTypes.ELECTRIC_SPARK, end, 6, 0.2, 0.2);
                }
            }
            case SPINES -> {
                if (tick == 2) sound(SoundEvents.PUFFER_FISH_BLOW_UP, 3, 0.5F);
                if (tick != 12 && tick != 20) return;
                sound(SoundEvents.TRIDENT_THROW, 3, 0.6F);
                for (int i = 0, n = 26; i < n; i++) { // evenly spread over a sphere, the second burst fills the gaps of the first
                    double y = 1 - (i + 0.5) * 2 / n, r = Math.sqrt(1 - y * y), a = i * 2.39996 + tick;
                    shoot(new Vec3(Math.cos(a) * r, y, Math.sin(a) * r));
                }
                if (target != null) for (int i = -1; i <= 1; i++) shoot(target.getEyePosition().subtract(center()).normalize().yRot(i * 0.12F));
            }
            case CHARGE -> {
                if (tick < 10) face(target, 30);
                if (tick == 10) {
                    Vec3 d = target == null ? forward() : target.position().add(0, target.getBbHeight() / 2, 0).subtract(center()).normalize();
                    setDeltaMovement(d.scale(1.75));
                    hasImpulse = true;
                    sound(SoundEvents.TRIDENT_RIPTIDE_1, 3, 0.5F);
                }
                if (tick > 10 && tick < 28) {
                    particles(ParticleTypes.BUBBLE, center(), 14, 1, 0.2);
                    if (strike(center(), 2.6, 1.3F, 1.6, 0.5) > 0) attackTick = 28;
                }
            }
            case CURSE -> {
                if (tick < 24) face(target, 20);
                if (tick != 24) return;
                sound(SoundEvents.ELDER_GUARDIAN_CURSE, 5, 0.6F);
                particles(ParticleTypes.ENCHANTED_HIT, center(), 80, 1.6, 0.6);
                for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(22), this::canStrike)) {
                    if (!hasLineOfSight(e)) continue;
                    e.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 600, 2), this);
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 1), this);
                    e.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 120), this);
                    if (e.isInWater()) push(e, center().subtract(e.position()), 1, -0.4); // dragged in and under
                    particles(ParticleTypes.ENCHANTED_HIT, e.getEyePosition(), 20, 0.4, 0.2);
                }
            }
            case TAIL -> {
                if (tick < 4) face(target, 25);
                if (tick == 8) {
                    strike(center(), 4.2, 1, 1.5, 0.35);
                    particles(isInWater() ? ParticleTypes.BUBBLE : ParticleTypes.SWEEP_ATTACK, center(), isInWater() ? 60 : 8, 2.2, 0.3);
                    sound(SoundEvents.PLAYER_ATTACK_SWEEP, 3, 0.5F);
                }
            }
            default -> {}
        }
    }

    /** How far each of its beams is turned aside. */
    public float[] beams() { return new float[] {0}; }

    protected Vec3 center() { return position().add(0, getBbHeight() / 2, 0); }

    private void shoot(Vec3 dir) {
        Shard spine = new Shard(MutantExtra.SPINE.get(), level(), this);
        spine.setPos(center().add(dir.scale(1.4)));
        spine.setDeltaMovement(dir.scale(0.95));
        level().addFreshEntity(spine);
    }

    private void aim(LivingEntity target, float turn) {
        Vec3 d = target.position().add(0, target.getBbHeight() * 0.5, 0).subtract(getEyePosition());
        faceYaw((float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90, turn);
        setXRot(Mth.approachDegrees(getXRot(), (float) (-Mth.atan2(d.y, d.horizontalDistance()) * Mth.RAD_TO_DEG), turn));
    }

    /** Where a beam ends: at the first block, water does not stop it. Client and server agree because both use the synced head rotation. */
    public static Vec3 beamEnd(Entity shooter, Vec3 from, Vec3 dir, double range) {
        return shooter.level().clip(new ClipContext(from, from.add(dir.scale(range)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, shooter)).getLocation();
    }

    /** Runs {@code onHit} for everyone along the beam and returns its end. */
    public static Vec3 beam(LivingEntity shooter, Vec3 from, Vec3 dir, double range, Predicate<Entity> victims, Consumer<LivingEntity> onHit) {
        Vec3 end = beamEnd(shooter, from, dir, range);
        for (LivingEntity e : shooter.level().getEntitiesOfClass(LivingEntity.class, new AABB(from, end).inflate(1), victims)) {
            if (e.getBoundingBox().inflate(0.35).clip(from, end).isPresent()) onHit.accept(e);
        }
        return end;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean charging = attack() == BEAM && attackTick < BEAM_START;
        if (attack() == STUN || !isInWaterOrBubble()) amount *= 1.5F;
        float before = getHealth();
        if (!super.hurt(source, amount)) return false;
        if (level().isClientSide) return true;
        if (charging && (eyeDamage += before - getHealth()) >= EYE_BREAK_DAMAGE) {
            sound(SoundEvents.ELDER_GUARDIAN_HURT, 4, 0.5F);
            queueAttack(STUN);
        }
        // The spines are drawn in while the eye is open or shut in pain
        if (attack() != BEAM && attack() != STUN && !source.is(DamageTypeTags.AVOIDS_GUARDIAN_THORNS) && !source.is(DamageTypes.THORNS) && source.getDirectEntity() instanceof LivingEntity e) e.hurt(damageSources().thorns(this), 4);
        return true;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        spinesO = spines;
        spines += ((attack() == BEAM || attack() == STUN ? 0 : 1) - spines) * 0.25F;
        if (level().isClientSide || !isAlive() || isInWater() || !onGround() || attack() != NONE) return;
        setDeltaMovement(getDeltaMovement().add((random.nextFloat() * 2 - 1) * 0.35, 0.42, (random.nextFloat() * 2 - 1) * 0.35)); // stranded
        setOnGround(false);
        hasImpulse = true;
        sound(SoundEvents.GUARDIAN_FLOP, 1.5F, 0.6F);
    }

    // ---- swimming
    @Override
    public void travel(Vec3 input) {
        if (isControlledByLocalInstance() && isInWater()) glide(input, 0.9);
        else super.travel(input);
    }

    @Override
    protected PathNavigation createNavigation(Level level) { return new WaterBoundPathNavigation(this, level); }

    @Override
    protected void addMovementGoals() {
        goalSelector.addGoal(2, new ChaseGoal());
        goalSelector.addGoal(5, new RandomSwimmingGoal(this, 0.6, 30));
    }

    @Override
    protected boolean floatsFreely() { return true; }

    @Override
    public boolean canBreatheUnderwater() { return true; }

    @Override
    public boolean isPushedByFluid() { return false; }

    @Override
    public boolean checkSpawnObstruction(LevelReader level) { return level.isUnobstructed(this); }

    @Override
    public MobType getMobType() { return MobType.WATER; }

    @Override
    protected float getStandingEyeHeight(Pose pose, EntityDimensions size) { return 1.45F; }

    @Override
    public boolean isAlliedTo(Entity e) { return e instanceof Guardian || e instanceof MutantGuardian || super.isAlliedTo(e); }

    @Override
    protected SoundEvent getAmbientSound() { return isInWaterOrBubble() ? SoundEvents.ELDER_GUARDIAN_AMBIENT : SoundEvents.ELDER_GUARDIAN_AMBIENT_LAND; }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return isInWaterOrBubble() ? SoundEvents.ELDER_GUARDIAN_HURT : SoundEvents.ELDER_GUARDIAN_HURT_LAND; }

    @Override
    protected SoundEvent getDeathSound() { return isInWaterOrBubble() ? SoundEvents.ELDER_GUARDIAN_DEATH : SoundEvents.ELDER_GUARDIAN_DEATH_LAND; }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {}
}
