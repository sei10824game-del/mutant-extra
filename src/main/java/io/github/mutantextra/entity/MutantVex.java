package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;

/** No wall has ever stopped it. A shield has. */
public class MutantVex extends MutantRaider {
    public static final int SLASH = 0, LUNGE = 1, BLADES = 2, SINK = 3, CALL = 4, STUNNED = 5;

    private final Set<LivingEntity> rammed = new HashSet<>();
    private Vec3 line = Vec3.ZERO;

    public MutantVex(EntityType<? extends MutantVex> type, Level level) {
        super(type, level, new Attack(44, 14, 0, 3.4), new Attack(80, 110, 3, 22), new Attack(56, 130, 4, 24), new Attack(64, 170, 0, 20), new Attack(50, 420, 0, 30), new Attack(76, 0, 0, -1));
        exposedIn(STUNNED);
        voice(SoundEvents.VEX_AMBIENT, SoundEvents.VEX_HURT, SoundEvents.VEX_DEATH);
        moveControl = new Hover.Control(this, 0.055);
    }

    public static AttributeSupplier.Builder attributes() { return stats(130, 11, 0.35, 4); }

    @Override
    protected boolean canStart(int id, LivingEntity target) { return id != CALL || getHealth() < getMaxHealth() * 0.6F && level().getEntitiesOfClass(Vex.class, getBoundingBox().inflate(24)).size() < 3; }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case SLASH -> {
                if (tick < 30) {
                    face(target, 25);
                    if (target != null && gapTo(target) > 1.4) setDeltaMovement(target.position().add(0, 0.2, 0).subtract(position()).normalize().scale(0.32));
                }
                if (tick != 9 && tick != 20 && tick != 31) return;
                strike(ahead(2, 1), 2.3, tick == 31 ? 1.2F : 0.8F, tick == 31 ? 0.9 : 0.1, 0.1);
                particles(ParticleTypes.SWEEP_ATTACK, ahead(2.2, 1.1), 2, 0.4, 0);
                sound(SoundEvents.PLAYER_ATTACK_SWEEP, 3, 0.8F);
            }
            case LUNGE -> { // three times, through whatever is in between
                int beat = tick % 26;
                if (beat < 10) {
                    face(target, 60);
                    rammed.clear();
                    setDeltaMovement(getDeltaMovement().scale(0.6));
                    line = (target == null ? forward() : target.position().add(0, target.getBbHeight() * 0.5 - 1, 0).subtract(position())).normalize();
                    if (beat == 2) sound(SoundEvents.VEX_CHARGE, 5, 0.6F);
                } else if (beat < 24 && tick < 78) {
                    setDeltaMovement(line.scale(1.05));
                    hasImpulse = true;
                    particles(ParticleTypes.CRIMSON_SPORE, position().add(0, 1, 0), 4, 0.4, 0);
                    for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(0.5), this::canStrike)) if (rammed.add(e) && hit(e, 1.2F)) push(e, line, 0.6, 0.25);
                }
            }
            case BLADES -> {
                face(target, 20);
                if (tick == 4) sound(SoundEvents.EVOKER_PREPARE_SUMMON, 4, 1.3F);
                if (tick < 16 || tick > 44 || tick % 7 != 2) return;
                Shard blade = new Shard(MutantExtra.GHOST_BLADE.get(), level(), this).chase(target);
                float a = tick / 7 * 1.3F;
                blade.setPos(position().add(Mth.sin(a) * 2, 2.6, Mth.cos(a) * 2));
                Vec3 d = target == null ? forward() : target.getEyePosition().subtract(blade.position());
                blade.shoot(d.x, d.y, d.z, 0.75F, 0);
                level().addFreshEntity(blade);
                sound(SoundEvents.TRIDENT_THROW, 3, 1.4F);
            }
            case SINK -> { // down through the floor, up behind the back
                if (tick < 12) face(target, 25);
                if (tick >= 12 && tick < 24) setDeltaMovement(0, -0.35, 0);
                if (tick == 24) {
                    if (target == null) {
                        endAttack();
                        return;
                    }
                    Vec3 behind = target.position().subtract(Vec3.directionFromRotation(0, target.getYRot()).scale(2.2));
                    moveTo(behind.x, behind.y - 3, behind.z);
                    setDeltaMovement(Vec3.ZERO);
                }
                if (tick >= 24 && tick < 36) {
                    setDeltaMovement(0, 0.28, 0);
                    face(target, 90);
                    particles(ParticleTypes.SOUL, new Vec3(getX(), target == null ? getY() : target.getY(), getZ()), 4, 0.5, 0.03);
                    if (tick == 26) sound(SoundEvents.VEX_AMBIENT, 4, 0.5F);
                }
                if (tick != 38) return;
                setDeltaMovement(Vec3.ZERO);
                strike(ahead(2, 1), 2.6, 1.7F, 0.6, 0.8);
                sound(SoundEvents.VEX_CHARGE, 4, 1);
            }
            case CALL -> {
                if (tick == 4) sound(SoundEvents.EVOKER_PREPARE_SUMMON, 4, 1);
                if (tick != 24) return;
                reinforce(EntityType.VEX, 3);
                for (Vex vex : level().getEntitiesOfClass(Vex.class, getBoundingBox().inflate(8), v -> v.tickCount < 3)) vex.setLimitedLife(600);
            }
            case STUNNED -> reel(tick, 76, 2.4);
            default -> {}
        }
    }

    @Override
    protected void blockedByShield(LivingEntity e) { queueAttack(STUNNED); }

    @Override
    public void tick() {
        noPhysics = attack() != STUNNED && !isDeadOrDying();
        super.tick();
        noPhysics = false;
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) { return source.is(DamageTypes.IN_WALL) || super.isInvulnerableTo(source); }

    @Override
    public void travel(Vec3 input) {
        if (isControlledByLocalInstance() && attack() != STUNNED && !isDeadOrDying()) glide(Vec3.ZERO, 0.91);
        else super.travel(Vec3.ZERO);
    }

    @Override
    public boolean causeFallDamage(float distance, float power, DamageSource source) { return false; }

    @Override
    public boolean onClimbable() { return false; }

    @Override
    protected boolean floatsFreely() { return true; }

    @Override
    protected void addMovementGoals() { goalSelector.addGoal(4, new Hover.Drift(this, 2.4, 6, 6)); }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {}
}
