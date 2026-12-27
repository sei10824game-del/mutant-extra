package io.github.mutantextra.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import java.util.function.Predicate;
import io.github.mutantextra.MutantExtra;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/** Shared brain of every mutant: a synced "current attack" id that drives both the server logic and the client animation. */
public abstract class MutantMob extends Monster {
    /** Durations are in ticks, ranges are the gap between the two hitboxes in blocks. */
    public record Attack(int duration, int cooldown, double min, double max) {}

    public static final int NONE = -1;
    public static final int DEATH_TICKS = 40;
    private static final EntityDataAccessor<Byte> ATTACK = SynchedEntityData.defineId(MutantMob.class, EntityDataSerializers.BYTE);

    public final AnimationState[] attackAnims;
    public final AnimationState deathAnim = new AnimationState();
    private final Attack[] attacks;
    private final int[] cooldowns;
    private int gap;
    private int queued = NONE;
    private float grip;
    private int exposed;
    private SoundEvent[] voice = new SoundEvent[3];
    protected int attackTick;

    protected MutantMob(EntityType<? extends MutantMob> type, Level level, Attack... attacks) {
        super(type, level);
        this.attacks = attacks;
        cooldowns = new int[attacks.length];
        attackAnims = new AnimationState[attacks.length];
        for (int i = 0; i < attacks.length; i++) attackAnims[i] = new AnimationState();
        xpReward = 40;
        setMaxUpStep(1.0F);
    }

