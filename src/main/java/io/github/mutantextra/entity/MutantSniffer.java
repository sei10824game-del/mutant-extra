package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Predicate;

/** Older than anything it steps on. Things grow wherever it does. */
public class MutantSniffer extends MutantAnimal {
    public static final int BUTT = 0, CLODS = 1, SOW = 2, SNEEZE = 3, FLOP = 4, DIG = 5;
    private static final Predicate<ItemStack> SEEDS = i -> i.is(Items.TORCHFLOWER_SEEDS) || i.is(Items.PITCHER_POD);

    public MutantSniffer(EntityType<? extends MutantSniffer> type, Level level) {
        super(type, level, Sniffer.class, new Attack(36, 14, 0, 3.4), new Attack(56, 100, 5, 22), new Attack(60, 170, 0, 10), new Attack(64, 180, 0, 13), new Attack(60, 140, 4, 13), new Attack(90, 200, 0, 60));
        exposedIn(DIG);
        voice(SoundEvents.SNIFFER_IDLE, SoundEvents.SNIFFER_HURT, SoundEvents.SNIFFER_DEATH);
    }

    public static AttributeSupplier.Builder attributes() { return stats(340, 14, 0.22, 8); }

    @Override
    protected boolean canStart(int id, LivingEntity target) { return id != DIG || onGround() && nearbyItem(SEEDS, 10) != null; }

    @Override
    protected int choose(List<Integer> usable) { return usable.contains(DIG) ? DIG : super.choose(usable); }

    private void dirt(Vec3 at, int count, double spread) { particles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.ROOTED_DIRT.defaultBlockState()), at, count, spread, 0.15); }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case BUTT -> {
                if (tick < 11) face(target, 20);
                if (tick != 12) return;
                strike(ahead(3, 1), 2.8, 1.2F, 1.4, 0.4);
                sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 3, 0.5F);
            }
            case CLODS -> {
                if (tick < 36) face(target, 14);
                if (tick < 40 && tick % 11 == 10) sound(SoundEvents.SNIFFER_DIGGING, 3, 0.8F);
                if (tick != 16 && tick != 27 && tick != 38) return;
                dirt(ahead(3, 0.2), 40, 0.6);
                Shard.lob(MutantExtra.CLOD.get(), this, ahead(3, 1.2), target == null ? ahead(10, 0) : target.position().add((random.nextDouble() - 0.5) * 2, 0, (random.nextDouble() - 0.5) * 2), 20);
                sound(SoundEvents.ROOTED_DIRT_BREAK, 3, 0.6F);
            }
            case SOW -> {
                if (tick == 4) sound(SoundEvents.SNIFFER_SCENTING, 4, 0.7F);
                if (tick != 20 || !(level() instanceof ServerLevel server)) return;
                for (int i = 0; i < 12; i++) Spike.line((i % 2 == 0 ? MutantExtra.TORCHFLOWER : MutantExtra.PITCHER_PLANT).get(), server, this, position().add(Vec3.directionFromRotation(0, i * 30).scale(2.6)), i * 30, 7, 0.65F * (float) getAttributeValue(Attributes.ATTACK_DAMAGE));
                dirt(position(), 80, 1.8);
                sound(SoundEvents.SNIFFER_DROP_SEED, 4, 0.6F);
                sound(SoundEvents.GENERIC_EXPLODE, 1, 0.8F);
            }
            case SNEEZE -> { // first in, then out
                if (tick < 36) face(target, 10);
                if (tick >= 8 && tick < 34) {
                    for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(12), this::canStrike)) if (inFront(e.position())) push(e, ahead(3, 0.5).subtract(e.position()), 0.13, 0.01);
                    if (tick % 3 == 0) particles(ParticleTypes.CLOUD, ahead(5, 1.2), 5, 1.4, 0.02);
                    if (tick % 9 == 0) sound(SoundEvents.SNIFFER_SNIFFING, 4, 0.7F);
                }
                if (tick != 42) return;
                for (int i = 1; i < 5; i++) particles(ParticleTypes.SPIT, ahead(2 + i * 1.6, 1.1), 20, 0.4 + i * 0.2, 0.2);
                sound(SoundEvents.PANDA_SNEEZE, 6, 0.4F);
                for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(9), this::canStrike)) {
                    if (!inFront(e.position()) || !hit(e, 1.3F)) continue;
                    push(e, forward(), 2.4, 0.5);
                    e.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 160), this);
                }
            }
            case FLOP -> {
                if (tick < 18) face(target, 20);
                if (tick == 18) {
                    jumpAt(target == null ? ahead(7, 0) : target.position(), 0.75);
                    sound(SoundEvents.SNIFFER_HAPPY, 4, 0.5F);
                }
                if (tick < 22 || !onGround() && !isInWater()) return;
                strike(position().add(0, 0.6, 0), 4.6, 1.5F, 1, 0.6);
                dirt(position(), 120, 2.6);
                sound(SoundEvents.GENERIC_EXPLODE, 2, 0.6F);
                endAttack();
            }
            case DIG -> {
                if (tick == 0) {
                    ItemEntity seed = nearbyItem(SEEDS, 10);
                    if (seed == null) {
                        endAttack();
                        return;
                    }
                    seed.getItem().shrink(1);
                    if (seed.getItem().isEmpty()) seed.discard();
                    sound(SoundEvents.SNIFFER_SEARCHING, 4, 0.8F);
                }
                if (tick > 14 && tick < 80) {
                    if (tick % 4 == 0) dirt(ahead(3, 0.2), 14, 0.5);
                    if (tick % 10 == 0) sound(SoundEvents.SNIFFER_DIGGING, 3, 0.8F);
                }
                if (tick == 82) {
                    spawnAtLocation(random.nextBoolean() ? Items.TORCHFLOWER : Items.PITCHER_PLANT);
                    sound(SoundEvents.SNIFFER_DIGGING_STOP, 3, 0.8F);
                }
            }
            default -> {}
        }
    }

    @Override
    public boolean causeFallDamage(float distance, float power, DamageSource source) { return false; }
}
