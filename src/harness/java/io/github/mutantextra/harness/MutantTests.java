package io.github.mutantextra.harness;

import io.github.mutantextra.MutantExtra;
import io.github.mutantextra.entity.*;
import io.github.mutantextra.item.MutantItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.CaveSpider;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.monster.piglin.PiglinBrute;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.gametest.GameTestHolder;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** One test per attack plus items, loot, spawning and compatibility. Run with: ./gradlew runGameTestServer -Pharness */
@GameTestHolder(MutantExtra.ID)
public class MutantTests {
    private static final List<TestFunction> TESTS = new ArrayList<>();

    private static void test(String name, int ticks, Consumer<GameTestHelper> body) {
        if (!name.matches(System.getProperty("mutantextra.tests", ".*"))) return;
        TESTS.add(new TestFunction("b" + TESTS.size() / 24, "mutantextra." + name, "mutantextra:arena", ticks, 0, true, body));
    }

    /** A mutant and a sturdy, passive cow in front of it. The arena floor is at relative y 1, so everything stands on y 2. */
    private record Duel<T extends MutantMob>(GameTestHelper helper, T mutant, Cow prey) {
        <E extends Entity> List<E> near(Class<E> type) { return helper.getLevel().getEntitiesOfClass(type, box()); }
        AABB box() { return new AABB(helper.absolutePos(BlockPos.ZERO), helper.absolutePos(new BlockPos(20, 13, 20))); }
        boolean hurt() { return prey.getHealth() < prey.getMaxHealth(); }
        double gap() { return prey.position().distanceTo(mutant.position()); }
    }

