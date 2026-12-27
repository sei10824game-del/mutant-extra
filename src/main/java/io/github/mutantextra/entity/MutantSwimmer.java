package io.github.mutantextra.entity;

import net.minecraft.util.Mth;
import java.util.Set;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.Vec3;

/** Neutral ones that live in the water. On land most of them are helpless and take more damage. */
public abstract class MutantSwimmer extends MutantAnimal {
    protected MutantSwimmer(EntityType<? extends MutantSwimmer> type, Level level, Class<? extends Mob> kin, Attack... attacks) {
        super(type, level, kin, attacks);
        moveControl = new SwimControl(this);
        setPathfindingMalus(BlockPathTypes.WATER, 0);
    }

    /** Some are as good on land. */
    public boolean walks() { return false; }

    public boolean isStranded() { return !walks() && !isInWaterOrBubble(); }

    protected SoundEvent flopSound() { return SoundEvents.COD_FLOP; }

    @Override
    public boolean hurt(DamageSource source, float amount) { return super.hurt(source, isStranded() ? amount * 1.5F : amount); }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || !isAlive() || !isStranded() || !onGround() || attack() != NONE) return;
        setDeltaMovement(getDeltaMovement().add((random.nextFloat() * 2 - 1) * 0.35, 0.42, (random.nextFloat() * 2 - 1) * 0.35));
        setOnGround(false);
        hasImpulse = true;
        sound(flopSound(), 1.5F, 0.6F);
    }

    /** Nothing falls under water: down there a leap has to be steered into the prey. */
    protected void plunge(@Nullable LivingEntity target, double speed) {
        if (target == null || !isInWater()) return;
        setDeltaMovement(target.getBoundingBox().getCenter().subtract(getBoundingBox().getCenter()).normalize().scale(speed));
        hasImpulse = true;
    }

    @Override
    protected void ram(Vec3 dir, double speed, Set<LivingEntity> rammed, float power, double lift, SoundEvent impact) {
        super.ram(dir, speed, rammed, power, lift, impact);
        if (isInWater() && getTarget() != null) setDeltaMovement(getDeltaMovement().add(0, Mth.clamp((getTarget().getY() - getY()) * 0.1, -0.3, 0.3), 0));
    }

    @Override
    public void travel(Vec3 input) {
        if (isControlledByLocalInstance() && isInWater()) glide(input, 0.9);
        else super.travel(input);
    }

    @Override
    protected PathNavigation createNavigation(Level level) { return walks() ? new AmphibiousPathNavigation(this, level) : new WaterBoundPathNavigation(this, level); }

    @Override
    protected void addMovementGoals() {
        if (walks()) super.addMovementGoals();
        else goalSelector.addGoal(2, new ChaseGoal());
        goalSelector.addGoal(5, new RandomSwimmingGoal(this, 0.6, 30));
    }

    @Override
    protected boolean floatsFreely() { return true; }

    @Override
    public boolean canBreatheUnderwater() { return true; }

    @Override
    public boolean isPushedByFluid() { return false; }

    @Override
    public boolean checkSpawnObstruction(LevelReader level) { return level.isUnobstructed(this); }

    @Override
    public MobType getMobType() { return MobType.WATER; }

    /** The sea fills up again and again, so they also have to go. */
    @Override
    public boolean requiresCustomPersistence() { return walks() || getSpawnType() != MobSpawnType.NATURAL; }
}
