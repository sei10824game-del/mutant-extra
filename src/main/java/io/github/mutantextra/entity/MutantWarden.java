package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.GameEventTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.DynamicGameEventListener;
import net.minecraft.world.level.gameevent.EntityPositionSource;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEventListener;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.function.BiConsumer;
import java.util.function.Predicate;

/** It cannot see. Sneaking past it works, throwing a snowball the other way works, a bell works best of all. */
public class MutantWarden extends MutantMob {
    public static final int CLAW = 0, SLAM = 1, SONIC = 2, RINGS = 3, SOULS = 4, BURROW = 5, SNIFF = 6, DEAFENED = 7;
    public static final int MEMORY = 100, BOOM = 34, UNDER = 20, OUT = 54;
    private static final int EARS = 24, NOSE = 12, USED_TO_IT = 700;
    private static final float CHOKE = 25;

    private final DynamicGameEventListener<GameEventListener> ears = new DynamicGameEventListener<>(new GameEventListener() {
        private final PositionSource source = new EntityPositionSource(MutantWarden.this, 3);

        @Override
        public PositionSource getListenerSource() { return source; }

        @Override
        public int getListenerRadius() { return EARS; }

        @Override
        public boolean handleGameEvent(ServerLevel level, GameEvent event, GameEvent.Context context, Vec3 at) { return listen(level, event, context.sourceEntity(), at); }
    });
    private int heard, deafUntil;
    /** Something went thud over there. */
    @Nullable
    private Vec3 noise;
    private float choke;

    public MutantWarden(EntityType<? extends MutantWarden> type, Level level) {
        super(type, level, new Attack(38, 20, 0, 3.2), new Attack(56, 100, 2, 11), new Attack(62, 170, 4, 20), new Attack(80, 170, 0, 11), new Attack(62, 190, 4, 24), new Attack(80, 240, 6, 24), new Attack(56, 0, 0, -1), new Attack(110, 0, 0, -1));
        exposedIn(DEAFENED);
        voice(SoundEvents.WARDEN_AMBIENT, SoundEvents.WARDEN_HURT, SoundEvents.WARDEN_DEATH);
        setMaxUpStep(1.5F);
        xpReward = 80;
    }

    public static AttributeSupplier.Builder attributes() { return stats(700, 24, 0.32, 6); }

    @Override
    public void updateDynamicGameEventListener(BiConsumer<DynamicGameEventListener<?>, ServerLevel> call) { if (level() instanceof ServerLevel server) call.accept(ears, server); }

    /** Whoever has been quiet for long enough is not there. */
    @Override
    protected boolean canStart(int id, LivingEntity target) { return tickCount - heard <= MEMORY; }

    /** Nothing it could look out for. */
    @Override
    protected void addTargetGoals() {}

    private boolean listen(ServerLevel level, GameEvent event, @Nullable Entity cause, Vec3 at) {
        if (!isAlive() || isNoAi() || attack() == DEAFENED) return false;
        if (event == GameEvent.BLOCK_CHANGE && level.getBlockState(BlockPos.containing(at)).is(Blocks.BELL)) {
            deafen();
            return true;
        }
        if (!event.is(GameEventTags.WARDEN_CAN_LISTEN)) return false;
        if (cause instanceof Projectile thrown) { // whoever threw it is not where it landed
            if (thrown.getOwner() == this || event != GameEvent.PROJECTILE_LAND || getTarget() != null && tickCount - heard < 20) return false;
            setTarget(null);
            noise = at;
            heard = tickCount;
            return true;
        }
        if (!(cause instanceof LivingEntity e) || !canStrike(e) || e.isSteppingCarefully() && event.is(GameEventTags.IGNORE_VIBRATIONS_SNEAKING)) return false;
        notice(e);
        return true;
    }

    private void notice(LivingEntity e) {
        if (getTarget() == null || !getTarget().isAlive() || e instanceof Player && !(getTarget() instanceof Player)) setTarget(e);
        if (e == getTarget()) heard = tickCount;
    }

    /** One can only do that so often. */
    private void deafen() {
        if (tickCount < deafUntil) return;
        deafUntil = tickCount + USED_TO_IT;
        queueAttack(DEAFENED);
    }

