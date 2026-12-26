package io.github.mutantextra.entity;

import net.minecraft.world.entity.monster.ZombifiedPiglin;
import net.minecraft.world.entity.monster.AbstractIllager;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.event.entity.living.AnimalTameEvent;
import org.jetbrains.annotations.Nullable;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.MagmaCube;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingEvent;

/** The young of a mutant, or the pack it calls. They fight its target; slimes among them can hurt any mob, which ordinary slimes cannot: those only ever harm players and iron golems. */
public final class Brood {
    private static final String TAG = "mutantextra.brood"; // saved with the entity

    private Brood() {}

    private static final int PACK_LIFE = 1200;

    static boolean isYoung(Mob mob) { return mob.getTags().contains(TAG); }

    static void release(MutantMob mother, Mob young, double distance, double height) { release(mother, young, mother.getTarget(), distance, height); }

    public static void release(LivingEntity mother, Mob young, @Nullable LivingEntity target, double distance, double height) {
        Vec3 dir = new Vec3(1, 0, 0).yRot(mother.getRandom().nextFloat() * Mth.TWO_PI);
        young.moveTo(mother.getX() + dir.x * distance, mother.getY() + height, mother.getZ() + dir.z * distance, mother.getRandom().nextFloat() * 360, 0);
        young.setDeltaMovement(dir.x * 0.35, 0.4, dir.z * 0.35);
        young.setTarget(target);
        young.addTag(TAG);
        mother.level().addFreshEntity(young);
    }

    public static void onJoin(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide && event.getEntity() instanceof Slime slime && slime.getTags().contains(TAG)) slime.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(slime, AbstractVillager.class, true));
    }

    /** Called wolves that were given bones stay for good. */
    public static void onTame(AnimalTameEvent event) { event.getAnimal().removeTag(TAG); }

    public static void onTick(LivingEvent.LivingTickEvent event) {
        if (event.getEntity() instanceof Mob one && (one instanceof Animal || one instanceof IronGolem || one instanceof AbstractIllager || one instanceof ZombifiedPiglin) && one.tickCount > PACK_LIFE && one.level() instanceof ServerLevel level && isYoung(one)) { // the pack, the swarm, the guard or the raid goes home again
            level.sendParticles(ParticleTypes.POOF, one.getX(), one.getY() + 0.4, one.getZ(), 15, 0.3, 0.3, 0.3, 0.02);
            one.discard();
            return;
        }
        if (event.getEntity().level().isClientSide || !(event.getEntity() instanceof Slime slime) || !slime.getTags().contains(TAG) || !slime.isAlive() || slime.isNoAi()) return;
        LivingEntity attacker = slime.getLastHurtByMob();
        if (slime.getTarget() == null && attacker != null && attacker.isAlive() && slime.canAttack(attacker) && !slime.isAlliedTo(attacker)) slime.setTarget(attacker);
        float damage = (float) slime.getAttributeValue(Attributes.ATTACK_DAMAGE) + (slime instanceof MagmaCube ? 2 : 0);
        for (LivingEntity e : slime.level().getEntitiesOfClass(LivingEntity.class, slime.getBoundingBox().inflate(0.15), x -> MutantMob.isPrey(slime, x))) {
            if (e.hurt(slime.damageSources().mobAttack(slime), damage)) slime.playSound(SoundEvents.SLIME_ATTACK, 1, 1);
        }
    }
}
