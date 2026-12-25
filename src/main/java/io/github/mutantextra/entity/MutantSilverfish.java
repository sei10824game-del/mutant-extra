package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.InfestedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Stone-shelled tunneller: strikes from below, rolls up into a boulder and wakes whatever sleeps in the walls. Its belly is soft. */
public class MutantSilverfish extends MutantMob {
    public static final int BITE = 0, BURROW = 1, SCALES = 2, ROLL = 3, SWARM = 4, FLIPPED = 5;
    /** Ticks of the burrow attack: gone, no longer steering, back out. */
    private static final int DOWN = 12, FIXED = 38, UP = 46;

    private final Set<LivingEntity> rammed = new HashSet<>();
    private Vec3 rollDir = Vec3.ZERO;

    public MutantSilverfish(EntityType<? extends MutantSilverfish> type, Level level) {
        super(type, level, new Attack(16, 8, 0, 2.6), new Attack(66, 130, 3, 20), new Attack(30, 80, 4, 20), new Attack(72, 140, 4, 18), new Attack(40, 500, 0, 24), new Attack(60, 0, 99, 0));
    }

    public static AttributeSupplier.Builder attributes() { return stats(140, 8, 0.34, 10); }

    @Override
    protected boolean canStart(int id, LivingEntity target) {
        return switch (id) {
            case BURROW, ROLL -> onGround() && Math.abs(target.getY() - getY()) < 3;
            case SWARM -> getHealth() < getMaxHealth() * 0.7F;
            default -> true;
        };
    }

    @Override
    protected int choose(List<Integer> usable) { return usable.contains(SWARM) ? SWARM : super.choose(usable); }

    /** Under the ground, where nothing can reach it. */
    public boolean isBurrowed() {
        if (attack() != BURROW) return false;
        float tick = level().isClientSide ? attackAnims[BURROW].getAccumulatedTime() / 50F : attackTick;
        return tick >= DOWN && tick < UP;
    }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        BlockParticleOption dirt = new BlockParticleOption(ParticleTypes.BLOCK, getBlockStateOn());
        switch (id) {
            case BITE -> {
                if (tick < 6) face(target, 30);
                if (tick == 6) {
                    sound(SoundEvents.EVOKER_FANGS_ATTACK, 1.2F, 0.7F);
                    strike(ahead(2.3, 0.6), 1.9, 1, 0.5, 0.15);
                }
            }
            case BURROW -> {
                if (tick < DOWN) face(target, 30);
                if (tick < UP && tick % 2 == 0) {
                    particles(dirt, position().add(0, 0.1, 0), tick < FIXED ? 14 : 30, 0.8, 0.12);
                    if (tick % 4 == 0) sound(SoundEvents.ROOTED_DIRT_BREAK, 2, 0.5F);
                }
                if (tick >= DOWN && tick < FIXED && target != null) { // the crumbling trail gives it away, and for the last moments it no longer steers
                    Vec3 d = target.position().subtract(position());
                    double speed = Math.min(0.75, d.horizontalDistance() * 0.5);
                    Vec3 flat = new Vec3(d.x, 0, d.z).normalize().scale(speed);
                    setDeltaMovement(flat.x, getDeltaMovement().y, flat.z);
                    hasImpulse = true;
                } else if (tick == FIXED) setDeltaMovement(0, getDeltaMovement().y, 0);
                if (tick == UP) {
                    strike(position().add(0, 0.8, 0), 2.8, 1.6F, 0.3, 1.05);
                    particles(dirt, position().add(0, 0.6, 0), 140, 1.4, 0.3);
                    sound(SoundEvents.GENERIC_EXPLODE, 1, 0.8F);
                    sound(SoundEvents.SILVERFISH_AMBIENT, 3, 0.4F);
                }
            }
            case SCALES -> {
                if (tick < 12) face(target, 25);
                if (tick != 12) return;
                Vec3 from = ahead(0.6, 1.5), d = target == null ? forward() : target.position().add(0, target.getBbHeight() / 2, 0).subtract(from);
                for (int i = -3; i <= 3; i++) {
                    Shard scale = new Shard(MutantExtra.SCALE.get(), level(), this);
                    scale.setPos(from);
                    Vec3 dir = d.normalize().add(0, 0.05, 0).yRot(i * 0.16F);
                    scale.shoot(dir.x, dir.y, dir.z, 1.5F, 1);
                    level().addFreshEntity(scale);
                }
                sound(SoundEvents.DEEPSLATE_TILES_BREAK, 2.5F, 0.7F);
            }
            case ROLL -> {
                if (tick < 14) {
                    face(target, 30);
                    if (tick == 2) sound(SoundEvents.SILVERFISH_HURT, 2, 0.4F);
                    rollDir = forward();
                    rammed.clear();
                } else if (tick < 58) {
                    ram(rollDir, 0.68, rammed, 1.35F, 0.7, SoundEvents.IRON_GOLEM_ATTACK);
                    if (tick % 3 == 0) {
                        sound(SoundEvents.DEEPSLATE_STEP, 2, 0.5F);
                        particles(dirt, position(), 10, 0.7, 0.1);
                    }
                    if (horizontalCollision && tick > 16) {
                        sound(SoundEvents.SHIELD_BREAK, 2, 0.5F);
                        particles(dirt, position().add(0, 1, 0), 60, 0.8, 0.2);
                        queueAttack(FLIPPED);
                    }
                }
            }
            case SWARM -> {
                if (tick == 6) sound(SoundEvents.SILVERFISH_AMBIENT, 4, 0.4F);
                if (tick != 16) return;
                wakeWalls();
                for (int i = 0; i < 4; i++) {
                    Silverfish young = EntityType.SILVERFISH.create(level());
                    if (young != null) Brood.release(this, young, 1.6, 0.3);
                }
                particles(dirt, position(), 80, 1.8, 0.2);
            }
            default -> {}
        }
    }

    /** What an ordinary silverfish does when hurt: break the infested blocks around it, which frees their tenants. */
    private void wakeWalls() {
        if (!ForgeEventFactory.getMobGriefingEvent(level(), this)) return;
        int left = 6;
        for (BlockPos pos : BlockPos.withinManhattan(blockPosition(), 8, 5, 8)) {
            if (!(level().getBlockState(pos).getBlock() instanceof InfestedBlock)) continue;
            level().destroyBlock(pos, true, this);
            if (--left == 0) return;
        }
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) { return isBurrowed() && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || super.isInvulnerableTo(source); }

    @Override
    public boolean isPickable() { return !isBurrowed() && super.isPickable(); }

    @Override
    public boolean isPushable() { return !isBurrowed() && super.isPushable(); }

    @Override
    public boolean hurt(DamageSource source, float amount) { return super.hurt(source, attack() == FLIPPED ? amount * 2 : attack() == ROLL && attackTick >= 14 ? amount * 0.4F : amount); }

    @Override
    public boolean isAlliedTo(net.minecraft.world.entity.Entity e) { return e instanceof Silverfish || e instanceof MutantSilverfish || super.isAlliedTo(e); }

    @Override
    public MobType getMobType() { return MobType.ARTHROPOD; }

    @Override
    protected SoundEvent getAmbientSound() { return SoundEvents.SILVERFISH_AMBIENT; }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.SILVERFISH_HURT; }

    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.SILVERFISH_DEATH; }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) { playSound(SoundEvents.SILVERFISH_STEP, 0.8F, 0.6F); }
}
