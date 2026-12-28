package io.github.mutantextra.entity;

import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** The two everybody should know about: with a bar at the top of the screen. */
public abstract class MutantBoss extends MutantMob {
    private final ServerBossEvent bar;

    protected MutantBoss(EntityType<? extends MutantBoss> type, Level level, BossEvent.BossBarColor color, Attack... attacks) {
        super(type, level, attacks);
        bar = new ServerBossEvent(getDisplayName(), color, BossEvent.BossBarOverlay.NOTCHED_10);
        xpReward = 200;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        bar.setProgress(getHealth() / getMaxHealth());
        bar.setName(getDisplayName());
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        bar.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        bar.removePlayer(player);
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        bar.setProgress(0);
    }

    /** A fight that has begun is not over because somebody ran away. */
    @Override
    public boolean removeWhenFarAway(double distance) { return getHealth() == getMaxHealth() && super.removeWhenFarAway(distance); }

    @Override
    public boolean canChangeDimensions() { return false; }

    @Override
    protected boolean canRide(Entity vehicle) { return false; }
}
