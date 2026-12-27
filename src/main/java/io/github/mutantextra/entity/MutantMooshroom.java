package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.MushroomCow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.IForgeShearable;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** More mushroom than cow by now. Bring shears. */
public class MutantMooshroom extends MutantAnimal implements IForgeShearable {
    public static final int GORE = 0, SPORES = 1, LOB = 2, RING = 3, FEAST = 4, STUNNED = 5;
    private static final int REGROW_TICKS = 1200;
    private static final EntityDataAccessor<Boolean> BROWN = SynchedEntityData.defineId(MutantMooshroom.class, EntityDataSerializers.BOOLEAN), BARE = SynchedEntityData.defineId(MutantMooshroom.class, EntityDataSerializers.BOOLEAN);

    private int regrow;
    private java.util.UUID lastBolt;

    public MutantMooshroom(EntityType<? extends MutantMooshroom> type, Level level) {
        super(type, level, MushroomCow.class, new Attack(34, 12, 0, 3.1), new Attack(54, 100, 0, 8), new Attack(50, 90, 4, 20), new Attack(60, 200, 0, 8), new Attack(70, 500, 0, 60), new Attack(76, 0, 0, -1));
        exposedIn(STUNNED);
        voice(SoundEvents.COW_AMBIENT, SoundEvents.COW_HURT, SoundEvents.COW_DEATH);
        if (!level.isClientSide) setBrown(random.nextInt(8) == 0);
    }

    public static AttributeSupplier.Builder attributes() { return stats(230, 12, 0.26, 5); }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(BROWN, false);
        entityData.define(BARE, false);
    }

    public void setBrown(boolean brown) { entityData.set(BROWN, brown); }

    @Override
    public String skin() { return entityData.get(BROWN) ? "_brown" : ""; }

    /** Nothing left on its back. */
    public boolean isBare() { return entityData.get(BARE); }

    @Override
    protected boolean canStart(int id, LivingEntity target) { return switch (id) { case LOB, RING -> !isBare(); case FEAST -> !isBare() && getHealth() < getMaxHealth() * 0.6F; default -> true; }; }

    @Override
    protected int choose(List<Integer> usable) { return usable.contains(FEAST) ? FEAST : super.choose(usable); }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case GORE -> {
                if (tick < 10) face(target, 25);
                if (tick != 11) return;
                strike(ahead(2.5, 1), 2.4, 1.2F, 1.1, 0.4);
                sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 2, 0.6F);
            }
            case SPORES -> {
                if (tick < 40) face(target, 8);
                if (tick < 14 || tick > 44) return;
                if (level() instanceof ServerLevel server) for (int i = 0; i < 10; i++) {
                    Vec3 mouth = ahead(2, 1.4), d = forward().yRot((random.nextFloat() - 0.5F) * 1.1F);
                    server.sendParticles(entityData.get(BROWN) ? ParticleTypes.WARPED_SPORE : ParticleTypes.CRIMSON_SPORE, mouth.x + d.x * i * 0.6, mouth.y + random.nextDouble() - 0.4, mouth.z + d.z * i * 0.6, 0, d.x, 0.05, d.z, 0.6);
                    if (i < 3) server.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, mouth.x + d.x * i * 2, mouth.y + 0.6, mouth.z + d.z * i * 2, 1, 0.4, 0.3, 0.4, 0);
                }
                if (tick % 11 != 5) return;
                sound(SoundEvents.PUFFER_FISH_BLOW_OUT, 3, 0.5F);
                for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(7.5), this::canStrike)) {
                    Vec3 d = e.position().subtract(position());
                    if (new Vec3(d.x, 0, d.z).normalize().dot(forward()) < 0.7 || !hasLineOfSight(e) || !hit(e, 0.4F)) continue;
                    if (entityData.get(BROWN)) e.addEffect(switch (random.nextInt(3)) { case 0 -> new MobEffectInstance(MobEffects.BLINDNESS, 80); case 1 -> new MobEffectInstance(MobEffects.WEAKNESS, 160); default -> new MobEffectInstance(MobEffects.WITHER, 80); }, this); // you never know with stew
                    else e.addEffect(new MobEffectInstance(MobEffects.POISON, 120), this);
                }
            }
            case LOB -> {
                if (tick < 34) face(target, 15);
                if (tick != 14 && tick != 24 && tick != 34) return;
                Shard.lob(MutantExtra.TOADSTOOL_BOMB.get(), this, position().add(0, 3.2, 0), target == null ? ahead(9, 0) : target.position().add((random.nextDouble() - 0.5) * 2.4, 0, (random.nextDouble() - 0.5) * 2.4), 22);
                sound(SoundEvents.MOOSHROOM_SHEAR, 3, 0.5F);
            }
            case RING -> { // up on its hind legs, and down
                if (tick == 4) sound(SoundEvents.COW_AMBIENT, 4, 0.5F);
                if (tick != 18 || !(level() instanceof ServerLevel server)) return;
                for (int i = 0; i < 10; i++) Spike.line(MutantExtra.TOADSTOOL.get(), server, this, position().add(Vec3.directionFromRotation(0, i * 36).scale(2.2)), i * 36, 6, 0.75F * (float) getAttributeValue(Attributes.ATTACK_DAMAGE));
                particles(ParticleTypes.POOF, position().add(0, 0.2, 0), 30, 1.6, 0.05);
                sound(SoundEvents.GENERIC_EXPLODE, 1, 1.2F);
            }
            case FEAST -> {
                if (tick < 12 || tick > 60 || tick % 8 != 0) return;
                heal(7);
                sound(SoundEvents.MOOSHROOM_EAT, 3, 0.6F);
                particles(ParticleTypes.HEART, position().add(0, 2.8, 0), 2, 0.8, 0);
            }
            case STUNNED -> reel(tick, 76, 3);
            default -> {}
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && isBare() && --regrow <= 0) entityData.set(BARE, false);
    }

    @Override
    public boolean isShearable(@NotNull ItemStack item, Level level, BlockPos pos) { return !isBare() && isAlive(); }

    @NotNull
    @Override
    public List<ItemStack> onSheared(@Nullable Player player, @NotNull ItemStack item, Level level, BlockPos pos, int fortune) {
        entityData.set(BARE, true);
        regrow = REGROW_TICKS;
        sound(SoundEvents.MOOSHROOM_SHEAR, 3, 0.7F);
        if (player != null && !player.isCreative()) setTarget(player);
        queueAttack(STUNNED);
        return List.of(new ItemStack(entityData.get(BROWN) ? Items.BROWN_MUSHROOM : Items.RED_MUSHROOM, 6 + random.nextInt(5)));
    }

    /** Changes its color, like the small ones. */
    @Override
    public void thunderHit(ServerLevel level, LightningBolt bolt) {
        if (bolt.getUUID().equals(lastBolt)) return; // one bolt strikes several times
        lastBolt = bolt.getUUID();
        setBrown(!entityData.get(BROWN));
        sound(SoundEvents.MOOSHROOM_CONVERT, 3, 0.7F);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Brown", entityData.get(BROWN));
        tag.putInt("Regrow", isBare() ? regrow : 0);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Brown")) setBrown(tag.getBoolean("Brown"));
        regrow = tag.getInt("Regrow");
        entityData.set(BARE, regrow > 0);
    }
}
