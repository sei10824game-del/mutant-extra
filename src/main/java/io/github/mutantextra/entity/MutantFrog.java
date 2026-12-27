package io.github.mutantextra.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Sits, blinks, and somebody is gone. The tongue is quick but it can only be in one place. */
public class MutantFrog extends MutantSwimmer {
    public static final int SNAP = 0, TONGUE = 1, SWALLOW = 2, LEAP = 3, CROAK = 4, STUCK = 5;
    private static final String[] SKINS = {"", "_cold", "_warm"};
    private static final float BREAK_FREE_DAMAGE = 15;
    private static final EntityDataAccessor<Integer> VARIANT = SynchedEntityData.defineId(MutantFrog.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> REACH = SynchedEntityData.defineId(MutantFrog.class, EntityDataSerializers.FLOAT);

    private Vec3 aim = Vec3.ZERO;
    /** Client side: how far the tongue is out, in blocks. */
    public float tongue, tongueO;

    public MutantFrog(EntityType<? extends MutantFrog> type, Level level) {
        super(type, level, Frog.class, new Attack(26, 12, 0, 2.6), new Attack(40, 90, 3, 14), new Attack(74, 0, 0, -1), new Attack(64, 120, 5, 20), new Attack(54, 170, 0, 10), new Attack(56, 0, 0, -1));
        exposedIn(STUCK);
        voice(SoundEvents.FROG_AMBIENT, SoundEvents.FROG_HURT, SoundEvents.FROG_DEATH);
    }

    public static AttributeSupplier.Builder attributes() { return stats(180, 11, 0.28, 4); }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(VARIANT, 0);
        entityData.define(REACH, 0F);
    }

    @Override
    public boolean walks() { return true; }

    @Override
    public String skin() { return SKINS[entityData.get(VARIANT)]; }

    /** Takes the color of the place it is in, like every frog. */
    public void adapt(LevelReader level) {
        var biome = level.getBiome(blockPosition());
        entityData.set(VARIANT, biome.is(BiomeTags.SPAWNS_COLD_VARIANT_FROGS) ? 1 : biome.is(BiomeTags.SPAWNS_WARM_VARIANT_FROGS) ? 2 : 0);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData group, @Nullable CompoundTag tag) {
        adapt(level);
        return super.finalizeSpawn(level, difficulty, reason, group, tag);
    }

    @Override
    protected boolean canStart(int id, LivingEntity target) { return id != TONGUE || hasLineOfSight(target); }