    protected static AttributeSupplier.Builder stats(double health, double damage, double speed, double armor) {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, health).add(Attributes.ATTACK_DAMAGE, damage)
                .add(Attributes.MOVEMENT_SPEED, speed).add(Attributes.ARMOR, armor).add(Attributes.FOLLOW_RANGE, 40).add(Attributes.KNOCKBACK_RESISTANCE, 1);
    }

    // ---- hooks -----------------------------------------------------------------------------------------------------

    /** Runs every server tick of an attack. {@code target} is null once the victim is gone. */
    protected abstract void tickAttack(int id, int tick, @Nullable LivingEntity target);

    /** Extra conditions on top of range and cooldown. */
    protected boolean canStart(int id, LivingEntity target) { return true; }

    protected int choose(List<Integer> usable) { return usable.get(random.nextInt(usable.size())); }

    /** How close the mutant wants to get before it stops walking. */
    protected double preferredGap() { return 0.5; }

    // ---- attack state ----------------------------------------------------------------------------------------------

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(ATTACK, (byte) NONE);
    }

    public int attack() { return entityData.get(ATTACK); }

    /** Forces an attack, interrupting whatever runs. Used for scripted reactions such as being stunned. */
    public void queueAttack(int id) { queued = id; }

    protected void endAttack() { attackTick = Integer.MAX_VALUE; }

    private void begin(int id) {
        entityData.set(ATTACK, (byte) id);
        attackTick = 0;
        if (id != NONE) {
            cooldowns[id] = attacks[id].cooldown;
            getNavigation().stop();
        }
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (ATTACK.equals(key) && level().isClientSide) {
            for (AnimationState anim : attackAnims) anim.stop();
            if (attack() >= 0 && attack() < attackAnims.length) attackAnims[attack()].start(tickCount);
        }
    }

    // ---- helpers for the attacks -----------------------------------------------------------------------------------

    protected double gapTo(Entity e) {
        return Math.max(0, Math.sqrt(getBoundingBox().distanceToSqr(e.getBoundingBox().getCenter())) - e.getBbWidth() / 2);
    }

    protected void face(@Nullable Entity e, float maxTurn) {
        if (e == null) return;
        getLookControl().setLookAt(e, 40, 40);
        faceYaw((float) (Mth.atan2(e.getZ() - getZ(), e.getX() - getX()) * Mth.RAD_TO_DEG) - 90, maxTurn);
    }

    protected void faceYaw(float yaw, float maxTurn) {
        setYRot(Mth.approachDegrees(getYRot(), yaw, maxTurn));
        yBodyRot = yHeadRot = getYRot();
    }

    public Vec3 forward() { return Vec3.directionFromRotation(0, getYRot()); }

    protected Vec3 ahead(double distance, double height) { return position().add(forward().scale(distance)).add(0, height, 0); }

    protected boolean inFront(Vec3 point) {
        Vec3 d = point.subtract(position());
        return new Vec3(d.x, 0, d.z).dot(forward()) >= 0;
    }

    /** One missile at the middle of the target, turned aside by {@code yaw}. */
    protected void shoot(EntityType<Shard> type, Vec3 from, @Nullable LivingEntity target, float yaw, float speed, float spread) {
        Shard shard = new Shard(type, level(), this);
        shard.setPos(from);
        Vec3 d = (target == null ? forward() : target.position().add(0, target.getBbHeight() / 2, 0).subtract(from)).yRot(yaw);
        shard.shoot(d.x, d.y, d.z, speed, spread);
        level().addFreshEntity(shard);
    }

    /** Ordinary ones that leave again after a while. */
    protected void reinforce(EntityType<? extends Mob> type, int count) {
        if (level() instanceof ServerLevel server) for (int i = 0; i < count; i++) {
            Mob one = type.create(server);
            if (one == null) return;
            ForgeEventFactory.onFinalizeSpawn(one, server, server.getCurrentDifficultyAt(blockPosition()), MobSpawnType.MOB_SUMMONED, null, null);
            Brood.release(this, one, 2.2, 0.3);
        }
    }

    /** Added to the name of the texture; for those that come in several colors. */
    public String skin() { return ""; }

    /** How much larger it is than its model. */
    public float bulk() { return 1; }

    /** Whether the bright parts of the texture shine right now. */
    public boolean glows() { return true; }

    /** Something it threw came back to its hand. */
    protected void caught() {}

    /** Something it threw was stopped by a shield. */
    protected void parried() {}

    /** Mutants smash whatever they fight, but area damage never starts brawls between monsters. */
    public boolean canStrike(Entity e) { return isPrey(this, e); }

    static boolean isPrey(Mob hunter, Entity e) {
        return e instanceof LivingEntity && e != hunter && e.isAlive() && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(e) && (e == hunter.getTarget() || !(e instanceof Enemy)) && !hunter.isAlliedTo(e);
    }

    protected boolean hit(LivingEntity e, float power) {
        return e.hurt(damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * power);
    }

    public static void push(Entity e, Vec3 dir, double strength, double lift) {
        double resist = e instanceof LivingEntity l ? 1 - l.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE) : 1;
        Vec3 flat = new Vec3(dir.x, 0, dir.z).normalize().scale(strength * resist);
        e.setDeltaMovement(flat.x, Math.max(e.getDeltaMovement().y, lift * resist), flat.z);
        e.hurtMarked = true;
    }

    protected int strike(Vec3 at, double radius, float power, double knock, double lift, Consumer<LivingEntity> onHit) {
        int hits = 0;
        for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, AABB.ofSize(at, radius * 2, radius * 2, radius * 2), this::canStrike)) {
            if (e.getBoundingBox().distanceToSqr(at) > radius * radius) continue;
            if (hit(e, power)) {
                push(e, e.position().subtract(position()), knock, lift);
                onHit.accept(e);
                hits++;
            }
        }
        return hits;
    }

    protected int strike(Vec3 at, double radius, float power, double knock, double lift) { return strike(at, radius, power, knock, lift, e -> {}); }

    /** One tick of a rush that tosses everyone in the way, each of them once. */
    protected void ram(Vec3 dir, double speed, Set<LivingEntity> rammed, float power, double lift, SoundEvent impact) {
        setDeltaMovement(dir.x * speed, getDeltaMovement().y, dir.z * speed);
        hasImpulse = true;
        for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(0.7, 0, 0.7), this::canStrike)) {
            if (!rammed.add(e) || !hit(e, power)) continue;
            push(e, dir, 0.7, lift);
            sound(impact, 2, 0.6F);
        }
    }

    /** Everything hurts it more during these. */
    protected void exposedIn(int... ids) { for (int id : ids) exposed |= 1 << id; }

    protected void voice(SoundEvent ambient, SoundEvent hurt, SoundEvent death) { voice = new SoundEvent[]{ambient, hurt, death}; }

    /** One tick of seeing stars for so long. */
    protected void reel(int tick, int length, double height) {
        if (tick == 1) sound(getHurtSound(damageSources().generic()), 3, 0.5F);
        if (tick % 5 == 0 && tick < length - 8) particles(ParticleTypes.CRIT, position().add(0, height, 0), 6, 0.5, 0.08);
    }

    /** Takes off with this much lift and comes down at {@code to}. */
    protected void jumpAt(Vec3 to, double lift) {
        Vec3 d = to.subtract(position());
        int flight = 0;
        double y = 0;
        for (double v = lift; flight < 80 && (v > 0 || y > d.y); flight++, v = (v - 0.08) * 0.98) y += v;
        double run = 0.09 / (1 - Math.pow(0.91, flight));
        setDeltaMovement(d.x * run, lift, d.z * run);
        setOnGround(false); // the friction of the ground would eat half of it
        hasImpulse = true;
    }

    /** Something lying around that it cannot resist. */
    @Nullable
    protected ItemEntity nearbyItem(Predicate<ItemStack> bait, double reach) {
        List<ItemEntity> found = level().getEntitiesOfClass(ItemEntity.class, getBoundingBox().inflate(reach), i -> bait.test(i.getItem()));
        return found.isEmpty() ? null : found.get(0);
    }

    public void particles(ParticleOptions type, Vec3 at, int count, double spread, double speed) {
        if (level() instanceof ServerLevel server) server.sendParticles(type, at.x, at.y, at.z, count, spread, spread * 0.4, spread, speed);
    }

    protected void sound(SoundEvent event, float volume, float pitch) { playSound(event, volume, pitch); }

    // ---- entity behaviour -----------------------------------------------------------------------------------------

    @Override
    protected void registerGoals() {
        if (!floatsFreely()) goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new AttackGoal());
        addMovementGoals();
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 12));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        addTargetGoals();
    }

    protected void addTargetGoals() {
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, true));
        targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, true));
    }

    protected void addMovementGoals() {
        goalSelector.addGoal(2, new ChaseGoal());
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.7));
    }

    protected boolean floatsFreely() { return false; }

    /** Weightless movement for swimmers and fliers, called from travel. */
    protected void glide(Vec3 input, double drag) {
        moveRelative(0.01F, input);
        move(MoverType.SELF, getDeltaMovement());
        setDeltaMovement(getDeltaMovement().scale(drag));
    }

    // ---- holding a victim -------------------------------------------------------------------------------------------

    /** Sneaking does not free a held victim (see MutantExtra), hurting the mutant by {@code strength} does. */
    protected boolean grab(LivingEntity prey, float strength) {
        if (!prey.startRiding(this, true)) return false;
        grip = strength;
        return true;
    }

    public boolean isHolding() { return grip > 0; }

    /** The held victim, or null once it died or the mutant was hurt enough to let go. */
    @Nullable
    protected LivingEntity held() { return isHolding() && getFirstPassenger() instanceof LivingEntity prey && prey.isAlive() ? prey : null; }

    /** Lets go and puts the victim at {@code out} if there is room. */
    protected void release(Vec3 out, Vec3 dir, double strength, double lift) {
        grip = 0;
        if (!(getFirstPassenger() instanceof LivingEntity prey)) return;
        prey.stopRiding();
        if (level().noCollision(prey, prey.getDimensions(prey.getPose()).makeBoundingBox(out))) prey.teleportTo(out.x, out.y, out.z);
        push(prey, dir, strength, lift);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        float before = getHealth();
        if (!super.hurt(source, attack() != NONE && (exposed >> attack() & 1) == 1 ? amount * 1.75F : amount)) return false;
        grip = Math.max(0, grip - Math.max(0, before - getHealth()));
        return true;
    }

    @Override
    public boolean shouldRiderSit() { return false; }

    @Override
    public boolean canRiderInteract() { return true; }

    @Override
    @Nullable
    public LivingEntity getControllingPassenger() { return null; }

    /** Grown inside a wall or under a low ceiling: to the nearest spot with enough room, over the edge if there is no other. */
    private void squeezeOut() {
        for (int i = 0; i < 600; i++) {
            int far = 1 + i / 75;
            BlockPos at = blockPosition().offset(random.nextInt(far * 2 + 1) - far, random.nextInt(far + 2) - far / 2, random.nextInt(far * 2 + 1) - far);
            if (i < 450 && !level().getBlockState(at.below()).isFaceSturdy(level(), at.below(), Direction.UP) || !level().noCollision(this, getType().getAABB(at.getX() + 0.5, at.getY(), at.getZ() + 0.5))) continue;
            teleportTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
            return;
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide && tickCount % 20 == 1 && isAlive() && !isPassenger() && isInWall()) squeezeOut();
        if (level().isClientSide || !isAlive()) return;
        for (int i = 0; i < cooldowns.length; i++) if (cooldowns[i] > 0) cooldowns[i]--;
        if (gap > 0) gap--;
        if (horizontalCollision && getTarget() != null && ForgeEventFactory.getMobGriefingEvent(level(), this)) {
            for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(getBoundingBox().minX - .3, getY(), getBoundingBox().minZ - .3),
                    BlockPos.containing(getBoundingBox().maxX + .3, getBoundingBox().maxY, getBoundingBox().maxZ + .3))) {
                if (level().getBlockState(pos).getBlock() instanceof LeavesBlock) level().destroyBlock(pos, true, this);
            }
        }
    }

    @Override
    public AABB getBoundingBoxForCulling() { return getBoundingBox().inflate(2); } // tails and tentacles reach far out of the hitbox

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) { return false; }

    @Override
    protected void tickDeath() {
        deathAnim.startIfStopped(tickCount);
        if (++deathTime >= DEATH_TICKS && !level().isClientSide && !isRemoved()) {
            level().broadcastEntityEvent(this, (byte) 60);
            remove(RemovalReason.KILLED);
        }
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (!level().isClientSide) begin(NONE);
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() { return voice[0]; }

    @Override
    @Nullable
    protected SoundEvent getHurtSound(DamageSource source) { return voice[1]; }

    @Override
    @Nullable
    protected SoundEvent getDeathSound() { return voice[2]; }

    @Override
    public float getVoicePitch() { return 0.55F + random.nextFloat() * 0.1F; }

    @Override
    protected float getSoundVolume() { return 1.6F; }

    @Override
    protected void playStepSound(BlockPos pos, net.minecraft.world.level.block.state.BlockState state) { playSound(SoundEvents.RAVAGER_STEP, 0.35F, 1.1F); }

    private class AttackGoal extends Goal {
        AttackGoal() { setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP)); }

        @Override
        public boolean canUse() {
            if (queued != NONE) return true;
            LivingEntity target = getTarget();
            if (gap > 0 || target == null || !target.isAlive()) return false;
            double distance = gapTo(target);
            boolean sees = getSensing().hasLineOfSight(target);
            List<Integer> usable = new ArrayList<>();
            for (int i = 0; i < attacks.length; i++) {
                Attack a = attacks[i];
                if (cooldowns[i] == 0 && distance >= a.min && distance <= a.max && (sees || a.max < 4) && canStart(i, target)) usable.add(i);
            }
            if (usable.isEmpty()) return false;
            queued = choose(usable);
            return true;
        }

        @Override
        public boolean canContinueToUse() { return queued != NONE || attack() != NONE && attackTick < attacks[attack()].duration; }

        @Override
        public void start() { swap(); }

        private void swap() {
            begin(queued);
            queued = NONE;
        }

        @Override
        public boolean requiresUpdateEveryTick() { return true; }

        @Override
        public void tick() {
            if (queued != NONE) swap();
            LivingEntity target = getTarget();
            tickAttack(attack(), attackTick, target != null && target.isAlive() ? target : null);
            if (attackTick != Integer.MAX_VALUE) attackTick++;
        }

        @Override
        public void stop() {
            begin(NONE);
            gap = 8;
        }
    }

    protected class ChaseGoal extends MeleeAttackGoal {
        ChaseGoal() { super(MutantMob.this, 1.0, true); }

        @Override
        public void tick() {
            super.tick();
            LivingEntity target = getTarget();
            if (target != null && gapTo(target) < preferredGap() && getSensing().hasLineOfSight(target)) getNavigation().stop();
        }

        @Override
        protected void checkAndPerformAttack(LivingEntity target, double distance) {}
    }

    /** Natural spawns: monster rules, a rarity roll, and never two mutants of this mod close together. */
    public static boolean checkSpawn(net.minecraft.world.level.ServerLevelAccessor level, BlockPos pos, net.minecraft.util.RandomSource random, int rarity) {
        return random.nextInt(rarity) == 0 && level.getEntitiesOfClass(MutantMob.class, new AABB(pos).inflate(64)).isEmpty() && MutantExtra.spawningEnabled();
    }
}
