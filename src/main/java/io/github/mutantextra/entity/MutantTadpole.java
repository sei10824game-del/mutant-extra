package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.animal.frog.Tadpole;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

/** Not finished yet. Give it time, or a slimeball, and it will be. */
public class MutantTadpole extends MutantSwimmer {
    public static final int BITE = 0, WRIGGLE = 1, JELLY = 2, GROW = 3, STUNNED = 4;
    private static final Predicate<ItemStack> SLIME = i -> i.is(Items.SLIME_BALL);
    private static final int PATIENCE = 18;

    private final Set<LivingEntity> rammed = new HashSet<>();
    private float poked, course;

    public MutantTadpole(EntityType<? extends MutantTadpole> type, Level level) {
        super(type, level, Tadpole.class, new Attack(22, 10, 0, 2.4), new Attack(54, 110, 3, 14), new Attack(40, 110, 4, 20), new Attack(120, 500, 0, 40), new Attack(60, 0, 0, -1));
        exposedIn(STUNNED);
        voice(null, SoundEvents.TADPOLE_HURT, SoundEvents.TADPOLE_DEATH);
    }

    public static AttributeSupplier.Builder attributes() { return stats(90, 8, 0.34, 0); }

    @Override
    protected boolean canStart(int id, LivingEntity target) { return id != GROW || getHealth() < getMaxHealth() * 0.6F || nearbyItem(SLIME, 8) != null; }

    @Override
    protected int choose(List<Integer> usable) { return usable.contains(GROW) ? GROW : super.choose(usable); }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case BITE -> {
                if (tick < 7) face(target, 35);
                if (tick != 7) return;
                strike(ahead(1.6, 0.6), 1.8, 1, 0.3, 0.1);
                sound(SoundEvents.SLIME_ATTACK, 2, 1.2F);
            }
            case WRIGGLE -> { // left, right, left: nobody knows where it is going, the tadpole neither
                if (tick < 10) {
                    face(target, 40);
                    course = getYRot();
                    rammed.clear();
                    return;
                }
                if (tick > 44) return;
                if (target != null && tick % 9 == 0) course = Mth.approachDegrees(course, (float) (Mth.atan2(target.getZ() - getZ(), target.getX() - getX()) * Mth.RAD_TO_DEG) - 90, 60);
                faceYaw(course + Mth.sin((tick - 10) * 0.55F) * 38, 60);
                ram(forward(), 0.8, rammed, 0.9F, 0.3, SoundEvents.SLIME_ATTACK);
                if (tick % 9 == 0) rammed.clear();
            }
            case JELLY -> {
                if (tick < 30) face(target, 15);
                if (tick != 10 && tick != 19 && tick != 28) return;
                Shard.lob(MutantExtra.JELLY_GLOB.get(), this, ahead(0.8, 1), target == null ? ahead(8, 0) : target.position().add((random.nextDouble() - 0.5) * 2, 0, (random.nextDouble() - 0.5) * 2), 22);
                sound(SoundEvents.SLIME_JUMP, 2, 0.8F);
            }
            case GROW -> {
                if (tick == 0) {
                    poked = 0;
                    ItemEntity food = nearbyItem(SLIME, 8);
                    if (food != null) {
                        food.getItem().shrink(1);
                        if (food.getItem().isEmpty()) food.discard();
                        sound(SoundEvents.FROG_EAT, 3, 1.2F);
                    }
                }
                if (tick % 4 == 0) particles(ParticleTypes.HAPPY_VILLAGER, position().add(0, 0.7, 0), 4, 0.9, 0);
                if (tick % 20 == 10) sound(SoundEvents.SLIME_BLOCK_PLACE, 2, 0.5F + tick / 120F);
                if (tick == 116) grow();
            }
            case STUNNED -> reel(tick, 60, 1.6);
            default -> {}
        }
    }

    private void grow() {
        MutantFrog frog = MutantExtra.FROG.get().create(level());
        if (frog == null) return;
        frog.moveTo(getX(), getY(), getZ(), getYRot(), 0);
        frog.adapt(level());
        frog.setHealth(Math.max(frog.getMaxHealth() * 0.5F, frog.getMaxHealth() * getHealth() / getMaxHealth()));
        frog.setCustomName(getCustomName());
        if (isPersistenceRequired()) frog.setPersistenceRequired();
        frog.setTarget(getTarget());
        level().addFreshEntity(frog);
        frog.particles(ParticleTypes.EXPLOSION, position().add(0, 0.8, 0), 4, 0.8, 0);
        frog.sound(SoundEvents.FROG_AMBIENT, 5, 0.5F);
        discard();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        float before = getHealth();
        if (!super.hurt(source, amount)) return false;
        if (!level().isClientSide && isAlive() && attack() == GROW && (poked += before - getHealth()) >= PATIENCE) queueAttack(STUNNED);
        return true;
    }

    @Override
    protected SoundEvent flopSound() { return SoundEvents.TADPOLE_FLOP; }
}
