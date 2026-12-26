package io.github.mutantextra.entity;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.InstrumentTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.item.InstrumentItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;

/** Rams whatever it can see, mountains included. The mountain usually wins, and each time costs it a horn. */
public class MutantGoat extends MutantAnimal {
    public static final int BUTT = 0, RAM = 1, LEAP = 2, SCREAM = 3, STUNNED = 4;
    private static final EntityDataAccessor<Byte> HORNS = SynchedEntityData.defineId(MutantGoat.class, EntityDataSerializers.BYTE);

    private final Set<LivingEntity> rammed = new HashSet<>();

    public MutantGoat(EntityType<? extends MutantGoat> type, Level level) {
        super(type, level, Goat.class, new Attack(28, 12, 0, 3), new Attack(56, 130, 4, 20), new Attack(70, 150, 3, 16), new Attack(46, 170, 0, 9), new Attack(66, 0, 0, -1));
        exposedIn(STUNNED);
        voice(SoundEvents.GOAT_SCREAMING_AMBIENT, SoundEvents.GOAT_SCREAMING_HURT, SoundEvents.GOAT_SCREAMING_DEATH);
    }

    public static AttributeSupplier.Builder attributes() { return stats(150, 10, 0.31, 3); }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(HORNS, (byte) 2);
    }

    public int horns() { return entityData.get(HORNS); }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case BUTT -> {
                if (tick < 10) face(target, 20);
                if (tick != 11) return;
                strike(ahead(2.4, 1.2), 2.3, 0.7F + horns() * 0.2F, 1.4, 0.35);
                sound(SoundEvents.GOAT_RAM_IMPACT, 2, 0.6F);
            }
            case RAM -> {
                if (tick < 14) {
                    face(target, 30);
                    if (tick == 1) sound(SoundEvents.GOAT_SCREAMING_PREPARE_RAM, 4, 0.5F);
                    if (tick % 4 == 0) particles(new BlockParticleOption(ParticleTypes.BLOCK, getBlockStateOn()), position(), 14, 0.6, 0.15);
                    rammed.clear();
                    return;
                }
                if (tick > 48) return;
                int before = rammed.size();
                ram(forward(), 1.05, rammed, 0.7F + horns() * 0.45F, 0.7, SoundEvents.GOAT_SCREAMING_RAM_IMPACT);
                if (rammed.size() > before) for (LivingEntity e : rammed) push(e, forward(), 2, 0.7);
                if (tick % 4 == 0) sound(SoundEvents.GOAT_STEP, 3, 0.6F);
                if (tick > 17 && horizontalCollision) crash();
            }
            case LEAP -> {
                if (tick < 12) face(target, 30);
                if (tick == 12) {
                    jumpAt(target == null ? ahead(6, 0) : target.position(), 1.3);
                    sound(SoundEvents.GOAT_LONG_JUMP, 3, 0.5F);
                }
                if (tick > 16 && (onGround() || isInWater())) {
                    strike(position(), 4.2, 1.3F, 1, 0.6);
                    particles(new BlockParticleOption(ParticleTypes.BLOCK, getBlockStateOn()), position(), 90, 2, 0.3);
                    sound(SoundEvents.GENERIC_EXPLODE, 1.5F, 0.8F);
                    endAttack();
                }
            }
            case SCREAM -> {
                if (tick < 12) face(target, 20);
                if (tick == 12) sound(SoundEvents.GOAT_SCREAMING_AMBIENT, 8, 0.4F);
                if (tick < 12 || tick > 36 || tick % 4 != 0) return;
                particles(ParticleTypes.SONIC_BOOM, ahead(2.6 + (tick - 12) * 0.3, 1.8), 1, 0, 0);
                for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(10, 3, 10), this::canStrike)) {
                    if (gapTo(e) > 10 || !inFront(e.position()) || !hit(e, 0.2F)) continue;
                    push(e, e.position().subtract(position()), 0.9, 0.2);
                    e.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 140));
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
                }
            }
            case STUNNED -> reel(tick, 66, 3.2);
            default -> {}
        }
    }

    private void crash() {
        sound(SoundEvents.GOAT_HORN_BREAK, 3, 0.7F);
        particles(ParticleTypes.CRIT, ahead(1.6, 2), 30, 0.6, 0.3);
        if (horns() > 0) {
            entityData.set(HORNS, (byte) (horns() - 1));
            ItemStack horn = new ItemStack(Items.GOAT_HORN);
            InstrumentItem.setRandom(horn, InstrumentTags.SCREAMING_GOAT_HORNS, random);
            spawnAtLocation(horn);
        }
        queueAttack(STUNNED);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putByte("Horns", (byte) horns());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Horns")) entityData.set(HORNS, tag.getByte("Horns"));
    }
}