    private static <T extends MutantMob> Duel<T> duel(GameTestHelper h, EntityType<T> type, double distance) {
        T mutant = h.spawn(type, new Vec3(10.5, 2, 5));
        Cow prey = h.spawn(EntityType.COW, new Vec3(10.5, 2, 5 + distance));
        prey.removeAllGoals(g -> true);
        prey.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000);
        prey.setHealth(1000);
        mutant.setTarget(prey);
        return new Duel<>(h, mutant, prey);
    }

    private static <T extends MutantMob> void attack(String name, Supplier<EntityType<T>> type, int id, double distance, Consumer<Duel<T>> setup, Consumer<Duel<T>> check) {
        test(name, 140, h -> {
            Duel<T> d = duel(h, type.get(), distance);
            setup.accept(d);
            d.mutant.queueAttack(id);
            h.succeedWhen(() -> check.accept(d));
        });
    }

    private static void flood(GameTestHelper h) {
        for (BlockPos p : BlockPos.betweenClosed(1, 2, 1, 19, 7, 19)) h.setBlock(p, Blocks.WATER);
    }

    private static void need(GameTestHelper h, boolean ok, String message) { h.assertTrue(ok, message); }

    @GameTestGenerator
    public static Collection<TestFunction> all() {
        TESTS.clear();
        // ---- spider
        attack("spider_bite", MutantExtra.SPIDER, MutantSpider.BITE, 3, d -> {}, d -> need(d.helper, d.hurt() && d.prey.hasEffect(MobEffects.POISON), "no poisonous bite"));
        attack("spider_pounce", MutantExtra.SPIDER, MutantSpider.POUNCE, 10, d -> {}, d -> need(d.helper, d.hurt() && d.mutant.getZ() > d.helper.absoluteVec(new Vec3(0, 0, 9)).z, "pounce missed"));
        attack("spider_web", MutantExtra.SPIDER, MutantSpider.WEB, 10, d -> {}, d -> need(d.helper, BlockPos.betweenClosedStream(d.box()).anyMatch(p -> d.helper.getLevel().getBlockState(p).is(MutantExtra.STICKY_WEB.get())), "no web"));
        test("spider_reel", 60, h -> {
            Duel<MutantSpider> d = duel(h, MutantExtra.SPIDER.get(), 12);
            d.mutant.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0);
            d.mutant.queueAttack(MutantSpider.REEL);
            h.succeedWhen(() -> need(h, d.gap() < 8, "prey was not pulled in, gap " + d.gap()));
        });
        attack("spider_brood", MutantExtra.SPIDER, MutantSpider.BROOD, 9, d -> {}, d -> need(d.helper, d.near(CaveSpider.class).size() == 4, "brood size " + d.near(CaveSpider.class).size()));
        test("web_dissolves", 220, h -> {
            h.setBlock(new BlockPos(5, 2, 5), MutantExtra.STICKY_WEB.get());
            h.runAtTickTime(100, () -> h.assertBlockPresent(MutantExtra.STICKY_WEB.get(), 5, 2, 5));
            h.runAtTickTime(180, () -> { h.assertBlockPresent(Blocks.AIR, 5, 2, 5); h.succeed(); });
        });
        // ---- drowned
        attack("drowned_sweep", MutantExtra.DROWNED, MutantDrowned.SWEEP, 3, d -> {}, d -> need(d.helper, d.hurt(), "sweep missed"));
        attack("drowned_wave", MutantExtra.DROWNED, MutantDrowned.SLAM, 11, d -> {}, d -> need(d.helper, d.hurt() && d.prey.getHealth() > 990, "wave did not reach, health " + d.prey.getHealth()));
        attack("drowned_tridents", MutantExtra.DROWNED, MutantDrowned.TRIDENTS, 12, d -> {}, d -> need(d.helper, d.hurt() && !d.near(ThrownTrident.class).isEmpty(), "no trident hit"));
        attack("drowned_whirlpool", MutantExtra.DROWNED, MutantDrowned.WHIRLPOOL, 7, d -> flood(d.helper), d -> need(d.helper, d.hurt() && d.gap() < 4, "not dragged in, gap " + d.gap()));
        attack("drowned_dash", MutantExtra.DROWNED, MutantDrowned.DASH, 10, d -> flood(d.helper), d -> need(d.helper, d.hurt(), "dash missed"));
        test("drowned_heals_in_water", 100, h -> {
            flood(h);
            MutantDrowned m = h.spawn(MutantExtra.DROWNED.get(), new BlockPos(10, 2, 10));
            m.setHealth(100);
            h.succeedWhen(() -> need(h, m.getHealth() >= 102 && m.getAirSupply() == m.getMaxAirSupply(), "no regeneration"));
        });
        test("drowned_spawns_in_water", 40, h -> {
            flood(h);
            need(h, h.spawn(MutantExtra.DROWNED.get(), new BlockPos(10, 3, 10)).checkSpawnObstruction(h.getLevel()), "the spawner refuses water");
            h.succeed();
        });
        test("creative_players_are_left_alone", 40, h -> { // the whirlpool used to drag creative players and spectators along
            MutantDrowned m = h.spawn(MutantExtra.DROWNED.get(), new BlockPos(10, 2, 10));
            need(h, !m.canStrike(h.makeMockPlayer()) && m.canStrike(h.makeMockSurvivalPlayer()), "wrong victims");
            h.succeed();
        });
        // ---- slime
        attack("slime_slap", MutantExtra.SLIME, MutantSlime.SLAP, 3, d -> {}, d -> need(d.helper, d.hurt(), "slap missed"));
        attack("slime_leap", MutantExtra.SLIME, MutantSlime.LEAP, 9, d -> {}, d -> need(d.helper, d.hurt(), "leap missed"));
        attack("slime_spit", MutantExtra.SLIME, MutantSlime.SPIT, 10, d -> {}, d -> need(d.helper, d.near(AreaEffectCloud.class).size() >= 2 && d.prey.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "no acid puddle"));
        test("slime_engulf", 140, h -> {
            Duel<MutantSlime> d = duel(h, MutantExtra.SLIME.get(), 3);
            d.mutant.queueAttack(MutantSlime.ENGULF);
            h.runAtTickTime(30, () -> {
                need(h, d.prey.getVehicle() == d.mutant, "not swallowed");
                d.prey.stopRiding();
                need(h, d.prey.getVehicle() == d.mutant, "escaped by dismounting");
            });
            h.runAtTickTime(90, () -> { need(h, d.prey.getVehicle() == null && d.prey.getHealth() < 990, "not spat out"); h.succeed(); });
        });
        test("slime_break_free", 60, h -> {
            Duel<MutantSlime> d = duel(h, MutantExtra.SLIME.get(), 3);
            d.mutant.queueAttack(MutantSlime.ENGULF);
            h.runAtTickTime(25, () -> { need(h, d.prey.isPassenger(), "not swallowed"); d.mutant.hurt(h.getLevel().damageSources().generic(), 25); });
            h.runAtTickTime(30, () -> { need(h, !d.prey.isPassenger(), "damage did not free the prey"); h.succeed(); });
        });
        test("slime_splits", 60, h -> {
            MutantSlime m = h.spawn(MutantExtra.SLIME.get(), new BlockPos(10, 2, 10));
            m.hurt(h.getLevel().damageSources().generic(), 40);
            need(h, h.getLevel().getEntitiesOfClass(Slime.class, m.getBoundingBox().inflate(6)).size() == 2, "did not shed slimes");
            float before = m.getHealth();
            m.invulnerableTime = 0;
            m.hurt(h.getLevel().damageSources().arrow(EntityType.ARROW.create(h.getLevel()), null), 10);
            need(h, before - m.getHealth() == 5, "arrows should do half damage");
            h.succeed();
        });
        // ---- witch
        attack("witch_claw", MutantExtra.WITCH, MutantWitch.CLAW, 2, d -> {}, d -> need(d.helper, d.hurt(), "claw missed"));
        test("witch_barrage", 100, h -> {
            Duel<MutantWitch> d = duel(h, MutantExtra.WITCH.get(), 8);
            d.mutant.queueAttack(MutantWitch.BARRAGE);
            Set<Entity> seen = new HashSet<>();
            h.onEachTick(() -> seen.addAll(d.near(ThrownPotion.class)));
            h.succeedWhen(() -> need(h, seen.size() == 4 && !d.prey.getActiveEffects().isEmpty() && d.mutant.getActiveEffects().isEmpty(), "bottles " + seen.size()));
        });
        attack("witch_hex", MutantExtra.WITCH, MutantWitch.HEX, 12, d -> {}, d -> need(d.helper, d.hurt() && !d.prey.getActiveEffects().isEmpty(), "hex missed"));
        attack("witch_cauldron", MutantExtra.WITCH, MutantWitch.CAULDRON, 4, d -> {}, d -> need(d.helper, d.hurt() && d.near(AreaEffectCloud.class).size() == 5, "no brew"));
        test("witch_drinks", 80, h -> {
            Duel<MutantWitch> d = duel(h, MutantExtra.WITCH.get(), 9);
            d.mutant.setHealth(40);
            h.succeedWhen(() -> need(h, d.mutant.getHealth() == 75, "did not heal, " + d.mutant.getHealth()));
        });
        test("witch_interrupted", 80, h -> {
            Duel<MutantWitch> d = duel(h, MutantExtra.WITCH.get(), 9);
            d.mutant.setHealth(40);
            h.runAtTickTime(15, () -> { need(h, d.mutant.attack() == MutantWitch.DRINK, "should be drinking"); d.mutant.hurt(h.getLevel().damageSources().generic(), 15); });
            h.runAtTickTime(60, () -> { need(h, d.mutant.getHealth() <= 26, "healed anyway"); h.succeed(); });
        });
        test("witch_blinks", 100, h -> {
            Duel<MutantWitch> d = duel(h, MutantExtra.WITCH.get(), 2);
            h.onEachTick(() -> { d.mutant.invulnerableTime = 0; d.mutant.setHealth(120); d.mutant.hurt(h.getLevel().damageSources().mobAttack(d.prey), 1); });
            h.succeedWhen(() -> need(h, d.gap() > 6, "never teleported"));
        });
        // ---- piglin
        attack("piglin_cleave", MutantExtra.PIGLIN, MutantPiglin.CLEAVE, 3, d -> {}, d -> need(d.helper, d.hurt(), "cleave missed"));
        attack("piglin_slam", MutantExtra.PIGLIN, MutantPiglin.SLAM, 3, d -> {}, d -> need(d.helper, d.prey.getHealth() <= 981.5F, "weak slam " + d.prey.getHealth()));
        test("piglin_slam_breaks_shield", 60, h -> {
            MutantPiglin m = h.spawn(MutantExtra.PIGLIN.get(), new Vec3(10.5, 2, 5));
            Player player = h.makeMockSurvivalPlayer();
            player.setPos(h.absoluteVec(new Vec3(10.5, 2, 8)));
            player.setYRot(180);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.SHIELD));
            h.getLevel().addFreshEntity(player);
            player.startUsingItem(InteractionHand.MAIN_HAND);
            m.setTarget(player);
            m.queueAttack(MutantPiglin.SLAM);
            h.succeedWhen(() -> { need(h, player.getCooldowns().isOnCooldown(Items.SHIELD), "shield survived"); player.discard(); });
        });
        attack("piglin_charge_stun", MutantExtra.PIGLIN, MutantPiglin.CHARGE, 9, d -> {}, d -> need(d.helper, d.hurt() && d.mutant.attack() == MutantPiglin.STUN, "no crash into the wall"));
        test("piglin_boomerang", 120, h -> {
            Duel<MutantPiglin> d = duel(h, MutantExtra.PIGLIN.get(), 9);
            d.mutant.queueAttack(MutantPiglin.THROW);
            h.runAtTickTime(20, () -> need(h, d.mutant.isUnarmed() && d.near(ThrownCleaver.class).size() == 1, "nothing thrown"));
            h.runAtTickTime(75, () -> { need(h, d.hurt() && !d.mutant.isUnarmed() && d.near(ThrownCleaver.class).isEmpty(), "cleaver did not come back"); h.succeed(); });
        });
        attack("piglin_warcry", MutantExtra.PIGLIN, MutantPiglin.WARCRY, 9, d -> {}, d -> need(d.helper, d.near(PiglinBrute.class).stream().filter(b -> b.hasEffect(MobEffects.DAMAGE_BOOST)).count() == 2, "no reinforcements"));
        test("piglin_greed", 80, h -> {
            Duel<MutantPiglin> d = duel(h, MutantExtra.PIGLIN.get(), 12);
            ItemEntity gold = h.spawnItem(Items.GOLD_INGOT, 10, 2, 8);
            gold.setItem(new ItemStack(Items.GOLD_INGOT, 2));
            h.runAtTickTime(30, () -> {
                need(h, d.mutant.attack() == MutantPiglin.ADMIRE && gold.getItem().getCount() == 1, "ignored the gold");
                float before = d.mutant.getHealth();
                d.mutant.invulnerableTime = 0;
                d.mutant.hurt(h.getLevel().damageSources().magic(), 10);
                need(h, before - d.mutant.getHealth() == 15, "not vulnerable while admiring: " + (before - d.mutant.getHealth()));
                h.succeed();
            });
        });
        // ---- everyone fights on their own, dies and pays out
        Map<String, Supplier<? extends EntityType<? extends MutantMob>>> mobs = new LinkedHashMap<>();
        mobs.put("spider", MutantExtra.SPIDER); mobs.put("drowned", MutantExtra.DROWNED); mobs.put("slime", MutantExtra.SLIME); mobs.put("witch", MutantExtra.WITCH); mobs.put("piglin", MutantExtra.PIGLIN);
        Map<String, Supplier<Item>> trophies = Map.of("spider", MutantExtra.WEB_SLINGER, "drowned", MutantExtra.DROWNED_ANCHOR, "slime", MutantExtra.SLIME_CORE, "witch", MutantExtra.WITCH_FLASK, "piglin", MutantExtra.GILDED_CLEAVER);
        mobs.forEach((name, type) -> {
            test(name + "_hunts_villager", 600, h -> {
                h.spawn(type.get(), new BlockPos(4, 2, 4));
                Villager villager = h.spawn(EntityType.VILLAGER, new BlockPos(16, 2, 16));
                h.succeedWhen(() -> need(h, !villager.isAlive(), "villager survived"));
            });
            test(name + "_drops_trophy", 100, h -> {
                MutantMob m = h.spawn(type.get(), new BlockPos(10, 2, 10));
                m.hurt(h.getLevel().damageSources().playerAttack(h.makeMockPlayer()), 10000);
                h.succeedWhen(() -> {
                    need(h, m.isRemoved(), "corpse still there");
                    h.assertItemEntityPresent(trophies.get(name).get(), new BlockPos(10, 2, 10), 6);
                });
            });
        });
        // ---- items
        test("items_work", 60, h -> {
            Player p = h.makeMockPlayer();
            p.setPos(h.absoluteVec(new Vec3(10, 2, 10)));
            Map<Item, Class<? extends Entity>> shots = Map.of(MutantExtra.WEB_SLINGER.get(), WebShot.class, MutantExtra.DROWNED_ANCHOR.get(), TidalWave.class, MutantExtra.WITCH_FLASK.get(), ThrownPotion.class, MutantExtra.GILDED_CLEAVER.get(), ThrownCleaver.class);
            shots.forEach((item, type) -> {
                p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
                item.use(h.getLevel(), p, InteractionHand.MAIN_HAND);
                need(h, !h.getLevel().getEntitiesOfClass(type, p.getBoundingBox().inflate(4)).isEmpty(), item + " fired nothing");
                need(h, p.getMainHandItem().getDamageValue() == 1 && p.getCooldowns().isOnCooldown(item), item + " is free to spam");
            });
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(MutantExtra.SLIME_CORE.get()));
            MutantExtra.SLIME_CORE.get().use(h.getLevel(), p, InteractionHand.MAIN_HAND);
            Cow cow = h.spawn(EntityType.COW, new BlockPos(11, 2, 10));
            LivingFallEvent fall = new LivingFallEvent(p, 8, 1);
            MutantItems.SlimeCore.onFall(fall);
            need(h, fall.isCanceled() && cow.getHealth() < cow.getMaxHealth(), "slime core landing did nothing");
            LivingFallEvent second = new LivingFallEvent(p, 8, 1);
            MutantItems.SlimeCore.onFall(second);
            need(h, !second.isCanceled(), "fall protection must be used up");
            h.succeed();
        });
        // ---- data
        test("spawns_in_biomes", 20, h -> {
            var biomes = h.getLevel().registryAccess().registryOrThrow(Registries.BIOME);
            Map.of(Biomes.PLAINS, List.of("spider", "witch"), Biomes.OCEAN, List.of("drowned"), Biomes.RIVER, List.of("drowned"), Biomes.SWAMP, List.of("slime", "spider"), Biomes.NETHER_WASTES, List.of("piglin")).forEach((biome, names) -> {
                var spawns = biomes.getOrThrow(biome).getMobSettings().getMobs(MobCategory.MONSTER).unwrap();
                for (String n : names) need(h, spawns.stream().anyMatch(s -> s.type == mobs.get(n).get()), n + " missing in " + biome.location());
            });
            need(h, biomes.getOrThrow(Biomes.MUSHROOM_FIELDS).getMobSettings().getMobs(MobCategory.MONSTER).unwrap().stream().noneMatch(s -> mobs.values().stream().anyMatch(t -> t.get() == s.type)), "mushroom fields must stay safe");
            h.succeed();
        });
        return TESTS;
    }
}
