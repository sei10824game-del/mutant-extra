package io.github.mutantextra.entity;

import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Mutants that live in the air and only come down when something knocks them out of it. */
public abstract class MutantFlier extends MutantAnimal {
    private final int grounded;

    protected MutantFlier(EntityType<? extends MutantFlier> type, Level level, Class<? extends Mob> kin, int grounded, Attack... attacks) {
        super(type, level, kin, attacks);
        this.grounded = grounded;
        moveControl = new Hover.Control(this, 0.05);
        exposedIn(grounded);
    }

    /** Down into the prey, at a speed that still leaves time to step aside. True once it is there. */
    protected boolean dive(LivingEntity target, double speed) {
        Vec3 d = target.position().add(0, target.getBbHeight() * 0.5 - 0.6, 0).subtract(position());
        setDeltaMovement(d.normalize().scale(Math.min(speed, d.length())));
        hasImpulse = true;
        return gapTo(target) < 0.8;
    }

    protected boolean hearsMusic() { return BlockPos.betweenClosedStream(blockPosition().offset(-8, -8, -8), blockPosition().offset(8, 3, 8)).anyMatch(p -> level().getBlockEntity(p) instanceof JukeboxBlockEntity box && box.isRecordPlaying()); }

    @Override
    public void travel(Vec3 input) {
        if (isControlledByLocalInstance() && attack() != grounded && !isDeadOrDying()) glide(Vec3.ZERO, 0.91);
        else super.travel(Vec3.ZERO);
    }

    @Override
    public boolean causeFallDamage(float distance, float power, DamageSource source) { return false; }

    @Override
    public boolean onClimbable() { return false; }

    @Override
    protected boolean floatsFreely() { return true; }

    @Override
    protected void addMovementGoals() { goalSelector.addGoal(4, new Hover.Drift(this, 3, 6, 6)); }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {}
}
