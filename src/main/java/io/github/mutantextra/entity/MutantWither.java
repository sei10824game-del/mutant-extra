package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.WitherSkeleton;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;

/** Five heads, two scythes. When all of that has gone off at once it needs a moment. */
public class MutantWither extends MutantBoss {
    public static final int SKULLS = 0, REAP = 1, CHARGE = 2, GRAVES = 3, NOVA = 4, SPENT = 5, CALL = 6;
    private static final int BLAST = 70;
    /** Where the skulls come from: right, up and forward of its middle. */
    private static final double[][] MOUTHS = {{0, 3.7, 0.8}, {1.6, 3.6, 0.6}, {-1.6, 3.6, 0.6}, {1, 2.4, 0.8}, {-1, 2.4, 0.8}};

    private final Set<LivingEntity> rammed = new HashSet<>();
    private Vec3 dir = Vec3.ZERO;

    public MutantWither(EntityType<? extends MutantWither> type, Level level) {
        super(type, level, BossEvent.BossBarColor.BLUE, new Attack(66, 50, 3, 32), new Attack(36, 24, 0, 4.2), new Attack(56, 140, 5, 26), new Attack(60, 170, 0, 26), new Attack(78, 520, 0, 14), new Attack(120, 0, 0, -1), new Attack(50, 560, 0, 40));
        exposedIn(SPENT);
        voice(SoundEvents.WITHER_AMBIENT, SoundEvents.WITHER_HURT, SoundEvents.WITHER_DEATH);
        moveControl = new Hover.Control(this, 0.05);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder attributes() { return stats(900, 16, 0.4, 6); }

    /** The soul sand is put up the same way; what answers is not always what was called. */
    public static void onJoin(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof WitherBoss plain) || !(event.getLevel() instanceof ServerLevel level) || event.loadedFromDisk() || plain.getInvulnerableTicks() == 0) return;
        if (!checkSpawn(level, plain.blockPosition(), level.random, 6)) return;
        MutantWither mutant = MutantExtra.WITHER.get().create(level);
        if (mutant == null) return;
        event.setCanceled(true);
        mutant.moveTo(plain.getX(), plain.getY(), plain.getZ(), plain.getYRot(), 0);
        mutant.setCustomName(plain.getCustomName());
        mutant.queueAttack(NOVA);
        level.addFreshEntity(mutant);
    }

    /** Below half its strength arrows do not reach it any more. */
    public boolean isArmored() { return getHealth() < getMaxHealth() / 2 && attack() != SPENT; }

    @Override
    protected void addTargetGoals() {
        super.addTargetGoals();
        targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Mob.class, 20, true, false, e -> !(e instanceof Enemy) && e.getMobType() != MobType.UNDEAD));
    }

    @Override
    protected void addMovementGoals() { goalSelector.addGoal(4, new Hover.Drift(this, 2.5, 7, 7)); }

    @Override
    protected boolean canStart(int id, LivingEntity target) { return id != CALL || getHealth() < getMaxHealth() * 0.6F && level().getEntitiesOfClass(WitherSkeleton.class, getBoundingBox().inflate(32)).size() < 3; }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case SKULLS -> { // each head in turn, and every fifth skull knows where it is going
                face(target, 15);
                if (tick < 12 || tick > 57 || tick % 5 != 2) return;
                int n = tick / 5 - 2;
                double[] mouth = MOUTHS[n % MOUTHS.length];
                Vec3 from = ahead(mouth[2], mouth[1]).add(forward().yRot(-Mth.HALF_PI).scale(mouth[0]));
                Vec3 d = (target == null ? ahead(12, 1) : target.getBoundingBox().getCenter()).subtract(from);
                Shard skull = new Shard(MutantExtra.SOUL_SKULL.get(), level(), this).chase(n % 5 == 4 ? target : null);
                skull.setPos(from);
                skull.shoot(d.x, d.y, d.z, n % 5 == 4 ? 0.7F : 1.2F, 2.5F);
                level().addFreshEntity(skull);
                sound(SoundEvents.WITHER_SHOOT, 3, 0.7F + n % 5 * 0.08F);
            }
            case REAP -> {
                if (tick < 12) face(target, 25);
                if (tick != 13 && tick != 21) return;
                float before = getHealth();
                strike(ahead(2.6, 1.6), 3, 1, 0.6, 0.25, e -> {
                    e.addEffect(new MobEffectInstance(MobEffects.WITHER, 120, 1), this);
                    heal(12);
                });
                if (getHealth() > before) particles(ParticleTypes.SOUL, position().add(0, 2.5, 0), 12, 0.6, 0.05);
                sound(SoundEvents.PLAYER_ATTACK_SWEEP, 4, 0.5F);
            }
            case CHARGE -> {
                if (tick < 16) face(target, 25);
                if (tick == 4) sound(SoundEvents.WITHER_AMBIENT, 6, 0.6F);
                if (tick == 16) {
                    rammed.clear();
                    dir = target == null ? forward() : target.position().add(0, target.getBbHeight() / 2 - 1.5, 0).subtract(position()).normalize();
                }
                if (tick < 17 || tick > 42) return;
                setDeltaMovement(0, dir.y * 0.95, 0);
                ram(dir, 0.95, rammed, 1.2F, 0.6, SoundEvents.WITHER_BREAK_BLOCK);
                particles(ParticleTypes.LARGE_SMOKE, position().add(0, 2, 0), 5, 0.8, 0.02);
                if (horizontalCollision && ForgeEventFactory.getMobGriefingEvent(level(), this)) smash();
            }
            case GRAVES -> { // around its victim first, then where the victim is by then
                if (tick < 30) face(target, 15);
                if (tick == 4) sound(SoundEvents.EVOKER_PREPARE_ATTACK, 4, 0.5F);
                if (tick != 18 && tick != 34 || !(level() instanceof ServerLevel server)) return;
                Vec3 at = target == null ? ahead(8, 0) : target.position();
                int count = tick == 18 ? 12 : 7;
                double r = tick == 18 ? 3.4 : 1.2;
                for (int i = 0; i < count; i++) Spike.line(MutantExtra.GRAVE_RIB.get(), server, this, at.add(new Vec3(i == 6 && r < 2 ? 0 : r, 0, 0).yRot(i * Mth.TWO_PI / (r < 2 ? 6 : 12))), 0, 1, 12);
                sound(SoundEvents.WITHER_SKELETON_HURT, 4, 0.5F);
            }
            case NOVA -> {
                setDeltaMovement(getDeltaMovement().scale(0.5).add(0, tick < 20 ? 0.04 : 0, 0));
                if (tick % 10 == 1 && tick < BLAST) sound(SoundEvents.BEACON_AMBIENT, 5, 0.5F + tick * 0.02F);
                if (tick < BLAST) {
                    Vec3 out = new Vec3(5.5 - tick * 0.06, 0, 0).yRot(tick * 0.5F);
                    for (int i = 0; i < 3; i++) particles(ParticleTypes.SOUL_FIRE_FLAME, position().add(out.yRot(i * 2.09F)).add(0, 2.5, 0), 2, 0.1, 0.02);
                }
                if (tick == BLAST) {
                    for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(9), this::canStrike)) {
                        if (e.distanceTo(this) > 11 || !hit(e, 2)) continue;
                        push(e, e.position().subtract(position()), 1.6, 0.6);
                        e.addEffect(new MobEffectInstance(MobEffects.WITHER, 200, 1), this);
                    }
                    particles(ParticleTypes.EXPLOSION_EMITTER, position().add(0, 2.5, 0), 3, 1.5, 0);
                    particles(ParticleTypes.SOUL_FIRE_FLAME, position().add(0, 2.5, 0), 220, 0.6, 0.5);
                    sound(SoundEvents.WITHER_SPAWN, 6, 1.2F);
                    sound(SoundEvents.GENERIC_EXPLODE, 6, 0.6F);
                }
                if (tick == 76) queueAttack(SPENT);
            }
            case SPENT -> reel(tick, 120, 3);
            case CALL -> {
                if (tick == 4) sound(SoundEvents.WITHER_SPAWN, 4, 1.6F);
                if (tick == 24) reinforce(EntityType.WITHER_SKELETON, 3);
            }
            default -> {}
        }
    }

    /** What a wither may break, this one breaks as well. */
    private void smash() {
        AABB box = getBoundingBox().inflate(0.6, 0, 0.6);
        for (BlockPos p : BlockPos.betweenClosed(Mth.floor(box.minX), Mth.floor(box.minY), Mth.floor(box.minZ), Mth.floor(box.maxX), Mth.floor(box.maxY), Mth.floor(box.maxZ))) {
            BlockState state = level().getBlockState(p);
            if (state.canEntityDestroy(level(), p, this) && ForgeEventFactory.onEntityDestroyBlock(this, p, state)) level().destroyBlock(p, true, this);
        }
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) { return isArmored() && source.is(DamageTypeTags.IS_PROJECTILE) || source.is(DamageTypeTags.WITHER_IMMUNE_TO) || super.isInvulnerableTo(source); }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) { return false; }

    @Override
    public MobType getMobType() { return MobType.UNDEAD; }

    @Override
    public boolean isAlliedTo(Entity e) { return e instanceof WitherSkeleton || e instanceof WitherBoss || super.isAlliedTo(e); }

    @Override
    public boolean fireImmune() { return true; }

    @Override
    public void travel(Vec3 input) {
        if (isControlledByLocalInstance() && attack() != SPENT && !isDeadOrDying()) glide(Vec3.ZERO, 0.91);
        else super.travel(Vec3.ZERO);
    }

    @Override
    public boolean causeFallDamage(float distance, float power, DamageSource source) { return false; }

    @Override
    public boolean onClimbable() { return false; }

    @Override
    protected boolean floatsFreely() { return true; }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {}
}
