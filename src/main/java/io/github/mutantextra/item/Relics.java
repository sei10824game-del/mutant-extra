package io.github.mutantextra.item;

import io.github.mutantextra.entity.WebShot;
import io.github.mutantextra.entity.MutantChargedCreeper;
import io.github.mutantextra.entity.MutantWarden;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import io.github.mutantextra.MutantExtra;
import io.github.mutantextra.entity.MutantDonkey;
import io.github.mutantextra.entity.MutantMob;
import io.github.mutantextra.entity.Shard;
import io.github.mutantextra.entity.Spike;
import io.github.mutantextra.entity.ThrownCleaver;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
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

    /** Mutant Cod. */
    public static Item shoalCrown() {
        return new Relic(600, 7, 1.6, (level, player) -> {
            wisps(level, player, MutantExtra.COD_DART.get(), 6, 0.75F);
            MutantItems.play(level, player, SoundEvents.COD_FLOP, 0.7F);
            return 60;
        }, (level, player) -> {
            player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 400, 3));
            puff(level, ParticleTypes.BUBBLE_POP, player.position().add(0, 1, 0), 40, 1.2, 0.05);
            MutantItems.play(level, player, SoundEvents.PLAYER_SWIM, 0.7F);
            return 500;
        });
    }

    /** Mutant Salmon. */
    public static Item cataractHarpoon() {
        return new Relic(700, 11, 1.2, (level, player) -> {
            LivingEntity prey = inSight(player, 22);
            Vec3 vent = prey == null ? player.position().add(heading(player).scale(6)) : prey.position();
            for (LivingEntity e : around(player, 26)) if (e.distanceToSqr(vent) < 6.3 && strike(player, e, 8)) MutantMob.push(e, heading(player), 0.1, 1);
            for (int i = 0; i < 10; i++) puff(level, ParticleTypes.SPLASH, vent.add(0, i * 0.5, 0), 12, 0.5, 0.2);
            MutantItems.play(level, player, SoundEvents.GENERIC_SPLASH, 0.6F);
            return 60;
        }, (level, player) -> {
            dash(player, 2.1, 0.3);
            for (LivingEntity e : ahead(player, 8)) if (strike(player, e, 9)) MutantMob.push(e, heading(player), 0.6, 0.5);
            puff(level, ParticleTypes.SPLASH, player.position().add(0, 1, 0), 60, 0.8, 0.3);
            MutantItems.play(level, player, SoundEvents.TRIDENT_RIPTIDE_2, 0.9F);
            return 70;
        });
    }

    /** Mutant Tropical Fish. */
    public static Item coralFan() {
        return new Relic(600, 7, 2, (level, player) -> {
            for (int i = -3; i <= 3; i++) {
                Shard thorn = new Shard(MutantExtra.CORAL_THORN.get(), level, player);
                thorn.setPos(player.getEyePosition().subtract(0, 0.2, 0));
                Vec3 d = player.getLookAngle().yRot(i * 0.13F);
                thorn.shoot(d.x, d.y, d.z, 1.4F, 0);
                level.addFreshEntity(thorn);
            }
            MutantItems.play(level, player, SoundEvents.TRIDENT_THROW, 1.4F);
            return 40;
        }, (level, player) -> {
            for (LivingEntity e : around(player, 8)) {
                strike(player, e, 3);
                e.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 50, 1), player);
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 3), player);
                puff(level, ParticleTypes.BUBBLE_POP, e.getBoundingBox().getCenter(), 16, 0.6, 0.02);
            }
            MutantItems.play(level, player, SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, 1.2F);
            return 160;
        });
    }

    /** Mutant Axolotl. */
    public static Item regrownGill() {
        return new Relic(400, 5, 1.6, (level, player) -> {
            List<LivingEntity> friends = new ArrayList<>(level.getEntitiesOfClass(TamableAnimal.class, player.getBoundingBox().inflate(10), t -> player.getUUID().equals(t.getOwnerUUID())));
            friends.add(player);
            for (LivingEntity e : friends) {
                for (MobEffectInstance bad : List.copyOf(e.getActiveEffects())) if (bad.getEffect().getCategory() == MobEffectCategory.HARMFUL) e.removeEffect(bad.getEffect());
                e.heal(6);
                e.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 1), player);
                puff(level, ParticleTypes.HEART, e.position().add(0, e.getBbHeight(), 0), 4, 0.4, 0);
            }
            MutantItems.play(level, player, SoundEvents.AXOLOTL_IDLE_WATER, 0.7F);
            return 400;
        }, (level, player) -> {
            for (Mob hunter : level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(32), m -> m.getTarget() == player && m.canChangeDimensions())) hunter.setTarget(null);
            player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 100));
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 4));
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 3));
            MutantItems.play(level, player, SoundEvents.AXOLOTL_DEATH, 0.8F);
            return 900;
        });
    }

    /** Mutant Tadpole. */
    public static Item spawnSac() {
        return new Relic(500, 5, 1.6, (level, player) -> {
            LivingEntity prey = inSight(player, 20);
            Vec3 to = prey == null ? player.position().add(heading(player).scale(9)) : prey.position(), side = heading(player).yRot(Mth.HALF_PI);
            for (int i = -1; i <= 1; i++) Shard.lob(MutantExtra.JELLY_GLOB.get(), player, player.getEyePosition(), to.add(side.scale(i * 1.6)), 18);
            MutantItems.play(level, player, SoundEvents.SLIME_JUMP, 0.9F);
            return 50;
        }, (level, player) -> {
            player.addEffect(new MobEffectInstance(MobEffects.JUMP, 1200, 2));
            player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 1200));
            MutantItems.play(level, player, SoundEvents.FROG_LONG_JUMP, 1.2F);
            return 900;
        });
    }

    /** Mutant Frog. */
    public static Item frogTongue() {
        return new Relic(600, 8, 1.8, (level, player) -> {
            LivingEntity prey = inSight(player, 18);
            Vec3 eye = player.getEyePosition(), end = prey == null ? eye.add(player.getLookAngle().scale(18)) : prey.getBoundingBox().getCenter();
            var wall = level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            boolean caught = wall.getType() != HitResult.Type.MISS;
            if (caught) end = wall.getLocation();
            for (double d = 1; d < end.distanceTo(eye); d += 0.5) puff(level, ParticleTypes.ITEM_SLIME, eye.add(end.subtract(eye).normalize().scale(d)), 1, 0.02, 0);
            MutantItems.play(level, player, SoundEvents.FROG_TONGUE, 0.7F);
            if (prey != null && !caught && strike(player, prey, 7)) {
                Vec3 in = player.position().subtract(prey.position());
                MutantMob.push(prey, in, Math.min(2.4, in.length() * 0.26), 0.35);
            } else if (caught) {
                Vec3 pull = end.subtract(eye);
                player.setDeltaMovement(pull.normalize().scale(Math.min(2.2, 0.5 + pull.length() * 0.14)).add(0, 0.25, 0));
                player.hurtMarked = true;
                player.fallDistance = 0;
                player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 40));
            }
            return 35;
        }, (level, player) -> {
            for (LivingEntity e : around(player, 9)) if (strike(player, e, 5)) {
                MutantMob.push(e, e.position().subtract(player.position()), 1.7, 0.45);
                e.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100), player);
            }
            puff(level, ParticleTypes.SONIC_BOOM, player.position().add(0, 1, 0), 1, 0, 0);
            MutantItems.play(level, player, SoundEvents.FROG_AMBIENT, 0.4F);
            return 120;
        });
    }

    private static void bolt(ServerLevel level, Vec3 at) {
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt == null) return;
        bolt.moveTo(at);
        bolt.setVisualOnly(true);
        level.addFreshEntity(bolt);
    }

    /** Mutant Horse. */
    public static Item eightfoldShoe() {
        return new Relic(700, 8, 1.4, (level, player) -> {
            dash(player, 1.9, 0.3);
            for (LivingEntity e : ahead(player, 8)) if (strike(player, e, 10)) MutantMob.push(e, heading(player), 1.1, 0.5);
            puff(level, ParticleTypes.POOF, player.position().add(0, 0.3, 0), 30, 1, 0.08);
            MutantItems.play(level, player, SoundEvents.HORSE_GALLOP, 0.7F);
            return 60;
        }, (level, player) -> {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 600, 2));
            player.addEffect(new MobEffectInstance(MobEffects.JUMP, 600, 1));
            MutantItems.play(level, player, SoundEvents.HORSE_AMBIENT, 0.6F);
            return 800;
        });
    }

    /** Mutant Donkey. */
    public static Item tradersSaddlebag() {
        return new Relic(500, 6, 1.2, (level, player) -> {
            lobThree(level, player, MutantExtra.CRATE.get());
            MutantItems.play(level, player, SoundEvents.DONKEY_CHEST, 0.7F);
            return 60;
        }, (level, player) -> {
            ItemStack found = MutantDonkey.rummage(player.getRandom());
            if (!player.getInventory().add(found)) player.drop(found, false);
            MutantItems.play(level, player, SoundEvents.BUNDLE_REMOVE_ONE, 0.7F);
            return 2400;
        });
    }

    /** Mutant Mule. */
    public static Item quarrelBit() {
        return new Relic(700, 9, 1.6, (level, player) -> {
            for (LivingEntity e : ahead(player, 5)) {
                strike(player, e, 6);
                e.invulnerableTime = 0; // the other head has its own opinion
                if (strike(player, e, 6)) MutantMob.push(e, heading(player), 1, 0.35);
            }
            puff(level, ParticleTypes.SWEEP_ATTACK, player.position().add(heading(player).scale(2)).add(0, 1, 0), 4, 0.8, 0);
            MutantItems.play(level, player, SoundEvents.MULE_ANGRY, 0.9F);
            return 40;
        }, (level, player) -> {
            for (LivingEntity e : around(player, 6)) if (strike(player, e, 5)) MutantMob.push(e, e.position().subtract(player.position()), 0.1, 1.15);
            puff(level, ParticleTypes.POOF, player.position().add(0, 0.3, 0), 40, 2.4, 0.05);
            MutantItems.play(level, player, SoundEvents.PLAYER_ATTACK_KNOCKBACK, 0.5F);
            return 110;
        });
    }

    /** Mutant Skeleton Horse. */
    public static Item stormRib() {
        return new Relic(600, 9, 1.8, (level, player) -> {
            LivingEntity prey = inSight(player, 28);
            if (prey == null) return 10;
            bolt(level, prey.position());
            strike(player, prey, 12);
            return 50;
        }, (level, player) -> {
            for (LivingEntity e : around(player, 11)) {
                bolt(level, e.position());
                if (strike(player, e, 9)) e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2), player);
            }
            MutantItems.play(level, player, SoundEvents.SKELETON_HORSE_AMBIENT, 0.6F);
            return 260;
        });
    }

    /** Mutant Zombie Horse. */
    public static Item rottenSkull() {
        return new Relic(500, 7, 1.4, (level, player) -> {
            wisps(level, player, MutantExtra.HORSE_HEAD.get(), 1, 0.8F);
            MutantItems.play(level, player, SoundEvents.ZOMBIE_HORSE_DEATH, 0.8F);
            return 60;
        }, (level, player) -> {
            for (LivingEntity e : around(player, 8)) {
                strike(player, e, 3);
                e.addEffect(new MobEffectInstance(MobEffects.WITHER, 120, 1), player);
                e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200, 1), player);
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200), player);
            }
            puff(level, ParticleTypes.ITEM_SLIME, player.position().add(0, 1, 0), 90, 3, 0.05);
            MutantItems.play(level, player, SoundEvents.PANDA_SNEEZE, 0.4F);
            return 200;
        });
    }

    /** Three of them side by side, somewhere near whoever is in sight. */
    private static void lobThree(ServerLevel level, Player player, EntityType<Shard> type) {
        LivingEntity prey = inSight(player, 20);
        Vec3 to = prey == null ? player.position().add(heading(player).scale(9)) : prey.position(), side = heading(player).yRot(Mth.HALF_PI);
        for (int i = -1; i <= 1; i++) Shard.lob(type, player, player.getEyePosition(), to.add(side.scale(i * 1.7)), 18);
    }

    /** Mutant Camel. */
    public static Item duneWaterskin() {
        return new Relic(500, 6, 1.4, (level, player) -> {
            for (LivingEntity e : around(player, 7)) if (strike(player, e, 6)) {
                e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 100), player);
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1), player);
            }
            puff(level, new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, Blocks.SAND.defaultBlockState()), player.position().add(0, 1, 0), 200, 3, 0.3);
            MutantItems.play(level, player, SoundEvents.SAND_BREAK, 0.5F);
            return 120;
        }, (level, player) -> {
            player.heal(10);
            player.clearFire();
            player.getFoodData().eat(4, 0.6F);
            MutantItems.play(level, player, SoundEvents.GENERIC_DRINK, 0.7F);
            return 700;
        });
    }

    /** Mutant Llama. */
    public static Item spitGland() {
        return new Relic(500, 6, 1.6, (level, player) -> {
            for (int i = -2; i <= 2; i++) {
                Shard spit = new Shard(MutantExtra.LLAMA_SPIT.get(), level, player);
                Vec3 d = player.getLookAngle().yRot(i * 0.09F);
                spit.setPos(player.getEyePosition().add(0, -0.2, 0));
                spit.shoot(d.x, d.y, d.z, 1.5F, 0.5F);
                level.addFreshEntity(spit);
            }
            MutantItems.play(level, player, SoundEvents.LLAMA_SPIT, 0.8F);
            return 25;
        }, (level, player) -> {
            io.github.mutantextra.entity.AcidGlob gob = new io.github.mutantextra.entity.AcidGlob(level, player);
            gob.shootFromRotation(player, player.getXRot(), player.getYRot(), -8, 1.1F, 0.5F);
            level.addFreshEntity(gob);
            MutantItems.play(level, player, SoundEvents.LLAMA_SPIT, 0.5F);
            return 100;
        });
    }

    /** Mutant Trader Llama. */
    public static Item caravanLance() {
        return new Relic(700, 10, 1.2, (level, player) -> {
            dash(player, 1.7, 0.15);
            for (LivingEntity e : ahead(player, 8)) if (strike(player, e, 12)) MutantMob.push(e, heading(player), 0.9, 0.3);
            MutantItems.play(level, player, SoundEvents.TRIDENT_RIPTIDE_1, 0.8F);
            return 60;
        }, (level, player) -> {
            lobThree(level, player, MutantExtra.DYE_BOMB.get());
            MutantItems.play(level, player, SoundEvents.DYE_USE, 0.8F);
            return 100;
        });
    }

    /** Mutant Wandering Trader. */
    public static Item peddlersLantern() {
        return new Relic(500, 6, 1.6, (level, player) -> {
            lobThree(level, player, MutantExtra.FLASK.get());
            MutantItems.play(level, player, SoundEvents.SPLASH_POTION_THROW, 0.7F);
            return 80;
        }, (level, player) -> {
            player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 200));
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200, 1));
            for (Mob e : level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(24), e -> e.getTarget() == player)) {
                e.setLastHurtByMob(null);
                e.setTarget(null);
            }
            puff(level, ParticleTypes.POOF, player.position().add(0, 1, 0), 40, 0.5, 0.05);
            MutantItems.play(level, player, SoundEvents.WANDERING_TRADER_DISAPPEARED, 1);
            return 500;
        });
    }

    /** Mutant Cat. */
    public static Item ninthBell() {
        return new Relic(500, 6, 1.6, (level, player) -> {
            for (LivingEntity e : around(player, 8)) {
                strike(player, e, 4);
                MutantMob.push(e, e.position().subtract(player.position()), 1.2, 0.3);
                e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 160), player);
            }
            puff(level, ParticleTypes.ANGRY_VILLAGER, player.position().add(0, 2, 0), 6, 0.5, 0);
            MutantItems.play(level, player, SoundEvents.CAT_HISS, 0.7F);
            return 100;
        }, (level, player) -> {
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 120, 2));
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 160, 2));
            puff(level, ParticleTypes.TOTEM_OF_UNDYING, player.position().add(0, 1, 0), 40, 0.4, 0.3);
            MutantItems.play(level, player, SoundEvents.CAT_PURR, 0.8F);
            return 900;
        });
    }

    /** Mutant Ocelot. */
    public static Item stalkersClaw() {
        return new Relic(700, 9, 1.8, (level, player) -> {
            dash(player, 1.3, 0.2);
            for (LivingEntity e : ahead(player, 6)) for (int i = 0; i < 3; i++) {
                e.invulnerableTime = 0;
                strike(player, e, 5);
            }
            puff(level, ParticleTypes.SWEEP_ATTACK, player.position().add(heading(player).scale(2)).add(0, 1, 0), 6, 0.8, 0);
            MutantItems.play(level, player, SoundEvents.OCELOT_AMBIENT, 0.7F);
            return 60;
        }, (level, player) -> {
            for (LivingEntity e : around(player, 24)) e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 300), player);
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 600));
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 300));
            MutantItems.play(level, player, SoundEvents.OCELOT_AMBIENT, 1.2F);
            return 600;
        });
    }

    /** Mutant Parrot. */
    public static Item mimicCrest() {
        return new Relic(500, 6, 1.6, (level, player) -> {
            for (int i = -3; i <= 3; i++) {
                Shard plume = new Shard(MutantExtra.PLUME.get(), level, player);
                Vec3 d = player.getLookAngle().yRot(i * 0.1F);
                plume.setPos(player.getEyePosition().add(0, -0.2, 0));
                plume.shoot(d.x, d.y, d.z, 1.5F, 0.5F);
                level.addFreshEntity(plume);
            }
            MutantItems.play(level, player, SoundEvents.PARROT_FLY, 1);
            return 35;
        }, (level, player) -> {
            for (LivingEntity e : around(player, 6)) if (strike(player, e, 11)) MutantMob.push(e, e.position().subtract(player.position()), 1.4, 0.5);
            puff(level, ParticleTypes.EXPLOSION, player.position().add(0, 1, 0), 10, 1.8, 0);
            MutantItems.play(level, player, SoundEvents.GENERIC_EXPLODE, 1.2F);
            return 200;
        });
    }

    /** Mutant Bat. */
    public static Item echoWing() {
        return new Relic(500, 6, 1.6, (level, player) -> {
            wisps(level, player, MutantExtra.BATLING.get(), 4, 0.7F);
            MutantItems.play(level, player, SoundEvents.BAT_TAKEOFF, 1);
            return 60;
        }, (level, player) -> {
            for (LivingEntity e : around(player, 24)) {
                e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200), player);
                e.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 160), player);
            }
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 400));
            puff(level, ParticleTypes.SONIC_BOOM, player.position().add(0, 1.2, 0), 3, 0.6, 0);
            MutantItems.play(level, player, SoundEvents.BAT_AMBIENT, 0.5F);
            return 300;
        });
    }

    /** Mutant Mooshroom. */
    public static Item sporeStaff() {
        return new Relic(600, 7, 1.4, (level, player) -> {
            Spike.line(MutantExtra.TOADSTOOL.get(), level, player, player.position().add(heading(player).scale(1.5)), player.getYRot(), 11, 9);
            MutantItems.play(level, player, SoundEvents.FUNGUS_BREAK, 0.7F);
            return 60;
        }, (level, player) -> {
            List.copyOf(player.getActiveEffects()).stream().filter(e -> e.getEffect().getCategory() == MobEffectCategory.HARMFUL).forEach(e -> player.removeEffect(e.getEffect()));
            player.heal(8);
            player.getFoodData().eat(6, 0.6F);
            puff(level, ParticleTypes.HEART, player.position().add(0, 1.6, 0), 5, 0.5, 0);
            MutantItems.play(level, player, SoundEvents.MOOSHROOM_EAT, 0.8F);
            return 600;
        });
    }

    /** Mutant Allay. */
    public static Item gatherersChime() {
        return new Relic(500, 6, 1.6, (level, player) -> {
            wisps(level, player, MutantExtra.REFRAIN.get(), 3, 0.7F);
            MutantItems.play(level, player, SoundEvents.NOTE_BLOCK_CHIME.value(), 1);
            return 45;
        }, (level, player) -> {
            for (Entity e : level.getEntities(player, player.getBoundingBox().inflate(20), e -> e instanceof ItemEntity || e instanceof ExperienceOrb)) e.setPos(player.position());
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 2));
            puff(level, ParticleTypes.ENCHANT, player.position().add(0, 1.4, 0), 80, 2, 0.5);
            MutantItems.play(level, player, SoundEvents.ALLAY_ITEM_TAKEN, 0.8F);
            return 300;
        });
    }

    /** Mutant Sniffer. */
    public static Item primevalSeed() {
        return new Relic(600, 7, 1.4, (level, player) -> {
            Spike.line(MutantExtra.TORCHFLOWER.get(), level, player, player.position().add(heading(player).scale(1.5)), player.getYRot(), 11, 9);
            MutantItems.play(level, player, SoundEvents.SNIFFER_DROP_SEED, 0.8F);
            return 55;
        }, (level, player) -> {
            BlockPos.betweenClosedStream(player.blockPosition().offset(-5, -1, -5), player.blockPosition().offset(5, 2, 5)).forEach(p -> {
                var state = level.getBlockState(p);
                if ((state.getBlock() instanceof CropBlock || state.getBlock() instanceof StemBlock || state.getBlock() instanceof SaplingBlock) && state.getBlock() instanceof BonemealableBlock plant && plant.isValidBonemealTarget(level, p, state, false)) plant.performBonemeal(level, level.random, p.immutable(), state);
            });
            puff(level, ParticleTypes.HAPPY_VILLAGER, player.position().add(0, 0.5, 0), 80, 3, 0);
            MutantItems.play(level, player, SoundEvents.BONE_MEAL_USE, 0.8F);
            return 300;
        });
    }

    /** Mutant Cave Spider. */
    public static Item venomFang() {
        return new Relic(600, 8, 1.8, (level, player) -> {
            for (int i = -2; i <= 2; i++) {
                Shard quill = new Shard(MutantExtra.VENOM_QUILL.get(), level, player);
                Vec3 d = player.getLookAngle().yRot(i * 0.12F);
                quill.setPos(player.getEyePosition().add(0, -0.2, 0));
                quill.shoot(d.x, d.y, d.z, 1.5F, 0.5F);
                level.addFreshEntity(quill);
            }
            MutantItems.play(level, player, SoundEvents.TRIDENT_THROW, 1.6F);
            return 35;
        }, (level, player) -> {
            for (LivingEntity e : around(player, 7)) {
                strike(player, e, 4);
                e.addEffect(new MobEffectInstance(MobEffects.POISON, 160, 2), player);
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1), player);
            }
            player.removeEffect(MobEffects.POISON);
            puff(level, ParticleTypes.ITEM_SLIME, player.position().add(0, 0.6, 0), 120, 3, 0.1);
            MutantItems.play(level, player, SoundEvents.SPIDER_DEATH, 1.5F);
            return 240;
        });
    }

    /** Mutant Vex. */
    public static Item vexingBlade() {
        return new Relic(700, 9, 1.6, (level, player) -> {
            wisps(level, player, MutantExtra.GHOST_BLADE.get(), 3, 0.8F);
            MutantItems.play(level, player, SoundEvents.VEX_CHARGE, 0.8F);
            return 55;
        }, (level, player) -> {
            Vec3 step = heading(player);
            for (int i = 10; i > 1; i--) { // as far as there is room to stand
                Vec3 at = player.position().add(step.scale(i));
                if (!level.noCollision(player, player.getBoundingBox().move(step.scale(i)))) continue;
                puff(level, ParticleTypes.SOUL, player.position().add(0, 1, 0), 20, 0.4, 0.05);
                player.teleportTo(at.x, at.y, at.z);
                player.resetFallDistance();
                puff(level, ParticleTypes.SOUL, at.add(0, 1, 0), 20, 0.4, 0.05);
                MutantItems.play(level, player, SoundEvents.VEX_AMBIENT, 0.6F);
                return 100;
            }
            return 0;
        });
    }

    /** Mutant Illusioner. */
    public static Item mirageGlass() {
        return new Relic(500, 6, 1.6, (level, player) -> {
            LivingEntity prey = inSight(player, 24);
            Vec3 at = prey == null ? player.pick(24, 1, false).getLocation() : prey.position();
            for (int i = 0; i < 14; i++) {
                Shard arrow = new Shard(MutantExtra.STAR_ARROW.get(), level, player);
                arrow.setPos(at.x + (level.random.nextDouble() - 0.5) * 3, at.y + 6 + i * 0.9, at.z + (level.random.nextDouble() - 0.5) * 3);
                arrow.shoot(0, -1, 0, 1, 1);
                level.addFreshEntity(arrow);
            }
            MutantItems.play(level, player, SoundEvents.ILLUSIONER_CAST_SPELL, 1);
            return 80;
        }, (level, player) -> {
            for (LivingEntity e : around(player, 12)) {
                e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 160), player);
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 160, 2), player);
                if (e instanceof Mob mob) mob.setTarget(null);
            }
            puff(level, ParticleTypes.FLASH, player.position().add(0, 1.6, 0), 1, 0, 0);
            MutantItems.play(level, player, SoundEvents.ILLUSIONER_PREPARE_BLINDNESS, 1.3F);
            return 300;
        });
    }

    /** Mutant Giant. */
    public static Item colossusKnuckle() {
        return new Relic(900, 12, 1.1, (level, player) -> {
            for (LivingEntity e : around(player, 6)) if (strike(player, e, 13)) MutantMob.push(e, e.position().subtract(player.position()), 0.4, 1);
            puff(level, new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, player.getBlockStateOn()), player.position().add(0, 0.1, 0), 200, 2.6, 0.2);
            MutantItems.play(level, player, SoundEvents.GENERIC_EXPLODE, 0.6F);
            return 90;
        }, (level, player) -> {
            LivingEntity prey = inSight(player, 32);
            Vec3 at = prey == null ? player.pick(24, 1, false).getLocation() : prey.position();
            Shard.lob(MutantExtra.UPROOTED_TREE.get(), player, player.getEyePosition().add(0, 1.6, 0), at, (int) Mth.clamp(at.distanceTo(player.position()) * 1.2, 8, 30));
            MutantItems.play(level, player, SoundEvents.SNOW_GOLEM_SHOOT, 0.4F);
            return 140;
        });
    }

    /** Mutant Elder Guardian. */
    public static Item eldersPrism() {
        return new Relic(700, 7, 1.4, (level, player) -> {
            wisps(level, player, MutantExtra.PRISM.get(), 6, 0.8F);
            MutantItems.play(level, player, SoundEvents.AMETHYST_CLUSTER_BREAK, 0.6F);
            return 90;
        }, (level, player) -> {
            for (LivingEntity e : around(player, 14)) {
                strike(player, e, 8);
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 2), player);
                e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 300, 1), player);
                e.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 600, 2), player);
            }
            puff(level, ParticleTypes.ENCHANTED_HIT, player.position().add(0, 1.4, 0), 120, 2.4, 0.6);
            MutantItems.play(level, player, SoundEvents.ELDER_GUARDIAN_CURSE, 1);
            return 300;
        });
    }

    /** Mutant Warden. */
    public static Item heartOfTheDeep() {
        return new Relic(900, 9, 1.2, (level, player) -> {
            MutantWarden.boom(player, player.getEyePosition().add(0, -0.3, 0), player.getLookAngle(), 20, 14, e -> MutantItems.mayHarm(player, e));
            MutantItems.play(level, player, SoundEvents.WARDEN_SONIC_BOOM, 1.1F);
            return 120;
        }, (level, player) -> {
            for (int i = -2; i <= 2; i++) Spike.line(MutantExtra.SCULK_SPIKE.get(), level, player, player.position().add(heading(player).yRot(-i * 0.35F).scale(1.6)), player.getYRot() + i * 20, 10, 10);
            MutantItems.play(level, player, SoundEvents.WARDEN_ATTACK_IMPACT, 0.7F);
            return 140;
        });
    }

    /** Mutant Wither. */
    public static Item soulreaper() {
        return new Relic(1200, 13, 1.0, (level, player) -> {
            wisps(level, player, MutantExtra.SOUL_SKULL.get(), 5, 0.9F);
            MutantItems.play(level, player, SoundEvents.WITHER_SHOOT, 0.8F);
            return 80;
        }, (level, player) -> {
            for (LivingEntity e : around(player, 6)) {
                if (!strike(player, e, 10)) continue;
                e.addEffect(new MobEffectInstance(MobEffects.WITHER, 160, 1), player);
                player.heal(3);
                puff(level, ParticleTypes.SOUL, e.position().add(0, 1, 0), 12, 0.4, 0.05);
            }
            for (int i = 0; i < 16; i++) puff(level, ParticleTypes.SWEEP_ATTACK, player.position().add(new Vec3(3.5, 1, 0).yRot(i * 0.393F)), 1, 0, 0);
            MutantItems.play(level, player, SoundEvents.PLAYER_ATTACK_SWEEP, 0.5F);
            return 160;
        });
    }

    /** Mutant Ender Dragon. */
    public static Item wyrmHorn() {
        return new Relic(900, 7, 1.4, (level, player) -> {
            for (LivingEntity e : ahead(player, 14)) strike(player, e, 14);
            for (int i = 1; i < 30; i++) puff(level, ParticleTypes.DRAGON_BREATH, player.getEyePosition().add(player.getLookAngle().scale(i * 0.45)), 4, i * 0.05, 0.02);
            MutantItems.play(level, player, SoundEvents.ENDER_DRAGON_SHOOT, 0.7F);
            return 100;
        }, (level, player) -> {
            for (LivingEntity e : around(player, 9)) {
                strike(player, e, 5);
                MutantMob.push(e, e.position().subtract(player.position()), 1.6, 0.7);
            }
            MutantMob.push(player, player.getLookAngle(), 0.6, 1.5);
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 160));
            puff(level, ParticleTypes.CLOUD, player.position(), 80, 1.6, 0.2);
            MutantItems.play(level, player, SoundEvents.ENDER_DRAGON_FLAP, 0.7F);
            return 180;
        });
    }

    /** Mutant Killer Bunny. */
    public static Item vorpalFang() {
        return new Relic(700, 9, 1.7, (level, player) -> {
            float fed = 0;
            for (LivingEntity e : ahead(player, 6)) if (strike(player, e, 9)) fed += 2;
            player.heal(Math.min(fed, 6));
            dash(player, 1.5, 0.3);
            MutantItems.play(level, player, SoundEvents.RABBIT_ATTACK, 0.6F);
            return 50;
        }, (level, player) -> {
            LivingEntity prey = inSight(player, 24);
            Vec3 at = prey == null ? player.pick(20, 1, false).getLocation() : prey.position();
            Shard.lob(MutantExtra.HOLY_ORB.get(), player, player.getEyePosition(), at, (int) Mth.clamp(at.distanceTo(player.position()) * 1.3, 8, 28));
            MutantItems.play(level, player, SoundEvents.BELL_BLOCK, 1.6F);
            return 120;
        });
    }

    /** Mutant Spider Jockey. */
    public static Item rattlebow() {
        return new Relic(700, 6, 1.6, (level, player) -> {
            for (int i = -2; i <= 2; i++) {
                Shard arrow = new Shard(MutantExtra.BONE_ARROW.get(), level, player);
                arrow.setPos(player.getEyePosition().subtract(0, 0.2, 0));
                Vec3 d = player.getLookAngle().yRot(i * 0.07F);
                arrow.shoot(d.x, d.y, d.z, 2, 0.5F);
                level.addFreshEntity(arrow);
            }
            MutantItems.play(level, player, SoundEvents.SKELETON_SHOOT, 0.7F);
            return 40;
        }, (level, player) -> {
            WebShot web = new WebShot(level, player, true);
            web.setPos(player.getEyePosition().subtract(0, 0.2, 0));
            Vec3 d = player.getLookAngle();
            web.shoot(d.x, d.y, d.z, 1.9F, 0);
            level.addFreshEntity(web);
            MutantItems.play(level, player, SoundEvents.LLAMA_SPIT, 0.7F);
            return 60;
        });
    }

    /** Mutant Chicken Jockey. */
    public static Item joustingLance() {
        return new Relic(800, 10, 1.1, (level, player) -> {
            for (LivingEntity e : ahead(player, 8)) if (strike(player, e, 13)) MutantMob.push(e, heading(player), 1.3, 0.45);
            dash(player, 2, 0.15);
            MutantItems.play(level, player, SoundEvents.TRIDENT_RIPTIDE_1, 1.4F);
            return 70;
        }, (level, player) -> {
            dash(player, 0.3, 1.1);
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 120));
            for (int i = 0; i < 5; i++) {
                Vec3 at = player.position().add(new Vec3(3, 0, 0).yRot(i * Mth.TWO_PI / 5));
                Shard.lob(MutantExtra.EGG.get(), player, player.position().add(0, 2.4, 0), at, 14);
            }
            MutantItems.play(level, player, SoundEvents.CHICKEN_AMBIENT, 0.6F);
            return 140;
        });
    }

    /** Mutant Charged Creeper. */
    public static Item stormCore() {
        return new Relic(700, 7, 1.6, (level, player) -> {
            Vec3 from = player.getEyePosition().subtract(0, 0.3, 0);
            LivingEntity e = inSight(player, 20);
            if (e == null) return 0;
            List<LivingEntity> near = around(player, 26);
            for (int i = 0; e != null && i < 6; i++) {
                LivingEntity here = e;
                near.remove(here);
                MutantChargedCreeper.arc(level, from, from = here.getBoundingBox().getCenter());
                strike(player, here, i == 0 ? 12 : 8);
                e = near.stream().filter(x -> x.distanceTo(here) < 7).min(Comparator.comparingDouble(here::distanceToSqr)).orElse(null);
            }
            MutantItems.play(level, player, SoundEvents.LIGHTNING_BOLT_IMPACT, 1.5F);
            return 60;
        }, (level, player) -> {
            LivingEntity prey = inSight(player, 20); // next to whom it looks at, or as far as it can see
            Vec3 at = prey == null ? player.pick(18, 1, false).getLocation().subtract(player.getLookAngle().scale(0.6)) : prey.position().subtract(heading(player).scale(prey.getBbWidth() / 2 + 0.8)), from = player.position();
            for (int up = 0; up < 3 && !level.noCollision(player, player.getDimensions(player.getPose()).makeBoundingBox(at)); up++) at = at.add(0, 0.6, 0);
            if (!level.noCollision(player, player.getDimensions(player.getPose()).makeBoundingBox(at))) return 0;
            MutantChargedCreeper.arc(level, from.add(0, 1, 0), at.add(0, 1, 0));
            player.teleportTo(at.x, at.y, at.z);
            player.resetFallDistance();
            for (LivingEntity e : around(player, 4)) if (strike(player, e, 10)) MutantMob.push(e, e.position().subtract(player.position()), 1, 0.5);
            puff(level, ParticleTypes.EXPLOSION, player.position().add(0, 1, 0), 4, 1, 0);
            MutantItems.play(level, player, SoundEvents.GENERIC_EXPLODE, 1.4F);
            return 110;
        });
    }
}
