package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;

/** Sees with its ears. Shout back, or let it find the wall by itself. */
public class MutantBat extends MutantFlier {
    public static final int BITE = 0, SCREECH = 1, SWARM = 2, SWOOP = 3, STUNNED = 4;

    private final Set<LivingEntity> rammed = new HashSet<>();
    private float jammed;
    private Vec3 line = Vec3.ZERO;

    public MutantBat(EntityType<? extends MutantBat> type, Level level) {
        super(type, level, Bat.class, STUNNED, new Attack(42, 50, 0, 13), new Attack(58, 140, 0, 13), new Attack(46, 200, 3, 22), new Attack(56, 100, 4, 20), new Attack(76, 0, 0, -1));
        voice(SoundEvents.BAT_AMBIENT, SoundEvents.BAT_HURT, SoundEvents.BAT_DEATH);
    }

    public static AttributeSupplier.Builder attributes() { return stats(120, 9, 0.35, 1); }

    /** There are always more bats. */
    @Override
    public boolean requiresCustomPersistence() { return getSpawnType() != MobSpawnType.NATURAL; }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case BITE -> {
                if (tick < 12) {
                    face(target, 25);
                    setDeltaMovement(getDeltaMovement().add(0, 0.02, 0));
                } else if (target == null || tick > 34) endAttack();
                else {
                    face(target, 14);
                    if (!dive(target, 0.9)) return;
                    if (canStrike(target) && hit(target, 1.1F)) {
                        heal(10);
                        particles(ParticleTypes.DAMAGE_INDICATOR, target.position().add(0, 1, 0), 8, 0.3, 0.1);
                    }
                    sound(SoundEvents.GENERIC_DRINK, 2, 1.4F);
                    setDeltaMovement(forward().scale(-0.5).add(0, 0.5, 0));
                    endAttack();
                }
            }
            case SCREECH -> {
                if (tick < 46) face(target, 15);
                if (tick == 0) jammed = 0;
                if (tick != 14 && tick != 25 && tick != 36 && tick != 47) return;
                for (int i = 1; i < 6; i++) particles(ParticleTypes.SONIC_BOOM, ahead(i * 2, 1.2), 1, 0, 0);
                sound(SoundEvents.BAT_HURT, 6, 0.4F);
                for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(13), this::canStrike)) {
                    Vec3 d = e.position().subtract(position());
                    if (new Vec3(d.x, 0, d.z).normalize().dot(forward()) < 0.6 || !hasLineOfSight(e) || !hit(e, 0.45F)) continue;
                    e.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 120), this);
                    e.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 160), this);
                }
            }
            case SWARM -> {
                face(target, 20);
                if (tick != 14 && tick != 20 && tick != 26 && tick != 32 && tick != 38) return;
                Shard bat = new Shard(MutantExtra.BATLING.get(), level(), this).chase(target);
                bat.setPos(position().add(0, 1.6, 0));
                Vec3 d = forward().yRot((random.nextFloat() - 0.5F) * 2.4F).add(0, 0.5, 0);
                bat.shoot(d.x, d.y, d.z, 0.6F, 0);
                level().addFreshEntity(bat);
                sound(SoundEvents.BAT_TAKEOFF, 3, 1.1F);
            }
            case SWOOP -> {
                if (tick < 14) {
                    face(target, 25);
                    rammed.clear();
                    line = (target == null ? forward() : target.position().add(0, target.getBbHeight() * 0.5 - 0.6, 0).subtract(position())).normalize();
                    if (tick == 4) sound(SoundEvents.BAT_LOOP, 3, 0.6F);
                    return;
                }
                if (tick > 38) return;
                setDeltaMovement(line.scale(1.15)); // straight ahead, whatever is there
                hasImpulse = true;
                for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(0.6), this::canStrike)) if (rammed.add(e) && hit(e, 1.4F)) push(e, line, 1.2, 0.35);
                if (tick > 15 && horizontalCollision) {
                    sound(SoundEvents.GENERIC_BIG_FALL, 3, 0.8F);
                    queueAttack(STUNNED);
                }
            }
            case STUNNED -> reel(tick, 76, 2);
            default -> {}
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        float before = getHealth();
        if (!super.hurt(source, amount)) return false;
        if (!level().isClientSide && isAlive() && attack() == SCREECH && (jammed += before - getHealth()) >= 12) queueAttack(STUNNED);
        return true;
    }
}
