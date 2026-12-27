package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Two humps full of water and all the time in the world. Whoever wants it dead has to waste one or the other. */
public class MutantCamel extends MutantAnimal {
    public static final int SLAM = 0, DASH = 1, SPIT = 2, SANDSTORM = 3, DRINK = 4, WINDED = 5;
    private static final EntityDataAccessor<Integer> HUMPS = SynchedEntityData.defineId(MutantCamel.class, EntityDataSerializers.INT);

    private final Set<LivingEntity> rammed = new HashSet<>();
    private float leak;

    public MutantCamel(EntityType<? extends MutantCamel> type, Level level) {
        super(type, level, Camel.class, new Attack(38, 14, 0, 3.6), new Attack(54, 130, 5, 20), new Attack(44, 80, 4, 20), new Attack(84, 260, 0, 9), new Attack(64, 200, 0, 60), new Attack(70, 0, 0, -1));
        exposedIn(WINDED);
        voice(SoundEvents.CAMEL_AMBIENT, SoundEvents.CAMEL_HURT, SoundEvents.CAMEL_DEATH);
        setMaxUpStep(1.5F);
    }

    public static AttributeSupplier.Builder attributes() { return stats(230, 13, 0.27, 5); }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(HUMPS, 2);
    }

    /** How many of them still hold water. */
    public int humps() { return entityData.get(HUMPS); }

    @Override
    protected boolean canStart(int id, LivingEntity target) { return id != DRINK || humps() > 0 && getHealth() < getMaxHealth() * 0.6F; }

    @Override
    protected int choose(List<Integer> usable) { return usable.contains(DRINK) ? DRINK : super.choose(usable); }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case SLAM -> { // that neck is good for more than looking down on people
                if (tick < 12) face(target, 20);
                if (tick != 16) return;
                strike(ahead(3, 0.6), 2.4, 1.2F, 0.7, 0.3);
                particles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SAND.defaultBlockState()), ahead(3, 0.2), 50, 0.9, 0.1);
                sound(SoundEvents.GENERIC_EXPLODE, 1, 1.2F);
            }
            case DASH -> {
                if (tick < 14) {
                    face(target, 25);
                    if (tick == 1) sound(SoundEvents.CAMEL_DASH_READY, 3, 0.7F);
                    rammed.clear();
                    return;
                }
                if (tick == 14) sound(SoundEvents.CAMEL_DASH, 3, 0.7F);
                if (tick < 28) {
                    ram(forward(), 1.25, rammed, 1.2F, 0.6, SoundEvents.PLAYER_ATTACK_KNOCKBACK);
                    particles(ParticleTypes.POOF, position().add(0, 0.2, 0), 5, 0.8, 0.04);
                }
                if (tick == 30 && rammed.isEmpty()) queueAttack(WINDED); // all that for nothing
            }
            case SPIT -> {
                if (tick < 20) face(target, 20);
                if (tick != 20) return;
                for (int i = -1; i <= 1; i++) Shard.lob(MutantExtra.SAND_SPIT.get(), this, ahead(2.2, 3.1), (target == null ? ahead(9, 0) : target.position()).add(forward().yRot(Mth.HALF_PI).scale(i * 2.2)), 16);
                sound(SoundEvents.LLAMA_SPIT, 4, 0.5F);
            }
            case SANDSTORM -> {
                if (tick < 14 || tick > 70) return;
                if (level() instanceof ServerLevel server) for (int i = 0; i < 14; i++) {
                    Vec3 at = new Vec3(1, 0, 0).yRot(tick * 0.35F + i * 0.9F).scale(1.5 + random.nextDouble() * 5.5), turn = at.yRot(-Mth.HALF_PI).normalize();
                    server.sendParticles(new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState()), getX() + at.x, getY() + 0.3 + random.nextDouble() * 3, getZ() + at.z, 0, turn.x, 0.1, turn.z, 1);
                    if (i % 3 == 0) server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SAND.defaultBlockState()), getX() + at.x, getY() + 0.3 + random.nextDouble() * 2.5, getZ() + at.z, 1, 0.2, 0.2, 0.2, 0.2);
                }
                if (tick % 8 == 0) sound(SoundEvents.SAND_BREAK, 3, 0.5F);
                if (tick % 11 != 4) return;
                for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(7), this::canStrike)) {
                    if (e.distanceTo(this) > 8 || !hit(e, 0.35F)) continue;
                    push(e, position().subtract(e.position()).yRot(1), 0.45, 0.12); // round and round instead of out
                    e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60), this);
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1), this);
                }
            }
            case DRINK -> {
                if (tick == 0) leak = 0;
                if (tick > 12 && tick < 54 && tick % 6 == 0) {
                    heal(6);
                    sound(SoundEvents.GENERIC_DRINK, 3, 0.5F);
                    particles(ParticleTypes.SPLASH, position().add(0, 3.6, 0), 12, 0.6, 0.1);
                }
                if (tick == 56) entityData.set(HUMPS, humps() - 1);
            }
            case WINDED -> reel(tick, 70, 3.6);
            default -> {}
        }
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return attack() == SANDSTORM && source.is(DamageTypeTags.IS_PROJECTILE) || super.isInvulnerableTo(source); // nothing gets through all that sand
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        float before = getHealth();
        if (!super.hurt(source, amount)) return false;
        if (level().isClientSide || !isAlive() || attack() != DRINK || (leak += before - getHealth()) < 15) return true;
        entityData.set(HUMPS, humps() - 1); // sprang a leak
        particles(ParticleTypes.SPLASH, position().add(0, 3.4, 0), 120, 1.2, 0.3);
        sound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 2, 1);
        queueAttack(WINDED);
        return true;
    }

    @Override
    public boolean causeFallDamage(float distance, float power, DamageSource source) { return super.causeFallDamage(distance - 6, power, source); }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putByte("Humps", (byte) humps());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Humps")) entityData.set(HUMPS, Mth.clamp(tag.getByte("Humps"), 0, 2));
    }
}
