package io.github.mutantextra.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/** Hovers out of reach. Batting one of its own fireballs back at it knocks it out of the sky for a while. */
public class MutantGhast extends MutantMob {
    public static final int BARRAGE = 0, GRAB = 1, WAIL = 2, TEARS = 3, LASH = 4, FALLEN = 5;
    private static final float BREAK_FREE_DAMAGE = 24, REFLECTED_DAMAGE = 30;

    public MutantGhast(EntityType<? extends MutantGhast> type, Level level) {
        super(type, level, new Attack(50, 60, 5, 40), new Attack(110, 220, 0, 18), new Attack(40, 160, 0, 11), new Attack(70, 200, 0, 16), new Attack(24, 30, 0, 3), new Attack(110, 0, 0, -1));
        moveControl = new FlyControl();
    }

    public static AttributeSupplier.Builder attributes() { return stats(150, 10, 0.3, 2); }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case BARRAGE -> {
                face(target, 12);
                if (tick % 12 == 2 && tick < 30) sound(SoundEvents.GHAST_WARN, 4, 0.7F);
                if (tick % 12 == 0 && tick > 0 && tick <= 36) {
                    Vec3 from = ahead(2.6, 1.8), d = target == null ? forward() : target.getEyePosition().subtract(from);
                    LargeFireball ball = new LargeFireball(level(), this, d.x, d.y, d.z, 1);
                    ball.setPos(from);
                    level().addFreshEntity(ball);
                    sound(SoundEvents.GHAST_SHOOT, 4, 0.6F);
                    setDeltaMovement(getDeltaMovement().add(forward().scale(-0.25)));
                }
            }
            case GRAB -> grabTick(tick, target);
            case WAIL -> {
                if (tick < 14) {
                    face(target, 20);
                    if (tick == 2) sound(SoundEvents.GHAST_WARN, 5, 0.4F);
                } else if (tick <= 30 && tick % 4 == 2) {
                    Vec3 at = ahead(0, 2.4);
                    if (tick == 14) sound(SoundEvents.GHAST_SCREAM, 8, 0.4F);
                    particles(ParticleTypes.SONIC_BOOM, ahead(3 + (tick - 14) * 0.4, 1.8), 1, 0, 0);
                    for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(12), this::canStrike)) {
                        Vec3 d = e.getEyePosition().subtract(at);
                        if (d.length() > 13 || flat(d).dot(forward()) < 0.3 || !hasLineOfSight(e)) continue;
                        if (hit(e, 0.35F)) {
                            e.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 160), this);
                            e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200), this);
                        }
                        push(e, d, 0.9, 0.25);
                    }
                }
            }
            case TEARS -> {
                if (tick == 2) sound(SoundEvents.GHAST_AMBIENT, 5, 0.5F);
                if (target != null && tick < 60) {
                    face(target, 12);
                    steer(target.position().add(0, target.getBbHeight() + 5, 0), 0.05);
                }
                if (tick >= 14 && tick < 64) {
                    Shard tear = new Shard(io.github.mutantextra.MutantExtra.TEAR.get(), level(), this);
                    tear.setPos(getX() + random.nextGaussian() * 1.5, getY() + 0.8, getZ() + random.nextGaussian() * 1.5);
                    tear.setDeltaMovement(random.nextGaussian() * 0.06, -0.3, random.nextGaussian() * 0.06);
                    level().addFreshEntity(tear);
                    if (tick % 12 == 2) sound(SoundEvents.GHAST_AMBIENT, 4, 0.7F + random.nextFloat() * 0.2F);
                }
            }
            case LASH -> {
                if (tick < 6) face(target, 20);
                if (tick == 4) sound(SoundEvents.GHAST_WARN, 3, 1);
                if (tick == 10) {
                    strike(position().add(0, 0.5, 0), 4.6, 1.1F, 1.7, 0.45);
                    for (int i = 0; i < 8; i++) particles(ParticleTypes.SWEEP_ATTACK, position().add(new Vec3(3, 0.4, 0).yRot(i * Mth.PI / 4)), 1, 0, 0);
                    sound(SoundEvents.PLAYER_ATTACK_SWEEP, 3, 0.4F);
                }
            }
            case FALLEN -> {
                if (isVehicle()) release(position().add(0, -1.4, 0), forward(), 0.5, 0);
                if (tick < 100 && tick % 6 == 0) particles(ParticleTypes.LARGE_SMOKE, position().add(0, 2.5, 0), 6, 1.2, 0.02);
                if (tick == 40) sound(SoundEvents.GHAST_HURT, 4, 0.4F);
            }
            default -> {}
        }
    }

    /** Dives on the victim, hauls it up while squeezing, then drops it. */
    private void grabTick(int tick, @Nullable LivingEntity target) {
        if (tick < 14) {
            face(target, 25);
            if (tick == 2) sound(SoundEvents.GHAST_WARN, 5, 0.5F);
            return;
        }
        if (!isVehicle()) {
            if (target == null || tick > 54) {
                endAttack();
                return;
            }
            face(target, 25);
            steer(target.position().add(0, target.getBbHeight() + 0.2, 0), 0.13);
            if (getBoundingBox().inflate(0.3, 1.2, 0.3).intersects(target.getBoundingBox()) && !target.isPassenger() && grab(target, BREAK_FREE_DAMAGE)) {
                attackTick = 55; // however long the dive took, the lift lasts the same
                sound(SoundEvents.GHAST_SCREAM, 4, 0.7F);
            }
            return;
        }
        LivingEntity prey = held();
        if (prey == null || tick >= 104) {
            release(position().add(0, -1.4, 0), forward(), 0.5, 0);
            endAttack();
            return;
        }
        setDeltaMovement(getDeltaMovement().add(0, 0.03, 0));
        if (tick % 12 == 0 && hit(prey, 0.35F)) sound(SoundEvents.PLAYER_HURT_SWEET_BERRY_BUSH, 2, 0.5F);
    }

    private void steer(Vec3 at, double power) {
        Vec3 d = at.subtract(position());
        setDeltaMovement(getDeltaMovement().add(d.normalize().scale(Math.min(power, d.length() * 0.06))));
    }

    private static Vec3 flat(Vec3 v) { return new Vec3(v.x, 0, v.z).normalize(); }

    /** One of its own, batted back. The trophy shoots a subclass, which does not count. */
    private static boolean isReflected(DamageSource source) { return source.getDirectEntity() != null && source.getDirectEntity().getClass() == LargeFireball.class && source.getEntity() instanceof Player; }

    @Override
    public boolean isInvulnerableTo(DamageSource source) { return !isReflected(source) && super.isInvulnerableTo(source); }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.getEntity() == this) return false;
        if (isReflected(source)) {
            amount = REFLECTED_DAMAGE;
            if (!level().isClientSide && attack() != FALLEN) {
                sound(SoundEvents.GHAST_SCREAM, 6, 0.5F);
                queueAttack(FALLEN);
            }
        }
        return super.hurt(source, attack() == FALLEN ? amount * 1.5F : amount);
    }

    @Override
    public void die(DamageSource source) {
        if (!level().isClientSide) ejectPassengers();
        super.die(source);
    }

    @Override
    public void tick() {
        boolean flying = !onGround();
        super.tick();
        if (level().isClientSide) return;
        if (!isHolding() && isVehicle()) ejectPassengers();
        if (attack() == FALLEN && flying && onGround()) {
            strike(position(), 3.5, 0.8F, 0.8, 0.4);
            particles(ParticleTypes.EXPLOSION, position().add(0, 0.5, 0), 4, 1.5, 0);
            sound(SoundEvents.GENERIC_EXPLODE, 2, 0.6F);
        }
    }

    // ---- the victim dangles from the tentacles
    @Override
    protected void positionRider(Entity rider, Entity.MoveFunction move) { if (hasPassenger(rider)) move.accept(rider, getX(), getY() + 0.4 - rider.getBbHeight() * 0.8, getZ()); }

    // ---- flight
    @Override
    public void travel(Vec3 input) {
        if (isControlledByLocalInstance() && attack() != FALLEN && !isDeadOrDying()) glide(Vec3.ZERO, 0.91);
        else super.travel(Vec3.ZERO);
    }

    @Override
    public boolean onClimbable() { return false; }

    @Override
    protected boolean floatsFreely() { return true; }

    @Override
    protected void addMovementGoals() { goalSelector.addGoal(4, new HoverGoal()); }

    private boolean clear(Vec3 step) { return level().noCollision(this, getBoundingBox().expandTowards(step)); }

    /** Drifts between open spots: around and above the target, or anywhere near when there is none. */
    private class HoverGoal extends Goal {
        HoverGoal() { setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }

        @Override
        public boolean canUse() { return true; }

        @Override
        public boolean requiresUpdateEveryTick() { return true; }

        @Override
        public void tick() {
            LivingEntity target = getTarget();
            face(target, 10);
            if (tickCount % 5 != 0 || getMoveControl().hasWanted() && random.nextInt(target == null ? 32 : 12) != 0) return;
            Vec3 around = target == null ? position() : target.position().add(0, 6, 0);
            double reach = target == null ? 14 : 9;
            for (int i = 0; i < 8; i++) {
                Vec3 at = around.add((random.nextDouble() * 2 - 1) * reach, (random.nextDouble() * 2 - 1) * reach * 0.35, (random.nextDouble() * 2 - 1) * reach);
                int ground = level().getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(at.x), Mth.floor(at.z));
                if (target == null && at.y > ground + 16 || !level().hasChunkAt(BlockPos.containing(at))) continue; // do not drift off into the sky
                if (reachable(at)) {
                    getMoveControl().setWantedPosition(at.x, at.y, at.z, 1);
                    return;
                }
            }
        }

        private boolean reachable(Vec3 at) {
            Vec3 d = at.subtract(position());
            int steps = Mth.ceil(d.length() / 2);
            for (int i = 1; i <= steps; i++) if (!level().noCollision(MutantGhast.this, getBoundingBox().move(d.scale((double) i / steps)).expandTowards(0, -1.5, 0)) && i > 1) return false;
            return true;
        }
    }

    private class FlyControl extends MoveControl {
        FlyControl() { super(MutantGhast.this); }

        @Override
        public void tick() {
            if (operation != Operation.MOVE_TO || attack() != NONE) return;
            Vec3 d = new Vec3(wantedX - getX(), wantedY - getY(), wantedZ - getZ());
            if (d.length() < 1 || !clear(d.normalize())) {
                operation = Operation.WAIT;
                return;
            }
            setDeltaMovement(getDeltaMovement().add(d.normalize().scale(getTarget() == null ? 0.012 : 0.03)));
            if (getTarget() == null) faceYaw((float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90, 4);
        }
    }

    @Override
    protected float getStandingEyeHeight(Pose pose, EntityDimensions size) { return 2.9F; }

    @Override
    public boolean fireImmune() { return true; }

    @Override
    public boolean isAlliedTo(Entity e) { return e instanceof Ghast || e instanceof MutantGhast || super.isAlliedTo(e); }

    @Override
    protected SoundEvent getAmbientSound() { return SoundEvents.GHAST_AMBIENT; }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.GHAST_HURT; }

    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.GHAST_DEATH; }

    @Override
    protected float getSoundVolume() { return 5; }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {}
}
