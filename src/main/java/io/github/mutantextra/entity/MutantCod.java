package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.animal.Cod;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;

/** King of a school that never leaves its side: it covers the king, dies for it and hunts for it. */
public class MutantCod extends MutantSwimmer {
    public static final int BITE = 0, SCHOOL = 1, RAM = 2, WHIRL = 3, STUNNED = 4, SUBJECTS = 6;
    private static final EntityDataAccessor<Integer> SCHOOL_SIZE = SynchedEntityData.defineId(MutantCod.class, EntityDataSerializers.INT);

    private final Set<LivingEntity> rammed = new HashSet<>();

    public MutantCod(EntityType<? extends MutantCod> type, Level level) {
        super(type, level, Cod.class, new Attack(26, 12, 0, 2.8), new Attack(50, 150, 4, 24), new Attack(46, 120, 5, 17), new Attack(70, 220, 0, 6), new Attack(60, 0, 0, -1));
        exposedIn(STUNNED);
        voice(SoundEvents.COD_AMBIENT, SoundEvents.COD_HURT, SoundEvents.COD_DEATH);
    }

    public static AttributeSupplier.Builder attributes() { return stats(150, 10, 0.36, 3); }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(SCHOOL_SIZE, SUBJECTS);
    }

    public int school() { return entityData.get(SCHOOL_SIZE); }

    @Override
    protected boolean canStart(int id, LivingEntity target) { return switch (id) { case SCHOOL -> school() > 2; case WHIRL -> school() > 3; default -> true; }; }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case BITE -> {
                if (tick < 9) face(target, 30);
                if (tick != 9) return;
                strike(ahead(2, 0.8), 2, 1, 0.4, 0.1);
                sound(SoundEvents.PHANTOM_BITE, 2, 0.7F);
            }
            case SCHOOL -> { // go and get it
                if (tick < 34) face(target, 15);
                if (tick < 12 || tick > 34 || tick % 4 != 0 || school() == 0) return;
                entityData.set(SCHOOL_SIZE, school() - 1);
                Shard fish = new Shard(MutantExtra.COD_DART.get(), level(), this).chase(target);
                fish.setPos(position().add(0, 1.2, 0));
                Vec3 d = forward().yRot((random.nextFloat() - 0.5F) * 2.4F).add(0, 0.25, 0);
                fish.shoot(d.x, d.y, d.z, 0.7F, 0);
                level().addFreshEntity(fish);
                sound(SoundEvents.COD_FLOP, 2, 1.2F);
            }
            case RAM -> {
                if (tick < 12) {
                    face(target, 30);
                    rammed.clear();
                    return;
                }
                if (tick > 36) return;
                ram(forward(), 0.95, rammed, 1.2F, 0.4, SoundEvents.PLAYER_ATTACK_KNOCKBACK);
                particles(ParticleTypes.BUBBLE, position().add(0, 1, 0), 8, 0.6, 0.1);
                if (tick > 15 && horizontalCollision) queueAttack(STUNNED);
            }
            case WHIRL -> {
                if (tick < 12 || tick > 60) return;
                Vec3 mid = position().add(0, 1, 0);
                for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(6), this::canStrike)) {
                    Vec3 in = mid.subtract(e.position()), round = new Vec3(-in.z, 0, in.x).normalize();
                    e.setDeltaMovement(e.getDeltaMovement().scale(0.6).add(in.normalize().scale(0.07)).add(round.scale(0.13)));
                    e.hurtMarked = true;
                    if (tick % 11 == 0 && gapTo(e) < 5) hit(e, 0.45F);
                }
                if (tick % 3 == 0) particles(isInWater() ? ParticleTypes.BUBBLE : ParticleTypes.SPLASH, mid, 24, 2.4, 0.2);
                if (tick % 12 == 0) sound(SoundEvents.PLAYER_SWIM, 3, 0.6F);
            }
            case STUNNED -> reel(tick, 60, 2.6);
            default -> {}
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        int cover = school();
        if (!super.hurt(source, source.getEntity() == null ? amount : amount * (1 - 0.08F * cover))) return false;
        if (level().isClientSide || cover == 0 || amount < 4 || source.getEntity() == null) return true;
        entityData.set(SCHOOL_SIZE, cover - 1); // one of them took it
        spawnAtLocation(Items.COD);
        particles(ParticleTypes.BUBBLE_POP, position().add(0, 1, 0), 10, 1, 0.1);
        return true;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide && isAlive() && tickCount % 80 == 0 && attack() == NONE && school() < SUBJECTS) entityData.set(SCHOOL_SIZE, school() + 1);
    }
}
