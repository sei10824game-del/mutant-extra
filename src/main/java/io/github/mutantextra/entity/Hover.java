package io.github.mutantextra.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/** Weightless flight for mutants whose travel() glides. */
final class Hover {
    private Hover() {}

    /** Drifts between open spots: {@code height} above the target, or anywhere near when there is none. */
    static class Drift extends Goal {
        private final MutantMob mob;
        private final double height, reach;
        private final int ceiling;

        Drift(MutantMob mob, double height, double reach, int ceiling) {
            this.mob = mob;
            this.height = height;
            this.reach = reach;
            this.ceiling = ceiling;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() { return true; }

        @Override
        public boolean requiresUpdateEveryTick() { return true; }

        @Override
        public void tick() {
            LivingEntity target = mob.getTarget();
            mob.face(target, 10);
            if (mob.tickCount % 5 != 0 || mob.getMoveControl().hasWanted() && mob.getRandom().nextInt(target == null ? 32 : 12) != 0) return;
            Vec3 around = target == null ? mob.position() : target.position().add(0, height, 0);
            double r = target == null ? 14 : reach;
            for (int i = 0; i < 8; i++) {
                Vec3 at = around.add((mob.getRandom().nextDouble() * 2 - 1) * r, (mob.getRandom().nextDouble() * 2 - 1) * r * 0.35, (mob.getRandom().nextDouble() * 2 - 1) * r);
                int ground = mob.level().getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(at.x), Mth.floor(at.z));
                if (target == null && at.y > ground + ceiling || !mob.level().hasChunkAt(BlockPos.containing(at))) continue; // do not drift off into the sky
                if (reachable(at)) {
                    mob.getMoveControl().setWantedPosition(at.x, at.y, at.z, 1);
                    return;
                }
            }
        }

        private boolean reachable(Vec3 at) {
            Vec3 d = at.subtract(mob.position());
            int steps = Mth.ceil(d.length() / 2);
            for (int i = 1; i <= steps; i++) if (!mob.level().noCollision(mob, mob.getBoundingBox().move(d.scale((double) i / steps)).expandTowards(0, -1.5, 0)) && i > 1) return false;
            return true;
        }
    }

    static class Control extends MoveControl {
        private final MutantMob mutant;
        private final double power;

        Control(MutantMob mob, double power) {
            super(mob);
            mutant = mob;
            this.power = power;
        }

        @Override
        public void tick() {
            if (operation != Operation.MOVE_TO || mutant.attack() != MutantMob.NONE) return;
            Vec3 d = new Vec3(wantedX - mob.getX(), wantedY - mob.getY(), wantedZ - mob.getZ());
            if (d.length() < 1 || !mob.level().noCollision(mob, mob.getBoundingBox().expandTowards(d.normalize()))) {
                operation = Operation.WAIT;
                return;
            }
            mob.setDeltaMovement(mob.getDeltaMovement().add(d.normalize().scale(mob.getTarget() == null ? power * 0.4 : power)));
            if (mob.getTarget() == null) mutant.faceYaw((float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90, 4);
        }
    }
}
