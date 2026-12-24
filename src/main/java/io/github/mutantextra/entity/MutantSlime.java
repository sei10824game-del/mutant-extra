package io.github.mutantextra.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Hopping devourer: swallows its victim whole and sheds smaller slimes as it is cut down. */
public class MutantSlime extends MutantMob {
    public static final int SLAP = 0, LEAP = 1, ENGULF = 2, SPIT = 3;
    private static final int SPLITS = 5;
    private static final float BREAK_FREE_DAMAGE = 20;

    /** Client-side squash and stretch, same idea as the vanilla slime. */
    public float squish, squishO, squishTarget;
    private boolean wasOnGround;
    private boolean holding;
    private float hurtWhileHolding;

    public MutantSlime(EntityType<? extends MutantSlime> type, Level level) {
        super(type, level, new Attack(20, 12, 0, 2.6), new Attack(80, 110, 3, 16), new Attack(72, 220, 0, 2.4), new Attack(32, 90, 5, 22));
        moveControl = new HopControl();
    }

    public static AttributeSupplier.Builder attributes() { return stats(180, 9, 0.5, 0); }

    @Override
    protected boolean canStart(int id, LivingEntity target) {
        return switch (id) {
            case LEAP -> onGround();
            case ENGULF -> !target.isPassenger() && target.getBbWidth() < 1.5F && target.getBbHeight() < 2.8F;
            default -> true;
        };
    }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case SLAP -> {
                if (tick < 8) face(target, 20);
                if (tick == 9) {
                    sound(SoundEvents.SLIME_ATTACK, 2, 0.5F);
                    strike(ahead(2.4, 0.8), 2.3, 1, 1.1, 0.35);
                }
            }
            case LEAP -> {
                if (tick < 10) face(target, 20);
                if (tick == 10) {
                    Vec3 d = target == null ? forward().scale(5) : target.position().subtract(position());
                    Vec3 flat = new Vec3(d.x, 0, d.z);
                    setDeltaMovement(flat.normalize().scale(Math.min(1.7, flat.length() * 0.105)).add(0, 1.05, 0));
                    hasImpulse = true;
                    sound(SoundEvents.SLIME_JUMP, 2.5F, 0.4F);
                }
                if (tick > 14 && (onGround() || isInWater())) {
                    strike(position(), 4.6, 1.35F, 1, 0.7);
                    particles(ParticleTypes.ITEM_SLIME, position().add(0, 0.3, 0), 120, 2.4, 0.3);
                    particles(ParticleTypes.EXPLOSION, position().add(0, 0.5, 0), 3, 1.2, 0);
                    sound(SoundEvents.SLIME_SQUISH, 3, 0.35F);
                    sound(SoundEvents.GENERIC_EXPLODE, 0.8F, 0.7F);
                    endAttack();
                }
            }
            case ENGULF -> {
                if (tick < 10) face(target, 25);
                if (tick == 10 && target != null && gapTo(target) < 2.6 && target.startRiding(this, true)) {
                    holding = true;
                    hurtWhileHolding = 0;
                    sound(SoundEvents.HONEY_BLOCK_SLIDE, 2.5F, 0.5F);
                } else if (tick > 10) {
                    if (!holding || !(getFirstPassenger() instanceof LivingEntity prey) || !prey.isAlive() || hurtWhileHolding >= BREAK_FREE_DAMAGE || tick >= 66) {
                        release();
                        endAttack();
                    } else if (tick % 10 == 0 && hit(prey, 0.35F)) {
                        heal(2);
                        sound(SoundEvents.SLIME_SQUISH, 1.5F, 0.5F);
                    }
                }
            }
            case SPIT -> {
                face(target, 25);
                if (target != null && (tick == 10 || tick == 15 || tick == 20)) {
                    AcidGlob glob = new AcidGlob(level(), this);
                    glob.setPos(getX() + forward().x * 1.2, getY() + 1.4, getZ() + forward().z * 1.2);
                    Vec3 d = target.position().add(target.getDeltaMovement().multiply(8, 0, 8)).subtract(glob.position());
                    glob.shoot(d.x, d.y + d.horizontalDistance() * 0.28, d.z, 1.15F, 5);
                    level().addFreshEntity(glob);
                    sound(SoundEvents.LLAMA_SPIT, 2, 0.5F);
                }
            }
            default -> {}
        }
    }

    public boolean isHolding() { return holding; }

    private void release() {
        holding = false;
        if (getFirstPassenger() instanceof LivingEntity prey) {
            prey.stopRiding();
            Vec3 out = ahead(getBbWidth() / 2 + 0.8, 0.8);
            if (level().noCollision(prey, prey.getDimensions(prey.getPose()).makeBoundingBox(out))) prey.teleportTo(out.x, out.y, out.z);
            push(prey, forward(), 1.1, 0.5);
            particles(ParticleTypes.ITEM_SLIME, out, 30, 0.5, 0.2);
            sound(SoundEvents.SLIME_JUMP, 2, 0.5F);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypeTags.IS_PROJECTILE)) amount *= 0.5F; // arrows just sink in
        int before = stage();
        float health = getHealth();
        if (!super.hurt(source, amount)) return false;
        if (level().isClientSide) return true;
        hurtWhileHolding += health - getHealth();
        for (int i = before; i > stage() && isAlive(); i--) shed(2);
        return true;
    }

    private int stage() { return Mth.ceil(getHealth() / getMaxHealth() * SPLITS); }

    private void shed(int count) {
        for (int i = 0; i < count; i++) {
            Slime slime = EntityType.SLIME.create(level());
            if (slime == null) return;
            slime.setSize(2, true);
            Vec3 dir = new Vec3(1, 0, 0).yRot(random.nextFloat() * Mth.TWO_PI);
            slime.moveTo(getX() + dir.x * 1.4, getY() + 0.8, getZ() + dir.z * 1.4, random.nextFloat() * 360, 0);
            slime.setDeltaMovement(dir.x * 0.35, 0.4, dir.z * 0.35);
            slime.setTarget(getTarget());
            level().addFreshEntity(slime);
        }
        particles(ParticleTypes.ITEM_SLIME, position().add(0, 1, 0), 40, 1.2, 0.2);
        sound(SoundEvents.SLIME_SQUISH, 2, 0.6F);
    }

    @Override
    public void die(DamageSource source) {
        if (!level().isClientSide && !dead) {
            release();
            shed(4);
        }
        super.die(source);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            squishO = squish;
            squish += (squishTarget - squish) * 0.5F;
            if (onGround() && !wasOnGround) squishTarget = -0.6F;
            else if (!onGround() && wasOnGround) squishTarget = 0.8F;
            wasOnGround = onGround();
            squishTarget *= 0.7F;
        } else if (!holding && isVehicle()) ejectPassengers();
    }

    // ---- the victim is carried inside the body ----
    @Override
    protected void positionRider(Entity rider, Entity.MoveFunction move) { if (hasPassenger(rider)) move.accept(rider, getX(), getY() + 0.35, getZ()); }

    @Override
    public boolean shouldRiderSit() { return false; }

    @Override
    public boolean canRiderInteract() { return true; }

    @Override
    @Nullable
    public LivingEntity getControllingPassenger() { return null; }

    // ---- hopping ----
    private class HopControl extends MoveControl {
        private int delay;

        HopControl() { super(MutantSlime.this); }

        @Override
        public void tick() {
            if (operation != Operation.MOVE_TO) {
                setZza(0);
                return;
            }
            operation = Operation.WAIT;
            double dx = wantedX - getX(), dz = wantedZ - getZ();
            if (dx * dx + dz * dz < 0.05) {
                setZza(0);
                return;
            }
            setYRot(rotlerp(getYRot(), (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90, 30));
            yBodyRot = getYRot();
            if (!onGround() || delay-- <= 0) {
                if (onGround()) {
                    delay = (getTarget() == null ? 24 : 6) + random.nextInt(6);
                    getJumpControl().jump();
                    sound(SoundEvents.SLIME_JUMP, 1, 0.5F);
                }
                setSpeed((float) (speedModifier * getAttributeValue(Attributes.MOVEMENT_SPEED)));
            } else setSpeed(0);
        }
    }

    @Override
    protected void jumpFromGround() {
        super.jumpFromGround();
        Vec3 f = forward().scale(0.42);
        setDeltaMovement(getDeltaMovement().add(f.x, 0.1, f.z));
        hasImpulse = true;
    }

    @Override
    public boolean isAffectedByPotions() { return false; }

    @Override
    public boolean isAlliedTo(Entity e) { return e instanceof Slime || e instanceof MutantSlime || super.isAlliedTo(e); }

    @Override
    protected SoundEvent getAmbientSound() { return SoundEvents.SLIME_SQUISH; }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.SLIME_HURT; }

    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.SLIME_DEATH; }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {}
}
