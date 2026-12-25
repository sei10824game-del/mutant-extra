package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** One cow of a panicking herd: runs straight on, over everybody in its way. */
public class Stampede extends TidalWave {
    public Stampede(EntityType<? extends Stampede> type, Level level) { super(type, level); }

    /** Sends {@code count} cows side by side past {@code caller}. */
    public static void call(LivingEntity caller, float yaw, int count, float damage) {
        Vec3 dir = Vec3.directionFromRotation(0, yaw), side = dir.yRot((float) Math.PI / 2);
        for (int i = 0; i < count; i++) {
            Stampede cow = new Stampede(MutantExtra.STAMPEDE.get(), caller.level());
            cow.own(caller, damage);
            cow.launch(caller.position().add(side.scale((i - (count - 1) / 2.0) * 1.7)).add(dir.scale(caller.getRandom().nextDouble() * 1.6 - 0.8)).add(0, 0.3, 0), yaw);
            caller.level().addFreshEntity(cow);
        }
    }

    @Override
    protected void trail(Vec3 v) {
        if (tickCount % 2 == 0 && !getBlockStateOn().isAir()) level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, getBlockStateOn()), getRandomX(0.6), getY() + 0.1, getRandomZ(0.6), -v.x, 0.2, -v.z);
        if (tickCount % 6 == 1) level().playLocalSound(getX(), getY(), getZ(), tickCount % 18 == 1 ? SoundEvents.COW_HURT : SoundEvents.COW_STEP, getSoundSource(), 1, 0.9F, false);
    }

    @Override
    public void onRemovedFromWorld() {
        super.onRemovedFromWorld();
        if (level().isClientSide) for (int i = 0; i < 12; i++) level().addParticle(ParticleTypes.POOF, getRandomX(0.7), getRandomY(), getRandomZ(0.7), 0, 0.03, 0);
    }
}
