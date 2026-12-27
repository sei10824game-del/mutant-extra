package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Giant;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;
import org.jetbrains.annotations.Nullable;

/** Things have started to live on it. It cannot see its own feet, which is the place to start. */
public class MutantGiant extends MutantMob {
    public static final int STOMP = 0, SMASH = 1, GRAB = 2, HURL = 3, ROAR = 4, KNEEL = 5;
    private static final float ANKLES = 45;

    private float sore;

    public MutantGiant(EntityType<? extends MutantGiant> type, Level level) {
        super(type, level, new Attack(40, 24, 0, 4), new Attack(60, 90, 2, 8), new Attack(84, 170, 0, 4.5), new Attack(64, 110, 8, 32), new Attack(64, 420, 0, 32), new Attack(120, 0, 0, -1));
        exposedIn(KNEEL);
        voice(SoundEvents.ZOMBIE_AMBIENT, SoundEvents.ZOMBIE_HURT, SoundEvents.ZOMBIE_DEATH);
        setMaxUpStep(2);
        setPathfindingMalus(BlockPathTypes.LEAVES, 0);
        xpReward = 60;
    }

    public static AttributeSupplier.Builder attributes() { return stats(600, 20, 0.27, 8); }

    @Override
    public float bulk() { return 3; }

    @Override
    public float getVoicePitch() { return super.getVoicePitch() * 0.4F; }

    @Override
    protected float getSoundVolume() { return 4; }

    private void quake(Vec3 at, double radius) {
        particles(new BlockParticleOption(ParticleTypes.BLOCK, getBlockStateOn()), at, 160, radius * 0.45, 0.2);
        for (int i = 0; i < 24; i++) particles(ParticleTypes.CAMPFIRE_COSY_SMOKE, at.add(Vec3.directionFromRotation(0, i * 15).scale(radius)), 1, 0.1, 0.01);
        sound(SoundEvents.GENERIC_EXPLODE, 4, 0.5F);
    }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case STOMP -> {
                if (tick < 12) face(target, 12);
                if (tick != 17) return;
                strike(ahead(1.5, 0.3), 4.6, 1, 1, 0.6);
                quake(ahead(1.5, 0.1), 4);
            }
            case SMASH -> { // both fists, and everything around them comes up
                if (tick < 20) face(target, 12);
                if (tick == 6) sound(SoundEvents.RAVAGER_ROAR, 4, 0.4F);
                if (tick != 27) return;
                strike(ahead(6, 0.6), 5, 1.6F, 0.7, 1);
                quake(ahead(6, 0.1), 5);
            }
            case GRAB -> {
                if (tick < 14) face(target, 20);
                if (tick == 16 && target != null && gapTo(target) < 4.5 && canStrike(target) && hit(target, 0.4F)) grab(target, 30);
                LivingEntity held = held();
                if (tick > 16 && held == null) {
                    endAttack();
                    return;
                }
                if (tick >= 27 && tick < 60 && tick % 11 == 5) {
                    hit(held, 0.25F);
                    sound(SoundEvents.TURTLE_EGG_CRACK, 3, 0.4F);
                }
                if (tick != 64) return;
                release(ahead(3.5, 6), forward(), 2.2, 0.35);
                sound(SoundEvents.SNOW_GOLEM_SHOOT, 4, 0.3F);
            }
            case HURL -> { // whatever grows within reach
                if (tick < 36) face(target, 12);
                if (tick == 14) {
                    particles(new BlockParticleOption(ParticleTypes.BLOCK, getBlockStateOn()), ahead(3, 0.2), 80, 0.8, 0.2);
                    sound(SoundEvents.ROOTED_DIRT_BREAK, 4, 0.4F);
                }
                if (tick != 38) return;
                Shard.lob(MutantExtra.UPROOTED_TREE.get(), this, ahead(2.5, 8), target == null ? ahead(18, 0) : target.position().add(target.getDeltaMovement().multiply(12, 0, 12)), 26);
                sound(SoundEvents.SNOW_GOLEM_SHOOT, 4, 0.3F);
            }
            case ROAR -> {
                if (tick != 20) return;
                sound(SoundEvents.RAVAGER_ROAR, 8, 0.3F);
                for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(16, 4, 16), this::canStrike)) {
                    push(e, e.position().subtract(position()), 1.1, 0.25);
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 1), this);
                    e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200), this);
                }
                if (getHealth() < getMaxHealth() * 0.6F) reinforce(EntityType.ZOMBIE, 3);
            }
            case KNEEL -> {
                if (tick == 8) quake(position(), 3);
                if (tick % 6 == 0 && tick < 104) particles(ParticleTypes.CRIT, position().add(0, 7, 0), 8, 1, 0.1);
            }
            default -> {}
        }
    }

    /** In the hand, a good way up. */
    @Override
    protected void positionRider(Entity rider, Entity.MoveFunction move) {
        Vec3 hand = Vec3.directionFromRotation(0, yBodyRot).scale(3.6);
        if (hasPassenger(rider)) move.accept(rider, getX() + hand.x, getY() + 5.4 - rider.getBbHeight() * 0.5, getZ() + hand.z);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        float before = getHealth();
        if (!super.hurt(source, amount)) return false;
        if (level().isClientSide || !isAlive() || attack() == KNEEL || source.getDirectEntity() == null || source.getDirectEntity().getY() > getY() + 2.6) return true;
        sore += before - getHealth();
        if (sore < ANKLES) return true;
        sore = 0;
        if (isHolding()) release(ahead(3, 1), forward(), 0.2, 0.1);
        queueAttack(KNEEL);
        return true;
    }

    /** Leaves are no obstacle at that size. */
    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || !isAlive() || !horizontalCollision || tickCount % 5 != 0 || !ForgeEventFactory.getMobGriefingEvent(level(), this)) return;
        AABB box = getBoundingBox().inflate(0.4, 0, 0.4);
        for (BlockPos p : BlockPos.betweenClosed(Mth.floor(box.minX), Mth.floor(box.minY), Mth.floor(box.minZ), Mth.floor(box.maxX), Mth.floor(box.maxY), Mth.floor(box.maxZ))) if (level().getBlockState(p).is(BlockTags.LEAVES)) level().destroyBlock(p, true, this);
    }

    @Override
    public boolean causeFallDamage(float distance, float power, DamageSource source) { return false; }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) { playSound(SoundEvents.RAVAGER_STEP, 3, 0.4F); }

    @Override
    public boolean isAlliedTo(Entity e) { return e instanceof Zombie || e instanceof Giant || super.isAlliedTo(e); }
}
