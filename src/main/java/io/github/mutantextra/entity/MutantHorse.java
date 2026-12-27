package io.github.mutantextra.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

/** Eight legs, one temper. Runs down whoever annoyed it and does not stop for walls either. */
public class MutantHorse extends MutantAnimal {
    public static final int STOMP = 0, GALLOP = 1, KICK = 2, NEIGH = 3, TREAT = 4, STUNNED = 5;
    static final Predicate<ItemStack> GOLDEN = i -> i.is(Items.GOLDEN_CARROT) || i.is(Items.GOLDEN_APPLE) || i.is(Items.ENCHANTED_GOLDEN_APPLE);

    private final Set<LivingEntity> rammed = new HashSet<>();

    public MutantHorse(EntityType<? extends MutantHorse> type, Level level) {
        super(type, level, Horse.class, new Attack(36, 14, 0, 3.2), new Attack(80, 150, 4, 22), new Attack(30, 50, 0, 3.4), new Attack(50, 320, 0, 20), new Attack(70, 200, 0, 60), new Attack(70, 0, 0, -1));
        exposedIn(STUNNED);
        voice(SoundEvents.HORSE_AMBIENT, SoundEvents.HORSE_HURT, SoundEvents.HORSE_DEATH);
    }

    public static AttributeSupplier.Builder attributes() { return stats(190, 12, 0.36, 4); }

    @Override
    protected boolean canStart(int id, LivingEntity target) { return id != TREAT || nearbyItem(GOLDEN, 10) != null; }

    @Override
    protected int choose(List<Integer> usable) { return usable.contains(TREAT) ? TREAT : super.choose(usable); }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case STOMP -> {
                if (tick < 12) face(target, 20);
                if (tick == 2) sound(SoundEvents.HORSE_ANGRY, 2, 0.6F);
                if (tick != 18) return;
                strike(ahead(2.4, 0.5), 2.8, 1.1F, 0.7, 0.35);
                particles(ParticleTypes.POOF, ahead(2.2, 0.2), 24, 1, 0.08);
                sound(SoundEvents.GENERIC_EXPLODE, 1, 1.4F);
            }
            case GALLOP -> {
                if (tick < 14) {
                    face(target, 25);
                    if (tick == 1) sound(SoundEvents.HORSE_ANGRY, 3, 0.5F);
                    rammed.clear();
                    return;
                }
                if (tick > 70) return;
                face(target, 4);
                if (tick % 24 == 0) rammed.clear();
                ram(forward(), 0.95, rammed, 1, 0.5, SoundEvents.PLAYER_ATTACK_KNOCKBACK);
                if (tick % 3 == 0) sound(SoundEvents.HORSE_GALLOP, 2, 0.8F);
                particles(ParticleTypes.POOF, position().add(0, 0.2, 0), 4, 0.8, 0.03);
                if (tick > 17 && horizontalCollision) queueAttack(STUNNED);
            }
            case KICK -> { // turns its back on you, which is worse
                if (tick < 11 && target != null) faceYaw((float) (Mth.atan2(target.getZ() - getZ(), target.getX() - getX()) * Mth.RAD_TO_DEG) + 90, 45);
                if (tick != 12) return;
                strike(ahead(-2.4, 1.1), 2.7, 1.3F, 2.1, 0.5);
                sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 3, 0.5F);
            }
            case NEIGH -> {
                if (tick == 14) {
                    for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(16), e -> e instanceof AbstractHorse || e == this)) {
                        e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 300, 1));
                        e.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 300));
                    }
                    for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(9), this::canStrike)) {
                        push(e, e.position().subtract(position()), 0.8, 0.2);
                        e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 160), this);
                        e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1), this);
                    }
                    particles(ParticleTypes.ANGRY_VILLAGER, position().add(0, 2.8, 0), 8, 0.8, 0);
                    sound(SoundEvents.HORSE_AMBIENT, 5, 0.5F);
                }
            }
            case TREAT -> { // everybody has a price
                if (tick == 0) {
                    ItemEntity food = nearbyItem(GOLDEN, 10);
                    if (food == null) {
                        endAttack();
                        return;
                    }
                    food.getItem().shrink(1);
                    if (food.getItem().isEmpty()) food.discard();
                }
                if (tick % 6 == 0 && tick < 54) {
                    heal(2);
                    sound(SoundEvents.HORSE_EAT, 2, 0.7F);
                }
                if (tick != 60) return;
                setLastHurtByMob(null);
                setTarget(null);
                particles(ParticleTypes.HEART, position().add(0, 2.4, 0), 8, 0.8, 0);
            }
            case STUNNED -> reel(tick, 70, 3);
            default -> {}
        }
    }

    @Override
    public boolean causeFallDamage(float distance, float power, DamageSource source) { return super.causeFallDamage(distance - 7, power, source); }
}
