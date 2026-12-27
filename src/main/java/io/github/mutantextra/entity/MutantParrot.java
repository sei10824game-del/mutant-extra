package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.animal.Parrot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Predicate;

/** Repeats what it hears. Unfortunately it has heard creepers, skeletons and worse. */
public class MutantParrot extends MutantFlier {
    public static final int PECK = 0, PLUMES = 1, MIMIC = 2, DANCE = 3, CHOKE = 4;
    public static final int CREEPER = 0, SKELETON = 1, WARDEN = 2;
    private static final Predicate<ItemStack> COOKIE = i -> i.is(Items.COOKIE);
    private static final String[] SKINS = {"", "_blue", "_green", "_cyan", "_gray"};
    private static final EntityDataAccessor<Integer> COAT = SynchedEntityData.defineId(MutantParrot.class, EntityDataSerializers.INT);

    /** Whom it plays next. */
    private int role;

    public MutantParrot(EntityType<? extends MutantParrot> type, Level level) {
        super(type, level, Parrot.class, CHOKE, new Attack(44, 50, 0, 15), new Attack(44, 80, 4, 22), new Attack(64, 110, 0, 18), new Attack(110, 300, 0, 60), new Attack(90, 60, 0, 60));
        exposedIn(DANCE, CHOKE);
        voice(SoundEvents.PARROT_AMBIENT, SoundEvents.PARROT_HURT, SoundEvents.PARROT_DEATH);
        if (!level.isClientSide) {
            wear(random.nextInt(5));
            role = random.nextInt(3);
        }
    }

    public static AttributeSupplier.Builder attributes() { return stats(130, 9, 0.35, 2); }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(COAT, 0);
    }

    public void wear(int coat) { entityData.set(COAT, Math.floorMod(coat, 5)); }

    @Override
    public String skin() { return SKINS[entityData.get(COAT)]; }

    public void rehearse(int role) { this.role = role; }

    private boolean hearsMusic() { return BlockPos.betweenClosedStream(blockPosition().offset(-8, -8, -8), blockPosition().offset(8, 3, 8)).anyMatch(p -> level().getBlockEntity(p) instanceof JukeboxBlockEntity box && box.isRecordPlaying()); }

    @Override
    protected boolean canStart(int id, LivingEntity target) { return switch (id) { case DANCE -> hearsMusic(); case CHOKE -> nearbyItem(COOKIE, 10) != null; default -> true; }; }

    @Override
    protected int choose(List<Integer> usable) { return usable.contains(CHOKE) ? CHOKE : usable.contains(DANCE) ? DANCE : super.choose(usable); }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case PECK -> {
                if (tick < 12) face(target, 25);
                if (tick < 12) setDeltaMovement(getDeltaMovement().add(forward().scale(-0.02)).add(0, 0.02, 0));
                else if (target == null || tick > 34) endAttack();
                else {
                    face(target, 14);
                    if (!dive(target, 0.95)) return;
                    if (canStrike(target) && hit(target, 1.4F)) push(target, forward(), 0.6, 0.2);
                    sound(SoundEvents.PHANTOM_BITE, 2, 1.4F);
                    setDeltaMovement(forward().scale(-0.4).add(0, 0.5, 0));
                    endAttack();
                }
            }
            case PLUMES -> {
                face(target, 20);
                if (tick != 14 && tick != 26) return;
                for (int i = -2; i <= 2; i++) shoot(MutantExtra.PLUME.get(), ahead(0.8, 1.2), target, i * 0.15F, 1.3F, 1);
                sound(SoundEvents.PARROT_FLY, 4, 0.8F);
            }
            case MIMIC -> {
                if (tick < 34) face(target, 15);
                switch (role) {
                    case CREEPER -> {
                        if (tick == 6) sound(SoundEvents.CREEPER_PRIMED, 5, 1.2F);
                        if (tick > 6 && tick < 34 && target != null) dive(target, 0.32);
                        if (tick != 36) return;
                        strike(position().add(0, 0.8, 0), 4.2, 1.7F, 1.3, 0.4);
                        particles(ParticleTypes.EXPLOSION, position().add(0, 1, 0), 10, 1.6, 0);
                        sound(SoundEvents.GENERIC_EXPLODE, 4, 1.2F);
                    }
                    case SKELETON -> {
                        if (tick == 6) sound(SoundEvents.SKELETON_AMBIENT, 5, 1.4F);
                        if (tick < 14 || tick > 50 || tick % 6 != 2) return;
                        shoot(MutantExtra.QUARREL.get(), ahead(0.8, 1.2), target, 0, 1.6F, 2);
                        sound(SoundEvents.SKELETON_SHOOT, 3, 1.3F);
                    }
                    default -> {
                        if (tick == 6) sound(SoundEvents.WARDEN_SONIC_CHARGE, 5, 1.4F);
                        if (tick != 40) return;
                        Vec3 from = ahead(0.8, 1.3), d = (target == null ? forward() : target.getEyePosition().subtract(from)).normalize();
                        for (int i = 1; i < 18; i++) particles(ParticleTypes.SONIC_BOOM, from.add(d.scale(i)), 1, 0, 0);
                        for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, new AABB(from, from.add(d.scale(18))).inflate(1.2), this::canStrike)) {
                            if (e.getBoundingBox().inflate(0.9).clip(from, from.add(d.scale(18))).isEmpty() || !e.hurt(damageSources().sonicBoom(this), 10)) continue; // no shield helps against that
                            push(e, d, 1.4, 0.3);
                        }
                        sound(SoundEvents.WARDEN_SONIC_BOOM, 4, 1.4F);
                    }
                }
                if (tick > 52) endAttack();
            }
            case DANCE -> { // cannot help it
                if (tick % 10 == 0) particles(ParticleTypes.NOTE, position().add(0, 2.4, 0), 3, 0.6, 1);
                if (!hearsMusic()) endAttack();
            }
            case CHOKE -> {
                if (tick == 0) {
                    ItemEntity cookie = nearbyItem(COOKIE, 10);
                    if (cookie == null) {
                        endAttack();
                        return;
                    }
                    cookie.getItem().shrink(1);
                    if (cookie.getItem().isEmpty()) cookie.discard();
                    sound(SoundEvents.PARROT_EAT, 3, 0.7F);
                }
                if (tick == 8) hurt(damageSources().magic(), 15); // chocolate!
                if (tick % 8 == 0) particles(ParticleTypes.ITEM_SLIME, position().add(0, 1.4, 0), 5, 0.4, 0.05);
                reel(tick, 90, 2.2);
            }
            default -> {}
        }
    }

    @Override
    protected void endAttack() {
        if (attack() == MIMIC) role = random.nextInt(3);
        super.endAttack();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putByte("Coat", entityData.get(COAT).byteValue());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Coat")) wear(tag.getByte("Coat"));
    }
}
