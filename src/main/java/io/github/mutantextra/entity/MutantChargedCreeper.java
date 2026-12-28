package io.github.mutantextra.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Lightning struck it once and never left. Unlike the small ones it survives its own explosions. */
public class MutantChargedCreeper extends MutantMob {
    public static final int SHOCK = 0, ARC = 1, FENCE = 2, BLINK = 3, OVERLOAD = 4, STUNNED = 5;
    private static final float FUSE = 25;
    private final List<StormRod> rods = new ArrayList<>();
    private Vec3 mark = Vec3.ZERO;
    private float taken;

    public MutantChargedCreeper(EntityType<? extends MutantChargedCreeper> type, Level level) {
        super(type, level, new Attack(20, 10, 0, 2.6), new Attack(40, 70, 3, 18), new Attack(34, 260, 3, 14), new Attack(44, 110, 6, 24), new Attack(66, 320, 0, 12), new Attack(80, 0, 0, -1));
        exposedIn(STUNNED);
        voice(null, SoundEvents.CREEPER_HURT, SoundEvents.CREEPER_DEATH);
    }

    public static AttributeSupplier.Builder attributes() { return stats(230, 9, 0.3, 4); }

    @Override
    protected boolean canStart(int id, LivingEntity target) {
        return switch (id) {
            case FENCE -> rods.isEmpty();
            case OVERLOAD -> getHealth() < getMaxHealth() * 0.6F;
            default -> true;
        };
    }