    @Override
    public boolean canDisableShield() { return true; }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case CLAW -> {
                if (tick < 9 || tick > 12 && tick < 21) face(target, 25);
                if (tick != 10 && tick != 22) return;
                strike(ahead(2.4, 1.8), 2.7, 1, 1, 0.25);
                sound(SoundEvents.WARDEN_ATTACK_IMPACT, 3, 0.8F);
            }
            case SLAM -> {
                if (tick < 18) face(target, 20);
                if (tick == 4) sound(SoundEvents.WARDEN_ROAR, 3, 1.3F);
                if (tick != 22) return;
                strike(ahead(2.6, 0.6), 2.8, 1.2F, 0.6, 0.7);
                sound(SoundEvents.WARDEN_ATTACK_IMPACT, 4, 0.5F);
                if (level() instanceof ServerLevel server) for (int i = -2; i <= 2; i++) Spike.line(MutantExtra.SCULK_SPIKE.get(), server, this, position().add(forward().yRot(-i * 0.35F).scale(3)), getYRot() + i * 20, 11, 13);
            }
            case SONIC -> { // it stops listening to where you are a moment before it opens up
                if (tick < BOOM - 6) face(target, 20);
                if (tick == 1) {
                    choke = 0;
                    sound(SoundEvents.WARDEN_SONIC_CHARGE, 4, 0.9F);
                }
                if (tick < BOOM && tick % 3 == 0) particles(ParticleTypes.SCULK_SOUL, ahead(1.3, 2.2), 3, 0.6, 0.03);
                if (tick != BOOM) return;
                sound(SoundEvents.WARDEN_SONIC_BOOM, 5, 0.9F);
                Vec3 from = ahead(1, 2.2), to = target == null ? forward() : target.getBoundingBox().getCenter().subtract(from).normalize();
                boom(this, from, new Vec3(getLookAngle().x, to.y, getLookAngle().z).normalize(), 22, 18, this::canStrike);
            }
            case RINGS -> {
                if (tick < 14) face(target, 20);
                for (int start : new int[] {18, 34}) {
                    if (tick == start) {
                        strike(ahead(1.8, 0.5), 2.4, 0.8F, 0.5, 0.4);
                        sound(SoundEvents.WARDEN_ATTACK_IMPACT, 4, 0.4F);
                    }
                    double r = 2 + (tick - start) * 0.45;
                    if (tick >= start && r < 14) ring(r);
                }
            }
            case SOULS -> {
                if (tick < 50) face(target, 15);
                if (tick == 4) sound(SoundEvents.SCULK_SHRIEKER_SHRIEK, 4, 0.8F);
                if (tick < 16 || tick > 46 || tick % 5 != 1) return;
                Shard soul = new Shard(MutantExtra.LOST_SOUL.get(), level(), this).chase(target);
                Vec3 out = forward().yRot((tick / 5 % 2 == 0 ? 1.2F : -1.2F) * (0.5F + random.nextFloat() * 0.5F));
                soul.setPos(position().add(out.scale(1.2)).add(0, 4.2, 0));
                soul.shoot(out.x, 0.7, out.z, 0.6F, 0);
                level().addFreshEntity(soul);
                sound(SoundEvents.SOUL_ESCAPE, 4, 0.8F);
            }
            case BURROW -> burrow(tick, target);
            case SNIFF -> {
                if (tick == 2) sound(SoundEvents.WARDEN_SNIFF, 4, 0.8F);
                if (tick != 42) return;
                level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(NOSE), this::canStrike).stream()
                        .min(Comparator.comparing((LivingEntity e) -> !(e instanceof Player)).thenComparingDouble(this::distanceToSqr)).ifPresent(e -> {
                            notice(e);
                            sound(SoundEvents.WARDEN_AGITATED, 4, 0.8F);
                        });
            }
            case DEAFENED -> {
                if (tick == 1) sound(SoundEvents.WARDEN_ROAR, 5, 1.5F);
                if (tick % 5 == 0 && tick < 96) particles(ParticleTypes.SCULK_CHARGE_POP, ahead(0.8, 3), 8, 0.7, 0.05);
            }
            default -> {}
        }
    }

    /** Through walls, shields and everybody in between. */
    public static void boom(LivingEntity from, Vec3 at, Vec3 dir, double range, float damage, Predicate<LivingEntity> prey) {
        if (!(from.level() instanceof ServerLevel server)) return;
        for (int i = 1; i < range; i++) server.sendParticles(ParticleTypes.SONIC_BOOM, at.x + dir.x * i, at.y + dir.y * i, at.z + dir.z * i, 1, 0, 0, 0, 0);
        for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class, new AABB(at, at.add(dir.scale(range))).inflate(2), prey)) {
            Vec3 to = e.getBoundingBox().getCenter().subtract(at);
            double along = to.dot(dir);
            if (along > 0 && along < range && to.subtract(dir.scale(along)).length() < 1.2 + e.getBbWidth() / 2 && e.hurt(from.damageSources().sonicBoom(from), damage)) push(e, dir, 2, 0.35);
        }
    }

    /** Runs along the ground; whoever is in the air when it passes is fine. */
    private void ring(double r) {
        for (int i = 0; i < 28; i++) {
            Vec3 at = position().add(new Vec3(r, 0.15, 0).yRot(i * Mth.TWO_PI / 28 + (float) r));
            particles(i % 4 == 0 ? ParticleTypes.SCULK_SOUL : ParticleTypes.SCULK_CHARGE_POP, at, 1, 0.05, 0.01);
        }
        for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(r + 1, 1, r + 1), this::canStrike)) {
            double off = e.position().subtract(position()).horizontalDistance() - r;
            if (e.onGround() && Math.abs(off) < 0.6 && Math.abs(e.getY() - getY()) < 2 && hit(e, 0.6F)) push(e, Vec3.ZERO, 0, 0.7);
        }
    }

    private void burrow(int tick, @Nullable LivingEntity target) {
        if (tick < 10) face(target, 20);
        if (tick == 2) sound(SoundEvents.WARDEN_DIG, 4, 1);
        if (tick < UNDER || tick > 40 && tick < OUT + 6) particles(new BlockParticleOption(ParticleTypes.BLOCK, tick < UNDER ? getBlockStateOn() : Blocks.SCULK.defaultBlockState()), position(), 14, 0.9, 0.15);
        if (tick == 40) { // the ground gives it away for a moment
            if (target != null) {
                double y = Spike.floor(level(), target.getX(), target.getY(), target.getZ());
                if (!Double.isNaN(y) && level().noCollision(this, getDimensions(getPose()).makeBoundingBox(target.getX(), y, target.getZ()))) moveTo(target.getX(), y, target.getZ());
            }
            sound(SoundEvents.WARDEN_EMERGE, 4, 1.4F);
        }
        if (tick != OUT) return;
        strike(position().add(0, 1, 0), 3.2, 1.4F, 0.5, 1.1);
        sound(SoundEvents.WARDEN_ATTACK_IMPACT, 5, 0.5F);
        particles(ParticleTypes.SCULK_SOUL, position().add(0, 0.5, 0), 40, 1.2, 0.1);
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) { return attack() == BURROW && attackTick > UNDER && attackTick < OUT - 4 && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || super.isInvulnerableTo(source); }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!super.hurt(source, amount)) return false;
        if (level().isClientSide || !isAlive()) return true;
        if (source.getEntity() instanceof LivingEntity e && canStrike(e) | e == getTarget()) notice(e);
        else if (source.getEntity() instanceof Mob e && getTarget() == null && !isAlliedTo(e)) { // monsters only when they started it
            setTarget(e);
            heard = tickCount;
        }
        if (source.is(DamageTypeTags.IS_EXPLOSION)) deafen();
        else if (attack() == SONIC && attackTick < BOOM && (choke += amount) >= CHOKE) queueAttack(DEAFENED);
        return true;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(level() instanceof ServerLevel server) || !isAlive() || isNoAi()) return;
        LivingEntity target = getTarget();
        if (tickCount % (target == null ? 60 : 25) == 0) sound(SoundEvents.WARDEN_HEARTBEAT, 4, 0.8F);
        if ((tickCount + getId()) % 120 == 0) Warden.applyDarknessAround(server, position(), this, 20);
        if (target != null || noise != null && (position().distanceToSqr(noise) < 9 || tickCount - heard > 2 * MEMORY)) noise = null;
        if (noise != null && tickCount % 10 == 0) getNavigation().moveTo(noise.x, noise.y, noise.z, 1);
        if (attack() != NONE) return;
        if (target != null && (!canStrike(target) || distanceToSqr(target) > 1600)) setTarget(null);
        else if (target != null && tickCount - heard > MEMORY) { // it was here a moment ago
            setTarget(null);
            queueAttack(SNIFF);
        } else if (target == null && tickCount % 240 == 0 && server.hasNearbyAlivePlayer(getX(), getY(), getZ(), EARS)) queueAttack(SNIFF);
    }

    @Override
    public boolean fireImmune() { return true; }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) { playSound(SoundEvents.WARDEN_STEP, 4, 0.8F); }

    @Override
    public boolean isAlliedTo(Entity e) { return e instanceof Warden || super.isAlliedTo(e); }
}
