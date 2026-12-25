package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Carries its hive on its back. The sting stays in the victim, but unlike a small bee it grows a new one. Smoke puts it to sleep. */
public class MutantBee extends MutantAnimal {
    public static final int STING = 0, NEEDLES = 1, HONEY = 2, SWARM = 3, BUZZ = 4, GROGGY = 5;
    private static final int REGROW_TICKS = 200, WAKEFUL_TICKS = 400;
    private static final EntityDataAccessor<Boolean> ARMED = SynchedEntityData.defineId(MutantBee.class, EntityDataSerializers.BOOLEAN);

    private int regrow, wakeful;

    public MutantBee(EntityType<? extends MutantBee> type, Level level) {
        super(type, level, Bee.class, new Attack(44, 60, 0, 14), new Attack(44, 90, 4, 24), new Attack(40, 110, 0, 16), new Attack(40, 500, 0, 24), new Attack(40, 170, 0, 6), new Attack(120, 0, 0, -1));
        moveControl = new Hover.Control(this, 0.045);
    }

    public static AttributeSupplier.Builder attributes() { return stats(110, 8, 0.3, 2); }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(ARMED, true);
    }

    public boolean isArmed() { return entityData.get(ARMED); }

    @Override
    protected boolean canStart(int id, LivingEntity target) {
        return switch (id) {
            case STING, NEEDLES -> isArmed();
            case SWARM -> getHealth() < getMaxHealth() * 0.8F;
            default -> true;
        };
    }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case STING -> {
                if (tick < 12) {
                    face(target, 25);
                    if (tick == 2) sound(SoundEvents.BEE_LOOP_AGGRESSIVE, 3, 0.6F);
                    setDeltaMovement(getDeltaMovement().add(forward().scale(-0.02)).add(0, 0.015, 0));
                } else if (target == null || tick > 32) endAttack();
                else {
                    face(target, 12);
                    Vec3 d = target.position().add(0, target.getBbHeight() * 0.5 - 0.8, 0).subtract(position());
                    setDeltaMovement(d.normalize().scale(Math.min(0.95, d.length())));
                    hasImpulse = true;
                    if (gapTo(target) > 0.7) return;
                    if (canStrike(target) && hit(target, 1.6F)) {
                        target.addEffect(new MobEffectInstance(MobEffects.POISON, 160, 1), this);
                        entityData.set(ARMED, false); // it stays where it went in
                        regrow = REGROW_TICKS;
                    }
                    push(target, d, 0.6, 0.2);
                    sound(SoundEvents.BEE_STING, 2, 0.6F);
                    setDeltaMovement(forward().scale(-0.5).add(0, 0.4, 0));
                    endAttack();
                }
            }
            case NEEDLES -> {
                face(target, 20);
                if (tick != 12 && tick != 18 && tick != 24) return;
                Vec3 from = ahead(1, 0.5), d = target == null ? forward() : target.position().add(0, target.getBbHeight() / 2, 0).subtract(from);
                for (int i = -1; i <= 1; i++) {
                    Shard needle = new Shard(MutantExtra.STINGER.get(), level(), this);
                    needle.setPos(from);
                    Vec3 v = d.yRot(i * 0.14F);
                    needle.shoot(v.x, v.y, v.z, 1.5F, 3);
                    level().addFreshEntity(needle);
                }
                sound(SoundEvents.BEE_STING, 2, 1.2F);
            }
            case HONEY -> {
                face(target, 20);
                if (tick != 10 && tick != 18 && tick != 26) return;
                Vec3 at = target == null ? ahead(6, -2) : target.position().add(target.getDeltaMovement().multiply(9, 0, 9)).add(random.nextGaussian() * 0.8, 0, random.nextGaussian() * 0.8);
                Shard.lob(MutantExtra.HONEY.get(), this, position().add(0, 1.8, 0), at, 18);
                sound(SoundEvents.HONEY_BLOCK_BREAK, 2, 0.6F);
            }
            case SWARM -> {
                face(target, 20);
                if (tick % 6 == 2 && tick < 20) sound(SoundEvents.BEEHIVE_SHEAR, 2, 0.6F);
                if (tick != 14 || target == null) return;
                sound(SoundEvents.BEEHIVE_EXIT, 3, 0.6F);
                for (int i = 0; i < 4; i++) {
                    Bee bee = EntityType.BEE.create(level());
                    if (bee == null) return;
                    bee.setPersistentAngerTarget(target.getUUID());
                    bee.setRemainingPersistentAngerTime(600);
                    Brood.release(this, bee, 1.4, 1.4);
                }
            }
            case BUZZ -> {
                if (tick % 5 == 0) sound(SoundEvents.BEE_LOOP_AGGRESSIVE, 3, 0.4F + tick * 0.02F);
                if (tick < 10 || tick > 30 || tick % 5 != 0) return;
                for (int i = 0; i < 16; i++) particles(ParticleTypes.CRIT, position().add(new Vec3(1.5 + (tick - 10) * 0.25, 0.8, 0).yRot(i * Mth.PI / 8)), 2, 0.15, 0.1);
                for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(7), this::canStrike)) {
                    if (gapTo(e) > 7) continue;
                    if (hit(e, 0.4F)) e.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 160), this);
                    push(e, e.position().subtract(position()), 0.6, 0.15);
                }
            }
            case GROGGY -> {
                if (tick % 8 == 0) particles(ParticleTypes.CAMPFIRE_COSY_SMOKE, position().add(0, 1.4, 0), 2, 0.5, 0.01);
                if (tick % 30 == 10) sound(SoundEvents.BEE_LOOP, 0.8F, 0.5F);
            }
            default -> {}
        }
    }

    private boolean inSmoke() {
        BlockPos at = blockPosition();
        return BlockPos.betweenClosedStream(at.offset(-1, 0, -1), at.offset(1, 0, 1)).anyMatch(p -> CampfireBlock.isSmokeyPos(level(), p));
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel server) || !isAlive()) return;
        if (!isArmed() && --regrow <= 0) entityData.set(ARMED, true);
        if (wakeful > 0) wakeful--;
        else if (tickCount % 5 == 0 && inSmoke()) {
            wakeful = WAKEFUL_TICKS;
            setTarget(null);
            setLastHurtByMob(null);
            queueAttack(GROGGY);
        }
        if (getTarget() == null && attack() == NONE && tickCount % 60 == 0) pollinate(server);
    }

    /** Helps along whatever grows below. */
    private void pollinate(ServerLevel level) {
        for (BlockPos pos = blockPosition(); pos.getY() > getY() - 7; pos = pos.below()) {
            BlockState state = level.getBlockState(pos);
            if (state.isAir()) continue;
            if (state.is(BlockTags.BEE_GROWABLES) && state.getBlock() instanceof BonemealableBlock crop && crop.isValidBonemealTarget(level, pos, state, false)) {
                crop.performBonemeal(level, random, pos, state);
                level.levelEvent(2005, pos, 0);
            }
            return;
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) { return super.hurt(source, attack() == GROGGY ? amount * 1.75F : amount); }

    /** Bees come from hives, so there is no spawn to take over: it appears, and disappears, like a monster. */
    @Override
    public boolean requiresCustomPersistence() { return isPassenger(); }

    // ---- flight
    @Override
    public void travel(Vec3 input) {
        if (isControlledByLocalInstance() && attack() != GROGGY && !isDeadOrDying()) glide(Vec3.ZERO, 0.91);
        else super.travel(Vec3.ZERO);
    }

    @Override
    public boolean onClimbable() { return false; }

    @Override
    protected boolean floatsFreely() { return true; }

    @Override
    protected void addMovementGoals() { goalSelector.addGoal(4, new Hover.Drift(this, 3.2, 6, 5)); }

    @Override
    public MobType getMobType() { return MobType.ARTHROPOD; }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Regrow", isArmed() ? 0 : regrow);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        regrow = tag.getInt("Regrow");
        entityData.set(ARMED, regrow <= 0);
    }

    @Override
    protected SoundEvent getAmbientSound() { return getTarget() == null ? SoundEvents.BEE_LOOP : SoundEvents.BEE_LOOP_AGGRESSIVE; }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.BEE_HURT; }

    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.BEE_DEATH; }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {}
}
