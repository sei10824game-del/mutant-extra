package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Lobbed slime that bursts into a slowing, stinging puddle. */
public class AcidGlob extends ThrowableItemProjectile {
    public AcidGlob(EntityType<? extends AcidGlob> type, Level level) { super(type, level); }

    public AcidGlob(Level level, LivingEntity owner) { super(MutantExtra.ACID_GLOB.get(), owner, level); }

    @Override
    protected Item getDefaultItem() { return Items.SLIME_BALL; }

    @Override
    protected boolean canHitEntity(Entity e) { return super.canHitEntity(e) && !(getOwner() instanceof MutantMob m && !m.canStrike(e)); }

    @Override
    protected void onHitEntity(EntityHitResult result) { result.getEntity().hurt(damageSources().thrown(this, getOwner()), 6); }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (level().isClientSide) return;
        Vec3 at = result instanceof EntityHitResult hit ? hit.getEntity().position() : result.getLocation(); // at the victim's feet, not in the air where the glob struck
        AreaEffectCloud puddle = new AreaEffectCloud(level(), at.x, at.y, at.z);
        if (getOwner() instanceof LivingEntity owner) puddle.setOwner(owner);
        puddle.setParticle(ParticleTypes.ITEM_SLIME);
        puddle.setRadius(2);
        puddle.setWaitTime(5);
        puddle.setDuration(90);
        puddle.setRadiusPerTick(-0.012F);
        puddle.addEffect(new MobEffectInstance(MobEffects.POISON, 50));
        puddle.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
        level().addFreshEntity(puddle);
        playSound(SoundEvents.SLIME_SQUISH, 1.5F, 0.7F);
        discard();
    }

    @Override
    protected float getGravity() { return 0.06F; }
}
