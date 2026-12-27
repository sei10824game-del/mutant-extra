package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.animal.horse.Llama;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Has a lot to say, most of it wet. Sooner or later the mouth runs dry. */
public class MutantLlama extends MutantAnimal {
    public static final int BUTT = 0, SPIT = 1, GOB = 2, CARAVAN = 3, DRY = 4;
    private static final String[] SKINS = {"", "_white", "_brown", "_gray"};
    private static final EntityDataAccessor<Integer> COAT = SynchedEntityData.defineId(MutantLlama.class, EntityDataSerializers.INT);

    private int wet = 3;

    public MutantLlama(EntityType<? extends MutantLlama> type, Level level) {
        super(type, level, Llama.class, new Attack(32, 12, 0, 3.1), new Attack(50, 50, 3, 20), new Attack(42, 90, 4, 20), new Attack(46, 700, 0, 24), new Attack(80, 0, 0, -1));
        exposedIn(DRY);
        voice(SoundEvents.LLAMA_AMBIENT, SoundEvents.LLAMA_HURT, SoundEvents.LLAMA_DEATH);
        if (!level.isClientSide) wear(random.nextInt(4));
    }

    public static AttributeSupplier.Builder attributes() { return stats(170, 10, 0.29, 3); }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(COAT, 0);
    }

    public void wear(int coat) { entityData.set(COAT, Math.floorMod(coat, 4)); }

    @Override
    public String skin() { return SKINS[entityData.get(COAT)]; }

    @Override
    protected boolean canStart(int id, LivingEntity target) { return id != CARAVAN || getHealth() < getMaxHealth() * 0.7F; }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case BUTT -> {
                if (tick < 9) face(target, 25);
                if (tick != 10) return;
                strike(ahead(2.4, 1.2), 2.2, 1.1F, 1, 0.25);
                sound(SoundEvents.LLAMA_ANGRY, 3, 0.7F);
            }
            case SPIT -> {
                if (tick < 40) face(target, 20);
                if (tick < 12 || tick > 40 || tick % 7 != 5) return;
                shoot(MutantExtra.LLAMA_SPIT.get(), ahead(1.3, 3), target, 0, 1.3F, 3);
                sound(SoundEvents.LLAMA_SPIT, 3, 0.8F + random.nextFloat() * 0.3F);
                if (tick == 40) dribble();
            }
            case GOB -> { // saved up for a special occasion
                if (tick < 22) face(target, 20);
                if (tick != 22) return;
                AcidGlob gob = new AcidGlob(level(), this);
                Vec3 from = ahead(1.3, 3), d = (target == null ? ahead(9, 0) : target.position()).subtract(from);
                gob.setPos(from);
                gob.shoot(d.x, d.y + d.horizontalDistance() * 0.22, d.z, 1.1F, 1);
                level().addFreshEntity(gob);
                sound(SoundEvents.LLAMA_SPIT, 4, 0.4F);
                dribble();
            }
            case CARAVAN -> {
                if (tick == 14) sound(SoundEvents.LLAMA_AMBIENT, 5, 0.6F);
                if (tick == 20) reinforce(EntityType.LLAMA, 3);
            }
            case DRY -> {
                if (tick % 16 == 2) sound(SoundEvents.PANDA_WORRIED_AMBIENT, 4, 0.6F);
                if (tick == 70) wet = 3;
            }
            default -> {}
        }
    }

    /** Every third time there is nothing left. */
    private void dribble() { if (--wet <= 0) queueAttack(DRY); }

    @Override
    public boolean causeFallDamage(float distance, float power, DamageSource source) { return super.causeFallDamage(distance - 6, power, source); }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putByte("Coat", entityData.get(COAT).byteValue());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Coat")) wear(tag.getByte("Coat"));
    }
}
