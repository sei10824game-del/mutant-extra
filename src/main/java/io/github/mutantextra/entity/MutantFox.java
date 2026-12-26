package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;

/** Nine tails, nine lights. Takes what you hold in your hand and lets go only when it hurts. */
public class MutantFox extends MutantAnimal {
    public static final int BITE = 0, POUNCE = 1, FOXFIRE = 2, STEAL = 3, VANISH = 4, STUCK = 5;

    private final Set<LivingEntity> rammed = new HashSet<>();

    public MutantFox(EntityType<? extends MutantFox> type, Level level) {
        super(type, level, Fox.class, new Attack(26, 10, 0, 2.6), new Attack(60, 100, 3, 14), new Attack(48, 140, 3, 22), new Attack(36, 260, 3, 13), new Attack(30, 280, 0, 18), new Attack(56, 0, 0, -1));
        exposedIn(STUCK);
        voice(SoundEvents.FOX_AGGRO, SoundEvents.FOX_HURT, SoundEvents.FOX_DEATH);
        setGuaranteedDrop(EquipmentSlot.MAINHAND);
    }

    public static AttributeSupplier.Builder attributes() { return stats(130, 9, 0.34, 2); }

    @Override
    protected boolean canStart(int id, LivingEntity target) {
        return switch (id) {
            case STEAL -> getMainHandItem().isEmpty() && !target.getMainHandItem().isEmpty();
            case VANISH -> getHealth() < getMaxHealth() * 0.75F;
            default -> true;
        };
    }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case BITE -> {
                if (tick < 16) face(target, 30);
                if (tick != 7 && tick != 15) return;
                strike(ahead(1.9, 0.9), 2, 0.7F, 0.3, 0.1);
                sound(SoundEvents.FOX_BITE, 2, 0.6F);
            }
            case POUNCE -> {
                if (tick < 12) face(target, 40);
                if (tick == 12) {
                    jumpAt(target == null ? ahead(5, 0) : target.position(), 0.8);
                    sound(SoundEvents.FOX_SCREECH, 3, 0.8F);
                }
                if (tick < 16 || !onGround() && !isInWater()) return;
                boolean caught = strike(position().add(0, 0.6, 0), 2.6, 1.5F, 0.5, 0.2) > 0;
                particles(new BlockParticleOption(ParticleTypes.BLOCK, getBlockStateOn()), position(), 40, 0.8, 0.2);
                sound(SoundEvents.SNOW_BREAK, 2, 0.6F);
                if (caught) endAttack(); else queueAttack(STUCK); // nose first into the ground
            }
            case FOXFIRE -> {
                if (tick < 34) face(target, 15);
                if (tick < 12 || tick > 32 || tick % 5 != 2) return;
                Shard fire = new Shard(MutantExtra.FOXFIRE.get(), level(), this).chase(target);
                fire.setPos(ahead(-1.2, 2.2));
                fire.shoot(random.nextDouble() - 0.5, 0.9, random.nextDouble() - 0.5, 0.62F, 0);
                level().addFreshEntity(fire);
                sound(SoundEvents.SOUL_ESCAPE, 5, 0.8F);
            }
            case STEAL -> {
                if (tick < 8) {
                    face(target, 40);
                    rammed.clear();
                    return;
                }
                if (tick > 24) return;
                ram(forward(), 0.95, rammed, 0.4F, 0.2, SoundEvents.FOX_BITE);
                for (LivingEntity e : rammed) if (getMainHandItem().isEmpty() && !e.getMainHandItem().isEmpty()) {
                    setItemSlot(EquipmentSlot.MAINHAND, e.getMainHandItem().copy());
                    e.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
                    sound(SoundEvents.ITEM_PICKUP, 3, 0.6F);
                }
            }
            case VANISH -> {
                if (tick == 4) sound(SoundEvents.ILLUSIONER_PREPARE_MIRROR, 3, 1.2F);
                if (tick != 10) return;
                particles(ParticleTypes.SOUL_FIRE_FLAME, position().add(0, 1, 0), 60, 0.8, 0.08);
                addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 100, 0, false, false)); // the lights on its tails stay
                if (target != null) for (int i = 0; i < 12; i++) if (MutantEndermite.teleport(this, target.position().add(new Vec3(4, 0, 0).yRot(random.nextFloat() * Mth.TWO_PI)))) break;
            }
            case STUCK -> {
                if (tick % 6 == 0) {
                    particles(new BlockParticleOption(ParticleTypes.BLOCK, getBlockStateOn()), ahead(1.2, 0.1), 16, 0.4, 0.15);
                    sound(SoundEvents.FOX_SNIFF, 2, 0.6F);
                }
            }
            default -> {}
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!super.hurt(source, amount)) return false;
        if (!level().isClientSide && isAlive() && amount >= 6 && !getMainHandItem().isEmpty()) {
            spawnAtLocation(getMainHandItem().copy(), 1);
            setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        }
        return true;
    }
}
