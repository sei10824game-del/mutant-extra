package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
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
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;

/** A siege engine with teeth, often with a pillager in the saddle. A shield in its mouth stuns it, and makes it furious. */
public class MutantRavager extends MutantRaider {
    public static final int BITE = 0, GORE = 1, ROAR = 2, BOULDERS = 3, KICK = 4, STUNNED = 5;

    private final Set<LivingEntity> rammed = new HashSet<>();

    public MutantRavager(EntityType<? extends MutantRavager> type, Level level) {
        super(type, level, new Attack(26, 10, 0, 2.8), new Attack(62, 150, 5, 22), new Attack(46, 220, 0, 7), new Attack(46, 130, 7, 26), new Attack(24, 30, 0, 3.4), new Attack(72, 0, 0, -1));
    }

    public static AttributeSupplier.Builder attributes() { return stats(280, 14, 0.29, 8); }

    @Override
    protected boolean canStart(int id, LivingEntity target) { return id == KICK ? !inFront(target.position()) : id != BITE || inFront(target.position()); }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case BITE -> {
                if (tick < 8) face(target, 22);
                if (tick == 3) sound(SoundEvents.RAVAGER_ATTACK, 2, 0.7F);
                if (tick == 9) strike(ahead(3.1, 1.4), 2.3, 1, 1, 0.3);
            }
            case GORE -> {
                if (tick < 16) {
                    face(target, 25);
                    if (tick == 2) sound(SoundEvents.RAVAGER_AMBIENT, 4, 0.5F);
                    if (tick % 6 == 4) particles(new BlockParticleOption(ParticleTypes.BLOCK, getBlockStateOn()), ahead(1, 0.1), 20, 0.6, 0.2);
                    rammed.clear();
                } else if (tick < 56) {
                    face(target, 2.2F);
                    ram(forward(), 0.8, rammed, 1.3F, 1, SoundEvents.RAVAGER_ATTACK);
                    if (tick % 4 == 0) sound(SoundEvents.RAVAGER_STEP, 2.5F, 0.6F);
                    if (tick > 20 && horizontalCollision) endAttack();
                }
            }
            case ROAR -> {
                if (tick == 12) sound(SoundEvents.RAVAGER_ROAR, 5, 0.6F);
                if (tick >= 14 && tick < 32) roar(tick);
            }
            case BOULDERS -> {
                if (tick < 18) face(target, 14);
                if (tick >= 8 && tick < 18 && tick % 3 == 0) {
                    particles(new BlockParticleOption(ParticleTypes.BLOCK, getBlockStateOn()), ahead(3, 0.2), 25, 0.7, 0.2);
                    sound(SoundEvents.GRAVEL_BREAK, 2, 0.5F);
                }
                if (tick != 21) return;
                Vec3 to = target == null ? ahead(12, 0) : target.position().add(target.getDeltaMovement().multiply(10, 0, 10)), aside = new Vec3(to.z - getZ(), 0, getX() - to.x).normalize();
                for (int i = -1; i <= 1; i++) Shard.lob(MutantExtra.BOULDER.get(), this, ahead(3, 2.2).add(aside.scale(i * 0.8)), to.add(aside.scale(i * 3.2)), 24 + i);
                sound(SoundEvents.RAVAGER_ATTACK, 3, 0.5F);
            }
            case KICK -> { // that is no place to stand
                if (tick == 3) sound(SoundEvents.RAVAGER_AMBIENT, 2, 0.8F);
                if (tick != 8) return;
                strike(ahead(-2.9, 1.1), 2.4, 1, 1.9, 0.5);
                sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 2, 0.5F);
            }
            case STUNNED -> {
                if (tick == 1) sound(SoundEvents.RAVAGER_STUNNED, 3, 0.6F);
                if (tick % 5 == 0 && tick < 62) particles(ParticleTypes.CRIT, ahead(2, 2.9), 6, 0.6, 0.1);
                if (tick == 70) queueAttack(ROAR);
            }
            default -> {}
        }
    }

    /** Nobody stays close, and nothing gets through: arrows turn around in the air. */
    private void roar(int tick) {
        if (tick == 16) for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(8), this::canStrike)) {
            if (distanceTo(e) > 9 || !hit(e, 0.5F)) continue;
            push(e, e.position().subtract(position()), 2.2, 0.5);
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1), this);
        }
        for (Projectile p : level().getEntitiesOfClass(Projectile.class, getBoundingBox().inflate(5), p -> p.getOwner() == null || !isAlliedTo(p.getOwner()) && p.getOwner() != this)) {
            p.setDeltaMovement(p.position().subtract(getEyePosition()).normalize().scale(1.2));
            p.hurtMarked = true;
        }
        if (tick % 3 == 0) for (int i = 0; i < 16; i++) particles(ParticleTypes.POOF, position().add(new Vec3(2 + (tick - 14) * 0.45, 1.2, 0).yRot(i * Mth.PI / 8)), 1, 0.2, 0.02);
    }

    /** Somebody stood firm. */
    @Override
    protected void blockedByShield(LivingEntity defender) {
        if (attack() != BITE && attack() != GORE) return;
        push(defender, forward(), 0.8, 0.2);
        queueAttack(STUNNED);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) { return super.hurt(source, attack() == STUNNED ? amount * 1.75F : amount); }

    // ---- the saddle

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData data, @Nullable CompoundTag tag) {
        if (random.nextBoolean()) {
            Pillager rider = EntityType.PILLAGER.create(level.getLevel());
            if (rider != null) {
                rider.moveTo(getX(), getY(), getZ(), getYRot(), 0);
                ForgeEventFactory.onFinalizeSpawn(rider, level, difficulty, MobSpawnType.JOCKEY, null, null);
                rider.startRiding(this);
            }
        }
        return super.finalizeSpawn(level, difficulty, reason, data, tag);
    }

    @Override
    public double getPassengersRidingOffset() { return 3.2; }

    @Override
    protected void positionRider(Entity rider, Entity.MoveFunction move) {
        Vec3 seat = Vec3.directionFromRotation(0, yBodyRot).scale(-0.55);
        if (hasPassenger(rider)) move.accept(rider, getX() + seat.x, getY() + getPassengersRidingOffset() + rider.getMyRidingOffset(), getZ() + seat.z);
    }

    @Override
    public boolean shouldRiderSit() { return true; }

    @Override
    protected SoundEvent getAmbientSound() { return SoundEvents.RAVAGER_AMBIENT; }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.RAVAGER_HURT; }

    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.RAVAGER_DEATH; }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) { playSound(SoundEvents.RAVAGER_STEP, 0.6F, 0.7F); }
}
