package io.github.mutantextra.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.ForgeEventFactory;

/** Friends with everybody who raids villages, whatever happens. */
public abstract class MutantRaider extends MutantMob {
    protected MutantRaider(EntityType<? extends MutantRaider> type, Level level, Attack... attacks) { super(type, level, attacks); }

    @Override
    public boolean isAlliedTo(Entity e) { return e instanceof Raider || e instanceof Vex || e instanceof MutantRaider || super.isAlliedTo(e); }

    @Override
    public MobType getMobType() { return MobType.ILLAGER; } // which is how illagers know their own

    /** Ordinary ones that leave again after a while. */
    protected void reinforce(EntityType<? extends Mob> type, int count) {
        if (level() instanceof ServerLevel server) for (int i = 0; i < count; i++) {
            Mob one = type.create(server);
            if (one == null) return;
            ForgeEventFactory.onFinalizeSpawn(one, server, server.getCurrentDifficultyAt(blockPosition()), MobSpawnType.MOB_SUMMONED, null, null);
            Brood.release(this, one, 2.2, 0.3);
        }
    }
}
