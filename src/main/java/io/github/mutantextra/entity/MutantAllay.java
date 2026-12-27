package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Predicate;

/** Has been collecting for a long time, and does not ask whose it is any more. */
public class MutantAllay extends MutantFlier {
    public static final int THROW = 0, SNATCH = 1, GATHER = 2, SONG = 3, DANCE = 4;
    private static final Predicate<ItemStack> SHARD = i -> i.is(Items.AMETHYST_SHARD);

    /** It dances for a shard even without any music. */
    private boolean treated;

    public MutantAllay(EntityType<? extends MutantAllay> type, Level level) {
        super(type, level, Allay.class, DANCE, new Attack(50, 80, 4, 20), new Attack(44, 90, 0, 14), new Attack(64, 180, 0, 11), new Attack(56, 130, 4, 24), new Attack(100, 200, 0, 60));
        voice(SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM, SoundEvents.ALLAY_HURT, SoundEvents.ALLAY_DEATH);
    }

    public static AttributeSupplier.Builder attributes() { return stats(150, 9, 0.35, 3); }

    @Override
    protected boolean canStart(int id, LivingEntity target) { return id != DANCE || hearsMusic() || nearbyItem(SHARD, 10) != null; }

    @Override
    protected int choose(List<Integer> usable) { return usable.contains(DANCE) ? DANCE : super.choose(usable); }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case THROW -> { // the heavy things first
                if (tick < 36) face(target, 20);
                if (tick != 14 && tick != 25 && tick != 36) return;
                Shard.lob(MutantExtra.TREASURE.get(), this, ahead(1, 1.6), target == null ? ahead(9, 0) : target.position().add(target.getDeltaMovement().multiply(6, 0, 6)), 18);
                sound(SoundEvents.ALLAY_THROW, 4, 0.6F);
            }
            case SNATCH -> {
                if (tick < 12) {
                    face(target, 25);
                    setDeltaMovement(getDeltaMovement().add(0, 0.02, 0));
                } else if (target == null || tick > 36) endAttack();
                else {
                    face(target, 14);
                    if (!dive(target, 0.9)) return;
                    if (canStrike(target) && hit(target, 0.9F)) takeFrom(target);
                    setDeltaMovement(forward().scale(-0.4).add(0, 0.6, 0));
                    endAttack();
                }
            }
            case GATHER -> { // everything here is hers now
                if (tick < 40) {
                    for (Entity e : level().getEntities(this, getBoundingBox().inflate(11), e -> e instanceof ItemEntity || canStrike(e))) push(e, position().add(0, 0.5, 0).subtract(e.position()), e instanceof ItemEntity ? 0.12 : 0.11, 0.02);
                    if (tick % 3 == 0) particles(ParticleTypes.ENCHANT, position().add(0, 1.4, 0), 24, 3, 1);
                    if (tick % 12 == 2) sound(SoundEvents.ALLAY_ITEM_TAKEN, 4, 0.5F + tick * 0.02F);
                }
                if (tick != 46) return;
                strike(position().add(0, 0.8, 0), 4.4, 1.5F, 1.4, 0.5);
                particles(ParticleTypes.END_ROD, position().add(0, 1.2, 0), 60, 0.4, 0.4);
                sound(SoundEvents.AMETHYST_BLOCK_BREAK, 5, 0.6F);
            }
            case SONG -> {
                face(target, 20);
                if (tick < 12 || tick > 44 || tick % 8 != 4) return;
                Shard note = new Shard(MutantExtra.REFRAIN.get(), level(), this).chase(target);
                note.setPos(position().add(0, 2, 0));
                Vec3 d = forward().yRot((tick % 16 == 4 ? 1 : -1) * 0.9F).add(0, 0.4, 0);
                note.shoot(d.x, d.y, d.z, 0.65F, 0);
                level().addFreshEntity(note);
                playSound(SoundEvents.NOTE_BLOCK_CHIME.value(), 4, (float) Math.pow(2, (tick / 8 * 3 - 6) / 12.0));
            }
            case DANCE -> {
                if (tick == 0) {
                    ItemEntity shard = nearbyItem(SHARD, 10);
                    treated = shard != null && !hearsMusic();
                    if (treated) {
                        shard.getItem().shrink(1);
                        if (shard.getItem().isEmpty()) shard.discard();
                        sound(SoundEvents.AMETHYST_BLOCK_CHIME, 4, 1);
                        if (level() instanceof ServerLevel server) EntityType.ALLAY.spawn(server, blockPosition(), MobSpawnType.BREEDING); // as the small ones do
                    }
                }
                if (tick % 10 == 0) particles(ParticleTypes.NOTE, position().add(0, 2.4, 0), 3, 0.6, 1);
                if (!treated && !hearsMusic()) endAttack();
            }
            default -> {}
        }
    }

    /** Whatever it holds goes flying, and can be picked up again. */
    private void takeFrom(LivingEntity target) {
        ItemStack taken = target.getMainHandItem();
        if (taken.isEmpty()) return;
        target.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        ItemEntity loot = new ItemEntity(level(), getX(), getY() + 1, getZ(), taken);
        loot.setDeltaMovement(forward().yRot((random.nextFloat() - 0.5F) * 2).scale(0.5).add(0, 0.4, 0));
        loot.setPickUpDelay(15);
        level().addFreshEntity(loot);
        sound(SoundEvents.ALLAY_ITEM_TAKEN, 4, 0.8F);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide && tickCount % 20 == 0 && getTarget() == null) heal(2);
    }
}