    private Vec3 mouth() { return ahead(1.6, 1); }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case SNAP -> {
                if (tick < 9) face(target, 25);
                if (tick != 9) return;
                strike(ahead(2, 0.9), 2.2, 1, 0.5, 0.15);
                sound(SoundEvents.FROG_EAT, 2, 0.6F);
            }
            case TONGUE -> {
                if (tick < 11) face(target, 30);
                if (tick == 11) aim = target == null ? forward() : target.getBoundingBox().getCenter().subtract(mouth()).normalize(); // and from here on it cannot change its mind
                if (tick == 14) lash(target);
                if (tick > 14 && target != null && entityData.get(REACH) > 0) {
                    Vec3 in = mouth().subtract(target.getBoundingBox().getCenter());
                    if (gapTo(target) < 1.2 || in.length() < 2.4) {
                        entityData.set(REACH, 0F);
                        if (grab(target, BREAK_FREE_DAMAGE)) queueAttack(SWALLOW);
                        else endAttack();
                        return;
                    }
                    target.setDeltaMovement(in.normalize().scale(Math.min(1.3, in.length() * 0.4)).add(0, 0.08, 0));
                    target.hurtMarked = true;
                    entityData.set(REACH, (float) in.length());
                }
                if (tick > 34) entityData.set(REACH, 0F);
            }
            case SWALLOW -> {
                LivingEntity prey = held();
                if (prey == null) {
                    boolean cut = getFirstPassenger() instanceof LivingEntity e && e.isAlive();
                    release(ahead(2.6, 0.8), forward(), 0.6, 0.3);
                    if (cut) queueAttack(STUCK); else endAttack();
                    return;
                }
                if (tick % 11 == 5) {
                    hit(prey, 0.4F);
                    sound(SoundEvents.FROG_EAT, 2, 0.6F);
                }
                if (tick != 62) return;
                release(ahead(2.6, 0.8), forward(), 1.9, 0.7); // not to its taste
                sound(SoundEvents.LLAMA_SPIT, 3, 0.5F);
            }
            case LEAP -> {
                if (tick < 12) face(target, 30);
                if (tick == 12) {
                    jumpAt(target == null ? ahead(7, 0) : target.position(), 1.1);
                    sound(SoundEvents.FROG_LONG_JUMP, 4, 0.5F);
                }
                if (tick > 26) plunge(target, 0.8);
                if (tick < 16 || !onGround() && !(isInWater() && target != null && gapTo(target) < 0.6)) return;
                strike(position(), 4.2, 1.3F, 1, 0.55);
                particles(ParticleTypes.POOF, position().add(0, 0.2, 0), 40, 2, 0.1);
                sound(SoundEvents.GENERIC_EXPLODE, 1.5F, 1.3F);
                endAttack();
            }
            case CROAK -> {
                if (tick < 12) face(target, 20);
                if (tick != 16 && tick != 27 && tick != 38) return;
                strike(position().add(0, 1, 0), 9, 0.35F, 1.1, 0.25, e -> e.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 120), this));
                particles(ParticleTypes.NOTE, position().add(0, 1.4, 0), 24, 3.4, 1);
                particles(ParticleTypes.SONIC_BOOM, ahead(1.6, 0.8), 1, 0, 0);
                sound(SoundEvents.FROG_AMBIENT, 6, 0.4F);
            }
            case STUCK -> {
                if (tick == 0) entityData.set(REACH, isHolding() ? 0F : 4F);
                reel(tick, 54, 2.4);
                if (tick == 46) entityData.set(REACH, 0F);
            }
            default -> {}
        }
    }

    /** Whoever still stands in the line is caught; a wall, a shield or thin air is not worth the trouble it brings. */
    private void lash(@Nullable LivingEntity target) {
        sound(SoundEvents.FROG_TONGUE, 4, 0.5F);
        Vec3 from = mouth(), to = from.add(aim.scale(15));
        if (target != null && canStrike(target) && hasLineOfSight(target) && target.getBoundingBox().inflate(0.4).clip(from, to).isPresent() | target.getBoundingBox().inflate(0.4).contains(from) && hit(target, 0.5F)) entityData.set(REACH, (float) target.getBoundingBox().getCenter().distanceTo(from));
        else queueAttack(STUCK);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        tongueO = tongue;
        tongue += (entityData.get(REACH) - tongue) * 0.6F;
    }

    @Override
    protected void positionRider(Entity rider, Entity.MoveFunction move) {
        Vec3 mouth = Vec3.directionFromRotation(0, yBodyRot).scale(1.5);
        if (hasPassenger(rider)) move.accept(rider, getX() + mouth.x, getY() + 0.7 - rider.getBbHeight() * 0.35 + Mth.sin(tickCount * 0.6F) * 0.08, getZ() + mouth.z);
    }

    @Override
    public boolean causeFallDamage(float distance, float power, DamageSource source) { return false; }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean byPlayer) {
        super.dropCustomDeathLoot(source, looting, byPlayer);
        spawnAtLocation(new ItemStack(new Item[]{Items.OCHRE_FROGLIGHT, Items.VERDANT_FROGLIGHT, Items.PEARLESCENT_FROGLIGHT}[entityData.get(VARIANT)], 2 + random.nextInt(3)));
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putByte("Variant", entityData.get(VARIANT).byteValue());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(VARIANT, Mth.clamp(tag.getByte("Variant"), 0, 2));
    }
}
