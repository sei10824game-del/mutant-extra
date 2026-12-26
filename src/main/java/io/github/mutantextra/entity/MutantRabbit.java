package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Kicks like a horse and fears nothing but wolves. Half dead, it stops fearing those too. */
public class MutantRabbit extends MutantAnimal {
    public static final int JAB = 0, KICK = 1, BOUNCE = 2, CARROTS = 3, FRENZY = 4, COWER = 5;
    private static final int NERVE_TICKS = 240;
    private static final EntityDataAccessor<Boolean> FRENZIED = SynchedEntityData.defineId(MutantRabbit.class, EntityDataSerializers.BOOLEAN);

    private int nerve;
    private boolean struck;

    public MutantRabbit(EntityType<? extends MutantRabbit> type, Level level) {
        super(type, level, Rabbit.class, new Attack(16, 4, 0, 2.2), new Attack(30, 80, 0, 2.4), new Attack(62, 120, 3, 14), new Attack(38, 90, 5, 24), new Attack(36, 0, 0, -1), new Attack(60, 0, 0, -1));
    }

    public static AttributeSupplier.Builder attributes() { return stats(110, 8, 0.4, 2); }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(FRENZIED, false);
    }

    public boolean isFrenzied() { return entityData.get(FRENZIED); }

    @Override
    protected boolean canStart(int id, LivingEntity target) { return id != BOUNCE || onGround(); }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case JAB -> {
                if (tick < 9) face(target, 35);
                if (tick != 4 && tick != 9) return;
                strike(ahead(1.7, 1.5), 1.6, 0.6F, 0.2, 0.05, e -> e.invulnerableTime = 0);
                sound(SoundEvents.PLAYER_ATTACK_STRONG, 1.3F, 1.2F);
            }
            case KICK -> {
                if (tick < 11) face(target, 30);
                if (tick == 3) sound(SoundEvents.RABBIT_AMBIENT, 2, 0.5F);
                if (tick != 12) return;
                if (strike(ahead(1.8, 1.2), 2.1, 1.5F, 2.8, 0.6) > 0) sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 2.5F, 0.5F);
                sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2, 0.6F);
            }
            case BOUNCE -> {
                int leap = tick % 18;
                if (leap < 8) face(target, 45);
                if (leap == 8 && target != null) {
                    Vec3 d = target.position().subtract(position()), flat = new Vec3(d.x, 0, d.z);
                    setDeltaMovement(flat.normalize().scale(Math.min(1.5, flat.length() * 0.17)).add(0, 0.42 + Mth.clamp(d.y * 0.1, 0, 0.5), 0));
                    hasImpulse = true;
                    struck = false;
                    sound(SoundEvents.RABBIT_JUMP, 2.5F, 0.5F);
                }
                if (tick < 9 || struck || target == null || onGround() || gapTo(target) > 0.7) return;
                struck = true;
                strike(position().add(0, 0.9, 0).add(forward()), 2, 0.9F, 0.6, 0.25);
                setDeltaMovement(forward().scale(-0.5).add(0, 0.42, 0)); // off the victim and into the next leap
                hasImpulse = true;
                sound(SoundEvents.PLAYER_ATTACK_CRIT, 2, 0.8F);
                particles(ParticleTypes.CRIT, ahead(1, 1), 12, 0.4, 0.3);
            }
            case CARROTS -> {
                face(target, 25);
                if (tick != 10 && tick != 16 && tick != 22) return;
                Vec3 from = ahead(0.9, 2.2), d = target == null ? forward() : target.position().add(target.getDeltaMovement().multiply(4, 0, 4)).add(0, target.getBbHeight() / 2, 0).subtract(from);
                for (int i = isFrenzied() ? -1 : 0; i <= (isFrenzied() ? 1 : 0); i++) {
                    Shard carrot = new Shard(MutantExtra.CARROT.get(), level(), this);
                    carrot.setPos(from);
                    Vec3 v = d.yRot(i * 0.2F);
                    carrot.shoot(v.x, v.y + d.length() * 0.05, v.z, 1.5F, 2);
                    level().addFreshEntity(carrot);
                }
                sound(SoundEvents.TRIDENT_THROW, 1.4F, 1.4F);
            }
            case FRENZY -> {
                face(target, 15);
                if (tick == 4) sound(SoundEvents.RABBIT_HURT, 3, 0.4F);
                if (tick != 14) return;
                entityData.set(FRENZIED, true);
                addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, MobEffectInstance.INFINITE_DURATION));
                addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, MobEffectInstance.INFINITE_DURATION));
                sound(SoundEvents.RABBIT_ATTACK, 5, 0.4F);
                particles(ParticleTypes.ANGRY_VILLAGER, position().add(0, 2.6, 0), 8, 0.7, 0);
            }
            case COWER -> {
                if (tick % 10 == 0) sound(SoundEvents.RABBIT_AMBIENT, 1.5F, 0.9F);
                if (tick % 4 == 0) particles(ParticleTypes.SPLASH, position().add(0, 2.4, 0), 4, 0.4, 0);
            }
            default -> {}
        }
    }

    private boolean smellsWolf() { return !level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(8), e -> e.isAlive() && (e instanceof Wolf || e instanceof MutantWolf)).isEmpty(); }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide || !isAlive() || isFrenzied()) return;
        if (nerve > 0) nerve--;
        else if (tickCount % 10 == 0 && attack() != FRENZY && smellsWolf()) {
            nerve = NERVE_TICKS;
            queueAttack(COWER);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!super.hurt(source, attack() == COWER ? amount * 1.5F : amount)) return false;
        if (!level().isClientSide && isAlive() && !isFrenzied() && attack() != FRENZY && getHealth() < getMaxHealth() / 2) queueAttack(FRENZY);
        return true;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Frenzied", isFrenzied());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(FRENZIED, tag.getBoolean("Frenzied"));
    }

    @Override
    public boolean glows() { return isFrenzied(); }

    @Override
    protected SoundEvent getAmbientSound() { return SoundEvents.RABBIT_AMBIENT; }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.RABBIT_HURT; }

    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.RABBIT_DEATH; }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) { playSound(SoundEvents.RABBIT_JUMP, 0.6F, 0.6F); }
}
