package io.github.mutantextra.entity;

import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.ZombifiedPiglin;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Two halves of a swordsman, one of them long dead. Lets everybody be until somebody touches the horde. */
public class MutantZombifiedPiglin extends MutantAnimal {
    public static final int CUT = 0, WHIRL = 1, GRASP = 2, HORDE = 3, DIZZY = 4;

    public MutantZombifiedPiglin(EntityType<? extends MutantZombifiedPiglin> type, Level level) {
        super(type, level, ZombifiedPiglin.class, new Attack(28, 10, 0, 3.4), new Attack(60, 170, 0, 9), new Attack(38, 90, 3.5, 9), new Attack(40, 900, 2, 30), new Attack(60, 0, 0, -1));
    }

    public static AttributeSupplier.Builder attributes() { return stats(170, 11, 0.28, 5); }

    @Override
    protected boolean canStart(int id, LivingEntity target) { return switch (id) { case HORDE -> getHealth() < getMaxHealth() * 0.8F; case GRASP -> hasLineOfSight(target); default -> true; }; }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case CUT -> {
                if (tick < 10) face(target, 18);
                if (tick != 11) return;
                strike(ahead(2.8, 1.3), 2.7, 1, 0.8, 0.25);
                sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2, 0.6F);
            }
            case WHIRL -> {
                if (tick == 2) sound(SoundEvents.ZOMBIFIED_PIGLIN_ANGRY, 3, 0.6F);
                if (tick < 12 || tick > 48) return;
                if (target != null) {
                    Vec3 d = target.position().subtract(position());
                    setDeltaMovement(new Vec3(d.x, 0, d.z).normalize().scale(0.26).add(0, getDeltaMovement().y, 0));
                }
                if (tick % 6 == 0) {
                    strike(position().add(0, 1.2, 0), 3.5, 0.55F, 0.7, 0.15);
                    sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2, 0.5F + tick * 0.01F);
                }
                if (tick % 3 == 0) particles(ParticleTypes.SWEEP_ATTACK, position().add(new Vec3(3, 1.2, 0).yRot(tick * -0.9F)), 1, 0, 0);
                if (tick == 48) queueAttack(DIZZY); // half a brain does not take that well
            }
            case GRASP -> {
                if (tick < 12) face(target, 25);
                if (tick == 10) sound(SoundEvents.SKELETON_HURT, 3, 0.5F);
                if (tick == 14 && target != null && gapTo(target) < 10 && inFront(target.position()) && hasLineOfSight(target) && hit(target, 0.4F)) {
                    push(target, position().subtract(target.position()), Math.min(2.2, gapTo(target) * 0.3), 0.3);
                    sound(SoundEvents.CHAIN_PLACE, 2, 0.6F);
                }
                if (tick > 16 && tick < 24) face(target, 25);
                if (tick == 26) {
                    strike(ahead(2.4, 1.3), 2.6, 1.3F, 0.9, 0.3);
                    sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2, 0.5F);
                }
            }
            case HORDE -> {
                if (tick == 8) sound(SoundEvents.ZOMBIFIED_PIGLIN_ANGRY, 6, 0.4F);
                if (tick > 8 && tick < 22 && tick % 2 == 0) particles(ParticleTypes.SOUL_FIRE_FLAME, position().add(0, 0.1, 0), 12, 1.6, 0.02);
                if (tick == 20) reinforce(EntityType.ZOMBIFIED_PIGLIN, 3);
            }
            case DIZZY -> {
                if (tick % 5 == 0 && tick < 54) particles(ParticleTypes.CRIT, position().add(0, 3, 0), 6, 0.5, 0.05);
            }
            default -> {}
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) { return super.hurt(source, attack() == DIZZY ? amount * 1.75F : amount); }

    @Override
    public MobType getMobType() { return MobType.UNDEAD; }

    @Override
    public boolean requiresCustomPersistence() { return getSpawnType() != MobSpawnType.NATURAL; } // more keep coming, so they also have to go

    @Override
    public boolean fireImmune() { return true; }

    @Override
    protected SoundEvent getAmbientSound() { return isAggressive() ? SoundEvents.ZOMBIFIED_PIGLIN_ANGRY : SoundEvents.ZOMBIFIED_PIGLIN_AMBIENT; }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.ZOMBIFIED_PIGLIN_HURT; }

    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.ZOMBIFIED_PIGLIN_DEATH; }
}
