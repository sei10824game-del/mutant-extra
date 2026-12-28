package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** A lightning rod that a charged creeper calls out of the ground. On its own it does nothing. */
public class StormRod extends Spike {
    public static final int LIFE = 130;

    public StormRod(EntityType<? extends StormRod> type, Level level) { super(type, level); }

    @Nullable
    static StormRod raise(LivingEntity owner, Vec3 at, int delay, float damage) {
        double y = floor(owner.level(), at.x, at.y, at.z);
        if (Double.isNaN(y)) return null;
        StormRod rod = new StormRod(MutantExtra.STORM_ROD.get(), owner.level());
        place(rod, owner, new Vec3(at.x, y, at.z), owner.getRandom().nextFloat() * 360, delay, damage);
        return rod;
    }

    /** Whether anything can flow yet. */
    public boolean isLive() { return age() > 14; }

    @Override
    protected int life() { return LIFE; }

    @Override
    protected void touch(LivingEntity e) { MutantMob.push(e, e.position().subtract(position()), 0.3, 0.3); }

    @Override
    protected void crack() { playSound(SoundEvents.COPPER_BREAK, 2, 0.6F); }

    @Override
    protected void shatter(ServerLevel level, int count) { level.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 1, getZ(), count, 0.3, 0.7, 0.3, 0.1); }
}
