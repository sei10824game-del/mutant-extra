package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.animal.Pufferfish;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** A small problem that becomes a big one. All the air has to go somewhere in the end. */
public class MutantPufferfish extends MutantSwimmer {
    public static final int BITE = 0, PUFF = 1, BOUNCE = 2, VOLLEY = 3, FIZZLE = 4;
    private static final EntityDataAccessor<Boolean> PUFFED = SynchedEntityData.defineId(MutantPufferfish.class, EntityDataSerializers.BOOLEAN);

    private int air;
    /** Client side: from flat to full, 0 to 1. */
    public float size, sizeO;

    public MutantPufferfish(EntityType<? extends MutantPufferfish> type, Level level) {
        super(type, level, Pufferfish.class, new Attack(24, 12, 0, 2.6), new Attack(40, 260, 0, 9), new Attack(66, 60, 1, 16), new Attack(40, 100, 4, 20), new Attack(64, 0, 0, -1));
        exposedIn(FIZZLE);
        voice(SoundEvents.PUFFER_FISH_AMBIENT, SoundEvents.PUFFER_FISH_HURT, SoundEvents.PUFFER_FISH_DEATH);
    }

    public static AttributeSupplier.Builder attributes() { return stats(150, 9, 0.3, 4); }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(PUFFED, false);
    }

    public boolean isPuffed() { return entityData.get(PUFFED); }

    private void puff(boolean on) {
        entityData.set(PUFFED, on);
        air = on ? 220 : 0;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (PUFFED.equals(key)) refreshDimensions();
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) { return super.getDimensions(pose).scale(isPuffed() ? 1 : 0.6F); }

    @Override
    protected boolean canStart(int id, LivingEntity target) { return switch (id) { case PUFF, BITE -> !isPuffed(); case BOUNCE -> isPuffed(); default -> true; }; }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case BITE -> {
                if (tick < 9) face(target, 30);
                if (tick != 9) return;
                strike(ahead(1.6, 0.6), 1.9, 1, 0.4, 0.1);
                sound(SoundEvents.FOX_BITE, 2, 0.5F);
            }
            case PUFF -> {
                if (tick < 8) face(target, 20);
                if (tick == 8) {
                    puff(true);
                    sound(SoundEvents.PUFFER_FISH_BLOW_UP, 5, 0.5F);
                }
                if (tick != 11) return;
                strike(position().add(0, 1.3, 0), 4.6, 1, 1.3, 0.4, this::poison);
                for (int i = 0; i < 14; i++) spine(new Vec3(0, 0.15, 1).yRot(i * Mth.TWO_PI / 14));
            }
            case BOUNCE -> {
                int hop = tick % 20;
                if (tick == 0 && !isPuffed()) puff(true); // no bouncing without air
                if (tick > 60) return;
                if (hop < 6) face(target, 40);
                if (hop == 6) {
                    if (isInWater() && target != null) plunge(target, 1);
                    else jumpAt(target == null ? ahead(4, 0) : target.position(), 0.55);
                    sound(SoundEvents.SLIME_JUMP, 3, 0.5F);
                }
                if (hop > 8 && hop < 19 && (onGround() || isInWater() && hop == 16 || target != null && gapTo(target) < 0.4) && strike(position().add(0, 1, 0), 2.7, 0.9F, 1, 0.5, this::poison) > 0) sound(SoundEvents.PUFFER_FISH_STING, 3, 0.6F);
            }
            case VOLLEY -> {
                if (tick < 26) face(target, 15);
                if (tick < 10 || tick > 26 || tick % 4 != 2) return;
                shoot(MutantExtra.PUFFER_SPINE.get(), ahead(1, getBbHeight() * 0.5), target, 0, 1.3F, 4);
                sound(SoundEvents.TRIDENT_THROW, 2, 1.4F);
            }
            case FIZZLE -> { // like a balloon somebody let go of
                if (tick == 0) {
                    puff(false);
                    sound(SoundEvents.PUFFER_FISH_BLOW_OUT, 5, 0.5F);
                }
                if (tick < 26 && tick % 3 == 0) {
                    faceYaw(random.nextFloat() * 360, 360);
                    setDeltaMovement(forward().scale(0.7).add(0, 0.25 * random.nextFloat(), 0));
                    hasImpulse = true;
                }
                if (tick < 26) particles(isInWater() ? ParticleTypes.BUBBLE : ParticleTypes.CLOUD, ahead(-0.8, 0.6), 6, 0.2, 0.08);
                else reel(tick, 64, 1.7);
            }
            default -> {}
        }
    }

    private void poison(LivingEntity e) { e.addEffect(new MobEffectInstance(MobEffects.POISON, 120, 1), this); }

    private void spine(Vec3 d) {
        Shard spine = new Shard(MutantExtra.PUFFER_SPINE.get(), level(), this);
        spine.setPos(position().add(d.scale(1.4)).add(0, 1.3, 0));
        spine.shoot(d.x, d.y, d.z, 0.9F, 2);
        level().addFreshEntity(spine);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!super.hurt(source, amount)) return false;
        if (isPuffed() && !level().isClientSide && source.getDirectEntity() instanceof LivingEntity e && e == source.getEntity() && !source.is(DamageTypes.THORNS)) { // nobody hits that with bare hands twice
            e.hurt(damageSources().thorns(this), 3);
            poison(e);
        }
        return true;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        sizeO = size;
        size += ((isPuffed() ? 1 : 0) - size) * 0.35F;
        if (level().isClientSide || !isAlive() || !isPuffed()) return;
        if (tickCount % 10 == 0) for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(0.3), this::canStrike)) if (hit(e, 0.4F)) poison(e);
        if (--air <= 0 && attack() == NONE) queueAttack(FIZZLE);
    }

    @Override
    protected SoundEvent flopSound() { return SoundEvents.PUFFER_FISH_FLOP; }
}
