package io.github.mutantextra.entity;

import net.minecraft.world.entity.MobSpawnType;
import io.github.mutantextra.MutantExtra;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Strider;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** Wades through the lava sea on four stilts. The heat drives it: away from the lava it is slow and shivers, and water stops it altogether. */
public class MutantStrider extends MutantAnimal {
    public static final int STOMP = 0, SPIT = 1, STRIDE = 2, SWEEP = 3, SHIVER = 4;
    private static final UUID COLD = UUID.fromString("0f6e52a4-5c0e-4a4b-9a43-5b1d3b0c7e11");
    private static final EntityDataAccessor<Boolean> HOT = SynchedEntityData.defineId(MutantStrider.class, EntityDataSerializers.BOOLEAN);

    private final Set<LivingEntity> rammed = new HashSet<>();
    private int warmth, soaked;

    public MutantStrider(EntityType<? extends MutantStrider> type, Level level) {
        super(type, level, Strider.class, new Attack(32, 12, 0, 3.4), new Attack(46, 100, 4, 22), new Attack(56, 150, 5, 18), new Attack(30, 60, 0, 3.6), new Attack(64, 0, 0, -1));
        for (BlockPathTypes hot : new BlockPathTypes[]{BlockPathTypes.LAVA, BlockPathTypes.DANGER_FIRE, BlockPathTypes.DAMAGE_FIRE}) setPathfindingMalus(hot, 0);
        setPathfindingMalus(BlockPathTypes.WATER, -1);
    }

    public static AttributeSupplier.Builder attributes() { return stats(170, 12, 0.3, 4); }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(HOT, true);
    }

    public boolean isHot() { return entityData.get(HOT); }

    @Override
    public boolean glows() { return isHot(); }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case STOMP -> {
                if (tick < 12) face(target, 15);
                if (tick != 14) return;
                strike(ahead(2.2, 0.4), 2.7, isHot() ? 1.2F : 0.9F, 0.8, 0.4, this::scorch);
                particles(isHot() ? ParticleTypes.LAVA : ParticleTypes.POOF, ahead(2.2, 0.2), 24, 0.9, 0.1);
                sound(SoundEvents.RAVAGER_STEP, 3, 0.4F);
                sound(SoundEvents.GENERIC_EXPLODE, 0.8F, 1.1F);
            }
            case SPIT -> {
                if (tick < 32) face(target, 15);
                if (tick != 12 && tick != 20 && tick != 28) return;
                Vec3 to = target == null ? ahead(10, 0) : target.position().add(target.getDeltaMovement().multiply(8, 0, 8)).add((random.nextDouble() - 0.5) * 2.4, 0, (random.nextDouble() - 0.5) * 2.4);
                Shard.lob(MutantExtra.LAVA_GLOB.get(), this, ahead(1.6, 3), to, 22);
                sound(SoundEvents.STRIDER_EAT, 3, 0.5F);
                sound(SoundEvents.LAVA_POP, 3, 0.6F);
            }
            case STRIDE -> { // right over whoever is in the way
                if (tick < 10) {
                    face(target, 25);
                    if (tick == 2) sound(SoundEvents.STRIDER_HAPPY, 4, 0.5F);
                    rammed.clear();
                } else if (tick < 48) {
                    face(target, 2);
                    ram(forward(), isHot() ? 0.75 : 0.5, rammed, 1, 0.3, SoundEvents.RAVAGER_STEP);
                    if (isHot()) {
                        rammed.forEach(this::scorch);
                        if (tick % 2 == 0) particles(ParticleTypes.FLAME, position().add(0, 0.2, 0), 8, 0.9, 0.02);
                    }
                    if (tick % 5 == 0) sound(SoundEvents.STRIDER_STEP_LAVA, 2.5F, 0.6F);
                    if (tick > 16 && horizontalCollision) endAttack();
                }
            }
            case SWEEP -> {
                if (tick != 12) return;
                strike(position().add(0, 0.8, 0), 3.8, 0.7F, 1.6, 0.35, this::scorch);
                particles(ParticleTypes.SWEEP_ATTACK, position().add(0, 0.8, 0), 8, 1.6, 0);
                sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2, 0.4F);
            }
            case SHIVER -> {
                if (tick == 1) sound(SoundEvents.STRIDER_RETREAT, 4, 0.6F);
                if (tick % 4 == 0 && tick < 56) particles(ParticleTypes.CLOUD, position().add(0, 3, 0), 5, 0.8, 0.03);
            }
            default -> {}
        }
    }

    private void scorch(LivingEntity e) { if (isHot()) e.setSecondsOnFire(4); }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || !isAlive()) return;
        boolean warm = isInLava() || isOnFire() || getBlockStateOn().is(BlockTags.STRIDER_WARM_BLOCKS) || level().getBlockState(blockPosition()).is(BlockTags.STRIDER_WARM_BLOCKS);
        warmth = isInWaterRainOrBubble() ? 0 : warm ? 200 : Math.max(0, warmth - 1); // it stays warm for a while
        if (isHot() != warmth > 0) {
            entityData.set(HOT, warmth > 0);
            var speed = getAttribute(Attributes.MOVEMENT_SPEED);
            speed.removeModifier(COLD);
            if (warmth == 0) speed.addTransientModifier(new AttributeModifier(COLD, "Cold feet", -0.3, AttributeModifier.Operation.MULTIPLY_BASE));
        }
        if (soaked > 0) soaked--;
        else if (isInWaterRainOrBubble()) {
            soaked = 240;
            queueAttack(SHIVER);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) { return super.hurt(source, attack() == SHIVER ? amount * 1.75F : amount); }

    @Override
    public boolean isSensitiveToWater() { return true; }

    @Override
    public boolean requiresCustomPersistence() { return getSpawnType() != MobSpawnType.NATURAL; } // more keep coming, so they also have to go

    @Override
    public boolean fireImmune() { return true; }

    // ---- on the lava, like the small ones

    @Override
    protected boolean floatsFreely() { return true; } // stands on it; bobbing up and down gets it nowhere

    @Override
    public boolean canStandOnFluid(FluidState fluid) { return fluid.is(FluidTags.LAVA); }

    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) { return level.getFluidState(pos).is(FluidTags.LAVA) ? 10 : 0; }

    @Override
    public boolean checkSpawnObstruction(LevelReader level) { return level.isUnobstructed(this); }

    @Override
    public void tick() {
        super.tick();
        if (!isInLava()) return;
        if (CollisionContext.of(this).isAbove(LiquidBlock.STABLE_SHAPE, blockPosition(), true) && !level().getFluidState(blockPosition().above()).is(FluidTags.LAVA)) setOnGround(true);
        else setDeltaMovement(getDeltaMovement().scale(0.5).add(0, 0.05, 0));
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new GroundPathNavigation(this, level) {
            @Override
            protected boolean hasValidPathType(BlockPathTypes type) { return type == BlockPathTypes.LAVA || type == BlockPathTypes.DAMAGE_FIRE || type == BlockPathTypes.DANGER_FIRE || super.hasValidPathType(type); }

            @Override
            public boolean isStableDestination(BlockPos pos) { return level.getBlockState(pos).is(Blocks.LAVA) || super.isStableDestination(pos); }
        };
    }

    @Override
    protected SoundEvent getAmbientSound() { return SoundEvents.STRIDER_AMBIENT; }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.STRIDER_HURT; }

    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.STRIDER_DEATH; }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) { playSound(isInLava() ? SoundEvents.STRIDER_STEP_LAVA : SoundEvents.STRIDER_STEP, 1, 0.6F); }
}
