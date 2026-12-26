package io.github.mutantextra.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.level.Level;

/** Friends with everybody who raids villages, whatever happens. */
public abstract class MutantRaider extends MutantMob {
    protected MutantRaider(EntityType<? extends MutantRaider> type, Level level, Attack... attacks) { super(type, level, attacks); }

    @Override
    public boolean isAlliedTo(Entity e) { return e instanceof Raider || e instanceof Vex || e instanceof MutantRaider || super.isAlliedTo(e); }

    @Override
    public MobType getMobType() { return MobType.ILLAGER; } // which is how illagers know their own
}
