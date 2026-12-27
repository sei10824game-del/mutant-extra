package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.animal.horse.Donkey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import org.jetbrains.annotations.Nullable;

/** Carries more than it should and does not move when it does not want to. Its load is the best and the worst thing about it. */
public class MutantDonkey extends MutantAnimal {
    public static final int KICK = 0, CARGO = 1, BRAY = 2, STUBBORN = 3, SPILL = 4;
    private static final Item[] LOAD = {Items.BREAD, Items.IRON_INGOT, Items.LEATHER, Items.GOLDEN_CARROT, Items.STRING, Items.COAL, Items.APPLE, Items.GOLD_INGOT, Items.LEAD, Items.NAME_TAG};
    private static final EntityDataAccessor<Integer> PACKS = SynchedEntityData.defineId(MutantDonkey.class, EntityDataSerializers.INT);

    private float strain;

    public MutantDonkey(EntityType<? extends MutantDonkey> type, Level level) {
        super(type, level, Donkey.class, new Attack(30, 16, 0, 3.4), new Attack(46, 90, 4, 22), new Attack(52, 170, 0, 12), new Attack(100, 380, 0, 14), new Attack(66, 0, 0, -1));
        exposedIn(SPILL);
        voice(SoundEvents.DONKEY_AMBIENT, SoundEvents.DONKEY_HURT, SoundEvents.DONKEY_DEATH);
    }

    public static AttributeSupplier.Builder attributes() { return stats(200, 11, 0.27, 6); }

    /** One of the things that end up in the packs of a donkey. */
    public static ItemStack rummage(RandomSource random) { return new ItemStack(LOAD[random.nextInt(LOAD.length)], 1); }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(PACKS, 2);
    }

    public int packs() { return entityData.get(PACKS); }

    private boolean isPlanted() { return attack() == STUBBORN && attackTick > 8 && attackTick < 88; }

    @Override
    protected boolean canStart(int id, LivingEntity target) { return id != CARGO || packs() > 0; }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case KICK -> {
                if (tick < 11 && target != null) faceYaw((float) (Mth.atan2(target.getZ() - getZ(), target.getX() - getX()) * Mth.RAD_TO_DEG) + 90, 45);
                if (tick != 12) return;
                strike(ahead(-2.4, 1), 2.7, 1.2F, 1.5, 0.45);
                sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 3, 0.6F);
            }
            case CARGO -> { // out of the packs over its head
                if (tick < 34) face(target, 15);
                if (tick != 12 && tick != 22 && tick != 32) return;
                Shard.lob(MutantExtra.CRATE.get(), this, position().add(0, 2.6, 0), target == null ? ahead(9, 0) : target.position().add((random.nextDouble() - 0.5) * 2.6, 0, (random.nextDouble() - 0.5) * 2.6), 24);
                sound(SoundEvents.DONKEY_CHEST, 3, 0.7F);
            }
            case BRAY -> {
                if (tick < 34) face(target, 12);
                if (tick != 14 && tick != 24 && tick != 34) return;
                for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(11), this::canStrike)) {
                    if (!inFront(e.position()) || !hit(e, 0.4F)) continue;
                    push(e, e.position().subtract(position()), 1, 0.2);
                    e.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 200, 1), this);
                    e.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 120), this);
                }
                particles(ParticleTypes.SONIC_BOOM, ahead(2.4, 2.4), 1, 0, 0);
                sound(SoundEvents.DONKEY_ANGRY, 6, tick == 24 ? 0.4F : 0.6F);
            }
            case STUBBORN -> {
                if (tick == 4) sound(SoundEvents.DONKEY_ANGRY, 3, 0.5F);
                if (tick == 8) sound(SoundEvents.ANVIL_LAND, 1, 0.6F);
                if (tick % 10 == 0 && isPlanted()) heal(2);
            }
            case SPILL -> reel(tick, 66, 3);
            default -> {}
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean planted = isPlanted();
        float before = getHealth();
        if (!super.hurt(source, planted && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) ? amount * 0.2F : amount)) return false;
        if (level().isClientSide || !isAlive()) return true;
        if (planted) {
            if (source.getDirectEntity() instanceof LivingEntity e && canStrike(e) && hit(e, 0.6F)) { // told you
                push(e, e.position().subtract(position()), 1.6, 0.4);
                sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 2, 0.7F);
            }
            return true;
        }
        strain += before - getHealth();
        if (packs() > 0 && strain >= 45) {
            strain = 0;
            entityData.set(PACKS, packs() - 1);
            for (int i = 0; i < 3; i++) spawnAtLocation(rummage(random), 1.5F);
            particles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BARREL.defaultBlockState()), position().add(0, 2, 0), 50, 0.8, 0.1);
            sound(SoundEvents.WOODEN_DOOR_CLOSE, 3, 0.5F);
            sound(SoundEvents.ITEM_BREAK, 3, 0.6F);
            queueAttack(SPILL);
        }
        return true;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putByte("Packs", (byte) packs());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Packs")) entityData.set(PACKS, Mth.clamp(tag.getByte("Packs"), 0, 2));
    }
}
