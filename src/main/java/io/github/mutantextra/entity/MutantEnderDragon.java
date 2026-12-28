package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Of the kind that never got a fountain of its own. The crystals mend it, and break it. */
public class MutantEnderDragon extends MutantBoss {
    public static final int BITE = 0, TAIL = 1, BREATH = 2, FIRE = 3, DIVE = 4, CRYSTALS = 5, GUST = 6, STUNNED = 7;
    private static final int ALOFT = 40, DOWN = 70;
    private static final float BACKLASH = 40;

    private final Set<LivingEntity> rammed = new HashSet<>();
    private Vec3 dir = Vec3.ZERO;

    public MutantEnderDragon(EntityType<? extends MutantEnderDragon> type, Level level) {
        super(type, level, BossEvent.BossBarColor.PURPLE, new Attack(32, 20, 0, 5), new Attack(40, 70, 0, 6), new Attack(72, 140, 2, 13), new Attack(64, 110, 8, 36), new Attack(80, 210, 7, 40), new Attack(60, 700, 0, 40), new Attack(50, 160, 0, 9), new Attack(120, 0, 0, -1));
        exposedIn(STUNNED);
        voice(SoundEvents.ENDER_DRAGON_AMBIENT, SoundEvents.ENDER_DRAGON_HURT, SoundEvents.ENDER_DRAGON_DEATH);
        setMaxUpStep(2);
    }

    public static AttributeSupplier.Builder attributes() { return stats(800, 20, 0.33, 10); }

    @Override
    public float bulk() { return 1.6F; }

    public List<MendingCrystal> crystals() { return level().getEntitiesOfClass(MendingCrystal.class, getBoundingBox().inflate(48), c -> c.isFor(this)); }

    @Override
    protected boolean canStart(int id, LivingEntity target) { return id != CRYSTALS || getHealth() < getMaxHealth() * 0.7F && crystals().isEmpty(); }

