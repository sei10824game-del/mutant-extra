package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** The monument was built around it, and parts of it still are. */
public class MutantElderGuardian extends MutantGuardian {
    public static final int PRISMS = 1, RAM = CHARGE, JUDGEMENT = 3, MAELSTROM = 4, CALL = 6;
    public static final int PLATES = 4;
    private static final float PLATE_HEALTH = 20;
    private static final int REGROW_TICKS = 240;
    private static final EntityDataAccessor<Integer> SHIELD = SynchedEntityData.defineId(MutantElderGuardian.class, EntityDataSerializers.INT);

    private float cracks;
    private int regrow;

    public MutantElderGuardian(EntityType<? extends MutantElderGuardian> type, Level level) {
        super(type, level, new Attack(90, 130, 3, 26), new Attack(64, 120, 3, 26), new Attack(36, 90, 3, 16), new Attack(56, 400, 0, 28), new Attack(72, 190, 0, 13), new Attack(90, 0, 0, -1), new Attack(50, 460, 0, 30));
        xpReward = 40;
    }

    public static AttributeSupplier.Builder attributes() { return stats(320, 13, 0.3, 8); }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(SHIELD, PLATES);
    }

    public int plates() { return entityData.get(SHIELD); }

    @Override
    public float[] beams() { return new float[] {-0.45F, 0, 0.45F}; }

    @Override
    protected boolean canStart(int id, LivingEntity target) { return id == CALL ? getHealth() < getMaxHealth() * 0.6F && isInWater() : super.canStart(id, target); }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case PRISMS -> {
                if (tick < 50) face(target, 12);
                if (tick == 4) sound(SoundEvents.AMETHYST_BLOCK_CHIME, 5, 0.5F);
                if (tick < 14 || tick > 49 || tick % 7 != 0) return;
                double a = tick / 7 * 1.05;
                Shard prism = new Shard(MutantExtra.PRISM.get(), level(), this).chase(target);
                prism.setPos(center().add(Math.cos(a) * 2.6, Math.sin(a) * 1.8 + 0.6, 0));
                Vec3 d = prism.position().subtract(center()).add(forward().scale(2));
                prism.shoot(d.x, d.y, d.z, 0.75F, 0);
                level().addFreshEntity(prism);
                sound(SoundEvents.AMETHYST_CLUSTER_BREAK, 4, 0.7F);
            }
            case JUDGEMENT -> { // the one everybody remembers
                if (tick < 24) face(target, 20);
                if (tick != 24) return;
                sound(SoundEvents.ELDER_GUARDIAN_CURSE, 8, 0.8F);
                if (level() instanceof ServerLevel server) for (ServerPlayer p : server.getPlayers(p -> p.distanceTo(this) < 50 && p.gameMode.isSurvival())) p.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.GUARDIAN_ELDER_EFFECT, 1));
                for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(28), this::canStrike)) {
                    e.hurt(damageSources().indirectMagic(this, this), 8);
                    e.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 1200, 2), this);
                    e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 240, 1), this);
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 160, 1), this);
                }
            }
            case MAELSTROM -> {
                if (tick < 46) {
                    for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(14), this::canStrike)) {
                        Vec3 in = center().subtract(e.position());
                        e.setDeltaMovement(e.getDeltaMovement().scale(0.6).add(in.normalize().scale(0.11)).add(new Vec3(in.x, 0, in.z).normalize().yRot(Mth.HALF_PI).scale(0.12)));
                        e.hurtMarked = true;
                    }
                    for (int i = 0; i < 6; i++) {
                        Vec3 out = new Vec3(2.5 + random.nextDouble() * 7, 0, 0).yRot(tick * 0.4F + i * 1.05F);
                        particles(isInWater() ? ParticleTypes.BUBBLE : ParticleTypes.SPLASH, center().add(out), 6, 0.4, 0.1);
                    }
                    if (tick % 15 == 0) sound(SoundEvents.TRIDENT_RIPTIDE_3, 4, 0.5F);
                }
                if (tick != 52) return;
                strike(center(), 5.5, 1.5F, 2, 0.6);
                particles(isInWater() ? ParticleTypes.BUBBLE : ParticleTypes.SPLASH, center(), 200, 2.6, 0.5);
                sound(SoundEvents.GENERIC_EXPLODE, 4, 0.7F);
            }
            case CALL -> {
                if (tick == 4) sound(SoundEvents.ELDER_GUARDIAN_AMBIENT, 6, 0.5F);
                if (tick == 24) reinforce(EntityType.GUARDIAN, 2);
            }
            default -> super.tickAttack(id, tick, target);
        }
    }

    /** What the plates take, they do not take for long. */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        int plates = plates();
        if (!super.hurt(source, amount * (1 - 0.15F * plates))) return false;
        if (level().isClientSide || !isAlive() || plates == 0) return true;
        regrow = 0;
        if ((cracks += amount) < PLATE_HEALTH) return true;
        cracks = 0;
        entityData.set(SHIELD, plates - 1);
        particles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PRISMARINE_BRICKS.defaultBlockState()), center(), 60, 2, 0.2);
        sound(SoundEvents.SHIELD_BREAK, 4, 0.6F);
        if (plates == 1) queueAttack(STUN);
        return true;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || !isAlive() || plates() == PLATES || attack() == STUN || ++regrow < REGROW_TICKS) return;
        regrow = 0;
        entityData.set(SHIELD, plates() + 1);
        sound(SoundEvents.BEACON_POWER_SELECT, 3, 1.4F);
    }

    @Override
    protected float getStandingEyeHeight(Pose pose, EntityDimensions size) { return 2; }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putByte("Plates", (byte) plates());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Plates")) entityData.set(SHIELD, Mth.clamp(tag.getByte("Plates"), 0, PLATES));
    }
}
