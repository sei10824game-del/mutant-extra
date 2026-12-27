package io.github.mutantextra.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.animal.Salmon;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;

/** Has swum up every waterfall there is. When its end is near it swims harder. */
public class MutantSalmon extends MutantSwimmer {
    public static final int SNAP = 0, SURGE = 1, LEAP = 2, GEYSER = 3, BEACHED = 4;

    private final Set<LivingEntity> rammed = new HashSet<>();
    private Vec3 vent = Vec3.ZERO;

    public MutantSalmon(EntityType<? extends MutantSalmon> type, Level level) {
        super(type, level, Salmon.class, new Attack(26, 10, 0, 2.8), new Attack(62, 120, 4, 17), new Attack(60, 130, 4, 16), new Attack(64, 150, 0, 20), new Attack(60, 0, 0, -1));
        exposedIn(BEACHED);
        voice(SoundEvents.SALMON_AMBIENT, SoundEvents.SALMON_HURT, SoundEvents.SALMON_DEATH);
    }

    public static AttributeSupplier.Builder attributes() { return stats(130, 11, 0.42, 2); }

    /** The light along its flanks comes on for the last run. */
    @Override
    public boolean glows() { return isAlive() && getHealth() < getMaxHealth() * 0.5F; }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case SNAP -> {
                if (tick < 10) face(target, 30);
                if (tick != 10) return;
                strike(ahead(2.2, 0.8), 2, 1, 0.4, 0.15);
                sound(SoundEvents.PHANTOM_BITE, 2, 0.6F);
            }
            case SURGE -> { // there and back again
                int pass = tick % 28;
                if (tick >= 56) return;
                if (pass < 10) {
                    face(target, 40);
                    rammed.clear();
                } else if (pass < 24) {
                    ram(forward(), 1.05, rammed, 1, 0.3, SoundEvents.PLAYER_ATTACK_KNOCKBACK);
                    particles(isInWater() ? ParticleTypes.BUBBLE : ParticleTypes.SPLASH, position().add(0, 0.8, 0), 14, 0.7, 0.2);
                    if (pass == 10) sound(SoundEvents.TRIDENT_RIPTIDE_1, 3, 0.7F);
                }
            }
            case LEAP -> {
                if (tick < 10) face(target, 40);
                if (tick == 10) {
                    jumpAt(target == null ? ahead(6, 0) : target.position(), 0.95);
                    particles(ParticleTypes.SPLASH, position().add(0, 0.8, 0), 90, 1, 0.4);
                    sound(SoundEvents.DOLPHIN_JUMP, 3, 0.5F);
                }
                if (tick > 22) plunge(target, 0.85);
                boolean down = onGround() || isInWater() && (target == null || gapTo(target) < 0.6) || target != null && gapTo(target) < 0.5;
                if (tick < 14 || !down && tick < 56) return;
                particles(ParticleTypes.SPLASH, position().add(0, 0.3, 0), 120, 1.6, 0.4);
                sound(SoundEvents.DOLPHIN_SPLASH, 3, 0.5F);
                if (strike(position().add(0, 0.7, 0), 2.7, 1.5F, 1, 0.5) == 0) queueAttack(BEACHED); // nobody there to break the fall
                else endAttack();
            }
            case GEYSER -> {
                if (tick < 56) face(target, 15);
                int beat = tick % 18;
                if (tick >= 54) return;
                if (beat == 4) vent = target == null ? ahead(5, 0) : target.position();
                if (beat > 4 && beat < 16) particles(ParticleTypes.BUBBLE_POP, vent, 6, 0.9, 0.02);
                if (beat != 16) return;
                strike(vent.add(0, 1, 0), 2, 0.7F, 0.1, 1.05);
                if (level() instanceof ServerLevel server) for (int i = 0; i < 10; i++) server.sendParticles(ParticleTypes.SPLASH, vent.x, vent.y + i * 0.5, vent.z, 14, 0.5, 0.2, 0.5, 0.2);
                sound(SoundEvents.GENERIC_SPLASH, 3, 0.6F);
            }
            case BEACHED -> reel(tick, 60, 2);
            default -> {}
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean lit = glows();
        if (!super.hurt(source, amount)) return false;
        if (!level().isClientSide && !lit && glows()) { // the last run
            addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, -1, 1, false, false));
            addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, -1, 0, false, false));
            sound(SoundEvents.BEACON_ACTIVATE, 2, 1.6F);
        }
        return true;
    }
}
