package io.github.mutantextra.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;

/** Everything it loses grows back. Leave it alone for a moment and the fight starts over. */
public class MutantAxolotl extends MutantSwimmer {
    public static final int BITE = 0, ROLL = 1, TAIL = 2, MIST = 3, PLAY_DEAD = 4;
    private static final int PATIENCE = 20;

    private final Set<LivingEntity> rammed = new HashSet<>();
    private int rest, calm;
    private float poked;

    public MutantAxolotl(EntityType<? extends MutantAxolotl> type, Level level) {
        super(type, level, Axolotl.class, new Attack(26, 12, 0, 2.8), new Attack(50, 120, 4, 15), new Attack(32, 60, 0, 3.6), new Attack(54, 260, 0, 9), new Attack(112, 0, 0, -1));
        exposedIn(PLAY_DEAD);
        voice(SoundEvents.AXOLOTL_IDLE_WATER, SoundEvents.AXOLOTL_HURT, SoundEvents.AXOLOTL_DEATH);
    }

    public static AttributeSupplier.Builder attributes() { return stats(170, 10, 0.3, 3); }

    @Override
    public boolean walks() { return true; }

    @Override
    public boolean requiresCustomPersistence() { return getSpawnType() != MobSpawnType.NATURAL; }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case BITE -> {
                if (tick < 9) face(target, 30);
                if (tick != 9) return;
                strike(ahead(2.1, 0.7), 2.1, 1, 0.3, 0.1);
                sound(SoundEvents.AXOLOTL_ATTACK, 2, 0.6F);
            }
            case ROLL -> {
                if (tick < 12) {
                    face(target, 30);
                    rammed.clear();
                    return;
                }
                if (tick > 38) return;
                ram(forward(), 0.85, rammed, 1.1F, 0.5, SoundEvents.PLAYER_ATTACK_KNOCKBACK);
                particles(isInWater() ? ParticleTypes.BUBBLE : ParticleTypes.SPLASH, position().add(0, 0.7, 0), 10, 0.8, 0.1);
                if (tick == 12) sound(SoundEvents.AXOLOTL_SPLASH, 3, 0.7F);
            }
            case TAIL -> {
                if (tick < 8) face(target, 25);
                if (tick != 13) return;
                strike(position().add(0, 0.7, 0), 3.8, 0.8F, 1.3, 0.35);
                sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2, 0.6F);
            }
            case MIST -> { // out of all six gills
                if (tick == 10) sound(SoundEvents.AXOLOTL_IDLE_AIR, 4, 0.5F);
                if (tick < 12 || tick > 42 || tick % 10 != 2) return;
                heal(4);
                particles(ParticleTypes.CHERRY_LEAVES, position().add(0, 1, 0), 40, 3, 0.05);
                for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(6))) {
                    if (e instanceof Axolotl) e.heal(4);
                    else if (canStrike(e)) {
                        hit(e, 0.2F);
                        e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120), this);
                        e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 1), this);
                    }
                }
            }
            case PLAY_DEAD -> {
                if (tick == 0) {
                    poked = 0;
                    sound(SoundEvents.AXOLOTL_DEATH, 3, 0.8F);
                }
                if (tick < 96 && tick % 10 == 5) {
                    heal(4);
                    particles(ParticleTypes.HEART, position().add(0, 1.4, 0), 1, 0.5, 0);
                    for (Mob hunter : level().getEntitiesOfClass(Mob.class, getBoundingBox().inflate(24), m -> m.getTarget() == this)) hunter.setTarget(null);
                }
                if (tick != 100) return;
                strike(position().add(0, 0.7, 0), 4.2, 1.3F, 1.2, 0.5); // surprise
                particles(ParticleTypes.SPLASH, position().add(0, 0.7, 0), 100, 2, 0.4);
                sound(SoundEvents.AXOLOTL_ATTACK, 4, 0.5F);
            }
            default -> {}
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        float before = getHealth();
        if (!super.hurt(source, amount)) return false;
        if (level().isClientSide || !isAlive()) return true;
        calm = 100;
        if (attack() == PLAY_DEAD) {
            if ((poked += before - getHealth()) >= PATIENCE) endAttack(); // nobody is that dead
        } else if (rest <= 0 && getHealth() < getMaxHealth() * 0.5F) {
            rest = 900;
            queueAttack(PLAY_DEAD);
        }
        return true;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || !isAlive()) return;
        rest--;
        if (--calm < 0 && tickCount % 20 == 0 && isInWaterRainOrBubble()) heal(1);
    }
}
