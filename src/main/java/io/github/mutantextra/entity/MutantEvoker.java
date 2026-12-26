package io.github.mutantextra.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;
import org.jetbrains.annotations.Nullable;

/** Master of the fangs. Its totem brings it back once, angrier; pain makes it drop whoever it lifts, and leaves it dazed. */
public class MutantEvoker extends MutantMob {
    public static final int RING = 0, LINES = 1, MAW = 2, VEXES = 3, LIFT = 4, REVIVE = 5, DAZED = 6;
    private static final float FANG_DAMAGE = 7, MAW_DAMAGE = 14, BREAK_SPELL = 12;

    private boolean revived;
    private float pain;

    public MutantEvoker(EntityType<? extends MutantEvoker> type, Level level) {
        super(type, level, new Attack(32, 60, 0, 5), new Attack(38, 70, 3, 18), new Attack(36, 110, 2, 18), new Attack(46, 380, 3, 24), new Attack(72, 220, 3, 14), new Attack(50, 0, 0, -1), new Attack(60, 0, 0, -1));
        if (!level.isClientSide) setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.TOTEM_OF_UNDYING)); // a real one, so the game itself does the saving; clients are only told about full hands
        setDropChance(EquipmentSlot.OFFHAND, 0);
    }

    public static AttributeSupplier.Builder attributes() { return stats(130, 8, 0.29, 2); }

    public boolean hasTotem() { return !getOffhandItem().isEmpty(); }

    @Override
    protected double preferredGap() { return 6; }

    @Override
    public boolean isAlliedTo(Entity e) { return e instanceof Raider || e instanceof Vex || super.isAlliedTo(e); }

    @Override
    protected boolean canStart(int id, LivingEntity target) { return id != VEXES || getHealth() < getMaxHealth() * 0.8F; }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        if (id < REVIVE && tick % 2 == 0 && tick < 30) particles(ParticleTypes.WITCH, position().add(0, 2.6, 0), 3, 0.7, 0);
        switch (id) {
            case RING -> {
                if (tick < 9) face(target, 20);
                if (tick == 2) sound(SoundEvents.EVOKER_PREPARE_ATTACK, 2, 0.7F);
                if (tick != 11) return;
                for (int i = 0; i < (hasTotem() ? 2 : 3); i++) Fangs.ring(this, 1.7 + i * 1.2, 6 + i * 4, i * 4, FANG_DAMAGE);
            }
            case LINES -> {
                if (tick < 12) face(target, 25);
                if (tick == 2) sound(SoundEvents.EVOKER_PREPARE_ATTACK, 2, 0.8F);
                if (tick == 13) Fangs.lines(this, getYRot(), hasTotem() ? 3 : 5, 14, FANG_DAMAGE);
            }
            case MAW -> {
                if (tick < 14) face(target, 25);
                if (tick == 2) sound(SoundEvents.EVOKER_PREPARE_WOLOLO, 2, 0.5F);
                if (tick == 10 && target != null) Fangs.maw(this, target.position(), 12, MAW_DAMAGE);
                if (tick == 18 && target != null && !hasTotem()) Fangs.maw(this, target.position(), 12, MAW_DAMAGE);
            }
            case VEXES -> {
                if (tick == 2) sound(SoundEvents.EVOKER_PREPARE_SUMMON, 3, 0.7F);
                if (tick != 22 || !(level() instanceof ServerLevel server)) return;
                for (int i = 0; i < 3; i++) {
                    Vex vex = EntityType.VEX.create(server);
                    if (vex == null) continue;
                    vex.setOwner(null); // it copies the target of an evoker, which this is not by class
                    vex.setBoundOrigin(blockPosition().above(2));
                    vex.setLimitedLife(20 * (25 + random.nextInt(20)));
                    ForgeEventFactory.onFinalizeSpawn(vex, server, server.getCurrentDifficultyAt(blockPosition()), MobSpawnType.MOB_SUMMONED, null, null);
                    Brood.release(this, vex, 1.4, 2);
                }
                sound(SoundEvents.EVOKER_CAST_SPELL, 2, 0.8F);
            }
            case LIFT -> lift(tick, target);
            case REVIVE -> {
                if (tick >= 6 && tick < 46) heal(getMaxHealth() / 80);
                if (tick % 2 == 0) particles(ParticleTypes.TOTEM_OF_UNDYING, position().add(0, 1.6, 0), 8, 0.5, 0.3);
                if (tick == 10) sound(SoundEvents.EVOKER_AMBIENT, 3, 0.4F);
                if (tick == 46) Fangs.ring(this, 2.2, 10, 0, FANG_DAMAGE);
            }
            case DAZED -> {
                if (tick == 1) sound(SoundEvents.EVOKER_HURT, 2, 0.5F);
                if (tick % 6 == 0 && tick < 52) particles(ParticleTypes.CRIT, position().add(0, 3.3, 0), 5, 0.4, 0.05);
            }
            default -> {}
        }
    }

    /** Picks somebody up from afar, holds them where nobody can help, and throws them down. */
    private void lift(int tick, @Nullable LivingEntity target) {
        if (tick < 60) face(target, 15);
        if (tick == 1) {
            pain = 0;
            sound(SoundEvents.EVOKER_PREPARE_WOLOLO, 3, 0.7F);
        }
        if (target == null || !canStrike(target) || !hasLineOfSight(target)) {
            if (tick > 1) endAttack();
            return;
        }
        if (tick < 14 || tick > 54) return;
        if (tick == 54) {
            target.setDeltaMovement(0, -1.7, 0);
            hit(target, 1.4F);
            sound(SoundEvents.EVOKER_CAST_SPELL, 2, 0.5F);
        } else {
            Vec3 hold = ahead(4.5, 4.2).subtract(target.position());
            target.setDeltaMovement(hold.length() > 3 ? hold.normalize().scale(0.6) : hold.scale(0.2));
            target.resetFallDistance();
        }
        target.hurtMarked = true;
        if (tick % 2 == 0) particles(ParticleTypes.REVERSE_PORTAL, target.position().add(0, target.getBbHeight() / 2, 0), 8, 0.4, 0.02);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (attack() == REVIVE && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
        float before = getHealth();
        if (!super.hurt(source, attack() == DAZED ? amount * 1.5F : amount)) return false;
        if (!level().isClientSide && isAlive() && attack() == LIFT && (pain += before - getHealth()) >= BREAK_SPELL) queueAttack(DAZED);
        return true;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || revived || hasTotem()) return;
        revived = true;
        queueAttack(REVIVE);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        revived = !hasTotem();
    }

    @Override
    protected SoundEvent getAmbientSound() { return SoundEvents.EVOKER_AMBIENT; }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.EVOKER_HURT; }

    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.EVOKER_DEATH; }

    @Override
    protected void playStepSound(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {} // the hem brushes over the ground
}
