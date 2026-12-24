package io.github.mutantextra.entity;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.entity.monster.piglin.PiglinBrute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Gold-mad warlord. Bait its charge into a wall, or throw gold at it, to open it up for damage. */
public class MutantPiglin extends MutantMob {
    public static final int CLEAVE = 0, SLAM = 1, CHARGE = 2, THROW = 3, WARCRY = 4, ADMIRE = 5, STUN = 6;
    private static final EntityDataAccessor<Boolean> UNARMED = SynchedEntityData.defineId(MutantPiglin.class, EntityDataSerializers.BOOLEAN);

    private final Set<Entity> gored = new HashSet<>();
    private Vec3 chargeDir = Vec3.ZERO;
    private int rearmTimer;

    public MutantPiglin(EntityType<? extends MutantPiglin> type, Level level) {
        super(type, level, new Attack(26, 10, 0, 3.2), new Attack(32, 70, 0, 4), new Attack(54, 140, 6, 20), new Attack(36, 130, 5, 20), new Attack(44, 700, 0, 30),
                new Attack(90, 400, 0, 40), new Attack(50, 0, 0, -1));
    }

    public static AttributeSupplier.Builder attributes() { return stats(170, 12, 0.29, 8); }

    @Override
    protected boolean canStart(int id, LivingEntity target) {
        return switch (id) {
            case SLAM, THROW -> !isUnarmed();
            case CHARGE -> onGround() && Math.abs(target.getY() - getY()) < 3;
            case WARCRY -> getHealth() < getMaxHealth() * 0.75F;
            case ADMIRE -> nearbyGold() != null;
            default -> true;
        };
    }

    @Override
    protected int choose(List<Integer> usable) { return usable.contains(ADMIRE) ? ADMIRE : usable.contains(WARCRY) ? WARCRY : super.choose(usable); }

