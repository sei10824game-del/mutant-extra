package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.animal.Squid;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;

/** What sailors told stories about. Whoever it holds gets out by cutting it. */
public class MutantSquid extends MutantSwimmer {
    public static final int SLAP = 0, INK = 1, GRAB = 2, BOMBS = 3, JET = 4, STUNNED = 5;
    private static final float BREAK_FREE_DAMAGE = 14;

    private final Set<LivingEntity> rammed = new HashSet<>();

    public MutantSquid(EntityType<? extends MutantSquid> type, Level level) {
        super(type, level, Squid.class, new Attack(32, 12, 0, 3.6), new Attack(36, 170, 0, 7), new Attack(84, 190, 0, 8), new Attack(44, 110, 5, 24), new Attack(46, 130, 5, 18), new Attack(60, 0, 0, -1));
        exposedIn(STUNNED);
        voice(SoundEvents.SQUID_AMBIENT, SoundEvents.SQUID_HURT, SoundEvents.SQUID_DEATH);
    }

    public static AttributeSupplier.Builder attributes() { return stats(180, 11, 0.32, 3); }

    @Override
    protected boolean canStart(int id, LivingEntity target) { return switch (id) { case JET -> isInWater(); case GRAB -> hasLineOfSight(target); default -> true; }; }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case SLAP -> {
                if (tick < 20) face(target, 20);
                if (tick != 10 && tick != 20) return;
                strike(ahead(2.2, 1.2), 3, 0.75F, 0.8, 0.25);
                sound(SoundEvents.SLIME_ATTACK, 2, 0.5F);
            }
            case INK -> {
                if (tick < 12) face(target, 25);
                if (tick != 12) return;
                Vec3 at = position().add(0, 1.6, 0);
                for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(6.5), this::canStrike)) {
                    e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 120), this);
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1), this);
                }
                particles(ParticleTypes.SQUID_INK, at, 260, 2.6, 0.12);
                setDeltaMovement(forward().scale(-1.3).add(0, 0.25, 0)); // and off it goes, backwards
                hasImpulse = true;
                sound(SoundEvents.SQUID_SQUIRT, 4, 0.5F);
            }
            case GRAB -> {
                if (tick < 14) {
                    face(target, 25);
                    return;
                }
                if (tick == 14) {
                    if (target != null && gapTo(target) < 8.5 && hasLineOfSight(target) && grab(target, BREAK_FREE_DAMAGE)) sound(SoundEvents.SLIME_BLOCK_PLACE, 3, 0.4F);
                    else endAttack();
                    return;
                }
                LivingEntity prey = held();
                if (prey == null) { // dead, or somebody cut it loose: pain opens the arms, and for a moment they stay open
                    boolean cut = getFirstPassenger() instanceof LivingEntity e && e.isAlive();
                    release(ahead(2.4, 1), forward(), 0.4, 0.2);
                    if (cut) queueAttack(STUNNED); else endAttack();
                    return;
                }
                if (tick % 11 == 0) { // any faster and the victim is still immune
                    hit(prey, 0.45F);
                    sound(SoundEvents.SLIME_SQUISH, 2, 0.5F);
                }
                if (tick == 70) {
                    release(ahead(2.4, 1), forward().yRot(random.nextFloat() - 0.5F), 1.6, 0.7);
                    sound(SoundEvents.TRIDENT_RIPTIDE_1, 2, 0.6F);
                }
            }
            case BOMBS -> {
                if (tick < 32) face(target, 15);
                if (tick != 12 && tick != 21 && tick != 30) return;
                Shard.lob(MutantExtra.INK_BOMB.get(), this, ahead(1, 1.4), target == null ? ahead(10, 0) : target.position().add((random.nextDouble() - 0.5) * 2.4, 0, (random.nextDouble() - 0.5) * 2.4), 24);
                sound(SoundEvents.SQUID_SQUIRT, 3, 0.7F);
            }
            case JET -> {
                if (tick < 12) {
                    face(target, 30);
                    rammed.clear();
                    return;
                }
                if (tick > 34) return;
                ram(forward(), 1, rammed, 1.1F, 0.5, SoundEvents.SLIME_ATTACK);
                if (target != null) setDeltaMovement(getDeltaMovement().add(0, Mth.clamp((target.getY() - getY()) * 0.1, -0.3, 0.3), 0));
                particles(ParticleTypes.BUBBLE, position().add(0, 1.4, 0), 14, 0.7, 0.2);
                if (tick == 12) sound(SoundEvents.TRIDENT_RIPTIDE_2, 3, 0.5F);
            }
            case STUNNED -> reel(tick, 60, 4);
            default -> {}
        }
    }

    @Override
    protected void positionRider(Entity rider, Entity.MoveFunction move) {
        Vec3 arms = Vec3.directionFromRotation(0, yBodyRot).scale(1.8);
        if (hasPassenger(rider)) move.accept(rider, getX() + arms.x, getY() + 0.2 + Mth.sin(tickCount * 0.5F) * 0.3, getZ() + arms.z);
    }

    @Override
    protected SoundEvent flopSound() { return SoundEvents.SLIME_SQUISH; }
}
