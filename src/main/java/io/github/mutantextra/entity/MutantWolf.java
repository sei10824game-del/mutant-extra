package io.github.mutantextra.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/** Alpha of the pack. Beat it down to its last strength and offer it bones, and it follows you like any wolf would. */
public class MutantWolf extends MutantAnimal implements OwnableEntity {
    public static final int BITE = 0, LUNGE = 1, MAUL = 2, DASH = 3, HOWL = 4;
    private static final float BREAK_FREE_DAMAGE = 18, TAMEABLE_BELOW = 0.4F;
    private static final EntityDataAccessor<Optional<UUID>> OWNER = SynchedEntityData.defineId(MutantWolf.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Boolean> SITTING = SynchedEntityData.defineId(MutantWolf.class, EntityDataSerializers.BOOLEAN);

    private final Set<LivingEntity> rammed = new HashSet<>();
    private Vec3 dashDir = Vec3.ZERO;

    public MutantWolf(EntityType<? extends MutantWolf> type, Level level) {
        super(type, level, Wolf.class, new Attack(14, 6, 0, 2.4), new Attack(44, 90, 4, 15), new Attack(64, 200, 0, 2.4), new Attack(34, 110, 3, 14), new Attack(44, 700, 0, 26));
    }

    public static AttributeSupplier.Builder attributes() { return stats(140, 9, 0.38, 4); }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(OWNER, Optional.empty());
        entityData.define(SITTING, false);
    }

    @Override
    protected boolean canStart(int id, LivingEntity target) {
        return switch (id) {
            case LUNGE, DASH -> onGround();
            case MAUL -> !target.isPassenger() && target.getBbWidth() < 1.5F && target.getBbHeight() < 2.8F;
            case HOWL -> getHealth() < getMaxHealth() * 0.7F;
            default -> true;
        };
    }

