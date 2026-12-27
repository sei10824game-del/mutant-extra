package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Predicate;

/** Has used up some of its lives already. The others still count. */
public class MutantCat extends MutantAnimal {
    public static final int CLAW = 0, POUNCE = 1, HISS = 2, HAIRBALL = 3, SNACK = 4, RISE = 5;
    private static final Predicate<ItemStack> FISH = i -> i.is(Items.COD) || i.is(Items.SALMON);
    private static final String[] SKINS = {"", "_black", "_siamese", "_calico"};
    private static final EntityDataAccessor<Integer> COAT = SynchedEntityData.defineId(MutantCat.class, EntityDataSerializers.INT), LIVES = SynchedEntityData.defineId(MutantCat.class, EntityDataSerializers.INT);

    public MutantCat(EntityType<? extends MutantCat> type, Level level) {
        super(type, level, Cat.class, new Attack(40, 10, 0, 2.8), new Attack(54, 80, 4, 15), new Attack(40, 220, 0, 9), new Attack(44, 110, 4, 18), new Attack(76, 160, 0, 60), new Attack(50, 0, 0, -1));
        exposedIn(SNACK, RISE);
        voice(SoundEvents.CAT_STRAY_AMBIENT, SoundEvents.CAT_HURT, SoundEvents.CAT_DEATH);
        if (!level.isClientSide) wear(random.nextInt(4));
    }

    public static AttributeSupplier.Builder attributes() { return stats(110, 10, 0.34, 2); }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(COAT, 0);
        entityData.define(LIVES, 2);
    }

    public void wear(int coat) { entityData.set(COAT, Math.floorMod(coat, 4)); }

    @Override
    public String skin() { return SKINS[entityData.get(COAT)]; }

    /** The ones it has left besides the one it is living. */
    public int lives() { return entityData.get(LIVES); }

    @Override
    protected boolean canStart(int id, LivingEntity target) { return id != SNACK || nearbyItem(FISH, 10) != null; }

    @Override
    protected int choose(List<Integer> usable) { return usable.contains(SNACK) ? SNACK : super.choose(usable); }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case CLAW -> {
                if (tick < 28) face(target, 25);
                if (tick != 8 && tick != 19 && tick != 30) return;
                strike(ahead(2, 0.9), 2, 0.7F, tick == 30 ? 0.9 : 0.1, 0.1);
                particles(ParticleTypes.SWEEP_ATTACK, ahead(2.2, 1), 1, 0, 0);
                sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2, 1.3F);
            }
            case POUNCE -> {
                if (tick < 16) face(target, 30);
                if (tick == 16) {
                    jumpAt(target == null ? ahead(7, 0) : target.position(), 0.5);
                    sound(SoundEvents.CAT_HISS, 2, 0.8F);
                }
                if (tick < 19 || !onGround() && !isInWater()) return;
                strike(position().add(0, 0.6, 0), 2.8, 1.4F, 0.6, 0.2);
                particles(ParticleTypes.POOF, position(), 16, 0.9, 0.05);
                endAttack();
            }
            case HISS -> {
                if (tick < 12) face(target, 25);
                if (tick != 12) return;
                for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(9), this::canStrike)) {
                    push(e, e.position().subtract(position()), 1.1, 0.2);
                    e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 160), this);
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2), this);
                }
                sound(SoundEvents.CAT_HISS, 5, 0.6F);
                particles(ParticleTypes.ANGRY_VILLAGER, position().add(0, 2.2, 0), 6, 0.6, 0);
            }
            case HAIRBALL -> { // everybody knows that sound
                if (tick < 26) face(target, 20);
                if (tick < 24 && tick % 7 == 2) sound(SoundEvents.CAT_PURREOW, 3, 0.5F);
                if (tick != 26) return;
                Shard.lob(MutantExtra.HAIRBALL.get(), this, ahead(1.6, 1.3), target == null ? ahead(8, 0) : target.position(), 18);
                sound(SoundEvents.SLIME_ATTACK, 3, 0.6F);
            }
            case SNACK -> {
                if (tick == 0) {
                    ItemEntity fish = nearbyItem(FISH, 10);
                    if (fish == null) {
                        endAttack();
                        return;
                    }
                    fish.getItem().shrink(1);
                    if (fish.getItem().isEmpty()) fish.discard();
                }
                if (tick % 7 == 0 && tick < 64) sound(SoundEvents.CAT_EAT, 2, 0.7F);
                if (tick == 66) sound(SoundEvents.CAT_PURR, 4, 0.7F);
            }
            case RISE -> {
                if (tick < 20) setDeltaMovement(0, getDeltaMovement().y, 0);
                if (tick % 4 == 0) particles(ParticleTypes.TOTEM_OF_UNDYING, position().add(0, 0.8, 0), 6, 0.5, 0.2);
                if (tick == 26) sound(SoundEvents.CAT_AMBIENT, 4, 0.6F);
            }
            default -> {}
        }
    }

    @Override
    public void die(DamageSource source) {
        if (level().isClientSide || lives() <= 0 || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            super.die(source);
            return;
        }
        entityData.set(LIVES, lives() - 1);
        setHealth(getMaxHealth() * 0.5F);
        sound(SoundEvents.CAT_DEATH, 4, 0.7F);
        queueAttack(RISE);
    }

    /** What every cat does to those two, only more so. */
    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide || tickCount % 10 != 0 || !isAlive()) return;
        for (Mob e : level().getEntitiesOfClass(Mob.class, getBoundingBox().inflate(9), e -> e instanceof Creeper || e instanceof Phantom)) {
            e.setTarget(null);
            if (e instanceof Creeper creeper) creeper.setSwellDir(-1); // it has legs, see onJoin
            else push(e, e.position().subtract(position()), 0.5, 0.05);
        }
    }

    /** They run from every other cat as well, but from this one even with the fuse lit. */
    public static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide || !(event.getEntity() instanceof Creeper creeper)) return;
        creeper.goalSelector.addGoal(1, new AvoidEntityGoal<>(creeper, MutantCat.class, 9, 1.1, 1.3));
        creeper.goalSelector.addGoal(3, new AvoidEntityGoal<>(creeper, MutantOcelot.class, 9, 1.1, 1.3));
    }

    @Override
    public boolean causeFallDamage(float distance, float power, DamageSource source) { return false; }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putByte("Coat", entityData.get(COAT).byteValue());
        tag.putByte("Lives", (byte) lives());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Coat")) wear(tag.getByte("Coat"));
        if (tag.contains("Lives")) entityData.set(LIVES, Mth.clamp(tag.getByte("Lives"), 0, 2));
    }
}
