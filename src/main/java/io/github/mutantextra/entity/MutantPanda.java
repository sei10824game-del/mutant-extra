package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.animal.Panda;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

/** Master of the bamboo staff. Never too busy fighting for a meal, which is the best moment to hit it. */
public class MutantPanda extends MutantAnimal {
    public static final int STAFF = 0, ROLL = 1, THROW = 2, SNEEZE = 3, EAT = 4, DIZZY = 5;
    private static final Predicate<ItemStack> BAMBOO = s -> s.is(Items.BAMBOO);

    private final Set<LivingEntity> rammed = new HashSet<>();
    private int bounces;
    private float patience;

    public MutantPanda(EntityType<? extends MutantPanda> type, Level level) {
        super(type, level, Panda.class, new Attack(34, 14, 0, 4), new Attack(76, 160, 3, 16), new Attack(44, 110, 4, 18), new Attack(36, 150, 0, 6), new Attack(76, 420, 0, 40), new Attack(60, 0, 0, -1));
        exposedIn(EAT, DIZZY);
        voice(SoundEvents.PANDA_AGGRESSIVE_AMBIENT, SoundEvents.PANDA_HURT, SoundEvents.PANDA_DEATH);
    }

    public static AttributeSupplier.Builder attributes() { return stats(200, 11, 0.24, 4); }

    @Override
    protected boolean canStart(int id, LivingEntity target) { return id != EAT || getHealth() < getMaxHealth() / 2 || nearbyItem(BAMBOO, 8) != null; }

    @Override
    protected int choose(List<Integer> usable) { return usable.contains(EAT) ? EAT : super.choose(usable); }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case STAFF -> {
                if (tick < 22) face(target, 14);
                if (tick != 10 && tick != 22) return;
                strike(ahead(2.8, 1.2), 3, tick == 10 ? 0.8F : 1.2F, 0.8, tick == 10 ? 0.15 : 0.5);
                sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2, 0.6F);
                sound(SoundEvents.BAMBOO_HIT, 2, 0.6F);
            }
            case ROLL -> {
                if (tick < 12) {
                    face(target, 30);
                    rammed.clear();
                    bounces = 0;
                    return;
                }
                if (tick > 66) return;
                if (tick > 14 && horizontalCollision) { // off the wall and back again
                    sound(SoundEvents.SLIME_SQUISH, 3, 0.5F);
                    if (++bounces == 2) queueAttack(DIZZY);
                    faceYaw(target == null ? getYRot() + 180 : (float) (Mth.atan2(target.getZ() - getZ(), target.getX() - getX()) * Mth.RAD_TO_DEG) - 90, 180);
                    rammed.clear();
                }
                face(target, 2);
                ram(forward(), 0.65, rammed, 1, 0.7, SoundEvents.PANDA_BITE);
                if (onGround() && tick % 9 == 0) setDeltaMovement(getDeltaMovement().add(0, 0.3, 0));
                if (tick % 6 == 0) sound(SoundEvents.RAVAGER_STEP, 2, 0.8F);
            }
            case THROW -> {
                if (tick < 28) face(target, 15);
                if (tick != 12 && tick != 19 && tick != 26) return;
                shoot(MutantExtra.BAMBOO_JAVELIN.get(), ahead(1.4, 2.6), target, 0, 1.5F, 3);
                sound(SoundEvents.TRIDENT_THROW, 2, 0.8F);
            }
            case SNEEZE -> {
                if (tick < 16) face(target, 15);
                if (tick == 3) sound(SoundEvents.PANDA_PRE_SNEEZE, 4, 0.5F);
                if (tick != 18) return;
                strike(ahead(3.6, 1.6), 3.4, 0.8F, 1.7, 0.4, e -> e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 2)));
                for (int i = 0; i < 6; i++) particles(ParticleTypes.ITEM_SLIME, ahead(1.4 + i * 0.8, 2.2 - i * 0.1), 14, 0.2 + i * 0.14, 0.15);
                if (random.nextInt(3) == 0) spawnAtLocation(Items.SLIME_BALL, 2);
                push(this, forward().scale(-1), 1, 0.3);
                setDeltaMovement(forward().scale(-0.8).add(0, 0.3, 0));
                sound(SoundEvents.PANDA_SNEEZE, 5, 0.5F);
            }
            case EAT -> {
                if (tick == 0) {
                    patience = 15;
                    ItemEntity found = nearbyItem(BAMBOO, 8);
                    if (found != null) {
                        found.getItem().shrink(1);
                        if (found.getItem().isEmpty()) found.discard();
                    }
                }
                if (tick < 14 || tick > 68 || tick % 6 != 0) return;
                heal(3);
                particles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.BAMBOO)), ahead(1, 2), 8, 0.2, 0.08);
                sound(SoundEvents.PANDA_EAT, 2, 0.6F);
            }
            case DIZZY -> reel(tick, 60, 3.4);
            default -> {}
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        float before = getHealth();
        if (!super.hurt(source, amount)) return false;
        if (attack() == EAT && (patience -= before - getHealth()) <= 0) queueAttack(DIZZY); // spoiled its appetite
        return true;
    }
}
