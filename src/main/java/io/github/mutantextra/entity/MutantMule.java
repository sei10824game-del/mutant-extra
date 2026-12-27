package io.github.mutantextra.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.animal.horse.Mule;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

/** Half horse, half donkey, and the halves never agreed about it. */
public class MutantMule extends MutantAnimal {
    public static final int BITE = 0, WHIRL = 1, TOSS = 2, ZIGZAG = 3, QUARREL = 4;
    private static final Predicate<ItemStack> FODDER = i -> i.is(Items.APPLE) || i.is(Items.CARROT) || i.is(Items.WHEAT) || i.is(Items.SUGAR) || MutantHorse.GOLDEN.test(i);

    private final Set<LivingEntity> rammed = new HashSet<>();
    private float grudge, course;

    public MutantMule(EntityType<? extends MutantMule> type, Level level) {
        super(type, level, Mule.class, new Attack(34, 12, 0, 3), new Attack(64, 130, 0, 7), new Attack(42, 90, 0, 3.4), new Attack(70, 130, 4, 20), new Attack(80, 60, 0, 60));
        exposedIn(QUARREL);
        voice(SoundEvents.MULE_AMBIENT, SoundEvents.MULE_HURT, SoundEvents.MULE_DEATH);
    }

    public static AttributeSupplier.Builder attributes() { return stats(210, 12, 0.3, 5); }

    /** It only comes out of a stable, so there is no hurry to clear it away again. */
    @Override
    public boolean requiresCustomPersistence() { return getSpawnType() != MobSpawnType.NATURAL; }

    @Override
    protected boolean canStart(int id, LivingEntity target) { return id != QUARREL || nearbyItem(FODDER, 9) != null; }

    @Override
    protected int choose(List<Integer> usable) { return usable.contains(QUARREL) ? QUARREL : super.choose(usable); }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case BITE -> { // one from each side
                if (tick < 18) face(target, 20);
                if (tick != 9 && tick != 20) return;
                strike(ahead(2.4, 1.4).add(forward().yRot(Mth.HALF_PI).scale(tick == 9 ? -0.6 : 0.6)), 2.2, 0.8F, 0.3, 0.1);
                sound(SoundEvents.HORSE_BREATHE, 3, tick == 9 ? 0.7F : 1.1F);
            }
            case WHIRL -> { // both want to turn, one to the left and one to the right; the left one is stronger
                if (tick < 12 || tick > 56) return;
                if (target != null) {
                    Vec3 d = target.position().subtract(position());
                    setDeltaMovement(getDeltaMovement().scale(0.7).add(new Vec3(d.x, 0, d.z).normalize().scale(0.13)));
                }
                if (tick % 11 == 1) strike(position().add(0, 1, 0), 3.6, 0.65F, 1, 0.35);
                if (tick % 5 == 0) sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2, 0.6F);
                particles(ParticleTypes.POOF, position().add(0, 0.2, 0), 3, 1.4, 0.05);
            }
            case TOSS -> {
                if (tick < 11) face(target, 25);
                if (tick == 12 && strike(ahead(2.2, 1), 2.4, 0.5F, 0.05, 1) > 0) sound(SoundEvents.LLAMA_SWAG, 3, 0.6F);
                if (tick != 27) return;
                strike(ahead(2.2, 2), 3, 1.2F, 2, 0.4); // and never lets it touch the ground
                sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 3, 0.5F);
            }
            case ZIGZAG -> {
                if (tick < 12) {
                    face(target, 25);
                    course = getYRot();
                    rammed.clear();
                    return;
                }
                if (tick > 60) return;
                if (target != null) course = Mth.approachDegrees(course, (float) (Mth.atan2(target.getZ() - getZ(), target.getX() - getX()) * Mth.RAD_TO_DEG) - 90, 6);
                faceYaw(course + ((tick / 9) % 2 == 0 ? 42 : -42), 30);
                if (tick % 22 == 0) rammed.clear();
                ram(forward(), 0.85, rammed, 1, 0.45, SoundEvents.PLAYER_ATTACK_KNOCKBACK);
                if (tick % 3 == 0) sound(SoundEvents.HORSE_GALLOP, 2, 0.7F);
            }
            case QUARREL -> {
                if (tick == 0) {
                    grudge = 0;
                    ItemEntity food = nearbyItem(FODDER, 9);
                    if (food != null) { // mine!
                        food.getItem().shrink(1);
                        if (food.getItem().isEmpty()) food.discard();
                    }
                }
                if (tick % 12 == 4 && tick < 70) {
                    sound(tick % 24 == 4 ? SoundEvents.HORSE_ANGRY : SoundEvents.DONKEY_ANGRY, 3, 0.8F);
                    particles(ParticleTypes.ANGRY_VILLAGER, ahead(1.6, 3), 2, 0.6, 0);
                }
            }
            default -> {}
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        float before = getHealth();
        if (!super.hurt(source, amount)) return false;
        if (level().isClientSide || !isAlive() || attack() == QUARREL) return true;
        if ((grudge += before - getHealth()) >= 50) queueAttack(QUARREL); // that was your fault
        return true;
    }
}
