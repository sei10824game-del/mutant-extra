package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.animal.TropicalFish;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;

/** Three fish in one. Every coat has its own way to fight and its own answer to one kind of harm. */
public class MutantTropicalFish extends MutantSwimmer {
    public static final int BITE = 0, THORNS = 1, SLASH = 2, BUBBLES = 3, MOLT = 4;
    public static final int REEF = 0, BLUE = 1, YELLOW = 2;
    private static final String[] SKINS = {"", "_blue", "_yellow"};
    private static final EntityDataAccessor<Integer> COAT = SynchedEntityData.defineId(MutantTropicalFish.class, EntityDataSerializers.INT);

    private final Set<LivingEntity> rammed = new HashSet<>();

    public MutantTropicalFish(EntityType<? extends MutantTropicalFish> type, Level level) {
        super(type, level, TropicalFish.class, new Attack(24, 12, 0, 2.6), new Attack(50, 70, 3, 20), new Attack(40, 60, 3, 15), new Attack(46, 80, 3, 20), new Attack(44, 240, 0, 30));
        exposedIn(MOLT);
        voice(SoundEvents.TROPICAL_FISH_AMBIENT, SoundEvents.TROPICAL_FISH_HURT, SoundEvents.TROPICAL_FISH_DEATH);
        if (!level.isClientSide) wear(random.nextInt(3));
    }

    public static AttributeSupplier.Builder attributes() { return stats(140, 10, 0.38, 2); }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(COAT, REEF);
    }

    public int coat() { return entityData.get(COAT); }

    public void wear(int coat) { entityData.set(COAT, Math.floorMod(coat, 3)); }

    @Override
    public String skin() { return SKINS[coat()]; }

    @Override
    protected boolean canStart(int id, LivingEntity target) { return switch (id) { case THORNS -> coat() == REEF; case SLASH -> coat() == BLUE; case BUBBLES -> coat() == YELLOW; default -> true; }; }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case BITE -> {
                if (tick < 8) face(target, 30);
                if (tick != 8) return;
                strike(ahead(1.8, 1.1), 1.9, 1, 0.3, 0.1);
                sound(SoundEvents.PHANTOM_BITE, 2, 0.9F);
            }
            case THORNS -> {
                if (tick < 36) face(target, 15);
                if (tick != 14 && tick != 24 && tick != 34) return;
                for (int i = -2; i <= 2; i++) shoot(MutantExtra.CORAL_THORN.get(), ahead(0.9, 1.6), target, i * 0.17F, 1.2F, 1);
                sound(SoundEvents.TRIDENT_THROW, 2, 1.3F);
            }
            case SLASH -> { // past the prey, and the blades of the tail do the rest
                if (tick < 12) {
                    face(target, 35);
                    rammed.clear();
                    return;
                }
                if (tick > 28) return;
                int before = rammed.size();
                ram(forward(), 1.2, rammed, 1.2F, 0.2, SoundEvents.PLAYER_ATTACK_SWEEP);
                if (rammed.size() > before) rammed.forEach(e -> e.addEffect(new MobEffectInstance(MobEffects.WITHER, 80), this));
                particles(ParticleTypes.SWEEP_ATTACK, ahead(-1, 1.2), 1, 0.3, 0);
            }
            case BUBBLES -> {
                if (tick < 36) face(target, 15);
                if (tick < 12 || tick > 36 || tick % 8 != 4) return;
                Shard bubble = new Shard(MutantExtra.BUBBLE.get(), level(), this).chase(target);
                bubble.setPos(ahead(1.4, 1.3));
                Vec3 d = forward().yRot((random.nextFloat() - 0.5F) * 1.6F).add(0, 0.2, 0);
                bubble.shoot(d.x, d.y, d.z, 0.5F, 0);
                level().addFreshEntity(bubble);
                sound(SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, 3, 1.4F);
            }
            case MOLT -> {
                if (tick < 24 && tick % 4 == 0) particles(ParticleTypes.CRIT, position().add(0, 1.2, 0), 8, 0.8, 0.1);
                if (tick != 24) return;
                wear(coat() + 1 + random.nextInt(2));
                particles(ParticleTypes.FIREWORK, position().add(0, 1.2, 0), 40, 0.9, 0.12);
                sound(SoundEvents.SHEEP_SHEAR, 3, 0.7F);
            }
            default -> {}
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean shrugged = switch (coat()) {
            case REEF -> source.getDirectEntity() instanceof LivingEntity && !source.is(DamageTypes.THORNS);
            case BLUE -> source.is(DamageTypeTags.IS_PROJECTILE);
            default -> source.is(DamageTypeTags.IS_FIRE) || source.is(DamageTypeTags.WITCH_RESISTANT_TO);
        };
        if (!super.hurt(source, shrugged && attack() != MOLT ? amount * (coat() == REEF ? 0.6F : 0.3F) : amount)) return false;
        if (coat() == REEF && shrugged && !level().isClientSide && source.getDirectEntity() instanceof LivingEntity e && e != this) e.addEffect(new MobEffectInstance(MobEffects.POISON, 80), this); // lives among anemones
        return true;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putByte("Coat", (byte) coat());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Coat")) wear(tag.getByte("Coat"));
    }
}
