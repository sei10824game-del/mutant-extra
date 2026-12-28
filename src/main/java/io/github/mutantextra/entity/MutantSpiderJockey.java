package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.WebBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;

/** An archer with four arms on a spider that knows where he wants to go. */
public class MutantSpiderJockey extends MutantJockey {
    public static final int BITE = 0, VOLLEY = 1, AMBUSH = 2, SNARE = 3, SCUTTLE = 4, BACKFLIP = 5;
    private static final EntityDataAccessor<Boolean> CLIMBING = SynchedEntityData.defineId(MutantSpiderJockey.class, EntityDataSerializers.BOOLEAN);
    private final Set<LivingEntity> rammed = new HashSet<>();

    public MutantSpiderJockey(EntityType<? extends MutantSpiderJockey> type, Level level) {
        super(type, level, EntityDimensions.scalable(2.5F, 1.7F), EntityDimensions.scalable(0.95F, 2.7F), new Attack(16, 8, 0, 2.6), new Attack(36, 50, 4, 24), new Attack(70, 150, 4, 18),
                new Attack(46, 130, 5, 24), new Attack(50, 90, 3, 16), new Attack(40, 70, 0, 4.5), new Attack(34, 0, 0, -1), new Attack(60, 0, 0, -1));
    }

    public static AttributeSupplier.Builder attributes() { return stats(240, 9, 0.33, 4); }

    @Override
    protected boolean canStart(int id, LivingEntity target) {
        return switch (id) {
            case BITE -> half() != RIDER;
            case VOLLEY -> half() != MOUNT;
            case AMBUSH -> half() == BOTH && onGround();
            case SNARE -> half() == BOTH;
            case SCUTTLE -> half() == MOUNT;
            default -> half() == RIDER && onGround();
        };
    }

    @Override
    protected double preferredGap() { return half() == RIDER ? 8 : super.preferredGap(); }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case BITE -> {
                if (tick < 6) face(target, 30);
                if (tick != 6) return;
                sound(SoundEvents.PHANTOM_BITE, 1.4F, 0.6F);
                strike(ahead(2.2, 0.9), 1.9, 1, 0.5, 0.15, e -> e.addEffect(new MobEffectInstance(MobEffects.POISON, 100), this));
            }
            case VOLLEY -> {
                face(target, 30);
                if (tick == 10 || tick == 17 || tick == 24) for (int i = -1; i <= 1; i += 2) arrow(target, i * 0.045F, 1.8F);
            }
            case AMBUSH -> { // over the victim, shooting all the way
                if (tick < 10) face(target, 30);
                if (tick == 2) sound(SoundEvents.SPIDER_AMBIENT, 3, 0.4F);
                if (tick == 10) {
                    jumpAt(target == null ? ahead(6, 0) : target.position(), 1.05);
                    sound(SoundEvents.GOAT_LONG_JUMP, 3, 0.6F);
                }
                if (tick > 13 && !onGround() && tick % 3 == 0) arrow(target, (random.nextFloat() - 0.5F) * 0.3F, 1.6F);
                if (tick < 14 || !onGround() && !isInWater()) return;
                strike(position(), 3.3, 1.2F, 0.9, 0.4);
                particles(new BlockParticleOption(ParticleTypes.BLOCK, getBlockStateOn()), position(), 50, 1.6, 0.2);
                sound(SoundEvents.PLAYER_BIG_FALL, 2, 0.6F);
                endAttack();
            }
            case SNARE -> { // caught in the web first, then shot
                face(target, 30);
                if (tick == 8) {
                    WebShot web = new WebShot(level(), this, true);
                    web.setPos(ahead(1.6, 1.4));
                    Vec3 d = (target == null ? ahead(8, 1) : target.getEyePosition().subtract(0, 0.4, 0)).subtract(web.position());
                    web.shoot(d.x, d.y + d.horizontalDistance() * 0.06, d.z, 1.7F, 0.5F);
                    level().addFreshEntity(web);
                    sound(SoundEvents.LLAMA_SPIT, 1.5F, 0.7F);
                }
                if (tick == 24 || tick == 28 || tick == 32) arrow(target, 0, 2.4F);
            }
            case SCUTTLE -> { // in a zigzag, so that nobody knows where it will bite
                if (tick < 9) face(target, 40);
                if (tick == 2) sound(SoundEvents.SPIDER_HURT, 3, 0.4F);
                if (tick == 9) rammed.clear();
                if (tick < 9 || tick > 40) return;
                face(target, 30);
                ram(forward().yRot(tick / 6 % 2 == 0 ? 0.65F : -0.65F), 0.7, rammed, 1.1F, 0.35, SoundEvents.PHANTOM_BITE);
            }
            case BACKFLIP -> {
                if (tick < 7) face(target, 40);
                if (tick == 7) {
                    strike(ahead(1.2, 1.2), 2, 1.1F, 1.2, 0.3);
                    setDeltaMovement(forward().scale(-0.8).add(0, 0.55, 0));
                    hasImpulse = true;
                    sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 2, 0.7F);
                }
                if (tick == 14 || tick == 18 || tick == 22) {
                    face(target, 180);
                    arrow(target, 0, 1.8F);
                }
            }
            default -> {
                if (id == SPLIT && tick == 4) sound(SoundEvents.SKELETON_HURT, 3, 0.5F);
                tickHalves(id, tick, target);
            }
        }
    }

    private void arrow(@Nullable LivingEntity target, float yaw, float speed) {
        shoot(MutantExtra.BONE_ARROW.get(), ahead(0.9, half() == RIDER ? 1.7 : 2.7), target, yaw, speed, 1);
        sound(SoundEvents.SKELETON_SHOOT, 2, 0.8F);
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide) entityData.set(CLIMBING, half() != RIDER && horizontalCollision && attack() != AMBUSH);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(CLIMBING, false);
    }

    @Override
    public boolean onClimbable() { return entityData.get(CLIMBING); }

    @Override
    protected PathNavigation createNavigation(Level level) { return new WallClimberNavigation(this, level); }

    @Override
    public void makeStuckInBlock(BlockState state, Vec3 motion) { if (!(state.getBlock() instanceof WebBlock)) super.makeStuckInBlock(state, motion); }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) { return effect.getEffect() != MobEffects.POISON && super.canBeAffected(effect); }

    @Override
    public boolean isAlliedTo(Entity e) { return e instanceof Spider || e instanceof AbstractSkeleton || e instanceof MutantArachnid || super.isAlliedTo(e); }

    @Override
    public MobType getMobType() { return half() == RIDER ? MobType.UNDEAD : MobType.ARTHROPOD; }

    @Override
    protected SoundEvent getAmbientSound() { return half() == RIDER ? SoundEvents.SKELETON_AMBIENT : SoundEvents.SPIDER_AMBIENT; }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return half() == RIDER ? SoundEvents.SKELETON_HURT : SoundEvents.SPIDER_HURT; }

    @Override
    protected SoundEvent getDeathSound() { return half() == RIDER ? SoundEvents.SKELETON_DEATH : SoundEvents.SPIDER_DEATH; }
}
