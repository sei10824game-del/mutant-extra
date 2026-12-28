package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Four of them are not there. Hitting the one that is, is the whole trick. */
public class MutantIllusioner extends MutantRaider {
    public static final int SLASH = 0, VOLLEY = 1, RAIN = 2, DAZZLE = 3, MIRROR = 4, STUNNED = 5;
    private static final int IMAGES = 4, IMAGE_LIFE = 400;
    private static final EntityDataAccessor<Boolean> IMAGE = SynchedEntityData.defineId(MutantIllusioner.class, EntityDataSerializers.BOOLEAN);

    /** Whose image this is; nobody's for the real one. */
    @Nullable
    private MutantIllusioner original;

    public MutantIllusioner(EntityType<? extends MutantIllusioner> type, Level level) {
        super(type, level, new Attack(30, 20, 0, 2.8), new Attack(48, 40, 3, 24), new Attack(70, 150, 5, 22), new Attack(44, 220, 0, 16), new Attack(40, 280, 0, 24), new Attack(76, 0, 0, -1));
        exposedIn(STUNNED);
        voice(SoundEvents.ILLUSIONER_AMBIENT, SoundEvents.ILLUSIONER_HURT, SoundEvents.ILLUSIONER_DEATH);
    }

    public static AttributeSupplier.Builder attributes() { return stats(180, 11, 0.33, 4); }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(IMAGE, false);
    }

    public boolean isImage() { return entityData.get(IMAGE); }

    public List<MutantIllusioner> images() { return level().getEntitiesOfClass(MutantIllusioner.class, getBoundingBox().inflate(40), i -> i.original == this && i.isAlive()); }

    @Override
    protected double preferredGap() { return 9; }

    @Override
    protected boolean canStart(int id, LivingEntity target) { return isImage() ? id == VOLLEY : id != MIRROR || images().isEmpty(); }

    @Override
    protected int choose(List<Integer> usable) { return usable.contains(MIRROR) ? MIRROR : super.choose(usable); }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case SLASH -> {
                if (tick < 9) face(target, 30);
                if (tick != 10) return;
                strike(ahead(1.8, 1.2), 2.1, 1, 1.4, 0.3);
                sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2, 1);
                hop(forward().scale(-0.9), 0.35); // and away again
            }
            case VOLLEY -> { // always moving, like all of his kind that are any good with a bow
                face(target, 30);
                if (tick % 13 == 2) hop(forward().yRot(random.nextBoolean() ? Mth.HALF_PI : -Mth.HALF_PI).scale(0.55), 0.1);
                if (tick != 12 && tick != 25 && tick != 38) return;
                sound(SoundEvents.SKELETON_SHOOT, 2, 0.9F);
                if (!isImage()) for (int i = -1; i <= 1; i++) shoot(MutantExtra.STAR_ARROW.get(), ahead(0.8, 1.6), target, i * 0.12F, 1.7F, 1.5F);
            }
            case RAIN -> {
                if (tick < 20) face(target, 20);
                if (tick == 4) sound(SoundEvents.ILLUSIONER_CAST_SPELL, 4, 0.8F);
                if (tick < 20 || tick > 58 || tick % 2 != 0) return;
                Vec3 at = target == null ? ahead(8, 0) : target.position();
                Shard arrow = new Shard(MutantExtra.STAR_ARROW.get(), level(), this);
                double spread = tick % 8 == 0 ? 0 : 1.6; // some of them are meant
                arrow.setPos(at.x + random.nextGaussian() * spread, at.y + 9, at.z + random.nextGaussian() * spread);
                arrow.shoot(0, -1, 0, 0.9F, 2);
                level().addFreshEntity(arrow);
                if (tick % 6 == 0) sound(SoundEvents.ARROW_SHOOT, 2, 1.4F);
            }
            case DAZZLE -> {
                if (tick < 20) face(target, 20);
                if (tick == 4) sound(SoundEvents.ILLUSIONER_PREPARE_BLINDNESS, 4, 1);
                if (tick != 22) return;
                particles(ParticleTypes.FLASH, ahead(1.4, 2), 1, 0, 0);
                sound(SoundEvents.ILLUSIONER_CAST_SPELL, 5, 1.3F);
                for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(16), this::canStrike)) {
                    if (!hasLineOfSight(e) || !hit(e, 0.4F)) continue;
                    e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 160), this);
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1), this);
                }
            }
            case MIRROR -> {
                if (tick == 2) sound(SoundEvents.ILLUSIONER_PREPARE_MIRROR, 4, 1);
                if (tick < 18) particles(ParticleTypes.ENCHANTED_HIT, position().add(0, 1.3, 0), 6, 0.7, 0.3);
                if (tick == 18 && level() instanceof ServerLevel server) scatter(server, target);
            }
            case STUNNED -> reel(tick, 76, 2.6);
            default -> {}
        }
    }

    /** Not off a cliff, though. */
    private void hop(Vec3 way, double lift) {
        Vec3 to = position().add(way.scale(5));
        if (!Double.isNaN(footing(to))) setDeltaMovement(way.add(0, lift, 0));
    }

    /** Ground about as high as its own, or NaN. */
    private double footing(Vec3 at) {
        double y = Spike.floor(level(), at.x, at.y, at.z);
        return Math.abs(y - getY()) < 1.6 ? y : Double.NaN;
    }

    /** Somewhere in a circle, and so are the others. */
    private void scatter(ServerLevel server, @Nullable LivingEntity target) {
        Vec3 around = target == null ? position() : target.position();
        float turn = random.nextFloat() * Mth.TWO_PI;
        int own = random.nextInt(IMAGES + 1);
        sound(SoundEvents.ILLUSIONER_MIRROR_MOVE, 5, 1);
        for (int i = 0; i <= IMAGES; i++) {
            Vec3 at = around.add(new Vec3(7.5, 0, 0).yRot(turn + i * Mth.TWO_PI / (IMAGES + 1)));
            double y = footing(at);
            if (Double.isNaN(y) || !level().noCollision(this, getDimensions(getPose()).makeBoundingBox(at.x, y, at.z)) || target != null && level().clip(
                    new ClipContext(new Vec3(at.x, y + getEyeHeight(), at.z), target.getEyePosition(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() != HitResult.Type.MISS) at = i == own ? position() : null;
            else at = new Vec3(at.x, y, at.z);
            if (at == null) continue;
            MutantIllusioner one = i == own ? this : MutantExtra.ILLUSIONER.get().create(server);
            one.moveTo(at.x, at.y, at.z, getYRot(), 0);
            one.face(target, 360);
            particles(ParticleTypes.CLOUD, at.add(0, 1.2, 0), 20, 0.5, 0.05);
            if (one == this) continue;
            one.entityData.set(IMAGE, true);
            one.original = this;
            one.setHealth(getHealth()); // nothing gives it away
            one.setTarget(target);
            one.setCustomName(getCustomName());
            server.addFreshEntity(one);
        }
    }

    private void burst() {
        particles(ParticleTypes.CLOUD, position().add(0, 1.2, 0), 30, 0.5, 0.08);
        particles(ParticleTypes.ENCHANTED_HIT, position().add(0, 1.2, 0), 30, 0.5, 0.3);
        sound(SoundEvents.GLASS_BREAK, 2, 1.3F);
        discard();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (isImage()) {
            if (!level().isClientSide && isAlive() && !(source.getEntity() instanceof MutantIllusioner)) burst();
            return false;
        }
        List<MutantIllusioner> images = level().isClientSide ? List.of() : images();
        if (!super.hurt(source, amount)) return false;
        images.forEach(MutantIllusioner::burst);
        if (!images.isEmpty() && isAlive()) queueAttack(STUNNED); // found out
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && isImage() && (original == null || !original.isAlive() || tickCount > IMAGE_LIFE)) burst();
    }

    @Override
    public boolean shouldBeSaved() { return !isImage() && super.shouldBeSaved(); }

    @Override
    protected boolean shouldDropLoot() { return !isImage() && super.shouldDropLoot(); }
}
