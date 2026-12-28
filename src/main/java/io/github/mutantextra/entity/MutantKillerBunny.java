package io.github.mutantextra.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Small for a mutant, and the worst of the lot. Only explosions impress it. */
public class MutantKillerBunny extends MutantMob {
    public static final int BITE = 0, LUNGE = 1, FLURRY = 2, THROAT = 3, CALL = 4, STUNNED = 5;
    private final Set<LivingEntity> rammed = new HashSet<>();
    private Vec3 rush = Vec3.ZERO;
    private int caughtAt, nextHop;

    public MutantKillerBunny(EntityType<? extends MutantKillerBunny> type, Level level) {
        super(type, level, new Attack(14, 6, 0, 2.2), new Attack(46, 70, 4, 16), new Attack(58, 130, 1.5, 10), new Attack(80, 170, 1.5, 8), new Attack(40, 500, 0, 30), new Attack(64, 0, 0, -1));
        exposedIn(STUNNED);
        voice(SoundEvents.RABBIT_AMBIENT, SoundEvents.RABBIT_HURT, SoundEvents.RABBIT_DEATH);
    }

    public static AttributeSupplier.Builder attributes() { return stats(160, 9, 0.42, 2); }

    @Override
    protected void addTargetGoals() {
        super.addTargetGoals();
        targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Wolf.class, true));
    }

    @Override
    protected boolean canStart(int id, LivingEntity target) {
        return switch (id) {
            case CALL -> getHealth() < getMaxHealth() * 0.7F;
            case BITE -> true;
            default -> onGround();
        };
    }

    @Override
    protected int choose(List<Integer> usable) { return usable.contains(CALL) ? CALL : super.choose(usable); }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case BITE -> {
                if (tick < 5) face(target, 40);
                if (tick != 5) return;
                sound(SoundEvents.RABBIT_ATTACK, 2, 0.6F);
                if (strike(ahead(1.5, 0.9), 1.6, 1, 0.3, 0.1) > 0) feast(5);
            }
            case LUNGE -> { // straight through whoever is in the way; dodge it in front of a wall
                if (tick < 12) face(target, 40);
                if (tick == 3) sound(SoundEvents.RABBIT_AMBIENT, 3, 0.4F);
                if (tick == 12) {
                    rush = forward();
                    rammed.clear();
                    setDeltaMovement(rush.scale(1.5).add(0, 0.22, 0));
                    sound(SoundEvents.RABBIT_JUMP, 3, 0.5F);
                }
                if (tick < 13 || tick > 23) return;
                int before = rammed.size();
                ram(rush, 1.4, rammed, 1.4F, 0.35, SoundEvents.RABBIT_ATTACK);
                if (rammed.size() > before) feast(4);
                if (tick > 14 && horizontalCollision) crash();
            }
            case FLURRY -> { // five cuts, each from another side
                int cut = (tick - 10) % 8;
                if (tick < 10) face(target, 40);
                if (tick < 10 || tick > 45) return;
                if (cut == 0) {
                    face(target, 360);
                    jumpAt((target == null ? ahead(3, 0) : target.position()).add(forward().yRot((random.nextFloat() - 0.5F) * 1.2F).scale(2.4)), 0.22);
                    sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, 1.5F);
                }
                if (cut == 2 || cut == 4) strike(position().add(0, 0.8, 0), 1.9, 0.6F, 0.15, 0.08, e -> particles(ParticleTypes.CRIT, e.getEyePosition(), 8, 0.3, 0.2));
            }
            case THROAT -> {
                if (tick < 10) face(target, 40);
                if (tick == 10) {
                    caughtAt = 0;
                    if (target != null) jumpAt(target.position(), 0.4);
                    sound(SoundEvents.RABBIT_JUMP, 3, 0.4F);
                }
                if (tick > 11 && tick < 26 && caughtAt == 0 && target != null && gapTo(target) < 1 && canStrike(target) && hit(target, 0.6F) && grab(target, 14)) caughtAt = tick;
                if (tick < 12 || caughtAt == 0) {
                    if (tick == 28) endAttack();
                    return;
                }
                LivingEntity prey = held();
                if (prey == null) { // hurt enough to let go
                    crash();
                    return;
                }
                setDeltaMovement(0, getDeltaMovement().y, 0);
                if ((tick - caughtAt) % 11 == 10 && hit(prey, 0.45F)) {
                    feast(4);
                    sound(SoundEvents.GENERIC_EAT, 2, 0.6F);
                }
                if (tick < caughtAt + 46) return;
                release(ahead(2, 0.5), forward(), 1.3, 0.45);
                sound(SoundEvents.RABBIT_ATTACK, 3, 0.5F);
                endAttack();
            }
            case CALL -> {
                if (tick == 6) sound(SoundEvents.RABBIT_DEATH, 6, 0.4F);
                if (tick != 16 || !(level() instanceof ServerLevel server)) return;
                for (int i = 0; i < 3; i++) {
                    Rabbit one = EntityType.RABBIT.create(server);
                    if (one == null) return;
                    one.setVariant(Rabbit.Variant.EVIL);
                    Brood.release(this, one, 1.6, 0.3);
                }
            }
            case STUNNED -> reel(tick, 64, 2);
            default -> {}
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (isVehicle() && (!isHolding() || attack() != THROAT)) release(ahead(1.5, 0.3), forward(), 0.3, 0.1); // whatever made it stop
    }

    private void crash() {
        sound(SoundEvents.PLAYER_BIG_FALL, 3, 0.6F);
        queueAttack(STUNNED);
    }

    /** What it tears out of others mends itself. */
    private void feast(float amount) {
        heal(amount);
        particles(ParticleTypes.DAMAGE_INDICATOR, ahead(1, 1.2), 4, 0.3, 0.1);
    }

    @Override
    protected void positionRider(Entity rider, Entity.MoveFunction move) {
        Vec3 mouth = Vec3.directionFromRotation(0, yBodyRot).scale(1.5);
        if (hasPassenger(rider)) move.accept(rider, getX() + mouth.x, getY() + 0.35 + Math.sin(tickCount * 0.9) * 0.2, getZ() + mouth.z);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean blast = source.is(DamageTypeTags.IS_EXPLOSION);
        if (!super.hurt(source, blast ? amount * 2 : amount)) return false;
        if (level().isClientSide || !isAlive()) return true;
        if (blast && attack() != STUNNED) crash();
        else if (attack() == NONE && onGround() && tickCount > nextHop && source.getDirectEntity() instanceof LivingEntity e) { // struck, it is gone for a moment
            nextHop = tickCount + 70;
            Vec3 away = position().subtract(e.position()).multiply(1, 0, 1).normalize();
            setDeltaMovement(away.x * 1.1, 0.42, away.z * 1.1);
            hasImpulse = true;
            sound(SoundEvents.RABBIT_JUMP, 2, 0.6F);
        }
        return true;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) { playSound(SoundEvents.RABBIT_JUMP, 0.6F, 0.6F); }
}