    @Override
    protected int choose(List<Integer> usable) { return usable.contains(HOWL) ? HOWL : super.choose(usable); }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case BITE -> {
                if (tick < 5) face(target, 30);
                if (tick == 5) {
                    sound(SoundEvents.PHANTOM_BITE, 1.4F, 0.8F);
                    strike(ahead(2, 1.1), 1.9, 1, 0.5, 0.15);
                }
            }
            case LUNGE -> {
                if (tick < 9) face(target, 30);
                if (tick == 2) sound(SoundEvents.WOLF_GROWL, 3, 0.6F);
                if (tick == 9) {
                    Vec3 d = target == null ? forward().scale(6) : target.position().subtract(position());
                    Vec3 flat = new Vec3(d.x, 0, d.z);
                    setDeltaMovement(flat.normalize().scale(Math.min(1.8, flat.length() / 7)).add(0, 0.5 + Mth.clamp(d.y * 0.09, 0, 0.5), 0));
                    hasImpulse = true;
                }
                if (tick > 11 && (onGround() || isInWater() || target != null && gapTo(target) < 0.6)) {
                    if (strike(ahead(1.2, 0.9), 2.4, 1.3F, 0.4, 0.2, e -> e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 3), this)) > 0) sound(SoundEvents.PHANTOM_BITE, 1.6F, 0.6F); // pinned for a moment
                    sound(SoundEvents.PLAYER_BIG_FALL, 1.5F, 0.7F);
                    endAttack();
                }
            }
            case MAUL -> {
                if (tick < 8) face(target, 30);
                if (tick == 8) {
                    if (target != null && gapTo(target) < 2.6 && grab(target, BREAK_FREE_DAMAGE)) sound(SoundEvents.PHANTOM_BITE, 2, 0.5F);
                    else endAttack();
                } else if (tick > 8) {
                    LivingEntity prey = held();
                    if (prey == null || tick >= 52) {
                        release(ahead(1.8, 1), forward().yRot(random.nextBoolean() ? 1 : -1), 1.3, 0.6);
                        endAttack();
                    } else if (tick % 8 == 0 && hit(prey, 0.45F)) {
                        sound(SoundEvents.WOLF_GROWL, 2, 0.8F);
                        particles(ParticleTypes.DAMAGE_INDICATOR, prey.position().add(0, prey.getBbHeight() / 2, 0), 4, 0.3, 0.1);
                    }
                }
            }
            case DASH -> {
                if (tick < 7) {
                    face(target, 40);
                    if (tick == 1) sound(SoundEvents.WOLF_GROWL, 2.5F, 0.9F);
                    dashDir = forward();
                    rammed.clear();
                } else if (tick < 24) {
                    ram(dashDir, 0.95, rammed, 0.9F, 0.35, SoundEvents.PLAYER_ATTACK_SWEEP);
                    if (tick % 3 == 0) particles(ParticleTypes.SWEEP_ATTACK, ahead(1.5, 0.9), 1, 0.3, 0);
                }
            }
            case HOWL -> {
                if (tick == 10) sound(SoundEvents.WOLF_HOWL, 5, 0.6F);
                if (tick != 22) return;
                Player owner = getOwner() instanceof Player p ? p : null;
                callPack(this, owner, 3);
                for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(16), e -> e == this || e instanceof Wolf && e.isAlive() && isAlliedTo(e))) {
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 300, 1), this);
                    e.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 300), this);
                }
            }
            default -> {}
        }
    }

    /** Wolves that come running for a minute, on the side of {@code owner} if there is one. */
    public static void callPack(LivingEntity caller, @Nullable Player owner, int count) {
        LivingEntity foe = caller instanceof MutantMob mutant ? mutant.getTarget() : caller.getLastHurtMob() != null ? caller.getLastHurtMob() : caller.getLastHurtByMob();
        for (int i = 0; i < count; i++) {
            Wolf wolf = EntityType.WOLF.create(caller.level());
            if (wolf == null) return;
            if (owner != null) wolf.tame(owner);
            Brood.release(caller, wolf, foe, 1.8, 0.2);
        }
    }

    // ---- taming
    @Nullable
    @Override
    public UUID getOwnerUUID() { return entityData.get(OWNER).orElse(null); }

    public boolean isTame() { return entityData.get(OWNER).isPresent(); }

    public boolean isSitting() { return entityData.get(SITTING); }

    public void tame(Player player) {
        entityData.set(OWNER, Optional.of(player.getUUID()));
        if (isHolding()) release(ahead(1.8, 0.5), forward(), 0.2, 0);
        endAttack();
        setTarget(null);
        setLastHurtByMob(null);
        getNavigation().stop();
        for (Wolf wolf : level().getEntitiesOfClass(Wolf.class, getBoundingBox().inflate(32), Brood::isYoung)) { // the pack it called changes sides with it
            wolf.tame(player);
            wolf.setTarget(null);
        }
    }

    /** Exhausted enough to listen. */
    public boolean isBeaten() { return !isTame() && getHealth() <= getMaxHealth() * TAMEABLE_BELOW; }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean meat = stack.isEdible() && stack.getFoodProperties(this) != null && stack.getFoodProperties(this).isMeat(), mine = player.getUUID().equals(getOwnerUUID());
        if (!(isBeaten() && stack.is(Items.BONE)) && !mine) return super.mobInteract(player, hand);
        if (level().isClientSide) return InteractionResult.SUCCESS;
        if (!mine) {
            if (!player.getAbilities().instabuild) stack.shrink(1);
            boolean yes = random.nextInt(3) == 0;
            if (yes) {
                tame(player);
                heal(40);
            }
            particles(yes ? ParticleTypes.HEART : ParticleTypes.SMOKE, position().add(0, 2.2, 0), 8, 0.6, 0.02);
            sound(yes ? SoundEvents.WOLF_WHINE : SoundEvents.WOLF_GROWL, 1.5F, 0.7F);
        } else if (meat && getHealth() < getMaxHealth()) {
            heal(stack.getFoodProperties(this).getNutrition() * 2);
            if (!player.getAbilities().instabuild) stack.shrink(1);
            particles(ParticleTypes.HEART, position().add(0, 2.2, 0), 3, 0.5, 0.02);
            sound(SoundEvents.GENERIC_EAT, 1, 0.7F);
        } else {
            entityData.set(SITTING, !isSitting());
            getNavigation().stop();
            setTarget(null);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    protected void addTargetGoals() {
        super.addTargetGoals();
        targetSelector.addGoal(1, new OwnersFightGoal());
    }

    @Override
    protected void addMovementGoals() {
        goalSelector.addGoal(1, new SitGoal()); // before everything but attacks already running
        super.addMovementGoals();
        goalSelector.addGoal(4, new FollowGoal());
    }

    @Override
    public boolean canAttack(LivingEntity e) { return !isAlliedTo(e) && super.canAttack(e); }

    @Override
    public boolean isAlliedTo(Entity e) {
        if (!isTame()) return super.isAlliedTo(e);
        LivingEntity owner = getOwner();
        return e.getUUID().equals(getOwnerUUID()) || e instanceof OwnableEntity pet && getOwnerUUID().equals(pet.getOwnerUUID()) || (owner == null ? super.isAlliedTo(e) : owner.isAlliedTo(e));
    }

    @Override
    public boolean canStrike(Entity e) { return super.canStrike(e) && !(isTame() && e instanceof Player victim && getOwner() instanceof Player owner && !owner.canHarmPlayer(victim)); }

    @Override
    public void die(DamageSource source) {
        if (!level().isClientSide && isHolding()) release(ahead(1.8, 0.5), forward(), 0.3, 0.1);
        Component message = getCombatTracker().getDeathMessage();
        super.die(source);
        if (dead && level().getGameRules().getBoolean(GameRules.RULE_SHOWDEATHMESSAGES) && !level().isClientSide && getOwner() instanceof ServerPlayer owner) owner.sendSystemMessage(message);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (isTame()) tag.putUUID("Owner", getOwnerUUID());
        tag.putBoolean("Sitting", isSitting());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("Owner")) entityData.set(OWNER, Optional.of(tag.getUUID("Owner")));
        entityData.set(SITTING, tag.getBoolean("Sitting"));
    }

    @Override
    protected boolean isHarmless() { return isTame() || super.isHarmless(); }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!super.hurt(source, amount)) return false;
        if (!level().isClientSide && source.getEntity() != null) entityData.set(SITTING, false);
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;
        if (!isHolding() && isVehicle()) ejectPassengers();
        if (isBeaten() && isAlive() && tickCount % 12 == 0) particles(ParticleTypes.SPLASH, position().add(0, 2.4, 0), 6, 0.4, 0); // the moment for bones
    }

    /** A dog that was turned into this keeps its owner: the potions of both other mods put the mutant exactly where the dog still stands. */
    @Override
    public void onAddedToWorld() {
        super.onAddedToWorld();
        if (level().isClientSide || isTame() || tickCount > 0) return;
        for (Wolf dog : level().getEntitiesOfClass(Wolf.class, getBoundingBox(), w -> w.isTame() && w.getOwnerUUID() != null && w.distanceToSqr(this) < 0.01)) entityData.set(OWNER, Optional.of(dog.getOwnerUUID()));
    }

    // ---- the victim hangs from its jaws
    @Override
    protected void positionRider(Entity rider, Entity.MoveFunction move) {
        if (!hasPassenger(rider)) return;
        Vec3 jaws = Vec3.directionFromRotation(0, yBodyRot + Mth.sin(tickCount * 0.8F) * 22).scale(1.9);
        move.accept(rider, getX() + jaws.x, getY() + 1.3 - rider.getBbHeight() * 0.6, getZ() + jaws.z);
    }

    private class SitGoal extends Goal {
        SitGoal() { setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP)); }

        @Override
        public boolean canUse() { return isSitting() && !isInWater() && onGround(); }

        @Override
        public void start() { getNavigation().stop(); }
    }

    private class OwnersFightGoal extends Goal {
        private int seenHurt, seenHit;

        OwnersFightGoal() { setFlags(EnumSet.of(Flag.TARGET)); }

        @Override
        public boolean canUse() {
            LivingEntity owner = getOwner();
            if (isSitting() || owner == null) return false;
            return owner.getLastHurtByMobTimestamp() != seenHurt && fits(owner.getLastHurtByMob()) || owner.getLastHurtMobTimestamp() != seenHit && fits(owner.getLastHurtMob());
        }

        private boolean fits(@Nullable LivingEntity e) { return e != null && e.isAlive() && !(e instanceof Creeper) && canAttack(e); }

        @Override
        public void start() {
            LivingEntity owner = getOwner();
            if (owner == null) return;
            setTarget(owner.getLastHurtByMobTimestamp() != seenHurt && fits(owner.getLastHurtByMob()) ? owner.getLastHurtByMob() : owner.getLastHurtMob());
            seenHurt = owner.getLastHurtByMobTimestamp();
            seenHit = owner.getLastHurtMobTimestamp();
        }

        @Override
        public boolean canContinueToUse() { return false; }
    }

    private class FollowGoal extends Goal {
        private int wait;

        FollowGoal() { setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }

        @Override
        public boolean canUse() { return strayed(100); }

        @Override
        public boolean canContinueToUse() { return strayed(25); }

        private boolean strayed(double distanceSqr) {
            LivingEntity owner = getOwner();
            return owner != null && !isSitting() && getTarget() == null && !owner.isSpectator() && distanceToSqr(owner) > distanceSqr;
        }

        @Override
        public void tick() {
            LivingEntity owner = getOwner();
            if (owner == null) return;
            getLookControl().setLookAt(owner, 10, getMaxHeadXRot());
            if (--wait > 0) return;
            wait = adjustedTickDelay(10);
            if (distanceToSqr(owner) < 400) {
                getNavigation().moveTo(owner, 1.1);
                return;
            }
            for (int i = 0; i < 10; i++) {
                BlockPos at = owner.blockPosition().offset(random.nextInt(9) - 4, random.nextInt(3) - 1, random.nextInt(9) - 4);
                if (!level().getBlockState(at.below()).isFaceSturdy(level(), at.below(), net.minecraft.core.Direction.UP) || !level().getFluidState(at).isEmpty() || !level().noCollision(MutantWolf.this, getType().getDimensions().makeBoundingBox(Vec3.atBottomCenterOf(at)))) continue;
                moveTo(at, getYRot(), getXRot());
                getNavigation().stop();
                return;
            }
        }

        @Override
        public void stop() { getNavigation().stop(); }
    }

    @Override
    public boolean glows() { return !isTame(); } // neither do friendly eyes

    @Override
    protected SoundEvent getAmbientSound() { return getTarget() != null ? SoundEvents.WOLF_GROWL : isBeaten() ? SoundEvents.WOLF_WHINE : SoundEvents.WOLF_AMBIENT; }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.WOLF_HURT; }

    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.WOLF_DEATH; }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) { playSound(SoundEvents.WOLF_STEP, 0.5F, 0.6F); }
}
