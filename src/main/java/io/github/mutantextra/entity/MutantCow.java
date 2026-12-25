package io.github.mutantextra.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;

/** The bull that is still a dairy cow. A raised shield stops its charge, and leaves it seeing stars. */
public class MutantCow extends MutantAnimal {
    public static final int GORE = 0, CHARGE = 1, MILK = 2, STAMPEDE = 3, QUAKE = 4, STUNNED = 5;

    private final Set<LivingEntity> rammed = new HashSet<>();

    public MutantCow(EntityType<? extends MutantCow> type, Level level) {
        super(type, level, Cow.class, new Attack(24, 12, 0, 2.6), new Attack(62, 140, 5, 20), new Attack(50, 150, 1, 8), new Attack(50, 460, 4, 24), new Attack(36, 110, 0, 5.5), new Attack(80, 0, 0, -1));
    }

    public static AttributeSupplier.Builder attributes() { return stats(180, 10, 0.3, 4); }

    @Override
    protected boolean canStart(int id, LivingEntity target) { return id != STAMPEDE || getHealth() < getMaxHealth() * 0.8F; }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case GORE -> {
                if (tick < 7) face(target, 25);
                if (tick == 8 && strike(ahead(2.4, 1.2), 2.1, 1, 0.35, 1.05) > 0) sound(SoundEvents.GOAT_RAM_IMPACT, 2, 0.5F); // up into the air
                if (tick == 8) sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, 0.5F);
            }
            case CHARGE -> {
                if (tick < 16) {
                    face(target, 25);
                    if (tick == 2) sound(SoundEvents.COW_HURT, 3, 0.4F);
                    if (tick % 6 == 4) {
                        particles(new BlockParticleOption(ParticleTypes.BLOCK, getBlockStateOn()), ahead(1, 0.1), 14, 0.4, 0.15);
                        sound(SoundEvents.COW_STEP, 2, 0.5F);
                    }
                    rammed.clear();
                } else if (tick < 58) {
                    face(target, 2.5F);
                    ram(forward(), 0.85, rammed, 1.4F, 0.55, SoundEvents.GOAT_RAM_IMPACT);
                    if (tick % 4 == 0) sound(SoundEvents.RAVAGER_STEP, 2, 0.8F);
                    if (tick > 20 && horizontalCollision) endAttack();
                }
            }
            case MILK -> {
                if (tick < 34) face(target, 6);
                if (tick == 8) sound(SoundEvents.COW_AMBIENT, 3, 0.5F);
                if (tick >= 11 && tick < 38) spray(tick);
            }
            case STAMPEDE -> {
                if (tick < 20) face(target, 20);
                if (tick == 4 || tick == 9 || tick == 14) sound(SoundEvents.BELL_BLOCK, 3, 0.7F);
                if (tick == 15) sound(SoundEvents.COW_AMBIENT, 6, 0.3F);
                if (tick == 24) Stampede.call(this, getYRot(), 5, 8);
            }
            case QUAKE -> {
                if (tick < 12) face(target, 20);
                if (tick != 16) return;
                for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(6, 1, 6), this::canStrike)) {
                    if (e.onGround() && distanceTo(e) < 7 && hit(e, 0.9F)) push(e, e.position().subtract(position()), 0.5, 0.65); // jump in time and nothing happens
                }
                for (int i = 0; i < 20; i++) particles(new BlockParticleOption(ParticleTypes.BLOCK, getBlockStateOn()), position().add(new Vec3(2 + i % 3 * 1.8, 0.1, 0).yRot(i * Mth.PI / 10)), 8, 0.3, 0.2);
                sound(SoundEvents.GENERIC_EXPLODE, 1.4F, 0.6F);
            }
            case STUNNED -> {
                if (tick % 6 == 0 && tick < 72) particles(ParticleTypes.CRIT, ahead(1.6, 2.9), 5, 0.5, 0.1);
                if (tick == 1) sound(SoundEvents.COW_HURT, 3, 0.35F);
            }
            default -> {}
        }
    }

    /** Milk undoes every effect, and nobody asked for that in the middle of a fight. */
    private void spray(int tick) {
        Vec3 from = ahead(1.2, 1.3), dir = forward();
        if (level() instanceof ServerLevel server) for (int i = 0; i < 7; i++) {
            Vec3 v = dir.yRot((random.nextFloat() - 0.5F) * 0.5F);
            server.sendParticles(ParticleTypes.SPIT, from.x, from.y, from.z, 0, v.x, 0.12 + random.nextDouble() * 0.12, v.z, 0.9);
        }
        if (tick % 4 == 0) sound(SoundEvents.COW_MILK, 2, 0.6F);
        if (tick % 5 != 0) return;
        for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(9), this::canStrike)) {
            Vec3 d = e.position().subtract(position());
            if (d.length() > 10 || new Vec3(d.x, 0, d.z).normalize().dot(dir) < 0.8 || !hasLineOfSight(e)) continue;
            for (MobEffect effect : e.getActiveEffects().stream().map(MobEffectInstance::getEffect).filter(MobEffect::isBeneficial).toList()) e.removeEffect(effect);
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1), this);
            hit(e, 0.3F);
            push(e, d, 0.35, 0.1);
        }
    }

    /** Somebody stood firm. */
    @Override
    protected void blockedByShield(LivingEntity defender) {
        if (attack() != CHARGE) return;
        push(defender, forward(), 0.8, 0.2);
        sound(SoundEvents.ANVIL_LAND, 1.5F, 0.6F);
        queueAttack(STUNNED);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) { return super.hurt(source, attack() == STUNNED ? amount * 2 : amount); }

    /** Full of milk. */
    @Override
    public boolean canBeAffected(MobEffectInstance effect) { return effect.getEffect().isBeneficial() && super.canBeAffected(effect); }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!stack.is(Items.BUCKET) || getTarget() != null && attack() != STUNNED) return super.mobInteract(player, hand);
        player.playSound(SoundEvents.COW_MILK, 1, 0.8F);
        player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.MILK_BUCKET)));
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    protected SoundEvent getAmbientSound() { return SoundEvents.COW_AMBIENT; }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.COW_HURT; }

    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.COW_DEATH; }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) { playSound(SoundEvents.COW_STEP, 0.8F, 0.5F); }
}