    @Override
    protected int choose(List<Integer> usable) { return usable.contains(CRYSTALS) ? CRYSTALS : super.choose(usable); }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case BITE -> {
                if (tick < 9) face(target, 20);
                if (tick != 10) return;
                strike(ahead(4.6, 1.8), 2.8, 1, 1, 0.3);
                sound(SoundEvents.EVOKER_FANGS_ATTACK, 4, 0.5F);
            }
            case TAIL -> { // all the way round
                if (tick == 4) sound(SoundEvents.ENDER_DRAGON_FLAP, 4, 0.6F);
                if (tick != 16) return;
                for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(6, 0, 6), this::canStrike)) if (hit(e, 0.8F)) push(e, e.position().subtract(position()), 1.8, 0.45);
                for (int i = 0; i < 20; i++) particles(ParticleTypes.SWEEP_ATTACK, position().add(new Vec3(6.5, 0.8, 0).yRot(i * 0.314F)), 1, 0.1, 0);
                sound(SoundEvents.PLAYER_ATTACK_SWEEP, 5, 0.4F);
            }
            case BREATH -> {
                if (tick < 58) face(target, tick < 16 ? 15 : 3);
                if (tick == 6) sound(SoundEvents.ENDER_DRAGON_GROWL, 5, 1.2F);
                if (tick < 18 || tick > 58) return;
                Vec3 mouth = ahead(5.5, 2.6);
                for (int i = 0; i < 8; i++) {
                    double far = 1 + random.nextDouble() * 11;
                    particles(ParticleTypes.DRAGON_BREATH, mouth.add(forward().yRot((random.nextFloat() - 0.5F) * 0.7F).scale(far)).add(0, -far * 0.18, 0), 2, 0.25, 0.02);
                }
                if (tick % 10 == 8) sound(SoundEvents.FIRECHARGE_USE, 4, 0.5F);
                if (tick % 11 == 9) for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, new AABB(ahead(9, 1), ahead(9, 1)).inflate(9, 4, 9), this::canStrike)) {
                    Vec3 d = e.position().subtract(ahead(2, 0));
                    if (d.horizontalDistance() < 16 && new Vec3(d.x, 0, d.z).normalize().dot(forward()) > 0.9) e.hurt(damageSources().indirectMagic(this, this), 9);
                }
                if (tick == 30 || tick == 44) cloud(level(), ahead(tick == 30 ? 9 : 13, 0), this);
            }
            case FIRE -> {
                if (tick < 44) face(target, 15);
                if (tick != 18 && tick != 30 && tick != 42) return;
                Shard.lob(MutantExtra.DRAGON_FIRE.get(), this, ahead(5.5, 3), target == null ? ahead(18, 0) : target.position().add(target.getDeltaMovement().multiply(14, 0, 14)), 22);
                sound(SoundEvents.ENDER_DRAGON_SHOOT, 5, 0.8F);
            }
            case DIVE -> dive(tick, target);
            case CRYSTALS -> {
                if (tick == 6) sound(SoundEvents.ENDER_DRAGON_GROWL, 8, 0.6F);
                if (tick != 28) return;
                float turn = random.nextFloat() * Mth.TWO_PI;
                for (int i = 0; i < 3; i++) for (double r = 9; r > 2; r -= 2) { // nearer when there is no ground further out
                    Vec3 at = position().add(new Vec3(r, 0, 0).yRot(turn + i * 2.094F));
                    double y = Spike.floor(level(), at.x, at.y, at.z);
                    if (Double.isNaN(y)) continue;
                    level().addFreshEntity(new MendingCrystal(this, new Vec3(at.x, y, at.z)));
                    particles(ParticleTypes.REVERSE_PORTAL, new Vec3(at.x, y + 1, at.z), 60, 0.5, 0.2);
                    break;
                }
                sound(SoundEvents.END_PORTAL_FRAME_FILL, 5, 0.5F);
            }
            case GUST -> {
                if (tick != 14 && tick != 26 && tick != 38) return;
                sound(SoundEvents.ENDER_DRAGON_FLAP, 5, 0.6F);
                for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(10, 3, 10), this::canStrike)) {
                    hit(e, 0.25F);
                    push(e, e.position().subtract(position()), 1.1, 0.35);
                }
                for (int i = 0; i < 24; i++) particles(ParticleTypes.CLOUD, position().add(new Vec3(4 + random.nextDouble() * 5, 0.3, 0).yRot(i * 0.262F)), 1, 0.3, 0.12);
            }
            case STUNNED -> reel(tick, 120, 4.5);
            default -> {}
        }
    }

    private void dive(int tick, @Nullable LivingEntity target) {
        if (tick < ALOFT) {
            if (tick == 2) sound(SoundEvents.ENDER_DRAGON_GROWL, 6, 0.9F);
            if (tick % 9 == 3) sound(SoundEvents.ENDER_DRAGON_FLAP, 5, 0.7F);
            setDeltaMovement(0, tick < 5 ? 0 : tick < 26 ? 0.42 : 0.01, 0);
            hasImpulse = true;
            face(target, 15);
            return;
        }
        if (tick == ALOFT) {
            rammed.clear();
            dir = (target == null ? ahead(12, -8) : target.position()).subtract(position()).normalize();
        }
        if (dir == Vec3.ZERO || tick > DOWN) return;
        setDeltaMovement(0, dir.y * 1.25, 0);
        ram(dir, 1.25, rammed, 1.4F, 0.7, SoundEvents.GENERIC_EXPLODE);
        particles(ParticleTypes.DRAGON_BREATH, position().add(0, 1, 0), 6, 1.4, 0.03);
        if (!onGround() && !horizontalCollision && tick < DOWN) return;
        dir = Vec3.ZERO; // down
        setDeltaMovement(Vec3.ZERO);
        strike(position().add(0, 0.6, 0), 5.5, 1, 1.2, 0.7);
        particles(new BlockParticleOption(ParticleTypes.BLOCK, getBlockStateOn()), position(), 200, 2.6, 0.3);
        sound(SoundEvents.GENERIC_EXPLODE, 5, 0.5F);
    }

    /** What is left of its breath. */
    static void cloud(Level level, Vec3 at, @Nullable LivingEntity owner) {
        AreaEffectCloud cloud = new AreaEffectCloud(level, at.x, at.y, at.z);
        cloud.setOwner(owner);
        cloud.setParticle(ParticleTypes.DRAGON_BREATH);
        cloud.setRadius(3);
        cloud.setDuration(110);
        cloud.setRadiusPerTick(-0.01F);
        cloud.addEffect(new MobEffectInstance(MobEffects.HARM, 1, 0));
        level.addFreshEntity(cloud);
    }

    /** They hang together, for better or worse. */
    void crystalBroken() {
        if (level().isClientSide || !isAlive()) return;
        setHealth(Math.max(1, getHealth() - BACKLASH));
        sound(SoundEvents.ENDER_DRAGON_HURT, 6, 0.7F);
        particles(ParticleTypes.REVERSE_PORTAL, position().add(0, 2.5, 0), 80, 1.6, 0.3);
        if (crystals().isEmpty()) queueAttack(STUNNED);
    }

    /** Its own breath does not bother it. */
    @Override
    public boolean isInvulnerableTo(DamageSource source) { return source.getEntity() == this || source.is(DamageTypeTags.IS_DROWNING) || super.isInvulnerableTo(source); }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) { return false; }

    @Override
    public boolean fireImmune() { return true; }

    @Override
    public boolean causeFallDamage(float distance, float power, DamageSource source) { return false; }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) { playSound(SoundEvents.RAVAGER_STEP, 3, 0.5F); }
}
