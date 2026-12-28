package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** A war cock and the child on its back. The child is the dangerous one. */
public class MutantChickenJockey extends MutantJockey {
    public static final int PECK = 0, JOUST = 1, SWOOP = 2, HATCH = 3, FLURRY = 4, TANTRUM = 5;
    private final Set<LivingEntity> rammed = new HashSet<>();

    public MutantChickenJockey(EntityType<? extends MutantChickenJockey> type, Level level) {
        super(type, level, EntityDimensions.scalable(1.5F, 2.5F), EntityDimensions.scalable(0.9F, 1.8F), new Attack(24, 10, 0, 2.4), new Attack(76, 120, 5, 22), new Attack(76, 140, 3, 18),
                new Attack(40, 420, 0, 20), new Attack(46, 40, 0, 3), new Attack(66, 150, 0, 5), new Attack(34, 0, 0, -1), new Attack(60, 0, 0, -1));
    }

    public static AttributeSupplier.Builder attributes() { return stats(200, 8, 0.36, 3); }

    @Override
    protected void become(int half, MutantJockey partner) {
        super.become(half, partner);
        if (half == RIDER) getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.46); // as fast as all of these children
    }

    @Override
    protected boolean canStart(int id, LivingEntity target) {
        return switch (id) {
            case PECK -> half() != RIDER;
            case JOUST -> half() == BOTH;
            case SWOOP -> half() != RIDER && onGround();
            case HATCH -> half() != RIDER && getHealth() < getMaxHealth() * 0.85F;
            default -> half() == RIDER;
        };
    }

    @Override
    protected int choose(List<Integer> usable) { return usable.contains(HATCH) ? HATCH : super.choose(usable); }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case PECK -> {
                if (tick < 18) face(target, 30);
                if (tick != 6 && tick != 12 && tick != 18) return;
                strike(ahead(1.6, 1.2), 1.6, 0.6F, 0.15, 0.05, e -> e.invulnerableTime = 0);
                sound(SoundEvents.CHICKEN_HURT, 1.6F, 0.6F);
            }
            case JOUST -> { // the lance is longer than anybody's sword; it does not like walls
                if (tick < 18) face(target, 25);
                if (tick == 4) sound(SoundEvents.RAID_HORN.value(), 12, 1.6F);
                if (tick == 18) rammed.clear();
                if (tick < 18 || tick > 58) return;
                face(target, 2);
                for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, AABB.ofSize(ahead(2.6, 1.4), 1.8, 1.8, 1.8), this::canStrike)) {
                    if (!rammed.add(e) || !hit(e, 1.7F)) continue;
                    push(e, forward(), 1.4, 0.55);
                    sound(SoundEvents.TRIDENT_HIT, 3, 0.6F);
                }
                ram(forward(), 0.8, rammed, 1, 0.4, SoundEvents.CHICKEN_HURT);
                if (tick % 4 == 0) sound(SoundEvents.CHICKEN_STEP, 2, 0.5F);
                if (tick > 21 && horizontalCollision) {
                    sound(SoundEvents.PLAYER_BIG_FALL, 3, 0.6F);
                    queueAttack(GRIEF);
                }
            }
            case SWOOP -> {
                if (tick < 8) face(target, 30);
                if (tick == 8) {
                    jumpAt(target == null ? ahead(5, 0) : target.position(), 1.15);
                    sound(SoundEvents.CHICKEN_AMBIENT, 4, 0.4F);
                }
                if (tick > 8 && tick % 4 == 0 && !onGround()) sound(SoundEvents.ENDER_DRAGON_FLAP, 1, 1.6F);
                if (tick < 12 || !onGround() && !isInWater()) return;
                strike(position(), 3.1, 1.2F, 0.8, 0.45);
                for (int i = 0; i < 12; i++) {
                    Shard quill = new Shard(MutantExtra.FEATHER.get(), level(), this);
                    quill.setPos(position().add(0, 0.9, 0));
                    Vec3 d = new Vec3(1, 0.05, 0).yRot(i * Mth.TWO_PI / 12);
                    quill.shoot(d.x, d.y, d.z, 1.1F, 2);
                    level().addFreshEntity(quill);
                }
                particles(ParticleTypes.CLOUD, position(), 40, 1.6, 0.1);
                sound(SoundEvents.PLAYER_BIG_FALL, 2, 0.7F);
                endAttack();
            }
            case HATCH -> { // nobody knows how it does that
                if (tick % 6 == 2 && tick < 18) sound(SoundEvents.CHICKEN_EGG, 2, 0.6F);
                if (tick != 18 || !(level() instanceof ServerLevel server)) return;
                for (int i = 0; i < 3; i++) {
                    Zombie child = EntityType.ZOMBIE.create(server);
                    if (child == null) return;
                    ForgeEventFactory.onFinalizeSpawn(child, server, server.getCurrentDifficultyAt(blockPosition()), MobSpawnType.MOB_SUMMONED, new Zombie.ZombieGroupData(true, false), null);
                    Brood.release(this, child, 1.6, 0.3);
                }
                particles(ParticleTypes.ITEM_SNOWBALL, position().add(0, 0.6, 0), 40, 0.8, 0.2);
                sound(SoundEvents.TURTLE_EGG_HATCH, 3, 0.6F);
            }
            case FLURRY -> {
                if (tick < 28) face(target, 40);
                if (tick == 6 || tick == 12 || tick == 18) {
                    strike(ahead(1.7, 0.8), 1.6, 0.55F, 0.05, 0.02, e -> e.invulnerableTime = 0);
                    sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, 1.5F);
                }
                if (tick == 28) {
                    setDeltaMovement(forward().scale(0.7).add(0, 0.42, 0));
                    hasImpulse = true;
                    sound(SoundEvents.ZOMBIE_AMBIENT, 2, 1.7F);
                }
                if (tick == 36) strike(ahead(1.4, 0.7), 2.1, 1.3F, 1, 0.4);
            }
            case TANTRUM -> { // kicking and screaming
                if (tick % 9 == 3 && tick < 54) sound(SoundEvents.ZOMBIE_HURT, 2.5F, 1.8F);
                if (tick < 12 || tick > 52 || tick % 8 != 4) return;
                strike(position().add(0, 0.4, 0), 3.4, 0.6F, 0.05, 0.25);
                particles(new BlockParticleOption(ParticleTypes.BLOCK, getBlockStateOn()), position(), 30, 1.4, 0.15);
                sound(SoundEvents.GENERIC_SMALL_FALL, 2, 0.6F);
            }
            default -> {
                if (id == SPLIT && tick == 4) sound(SoundEvents.CHICKEN_HURT, 3, 0.5F);
                tickHalves(id, tick, target);
            }
        }
    }

    @Override
    public boolean isAlliedTo(Entity e) { return e instanceof Zombie || e instanceof Chicken || super.isAlliedTo(e); }

    @Override
    public MobType getMobType() { return half() == MOUNT ? MobType.UNDEFINED : MobType.UNDEAD; }

    @Override
    protected SoundEvent getAmbientSound() { return half() == MOUNT ? SoundEvents.CHICKEN_AMBIENT : SoundEvents.ZOMBIE_AMBIENT; }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return half() == MOUNT ? SoundEvents.CHICKEN_HURT : SoundEvents.ZOMBIE_HURT; }

    @Override
    protected SoundEvent getDeathSound() { return half() == MOUNT ? SoundEvents.CHICKEN_DEATH : SoundEvents.ZOMBIE_DEATH; }

    @Override
    public float getVoicePitch() { return half() == RIDER ? 1.5F : super.getVoicePitch(); }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) { playSound(SoundEvents.CHICKEN_STEP, 0.5F, 0.6F); }
}
