package io.github.mutantextra.entity;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.monster.CaveSpider;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.WebBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Wall-climbing ambusher: pounces, traps you in webs, reels you back in and calls a brood when wounded. */
public class MutantSpider extends MutantMob {
    public static final int BITE = 0, POUNCE = 1, WEB = 2, REEL = 3, BROOD = 4;
    private static final EntityDataAccessor<Boolean> CLIMBING = SynchedEntityData.defineId(MutantSpider.class, EntityDataSerializers.BOOLEAN);

    public MutantSpider(EntityType<? extends MutantSpider> type, Level level) {
        super(type, level, new Attack(14, 6, 0, 2.6), new Attack(46, 80, 3.5, 14), new Attack(26, 90, 4, 24), new Attack(26, 110, 7, 26), new Attack(38, 600, 0, 24));
    }

    public static AttributeSupplier.Builder attributes() { return stats(130, 9, 0.33, 4); }

    @Override
    protected boolean canStart(int id, LivingEntity target) {
        return switch (id) {
            case BROOD -> getHealth() < getMaxHealth() / 2;
            case POUNCE -> onGround();
            default -> true;
        };
    }

    @Override
    protected int choose(java.util.List<Integer> usable) { return usable.contains(BROOD) ? BROOD : super.choose(usable); }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case BITE -> {
                if (tick < 6) face(target, 30);
                if (tick == 5) {
                    sound(SoundEvents.PHANTOM_BITE, 1.4F, 0.6F);
                    strike(ahead(2.4, 0.9), 1.9, 1, 0.5, 0.15, e -> e.addEffect(new MobEffectInstance(MobEffects.POISON, 100), this));
                }
            }
            case POUNCE -> {
                if (tick < 10) face(target, 30);
                if (tick == 1) sound(SoundEvents.SPIDER_AMBIENT, 2, 0.4F);
                if (tick == 10) {
                    Vec3 d = target == null ? forward().scale(6) : target.position().subtract(position());
                    Vec3 flat = new Vec3(d.x, 0, d.z);
                    setDeltaMovement(flat.normalize().scale(Math.min(1.8, flat.length() / 8)).add(0, 0.6 + Math.max(0, Math.min(0.5, d.y * 0.09)), 0));
                    sound(SoundEvents.GOAT_LONG_JUMP, 2, 0.6F);
                }
                if (tick > 13 && (onGround() || isInWater())) {
                    strike(position(), 3.4, 1.2F, 0.9, 0.4);
                    particles(new BlockParticleOption(ParticleTypes.BLOCK, getBlockStateOn()), position(), 50, 1.6, 0.2);
                    sound(SoundEvents.PLAYER_BIG_FALL, 2, 0.6F);
                    endAttack();
                }
            }
            case WEB -> {
                face(target, 30);
                if (tick == 9) for (int i = -1; i <= 1; i++) shootWeb(target, i * 9, false);
            }
            case REEL -> {
                face(target, 30);
                if (tick == 9) shootWeb(target, 0, true);
            }
            case BROOD -> {
                if (tick == 4) sound(SoundEvents.SPIDER_DEATH, 2.5F, 0.4F);
                if (tick == 18 && level() instanceof ServerLevel server) {
                    for (int i = 0; i < 4; i++) {
                        CaveSpider baby = EntityType.CAVE_SPIDER.create(server);
                        if (baby == null) continue;
                        Vec3 at = position().add(new Vec3(1.6, 0.6, 0).yRot(i * 1.57F));
                        baby.moveTo(at.x, at.y, at.z, random.nextFloat() * 360, 0);
                        baby.finalizeSpawn(server, server.getCurrentDifficultyAt(blockPosition()), MobSpawnType.MOB_SUMMONED, null, null);
                        baby.setTarget(target);
                        server.addFreshEntity(baby);
                    }
                    particles(ParticleTypes.ITEM_SLIME, position().add(0, 1.8, 0), 40, 1, 0.2);
                    sound(SoundEvents.TURTLE_EGG_HATCH, 2, 0.6F);
                }
            }
            default -> {}
        }
    }

    private void shootWeb(@Nullable LivingEntity target, float spread, boolean reel) {
        WebShot web = new WebShot(level(), this, reel);
        web.setPos(getX(), getY() + 1.9, getZ());
        Vec3 d = target == null ? forward() : target.getEyePosition().subtract(0, 0.4, 0).subtract(web.position());
        double flat = d.horizontalDistance();
        d = d.yRot(spread * net.minecraft.util.Mth.DEG_TO_RAD);
        web.shoot(d.x, d.y + flat * 0.06, d.z, 1.7F, reel ? 0.5F : 2);
        level().addFreshEntity(web);
        sound(SoundEvents.LLAMA_SPIT, 1.5F, 0.7F);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(CLIMBING, false);
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide) entityData.set(CLIMBING, horizontalCollision && attack() != POUNCE);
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
    public boolean isAlliedTo(Entity e) { return e instanceof Spider || e instanceof MutantSpider || super.isAlliedTo(e); }

    @Override
    public MobType getMobType() { return MobType.ARTHROPOD; }

    @Override
    protected SoundEvent getAmbientSound() { return SoundEvents.SPIDER_AMBIENT; }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.SPIDER_HURT; }

    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.SPIDER_DEATH; }
}
