package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Carries artillery that needs winding up after every third salvo. Whoever disturbs it then makes the whole thing go off. */
public class MutantPillager extends MutantRaider {
    public static final int BOLT = 0, BARRAGE = 1, ROCKETS = 2, BUTT = 3, BANNER = 4, RELOAD = 5, JAMMED = 6;
    private static final int MAGAZINE = 3;
    private static final float BACKFIRE = 15, FUMBLE = 12;

    private int salvos;
    private float pain;

    public MutantPillager(EntityType<? extends MutantPillager> type, Level level) {
        super(type, level, new Attack(38, 50, 3, 32), new Attack(50, 90, 3, 22), new Attack(44, 130, 6, 26), new Attack(26, 40, 0, 3), new Attack(46, 1000, 2, 30), new Attack(74, 0, 0, -1), new Attack(70, 0, 0, -1));
    }

    public static AttributeSupplier.Builder attributes() { return stats(140, 9, 0.28, 3); }

    @Override
    protected double preferredGap() { return 9; }

    @Override
    protected boolean canStart(int id, LivingEntity target) { return id == BANNER ? getHealth() < getMaxHealth() * 0.75F : id == BUTT || salvos < MAGAZINE; }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        if (id <= ROCKETS && tick == 0) salvos++;
        Vec3 muzzle = ahead(2.2, 2);
        switch (id) {
            case BOLT -> { // keeps its aim for a moment: step aside now
                if (tick < 16) face(target, 30);
                if (tick == 4) sound(SoundEvents.CROSSBOW_LOADING_END, 2, 0.6F);
                if (tick != 20) return;
                shoot(MutantExtra.BALLISTA_BOLT.get(), muzzle, target, 0, 3, 0.4F);
                particles(ParticleTypes.CLOUD, muzzle, 10, 0.2, 0.1);
                sound(SoundEvents.CROSSBOW_SHOOT, 3, 0.4F);
                sound(SoundEvents.PISTON_EXTEND, 2, 0.6F);
            }
            case BARRAGE -> {
                face(target, 9);
                if (tick < 10 || tick > 38 || tick % 4 != 2) return;
                shoot(MutantExtra.QUARREL.get(), muzzle, target, 0, 2, 7);
                sound(SoundEvents.CROSSBOW_SHOOT, 2, 1.1F);
            }
            case ROCKETS -> {
                if (tick < 30) face(target, 15);
                if (tick != 12 && tick != 20 && tick != 28) return;
                Vec3 to = target == null ? ahead(10, 0) : target.position().add(target.getDeltaMovement().multiply(8, 0, 8)).add((random.nextDouble() - 0.5) * 2, 0, (random.nextDouble() - 0.5) * 2);
                Shard.lob(MutantExtra.ROCKET.get(), this, muzzle, to, 22);
                sound(SoundEvents.FIREWORK_ROCKET_LAUNCH, 3, 0.8F);
            }
            case BUTT -> {
                if (tick < 7) face(target, 30);
                if (tick == 8 && strike(ahead(2, 1.4), 2.1, 1, 1.1, 0.35) > 0) sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 2, 0.6F);
                if (tick == 13) setDeltaMovement(forward().scale(-1.2).add(0, 0.42, 0)); // back to where it is at its best
            }
            case BANNER -> {
                if (tick == 14) {
                    sound(SoundEvents.RAID_HORN.value(), 20, 1);
                    for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(20), e -> e == this || isAlliedTo(e))) {
                        e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 400));
                        e.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 400));
                        if (level() instanceof net.minecraft.server.level.ServerLevel server) server.sendParticles(ParticleTypes.ANGRY_VILLAGER, e.getX(), e.getY() + e.getBbHeight() + 0.3, e.getZ(), 3, 0.3, 0.1, 0.3, 0);
                    }
                }
                if (tick == 26) reinforce(EntityType.PILLAGER, 2);
            }
            case RELOAD -> {
                if (tick == 0) pain = 0;
                if (tick == 4) sound(SoundEvents.CROSSBOW_LOADING_START, 2, 0.6F);
                if (tick % 12 == 10 && tick < 60) sound(SoundEvents.CROSSBOW_LOADING_MIDDLE, 2, 0.6F + tick * 0.006F);
                if (tick == 62) {
                    salvos = 0;
                    sound(SoundEvents.CROSSBOW_LOADING_END, 2, 0.7F);
                }
            }
            case JAMMED -> {
                if (tick == 0) {
                    salvos = 0;
                    setHealth(Math.max(1, getHealth() - BACKFIRE));
                    particles(ParticleTypes.EXPLOSION, ahead(1, 1.8), 3, 0.5, 0);
                    particles(ParticleTypes.FIREWORK, ahead(1, 1.8), 50, 0.3, 0.2);
                    sound(SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, 3, 0.8F);
                    sound(SoundEvents.PILLAGER_HURT, 3, 0.5F);
                }
                if (tick % 5 == 0 && tick < 60) particles(ParticleTypes.SMOKE, ahead(0.8, 2.2), 8, 0.4, 0.02);
            }
            default -> {}
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        float before = getHealth();
        if (!super.hurt(source, attack() == JAMMED ? amount * 1.75F : amount)) return false;
        if (!level().isClientSide && isAlive() && attack() == RELOAD && (pain += before - getHealth()) >= FUMBLE) queueAttack(JAMMED);
        return true;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide && isAlive() && salvos >= MAGAZINE && attack() == NONE) queueAttack(RELOAD);
    }

    @Override
    protected SoundEvent getAmbientSound() { return SoundEvents.PILLAGER_AMBIENT; }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.PILLAGER_HURT; }

    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.PILLAGER_DEATH; }
}
