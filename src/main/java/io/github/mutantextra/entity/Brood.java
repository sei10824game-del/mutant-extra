package io.github.mutantextra.entity;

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

/** The young of a mutant. They fight its target; slimes among them can hurt any mob, which ordinary slimes cannot: those only ever harm players and iron golems. */
public final class Brood {
    private static final String TAG = "mutantextra.brood"; // saved with the entity

    private Brood() {}

    static void release(MutantMob mother, Mob young, double distance, double height) {
        Vec3 dir = new Vec3(1, 0, 0).yRot(mother.getRandom().nextFloat() * Mth.TWO_PI);
        young.moveTo(mother.getX() + dir.x * distance, mother.getY() + height, mother.getZ() + dir.z * distance, mother.getRandom().nextFloat() * 360, 0);
        young.setDeltaMovement(dir.x * 0.35, 0.4, dir.z * 0.35);
        young.setTarget(mother.getTarget());
        young.addTag(TAG);
        mother.level().addFreshEntity(young);
    }

    public static void onJoin(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide && event.getEntity() instanceof Slime slime && slime.getTags().contains(TAG)) slime.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(slime, AbstractVillager.class, true));
    }

    public static void onTick(LivingEvent.LivingTickEvent event) {
        if (event.getEntity().level().isClientSide || !(event.getEntity() instanceof Slime slime) || !slime.getTags().contains(TAG) || !slime.isAlive() || slime.isNoAi()) return;
        LivingEntity attacker = slime.getLastHurtByMob();
        if (slime.getTarget() == null && attacker != null && attacker.isAlive() && slime.canAttack(attacker) && !slime.isAlliedTo(attacker)) slime.setTarget(attacker);
        float damage = (float) slime.getAttributeValue(Attributes.ATTACK_DAMAGE) + (slime instanceof MagmaCube ? 2 : 0);
        for (LivingEntity e : slime.level().getEntitiesOfClass(LivingEntity.class, slime.getBoundingBox().inflate(0.15), x -> MutantMob.isPrey(slime, x))) {
            if (e.hurt(slime.damageSources().mobAttack(slime), damage)) slime.playSound(SoundEvents.SLIME_ATTACK, 1, 1);
        }
    }
}
