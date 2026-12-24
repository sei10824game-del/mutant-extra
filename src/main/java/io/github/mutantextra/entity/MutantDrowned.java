package io.github.mutantextra.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Anchor-swinging hulk. Average on dry land; heals, dashes and drags you under when it is wet. */
public class MutantDrowned extends MutantMob {
    public static final int SWEEP = 0, SLAM = 1, TRIDENTS = 2, WHIRLPOOL = 3, DASH = 4;

    public MutantDrowned(EntityType<? extends MutantDrowned> type, Level level) {
        super(type, level, new Attack(24, 10, 0, 3.4), new Attack(34, 80, 0, 11), new Attack(36, 120, 6, 28), new Attack(70, 200, 0, 12), new Attack(34, 100, 4, 18));
        moveControl = new SwimControl();
        setPathfindingMalus(BlockPathTypes.WATER, 0);
    }

    public static AttributeSupplier.Builder attributes() { return stats(160, 11, 0.25, 6); }

    @Override
    protected boolean canStart(int id, LivingEntity target) {
        return switch (id) {
            case WHIRLPOOL -> isInWater() && target.isInWater();
            case DASH -> isInWaterRainOrBubble();
            case SLAM -> onGround() || isInWater();
            default -> true;
        };
    }

    @Override
    public boolean checkSpawnObstruction(net.minecraft.world.level.LevelReader level) { return level.isUnobstructed(this); } // the default refuses to spawn in water

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case SWEEP -> {
                if (tick < 10) face(target, 20);
                if (tick == 10) {
                    sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2, 0.5F);
                    strike(ahead(2.6, 1.3), 2.6, 1, 1.3, 0.35);
                }
            }
            case SLAM -> {
                if (tick < 15) face(target, 20);
                if (tick == 17) {
                    Vec3 at = ahead(3, 0.3);
                    strike(at, 3, 1.35F, 0.6, 0.5);
                    particles(new BlockParticleOption(ParticleTypes.BLOCK, getBlockStateOn()), at, 60, 1.4, 0.2);
                    particles(ParticleTypes.SPLASH, at, 80, 1.6, 0.3);
                    sound(SoundEvents.ANVIL_LAND, 1.2F, 0.5F);
                    sound(SoundEvents.GENERIC_SPLASH, 2, 0.6F);
                    int side = isInWaterRainOrBubble() ? 1 : 0; // soaked: three waves instead of one
                    for (int i = -side; i <= side; i++) {
                        TidalWave wave = new TidalWave(level(), this, (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.8F);
                        wave.launch(at, getYRot() + i * 28);
                        level().addFreshEntity(wave);
                    }
                }
            }
            case TRIDENTS -> {
                face(target, 30);
                if (target != null && (tick == 14 || tick == 20 || tick == 26)) {
                    ThrownTrident trident = new ThrownTrident(level(), this, new ItemStack(Items.TRIDENT));
                    Vec3 d = target.getEyePosition().subtract(0, 0.6, 0).add(target.getDeltaMovement().multiply(4, 0, 4)).subtract(trident.position());
                    trident.shoot(d.x, d.y + d.horizontalDistance() * 0.12, d.z, 1.9F, 3);
                    level().addFreshEntity(trident);
                    sound(SoundEvents.DROWNED_SHOOT, 2, 0.7F);
                }
            }
            case WHIRLPOOL -> {
                if (tick == 4) sound(SoundEvents.TRIDENT_RIPTIDE_3, 2, 0.5F);
                if (tick < 8 || tick > 60) return;
                Vec3 center = position().add(0, 1.2, 0);
                for (int i = 0; i < 3; i++) {
                    Vec3 off = new Vec3(2 + i * 2, 0, 0).yRot(tick * 0.45F + i * 2.1F);
                    particles(ParticleTypes.BUBBLE, center.add(off), 6, 0.3, 0.1);
                }
                for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(11), x -> canStrike(x) && x.isInWater())) {
                    Vec3 in = center.subtract(e.position());
                    Vec3 pull = in.normalize().scale(0.11).add(new Vec3(-in.z, 0, in.x).normalize().scale(0.05));
                    e.setDeltaMovement(e.getDeltaMovement().add(pull));
                    e.hurtMarked = true;
                    if (tick % 10 == 0 && gapTo(e) < 2) hit(e, 0.45F);
                }
            }
            case DASH -> {
                if (tick < 10) face(target, 30);
                if (tick == 10) {
                    Vec3 d = (target == null ? forward() : target.position().add(0, 0.3, 0).subtract(position())).normalize();
                    setDeltaMovement(d.scale(isInWater() ? 1.7 : 1.9).add(0, isInWater() ? 0 : 0.35, 0));
                    sound(SoundEvents.TRIDENT_RIPTIDE_2, 2, 0.6F);
                }
                if (tick > 10 && tick < 28) {
                    particles(ParticleTypes.SPLASH, position().add(0, 1, 0), 12, 0.6, 0.2);
                    if (strike(position().add(0, 1.4, 0), 2.2, 1.1F, 1.4, 0.5) > 0) attackTick = 28;
                }
            }
            default -> {}
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide && isAlive() && tickCount % 20 == 0 && isInWaterRainOrBubble()) heal(1);
    }

    @Override
    public void travel(Vec3 input) {
        if (isControlledByLocalInstance() && isInWater()) {
            moveRelative(0.01F, input);
            move(MoverType.SELF, getDeltaMovement());
            setDeltaMovement(getDeltaMovement().scale(0.9));
        } else super.travel(input);
    }

    private class SwimControl extends MoveControl {
        SwimControl() { super(MutantDrowned.this); }

        @Override
        public void tick() {
            if (!isInWater()) {
                super.tick();
                return;
            }
            if (getTarget() == null) setDeltaMovement(getDeltaMovement().add(0, -0.005, 0));
            if (operation != Operation.MOVE_TO || getNavigation().isDone()) {
                setSpeed(0);
                return;
            }
            Vec3 d = new Vec3(wantedX - getX(), wantedY - getY(), wantedZ - getZ());
            if (d.lengthSqr() < 1.0E-4) return;
            setYRot(rotlerp(getYRot(), (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90, 20));
            yBodyRot = getYRot();
            Vec3 n = d.normalize();
            double s = speedModifier * getAttributeValue(Attributes.MOVEMENT_SPEED) * 0.12;
            setDeltaMovement(getDeltaMovement().add(n.x * s, n.y * s, n.z * s));
            if (horizontalCollision) setDeltaMovement(getDeltaMovement().add(0, 0.04, 0)); // climb out onto the shore
        }
    }

    @Override
    protected PathNavigation createNavigation(Level level) { return new AmphibiousPathNavigation(this, level); }

    @Override
    protected boolean floatsFreely() { return true; }

    @Override
    public boolean canBreatheUnderwater() { return true; }

    @Override
    public boolean isPushedByFluid() { return false; }

    @Override
    public boolean isAlliedTo(Entity e) { return e instanceof Zombie || e instanceof MutantDrowned || super.isAlliedTo(e); }

    @Override
    public MobType getMobType() { return MobType.UNDEAD; }

    @Override
    protected SoundEvent getAmbientSound() { return isInWater() ? SoundEvents.DROWNED_AMBIENT_WATER : SoundEvents.DROWNED_AMBIENT; }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return isInWater() ? SoundEvents.DROWNED_HURT_WATER : SoundEvents.DROWNED_HURT; }

    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.DROWNED_DEATH; }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) { playSound(SoundEvents.DROWNED_STEP, 0.8F, 0.6F); }
}
