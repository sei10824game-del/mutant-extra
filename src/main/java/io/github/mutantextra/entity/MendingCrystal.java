package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** An end crystal that belongs to a mutant dragon. It breaks no blocks when it goes. */
public class MendingCrystal extends EndCrystal {
    private static final int LIFE = 1200;

    @Nullable
    private MutantEnderDragon dragon;

    public MendingCrystal(EntityType<? extends MendingCrystal> type, Level level) { super(type, level); }

    MendingCrystal(MutantEnderDragon dragon, Vec3 at) {
        this(MutantExtra.MENDING_CRYSTAL.get(), dragon.level());
        this.dragon = dragon;
        setShowBottom(false);
        setPos(at);
    }

    boolean isFor(MutantEnderDragon dragon) { return this.dragon == dragon && !isRemoved(); }

    /** Not the usual one: that sets the ground on fire in the End. */
    @Override
    public void tick() {
        time++;
        if (level().isClientSide) return;
        if (dragon == null || !dragon.isAlive() || tickCount > LIFE) {
            discard();
            return;
        }
        setBeamTarget(dragon.blockPosition().above(2));
        if (tickCount % 10 == 0) dragon.heal(3);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide || isRemoved() || source.getEntity() != null && source.getEntity() == dragon) return false;
        discard();
        level().explode(null, getX(), getY() + 1, getZ(), 2.5F, Level.ExplosionInteraction.NONE);
        if (dragon != null) dragon.crystalBroken();
        return true;
    }

    @Override
    public boolean shouldBeSaved() { return false; }
}
