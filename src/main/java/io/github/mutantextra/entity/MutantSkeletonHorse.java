package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.horse.SkeletonHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;

/** The storm put it together. Everybody who comes too close finds out why it stands there. */
public class MutantSkeletonHorse extends MutantAnimal {
    public static final int STOMP = 0, BOLT = 1, RIBS = 2, GALLOP = 3, RIDERS = 4, STUNNED = 5;

    private final Set<LivingEntity> rammed = new HashSet<>();
    private Vec3 mark = Vec3.ZERO;

    public MutantSkeletonHorse(EntityType<? extends MutantSkeletonHorse> type, Level level) {
        super(type, level, SkeletonHorse.class, new Attack(36, 14, 0, 3.2), new Attack(62, 130, 3, 24), new Attack(44, 90, 4, 20), new Attack(64, 150, 5, 20), new Attack(46, 700, 0, 30), new Attack(76, 0, 0, -1));
        exposedIn(STUNNED);
        voice(SoundEvents.SKELETON_HORSE_AMBIENT, SoundEvents.SKELETON_HORSE_HURT, SoundEvents.SKELETON_HORSE_DEATH);
    }

    public static AttributeSupplier.Builder attributes() { return stats(170, 11, 0.36, 2); }

    @Override
    protected void addTargetGoals() {
        super.addTargetGoals();
        targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, p -> distanceToSqr(p) < 100)); // the trap
    }

    @Override
    public boolean requiresCustomPersistence() { return getSpawnType() != MobSpawnType.NATURAL; }

    @Override
    public MobType getMobType() { return MobType.UNDEAD; }

    @Override
    protected boolean canStart(int id, LivingEntity target) { return id != RIDERS || getHealth() < getMaxHealth() * 0.7F; }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case STOMP -> {
                if (tick < 12) face(target, 20);
                if (tick != 18) return;
                strike(ahead(2.4, 0.5), 2.9, 1.1F, 0.6, 0.3);
                particles(ParticleTypes.ELECTRIC_SPARK, ahead(2.2, 0.3), 40, 1.3, 0.3);
                sound(SoundEvents.SKELETON_HORSE_GALLOP_WATER, 3, 0.6F);
            }
            case BOLT -> {
                if (tick < 50) face(target, 15);
                if (tick == 6) {
                    BlockPos rod = BlockPos.findClosestMatch(blockPosition(), 8, 4, p -> level().getBlockState(p).is(Blocks.LIGHTNING_ROD)).orElse(null);
                    if (rod != null) { // all of it goes the short way
                        bolt(Vec3.atBottomCenterOf(rod.above()));
                        queueAttack(STUNNED);
                        return;
                    }
                }
                int beat = tick % 16;
                if (tick < 6 || tick > 54) return;
                if (beat == 6) mark = target == null ? ahead(6, 0) : target.position();
                if (beat != 5) particles(ParticleTypes.ELECTRIC_SPARK, mark.add(0, 0.2, 0), 8, 0.9, 0.05);
                if (beat != 5 || tick < 16) return;
                bolt(mark);
                strike(mark.add(0, 1, 0), 2.1, 0.9F, 0.3, 0.3);
            }
            case RIBS -> {
                if (tick < 28) face(target, 15);
                if (tick != 14 && tick != 26) return;
                for (int i = -2; i <= 2; i++) shoot(MutantExtra.RIB.get(), ahead(0.8, 1.9), target, i * 0.15F, 1.35F, 1);
                sound(SoundEvents.SKELETON_SHOOT, 3, 0.6F);
            }
            case GALLOP -> {
                if (tick < 12) {
                    face(target, 25);
                    rammed.clear();
                    return;
                }
                if (tick > 54) return;
                face(target, 4);
                if (tick % 22 == 0) rammed.clear();
                ram(forward(), 1.05, rammed, 1, 0.45, SoundEvents.PLAYER_ATTACK_KNOCKBACK);
                particles(ParticleTypes.ELECTRIC_SPARK, position().add(0, 0.6, 0), 8, 0.8, 0.2);
                if (tick % 3 == 0) sound(SoundEvents.HORSE_GALLOP, 2, 1.2F);
                if (tick > 15 && horizontalCollision) queueAttack(STUNNED);
            }
            case RIDERS -> {
                if (tick == 4) sound(SoundEvents.SKELETON_HORSE_AMBIENT, 5, 0.4F);
                if (tick != 22) return;
                bolt(position().add(2, 0, 0));
                bolt(position().add(-2, 0, 0));
                reinforce(EntityType.SKELETON, 2);
            }
            case STUNNED -> reel(tick, 76, 3);
            default -> {}
        }
    }

    /** Only looks like one: no fires, no charged creepers. */
    private void bolt(Vec3 at) {
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level());
        if (bolt == null) return;
        bolt.moveTo(at);
        bolt.setVisualOnly(true);
        level().addFreshEntity(bolt);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide && isAlive() && tickCount % 20 == 0 && level().isRainingAt(blockPosition())) heal(level().isThundering() ? 2 : 1);
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) { return source.is(DamageTypeTags.IS_LIGHTNING) || super.isInvulnerableTo(source); }

    @Override
    public void thunderHit(ServerLevel level, LightningBolt bolt) { heal(20); }
}
