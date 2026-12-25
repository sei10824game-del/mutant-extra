package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Rift stalker: blinks behind its victim, sidesteps arrows and throws people through space. Water hurts it and pins it in place. */
public class MutantEndermite extends MutantMob {
    public static final int SLASH = 0, BLINK = 1, ORBS = 2, SPIKES = 3, SWARM = 4;

    public MutantEndermite(EntityType<? extends MutantEndermite> type, Level level) {
        super(type, level, new Attack(22, 10, 0, 2.8), new Attack(30, 70, 3, 26), new Attack(38, 100, 5, 26), new Attack(36, 120, 0, 9), new Attack(40, 600, 0, 26));
    }

    public static AttributeSupplier.Builder attributes() { return stats(120, 8, 0.36, 4); }

    @Override
    protected boolean canStart(int id, LivingEntity target) {
        return switch (id) {
            case BLINK -> !isInWaterRainOrBubble();
            case SWARM -> getHealth() < getMaxHealth() * 0.6F;
            default -> true;
        };
    }

    @Override
    protected int choose(List<Integer> usable) { return usable.contains(SWARM) ? SWARM : super.choose(usable); }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case SLASH -> {
                if (tick < 12) face(target, 25);
                if (tick == 7 || tick == 13) slash(0.8F);
            }
            case BLINK -> {
                if (tick < 8) face(target, 30);
                if (tick == 8 && target != null) {
                    Vec3 behind = target.position().subtract(Vec3.directionFromRotation(0, target.getYHeadRot()).scale(2.2));
                    if (!blink(behind)) blink(target.position().add(new Vec3(2.2, 0, 0).yRot(random.nextFloat() * Mth.TWO_PI)));
                }
                if (tick >= 8 && tick < 14) face(target, 180);
                if (tick == 16) slash(1.4F);
            }
            case ORBS -> {
                face(target, 20);
                if (tick != 12 && tick != 18 && tick != 24) return;
                Vec3 from = position().add(0, 2.6, 0), d = target == null ? forward() : target.position().add(0, target.getBbHeight() * 0.6, 0).subtract(from);
                Shard orb = new Shard(MutantExtra.RIFT_ORB.get(), level(), this);
                orb.setPos(from.add(forward().scale(0.4)));
                orb.shoot(d.x, d.y, d.z, 0.95F, 2);
                level().addFreshEntity(orb);
                sound(SoundEvents.SHULKER_SHOOT, 2, 0.7F);
            }
            case SPIKES -> {
                if (tick < 12) face(target, 25);
                if (tick != 14 || !(level() instanceof ServerLevel server)) return;
                for (int i = 0; i < 5; i++) Spike.line(MutantExtra.RIFT_SPIKE.get(), server, this, position().add(Vec3.directionFromRotation(0, getYRot() + i * 72).scale(1.8)), getYRot() + i * 72, 8, 8);
                sound(SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), 1.5F, 0.8F);
            }
            case SWARM -> {
                if (tick == 4) sound(SoundEvents.ENDERMITE_AMBIENT, 4, 0.4F);
                if (tick < 18) particles(ParticleTypes.REVERSE_PORTAL, position().add(0, 1.5, 0), 12, 0.8, 0.1);
                if (tick != 18) return;
                for (int i = 0; i < 4; i++) {
                    Endermite young = EntityType.ENDERMITE.create(level());
                    if (young != null) Brood.release(this, young, 1.6, 0.6);
                }
                sound(SoundEvents.PORTAL_TRAVEL, 0.4F, 1.8F);
            }
            default -> {}
        }
    }

    private void slash(float power) {
        strike(ahead(2, 1.2), 2.2, power, 0.5, 0.15);
        particles(ParticleTypes.SWEEP_ATTACK, ahead(2.2, 1.3), 2, 0.4, 0);
        sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.8F, 1.4F);
    }

    private boolean blink(Vec3 to) { return teleport(this, to); }

    /** Moves someone through the rift onto solid ground near {@code to}. */
    static boolean teleport(LivingEntity e, Vec3 to) {
        var event = ForgeEventFactory.onEnderTeleport(e, to.x, to.y, to.z);
        Vec3 from = e.position();
        if (event.isCanceled() || !e.randomTeleport(event.getTargetX(), event.getTargetY(), event.getTargetZ(), false)) return false;
        if (e.level() instanceof ServerLevel server) for (Vec3 at : List.of(from, e.position())) {
            server.sendParticles(ParticleTypes.REVERSE_PORTAL, at.x, at.y + 1, at.z, 50, 0.4, 0.7, 0.4, 0.08);
            server.playSound(null, at.x, at.y, at.z, SoundEvents.ENDERMAN_TELEPORT, e.getSoundSource(), 1.2F, 0.7F);
        }
        e.resetFallDistance();
        return true;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!level().isClientSide && isAlive() && source.is(DamageTypeTags.IS_PROJECTILE) && !isInWaterRainOrBubble() && random.nextBoolean()
                && blink(position().add(new Vec3(3 + random.nextInt(4), 0, 0).yRot(random.nextFloat() * Mth.TWO_PI)))) return false;
        return super.hurt(source, amount);
    }

    @Override
    public boolean isSensitiveToWater() { return true; }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide && isAlive() && random.nextInt(2) == 0) level().addParticle(ParticleTypes.PORTAL, getRandomX(0.6), getRandomY(), getRandomZ(0.6), random.nextDouble() - 0.5, -random.nextDouble(), random.nextDouble() - 0.5);
    }

    @Override
    public boolean isAlliedTo(Entity e) { return e instanceof Endermite || e instanceof MutantEndermite || super.isAlliedTo(e); }

    @Override
    public MobType getMobType() { return MobType.ARTHROPOD; }

    @Override
    protected SoundEvent getAmbientSound() { return SoundEvents.ENDERMITE_AMBIENT; }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.ENDERMITE_HURT; }

    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.ENDERMITE_DEATH; }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) { playSound(SoundEvents.ENDERMITE_STEP, 0.8F, 0.6F); }
}
