package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.animal.horse.Llama;
import net.minecraft.world.entity.animal.horse.TraderLlama;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;

/** Guards the caravan with two lances and a very expensive rug. The rug does not like candles. */
public class MutantTraderLlama extends MutantAnimal {
    public static final int LANCE = 0, WHIRL = 1, DYE = 2, BELL = 3, PANIC = 4;

    private final Set<LivingEntity> rammed = new HashSet<>();

    public MutantTraderLlama(EntityType<? extends MutantTraderLlama> type, Level level) {
        super(type, level, TraderLlama.class, new Attack(66, 110, 4, 20), new Attack(46, 60, 0, 3.6), new Attack(52, 100, 4, 22), new Attack(48, 340, 0, 18), new Attack(90, 0, 0, -1));
        exposedIn(PANIC);
        voice(SoundEvents.LLAMA_AMBIENT, SoundEvents.LLAMA_HURT, SoundEvents.LLAMA_DEATH);
    }

    public static AttributeSupplier.Builder attributes() { return stats(190, 12, 0.3, 6); }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case LANCE -> { // as long as itself, twice
                if (tick < 14) {
                    face(target, 25);
                    if (tick == 1) sound(SoundEvents.LLAMA_ANGRY, 3, 0.6F);
                    rammed.clear();
                    return;
                }
                if (tick > 52) return;
                face(target, 5);
                if (tick % 20 == 0) rammed.clear();
                ram(forward(), 0.85, rammed, 1, 0.3, SoundEvents.TRIDENT_HIT);
                for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, AABB.ofSize(ahead(2.6, 1.2), 2.6, 2, 2.6), this::canStrike)) if (rammed.add(e) && hit(e, 1.2F)) {
                    push(e, forward(), 1, 0.3);
                    sound(SoundEvents.TRIDENT_HIT, 2, 0.7F);
                }
            }
            case WHIRL -> {
                if (tick < 10) face(target, 15);
                if (tick != 14 && tick != 26) return;
                strike(position().add(0, 1.2, 0), 4, 0.9F, 1.1, 0.3);
                particles(ParticleTypes.SWEEP_ATTACK, position().add(0, 1.4, 0), 8, 2.2, 0);
                sound(SoundEvents.PLAYER_ATTACK_SWEEP, 3, 0.6F);
            }
            case DYE -> {
                if (tick < 38) face(target, 20);
                if (tick != 14 && tick != 26 && tick != 38) return;
                Shard.lob(MutantExtra.DYE_BOMB.get(), this, ahead(1.3, 3), target == null ? ahead(9, 0) : target.position().add((random.nextDouble() - 0.5) * 2, 0, (random.nextDouble() - 0.5) * 2), 18);
                sound(SoundEvents.LLAMA_SPIT, 3, 0.7F);
            }
            case BELL -> {
                if (tick != 12 && tick != 24 && tick != 36) return;
                sound(SoundEvents.BELL_BLOCK, 4, 0.8F);
                particles(ParticleTypes.NOTE, position().add(0, 3, 0), 6, 1, 1);
                if (tick != 24) return;
                for (Mob e : level().getEntitiesOfClass(Mob.class, getBoundingBox().inflate(14), e -> e == this || e instanceof WanderingTrader || e instanceof Llama || e instanceof MutantLlama || e instanceof MutantWanderingTrader)) {
                    e.heal(16);
                    e.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 160));
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 160));
                }
                for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(9), this::canStrike)) e.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 160), this);
            }
            case PANIC -> { // it was a present!
                if (tick % 14 == 0) sound(SoundEvents.LLAMA_HURT, 3, 1.3F);
                if (tick % 12 == 0) faceYaw(random.nextFloat() * 360, 180);
                if (tick < 80) setDeltaMovement(getDeltaMovement().add(forward().scale(0.07)));
                if (tick % 2 == 0) particles(ParticleTypes.FLAME, position().add(0, 2.2, 0), 3, 0.7, 0.02);
                if (tick != 84) return;
                clearFire();
                sound(SoundEvents.FIRE_EXTINGUISH, 2, 1);
            }
            default -> {}
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean fire = source.is(DamageTypeTags.IS_FIRE), blow = source.getDirectEntity() instanceof LivingEntity;
        if (!super.hurt(source, blow && attack() != PANIC ? amount * 0.7F : amount)) return false; // thick, that rug
        if (!level().isClientSide && isAlive() && attack() != PANIC && (fire || isOnFire())) queueAttack(PANIC);
        return true;
    }

    @Override
    public boolean causeFallDamage(float distance, float power, DamageSource source) { return super.causeFallDamage(distance - 6, power, source); }
}
