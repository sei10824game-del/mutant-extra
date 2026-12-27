package io.github.mutantextra.entity;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.animal.Ocelot;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;

/** Nobody has ever seen it coming. It counts on that, and is badly shaken when it is wrong. */
public class MutantOcelot extends MutantAnimal {
    public static final int BITE = 0, SLASHES = 1, RAKE = 2, STALK = 3, SPOOKED = 4;

    private final Set<LivingEntity> rammed = new HashSet<>();

    public MutantOcelot(EntityType<? extends MutantOcelot> type, Level level) {
        super(type, level, Ocelot.class, new Attack(30, 10, 0, 2.7), new Attack(62, 110, 3, 15), new Attack(64, 150, 0, 2.8), new Attack(76, 220, 5, 20), new Attack(64, 0, 0, -1));
        exposedIn(SPOOKED);
        voice(SoundEvents.OCELOT_AMBIENT, SoundEvents.OCELOT_HURT, SoundEvents.OCELOT_DEATH);
    }

    public static AttributeSupplier.Builder attributes() { return stats(150, 12, 0.38, 2); }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case BITE -> {
                if (tick < 8) face(target, 30);
                if (tick != 8) return;
                strike(ahead(2, 0.9), 2, 1.1F, 0.3, 0.1);
                sound(SoundEvents.PHANTOM_BITE, 2, 0.9F);
            }
            case SLASHES -> { // there and back and there again
                int beat = tick % 18;
                if (beat < 8) {
                    face(target, 60);
                    rammed.clear();
                    if (beat == 6) sound(SoundEvents.OCELOT_AMBIENT, 3, 0.6F);
                } else if (beat < 17 && tick < 54) {
                    int before = rammed.size();
                    ram(forward(), 1.15, rammed, 0.8F, 0.15, SoundEvents.PLAYER_ATTACK_SWEEP);
                    if (rammed.size() > before) particles(ParticleTypes.SWEEP_ATTACK, ahead(1, 1), 2, 0.4, 0);
                }
            }
            case RAKE -> { // holds on with the front, kicks with the back
                if (tick < 9) face(target, 30);
                if (tick == 9 && target != null && gapTo(target) < 2.4 && canStrike(target) && hit(target, 0.4F)) grab(target, 14);
                LivingEntity held = held();
                if (tick > 9 && held == null) {
                    endAttack();
                    return;
                }
                if (tick >= 20 && tick <= 53 && tick % 11 == 9) {
                    hit(held, 0.55F);
                    sound(SoundEvents.PLAYER_ATTACK_STRONG, 2, 1.2F);
                }
                if (tick == 56) release(ahead(2, 0.3), forward(), 1.2, 0.4);
            }
            case STALK -> {
                if (tick == 10) {
                    setInvisible(true);
                    particles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.JUNGLE_LEAVES.defaultBlockState()), position().add(0, 1, 0), 60, 0.9, 0.1);
                    sound(SoundEvents.AZALEA_LEAVES_BREAK, 2, 0.8F);
                }
                if (tick <= 10 || target == null) return;
                face(target, 20);
                if (tick % 5 == 0) particles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.JUNGLE_LEAVES.defaultBlockState()), position().add(0, 0.3, 0), 3, 0.4, 0.05);
                if (gapTo(target) > 1.6 && tick < 66) {
                    Vec3 d = target.position().subtract(position());
                    setDeltaMovement(new Vec3(d.x, 0, d.z).normalize().scale(0.36).add(0, getDeltaMovement().y, 0));
                    return;
                }
                setInvisible(false);
                strike(ahead(1.8, 0.9), 2.4, 1.9F, 0.8, 0.3);
                sound(SoundEvents.OCELOT_AMBIENT, 4, 0.5F);
                endAttack();
            }
            case SPOOKED -> { // tail up and away
                setInvisible(false);
                if (tick == 1) sound(SoundEvents.CAT_HISS, 4, 1.2F);
                LivingEntity from = getLastHurtByMob();
                if (tick % 10 == 1) faceYaw(from == null ? random.nextFloat() * 360 : (float) (Mth.atan2(getZ() - from.getZ(), getX() - from.getX()) * Mth.RAD_TO_DEG) - 90 + random.nextInt(60) - 30, 90);
                if (tick < 46) setDeltaMovement(forward().scale(0.42).add(0, onGround() && horizontalCollision ? 0.42 : getDeltaMovement().y, 0));
                if (tick >= 46) reel(tick - 46, 18, 2);
            }
            default -> {}
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        float before = getHealth();
        if (!super.hurt(source, amount)) return false;
        if (level().isClientSide || !isAlive() || attack() == SPOOKED) return true;
        if (before - getHealth() >= 15 || attack() == STALK && isInvisible()) {
            if (isHolding()) release(ahead(1.5, 0.2), forward(), 0.2, 0.1);
            queueAttack(SPOOKED);
        }
        return true;
    }

    /** Between its front paws, where the hind ones can reach. */
    @Override
    protected void positionRider(Entity rider, Entity.MoveFunction move) {
        Vec3 paws = Vec3.directionFromRotation(0, yBodyRot).scale(1.5);
        if (hasPassenger(rider)) move.accept(rider, getX() + paws.x, getY() + 0.9 - rider.getBbHeight() * 0.3, getZ() + paws.z);
    }

    @Override
    protected void endAttack() {
        if (attack() == STALK) setInvisible(false);
        super.endAttack();
    }

    @Override
    public boolean causeFallDamage(float distance, float power, DamageSource source) { return false; }
}
