package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.animal.Turtle;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;

/** Older than the beach it lives on. Its shell is the best armor there is, and its worst enemy once it lies on it. */
public class MutantTurtle extends MutantSwimmer {
    public static final int CHOMP = 0, SPIN = 1, JET = 2, SCUTES = 3, SHELL = 4, FLIPPED = 5;

    private final Set<LivingEntity> rammed = new HashSet<>();
    private int bounces;

    public MutantTurtle(EntityType<? extends MutantTurtle> type, Level level) {
        super(type, level, Turtle.class, new Attack(28, 14, 0, 3), new Attack(90, 170, 3, 16), new Attack(50, 130, 3, 15), new Attack(42, 110, 5, 20), new Attack(74, 420, 0, 16), new Attack(84, 0, 0, -1));
        exposedIn(FLIPPED);
        voice(SoundEvents.TURTLE_AMBIENT_LAND, SoundEvents.TURTLE_HURT, SoundEvents.TURTLE_DEATH);
    }

    public static AttributeSupplier.Builder attributes() { return stats(230, 12, 0.22, 14); }

    @Override
    public boolean walks() { return true; }

    @Override
    protected boolean canStart(int id, LivingEntity target) { return id != SHELL || getHealth() < getMaxHealth() * 0.6F; }

    private boolean isShut() { return attack() == SHELL && attackTick > 8 || attack() == SPIN; }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case CHOMP -> {
                if (tick < 10) face(target, 14);
                if (tick != 11) return;
                strike(ahead(2.8, 0.8), 2.1, 1.2F, 0.3, 0.1);
                sound(SoundEvents.RAVAGER_ATTACK, 2, 0.9F);
            }
            case SPIN -> {
                if (tick < 14) {
                    face(target, 25);
                    rammed.clear();
                    bounces = 0;
                    return;
                }
                if (tick > 76) return;
                if (tick > 16 && horizontalCollision) {
                    sound(SoundEvents.SHIELD_BLOCK, 3, 0.5F);
                    if (++bounces == 2) queueAttack(FLIPPED);
                    faceYaw(target == null ? getYRot() + 150 : (float) (Mth.atan2(target.getZ() - getZ(), target.getX() - getX()) * Mth.RAD_TO_DEG) - 90, 180);
                    rammed.clear();
                }
                if (tick % 20 == 0) rammed.clear();
                face(target, 3);
                ram(forward(), 0.7, rammed, 0.9F, 0.5, SoundEvents.SHIELD_BLOCK);
                if (tick % 3 == 0) particles(ParticleTypes.SWEEP_ATTACK, position().add(0, 0.6, 0), 2, 1.4, 0);
                if (tick % 5 == 0) sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.5F, 0.6F);
            }
            case JET -> {
                if (tick < 44) face(target, tick < 14 ? 20 : 3);
                if (tick < 14 || tick > 42) return;
                Vec3 from = ahead(2.4, 1), aim = target == null ? forward() : target.getBoundingBox().getCenter().subtract(from).normalize();
                aim = new Vec3(forward().x, aim.y, forward().z).normalize();
                if (level() instanceof ServerLevel server) for (int i = 0; i < 14; i++) {
                    Vec3 at = from.add(aim.scale(i));
                    server.sendParticles(isInWater() ? ParticleTypes.BUBBLE : ParticleTypes.SPLASH, at.x, at.y, at.z, 5, 0.15 + i * 0.03, 0.15 + i * 0.03, 0.15 + i * 0.03, 0.1);
                }
                if (tick % 4 != 0) return;
                sound(SoundEvents.TRIDENT_RIPTIDE_1, 1.5F, 0.7F);
                for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, new AABB(from, from.add(aim.scale(14))).inflate(1.6), this::canStrike)) {
                    Vec3 d = e.getBoundingBox().getCenter().subtract(from);
                    if (d.normalize().dot(aim) < 0.92 && d.length() > 1.5 || !hasLineOfSight(e)) continue;
                    hit(e, 0.25F);
                    e.clearFire();
                    push(e, aim, 0.75, 0.12);
                }
            }
            case SCUTES -> {
                if (tick < 26) face(target, 15);
                if (tick != 14 && tick != 25) return;
                for (int i = -2; i <= 2; i++) shoot(MutantExtra.THROWN_SCUTE.get(), ahead(1, 1.6), target, i * 0.2F, 1.2F, 1);
                sound(SoundEvents.TRIDENT_THROW, 3, 0.6F);
            }
            case SHELL -> {
                if (tick == 6) sound(SoundEvents.ARMOR_EQUIP_TURTLE, 4, 0.5F);
                if (tick == 48) sound(SoundEvents.TURTLE_EGG_CRACK, 4, 0.4F);
                if (tick != 60) return;
                strike(position().add(0, 0.8, 0), 5, 1.3F, 1.6, 0.6);
                particles(ParticleTypes.EXPLOSION, position().add(0, 1, 0), 6, 1.6, 0);
                sound(SoundEvents.GENERIC_EXPLODE, 2, 0.8F);
            }
            case FLIPPED -> {
                if (tick == 1) sound(SoundEvents.TURTLE_HURT, 4, 0.4F);
                if (tick % 8 == 0 && tick < 74) particles(ParticleTypes.CRIT, position().add(0, 2, 0), 5, 0.6, 0.06);
            }
            default -> {}
        }
    }

    @Override
    protected void blockedByShield(LivingEntity defender) {
        if (attack() == SPIN) queueAttack(FLIPPED);
        else super.blockedByShield(defender);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (isShut() && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            if (source.getDirectEntity() instanceof Projectile p && !level().isClientSide) p.setDeltaMovement(p.getDeltaMovement().scale(-0.8));
            sound(SoundEvents.SHIELD_BLOCK, 1.5F, 0.7F);
            amount *= 0.15F;
        }
        return super.hurt(source, amount);
    }

    @Override
    protected SoundEvent getAmbientSound() { return isInWater() ? null : super.getAmbientSound(); }
}
