package io.github.mutantextra.item;

import io.github.mutantextra.MutantExtra;
import io.github.mutantextra.entity.MutantMob;
import io.github.mutantextra.entity.Spike;
import io.github.mutantextra.entity.ThrownCleaver;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.List;

/** Trophies that keep no state of their own: one thing to do on use, another while sneaking. Everything here runs on the server. */
public final class Relics {
    private Relics() {}

    private interface Use { int apply(ServerLevel level, Player player); }

    private static class Relic extends MutantItems.Trophy {
        private final Use use, sneak;

        Relic(int durability, double damage, double speed, Use use, Use sneak) {
            super(durability, 0, damage, speed);
            this.use = use;
            this.sneak = sneak;
        }

        @Override
        protected int activate(ServerLevel level, Player player, ItemStack stack) { return (player.isShiftKeyDown() ? sneak : use).apply(level, player); }
    }

    // ---- what they have in common

    private static List<LivingEntity> around(Player player, double radius) {
        return player.level().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(radius), e -> MutantItems.mayHarm(player, e) && e.distanceTo(player) < radius + e.getBbWidth() / 2 && player.hasLineOfSight(e));
    }

    private static List<LivingEntity> ahead(Player player, double range) {
        return around(player, range).stream().filter(e -> e.position().subtract(player.position()).multiply(1, 0, 1).normalize().dot(heading(player)) > 0.6).toList();
    }

    /** Whatever the player looks at, up to {@code range} blocks away. */
    @Nullable
    private static LivingEntity inSight(Player player, double range) {
        Vec3 eye = player.getEyePosition(), look = player.getLookAngle();
        return around(player, range).stream().filter(e -> e.getBoundingBox().inflate(0.4).clip(eye, eye.add(look.scale(range))).isPresent()).min(Comparator.comparingDouble(player::distanceToSqr)).orElse(null);
    }

    private static Vec3 heading(Player player) { return Vec3.directionFromRotation(0, player.getYRot()); }

    private static boolean strike(Player player, LivingEntity e, float damage) { return e.hurt(player.damageSources().playerAttack(player), damage); }

    private static void dash(Player player, double speed, double lift) {
        player.setDeltaMovement(heading(player).scale(speed).add(0, lift, 0));
        player.hurtMarked = true;
        player.fallDistance = 0;
    }

    private static void puff(ServerLevel level, ParticleOptions type, Vec3 at, int count, double spread, double speed) { level.sendParticles(type, at.x, at.y, at.z, count, spread, spread, spread, speed); }

    // ---- the trophies

    /** Mutant Zombified Piglin. */
    public static Item cursedFalchion() {
        return new Relic(700, 11, 1.2, (level, player) -> {
            LivingEntity prey = inSight(player, 14);
            if (prey == null) return 10;
            if (strike(player, prey, 4)) MutantMob.push(prey, player.position().subtract(prey.position()), Math.min(2, prey.distanceTo(player) * 0.24), 0.35);
            for (int i = 1; i < 12; i++) puff(level, ParticleTypes.SOUL, player.getEyePosition().lerp(prey.getBoundingBox().getCenter(), i / 12.0), 1, 0.05, 0.01);
            MutantItems.play(level, player, SoundEvents.CHAIN_PLACE, 0.6F);
            return 50;
        }, (level, player) -> {
            for (LivingEntity e : around(player, 4)) if (strike(player, e, 10)) MutantMob.push(e, e.position().subtract(player.position()), 0.9, 0.3);
            puff(level, ParticleTypes.SWEEP_ATTACK, player.position().add(0, 1, 0), 10, 1.6, 0);
            MutantItems.play(level, player, SoundEvents.PLAYER_ATTACK_SWEEP, 0.6F);
            return 90;
        });
    }

    /** Mutant Piglin Brute. */
    public static Item bastionFlail() {
        return new Relic(800, 12, 0.9, (level, player) -> {
            ThrownCleaver ball = new ThrownCleaver(MutantExtra.FLAIL_BALL.get(), level, player, 12);
            ball.setPos(player.getX(), player.getEyeY() - 0.4, player.getZ());
            ball.setDeltaMovement(player.getLookAngle().scale(1.4));
            level.addFreshEntity(ball);
            MutantItems.play(level, player, SoundEvents.CHAIN_BREAK, 0.6F);
            return 45;
        }, (level, player) -> {
            for (int i = 0; i < 8; i++) Spike.line(MutantExtra.BLACKSTONE_SPIKE.get(), level, player, player.position().add(Vec3.directionFromRotation(0, i * 45).scale(1.6)), i * 45, 5, 9);
            MutantItems.play(level, player, SoundEvents.GENERIC_EXPLODE, 0.8F);
            return 140;
        });
    }

    /** Mutant Zoglin. */
    public static Item rottenTusk() {
        return new Relic(600, 10, 1.3, (level, player) -> {
            for (LivingEntity e : ahead(player, 4)) {
                strike(player, e, 9);
                MutantMob.push(e, heading(player), 0.5, 0.95); // a shield does not help here
            }
            MutantItems.play(level, player, SoundEvents.ZOGLIN_ATTACK, 0.8F);
            return 50;
        }, (level, player) -> {
            for (LivingEntity e : ahead(player, 7)) if (strike(player, e, 4)) e.addEffect(new MobEffectInstance(MobEffects.WITHER, 140, 1), player);
            for (int i = 0; i < 60; i++) {
                Vec3 d = heading(player).yRot((level.random.nextFloat() - 0.5F)).scale(0.3 + level.random.nextDouble() * 0.4);
                level.sendParticles(ParticleTypes.SNEEZE, player.getX(), player.getEyeY() - 0.2, player.getZ(), 0, d.x, (level.random.nextDouble() - 0.6) * 0.15, d.z, 1);
            }
            MutantItems.play(level, player, SoundEvents.HUSK_AMBIENT, 0.5F);
            return 120;
        });
    }

    /** Mutant Strider. */
    public static Item lavaStilt() {
        return new Relic(550, 9, 1.4, (level, player) -> {
            dash(player, 1.9, 0.45);
            for (LivingEntity e : ahead(player, 7)) if (strike(player, e, 7)) e.setSecondsOnFire(5);
            for (int i = 0; i < 7; i++) puff(level, ParticleTypes.FLAME, player.position().add(heading(player).scale(i)).add(0, 0.2, 0), 8, 0.3, 0.02);
            MutantItems.play(level, player, SoundEvents.STRIDER_STEP_LAVA, 0.6F);
            return 40;
        }, (level, player) -> {
            player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 1200));
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 1200, 1));
            MutantItems.play(level, player, SoundEvents.STRIDER_HAPPY, 0.8F);
            return 1300;
        });
    }
}