    @Override
    protected int choose(List<Integer> usable) { return usable.contains(OVERLOAD) ? OVERLOAD : super.choose(usable); }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case SHOCK -> {
                if (tick < 9) face(target, 30);
                if (tick != 9) return;
                if (strike(ahead(1.8, 1.6), 2, 1, 1.2, 0.3, e -> spark(ahead(0.8, 2.6), e.getBoundingBox().getCenter())) > 0) sound(SoundEvents.TRIDENT_THUNDER, 1, 1.8F);
                sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2, 0.6F);
            }
            case ARC -> { // jumps on to whoever stands close to the victim; no use against somebody behind a wall
                if (tick < 20) {
                    face(target, 20);
                    if (tick % 3 == 0) particles(ParticleTypes.ELECTRIC_SPARK, ahead(0.2, 4), 6, 0.4, 0.2);
                    if (tick == 2) sound(SoundEvents.TRIDENT_RIPTIDE_1, 3, 1.6F);
                }
                if (tick != 20) return;
                sound(SoundEvents.LIGHTNING_BOLT_IMPACT, 3, 1.4F);
                Vec3 from = ahead(0.2, 4);
                Set<LivingEntity> struck = new HashSet<>();
                for (LivingEntity e = target != null && hasLineOfSight(target) ? target : null; e != null && struck.size() < 5; ) {
                    LivingEntity here = e;
                    struck.add(here);
                    spark(from, from = here.getBoundingBox().getCenter());
                    hit(here, struck.size() == 1 ? 1.3F : 0.9F);
                    e = level().getEntitiesOfClass(LivingEntity.class, here.getBoundingBox().inflate(6), x -> !struck.contains(x) && canStrike(x) && here.hasLineOfSight(x)).stream().min(Comparator.comparingDouble(here::distanceToSqr)).orElse(null);
                }
            }
            case FENCE -> { // three rods around the victim, and what flows between them
                if (tick < 14) face(target, 20);
                if (tick != 14) return;
                Vec3 around = target == null ? ahead(6, 0) : target.position();
                float turn = random.nextFloat() * Mth.TWO_PI;
                for (int i = 0; i < 3; i++) {
                    StormRod rod = StormRod.raise(this, around.add(new Vec3(4, 0, 0).yRot(turn + i * Mth.TWO_PI / 3)), i * 3, 5);
                    if (rod != null) rods.add(rod);
                }
                sound(SoundEvents.COPPER_PLACE, 4, 0.5F);
            }
            case BLINK -> {
                if (tick < 8) face(target, 30);
                if (tick == 8) mark = target == null ? ahead(6, 0) : target.position();
                if (tick >= 8 && tick < 18) particles(ParticleTypes.ELECTRIC_SPARK, mark.add(0, 0.2, 0), 14, 1.5, 0.05);
                if (tick != 18 || !(level() instanceof ServerLevel server)) return;
                spark(position().add(0, 2, 0), mark.add(0, 2, 0));
                double y = Spike.floor(level(), mark.x, mark.y, mark.z);
                if (!Double.isNaN(y) && level().noCollision(this, getDimensions(getPose()).makeBoundingBox(mark.x, y, mark.z))) teleportTo(mark.x, y, mark.z);
                LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(server);
                if (bolt != null) {
                    bolt.moveTo(position());
                    bolt.setVisualOnly(true);
                    server.addFreshEntity(bolt);
                }
                strike(position(), 3.2, 1.4F, 0.9, 0.6);
            }
            case OVERLOAD -> { // the old trick: hide, or make it lose its temper before it is done
                if (tick == 1) taken = 0;
                if (tick == 1 || tick == 16 || tick == 31) sound(SoundEvents.CREEPER_PRIMED, 4, 0.5F + tick * 0.015F);
                if (tick < 46) {
                    particles(ParticleTypes.ELECTRIC_SPARK, position().add(0, 2, 0), 2 + tick / 4, 1 + tick * 0.02, 0.3);
                    if (taken >= FUSE) queueAttack(STUNNED);
                }
                if (tick != 46) return;
                particles(ParticleTypes.EXPLOSION_EMITTER, position().add(0, 1.5, 0), 3, 1.5, 0);
                sound(SoundEvents.GENERIC_EXPLODE, 6, 0.6F);
                for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(8), this::canStrike)) {
                    double far = gapTo(e);
                    if (far > 8 || !hasLineOfSight(e) || !hit(e, (float) (3.2 - far * 0.3))) continue;
                    push(e, e.position().subtract(position()), 1.6 - far * 0.12, 0.6);
                }
                for (Creeper small : level().getEntitiesOfClass(Creeper.class, getBoundingBox().inflate(10), c -> !c.isPowered())) {
                    CompoundTag tag = new CompoundTag();
                    small.addAdditionalSaveData(tag);
                    tag.putBoolean("powered", true);
                    small.readAdditionalSaveData(tag);
                }
            }
            case STUNNED -> reel(tick, 80, 3.8);
            default -> {}
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide || rods.isEmpty()) return;
        rods.removeIf(Entity::isRemoved);
        if (tickCount % 4 != 0 || !isAlive() || attack() == STUNNED) return;
        for (int i = 0; i < rods.size(); i++) for (int j = 0; j < i; j++) {
            Vec3 a = rods.get(i).position().add(0, 1.1, 0), b = rods.get(j).position().add(0, 1.1, 0);
            if (!rods.get(i).isLive() || !rods.get(j).isLive()) continue;
            spark(a, b);
            for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, new AABB(a, b).inflate(0.2, 1, 0.2), this::canStrike)) {
                if (e.getBoundingBox().inflate(0.25).clip(a, b).isPresent() && hit(e, 0.6F)) e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 2), this);
            }
        }
        if (tickCount % 20 == 0 && rods.size() > 1) rods.get(0).playSound(SoundEvents.TRIDENT_RIPTIDE_1, 0.6F, 2);
    }

    private void spark(Vec3 from, Vec3 to) { arc(level(), from, to); }

    /** A bolt from one point to another. */
    public static void arc(Level level, Vec3 from, Vec3 to) {
        if (!(level instanceof ServerLevel server)) return;
        int steps = (int) (from.distanceTo(to) * 3) + 1;
        for (int i = 0; i <= steps; i++) {
            Vec3 at = from.lerp(to, i / (double) steps);
            server.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y, at.z, 2, 0.12, 0.12, 0.12, 0.02);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        float before = getHealth();
        if (!super.hurt(source, amount)) return false;
        taken += before - getHealth();
        return true;
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) { return source.is(DamageTypeTags.IS_LIGHTNING) || super.isInvulnerableTo(source); }

    /** More of the same does it good. */
    @Override
    public void thunderHit(ServerLevel level, LightningBolt bolt) {
        heal(40);
        particles(ParticleTypes.ELECTRIC_SPARK, position().add(0, 2, 0), 60, 1, 0.4);
    }

    @Override
    public boolean isAlliedTo(Entity e) { return e instanceof Creeper || super.isAlliedTo(e); }

    @Override
    public boolean glows() { return attack() != STUNNED; }
}
