package io.github.mutantextra.entity;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.phys.Vec3;

/** Swims straight at the wanted spot while in water, walks normally otherwise. */
class SwimControl extends MoveControl {
    SwimControl(MutantMob mob) { super(mob); }

    @Override
    public void tick() {
        if (!mob.isInWater()) {
            super.tick();
            return;
        }
        if (mob.getTarget() == null) mob.setDeltaMovement(mob.getDeltaMovement().add(0, -0.005, 0));
        if (operation != Operation.MOVE_TO || mob.getNavigation().isDone()) {
            mob.setSpeed(0);
            return;
        }
        Vec3 d = new Vec3(wantedX - mob.getX(), wantedY - mob.getY(), wantedZ - mob.getZ());
        if (d.lengthSqr() < 1.0E-4) return;
        mob.setYRot(rotlerp(mob.getYRot(), (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90, 20));
        mob.yBodyRot = mob.getYRot();
        mob.setDeltaMovement(mob.getDeltaMovement().add(d.normalize().scale(speedModifier * mob.getAttributeValue(Attributes.MOVEMENT_SPEED) * 0.12)));
        if (mob.horizontalCollision) mob.setDeltaMovement(mob.getDeltaMovement().add(0, 0.04, 0)); // climb out onto the shore
    }
}
