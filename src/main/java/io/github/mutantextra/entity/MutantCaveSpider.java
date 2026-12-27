package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Smaller than the other one, and every bite makes the next one worse. */
public class MutantCaveSpider extends MutantArachnid {
    public static final int BITE = 0, FLURRY = 1, VENOM = 2, QUILLS = 3, DROP = 4, STUNNED = 5;

    public MutantCaveSpider(EntityType<? extends MutantCaveSpider> type, Level level) {
        super(type, level, new Attack(26, 10, 0, 2.6), new Attack(66, 110, 3, 14), new Attack(44, 80, 5, 20), new Attack(46, 140, 0, 7), new Attack(80, 180, 0, 16), new Attack(76, 0, 0, -1));
        exposedIn(STUNNED);
    }

    public static AttributeSupplier.Builder attributes() { return stats(120, 9, 0.36, 3); }

    @Override
    public float getVoicePitch() { return super.getVoicePitch() * 1.3F; }

    @Override
    protected boolean climbs() { return attack() != FLURRY && attack() != DROP; }

    /** A little stronger every time, as long as the last one has not worn off. */
    static void envenom(LivingEntity e, @Nullable Entity from) {
        MobEffectInstance old = e.getEffect(MobEffects.POISON);
        e.addEffect(new MobEffectInstance(MobEffects.POISON, 120, old == null ? 0 : Math.min(old.getAmplifier() + 1, 3)), from);
    }

    @Override
    protected boolean canStart(int id, LivingEntity target) { return id != FLURRY && id != DROP || onGround(); }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case BITE -> {
                if (tick < 7) face(target, 30);
                if (tick != 7) return;
                strike(ahead(1.8, 0.5), 1.9, 1, 0.2, 0.05, e -> envenom(e, this));
                sound(SoundEvents.SPIDER_AMBIENT, 2, 1.8F);
            }
            case FLURRY -> { // here, there, and gone
                int beat = tick % 20;
                if (beat < 7) face(target, 60);
                if (beat == 7 && tick < 60) {
                    jumpAt(target == null ? ahead(5, 0) : target.position().add(forward().scale(1.5)), 0.32);
                    sound(SoundEvents.SPIDER_STEP, 3, 0.6F);
                }
                if (beat > 8 && beat < 17 && tick % 3 == 0) strike(position().add(0, 0.5, 0), 2, 0.8F, 0.1, 0.05, e -> envenom(e, this));
            }
            case VENOM -> {
                if (tick < 28) face(target, 25);
                if (tick != 12 && tick != 20 && tick != 28) return;
                shoot(MutantExtra.VENOM.get(), ahead(1.2, 0.8), target, 0, 1.5F, 1.5F);
                sound(SoundEvents.LLAMA_SPIT, 3, 1.5F);
            }
            case QUILLS -> {
                if (tick == 4) sound(SoundEvents.SPIDER_HURT, 3, 0.7F);
                if (tick != 16 && tick != 27) return;
                for (int i = 0; i < 14; i++) {
                    Shard quill = new Shard(MutantExtra.VENOM_QUILL.get(), level(), this);
                    Vec3 d = Vec3.directionFromRotation(-4, i * 360 / 14F + tick);
                    quill.setPos(position().add(d.x * 0.8, 0.9, d.z * 0.8));
                    quill.shoot(d.x, d.y, d.z, 1.1F, 0);
                    level().addFreshEntity(quill);
                }
                sound(SoundEvents.TRIDENT_THROW, 3, 1.6F);
            }
            case DROP -> { // up on a thread, and down with it
                if (tick < 8) face(target, 30);
                if (tick == 8) sound(SoundEvents.SPIDER_AMBIENT, 4, 0.7F);
                if (tick >= 8 && tick < 52) {
                    Vec3 over = target == null ? position() : target.position();
                    double rise = tick < 22 ? 0.5 : 0;
                    setDeltaMovement(new Vec3(over.x - getX(), 0, over.z - getZ()).scale(tick < 46 ? 0.12 : 0).add(0, rise, 0));
                    hasImpulse = true;
                    if (tick % 2 == 0) for (int i = 1; i < 7; i++) particles(ParticleTypes.ITEM_SNOWBALL, position().add(0, 1 + i * 0.8, 0), 1, 0.02, 0);
                }
                if (tick >= 52) setDeltaMovement(0, -1.5, 0);
                if (tick < 53 || !onGround() && !isInWater()) return;
                strike(position().add(0, 0.4, 0), 3.2, 1.6F, 0.7, 0.4, e -> envenom(e, this));
                particles(ParticleTypes.ITEM_SLIME, position().add(0, 0.3, 0), 40, 1.4, 0.1);
                sound(SoundEvents.SPIDER_DEATH, 3, 1.6F);
                endAttack();
            }
            case STUNNED -> reel(tick, 76, 1.4);
            default -> {}
        }
    }

    /** A good hit cuts the thread. */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        float before = getHealth();
        if (!super.hurt(source, amount)) return false;
        if (!level().isClientSide && isAlive() && attack() == DROP && !onGround() && before - getHealth() >= 6) queueAttack(STUNNED);
        return true;
    }

    @Override
    public boolean causeFallDamage(float distance, float power, DamageSource source) { return false; }
}
