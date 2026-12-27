package io.github.mutantextra.entity;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Zoglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;

/** Nothing left but teeth and temper: goes for everything that lives, and walls stop it better than shields do. */
public class MutantZoglin extends MutantMob {
    public static final int GORE = 0, RAMPAGE = 1, ROT = 2, THRASH = 3, STUNNED = 4;
    private static final int RUSH = 28;

    private final Set<LivingEntity> rammed = new HashSet<>();

    public MutantZoglin(EntityType<? extends MutantZoglin> type, Level level) {
        super(type, level, new Attack(28, 14, 0, 3), new Attack(RUSH * 3 + 6, 180, 4, 20), new Attack(48, 170, 0, 6), new Attack(36, 60, 0, 3), new Attack(66, 0, 0, -1));
    }

    public static AttributeSupplier.Builder attributes() { return stats(190, 12, 0.3, 4); }

    private static boolean isFood(Entity e) { return e instanceof LivingEntity && !(e instanceof Zoglin || e instanceof MutantZoglin || e instanceof Creeper || e instanceof Ghast || e instanceof MutantGhast || e instanceof ArmorStand); }

    @Override
    protected void addTargetGoals() {
        super.addTargetGoals();
        targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 5, true, false, MutantZoglin::isFood));
    }

    @Override
    public boolean canStrike(Entity e) { return super.canStrike(e) || isFood(e) && e != this && e.isAlive() && !(e instanceof Player) && !isAlliedTo(e); }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case GORE -> {
                if (tick < 10) face(target, 20);
                if (tick == 4) sound(SoundEvents.ZOGLIN_ANGRY, 2, 0.6F);
                if (tick != 11) return;
                Vec3 at = ahead(3, 1.1);
                for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, AABB.ofSize(at, 5, 3.4, 5), this::canStrike)) {
                    hit(e, 1);
                    push(e, forward(), 0.5, 1); // a shield stops the tusks, but not what is behind them
                }
                sound(SoundEvents.ZOGLIN_ATTACK, 2, 0.6F);
            }
            case RAMPAGE -> rampage(tick, target);
            case ROT -> {
                if (tick < 40) face(target, tick < 14 ? 20 : 3);
                if (tick == 6) sound(SoundEvents.ZOGLIN_AMBIENT, 3, 0.4F);
                if (tick < 14 || tick > 38) return;
                Vec3 from = ahead(2.6, 1.4);
                if (level() instanceof ServerLevel server) for (int i = 0; i < 6; i++) {
                    Vec3 d = forward().yRot((random.nextFloat() - 0.5F) * 0.9F).scale(0.35 + random.nextDouble() * 0.3);
                    server.sendParticles(ParticleTypes.SNEEZE, from.x, from.y, from.z, 0, d.x, (random.nextDouble() - 0.6) * 0.15, d.z, 1);
                }
                if (tick % 5 == 0) {
                    sound(SoundEvents.HUSK_AMBIENT, 1.5F, 0.4F);
                    for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(6.5, 1, 6.5), this::canStrike)) {
                        if (e.position().subtract(position()).multiply(1, 0, 1).normalize().dot(forward()) < 0.75 || !hasLineOfSight(e) || !hit(e, 0.25F)) continue;
                        e.addEffect(new MobEffectInstance(MobEffects.WITHER, 100), this);
                        e.addEffect(new MobEffectInstance(MobEffects.HUNGER, 200, 1), this);
                    }
                }
            }
            case THRASH -> {
                if (tick < 28) face(target, 10);
                if (tick % 6 != 2 || tick < 8 || tick > 26) return;
                strike(ahead(2.8, 1), 2.4, 0.5F, 0.35, 0.1);
                sound(SoundEvents.ZOGLIN_ATTACK, 1.5F, 0.8F);
            }
            case STUNNED -> {
                if (tick == 1) sound(SoundEvents.ZOGLIN_HURT, 3, 0.5F);
                if (tick % 5 == 0 && tick < 58) particles(ParticleTypes.CRIT, ahead(2, 2.4), 6, 0.5, 0.1);
            }
            default -> {}
        }
    }

    /** Three charges in a row, with a moment to turn around before each. */
    private void rampage(int tick, @Nullable LivingEntity target) {
        int part = tick % RUSH;
        if (tick >= RUSH * 3) return;
        if (part < 8) {
            face(target, 30);
            if (part == 1) sound(SoundEvents.ZOGLIN_ANGRY, 3, 0.7F);
            if (part % 3 == 0) particles(new BlockParticleOption(ParticleTypes.BLOCK, getBlockStateOn()), position(), 12, 0.7, 0.15);
            rammed.clear();
            return;
        }
        ram(forward(), 0.85, rammed, 0.9F, 0.8, SoundEvents.ZOGLIN_ATTACK);
        if (part % 4 == 0) sound(SoundEvents.ZOGLIN_STEP, 2.5F, 0.6F);
        if (part > 11 && horizontalCollision) {
            sound(SoundEvents.ANVIL_LAND, 1.5F, 0.4F);
            queueAttack(STUNNED);
        }
    }

    /** Eats what it kills. */
    @Override
    public void awardKillScore(Entity victim, int score, DamageSource source) { // also of those that rot away later
        super.awardKillScore(victim, score, source);
        heal(12);
        particles(ParticleTypes.HEART, position().add(0, 2.6, 0), 4, 0.6, 0);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) { return super.hurt(source, attack() == STUNNED ? amount * 1.75F : amount); }

    @Override
    public MobType getMobType() { return MobType.UNDEAD; }

    @Override
    public boolean fireImmune() { return true; }

    @Override
    protected SoundEvent getAmbientSound() { return isAggressive() ? SoundEvents.ZOGLIN_ANGRY : SoundEvents.ZOGLIN_AMBIENT; }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.ZOGLIN_HURT; }

    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.ZOGLIN_DEATH; }
}
