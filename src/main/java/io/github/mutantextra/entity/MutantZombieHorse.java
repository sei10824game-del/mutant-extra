package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.animal.horse.ZombieHorse;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;

/** Falls apart as it goes and does not mind. The head knows the way on its own. */
public class MutantZombieHorse extends MutantAnimal {
    public static final int STOMP = 0, GALLOP = 1, VOMIT = 2, HEAD = 3;
    private static final EntityDataAccessor<Boolean> HEADLESS = SynchedEntityData.defineId(MutantZombieHorse.class, EntityDataSerializers.BOOLEAN);

    private final Set<LivingEntity> rammed = new HashSet<>();
    private final Deque<Vec3> trail = new ArrayDeque<>();
    private int fresh;

    public MutantZombieHorse(EntityType<? extends MutantZombieHorse> type, Level level) {
        super(type, level, ZombieHorse.class, new Attack(36, 14, 0, 3.2), new Attack(66, 150, 4, 20), new Attack(48, 120, 0, 9), new Attack(84, 200, 4, 26));
        exposedIn(HEAD);
        voice(SoundEvents.ZOMBIE_HORSE_AMBIENT, SoundEvents.ZOMBIE_HORSE_HURT, SoundEvents.ZOMBIE_HORSE_DEATH);
    }

    public static AttributeSupplier.Builder attributes() { return stats(220, 12, 0.29, 3); }

    @Override
    public boolean requiresCustomPersistence() { return getSpawnType() != MobSpawnType.NATURAL; }

    @Override
    public MobType getMobType() { return MobType.UNDEAD; }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(HEADLESS, false);
    }

    public boolean isHeadless() { return entityData.get(HEADLESS); }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case STOMP -> {
                if (tick < 12) face(target, 20);
                if (tick != 18) return;
                strike(ahead(2.4, 0.5), 2.8, 1.1F, 0.6, 0.3, e -> e.addEffect(new MobEffectInstance(MobEffects.HUNGER, 160, 1), this));
                particles(ParticleTypes.ITEM_SLIME, ahead(2.2, 0.2), 30, 1, 0.1);
                sound(SoundEvents.SLIME_ATTACK, 2, 0.5F);
            }
            case GALLOP -> { // whatever it steps on is not healthy any more
                if (tick < 12) {
                    face(target, 25);
                    if (tick == 1) sound(SoundEvents.ZOMBIE_HORSE_AMBIENT, 4, 0.5F);
                    rammed.clear();
                    return;
                }
                if (tick > 56) return;
                face(target, 5);
                if (tick % 22 == 0) rammed.clear();
                ram(forward(), 0.8, rammed, 1, 0.45, SoundEvents.PLAYER_ATTACK_KNOCKBACK);
                if (tick % 2 == 0) {
                    trail.add(position());
                    if (trail.size() > 30) trail.remove();
                    fresh = 140;
                }
                if (tick % 3 == 0) sound(SoundEvents.HORSE_GALLOP, 2, 0.5F);
            }
            case VOMIT -> {
                if (tick < 36) face(target, 8);
                if (tick < 14 || tick > 38) return;
                Vec3 mouth = ahead(2.2, 2);
                if (level() instanceof ServerLevel server) for (int i = 0; i < 8; i++) {
                    Vec3 d = forward().yRot((random.nextFloat() - 0.5F) * 0.9F);
                    server.sendParticles(ParticleTypes.ITEM_SLIME, mouth.x, mouth.y, mouth.z, 0, d.x, -0.1, d.z, 0.9);
                    server.sendParticles(ParticleTypes.SNEEZE, mouth.x, mouth.y, mouth.z, 0, d.x, -0.1, d.z, 0.7);
                }
                if (tick % 11 != 5) return;
                sound(SoundEvents.PANDA_SNEEZE, 3, 0.4F);
                for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(8), this::canStrike)) {
                    Vec3 d = e.position().subtract(position());
                    if (new Vec3(d.x, 0, d.z).normalize().dot(forward()) < 0.75 || !hasLineOfSight(e) || !hit(e, 0.5F)) continue;
                    e.addEffect(new MobEffectInstance(MobEffects.HUNGER, 300, 2), this);
                    e.addEffect(new MobEffectInstance(MobEffects.POISON, 100), this);
                }
            }
            case HEAD -> {
                if (tick < 13) face(target, 20);
                if (tick == 13) {
                    entityData.set(HEADLESS, true);
                    Shard head = new Shard(MutantExtra.HORSE_HEAD.get(), level(), this).chase(target);
                    head.setPos(ahead(1.8, 2.4));
                    Vec3 d = forward().add(0, 0.35, 0);
                    head.shoot(d.x, d.y, d.z, 0.75F, 0);
                    level().addFreshEntity(head);
                    sound(SoundEvents.ZOMBIE_HORSE_DEATH, 4, 0.7F);
                    particles(ParticleTypes.ITEM_SLIME, ahead(1, 2.4), 30, 0.3, 0.2);
                }
                if (tick > 13 && tick < 72) { // it runs, but where to?
                    if (tick % 12 == 0) faceYaw(random.nextFloat() * 360, 120);
                    setDeltaMovement(getDeltaMovement().add(forward().scale(0.05)));
                    if (tick % 4 == 0) particles(ParticleTypes.ITEM_SLIME, ahead(0.8, 2.5), 5, 0.1, 0.1);
                }
                if (tick != 76) return;
                entityData.set(HEADLESS, false); // and a new one grows
                sound(SoundEvents.SLIME_BLOCK_PLACE, 3, 0.6F);
            }
            default -> {}
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || trail.isEmpty()) return;
        if (--fresh < 0 || !isAlive()) {
            trail.clear();
            return;
        }
        if (tickCount % 5 != 0) return;
        for (Vec3 at : trail) particles(ParticleTypes.ITEM_SLIME, at.add(0, 0.1, 0), 2, 0.6, 0);
        if (tickCount % 20 != 0) return;
        Set<LivingEntity> in = new HashSet<>();
        for (Vec3 at : trail) in.addAll(level().getEntitiesOfClass(LivingEntity.class, AABB.ofSize(at, 2.4, 1.6, 2.4), this::canStrike));
        for (LivingEntity e : in) if (hit(e, 0.2F)) e.addEffect(new MobEffectInstance(MobEffects.WITHER, 60), this);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) { return super.hurt(source, source.is(DamageTypeTags.IS_FIRE) ? amount * 1.5F : amount); }
}
