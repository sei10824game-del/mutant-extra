package io.github.mutantextra.entity;

import io.github.mutantextra.item.MutantItems;
import io.github.mutantextra.MutantExtra;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;

/** Boomerang blade, or the fist of an iron golem: cuts on the way out, turns at a wall or after 14 ticks, cuts again on the way home. */
public class ThrownCleaver extends Projectile {
    private static final int TURN = 14, LIFE = 90;
    private final Set<Entity> cut = new HashSet<>();
    private boolean returning;
    private float damage;

    public ThrownCleaver(EntityType<? extends ThrownCleaver> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    public ThrownCleaver(Level level, LivingEntity owner, float damage) { this(MutantExtra.THROWN_CLEAVER.get(), level, owner, damage); }

    public ThrownCleaver(EntityType<ThrownCleaver> type, Level level, LivingEntity owner, float damage) {
        this(type, level);
        setOwner(owner);
        this.damage = damage;
    }

    @Override
    protected void defineSynchedData() {}

    private boolean isHeavy() { return getType() != MutantExtra.THROWN_CLEAVER.get(); }

    @Override
    public boolean shouldBeSaved() { return false; }

    @Override
    public void tick() {
        super.tick();
        Vec3 v = getDeltaMovement();
        if (!level().isClientSide) {
            Entity owner = getOwner();
            if (owner == null || !owner.isAlive() || tickCount > LIFE) {
                discard();
                return;
            }
            if (!returning && (tickCount >= TURN || level().clip(new ClipContext(position(), position().add(v), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() != HitResult.Type.MISS)) {
                returning = true;
                cut.clear();
            }
            if (returning) {
                Vec3 home = owner.position().add(0, owner.getBbHeight() * 0.6, 0).subtract(position());
                if (home.length() < 1.6) {
                    if (owner instanceof MutantMob mutant) mutant.caught();
                    discard();
                    return;
                }
                setDeltaMovement(v.lerp(home.normalize().scale(1.25), 0.3));
                hasImpulse = true;
            }
            for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(0.4), x -> x != owner && x.isAlive() && !(owner instanceof MutantMob m && !m.canStrike(x)))) {
                if (owner instanceof Player p && !MutantItems.mayHarm(p, e)) continue;
                if (!cut.add(e)) continue;
                if (e.hurt(damageSources().mobProjectile(this, (LivingEntity) owner), damage)) MutantMob.push(e, v, isHeavy() && !returning ? 1.5 : 0.5, isHeavy() ? 0.4 : 0.2);
                else if (!returning && e.isBlocking() && owner instanceof MutantMob mutant) {
                    returning = true;
                    mutant.parried();
                }
            }
            if (tickCount % 4 == 0) playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1, 0.7F);
        }
        setPos(position().add(getDeltaMovement()));
    }
}
