package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.animal.PolarBear;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;

/** Wears the glacier it comes from. Fire takes the ice off it, and with the ice go half of its tricks. */
public class MutantPolarBear extends MutantAnimal {
    public static final int MAUL = 0, ROAR = 1, BOULDER = 2, SLIDE = 3, STUNNED = 4;
    private static final EntityDataAccessor<Boolean> ICY = SynchedEntityData.defineId(MutantPolarBear.class, EntityDataSerializers.BOOLEAN);

    private final Set<LivingEntity> rammed = new HashSet<>();
    private int thaw;

    public MutantPolarBear(EntityType<? extends MutantPolarBear> type, Level level) {
        super(type, level, PolarBear.class, new Attack(32, 14, 0, 3.4), new Attack(44, 160, 0, 7), new Attack(40, 110, 5, 20), new Attack(52, 150, 5, 18), new Attack(64, 0, 0, -1));
        exposedIn(STUNNED);
        voice(SoundEvents.POLAR_BEAR_AMBIENT, SoundEvents.POLAR_BEAR_HURT, SoundEvents.POLAR_BEAR_DEATH);
    }

    public static AttributeSupplier.Builder attributes() { return stats(190, 13, 0.28, 6); }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(ICY, true);
    }

    public boolean isIcy() { return entityData.get(ICY); }

    @Override
    protected boolean canStart(int id, LivingEntity target) { return isIcy() || id != ROAR && id != BOULDER; }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case MAUL -> {
                if (tick < 12) face(target, 15);
                if (tick != 15) return;
                strike(ahead(2.6, 0.8), 2.8, 1.2F, 0.7, 0.2);
                particles(new BlockParticleOption(ParticleTypes.BLOCK, getBlockStateOn()), ahead(2.6, 0.2), 40, 0.9, 0.2);
                sound(SoundEvents.RAVAGER_ATTACK, 2, 0.6F);
            }
            case ROAR -> {
                if (tick < 12) face(target, 20);
                if (tick == 12) sound(SoundEvents.POLAR_BEAR_WARNING, 5, 0.4F);
                if (tick < 14 || tick > 34 || tick % 5 != 0) return;
                for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(8, 2, 8), this::canStrike)) {
                    if (gapTo(e) > 7.5 || !hasLineOfSight(e) || !hit(e, 0.2F)) continue;
                    chill(e, 110);
                    push(e, e.position().subtract(position()), 0.5, 0.1);
                }
                particles(ParticleTypes.SNOWFLAKE, position().add(0, 1.6, 0), 90, 2.6, 0.25);
                sound(SoundEvents.PLAYER_HURT_FREEZE, 2, 0.5F);
            }
            case BOULDER -> {
                if (tick < 18) face(target, 15);
                if (tick == 6) sound(SoundEvents.GLASS_BREAK, 2, 0.5F);
                if (tick != 18) return;
                for (int i = -1; i <= 1; i++) Shard.lob(MutantExtra.ICE_BOULDER.get(), this, ahead(1.4, 3), (target == null ? ahead(9, 0) : target.position()).add(forward().yRot(Mth.HALF_PI).scale(i * 3)), 24);
                sound(SoundEvents.TRIDENT_THROW, 2, 0.4F);
            }
            case SLIDE -> {
                if (tick < 12) {
                    face(target, 25);
                    rammed.clear();
                    return;
                }
                if (tick == 12) sound(SoundEvents.SNOW_GOLEM_AMBIENT, 3, 0.4F);
                if (tick > 44) return;
                ram(forward(), 0.85, rammed, 1.1F, 0.6, SoundEvents.POLAR_BEAR_WARNING);
                if (isIcy()) rammed.forEach(e -> chill(e, 100));
                particles(ParticleTypes.SNOWFLAKE, position().add(0, 0.2, 0), 12, 0.9, 0.05);
                if (tick > 16 && horizontalCollision) queueAttack(STUNNED);
            }
            case STUNNED -> reel(tick, 64, 2.8);
            default -> {}
        }
    }

    private static void chill(LivingEntity e, int ticks) {
        if (e.canFreeze()) e.setTicksFrozen(Math.max(e.getTicksFrozen(), e.getTicksRequiredToFreeze() + ticks));
        e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, 1));
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!level().isClientSide && source.is(DamageTypeTags.IS_FIRE)) thaw = 500;
        return super.hurt(source, isIcy() && !source.is(DamageTypeTags.BYPASSES_ARMOR) ? amount * 0.6F : amount);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || !isAlive()) return;
        if (thaw > 0) thaw--;
        if (isIcy() == thaw > 0) {
            entityData.set(ICY, thaw == 0);
            particles(thaw > 0 ? ParticleTypes.CLOUD : ParticleTypes.SNOWFLAKE, position().add(0, 2, 0), 60, 1.2, 0.1);
            sound(thaw > 0 ? SoundEvents.FIRE_EXTINGUISH : SoundEvents.GLASS_PLACE, 2, 0.6F);
        }
    }

    @Override
    public boolean canFreeze() { return false; }

    @Override
    protected float getWaterSlowDown() { return 0.98F; } // no getting away from it in the water
}
