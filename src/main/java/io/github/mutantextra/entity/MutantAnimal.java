package io.github.mutantextra.entity;

import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.animal.AbstractGolem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;

import java.util.EnumSet;

/** Mutants that live among ordinary animals. They keep to themselves until somebody hurts them or one of their herd, and never strike bystanders. */
public abstract class MutantAnimal extends MutantMob {
    private final Class<? extends Mob> kin;

    protected MutantAnimal(EntityType<? extends MutantAnimal> type, Level level, Class<? extends Mob> kin, Attack... attacks) {
        super(type, level, attacks);
        this.kin = kin;
    }

    @Override
    protected void addTargetGoals() {
        targetSelector.addGoal(2, new HurtByTargetGoal(this));
        targetSelector.addGoal(3, new DefendHerdGoal());
    }

    @Override
    public boolean canStrike(Entity e) {
        return e instanceof LivingEntity && e != this && e.isAlive() && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(e) && !isAlliedTo(e) && (e == getTarget() || e instanceof Mob mob && mob.getTarget() == this);
    }

    @Override
    public boolean isAlliedTo(Entity e) { return kin.isInstance(e) && e != getTarget() && e != getLastHurtByMob() || e.getClass() == getClass() || super.isAlliedTo(e); }

    @Override
    public boolean requiresCustomPersistence() { return true; } // like the herd around it

    @Override
    protected boolean shouldDespawnInPeaceful() { return false; }

    @Override
    public boolean isPreventingPlayerRest(Player player) { return getTarget() == player; }

    /** Nobody but monsters has to fear it right now; what the village does to outsiders is no business of its golems. */
    protected boolean isHarmless() { return getTarget() == null || getTarget() instanceof Enemy || MutantVillager.isVillageFolk(this) && !MutantVillager.isVillageFolk(getTarget()); }

    /** Golems go for every monster, and by class these are monsters. */
    public static void onTarget(LivingChangeTargetEvent event) {
        if (event.getEntity() instanceof AbstractGolem && event.getNewTarget() instanceof MutantAnimal animal && animal.isHarmless()) event.setCanceled(true);
    }

    /** Takes on whoever hurt an animal of its kind nearby. */
    private class DefendHerdGoal extends TargetGoal {
        private LivingEntity attacker;

        DefendHerdGoal() {
            super(MutantAnimal.this, false);
            setFlags(EnumSet.of(Goal.Flag.TARGET));
        }

        @Override
        public boolean canUse() {
            if (random.nextInt(reducedTickDelay(10)) != 0) return false;
            for (Mob one : level().getEntitiesOfClass(kin, getBoundingBox().inflate(16, 6, 16))) {
                attacker = one.getLastHurtByMob();
                if (attacker != null && one.tickCount - one.getLastHurtByMobTimestamp() < 60 && canAttack(attacker, net.minecraft.world.entity.ai.targeting.TargetingConditions.DEFAULT) && !isAlliedTo(attacker)) return true;
            }
            return false;
        }

        @Override
        public void start() {
            setTarget(attacker);
            super.start();
        }
    }

    /** Monsters shun the light, which would also keep them from ever spawning by day. */
    @Override
    public float getWalkTargetValue(net.minecraft.core.BlockPos pos, net.minecraft.world.level.LevelReader level) { return 0; }
}
