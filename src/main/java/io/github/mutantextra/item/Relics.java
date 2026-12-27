package io.github.mutantextra.item;

import io.github.mutantextra.MutantExtra;
import io.github.mutantextra.entity.MutantMob;
import io.github.mutantextra.entity.Shard;
import io.github.mutantextra.entity.Spike;
import io.github.mutantextra.entity.ThrownCleaver;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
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

    /** Mutant Polar Bear. */
    public static Item glacierPaw() {
        return new Relic(650, 10, 1.3, (level, player) -> {
            for (int i = -1; i <= 1; i++) Spike.line(MutantExtra.ICE_SPIKE.get(), level, player, player.position().add(heading(player).yRot(i * -0.35F).scale(1.5)), player.getYRot() + i * 20, 8, 8);
            MutantItems.play(level, player, SoundEvents.GLASS_BREAK, 0.6F);
            return 60;
        }, (level, player) -> {
            for (LivingEntity e : around(player, 7)) if (strike(player, e, 5)) {
                if (e.canFreeze()) e.setTicksFrozen(e.getTicksRequiredToFreeze() + 160);
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 2), player);
                MutantMob.push(e, e.position().subtract(player.position()), 0.6, 0.2);
            }
            puff(level, ParticleTypes.SNOWFLAKE, player.position().add(0, 1, 0), 160, 2.4, 0.2);
            MutantItems.play(level, player, SoundEvents.POLAR_BEAR_WARNING, 0.6F);
            return 160;
        });
    }

    /** Mutant Goat. */
    public static Item echoHorn() {
        return new Relic(500, 7, 1.6, (level, player) -> {
            for (LivingEntity e : ahead(player, 10)) {
                strike(player, e, 6);
                MutantMob.push(e, e.position().subtract(player.position()), 2.2, 0.5);
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1), player);
            }
            for (int i = 2; i < 10; i += 2) puff(level, ParticleTypes.SONIC_BOOM, player.getEyePosition().add(player.getLookAngle().scale(i)), 1, 0, 0);
            MutantItems.play(level, player, SoundEvents.GOAT_SCREAMING_AMBIENT, 0.6F);
            return 80;
        }, (level, player) -> {
            if (!player.onGround()) return 5;
            dash(player, 0.4, 1.5);
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 120));
            puff(level, ParticleTypes.CLOUD, player.position(), 30, 0.5, 0.1);
            MutantItems.play(level, player, SoundEvents.GOAT_LONG_JUMP, 0.7F);
            return 60;
        });
    }

    /** Mutant Panda. */
    public static Item bambooStaff() {
        return new Relic(700, 9, 1.5, (level, player) -> {
            for (int i = -1; i <= 1; i++) {
                Shard javelin = new Shard(MutantExtra.BAMBOO_JAVELIN.get(), level, player);
                javelin.setPos(player.getEyePosition().add(player.getLookAngle().scale(0.5)));
                javelin.shootFromRotation(player, player.getXRot(), player.getYRot() + i * 9, 0, 1.8F, 0);
                level.addFreshEntity(javelin);
            }
            MutantItems.play(level, player, SoundEvents.TRIDENT_THROW, 0.9F);
            return 40;
        }, (level, player) -> {
            player.heal(8);
            player.getFoodData().eat(6, 0.8F);
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1));
            MutantItems.play(level, player, SoundEvents.PANDA_EAT, 0.8F);
            return 500;
        });
    }

    /** Mutant Fox. */
    public static Item foxfireTail() {
        return new Relic(500, 7, 1.7, (level, player) -> {
            wisps(level, player, MutantExtra.FOXFIRE.get(), 5, 0.7F);
            MutantItems.play(level, player, SoundEvents.FOX_SCREECH, 0.8F);
            return 60;
        }, (level, player) -> {
            player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 200));
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200, 1));
            for (Mob mob : level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(24), m -> m.getTarget() == player)) mob.setTarget(null);
            puff(level, ParticleTypes.SOUL_FIRE_FLAME, player.position().add(0, 1, 0), 50, 0.5, 0.06);
            MutantItems.play(level, player, SoundEvents.ILLUSIONER_MIRROR_MOVE, 1.2F);
            return 600;
        });
    }

    private static void wisps(ServerLevel level, Player player, EntityType<Shard> type, int count, float speed) {
        List<LivingEntity> prey = ahead(player, 22);
        for (int i = 0; i < count; i++) {
            Shard wisp = new Shard(type, level, player).chase(prey.isEmpty() ? null : prey.get(i % prey.size()));
            wisp.setPos(player.getEyePosition());
            Vec3 d = player.getLookAngle().yRot((i - (count - 1) / 2F) * 0.35F);
            wisp.shoot(d.x, d.y + 0.3, d.z, speed, 0);
            level.addFreshEntity(wisp);
        }
    }

    /** Mutant Squid. */
    public static Item krakenInk() {
        return new Relic(500, 7, 1.6, (level, player) -> {
            LivingEntity prey = inSight(player, 20);
            Vec3 to = prey == null ? player.position().add(heading(player).scale(9)) : prey.position(), side = heading(player).yRot(Mth.HALF_PI);
            for (int i = -1; i <= 1; i++) Shard.lob(MutantExtra.INK_BOMB.get(), player, player.getEyePosition(), to.add(side.scale(i * 1.6)), 18);
            MutantItems.play(level, player, SoundEvents.SQUID_SQUIRT, 0.7F);
            return 50;
        }, (level, player) -> {
            for (LivingEntity e : around(player, 9)) {
                strike(player, e, 4);
                MutantMob.push(e, player.position().subtract(e.position()), Math.min(1.8, e.distanceTo(player) * 0.24), 0.25);
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 2), player);
            }
            puff(level, ParticleTypes.SQUID_INK, player.position().add(0, 1, 0), 60, 2.4, 0.02);
            MutantItems.play(level, player, SoundEvents.SLIME_BLOCK_PLACE, 0.5F);
            return 120;
        });
    }

    /** Mutant Glow Squid. */
    public static Item abyssLantern() {
        return new Relic(500, 6, 1.7, (level, player) -> {
            wisps(level, player, MutantExtra.GLOW_ORB.get(), 4, 0.65F);
            MutantItems.play(level, player, SoundEvents.GLOW_SQUID_SQUIRT, 1.1F);
            return 50;
        }, (level, player) -> {
            for (LivingEntity e : around(player, 10)) {
                strike(player, e, 3);
                e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 160, 1), player);
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 160, 1), player);
                e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 160), player);
                if (e instanceof Mob mob && mob.canChangeDimensions()) mob.setTarget(null);
            }
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 1200));
            puff(level, ParticleTypes.FLASH, player.getEyePosition(), 1, 0, 0);
            puff(level, ParticleTypes.GLOW, player.getEyePosition(), 80, 2, 0.2);
            MutantItems.play(level, player, SoundEvents.FIREWORK_ROCKET_BLAST, 0.7F);
            return 240;
        });
    }

    /** Mutant Dolphin. */
    public static Item sonarFin() {
        return new Relic(600, 9, 1.6, (level, player) -> {
            Vec3 eye = player.getEyePosition(), aim = player.getLookAngle();
            for (LivingEntity e : around(player, 16)) {
                Vec3 d = e.getBoundingBox().getCenter().subtract(eye);
                if (d.normalize().dot(aim) < 0.94 || !strike(player, e, 8)) continue;
                MutantMob.push(e, aim, 1, 0.25);
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1), player);
            }
            for (int i = 1; i < 16; i += 2) puff(level, ParticleTypes.SONIC_BOOM, eye.add(aim.scale(i)), 1, 0, 0);
            MutantItems.play(level, player, SoundEvents.DOLPHIN_AMBIENT, 0.6F);
            return 60;
        }, (level, player) -> {
            player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 1200));
            player.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 1200));
            MutantItems.play(level, player, SoundEvents.DOLPHIN_PLAY, 0.8F);
            return 600;
        });
    }

    /** Mutant Pufferfish. */
    public static Item pufferMace() {
        return new Relic(600, 10, 1.1, (level, player) -> {
            for (LivingEntity e : around(player, 4.5)) if (strike(player, e, 8)) {
                MutantMob.push(e, e.position().subtract(player.position()), 1.2, 0.4);
                e.addEffect(new MobEffectInstance(MobEffects.POISON, 120, 1), player);
            }
            puff(level, ParticleTypes.CLOUD, player.position().add(0, 1, 0), 30, 1.2, 0.1);
            MutantItems.play(level, player, SoundEvents.PUFFER_FISH_BLOW_UP, 0.6F);
            return 70;
        }, (level, player) -> {
            for (int i = 0; i < 12; i++) {
                Shard spine = new Shard(MutantExtra.PUFFER_SPINE.get(), level, player);
                spine.setPos(player.getX(), player.getY() + 1, player.getZ());
                Vec3 d = heading(player).yRot(i * Mth.TWO_PI / 12);
                spine.shoot(d.x, 0.02, d.z, 1.1F, 0);
                level.addFreshEntity(spine);
            }
            MutantItems.play(level, player, SoundEvents.PUFFER_FISH_STING, 0.7F);
            return 70;
        });
    }

    /** Mutant Turtle. */
    public static Item tidewornShell() {
        return new Relic(900, 8, 1.1, (level, player) -> {
            dash(player, 1.6, 0.25);
            for (LivingEntity e : ahead(player, 6)) if (strike(player, e, 9)) MutantMob.push(e, heading(player), 0.9, 0.5);
            puff(level, ParticleTypes.SWEEP_ATTACK, player.position().add(heading(player).scale(1.5)).add(0, 1, 0), 8, 1.2, 0);
            MutantItems.play(level, player, SoundEvents.SHIELD_BLOCK, 0.6F);
            return 50;
        }, (level, player) -> {
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 3));
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 3));
            player.clearFire();
            MutantItems.play(level, player, SoundEvents.ARMOR_EQUIP_TURTLE, 0.6F);
            return 500;
        });
    }
}
