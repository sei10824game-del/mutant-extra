package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Predicate;

/** Everything has its price, and everything in that pack can be thrown. */
public class MutantWanderingTrader extends MutantAnimal {
    public static final int STAFF = 0, FLASKS = 1, VANISH = 2, WARES = 3, MILK = 4, DEAL = 5, STUNNED = 6;
    private static final Predicate<ItemStack> MONEY = i -> i.is(Items.EMERALD) || i.is(Items.EMERALD_BLOCK);
    private static final Item[] GOODS = {Items.NAUTILUS_SHELL, Items.BLUE_ICE, Items.SLIME_BALL, Items.GUNPOWDER, Items.PUFFERFISH_BUCKET, Items.TROPICAL_FISH_BUCKET, Items.PODZOL, Items.GLOWSTONE, Items.LILY_PAD, Items.SEA_PICKLE, Items.NAME_TAG, Items.ENDER_PEARL, Items.GOLDEN_CARROT, Items.EXPERIENCE_BOTTLE};

    private float spilt;

    public MutantWanderingTrader(EntityType<? extends MutantWanderingTrader> type, Level level) {
        super(type, level, WanderingTrader.class, new Attack(34, 14, 0, 3.2), new Attack(50, 90, 4, 18), new Attack(64, 260, 0, 20), new Attack(60, 130, 4, 20), new Attack(60, 400, 0, 60), new Attack(64, 120, 0, 60), new Attack(70, 0, 0, -1));
        exposedIn(MILK, STUNNED);
        voice(SoundEvents.WANDERING_TRADER_AMBIENT, SoundEvents.WANDERING_TRADER_HURT, SoundEvents.WANDERING_TRADER_DEATH);
    }

    public static AttributeSupplier.Builder attributes() { return stats(200, 11, 0.29, 5); }

    @Override
    protected boolean canStart(int id, LivingEntity target) { return switch (id) { case DEAL -> nearbyItem(MONEY, 10) != null; case MILK -> getHealth() < getMaxHealth() * 0.5F; default -> true; }; }

    @Override
    protected int choose(List<Integer> usable) { return usable.contains(DEAL) ? DEAL : usable.contains(MILK) ? MILK : super.choose(usable); }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case STAFF -> {
                if (tick < 9) face(target, 25);
                if (tick != 10 && tick != 20) return;
                strike(ahead(1.9, 1.1), 2.5, 0.8F, 0.7, 0.25);
                sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2, tick == 10 ? 0.8F : 1);
            }
            case FLASKS -> { // one from each of the upper hands, and one more
                if (tick < 34) face(target, 20);
                if (tick != 14 && tick != 24 && tick != 34) return;
                Shard.lob(MutantExtra.FLASK.get(), this, position().add(0, 3.2, 0), target == null ? ahead(8, 0) : target.position().add((random.nextDouble() - 0.5) * 2, 0, (random.nextDouble() - 0.5) * 2), 18);
                sound(SoundEvents.SPLASH_POTION_THROW, 3, 0.7F);
            }
            case VANISH -> { // the bubbles in the air give it away
                if (tick == 4) sound(SoundEvents.WANDERING_TRADER_DISAPPEARED, 3, 0.8F);
                if (tick == 14) {
                    setInvisible(true);
                    particles(ParticleTypes.POOF, position().add(0, 1.4, 0), 40, 0.7, 0.05);
                }
                if (tick > 14 && tick < 48) particles(ParticleTypes.WITCH, position().add(0, 1.4, 0), 1, 0.5, 0);
                if (tick == 40 && target != null) MutantEndermite.teleport(this, target.position().subtract(Vec3.directionFromRotation(0, target.getYHeadRot()).scale(2.4)));
                if (tick >= 40 && tick < 48) face(target, 60);
                if (tick != 48) return;
                setInvisible(false);
                strike(ahead(1.9, 1.1), 2.7, 1.5F, 1.1, 0.35);
                sound(SoundEvents.WANDERING_TRADER_REAPPEARED, 3, 0.8F);
            }
            case WARES -> {
                if (tick < 46) face(target, 20);
                if (tick < 12 || tick > 46 || tick % 5 != 0) return;
                List<EntityType<Shard>> wares = List.of(MutantExtra.PUFFER_SPINE.get(), MutantExtra.CARROT.get(), MutantExtra.CORAL_THORN.get(), MutantExtra.FEATHER.get(), MutantExtra.EMERALD.get());
                shoot(wares.get(random.nextInt(wares.size())), position().add(0, 2.8, 0), target, 0, 1.25F, 4);
                sound(SoundEvents.BUNDLE_DROP_CONTENTS, 3, 0.8F);
            }
            case MILK -> {
                if (tick == 0) spilt = 0;
                if (tick < 10 || tick > 50 || tick % 8 != 0) return;
                removeAllEffects();
                heal(7);
                sound(SoundEvents.WANDERING_TRADER_DRINK_MILK, 3, 0.7F);
            }
            case DEAL -> {
                if (tick == 0) {
                    ItemEntity money = nearbyItem(MONEY, 10);
                    if (money == null) {
                        endAttack();
                        return;
                    }
                    money.getItem().shrink(1);
                    if (money.getItem().isEmpty()) money.discard();
                    sound(SoundEvents.WANDERING_TRADER_TRADE, 3, 0.8F);
                }
                if (tick != 40) return;
                BehaviorUtils.throwItem(this, new ItemStack(GOODS[random.nextInt(GOODS.length)]), ahead(3, 0));
                setLastHurtByMob(null);
                setTarget(null); // a customer is a customer
                sound(SoundEvents.WANDERING_TRADER_YES, 3, 0.8F);
                particles(ParticleTypes.HAPPY_VILLAGER, position().add(0, 2.4, 0), 12, 0.8, 0);
            }
            case STUNNED -> {
                setInvisible(false);
                reel(tick, 70, 2.8);
            }
            default -> {}
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        float before = getHealth();
        if (!super.hurt(source, amount)) return false;
        if (level().isClientSide || !isAlive()) return true;
        if (attack() == VANISH && isInvisible()) queueAttack(STUNNED); // there you are
        else if (attack() == MILK && (spilt += before - getHealth()) >= 18) {
            sound(SoundEvents.GLASS_BREAK, 2, 0.8F);
            queueAttack(STUNNED);
        }
        return true;
    }

    @Override
    protected void endAttack() {
        if (attack() == VANISH) setInvisible(false);
        super.endAttack();
    }
}
