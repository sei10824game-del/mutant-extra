package io.github.mutantextra.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.animal.Dolphin;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Fast, loud and clever, but it has never been able to leave a toy alone. */
public class MutantDolphin extends MutantSwimmer {
    public static final int SNAP = 0, LEAP = 1, SONAR = 2, TAIL = 3, PLAY = 4;

    public MutantDolphin(EntityType<? extends MutantDolphin> type, Level level) {
        super(type, level, Dolphin.class, new Attack(24, 10, 0, 2.6), new Attack(60, 120, 4, 16), new Attack(46, 130, 3, 18), new Attack(28, 50, 0, 3), new Attack(90, 260, 0, 40));
        exposedIn(PLAY);
        voice(SoundEvents.DOLPHIN_AMBIENT_WATER, SoundEvents.DOLPHIN_HURT, SoundEvents.DOLPHIN_DEATH);
    }

    public static AttributeSupplier.Builder attributes() { return stats(140, 10, 0.5, 2); }

    @Nullable
    private ItemEntity toy() { return level().getEntitiesOfClass(ItemEntity.class, getBoundingBox().inflate(10), ItemEntity::isInWater).stream().findFirst().orElse(null); }

    @Override
    protected boolean canStart(int id, LivingEntity target) { return id == PLAY ? isInWater() && toy() != null : id != LEAP || isInWater(); }

    @Override
    protected int choose(List<Integer> usable) { return usable.contains(PLAY) ? PLAY : super.choose(usable); }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case SNAP -> {
                if (tick < 8) face(target, 30);
                if (tick != 8) return;
                strike(ahead(2, 0.7), 2, 1, 0.4, 0.1);
                sound(SoundEvents.DOLPHIN_ATTACK, 2, 0.7F);
            }
            case LEAP -> {
                if (tick < 10) face(target, 40);
                if (tick == 10) {
                    jumpAt(target == null ? ahead(6, 0) : target.position(), 0.85);
                    particles(ParticleTypes.SPLASH, position().add(0, 0.8, 0), 80, 1, 0.3);
                    sound(SoundEvents.DOLPHIN_JUMP, 3, 0.6F);
                }
                if (tick > 22) plunge(target, 0.9);
                if (tick < 14 || !onGround() && !isInWater() && (target == null || gapTo(target) > 0.6)) return;
                strike(position().add(0, 0.6, 0), 2.6, 1.5F, 1, 0.4);
                particles(ParticleTypes.SPLASH, position().add(0, 0.4, 0), 120, 1.6, 0.4);
                sound(SoundEvents.DOLPHIN_SPLASH, 3, 0.6F);
                endAttack();
            }
            case SONAR -> {
                if (tick < 28) face(target, 12);
                if (tick != 12 && tick != 20 && tick != 28) return;
                Vec3 from = ahead(1.6, 0.8);
                Vec3 aim = (target == null ? forward() : target.getBoundingBox().getCenter().subtract(from)).normalize();
                for (int i = 1; i < 15; i += 2) particles(ParticleTypes.SONIC_BOOM, from.add(aim.scale(i)), 1, 0, 0);
                for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, new AABB(from, from.add(aim.scale(16))).inflate(2), this::canStrike)) {
                    Vec3 d = e.getBoundingBox().getCenter().subtract(from);
                    if (d.length() > 16 || d.normalize().dot(aim) < 0.93 && d.length() > 2 || !hasLineOfSight(e) || !hit(e, 0.5F)) continue;
                    push(e, aim, 0.9, 0.2);
                    e.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 120), this);
                }
                sound(SoundEvents.DOLPHIN_AMBIENT, 5, 0.5F);
            }
            case TAIL -> {
                if (tick < 8) face(target, 25);
                if (tick != 11) return;
                strike(position().add(0, 0.6, 0), 3, 0.9F, 0.5, 1.05);
                particles(ParticleTypes.SPLASH, position().add(0, 0.6, 0), 60, 1.4, 0.3);
                sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2, 0.6F);
            }
            case PLAY -> {
                ItemEntity toy = toy();
                if (toy == null && tick > 30) {
                    endAttack();
                    return;
                }
                if (toy == null) return;
                if (distanceTo(toy) > 2.4) {
                    face(toy, 25);
                    setDeltaMovement(getDeltaMovement().add(toy.position().subtract(position()).normalize().scale(0.06)));
                } else if (tick % 14 == 0) {
                    toy.setDeltaMovement((random.nextDouble() - 0.5) * 0.3, 0.55, (random.nextDouble() - 0.5) * 0.3);
                    toy.hasImpulse = true;
                    sound(SoundEvents.DOLPHIN_PLAY, 3, 0.8F);
                }
            }
            default -> {}
        }
    }
}
