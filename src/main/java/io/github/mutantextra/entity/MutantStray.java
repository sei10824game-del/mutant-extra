package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.enchantment.FrostWalkerEnchantment;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Frost archer. Water freezes under its feet; fire hurts it more and keeps it from working ice. */
public class MutantStray extends MutantMob {
    public static final int VOLLEY = 0, GLACIER = 1, RAIN = 2, BASH = 3, BLIZZARD = 4;
    public static final double BLIZZARD_RADIUS = 7;

    private Vec3 mark = Vec3.ZERO;

    public MutantStray(EntityType<? extends MutantStray> type, Level level) {
        super(type, level, new Attack(44, 50, 3, 30), new Attack(34, 90, 0, 15), new Attack(60, 220, 4, 28), new Attack(20, 16, 0, 3), new Attack(70, 280, 0, 6));
    }

    public static AttributeSupplier.Builder attributes() { return stats(140, 9, 0.27, 4); }

    @Override
    protected boolean canStart(int id, LivingEntity target) { return !isOnFire() || id != GLACIER && id != BLIZZARD; }

    @Override
    protected double preferredGap() { return 9; }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case VOLLEY -> {
                face(target, 18);
                if (tick == 8 || tick == 18 || tick == 28) sound(SoundEvents.CROSSBOW_LOADING_MIDDLE, 1.5F, 0.6F);
                if (tick != 16 && tick != 26 && tick != 36) return;
                Vec3 from = ahead(1.2, 2.6);
                Vec3 d = target == null ? forward() : target.position().add(0, target.getBbHeight() * 0.4, 0).subtract(from);
                double drop = d.horizontalDistance() * 0.055; // same lead over gravity as an ordinary skeleton, for faster arrows
                for (int i = -1; i <= 1; i++) shoot(from, d.normalize().add(0, drop / Math.max(1, d.length()), 0).yRot(i * 0.13F), 2.3F, 1);
                sound(SoundEvents.SKELETON_SHOOT, 2.5F, 0.6F);
            }
            case GLACIER -> {
                if (tick < 12) face(target, 20);
                if (tick == 3) sound(SoundEvents.PLAYER_HURT_FREEZE, 2, 0.5F);
                if (tick == 14 && level() instanceof ServerLevel server) {
                    for (int i = -1; i <= 1; i++) Spike.line(MutantExtra.ICE_SPIKE.get(), server, this, position().add(Vec3.directionFromRotation(0, getYRot() + i * 22).scale(1.8)), getYRot() + i * 22, i == 0 ? 15 : 10, 9);
                    sound(SoundEvents.ANVIL_LAND, 1, 0.5F);
                    sound(SoundEvents.GLASS_BREAK, 2.5F, 0.5F);
                }
            }
            case RAIN -> {
                if (tick < 14) face(target, 20);
                if (tick == 14) {
                    for (int i = 0; i < 6; i++) particles(ParticleTypes.SNOWFLAKE, ahead(0.8, 3.4 + i * 1.5), 4, 0.1, 0.02);
                    sound(SoundEvents.SKELETON_SHOOT, 3, 0.4F);
                }
                if (tick >= 14 && tick <= 24 && target != null) mark = target.position(); // then the circle is fixed: get out of it
                if (tick >= 16 && tick < 54 && mark != Vec3.ZERO) {
                    if (tick % 3 == 0) for (int i = 0; i < 12; i++) particles(ParticleTypes.SNOWFLAKE, mark.add(new Vec3(3.4, 0.2, 0).yRot(i * Mth.TWO_PI / 12)), 1, 0, 0);
                    if (tick < 26) return;
                    Vec3 sky = level().clip(new ClipContext(mark.add(0, 1, 0), mark.add(0, 13, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getLocation().add(0, -0.4, 0);
                    for (int i = 0; i < 2; i++) {
                        double r = 3.4 * Math.sqrt(random.nextDouble()), a = random.nextDouble() * Mth.TWO_PI;
                        shoot(sky.add(Math.cos(a) * r, 0, Math.sin(a) * r), new Vec3(0, -1, 0), 1.4F, 3);
                    }
                }
                if (tick == 54) mark = Vec3.ZERO;
            }
            case BASH -> {
                if (tick < 7) face(target, 20);
                if (tick == 8) {
                    strike(ahead(2, 1.6), 2.4, 1, 1.5, 0.3, e -> Spike.chill(e, 80));
                    particles(ParticleTypes.SWEEP_ATTACK, ahead(2.2, 1.6), 2, 0.5, 0);
                    sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2, 0.6F);
                }
            }
            case BLIZZARD -> {
                if (isOnFire()) {
                    endAttack();
                    return;
                }
                if (tick == 4) sound(SoundEvents.STRAY_AMBIENT, 4, 0.4F);
                if (tick < 12 || tick > 62) return;
                if (tick % 6 == 0) sound(SoundEvents.SNOW_GOLEM_SHOOT, 1.5F, 0.4F);
                for (int i = 0; i < 10; i++) {
                    double a = (i + tick * 0.35) * Mth.TWO_PI / 10, r = 1.5 + (i * 7 + tick) % 11 * 0.5;
                    if (level() instanceof ServerLevel server) server.sendParticles(ParticleTypes.SNOWFLAKE, getX() + Math.cos(a) * r, getY() + 0.3 + (i % 4) * 0.7, getZ() + Math.sin(a) * r, 0, -Math.sin(a), 0.05, Math.cos(a), 0.45);
                }
                if (tick % 10 != 2) return;
                DamageSource frost = new DamageSource(level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.FREEZE), this);
                for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(BLIZZARD_RADIUS), this::canStrike)) {
                    if (gapTo(e) > BLIZZARD_RADIUS || !hasLineOfSight(e)) continue;
                    if (!e.hurt(frost, 3)) continue;
                    Spike.chill(e, 60);
                    push(e, position().subtract(e.position()), 0.35, 0); // the wind spins inwards, otherwise every hit would knock the victim out of it
                }
            }
            default -> {}
        }
    }

    private void shoot(Vec3 from, Vec3 dir, float speed, float spread) {
        Arrow arrow = new Arrow(level(), this);
        arrow.setPos(from);
        arrow.setBaseDamage(2.6);
        arrow.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 300, 1));
        arrow.shoot(dir.x, dir.y, dir.z, speed, spread);
        level().addFreshEntity(arrow);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) { return super.hurt(source, source.is(DamageTypeTags.IS_FIRE) ? amount * 2 : amount); }

    @Override
    protected void onChangedBlock(BlockPos pos) {
        super.onChangedBlock(pos);
        FrostWalkerEnchantment.onEntityMoved(this, level(), pos, 1);
    }

    @Override
    public boolean canFreeze() { return false; }

    @Override
    public boolean isAlliedTo(Entity e) { return e instanceof AbstractSkeleton || e instanceof MutantStray || super.isAlliedTo(e); }

    @Override
    public MobType getMobType() { return MobType.UNDEAD; }

    @Override
    protected SoundEvent getAmbientSound() { return SoundEvents.STRAY_AMBIENT; }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.STRAY_HURT; }

    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.STRAY_DEATH; }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) { playSound(SoundEvents.STRAY_STEP, 0.8F, 0.6F); }
}