    @Nullable
    private ItemEntity nearbyGold() {
        List<ItemEntity> gold = level().getEntitiesOfClass(ItemEntity.class, getBoundingBox().inflate(7), i -> i.getItem().is(ItemTags.PIGLIN_LOVED));
        return gold.isEmpty() ? null : gold.get(0);
    }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case CLEAVE -> {
                if (tick < 17) face(target, 15);
                if (tick == 9 || tick == 18) {
                    sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2, 0.6F);
                    strike(ahead(2.6, 1.3), 2.6, isUnarmed() ? 0.6F : 0.9F, 0.7, 0.2);
                    if (!isUnarmed()) particles(ParticleTypes.SWEEP_ATTACK, ahead(3, 1.4), 2, 0.4, 0);
                }
            }
            case SLAM -> {
                if (tick < 14) face(target, 20);
                if (tick == 16) {
                    Vec3 at = ahead(3.2, 0.3);
                    strike(at, 2.8, 1.6F, 0.5, 0.45);
                    particles(new BlockParticleOption(ParticleTypes.BLOCK, getBlockStateOn()), at, 80, 1.3, 0.25);
                    sound(SoundEvents.ANVIL_LAND, 1.2F, 0.6F);
                    sound(SoundEvents.GENERIC_EXPLODE, 0.7F, 1.1F);
                }
            }
            case CHARGE -> {
                if (tick < 13) {
                    face(target, 30);
                    if (tick % 5 == 0) particles(new BlockParticleOption(ParticleTypes.BLOCK, getBlockStateOn()), position(), 14, 0.6, 0.15);
                    if (tick == 2) sound(SoundEvents.HOGLIN_ANGRY, 2.5F, 0.6F);
                    chargeDir = forward();
                    gored.clear();
                } else if (tick < 50) {
                    setDeltaMovement(chargeDir.x * 0.62, getDeltaMovement().y, chargeDir.z * 0.62);
                    hasImpulse = true;
                    if (tick % 4 == 0) sound(SoundEvents.RAVAGER_STEP, 1.5F, 0.8F);
                    for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(0.7, 0, 0.7), this::canStrike)) {
                        if (gored.add(e) && hit(e, 1.2F)) {
                            push(e, chargeDir, 0.7, 0.95);
                            sound(SoundEvents.HOGLIN_ATTACK, 2, 0.6F);
                        }
                    }
                    if (horizontalCollision && tick > 16) {
                        sound(SoundEvents.ANVIL_LAND, 1.5F, 0.4F);
                        particles(ParticleTypes.CRIT, position().add(0, 2.6, 0), 30, 0.6, 0.3);
                        queueAttack(STUN);
                    }
                }
            }
            case THROW -> {
                if (tick < 13) face(target, 25);
                if (tick == 13) {
                    ThrownCleaver cleaver = new ThrownCleaver(level(), this, (float) getAttributeValue(Attributes.ATTACK_DAMAGE));
                    Vec3 from = ahead(1.2, 1.9);
                    cleaver.setPos(from.x, from.y, from.z);
                    Vec3 to = target == null ? forward() : target.position().add(0, target.getBbHeight() * 0.5, 0).subtract(from).normalize();
                    cleaver.setDeltaMovement(to.scale(1.15));
                    level().addFreshEntity(cleaver);
                    entityData.set(UNARMED, true);
                    rearmTimer = 100;
                    sound(SoundEvents.TRIDENT_THROW, 2, 0.5F);
                }
            }
            case WARCRY -> {
                if (tick == 10) sound(SoundEvents.RAID_HORN.get(), 6, 0.8F);
                if (tick == 12) sound(SoundEvents.PIGLIN_BRUTE_ANGRY, 3, 0.4F);
                if (tick == 16 && level() instanceof ServerLevel server) rally(server, target);
            }
            case ADMIRE -> {
                ItemEntity gold = tick == 2 ? nearbyGold() : null;
                if (gold != null) {
                    ItemStack one = gold.getItem().copyWithCount(1);
                    gold.getItem().shrink(1);
                    if (gold.getItem().isEmpty()) gold.discard();
                    particles(new ItemParticleOption(ParticleTypes.ITEM, one), position().add(0, 2.2, 0), 20, 0.4, 0.1);
                    sound(SoundEvents.PIGLIN_ADMIRING_ITEM, 2.5F, 0.6F);
                }
                if (tick % 12 == 0) particles(ParticleTypes.HAPPY_VILLAGER, position().add(0, 2.6, 0), 4, 0.5, 0);
            }
            case STUN -> {
                if (tick % 8 == 0) particles(ParticleTypes.CRIT, position().add(0, 3.1, 0), 8, 0.5, 0.05);
            }
            default -> {}
        }
    }

    /** Emboldens every piglin nearby; if it stands alone, two brutes answer instead. */
    private void rally(ServerLevel server, @Nullable LivingEntity target) {
        List<AbstractPiglin> kin = server.getEntitiesOfClass(AbstractPiglin.class, getBoundingBox().inflate(24));
        for (int i = 0; kin.size() < 2 && i < 2; i++) {
            PiglinBrute brute = EntityType.PIGLIN_BRUTE.create(server);
            if (brute == null) break;
            Vec3 at = position().add(forward().yRot(i == 0 ? 1.4F : -1.4F).scale(2.4));
            if (!server.noCollision(brute.getType().getAABB(at.x, at.y, at.z))) at = position();
            brute.moveTo(at.x, at.y, at.z, getYRot(), 0);
            brute.finalizeSpawn(server, server.getCurrentDifficultyAt(blockPosition()), MobSpawnType.MOB_SUMMONED, null, null);
            brute.setImmuneToZombification(true);
            server.addFreshEntity(brute);
            particles(ParticleTypes.FLAME, at.add(0, 1, 0), 30, 0.5, 0.05);
            kin.add(brute);
        }
        for (AbstractPiglin p : kin) {
            p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 300));
            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 300));
            if (target != null) p.getBrain().setMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.ANGRY_AT, target.getUUID());
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) { return super.hurt(source, attack() == ADMIRE || attack() == STUN ? amount * 1.5F : amount); }

    /** The overhead slam goes straight through a raised shield. */
    @Override
    protected boolean hit(LivingEntity e, float power) {
        if (attack() == SLAM && e instanceof Player p && p.isBlocking()) p.disableShield(true);
        return super.hit(e, power);
    }

    public boolean isUnarmed() { return entityData.get(UNARMED); }

    void catchCleaver() {
        entityData.set(UNARMED, false);
        sound(SoundEvents.ARMOR_EQUIP_GOLD, 2, 0.6F);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide && isUnarmed() && --rearmTimer <= 0) catchCleaver(); // the blade got lost, grab a spare
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(UNARMED, false);
    }

    @Override
    public boolean isAlliedTo(Entity e) { return e instanceof AbstractPiglin || e instanceof MutantPiglin || super.isAlliedTo(e); }

    @Override
    protected SoundEvent getAmbientSound() { return SoundEvents.PIGLIN_BRUTE_AMBIENT; }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.PIGLIN_BRUTE_HURT; }

    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.PIGLIN_BRUTE_DEATH; }
}
