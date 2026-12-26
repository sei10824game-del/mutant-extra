package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.WitherSkeleton;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;

/** Guards what is left of the bastions with a piece of them on a chain. A shield sends the ball back to its own head. */
public class MutantPiglinBrute extends MutantMob {
    public static final int SWING = 0, SLAM = 1, HURL = 2, RAM = 3, SHED = 4, STUNNED = 5;
    private static final EntityDataAccessor<Boolean> BARE = SynchedEntityData.defineId(MutantPiglinBrute.class, EntityDataSerializers.BOOLEAN), THROWN = SynchedEntityData.defineId(MutantPiglinBrute.class, EntityDataSerializers.BOOLEAN);

    private final Set<LivingEntity> rammed = new HashSet<>();
    private int spareBall;

    public MutantPiglinBrute(EntityType<? extends MutantPiglinBrute> type, Level level) {
        super(type, level, new Attack(30, 12, 0, 4.2), new Attack(44, 110, 0, 8), new Attack(44, 120, 5, 18), new Attack(50, 150, 5, 16), new Attack(40, 0, 0, -1), new Attack(70, 0, 0, -1));
    }

    public static AttributeSupplier.Builder attributes() { return stats(220, 14, 0.27, 14); }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(BARE, false);
        entityData.define(THROWN, false);
    }

    /** The armor is gone. */
    public boolean isBare() { return entityData.get(BARE); }

    /** The ball is out there somewhere. */
    public boolean isThrown() { return entityData.get(THROWN); }

    /** Brutes have an old score to settle with these. */
    @Override
    protected void addTargetGoals() {
        super.addTargetGoals();
        targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, WitherSkeleton.class, true));
    }

    @Override
    public boolean isAlliedTo(Entity e) { return e instanceof AbstractPiglin || e instanceof MutantPiglin || e instanceof MutantPiglinBrute || super.isAlliedTo(e); }

    @Override
    protected boolean canStart(int id, LivingEntity target) { return id == RAM || !isThrown(); }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case SWING -> {
                if (tick < 11) face(target, 16);
                if (tick != 12) return;
                strike(ahead(2.6, 1.2), 3.3, 1, 1.2, 0.3);
                sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2, 0.4F);
                sound(SoundEvents.CHAIN_BREAK, 2, 0.6F);
            }
            case SLAM -> {
                if (tick < 16) face(target, 14);
                if (tick != 19) return;
                strike(ahead(3, 0.4), 2.6, 1.4F, 0.5, 0.6);
                if (level() instanceof ServerLevel server) for (int i = -2; i <= 2; i++) Spike.line(MutantExtra.BLACKSTONE_SPIKE.get(), server, this, ahead(3, 0), getYRot() + i * 26, 7, 8);
                particles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.GILDED_BLACKSTONE.defaultBlockState()), ahead(3, 0.2), 80, 1.2, 0.3);
                sound(SoundEvents.GENERIC_EXPLODE, 1.5F, 0.7F);
                sound(SoundEvents.ANVIL_LAND, 1.2F, 0.5F);
            }
            case HURL -> {
                if (tick < 14) face(target, 20);
                if (tick % 5 == 0 && tick < 14) sound(SoundEvents.CHAIN_STEP, 2, 0.6F);
                if (tick != 15) return;
                ThrownCleaver ball = new ThrownCleaver(MutantExtra.FLAIL_BALL.get(), level(), this, (float) getAttributeValue(Attributes.ATTACK_DAMAGE));
                Vec3 from = ahead(1.6, 1.6);
                ball.setPos(from);
                ball.setDeltaMovement((target == null ? forward() : target.position().add(0, target.getBbHeight() / 2, 0).subtract(from).normalize()).scale(1.3));
                level().addFreshEntity(ball);
                entityData.set(THROWN, true);
                spareBall = 100;
                sound(SoundEvents.TRIDENT_THROW, 2, 0.4F);
            }
            case RAM -> {
                if (tick < 12) {
                    face(target, 25);
                    if (tick == 2) sound(SoundEvents.PIGLIN_BRUTE_ANGRY, 3, 0.5F);
                    rammed.clear();
                } else if (tick < 42) {
                    face(target, 3);
                    ram(forward(), 0.7, rammed, 1.2F, 0.7, SoundEvents.SHIELD_BLOCK);
                    if (tick % 4 == 0) sound(SoundEvents.RAVAGER_STEP, 2, 0.7F);
                    if (tick > 16 && horizontalCollision) endAttack();
                }
            }
            case SHED -> {
                if (tick == 10) {
                    entityData.set(BARE, true);
                    getAttribute(Attributes.ARMOR).setBaseValue(4);
                    addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, MobEffectInstance.INFINITE_DURATION));
                    strike(position().add(0, 1.6, 0), 4, 0.6F, 1.4, 0.4);
                    particles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.GOLD_BLOCK.defaultBlockState()), position().add(0, 2, 0), 90, 0.9, 0.3);
                    sound(SoundEvents.ANVIL_DESTROY, 2, 0.7F);
                }
                if (tick == 18) sound(SoundEvents.PIGLIN_BRUTE_ANGRY, 4, 0.4F);
            }
            case STUNNED -> {
                if (tick == 1) {
                    sound(SoundEvents.ANVIL_LAND, 2, 0.8F);
                    sound(SoundEvents.PIGLIN_BRUTE_HURT, 3, 0.5F);
                }
                if (tick % 6 == 0 && tick < 62) particles(ParticleTypes.CRIT, position().add(0, 3.3, 0), 7, 0.5, 0.05);
            }
            default -> {}
        }
    }

    @Override
    protected void caught() {
        entityData.set(THROWN, false);
        sound(SoundEvents.CHAIN_PLACE, 2, 0.6F);
    }

    @Override
    protected void parried() { queueAttack(STUNNED); }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!super.hurt(source, attack() == STUNNED ? amount * 1.75F : amount)) return false;
        if (!level().isClientSide && isAlive() && !isBare() && attack() != SHED && getHealth() < getMaxHealth() / 2) queueAttack(SHED);
        return true;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide && isThrown() && --spareBall <= 0) caught(); // the chain has been hauled in
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Bare", isBare());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(BARE, tag.getBoolean("Bare"));
    }

    @Override
    protected SoundEvent getAmbientSound() { return SoundEvents.PIGLIN_BRUTE_AMBIENT; }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.PIGLIN_BRUTE_HURT; }

    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.PIGLIN_BRUTE_DEATH; }
}
