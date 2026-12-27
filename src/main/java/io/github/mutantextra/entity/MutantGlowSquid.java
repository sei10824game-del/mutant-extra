package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.GlowSquid;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** The light in the deep that you should not swim towards. Beat it hard enough and it goes out. */
public class MutantGlowSquid extends MutantSwimmer {
    public static final int TENDRILS = 0, FLASH = 1, LURE = 2, ORBS = 3, BLACKOUT = 4;

    private float dimmed;

    public MutantGlowSquid(EntityType<? extends MutantGlowSquid> type, Level level) {
        super(type, level, GlowSquid.class, new Attack(30, 12, 0, 3), new Attack(40, 190, 0, 11), new Attack(74, 200, 4, 14), new Attack(52, 120, 3, 24), new Attack(80, 0, 0, -1));
        exposedIn(BLACKOUT);
        voice(SoundEvents.GLOW_SQUID_AMBIENT, SoundEvents.GLOW_SQUID_HURT, SoundEvents.GLOW_SQUID_DEATH);
    }

    public static AttributeSupplier.Builder attributes() { return stats(150, 9, 0.3, 2); }

    @Override
    public boolean glows() { return attack() != BLACKOUT; }

    @Override
    protected boolean canStart(int id, LivingEntity target) { return id != LURE || hasLineOfSight(target); }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case TENDRILS -> {
                if (tick < 18) face(target, 20);
                if (tick != 9 && tick != 18) return;
                strike(ahead(1.8, 1), 2.6, 0.75F, 0.5, 0.2, e -> e.addEffect(new MobEffectInstance(MobEffects.POISON, 60), this));
                sound(SoundEvents.SLIME_ATTACK, 2, 0.8F);
            }
            case FLASH -> {
                if (tick < 14) face(target, 20);
                if (tick == 2) sound(SoundEvents.BEACON_ACTIVATE, 3, 1.4F);
                if (tick != 15) return;
                Vec3 lamp = position().add(0, 3, 0);
                for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(12), this::canStrike)) {
                    if (gapTo(e) > 12 || !hasLineOfSight(e) || e instanceof Player && e.getLookAngle().dot(lamp.subtract(e.getEyePosition()).normalize()) < 0) continue; // looking away helps
                    hit(e, 0.6F);
                    e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 110), this);
                    e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200), this);
                }
                particles(ParticleTypes.FLASH, lamp, 1, 0, 0);
                particles(ParticleTypes.GLOW, lamp, 120, 2.4, 0.3);
                sound(SoundEvents.FIREWORK_ROCKET_BLAST, 3, 0.6F);
            }
            case LURE -> {
                face(target, 20);
                if (tick % 16 == 2) sound(SoundEvents.AMETHYST_BLOCK_CHIME, 4, 0.5F);
                if (tick < 12 || tick > 62 || target == null || gapTo(target) > 16 || !hasLineOfSight(target)) return;
                target.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 80), this);
                if (gapTo(target) > 1.2) {
                    Vec3 d = position().add(0, 1, 0).subtract(target.position()).normalize().scale(0.24);
                    target.setDeltaMovement(target.getDeltaMovement().scale(0.4).add(d.x, target.isInWater() ? d.y : 0, d.z));
                    target.hurtMarked = true;
                } else if (tick % 11 == 0) hit(target, 0.4F);
                particles(ParticleTypes.GLOW, target.getEyePosition(), 3, 0.3, 0.02);
            }
            case ORBS -> {
                if (tick < 36) face(target, 15);
                if (tick < 12 || tick > 34 || tick % 4 != 0) return;
                Shard orb = new Shard(MutantExtra.GLOW_ORB.get(), level(), this).chase(target);
                orb.setPos(position().add(0, 3, 0));
                Vec3 d = forward().yRot((random.nextFloat() - 0.5F) * 3).add(0, 0.7, 0);
                orb.shoot(d.x, d.y, d.z, 0.55F, 0);
                level().addFreshEntity(orb);
                sound(SoundEvents.GLOW_SQUID_SQUIRT, 3, 1.2F);
            }
            case BLACKOUT -> {
                if (tick == 1) sound(SoundEvents.BEACON_DEACTIVATE, 3, 1.4F);
                reel(tick, 80, 3.6);
            }
            default -> {}
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        float before = getHealth();
        if (!super.hurt(source, amount)) return false;
        if (level().isClientSide || !isAlive() || attack() == BLACKOUT) return true;
        dimmed += before - getHealth();
        if (dimmed >= 30) {
            dimmed = 0;
            queueAttack(BLACKOUT);
        }
        return true;
    }

    @Override
    protected SoundEvent flopSound() { return SoundEvents.SLIME_SQUISH; }
}
