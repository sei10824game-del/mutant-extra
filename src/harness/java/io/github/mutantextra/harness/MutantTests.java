package io.github.mutantextra.harness;

import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.nbt.CompoundTag;
import io.github.mutantextra.entity.StormRod;
import io.github.mutantextra.entity.MutantChargedCreeper;
import io.github.mutantextra.entity.MutantChickenJockey;
import io.github.mutantextra.entity.MutantSpiderJockey;
import io.github.mutantextra.entity.MutantJockey;
import io.github.mutantextra.entity.MutantKillerBunny;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.monster.WitherSkeleton;
import io.github.mutantextra.entity.MutantEnderDragon;
import io.github.mutantextra.entity.MutantWither;
import io.github.mutantextra.entity.MutantWarden;
import net.minecraft.world.entity.monster.Zombie;
import io.github.mutantextra.entity.MutantElderGuardian;
import io.github.mutantextra.entity.MutantGiant;
import io.github.mutantextra.entity.MutantIllusioner;
import net.minecraft.world.entity.animal.allay.Allay;
import io.github.mutantextra.entity.MutantVex;
import io.github.mutantextra.entity.MutantCaveSpider;
import io.github.mutantextra.entity.MutantSniffer;
import io.github.mutantextra.entity.MutantAllay;
import io.github.mutantextra.entity.MutantMooshroom;
import io.github.mutantextra.entity.MutantBat;
import io.github.mutantextra.entity.MutantParrot;
import io.github.mutantextra.entity.MutantOcelot;
import io.github.mutantextra.entity.MutantCat;
import io.github.mutantextra.entity.MutantWanderingTrader;
import io.github.mutantextra.entity.MutantTraderLlama;
import io.github.mutantextra.entity.MutantLlama;
import io.github.mutantextra.entity.MutantCamel;
import net.minecraft.world.entity.LightningBolt;
import io.github.mutantextra.entity.MutantZombieHorse;
import io.github.mutantextra.entity.MutantSkeletonHorse;
import io.github.mutantextra.entity.MutantMule;
import io.github.mutantextra.entity.MutantDonkey;
import io.github.mutantextra.entity.MutantHorse;
import io.github.mutantextra.entity.MutantFrog;
import io.github.mutantextra.entity.MutantTadpole;
import io.github.mutantextra.entity.MutantAxolotl;
import io.github.mutantextra.entity.MutantTropicalFish;
import io.github.mutantextra.entity.MutantSalmon;
import io.github.mutantextra.entity.MutantCod;
import io.github.mutantextra.entity.MutantTurtle;
import io.github.mutantextra.entity.MutantPufferfish;
import io.github.mutantextra.entity.MutantDolphin;
import io.github.mutantextra.entity.MutantGlowSquid;
import io.github.mutantextra.entity.MutantSquid;
import io.github.mutantextra.entity.MutantSwimmer;
import io.github.mutantextra.entity.MutantFox;
import io.github.mutantextra.entity.MutantPanda;
import io.github.mutantextra.entity.MutantGoat;
import io.github.mutantextra.entity.MutantPolarBear;
import io.github.mutantextra.entity.MutantStrider;
import io.github.mutantextra.entity.MutantZoglin;
import io.github.mutantextra.entity.MutantPiglinBrute;
import io.github.mutantextra.entity.MutantZombifiedPiglin;
import io.github.mutantextra.entity.MutantRavager;
import io.github.mutantextra.entity.MutantPillager;
import io.github.mutantextra.entity.MutantVindicator;
import java.util.function.Function;
import io.github.mutantextra.entity.MutantEvoker;
import io.github.mutantextra.entity.MutantGolem;
import io.github.mutantextra.entity.MutantVillager;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.animal.IronGolem;
import io.github.mutantextra.entity.MutantSilverfish;
import io.github.mutantextra.entity.MutantEndermite;
import io.github.mutantextra.entity.MutantMagmaCube;
import io.github.mutantextra.entity.Shard;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.entity.projectile.Snowball;
import io.github.mutantextra.entity.MutantGhast;
import io.github.mutantextra.entity.MutantGuardian;
import io.github.mutantextra.entity.MutantStray;
import io.github.mutantextra.entity.Spike;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraftforge.event.ForgeEventFactory;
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
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.animal.Bee;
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
        String[] wanted = System.getProperty("mutantextra.tests", ".*").split("@"); // "name@40" runs it 40 times over
        if (!name.matches(wanted[0])) return;
        for (int i = wanted.length > 1 ? Integer.parseInt(wanted[1]) : 1; i > 0; i--) TESTS.add(new TestFunction(name + (i > 1 ? i : ""), "mutantextra." + name, "mutantextra:arena", ticks, 10, true, h -> { // 10 ticks for the chunks to settle
            // mutants see further than one arena: every test runs alone in its batch, without the leftovers of the others
            for (Entity e : com.google.common.collect.Lists.newArrayList(h.getLevel().getAllEntities())) if (e != null && !(e instanceof Player)) e.discard();
            body.accept(h);
        }));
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

    private static Mob sturdy(GameTestHelper h, EntityType<? extends Mob> type, Vec3 at) {
        Mob prey = h.spawn(type, at);
        prey.removeAllGoals(g -> true);
        if (prey instanceof Villager villager) villager.getBrain().removeAllBehaviors(); // walks off otherwise
        prey.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000);
        prey.setHealth(1000);
        return prey;
    }

    private static void flood(GameTestHelper h) {
        for (BlockPos p : BlockPos.betweenClosed(1, 2, 1, 19, 7, 19)) h.setBlock(p, Blocks.WATER);
    }

    private record Wielder(GameTestHelper helper, Player player, Cow prey, Wolf dog) {
        float lost() { return 1000 - prey.getHealth(); }
    }

    /** Uses a trophy once, on foot or sneaking, with a cow in front and an own dog in the way; checks after so many ticks. */
    private static void relic(String name, Supplier<Item> item, boolean sneak, double distance, int ticks, Consumer<Wielder> check) {
        test(name + (sneak ? "_sneak" : "_use"), ticks + 20, h -> {
            Player p = h.makeMockPlayer();
            p.moveTo(h.absoluteVec(new Vec3(10.5, 2, 4)));
            p.setYRot(0);
            p.setYHeadRot(0);
            p.setXRot(0);
            Cow cow = (Cow) sturdy(h, EntityType.COW, new Vec3(10.5, 2, 4 + distance));
            Wolf dog = h.spawn(EntityType.WOLF, new Vec3(9.7, 2, 5.5));
            dog.setNoAi(true);
            dog.tame(p);
            p.setShiftKeyDown(sneak);
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item.get()));
            h.runAtTickTime(1, () -> {
                item.get().use(h.getLevel(), p, InteractionHand.MAIN_HAND);
                need(h, p.getMainHandItem().getDamageValue() == 1 && p.getCooldowns().isOnCooldown(item.get()), "free to spam");
            });
            h.runAtTickTime(1 + ticks, () -> {
                check.accept(new Wielder(h, p, cow, dog));
                need(h, dog.getHealth() == dog.getMaxHealth(), "hurts its own dog");
                h.succeed();
            });
        });
    }

    /** A husk behind a raised shield, looking at whatever stands at the near end of the arena. */
    private static Mob shieldBearer(GameTestHelper h, Vec3 at) {
        Mob foe = sturdy(h, EntityType.HUSK, at);
        foe.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.SHIELD));
        foe.startUsingItem(InteractionHand.MAIN_HAND);
        foe.setYRot(180);
        foe.setYHeadRot(180);
        return foe;
    }

    /** What the mutant loses to ten points of damage that nothing holds back. */
    private static float poke(MutantMob m) {
        float before = m.getHealth();
        m.invulnerableTime = 0;
        m.hurt(m.damageSources().magic(), 10);
        return before - m.getHealth();
    }

    static void half(MutantMob m, int which) {
        CompoundTag tag = new CompoundTag();
        m.addAdditionalSaveData(tag);
        tag.putByte("Half", (byte) which);
        m.readAdditionalSaveData(tag);
    }

    /** Both halves fight on, survive a restart, and only the last one leaves the trophy. */
    private static <T extends MutantJockey> void jockey(String name, Supplier<EntityType<T>> type, Supplier<Item> trophy) {
        for (boolean riderFirst : new boolean[]{false, true}) test(name + "_splits" + (riderFirst ? "_rider_first" : ""), 120, h -> {
            Duel<T> d = duel(h, type.get(), 9);
            float all = d.mutant.getMaxHealth();
            h.runAtTickTime(5, () -> d.mutant.hurt(h.getLevel().damageSources().magic(), all * 0.6F));
            h.runAtTickTime(45, () -> {
                List<MutantJockey> two = d.near(MutantJockey.class);
                need(h, two.size() == 2 && d.mutant.half() == MutantJockey.MOUNT && d.mutant.other() != null && d.mutant.other().half() == MutantJockey.RIDER && d.mutant.other().other() == d.mutant, two.size() + " halves");
                need(h, two.stream().allMatch(m -> m.getHealth() == m.getMaxHealth() && m.getMaxHealth() == all * 0.35F && m.getTarget() == d.prey), "health " + d.mutant.getHealth());
                need(h, d.mutant.getBbHeight() < type.get().getHeight() && d.mutant.other().getBbWidth() < d.mutant.getBbWidth(), "size");
                CompoundTag tag = d.mutant.other().saveWithoutId(new CompoundTag());
                MutantJockey again = type.get().create(h.getLevel());
                again.load(tag);
                need(h, again.half() == MutantJockey.RIDER && again.other() == d.mutant && again.getBbHeight() == d.mutant.other().getBbHeight() && again.getMaxHealth() == all * 0.35F, "forgets who it is");
                MutantJockey first = riderFirst ? d.mutant.other() : d.mutant, last = first.other();
                first.kill();
                need(h, d.near(ItemEntity.class).stream().noneMatch(i -> i.getItem().is(trophy.get())), "two trophies");
                h.runAtTickTime(h.getTick() + 5, () -> {
                    need(h, last.attack() == MutantJockey.GRIEF && last.hasEffect(MobEffects.DAMAGE_BOOST) && poke(last) == 17.5F, "attack " + last.attack());
                    last.hurt(h.getLevel().damageSources().playerAttack(h.makeMockPlayer()), 1);
                    last.kill();
                    need(h, d.near(ItemEntity.class).stream().filter(i -> i.getItem().is(trophy.get())).count() == 1, "no trophy");
                    h.succeed();
                });
            });
        });
    }

    /** Puts a mutant where the ordinary one still stands, as both potion mods do, and looks at what is left. */
    private static void mutates(GameTestHelper h, Mob mount, Mob rider, boolean onRider, EntityType<? extends MutantMob> expected) {
        var level = h.getLevel();
        mount.moveTo(h.absoluteVec(new Vec3(10.5, 2, 10.5)));
        level.addFreshEntity(mount);
        if (rider != null) {
            rider.moveTo(mount.position());
            level.addFreshEntity(rider);
            rider.startRiding(mount, true);
            mount.positionRider(rider);
        }
        Mob old = onRider ? rider : mount;
        MutantMob usual = (old instanceof Rabbit ? MutantExtra.RABBIT : old instanceof Chicken ? MutantExtra.CHICKEN : old instanceof net.minecraft.world.entity.monster.Spider ? MutantExtra.SPIDER : MutantExtra.COW).get().create(level);
        usual.copyPosition(old);
        level.addFreshEntity(usual);
        old.discard();
        List<Mob> left = level.getEntitiesOfClass(Mob.class, new AABB(h.absolutePos(BlockPos.ZERO), h.absolutePos(new BlockPos(20, 13, 20))));
        need(h, left.size() == 1 && left.get(0).getType() == expected, "expected " + expected + ", found " + left);
        left.get(0).discard();
    }

    private static void rooted(MutantMob m) { m.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0); }

    /** How often a mutant came for one of so many ordinary spawns. */
    private static int swaps(GameTestHelper h, EntityType<? extends Mob> plain, EntityType<? extends MutantMob> mutant, MobSpawnType reason, int tries, boolean instead) {
        int came = 0;
        for (int i = 0; i < tries; i++) {
            Mob one = plain.create(h.getLevel());
            one.moveTo(h.absoluteVec(new Vec3(10.5, 2, 10.5)));
            ForgeEventFactory.onFinalizeSpawn(one, h.getLevel(), h.getLevel().getCurrentDifficultyAt(one.blockPosition()), reason, null, null);
            List<MutantMob> all = h.getLevel().getEntitiesOfClass(MutantMob.class, new AABB(h.absolutePos(BlockPos.ZERO)).expandTowards(20, 12, 20).inflate(4));
            need(h, all.size() == (instead && one.isSpawnCancelled() ? 1 : 0), all.size() + " for one");
            for (MutantMob m : all) {
                if (m.getType() == mutant) came++;
                need(h, m.isPersistenceRequired() == (reason == MobSpawnType.STRUCTURE), "persistence");
                m.getPassengers().forEach(Entity::discard);
                m.discard();
            }
        }
        return came;
    }

    private static void need(GameTestHelper h, boolean ok, String message) { h.assertTrue(ok, message); }

    @GameTestGenerator
    public static Collection<TestFunction> all() {
        TESTS.clear();
        // the world is kept between runs: whatever the last run left in it must not wander into a test
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.EntityJoinLevelEvent e) -> { if (e.loadedFromDisk() && !(e.getEntity() instanceof Player)) e.setCanceled(true); });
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
        test("web_dissolves", 220, h -> { // alone, water from a neighbouring arena would wash it away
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
        for (EntityType<? extends Mob> type : List.of(EntityType.COW, EntityType.VILLAGER, EntityType.ZOMBIE, EntityType.IRON_GOLEM)) {
            for (boolean magma : new boolean[]{false, true}) test((magma ? "magma_cube" : "slime") + "_young_hurt_" + type.toShortString(), 600, h -> {
                Mob prey = sturdy(h, type, new Vec3(10.5, 2, 8));
                MutantMob m = magma ? h.spawn(MutantExtra.MAGMA_CUBE.get(), new Vec3(10.5, 2, 5)) : h.spawn(MutantExtra.SLIME.get(), new Vec3(10.5, 2, 5));
                m.setTarget(prey);
                m.hurt(h.getLevel().damageSources().generic(), 80);
                m.discard();
                h.succeedWhen(() -> need(h, prey.getHealth() < 1000, "the young are harmless"));
            });
        }
        test("ordinary_slimes_stay_harmless", 120, h -> {
            Mob prey = sturdy(h, EntityType.COW, new Vec3(10.5, 2, 6));
            Slime slime = h.spawn(EntityType.SLIME, new Vec3(10.5, 2, 5));
            slime.setSize(2, true);
            slime.setTarget(prey);
            h.runAtTickTime(110, () -> { need(h, prey.getHealth() == 1000, "ordinary slimes must not change"); h.succeed(); });
        });
        // ---- silverfish
        attack("silverfish_bite", MutantExtra.SILVERFISH, MutantSilverfish.BITE, 3, d -> {}, d -> need(d.helper, d.hurt(), "bite missed"));
        attack("silverfish_scales", MutantExtra.SILVERFISH, MutantSilverfish.SCALES, 10, d -> {}, d -> need(d.helper, d.hurt(), "scales missed"));
        test("silverfish_burrow", 140, h -> {
            Duel<MutantSilverfish> d = duel(h, MutantExtra.SILVERFISH.get(), 10);
            d.mutant.queueAttack(MutantSilverfish.BURROW);
            h.runAtTickTime(25, () -> {
                float before = d.mutant.getHealth();
                d.mutant.hurt(h.getLevel().damageSources().generic(), 10);
                need(h, d.mutant.isBurrowed() && d.mutant.getHealth() == before, "can be hit under the ground");
            });
            h.succeedWhen(() -> need(h, d.hurt() && d.prey.getDeltaMovement().y > 0.5 && !d.mutant.isBurrowed(), "did not erupt below the prey"));
        });
        attack("silverfish_roll", MutantExtra.SILVERFISH, MutantSilverfish.ROLL, 8, d -> {}, d -> need(d.helper, d.hurt() && d.prey.getHealth() < 991, "roll missed"));
        test("silverfish_flips_at_walls", 140, h -> {
            for (BlockPos p : BlockPos.betweenClosed(5, 2, 12, 16, 6, 12)) h.setBlock(p, Blocks.STONE);
            Duel<MutantSilverfish> d = duel(h, MutantExtra.SILVERFISH.get(), 9);
            d.prey.discard();
            d.mutant.queueAttack(MutantSilverfish.ROLL);
            h.succeedWhen(() -> {
                need(h, d.mutant.attack() == MutantSilverfish.FLIPPED, "not flipped");
                float before = d.mutant.getHealth();
                d.mutant.hurt(h.getLevel().damageSources().magic(), 10);
                need(h, before - d.mutant.getHealth() == 20, "belly not soft: " + (before - d.mutant.getHealth()));
            });
        });
        test("silverfish_swarm", 60, h -> {
            h.setBlock(new BlockPos(8, 2, 5), Blocks.INFESTED_STONE);
            Duel<MutantSilverfish> d = duel(h, MutantExtra.SILVERFISH.get(), 9);
            d.mutant.queueAttack(MutantSilverfish.SWARM);
            h.succeedWhen(() -> { need(h, d.near(Silverfish.class).size() >= 4, "swarm size " + d.near(Silverfish.class).size()); h.assertBlockPresent(Blocks.AIR, 8, 2, 5); });
        });
        // ---- endermite
        attack("endermite_slash", MutantExtra.ENDERMITE, MutantEndermite.SLASH, 2.5, d -> {}, d -> need(d.helper, d.hurt(), "slash missed"));
        attack("endermite_blink", MutantExtra.ENDERMITE, MutantEndermite.BLINK, 11, d -> d.mutant.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0), d -> need(d.helper, d.hurt() && d.gap() < 4, "blink failed, gap " + d.gap()));
        test("endermite_orbs", 140, h -> {
            Duel<MutantEndermite> d = duel(h, MutantExtra.ENDERMITE.get(), 9);
            Vec3 start = d.prey.position();
            d.mutant.queueAttack(MutantEndermite.ORBS);
            h.succeedWhen(() -> need(h, d.hurt() && d.prey.position().distanceTo(start) > 1, "prey still in place"));
        });
        attack("endermite_spikes", MutantExtra.ENDERMITE, MutantEndermite.SPIKES, 5, d -> {}, d -> need(d.helper, d.hurt() && d.prey.hasEffect(MobEffects.LEVITATION), "spikes missed"));
        attack("endermite_swarm", MutantExtra.ENDERMITE, MutantEndermite.SWARM, 9, d -> {}, d -> need(d.helper, d.near(Endermite.class).size() == 4, "swarm size " + d.near(Endermite.class).size()));
        test("endermite_hates_water", 60, h -> {
            flood(h);
            MutantEndermite m = h.spawn(MutantExtra.ENDERMITE.get(), new BlockPos(10, 2, 10));
            h.runAtTickTime(30, () -> {
                need(h, m.getHealth() < m.getMaxHealth(), "water does not hurt");
                Vec3 at = m.position();
                for (int i = 0; i < 12; i++) m.hurt(h.getLevel().damageSources().arrow(EntityType.ARROW.create(h.getLevel()), null), 1);
                need(h, m.position().equals(at), "blinks although it is wet");
                h.succeed();
            });
        });
        test("endermite_dodges_arrows", 40, h -> {
            MutantEndermite m = h.spawn(MutantExtra.ENDERMITE.get(), new BlockPos(10, 2, 10));
            int dodged = 0;
            for (int i = 0; i < 40; i++) {
                Vec3 at = h.absoluteVec(new Vec3(10.5, 2, 10.5));
                m.teleportTo(at.x, at.y, at.z); // or it blinks its way into the flooded arenas
                m.setHealth(m.getMaxHealth());
                m.invulnerableTime = 0;
                m.hurt(h.getLevel().damageSources().arrow(EntityType.ARROW.create(h.getLevel()), null), 5);
                if (!m.position().equals(at)) { dodged++; need(h, m.getHealth() == m.getMaxHealth(), "hurt although it dodged"); }
            }
            need(h, dodged > 7 && dodged < 33, "dodged " + dodged + " of 40");
            h.succeed();
        });
        // ---- magma cube
        attack("magma_cube_smash", MutantExtra.MAGMA_CUBE, MutantMagmaCube.SMASH, 3, d -> {}, d -> need(d.helper, d.hurt() && d.prey.isOnFire(), "smash missed"));
        attack("magma_cube_leap", MutantExtra.MAGMA_CUBE, MutantMagmaCube.LEAP, 9, d -> {}, d -> need(d.helper, d.hurt() && d.near(Spike.class).size() > 8, "leap missed"));
        attack("magma_cube_erupt", MutantExtra.MAGMA_CUBE, MutantMagmaCube.ERUPT, 9, d -> d.mutant.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0), d -> need(d.helper, d.hurt() && d.prey.isOnFire(), "no bomb hit"));
        attack("magma_cube_spikes", MutantExtra.MAGMA_CUBE, MutantMagmaCube.SPIKES, 8, d -> {}, d -> need(d.helper, d.hurt() && d.prey.isOnFire(), "spikes missed"));
        test("magma_cube_cools", 60, h -> {
            MutantMagmaCube m = h.spawn(MutantExtra.MAGMA_CUBE.get(), new BlockPos(10, 2, 10));
            m.hurt(h.getLevel().damageSources().lava(), 10);
            need(h, m.getHealth() == m.getMaxHealth(), "lava hurts");
            Snowball ball = new Snowball(h.getLevel(), 0, 0, 0);
            for (int i = 0; i < 4; i++) m.hurt(h.getLevel().damageSources().thrown(ball, null), 0);
            h.runAtTickTime(5, () -> { need(h, m.attack() == MutantMob.NONE && m.getHealth() < m.getMaxHealth(), "sets too early or snow does nothing"); m.hurt(h.getLevel().damageSources().thrown(ball, null), 0); });
            h.runAtTickTime(10, () -> { need(h, m.attack() == MutantMagmaCube.COOLED, "did not set"); h.succeed(); });
        });
        test("magma_cube_sets_in_water", 120, h -> {
            flood(h);
            MutantMagmaCube m = h.spawn(MutantExtra.MAGMA_CUBE.get(), new BlockPos(10, 2, 10));
            h.succeedWhen(() -> need(h, m.attack() == MutantMagmaCube.COOLED, "water does nothing"));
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
        // ---- ghast
        attack("ghast_barrage", MutantExtra.GHAST, MutantGhast.BARRAGE, 10, d -> {}, d -> need(d.helper, d.hurt(), "no fireball hit"));
        attack("ghast_lash", MutantExtra.GHAST, MutantGhast.LASH, 5, d -> {}, d -> need(d.helper, d.hurt(), "tentacles missed"));
        attack("ghast_wail", MutantExtra.GHAST, MutantGhast.WAIL, 9, d -> {}, d -> need(d.helper, d.hurt() && d.prey.hasEffect(MobEffects.CONFUSION) && d.prey.hasEffect(MobEffects.WEAKNESS), "wail did nothing"));
        attack("ghast_tears", MutantExtra.GHAST, MutantGhast.TEARS, 6, d -> {}, d -> need(d.helper, d.prey.getHealth() < 992 && d.prey.hasEffect(MobEffects.WEAKNESS), "tears missed"));
        test("ghast_grab", 200, h -> {
            Duel<MutantGhast> d = duel(h, MutantExtra.GHAST.get(), 9);
            float[] low = {1000};
            double[] high = {0};
            d.mutant.queueAttack(MutantGhast.GRAB);
            h.onEachTick(() -> { if (d.prey.isPassenger()) { low[0] = Math.min(low[0], d.prey.getHealth()); high[0] = Math.max(high[0], d.prey.getY() - h.absolutePos(BlockPos.ZERO).getY()); d.prey.stopRiding(); } });
            h.runAtTickTime(150, () -> { need(h, low[0] < 995 && high[0] > 7 && !d.prey.isPassenger(), "squeezed to " + low[0] + ", lifted to " + high[0]); h.succeed(); });
        });
        test("ghast_break_free", 90, h -> {
            Duel<MutantGhast> d = duel(h, MutantExtra.GHAST.get(), 7);
            d.mutant.queueAttack(MutantGhast.GRAB);
            h.runAtTickTime(60, () -> { need(h, d.prey.isPassenger(), "not grabbed"); d.mutant.hurt(h.getLevel().damageSources().magic(), 25); });
            h.runAtTickTime(64, () -> { need(h, !d.prey.isPassenger(), "damage did not free the prey"); h.succeed(); });
        });
        test("ghast_reflected_fireball", 120, h -> {
            MutantGhast m = h.spawn(MutantExtra.GHAST.get(), new BlockPos(10, 8, 10));
            Player player = h.makeMockPlayer();
            LargeFireball ball = new LargeFireball(h.getLevel(), player, 0, 0, 1, 1);
            h.runAtTickTime(20, () -> { need(h, !m.onGround(), "does not fly"); m.hurt(h.getLevel().damageSources().fireball(ball, player), 6); });
            h.runAtTickTime(60, () -> {
                need(h, m.attack() == MutantGhast.FALLEN && m.onGround() && m.getHealth() < 125, "still up, attack " + m.attack() + ", health " + m.getHealth());
                float before = m.getHealth();
                m.invulnerableTime = 0;
                m.hurt(h.getLevel().damageSources().magic(), 10);
                need(h, before - m.getHealth() == 15, "not vulnerable on the ground");
                h.succeed();
            });
        });
        test("ghast_wanders", 260, h -> {
            MutantGhast m = h.spawn(MutantExtra.GHAST.get(), new BlockPos(10, 2, 10));
            Vec3 start = m.position();
            h.succeedWhen(() -> need(h, !m.onGround() && m.getY() > start.y + 1 && m.distanceToSqr(start) > 9, "stays put"));
        });
        // ---- guardian
        attack("guardian_beam", MutantExtra.GUARDIAN, MutantGuardian.BEAM, 11, d -> flood(d.helper), d -> need(d.helper, d.prey.getHealth() <= 980, "beam health " + d.prey.getHealth()));
        attack("guardian_beam_on_land", MutantExtra.GUARDIAN, MutantGuardian.BEAM, 11, d -> {}, d -> need(d.helper, d.prey.getHealth() <= 980, "beam health " + d.prey.getHealth()));
        attack("guardian_spines", MutantExtra.GUARDIAN, MutantGuardian.SPINES, 8, d -> flood(d.helper), d -> need(d.helper, d.hurt(), "no spine hit"));
        attack("guardian_charge", MutantExtra.GUARDIAN, MutantGuardian.CHARGE, 10, d -> flood(d.helper), d -> need(d.helper, d.hurt(), "charge missed"));
        attack("guardian_curse", MutantExtra.GUARDIAN, MutantGuardian.CURSE, 10, d -> flood(d.helper), d -> need(d.helper, d.prey.hasEffect(MobEffects.DIG_SLOWDOWN) && d.prey.hasEffect(MobEffects.DARKNESS), "no curse"));
        attack("guardian_tail", MutantExtra.GUARDIAN, MutantGuardian.TAIL, 4, d -> flood(d.helper), d -> need(d.helper, d.hurt(), "tail missed"));
        test("guardian_beam_stops_at_walls", 110, h -> {
            Duel<MutantGuardian> d = duel(h, MutantExtra.GUARDIAN.get(), 11);
            for (BlockPos p : BlockPos.betweenClosed(1, 2, 9, 19, 9, 9)) h.setBlock(p, Blocks.STONE);
            d.mutant.queueAttack(MutantGuardian.BEAM);
            h.runAtTickTime(85, () -> { need(h, d.mutant.attack() == MutantGuardian.BEAM && !d.hurt(), "burnt through the wall"); h.succeed(); });
        });
        test("guardian_eye_can_be_struck", 80, h -> {
            flood(h);
            Duel<MutantGuardian> d = duel(h, MutantExtra.GUARDIAN.get(), 11);
            d.mutant.queueAttack(MutantGuardian.BEAM);
            h.runAtTickTime(15, () -> d.mutant.hurt(h.getLevel().damageSources().magic(), 15));
            h.runAtTickTime(60, () -> { need(h, d.mutant.attack() == MutantGuardian.STUN && !d.hurt(), "beam went on, attack " + d.mutant.attack()); h.succeed(); });
        });
        test("guardian_thorns_and_dry_skin", 60, h -> {
            MutantGuardian dry = h.spawn(MutantExtra.GUARDIAN.get(), new BlockPos(5, 2, 5));
            h.setBlock(new BlockPos(14, 2, 14), Blocks.WATER);
            MutantGuardian wet = h.spawn(MutantExtra.GUARDIAN.get(), new BlockPos(14, 2, 14));
            for (MutantGuardian g : List.of(dry, wet)) g.setNoAi(true);
            Cow attacker = h.spawn(EntityType.COW, new BlockPos(10, 2, 10));
            h.runAtTickTime(10, () -> {
                dry.hurt(h.getLevel().damageSources().magic(), 10);
                wet.hurt(h.getLevel().damageSources().magic(), 10);
                need(h, dry.getMaxHealth() - dry.getHealth() == 15 && wet.getMaxHealth() - wet.getHealth() == 10, "dry " + dry.getHealth() + ", wet " + wet.getHealth());
                wet.invulnerableTime = 0;
                wet.hurt(h.getLevel().damageSources().mobAttack(attacker), 20);
                need(h, attacker.getHealth() == attacker.getMaxHealth() - 4, "no thorns");
                h.succeed();
            });
        });
        test("guardian_spawns", 60, h -> {
            flood(h);
            int[] count = {0, 0};
            for (int i = 0; i < 4000; i++) {
                Guardian g = EntityType.GUARDIAN.create(h.getLevel());
                g.moveTo(h.absoluteVec(new Vec3(10, 3, 10)));
                ForgeEventFactory.onFinalizeSpawn(g, h.getLevel(), h.getLevel().getCurrentDifficultyAt(g.blockPosition()), MobSpawnType.NATURAL, null, null);
                if (g.isSpawnCancelled()) count[0]++;
                for (MutantGuardian m : h.getLevel().getEntitiesOfClass(MutantGuardian.class, g.getBoundingBox().inflate(3))) { count[1]++; m.discard(); }
                g.discard();
            }
            need(h, count[0] == count[1] && count[0] > 50 && count[0] < 160, "swapped " + count[0] + ", mutants " + count[1]);
            h.succeed();
        });
        // ---- stray
        attack("stray_volley", MutantExtra.STRAY, MutantStray.VOLLEY, 12, d -> {}, d -> need(d.helper, d.prey.getHealth() < 990 && d.prey.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "volley missed, health " + d.prey.getHealth()));
        attack("stray_glacier", MutantExtra.STRAY, MutantStray.GLACIER, 9, d -> {}, d -> need(d.helper, d.hurt() && d.prey.getTicksFrozen() > 0 && d.near(Spike.class).size() > 10, "no ice"));
        attack("stray_rain", MutantExtra.STRAY, MutantStray.RAIN, 12, d -> {}, d -> need(d.helper, d.prey.getHealth() < 990, "rain missed, health " + d.prey.getHealth()));
        attack("stray_bash", MutantExtra.STRAY, MutantStray.BASH, 3, d -> {}, d -> need(d.helper, d.hurt() && d.prey.getTicksFrozen() > 0, "bash missed"));
        attack("stray_blizzard", MutantExtra.STRAY, MutantStray.BLIZZARD, 6, d -> {}, d -> need(d.helper, d.prey.getHealth() < 992 && d.prey.getTicksFrozen() > 100, "no frost, health " + d.prey.getHealth() + ", frozen " + d.prey.getTicksFrozen()));
        test("stray_fears_fire", 60, h -> {
            Duel<MutantStray> d = duel(h, MutantExtra.STRAY.get(), 12);
            d.mutant.queueAttack(MutantStray.BLIZZARD);
            h.runAtTickTime(20, () -> {
                need(h, d.mutant.attack() == MutantStray.BLIZZARD, "no blizzard");
                d.mutant.setSecondsOnFire(5);
                float before = d.mutant.getHealth();
                d.mutant.hurt(h.getLevel().damageSources().inFire(), 5);
                need(h, before - d.mutant.getHealth() > 7, "fire did only " + (before - d.mutant.getHealth()));
            });
            h.runAtTickTime(25, () -> { need(h, d.mutant.attack() != MutantStray.BLIZZARD, "blizzard went on"); h.succeed(); });
        });
        test("stray_freezes_water", 200, h -> {
            for (BlockPos p : BlockPos.betweenClosed(1, 2, 6, 19, 2, 19)) h.setBlock(p, Blocks.WATER);
            for (BlockPos p : BlockPos.betweenClosed(1, 2, 1, 19, 2, 5)) h.setBlock(p, Blocks.STONE);
            MutantStray m = h.spawn(MutantExtra.STRAY.get(), new BlockPos(10, 3, 3));
            m.goalSelector.removeAllGoals(g -> true);
            m.setOnGround(true);
            h.onEachTick(() -> m.getMoveControl().setWantedPosition(m.getX(), m.getY(), h.absoluteVec(new Vec3(0, 0, 16)).z, 1));
            h.succeedWhen(() -> need(h, m.getZ() > h.absoluteVec(new Vec3(0, 0, 12)).z && !m.isInWater() && m.getBlockStateOn().is(Blocks.FROSTED_ICE), "cannot cross"));
        });
        // ---- wolf
        attack("wolf_bite", MutantExtra.WOLF, MutantWolf.BITE, 2.8, d -> {}, d -> need(d.helper, d.hurt(), "bite missed"));
        attack("wolf_lunge", MutantExtra.WOLF, MutantWolf.LUNGE, 9, d -> {}, d -> need(d.helper, d.hurt() && d.prey.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "lunge missed"));
        attack("wolf_dash", MutantExtra.WOLF, MutantWolf.DASH, 8, d -> {}, d -> need(d.helper, d.hurt() && d.mutant.getZ() > d.prey.getZ() - 1, "dash missed"));
        test("wolf_maul", 140, h -> {
            Duel<MutantWolf> d = duel(h, MutantExtra.WOLF.get(), 2.8);
            d.mutant.queueAttack(MutantWolf.MAUL);
            boolean[] seen = new boolean[1];
            h.onEachTick(() -> seen[0] |= d.prey.getVehicle() == d.mutant);
            h.succeedWhen(() -> need(h, seen[0] && !d.prey.isPassenger() && d.prey.getHealth() < 985, "held " + seen[0] + ", health " + d.prey.getHealth()));
        });
        test("wolf_maul_breaks_off", 60, h -> {
            Duel<MutantWolf> d = duel(h, MutantExtra.WOLF.get(), 2.8);
            d.mutant.queueAttack(MutantWolf.MAUL);
            h.runAtTickTime(20, () -> {
                need(h, d.prey.isPassenger(), "not grabbed");
                d.mutant.hurt(h.getLevel().damageSources().generic(), 30);
            });
            h.runAtTickTime(24, () -> { need(h, !d.prey.isPassenger(), "a hard blow should free the victim"); h.succeed(); });
        });
        test("wolf_pack", 80, h -> {
            Duel<MutantWolf> d = duel(h, MutantExtra.WOLF.get(), 10);
            d.mutant.queueAttack(MutantWolf.HOWL);
            h.runAtTickTime(40, () -> {
                List<Wolf> pack = d.near(Wolf.class);
                need(h, pack.size() == 3 && pack.stream().allMatch(w -> w.getTarget() == d.prey && w.hasEffect(MobEffects.MOVEMENT_SPEED)) && d.mutant.hasEffect(MobEffects.DAMAGE_BOOST), "pack of " + pack.size());
                ForgeEventFactory.onAnimalTame(pack.get(0), h.makeMockPlayer());
                pack.forEach(w -> w.tickCount = 1300);
            });
            h.runAtTickTime(45, () -> { need(h, d.near(Wolf.class).size() == 1, "only the one that got bones should stay: " + d.near(Wolf.class).size()); h.succeed(); });
        });
        test("wolf_taming", 260, h -> {
            var owner = new net.minecraftforge.common.util.FakePlayer(h.getLevel(), new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "keeper"));
            owner.moveTo(h.absoluteVec(new Vec3(10, 2, 8)));
            h.getLevel().players().add(owner); // so that the wolf finds its owner
            MutantWolf wolf = h.spawn(MutantExtra.WOLF.get(), new BlockPos(10, 2, 5));
            ItemStack bones = new ItemStack(Items.BONE, 64);
            owner.setItemInHand(InteractionHand.MAIN_HAND, bones);
            wolf.interact(owner, InteractionHand.MAIN_HAND);
            need(h, bones.getCount() == 64 && !wolf.isTame(), "a healthy one takes no bones");
            wolf.setHealth(40);
            for (int i = 0; i < 60 && !wolf.isTame(); i++) wolf.interact(owner, InteractionHand.MAIN_HAND);
            need(h, wolf.isTame() && wolf.getOwner() == owner && bones.getCount() < 64 && wolf.getHealth() == 80, "not tamed, health " + wolf.getHealth());
            owner.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BEEF, 2));
            wolf.interact(owner, InteractionHand.MAIN_HAND);
            need(h, wolf.getHealth() == 86 && owner.getMainHandItem().getCount() == 1, "meat does not heal, " + wolf.getHealth());
            owner.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            wolf.interact(owner, InteractionHand.MAIN_HAND);
            need(h, wolf.isSitting(), "does not sit");
            var tag = new net.minecraft.nbt.CompoundTag();
            wolf.saveWithoutId(tag);
            MutantWolf copy = MutantExtra.WOLF.get().create(h.getLevel());
            copy.load(tag);
            need(h, copy.isSitting() && owner.getUUID().equals(copy.getOwnerUUID()), "forgets its owner");
            Wolf dog = h.spawn(EntityType.WOLF, new BlockPos(3, 2, 3));
            dog.setNoAi(true);
            dog.tame(owner);
            need(h, !wolf.canStrike(owner) && !wolf.canAttack(owner) && !wolf.canStrike(dog), "would hurt its own side");
            MutantWolf turned = MutantExtra.WOLF.get().create(h.getLevel()); // what the potions of the other mods do to a dog
            turned.moveTo(dog.position());
            h.getLevel().addFreshEntity(turned);
            need(h, owner.getUUID().equals(turned.getOwnerUUID()), "a mutated dog must stay loyal");
            turned.discard();
            owner.moveTo(h.absoluteVec(new Vec3(17, 2, 17)));
            h.runAtTickTime(60, () -> {
                need(h, h.relativeVec(wolf.position()).z < 6, "sits badly");
                wolf.interact(owner, InteractionHand.MAIN_HAND);
            });
            Mob[] foe = new Mob[1];
            double[] closest = {99}; // it strolls about once it has caught up
            h.onEachTick(() -> closest[0] = Math.min(closest[0], wolf.distanceTo(owner)));
            h.runAtTickTime(130, () -> {
                need(h, closest[0] < 5.5 && wolf.distanceTo(owner) < 11, "does not follow, " + closest[0] + ", now " + wolf.distanceTo(owner));
                foe[0] = sturdy(h, EntityType.COW, new Vec3(8, 2, 14));
                owner.tickCount = 500; // FakePlayers do not age
                owner.setLastHurtMob(foe[0]);
            });
            h.runAtTickTime(250, () -> {
                h.getLevel().players().remove(owner);
                need(h, foe[0].getHealth() < 1000 && dog.getHealth() == dog.getMaxHealth(), "does not help, target " + wolf.getTarget());
                h.succeed();
            });
        });
        // ---- chicken
        attack("chicken_peck", MutantExtra.CHICKEN, MutantChicken.PECK, 2.8, d -> {}, d -> need(d.helper, d.prey.getHealth() < 1000 - 12, "one peck at most, " + d.prey.getHealth()));
        attack("chicken_eggs", MutantExtra.CHICKEN, MutantChicken.EGGS, 11, d -> {}, d -> need(d.helper, d.hurt() && d.gap() > 3, "eggs missed"));
        attack("chicken_talons", MutantExtra.CHICKEN, MutantChicken.TALONS, 9, d -> {}, d -> need(d.helper, d.hurt(), "talons missed"));
        attack("chicken_gale", MutantExtra.CHICKEN, MutantChicken.GALE, 4, d -> d.mutant.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0), d -> need(d.helper, d.hurt() && d.gap() > 7, "blown to " + d.gap()));
        test("chicken_crow", 60, h -> {
            Duel<MutantChicken> d = duel(h, MutantExtra.CHICKEN.get(), 7);
            Mob zombie = sturdy(h, EntityType.HUSK, new Vec3(14, 2, 8));
            zombie.setTarget(d.mutant);
            d.mutant.queueAttack(MutantChicken.CROW);
            h.succeedWhen(() -> need(h, d.prey.hasEffect(MobEffects.WEAKNESS) && d.prey.hasEffect(MobEffects.MOVEMENT_SLOWDOWN) && !d.prey.isOnFire() && zombie.isOnFire(), "nobody listens"));
        });
        test("chicken_loves_seeds", 200, h -> {
            Duel<MutantChicken> d = duel(h, MutantExtra.CHICKEN.get(), 12);
            ItemEntity seeds = h.spawnItem(Items.WHEAT_SEEDS, 6, 2, 8);
            seeds.setItem(new ItemStack(Items.WHEAT_SEEDS, 2));
            h.onEachTick(() -> d.mutant.setTarget(d.prey));
            boolean[] fed = new boolean[1];
            h.succeedWhen(() -> {
                if (d.mutant.attack() == MutantChicken.FEED && !fed[0]) {
                    fed[0] = true;
                    float before = d.mutant.getHealth();
                    d.mutant.hurt(h.getLevel().damageSources().magic(), 10);
                    need(h, before - d.mutant.getHealth() == 15, "it should be careless while eating");
                }
                need(h, fed[0] && seeds.isRemoved(), "leaves the seeds");
            });
        });
        // ---- sheep
        attack("sheep_butt", MutantExtra.SHEEP, MutantSheep.BUTT, 3, d -> {}, d -> need(d.helper, d.hurt() && d.gap() > 5, "butt missed"));
        attack("sheep_wool", MutantExtra.SHEEP, MutantSheep.WOOL, 11, d -> d.mutant.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0), d -> need(d.helper, d.hurt() && d.prey.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "wool missed"));
        attack("sheep_stomp", MutantExtra.SHEEP, MutantSheep.STOMP, 7, d -> {}, d -> need(d.helper, d.hurt(), "stomp missed"));
        test("sheep_spark", 60, h -> {
            Duel<MutantSheep> d = duel(h, MutantExtra.SHEEP.get(), 7);
            Mob friend = sturdy(h, EntityType.HUSK, new Vec3(13, 2, 13)), bystander = sturdy(h, EntityType.COW, new Vec3(8, 2, 13));
            friend.setTarget(d.mutant);
            d.mutant.queueAttack(MutantSheep.SPARK);
            h.runAtTickTime(40, () -> { need(h, d.hurt() && friend.getHealth() < 1000 && bystander.getHealth() == 1000, "spark: " + d.prey.getHealth() + ", " + friend.getHealth() + ", " + bystander.getHealth()); h.succeed(); });
        });
        test("sheep_wool_and_shears", 160, h -> {
            for (BlockPos p : BlockPos.betweenClosed(6, 1, 6, 14, 1, 14)) h.setBlock(p, Blocks.GRASS_BLOCK);
            MutantSheep m = h.spawn(MutantExtra.SHEEP.get(), new BlockPos(10, 2, 10));
            float before = m.getHealth();
            m.hurt(h.getLevel().damageSources().magic(), 10);
            need(h, before - m.getHealth() == 10, "magic goes through wool");
            m.invulnerableTime = 0;
            m.setHealth(before);
            m.hurt(h.getLevel().damageSources().generic(), 10);
            need(h, before - m.getHealth() == 10, "generic damage bypasses armor");
            m.invulnerableTime = 0;
            m.setHealth(before);
            Cow cow = EntityType.COW.create(h.getLevel());
            m.hurt(h.getLevel().damageSources().mobAttack(cow), 10);
            need(h, before - m.getHealth() <= 5, "wool does not soften blows");
            Player p = h.makeMockPlayer();
            ItemStack shears = new ItemStack(Items.SHEARS);
            p.setItemInHand(InteractionHand.MAIN_HAND, shears);
            shears.interactLivingEntity(p, m, InteractionHand.MAIN_HAND);
            need(h, !m.isWoolly() && !m.isShearable(shears, h.getLevel(), m.blockPosition()), "still woolly");
            h.assertItemEntityPresent(Items.WHITE_WOOL, new BlockPos(10, 2, 10), 4);
            var tag = new net.minecraft.nbt.CompoundTag();
            m.saveWithoutId(tag);
            MutantSheep copy = MutantExtra.SHEEP.get().create(h.getLevel());
            copy.load(tag);
            need(h, !copy.isWoolly(), "the wool is back after a restart");
            m.setTarget(null);
            m.setLastHurtByMob(null);
            m.queueAttack(MutantSheep.GRAZE);
            h.succeedWhen(() -> need(h, m.isWoolly() && BlockPos.betweenClosedStream(6, 1, 6, 14, 1, 14).anyMatch(b -> h.getBlockState(b).is(Blocks.DIRT)), "no new wool"));
        });
        test("sheep_wool_burns", 40, h -> {
            MutantSheep m = h.spawn(MutantExtra.SHEEP.get(), new BlockPos(10, 2, 10));
            m.setSecondsOnFire(3);
            h.succeedWhen(() -> need(h, !m.isWoolly(), "fireproof wool"));
        });
        // ---- cow
        test("cow_gore", 60, h -> {
            Duel<MutantCow> d = duel(h, MutantExtra.COW.get(), 3);
            d.mutant.queueAttack(MutantCow.GORE);
            double[] top = new double[1];
            h.onEachTick(() -> top[0] = Math.max(top[0], h.relativeVec(d.prey.position()).y));
            h.succeedWhen(() -> need(h, d.hurt() && top[0] > 6, "tossed to " + top[0]));
        });
        attack("cow_charge", MutantExtra.COW, MutantCow.CHARGE, 11, d -> {}, d -> need(d.helper, d.hurt(), "charge missed"));
        attack("cow_stampede", MutantExtra.COW, MutantCow.STAMPEDE, 13, d -> d.mutant.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0), d -> need(d.helper, d.hurt() && d.gap() > 9, "nobody came, " + d.near(Stampede.class).size() + " cows"));
        test("cow_shield_stops_charge", 120, h -> {
            MutantCow m = h.spawn(MutantExtra.COW.get(), new Vec3(10.5, 2, 4));
            Mob foe = sturdy(h, EntityType.HUSK, new Vec3(10.5, 2, 12));
            foe.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.SHIELD));
            foe.startUsingItem(InteractionHand.MAIN_HAND);
            foe.setYRot(180);
            foe.setYHeadRot(180);
            m.setTarget(foe);
            m.queueAttack(MutantCow.CHARGE);
            h.succeedWhen(() -> {
                need(h, m.attack() == MutantCow.STUNNED, "goes through shields");
                need(h, foe.getHealth() == 1000, "the shield did not hold");
                float before = m.getHealth();
                m.hurt(h.getLevel().damageSources().magic(), 10);
                need(h, before - m.getHealth() == 20, "stunned should mean double damage");
            });
        });
        test("cow_milk", 100, h -> {
            Duel<MutantCow> d = duel(h, MutantExtra.COW.get(), 6);
            d.prey.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 1000));
            d.prey.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 1000));
            d.mutant.queueAttack(MutantCow.MILK);
            h.succeedWhen(() -> need(h, d.hurt() && !d.prey.hasEffect(MobEffects.REGENERATION) && d.prey.hasEffect(MobEffects.WEAKNESS) && d.prey.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "effects " + d.prey.getActiveEffects()));
        });
        test("cow_quake_and_jump", 60, h -> {
            Duel<MutantCow> d = duel(h, MutantExtra.COW.get(), 4);
            Mob flier = sturdy(h, EntityType.HUSK, new Vec3(14, 3.2, 5));
            flier.setNoGravity(true);
            flier.setTarget(d.mutant);
            d.mutant.queueAttack(MutantCow.QUAKE);
            h.runAtTickTime(30, () -> { need(h, d.hurt() && flier.getHealth() == 1000, "ground " + d.prey.getHealth() + ", air " + flier.getHealth()); h.succeed(); });
        });
        test("cow_is_full_of_milk", 20, h -> {
            MutantCow m = h.spawn(MutantExtra.COW.get(), new BlockPos(10, 2, 10));
            m.addEffect(new MobEffectInstance(MobEffects.POISON, 100));
            m.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100));
            need(h, !m.hasEffect(MobEffects.POISON) && m.hasEffect(MobEffects.MOVEMENT_SPEED), "effects " + m.getActiveEffects());
            var p = new net.minecraftforge.common.util.FakePlayer(h.getLevel(), new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "milker"));
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BUCKET));
            m.interact(p, InteractionHand.MAIN_HAND);
            need(h, p.getMainHandItem().is(Items.MILK_BUCKET), "no milk");
            h.succeed();
        });
        // ---- bee
        test("bee_sting", 340, h -> {
            Duel<MutantBee> d = duel(h, MutantExtra.BEE.get(), 9);
            d.mutant.queueAttack(MutantBee.STING);
            boolean[] lost = new boolean[1];
            h.succeedWhen(() -> {
                if (!d.mutant.isArmed() && !lost[0]) {
                    need(h, d.hurt() && d.prey.hasEffect(MobEffects.POISON), "lost its sting for nothing");
                    var tag = new net.minecraft.nbt.CompoundTag();
                    d.mutant.saveWithoutId(tag);
                    MutantBee copy = MutantExtra.BEE.get().create(h.getLevel());
                    copy.load(tag);
                    need(h, !copy.isArmed(), "a restart gives the sting back");
                    lost[0] = true;
                }
                need(h, lost[0] && d.mutant.isArmed(), "sting lost: " + lost[0]);
            });
        });
        attack("bee_needles", MutantExtra.BEE, MutantBee.NEEDLES, 11, d -> {}, d -> need(d.helper, d.hurt() && d.prey.hasEffect(MobEffects.POISON), "needles missed"));
        attack("bee_honey", MutantExtra.BEE, MutantBee.HONEY, 9, d -> {}, d -> need(d.helper, d.prey.hasEffect(MobEffects.MOVEMENT_SLOWDOWN) && !d.near(AreaEffectCloud.class).isEmpty(), "honey missed"));
        attack("bee_buzz", MutantExtra.BEE, MutantBee.BUZZ, 4, d -> {}, d -> need(d.helper, d.hurt() && d.prey.hasEffect(MobEffects.CONFUSION), "nothing heard"));
        test("bee_swarm", 200, h -> {
            Duel<MutantBee> d = duel(h, MutantExtra.BEE.get(), 9);
            d.mutant.goalSelector.removeAllGoals(g -> g.getClass().getSimpleName().equals("Drift"));
            d.mutant.queueAttack(MutantBee.SWARM);
            h.runAtTickTime(30, () -> need(h, d.near(Bee.class).size() == 4 && d.near(Bee.class).stream().allMatch(b -> b.getTarget() == d.prey && b.isAngry()), "swarm of " + d.near(Bee.class).size()));
            boolean[] stung = new boolean[1];
            h.succeedWhen(() -> {
                if (!stung[0] && d.near(Bee.class).stream().anyMatch(Bee::hasStung)) {
                    stung[0] = true;
                    d.near(Bee.class).forEach(b -> b.tickCount = 1300);
                }
                need(h, stung[0] && d.near(Bee.class).isEmpty(), "stung " + stung[0]);
            });
        });
        test("bee_smoke", 200, h -> {
            for (BlockPos p : BlockPos.betweenClosed(9, 2, 9, 11, 2, 11)) h.setBlock(p, Blocks.CAMPFIRE);
            MutantBee m = h.spawn(MutantExtra.BEE.get(), new BlockPos(10, 5, 10));
            m.setTarget(sturdy(h, EntityType.HUSK, new Vec3(16, 2, 16)));
            boolean[] checked = new boolean[1];
            h.succeedWhen(() -> {
                need(h, m.attack() == MutantBee.GROGGY && m.onGround(), "wide awake at " + h.relativeVec(m.position()));
                need(h, m.getTarget() == null || checked[0], "still angry");
                float before = m.getHealth();
                m.invulnerableTime = 0;
                m.hurt(h.getLevel().damageSources().magic(), 10);
                checked[0] = true;
                need(h, before - m.getHealth() == 17.5F, "groggy should hurt more: " + (before - m.getHealth()));
            });
        });
        test("bee_flies_and_pollinates", 500, h -> {
            for (BlockPos p : BlockPos.betweenClosed(0, 1, 0, 20, 1, 20)) h.setBlock(p, Blocks.FARMLAND);
            for (BlockPos p : BlockPos.betweenClosed(0, 2, 0, 20, 2, 20)) h.setBlock(p, Blocks.WHEAT);
            MutantBee m = h.spawn(MutantExtra.BEE.get(), new BlockPos(10, 4, 10));
            Vec3 start = m.position();
            double[] far = new double[1];
            h.onEachTick(() -> {
                far[0] = Math.max(far[0], m.position().distanceTo(start));
                need(h, h.relativeVec(m.position()).y < 14, "off into the sky");
            });
            h.succeedWhen(() -> need(h, far[0] > 4 && BlockPos.betweenClosedStream(0, 2, 0, 20, 2, 20).anyMatch(b -> h.getBlockState(b).is(Blocks.WHEAT) && h.getBlockState(b).getValue(net.minecraft.world.level.block.CropBlock.AGE) >= 2), "moved " + far[0]));
        });
        test("bee_spawn_rules", 20, h -> {
            h.setBlock(new BlockPos(10, 1, 10), Blocks.GRASS_BLOCK);
            long time = h.getLevel().getDayTime();
            int[] count = new int[2];
            for (int night = 0; night < 2; night++) {
                h.getLevel().setDayTime(night * 12000 + 6000);
                h.getLevel().updateSkyBrightness();
                if (net.minecraft.world.entity.SpawnPlacements.checkSpawnRules(MutantExtra.BEE.get(), h.getLevel(), MobSpawnType.NATURAL, h.absolutePos(new BlockPos(10, 2, 10)), h.getLevel().random)) count[night]++;
            }
            h.getLevel().setDayTime(time);
            h.getLevel().updateSkyBrightness();
            need(h, count[0] == 1 && count[1] == 0, "day " + count[0] + ", night " + count[1]);
            MutantBee m = h.spawn(MutantExtra.BEE.get(), new BlockPos(10, 2, 10));
            h.getLevel().setDayTime(6000);
            h.getLevel().updateSkyBrightness();
            boolean day = m.checkSpawnRules(h.getLevel(), MobSpawnType.NATURAL);
            h.getLevel().setDayTime(time);
            h.getLevel().updateSkyBrightness();
            need(h, day, "shuns the light");
            h.succeed();
        });
        // ---- rabbit
        attack("rabbit_jab", MutantExtra.RABBIT, MutantRabbit.JAB, 2.6, d -> {}, d -> need(d.helper, d.prey.getHealth() < 1000 - 8, "one jab at most, " + d.prey.getHealth()));
        attack("rabbit_kick", MutantExtra.RABBIT, MutantRabbit.KICK, 2.6, d -> d.mutant.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0), d -> need(d.helper, d.hurt() && d.gap() > 9, "kicked to " + d.gap()));
        attack("rabbit_bounce", MutantExtra.RABBIT, MutantRabbit.BOUNCE, 7, d -> {}, d -> need(d.helper, d.prey.getHealth() < 1000 - 13, "one bounce at most, " + d.prey.getHealth()));
        attack("rabbit_carrots", MutantExtra.RABBIT, MutantRabbit.CARROTS, 12, d -> {}, d -> need(d.helper, d.hurt() && d.gap() > 4, "carrots missed"));
        test("rabbit_frenzy", 80, h -> {
            Duel<MutantRabbit> d = duel(h, MutantExtra.RABBIT.get(), 8);
            need(h, !d.mutant.isFrenzied(), "born angry");
            d.mutant.hurt(h.getLevel().damageSources().generic(), 60);
            h.succeedWhen(() -> {
                need(h, d.mutant.isFrenzied() && d.mutant.hasEffect(MobEffects.MOVEMENT_SPEED) && d.mutant.hasEffect(MobEffects.DAMAGE_BOOST), "stays calm");
                var tag = new net.minecraft.nbt.CompoundTag();
                d.mutant.saveWithoutId(tag);
                MutantRabbit copy = MutantExtra.RABBIT.get().create(h.getLevel());
                copy.load(tag);
                need(h, copy.isFrenzied(), "forgets its rage");
            });
        });
        for (boolean brave : new boolean[]{false, true}) test("rabbit_" + (brave ? "defies" : "fears") + "_wolves", 80, h -> {
            MutantRabbit m = h.spawn(MutantExtra.RABBIT.get(), new BlockPos(10, 2, 10));
            Wolf wolf = h.spawn(EntityType.WOLF, new BlockPos(14, 2, 10));
            wolf.setNoAi(true);
            if (brave) {
                var tag = new net.minecraft.nbt.CompoundTag();
                m.saveWithoutId(tag);
                tag.putBoolean("Frenzied", true);
                m.load(tag);
                h.onEachTick(() -> need(h, m.attack() != MutantRabbit.COWER, "a frenzied one should not care"));
                h.runAtTickTime(60, h::succeed);
                return;
            }
            h.succeedWhen(() -> {
                need(h, m.attack() == MutantRabbit.COWER, "not afraid");
                float before = m.getHealth();
                m.hurt(h.getLevel().damageSources().magic(), 10);
                need(h, before - m.getHealth() == 15, "cowering should hurt more: " + (before - m.getHealth()));
            });
        });
        test("bell_stinger_and_paw_work", 80, h -> {
            Player p = h.makeMockPlayer();
            p.moveTo(h.absoluteVec(new Vec3(10.5, 2, 3)));
            p.setYRot(0);
            p.setXRot(0);
            Mob cow = sturdy(h, EntityType.COW, new Vec3(10.5, 2, 9));
            Wolf dog = h.spawn(EntityType.WOLF, new BlockPos(9, 2, 8));
            dog.setNoAi(true);
            dog.tame(p);
            Consumer<Item> use = item -> {
                p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
                item.use(h.getLevel(), p, InteractionHand.MAIN_HAND);
                need(h, p.getMainHandItem().getDamageValue() == 1 && p.getCooldowns().isOnCooldown(item), item + " is free to spam");
            };
            use.accept(MutantExtra.STAMPEDE_BELL.get());
            need(h, h.getLevel().getEntitiesOfClass(Stampede.class, p.getBoundingBox().inflate(8)).size() == 5, "no herd");
            p.addEffect(new MobEffectInstance(MobEffects.POISON, 1000));
            p.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 1000));
            p.setShiftKeyDown(true);
            use.accept(MutantExtra.STAMPEDE_BELL.get());
            need(h, !p.hasEffect(MobEffects.POISON) && p.hasEffect(MobEffects.DIG_SPEED), "milk " + p.getActiveEffects());
            use.accept(MutantExtra.QUEENS_STINGER.get());
            use.accept(MutantExtra.LUCKY_PAW.get());
            need(h, p.hasEffect(MobEffects.REGENERATION) && p.hasEffect(MobEffects.LUCK), "no luck, no honey");
            p.setShiftKeyDown(false);
            h.runAtTickTime(40, () -> {
                need(h, cow.getHealth() < 1000 && dog.getHealth() == dog.getMaxHealth(), "herd: cow " + cow.getHealth() + ", dog " + dog.getHealth());
                h.getLevel().getEntitiesOfClass(AreaEffectCloud.class, p.getBoundingBox().inflate(20)).forEach(Entity::discard);
                cow.setDeltaMovement(Vec3.ZERO);
                cow.moveTo(h.absoluteVec(new Vec3(10.5, 2, 5.5)));
                cow.setHealth(1000);
                cow.invulnerableTime = 0;
                p.moveTo(h.absoluteVec(new Vec3(10.5, 2, 3)));
                need(h, !cow.hasEffect(MobEffects.POISON), "poisoned already");
                use.accept(MutantExtra.LUCKY_PAW.get());
                need(h, cow.getHealth() <= 991 && cow.getDeltaMovement().z > 2, "weak kick " + cow.getHealth() + ", " + cow.getDeltaMovement());
                use.accept(MutantExtra.QUEENS_STINGER.get());
                need(h, h.getLevel().getEntitiesOfClass(Shard.class, p.getBoundingBox().inflate(4)).size() == 3, "no stings");
                p.getMainHandItem().getItem().hurtEnemy(p.getMainHandItem(), cow, p);
                need(h, cow.hasEffect(MobEffects.POISON), "no poison");
                h.succeed();
            });
        });
        // ---- villager
        attack("villager_hammer", MutantExtra.VILLAGER, MutantVillager.HAMMER, 3, d -> {}, d -> need(d.helper, d.prey.getHealth() < 1000 - 9, "one swing at most, " + d.prey.getHealth()));
        attack("villager_emeralds", MutantExtra.VILLAGER, MutantVillager.EMERALDS, 10, d -> {}, d -> need(d.helper, d.hurt() && d.gap() > 4, "emeralds missed"));
        attack("villager_anvils", MutantExtra.VILLAGER, MutantVillager.ANVILS, 13, d -> d.mutant.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0), d -> need(d.helper, d.hurt(), "anvils missed"));
        test("villager_smash", 100, h -> {
            Duel<MutantVillager> d = duel(h, MutantExtra.VILLAGER.get(), 3.2);
            d.mutant.queueAttack(MutantVillager.SMASH);
            h.onEachTick(() -> need(h, d.mutant.attack() != MutantVillager.STUCK, "stuck in a cow"));
            h.runAtTickTime(40, () -> { need(h, d.prey.getHealth() < 1000 - 12, "weak blow " + d.prey.getHealth()); h.succeed(); });
        });
        test("villager_gets_stuck", 200, h -> {
            Duel<MutantVillager> d = duel(h, MutantExtra.VILLAGER.get(), 12);
            d.mutant.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0);
            d.mutant.getAttribute(Attributes.ARMOR).setBaseValue(0);
            d.mutant.queueAttack(MutantVillager.SMASH);
            h.runAtTickTime(45, () -> {
                need(h, d.mutant.attack() == MutantVillager.STUCK, "not stuck but " + d.mutant.attack());
                float before = d.mutant.getHealth();
                d.mutant.hurt(h.getLevel().damageSources().generic(), 10);
                need(h, Math.abs(before - d.mutant.getHealth() - 15) < 0.01, "lost " + (before - d.mutant.getHealth()));
                h.succeedWhen(() -> need(h, d.mutant.attack() != MutantVillager.STUCK, "never gets loose"));
            });
        });
        test("villager_bell", 200, h -> {
            Duel<MutantVillager> d = duel(h, MutantExtra.VILLAGER.get(), 9);
            Mob friend = sturdy(h, EntityType.VILLAGER, new Vec3(6, 2, 6));
            d.mutant.queueAttack(MutantVillager.BELL);
            h.runAtTickTime(45, () -> {
                List<IronGolem> golems = d.near(IronGolem.class);
                need(h, golems.size() == 1 && golems.get(0).getTarget() == d.prey, golems.size() + " golems");
                need(h, d.prey.hasEffect(MobEffects.GLOWING) && !friend.hasEffect(MobEffects.GLOWING), "wrong ones marked");
                golems.get(0).tickCount = 1300;
                h.succeedWhen(() -> need(h, d.near(IronGolem.class).isEmpty(), "the golem stays"));
            });
        });
        test("villager_trades", 60, h -> {
            MutantVillager m = h.spawn(MutantExtra.VILLAGER.get(), new BlockPos(10, 2, 10));
            Player p = h.makeMockPlayer();
            p.moveTo(h.absoluteVec(new Vec3(10.5, 2, 7)));
            Consumer<Integer> pay = left -> {
                m.interact(p, InteractionHand.MAIN_HAND);
                need(h, p.getMainHandItem().getCount() == left, "left with " + p.getMainHandItem() + " instead of " + left);
            };
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.EMERALD, 17));
            pay.accept(16);
            need(h, h.getLevel().getEntitiesOfClass(ItemEntity.class, m.getBoundingBox().inflate(6)).size() > 0, "nothing for it");
            pay.accept(16); // sold out
            m.setLastHurtByMob(p);
            m.setTarget(p);
            pay.accept(8);
            need(h, m.getTarget() == null, "still angry");
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.EMERALD, 7));
            m.setTarget(p);
            pay.accept(7);
            need(h, m.getTarget() == p, "too cheap");
            h.succeed();
        });
        test("villager_struck_by_lightning", 60, h -> {
            MutantVillager m = h.spawn(MutantExtra.VILLAGER.get(), new BlockPos(10, 2, 10));
            m.thunderHit(h.getLevel(), EntityType.LIGHTNING_BOLT.create(h.getLevel()));
            need(h, m.isRemoved(), "still a villager");
            h.assertEntityPresent(MutantExtra.WITCH.get(), new BlockPos(10, 2, 10), 2);
            h.succeed();
        });
        // ---- iron golem
        test("golem_swing", 60, h -> {
            Duel<MutantGolem> d = duel(h, MutantExtra.GOLEM.get(), 3.4);
            double[] top = {0};
            d.mutant.queueAttack(MutantGolem.SWING);
            h.onEachTick(() -> top[0] = Math.max(top[0], h.relativeVec(d.prey.position()).y));
            h.runAtTickTime(35, () -> { need(h, d.hurt() && top[0] > 4.5, "tossed to " + top[0]); h.succeed(); });
        });
        test("golem_fist", 160, h -> {
            Duel<MutantGolem> d = duel(h, MutantExtra.GOLEM.get(), 11);
            d.mutant.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0);
            boolean[] gone = {false};
            d.mutant.queueAttack(MutantGolem.FIST);
            h.onEachTick(() -> gone[0] |= d.mutant.isFistless());
            h.succeedWhen(() -> need(h, d.hurt() && gone[0] && !d.mutant.isFistless() && d.near(ThrownCleaver.class).isEmpty(), "hurt " + d.hurt() + ", away " + gone[0]));
        });
        test("golem_guard", 160, h -> {
            Duel<MutantGolem> d = duel(h, MutantExtra.GOLEM.get(), 4);
            d.mutant.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0);
            d.mutant.getAttribute(Attributes.ARMOR).setBaseValue(0);
            d.mutant.queueAttack(MutantGolem.GUARD);
            h.runAtTickTime(25, () -> {
                var arrow = new net.minecraft.world.entity.projectile.Arrow(h.getLevel(), d.prey);
                arrow.setPos(d.prey.position());
                need(h, d.mutant.attack() == MutantGolem.GUARD && !d.mutant.hurt(h.getLevel().damageSources().arrow(arrow, d.prey), 20), "arrow went in");
                float before = d.mutant.getHealth();
                d.mutant.hurt(h.getLevel().damageSources().mobAttack(d.prey), 20);
                need(h, Math.abs(before - d.mutant.getHealth() - 3) < 0.01 && d.mutant.attack() == MutantGolem.GUARD, "blocked all but " + (before - d.mutant.getHealth()));
                need(h, !d.hurt(), "paid back too early");
            });
            h.runAtTickTime(70, () -> { need(h, 1000 - d.prey.getHealth() > 20 && d.gap() > 6, "paid back " + (1000 - d.prey.getHealth()) + " to " + d.gap()); h.succeed(); });
        });
        for (boolean pick : new boolean[]{false, true}) test("golem_guard_broken_" + (pick ? "by_pickaxe" : "from_behind"), 160, h -> {
            Duel<MutantGolem> d = duel(h, MutantExtra.GOLEM.get(), 9);
            d.mutant.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0);
            d.mutant.getAttribute(Attributes.ARMOR).setBaseValue(0);
            Player p = h.makeMockPlayer();
            p.moveTo(h.absoluteVec(new Vec3(10.5, 2, pick ? 8 : 2)));
            if (pick) p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WOODEN_PICKAXE));
            d.mutant.queueAttack(MutantGolem.GUARD);
            h.runAtTickTime(25, () -> d.mutant.hurt(h.getLevel().damageSources().playerAttack(p), 2));
            h.runAtTickTime(50, () -> {
                need(h, d.mutant.attack() == MutantGolem.STAGGERED, "stands firm: " + d.mutant.attack());
                float before = d.mutant.getHealth();
                d.mutant.hurt(h.getLevel().damageSources().generic(), 10);
                need(h, Math.abs(before - d.mutant.getHealth() - 20) < 0.01, "lost " + (before - d.mutant.getHealth()));
                h.succeed();
            });
        });
        attack("golem_spin", MutantExtra.GOLEM, MutantGolem.SPIN, 6, d -> {}, d -> need(d.helper, d.prey.getHealth() < 1000 - 8, "one hit at most, " + d.prey.getHealth()));
        test("golem_pound", 80, h -> {
            MutantGolem m = h.spawn(MutantExtra.GOLEM.get(), new Vec3(10.5, 2, 5));
            m.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0);
            Mob far = sturdy(h, EntityType.HUSK, new Vec3(10.5, 2, 12.4)), near = sturdy(h, EntityType.HUSK, new Vec3(13, 2, 5)), flier = sturdy(h, EntityType.HUSK, new Vec3(8, 3.2, 5));
            flier.setNoGravity(true);
            m.queueAttack(MutantGolem.POUND);
            h.runAtTickTime(20, () -> need(h, near.getHealth() < 1000 && far.getHealth() == 1000, "first wave: near " + near.getHealth() + ", far " + far.getHealth()));
            h.runAtTickTime(42, () -> { need(h, far.getHealth() < 1000 && flier.getHealth() == 1000, "last wave: far " + far.getHealth() + ", air " + flier.getHealth()); h.succeed(); });
        });
        test("golem_repair", 20, h -> {
            MutantGolem m = h.spawn(MutantExtra.GOLEM.get(), new BlockPos(10, 2, 10));
            Player p = h.makeMockPlayer();
            need(h, m.cracks() == 0, "cracked from the start");
            m.setHealth(m.getMaxHealth() * 0.3F);
            need(h, m.cracks() == 2, "cracks " + m.cracks());
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_INGOT, 2));
            m.setLastHurtByMob(p);
            m.setTarget(p);
            m.interact(p, InteractionHand.MAIN_HAND);
            need(h, m.getHealth() == m.getMaxHealth() * 0.3F + 25 && m.getTarget() == null && p.getMainHandItem().getCount() == 1, "health " + m.getHealth() + ", target " + m.getTarget());
            m.setHealth(1);
            need(h, m.cracks() == 3, "cracks " + m.cracks());
            h.succeed();
        });
        test("golem_guards_the_village", 200, h -> {
            MutantGolem m = h.spawn(MutantExtra.GOLEM.get(), new BlockPos(6, 2, 6));
            Mob creeper = sturdy(h, EntityType.CREEPER, new Vec3(9, 2, 6)), husk = sturdy(h, EntityType.HUSK, new Vec3(13, 2, 13)), cow = sturdy(h, EntityType.COW, new Vec3(12, 2, 14));
            h.onEachTick(() -> need(h, m.getTarget() == null || m.getTarget() == husk, "goes for " + m.getTarget()));
            h.succeedWhen(() -> need(h, husk.getHealth() < 1000 && creeper.getHealth() == 1000 && cow.getHealth() == 1000, "husk " + husk.getHealth() + ", creeper " + creeper.getHealth() + ", cow " + cow.getHealth()));
        });
        // ---- evoker
        attack("evoker_ring", MutantExtra.EVOKER, MutantEvoker.RING, 3, d -> d.mutant.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0), d -> need(d.helper, d.hurt(), "ring missed"));
        attack("evoker_lines", MutantExtra.EVOKER, MutantEvoker.LINES, 12, d -> d.mutant.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0), d -> need(d.helper, d.hurt() && d.gap() > 9, "lines missed"));
        attack("evoker_maw", MutantExtra.EVOKER, MutantEvoker.MAW, 10, d -> {}, d -> need(d.helper, d.prey.getHealth() <= 1000 - 14 && d.prey.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "maw missed, " + d.prey.getHealth()));
        test("evoker_vexes", 100, h -> {
            Duel<MutantEvoker> d = duel(h, MutantExtra.EVOKER.get(), 9);
            d.mutant.queueAttack(MutantEvoker.VEXES);
            h.runAtTickTime(28, () -> need(h, d.near(Vex.class).size() == 3 && d.near(Vex.class).stream().allMatch(v -> v.getTarget() == d.prey && v.getMainHandItem().is(Items.IRON_SWORD)), d.near(Vex.class).size() + " vexes"));
            h.runAtTickTime(60, () -> { need(h, d.near(Vex.class).stream().allMatch(v -> v.isAlliedTo(d.mutant) || v.getTarget() != d.mutant), "vexes turn on it"); h.succeed(); });
        });
        test("evoker_lift", 120, h -> {
            Duel<MutantEvoker> d = duel(h, MutantExtra.EVOKER.get(), 9);
            double[] top = {0};
            d.mutant.queueAttack(MutantEvoker.LIFT);
            h.onEachTick(() -> top[0] = Math.max(top[0], h.relativeVec(d.prey.position()).y));
            h.runAtTickTime(80, () -> { need(h, d.prey.getHealth() < 1000 - 9 && top[0] > 5 && d.prey.onGround(), "lifted to " + top[0] + ", " + d.prey.getHealth()); h.succeed(); });
        });
        test("evoker_drops_the_lifted", 120, h -> {
            Duel<MutantEvoker> d = duel(h, MutantExtra.EVOKER.get(), 9);
            d.mutant.queueAttack(MutantEvoker.LIFT);
            h.runAtTickTime(35, () -> {
                need(h, d.mutant.attack() == MutantEvoker.LIFT && h.relativeVec(d.prey.position()).y > 4, "not lifted");
                d.mutant.hurt(h.getLevel().damageSources().generic(), 20);
            });
            h.runAtTickTime(60, () -> { need(h, d.mutant.attack() == MutantEvoker.DAZED && d.prey.onGround(), "still casting " + d.mutant.attack()); h.succeed(); });
        });
        test("evoker_rises_once", 200, h -> {
            MutantEvoker m = h.spawn(MutantExtra.EVOKER.get(), new BlockPos(10, 2, 10));
            m.hurt(h.getLevel().damageSources().generic(), 10000);
            need(h, m.isAlive() && !m.hasTotem(), "stays dead");
            h.runAtTickTime(20, () -> need(h, m.attack() == MutantEvoker.REVIVE && !m.hurt(h.getLevel().damageSources().generic(), 1000), "no revival but " + m.attack()));
            h.runAtTickTime(70, () -> {
                need(h, m.getHealth() > m.getMaxHealth() * 0.45F && m.getHealth() < m.getMaxHealth() * 0.6F, "came back with " + m.getHealth());
                var tag = new net.minecraft.nbt.CompoundTag();
                m.saveWithoutId(tag);
                MutantEvoker copy = MutantExtra.EVOKER.get().create(h.getLevel());
                copy.load(tag);
                copy.moveTo(h.absoluteVec(new Vec3(5, 2, 5)));
                copy.setUUID(java.util.UUID.randomUUID());
                h.getLevel().addFreshEntity(copy);
                h.runAtTickTime(80, () -> {
                    need(h, !copy.hasTotem() && copy.attack() != MutantEvoker.REVIVE, "rises again after loading");
                    m.hurt(h.getLevel().damageSources().generic(), 10000);
                    need(h, !m.isAlive(), "immortal");
                    h.succeed();
                });
            });
        });
        test("evoker_spares_raiders", 100, h -> {
            Duel<MutantEvoker> d = duel(h, MutantExtra.EVOKER.get(), 9);
            Mob raider = sturdy(h, EntityType.VINDICATOR, new Vec3(10.5, 2, 9));
            d.mutant.queueAttack(MutantEvoker.LINES);
            h.runAtTickTime(55, () -> { need(h, d.hurt() && raider.getHealth() == 1000, "cow " + d.prey.getHealth() + ", vindicator " + raider.getHealth()); h.succeed(); });
        });
        test("evokers_in_mansions", 40, h -> {
            for (BlockPos p : BlockPos.betweenClosed(1, 6, 1, 19, 6, 19)) h.setBlock(p, Blocks.DARK_OAK_PLANKS);
            h.runAtTickTime(10, () -> {
                int came = 0;
                for (int i = 0; i < 400; i++) {
                    Mob one = EntityType.EVOKER.create(h.getLevel());
                    one.moveTo(h.absoluteVec(new Vec3(10.5, 2, 10.5)));
                    ForgeEventFactory.onFinalizeSpawn(one, h.getLevel(), h.getLevel().getCurrentDifficultyAt(one.blockPosition()), i < 300 ? MobSpawnType.STRUCTURE : MobSpawnType.EVENT, null, null);
                    List<MutantEvoker> mutants = h.getEntities(MutantExtra.EVOKER.get(), new BlockPos(10, 2, 10), 9);
                    need(h, mutants.size() == (one.isSpawnCancelled() ? 1 : 0) && (i < 300 || mutants.isEmpty()), "one too many");
                    for (MutantEvoker m : mutants) {
                        came++;
                        need(h, m.isPersistenceRequired() && h.relativeVec(m.position()).y == 2, "stands at " + h.relativeVec(m.position()));
                        m.discard();
                    }
                }
                need(h, came > 30 && came < 140, "came " + came + " times in 300");
                h.succeed();
            });
        });
        // ---- vindicator
        attack("vindicator_chop", MutantExtra.VINDICATOR, MutantVindicator.CHOP, 3, d -> {}, d -> need(d.helper, d.prey.getHealth() < 1000 - 9, "only one cut, " + d.prey.getHealth()));
        attack("vindicator_hatchets", MutantExtra.VINDICATOR, MutantVindicator.HATCHETS, 12, d -> {}, d -> need(d.helper, d.prey.getHealth() <= 1000 - 16 && d.gap() > 4, "hatchets missed, " + d.prey.getHealth()));
        attack("vindicator_leap", MutantExtra.VINDICATOR, MutantVindicator.LEAP, 11, d -> {}, d -> need(d.helper, d.prey.getHealth() <= 1000 - 17 && d.mutant.getZ() > d.helper.absoluteVec(new Vec3(0, 0, 10)).z, "leap missed, " + d.prey.getHealth()));
        attack("vindicator_rush", MutantExtra.VINDICATOR, MutantVindicator.RUSH, 7, d -> {}, d -> need(d.helper, d.prey.getHealth() <= 1000 - 21, "rush too short, " + d.prey.getHealth()));
        test("vindicator_shot_down", 100, h -> {
            Duel<MutantVindicator> d = duel(h, MutantExtra.VINDICATOR.get(), 12);
            d.mutant.queueAttack(MutantVindicator.LEAP);
            h.runAtTickTime(17, () -> {
                need(h, !d.mutant.onGround() && d.mutant.attack() == MutantVindicator.LEAP, "still on the ground");
                var arrow = new net.minecraft.world.entity.projectile.Arrow(h.getLevel(), d.prey);
                d.mutant.hurt(h.getLevel().damageSources().arrow(arrow, d.prey), 2);
            });
            h.runAtTickTime(50, () -> {
                need(h, d.mutant.attack() == MutantVindicator.STUNNED && d.mutant.onGround() && !d.hurt(), "came down all the same");
                float before = d.mutant.getHealth();
                d.mutant.hurt(h.getLevel().damageSources().magic(), 10);
                need(h, before - d.mutant.getHealth() == 17.5F, "stunned, but lost " + (before - d.mutant.getHealth()));
                h.succeed();
            });
        });
        for (boolean axe : new boolean[]{false, true}) test("vindicator_door_" + (axe ? "chopped" : "holds"), 120, h -> {
            Duel<MutantVindicator> d = duel(h, MutantExtra.VINDICATOR.get(), 9);
            d.mutant.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0);
            d.mutant.getAttribute(Attributes.ARMOR).setBaseValue(0);
            Mob foe = sturdy(h, EntityType.HUSK, new Vec3(10.5, 2, 7)), behind = sturdy(h, EntityType.HUSK, new Vec3(10.5, 2, 2));
            if (axe) foe.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_AXE));
            float before = d.mutant.getHealth();
            d.mutant.hurt(h.getLevel().damageSources().mobAttack(foe), 20);
            need(h, before - d.mutant.getHealth() == 10, "the door stopped " + (20 - before + d.mutant.getHealth()));
            d.mutant.invulnerableTime = 0;
            d.mutant.hurt(h.getLevel().damageSources().mobAttack(behind), 20);
            need(h, before - d.mutant.getHealth() == 30, "a door on the back?");
            h.runAtTickTime(60, () -> {
                need(h, d.mutant.isDoorless() == axe && d.mutant.hasEffect(MobEffects.MOVEMENT_SPEED) == axe, "door " + d.mutant.isDoorless());
                List<net.minecraft.world.entity.monster.Vindicator> gang = d.near(net.minecraft.world.entity.monster.Vindicator.class);
                need(h, gang.size() == (axe ? 2 : 0) && gang.stream().allMatch(v -> v.getMainHandItem().is(Items.IRON_AXE) && v.getTarget() != null), "gang " + gang);
                MutantVindicator copy = MutantExtra.VINDICATOR.get().create(h.getLevel());
                copy.load(d.mutant.saveWithoutId(new net.minecraft.nbt.CompoundTag()));
                need(h, copy.isDoorless() == axe, "door not saved");
                h.succeed();
            });
        });
        test("vindicator_johnny", 160, h -> {
            MutantVindicator m = h.spawn(MutantExtra.VINDICATOR.get(), new BlockPos(5, 2, 5));
            Mob pig = sturdy(h, EntityType.PIG, new Vec3(13, 2, 13)), raider = sturdy(h, EntityType.PILLAGER, new Vec3(7, 2, 9));
            h.runAtTickTime(40, () -> { need(h, m.getTarget() == null, "attacks pigs"); m.setCustomName(net.minecraft.network.chat.Component.literal("Johnny")); });
            h.succeedWhen(() -> need(h, pig.getHealth() < 1000 && raider.getHealth() == 1000, "pig " + pig.getHealth() + ", pillager " + raider.getHealth()));
        });
        test("vindicator_disables_shields", 60, h -> {
            MutantVindicator m = h.spawn(MutantExtra.VINDICATOR.get(), new Vec3(10.5, 2, 5));
            Player p = h.makeMockPlayer();
            p.moveTo(h.absoluteVec(new Vec3(10.5, 2, 7.5)));
            p.setYRot(180);
            p.setYHeadRot(180);
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.SHIELD));
            p.startUsingItem(InteractionHand.MAIN_HAND);
            h.runAtTickTime(10, () -> {
                for (int i = 0; i < 6; i++) p.tick(); // nobody else ticks this one
                need(h, p.isBlocking(), "shield down");
                p.hurt(h.getLevel().damageSources().mobAttack(m), 5);
                need(h, p.getHealth() == p.getMaxHealth() && p.getCooldowns().isOnCooldown(Items.SHIELD), "the shield is still up, health " + p.getHealth());
                h.succeed();
            });
        });
        // ---- pillager
        attack("pillager_bolt", MutantExtra.PILLAGER, MutantPillager.BOLT, 14, d -> {}, d -> need(d.helper, d.prey.getHealth() <= 1000 - 15 && d.prey.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "bolt missed, " + d.prey.getHealth()));
        attack("pillager_barrage", MutantExtra.PILLAGER, MutantPillager.BARRAGE, 10, d -> {}, d -> need(d.helper, d.prey.getHealth() <= 1000 - 10, "barrage missed, " + d.prey.getHealth()));
        attack("pillager_rockets", MutantExtra.PILLAGER, MutantPillager.ROCKETS, 12, d -> d.mutant.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0), d -> need(d.helper, d.hurt(), "rockets missed"));
        test("pillager_butt", 60, h -> {
            Duel<MutantPillager> d = duel(h, MutantExtra.PILLAGER.get(), 2.8);
            double at = d.mutant.getZ();
            d.mutant.queueAttack(MutantPillager.BUTT);
            h.runAtTickTime(25, () -> { need(h, d.hurt() && d.mutant.getZ() < at - 1.5, "hurt " + d.hurt() + ", hopped " + (at - d.mutant.getZ())); h.succeed(); });
        });
        test("pillager_banner", 100, h -> {
            Duel<MutantPillager> d = duel(h, MutantExtra.PILLAGER.get(), 12);
            Mob friend = sturdy(h, EntityType.VINDICATOR, new Vec3(5, 2, 5));
            d.mutant.queueAttack(MutantPillager.BANNER);
            h.runAtTickTime(35, () -> {
                need(h, d.mutant.hasEffect(MobEffects.DAMAGE_BOOST) && friend.hasEffect(MobEffects.DAMAGE_BOOST) && !d.prey.hasEffect(MobEffects.DAMAGE_BOOST), "banner without effect");
                List<net.minecraft.world.entity.monster.Pillager> gang = d.near(net.minecraft.world.entity.monster.Pillager.class);
                need(h, gang.size() == 2 && gang.stream().allMatch(v -> v.isHolding(Items.CROSSBOW) && v.getTarget() == d.prey), "gang " + gang);
                gang.get(0).tickCount = 1300;
                h.succeedWhen(() -> need(h, d.near(net.minecraft.world.entity.monster.Pillager.class).size() == 1, "nobody leaves"));
            });
        });
        for (boolean harsh : new boolean[]{false, true}) test("pillager_" + (harsh ? "jams" : "reloads"), 400, h -> {
            Duel<MutantPillager> d = duel(h, MutantExtra.PILLAGER.get(), 13);
            d.mutant.getAttribute(Attributes.ARMOR).setBaseValue(0);
            d.mutant.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0);
            boolean[] poked = {false};
            int[] wound = {0};
            h.onEachTick(() -> {
                if (d.mutant.attack() != MutantPillager.RELOAD || poked[0]) return;
                if (++wound[0] < 20) return;
                poked[0] = true;
                float before = d.mutant.getHealth();
                d.mutant.hurt(h.getLevel().damageSources().magic(), harsh ? 12 : 11);
                need(h, before - d.mutant.getHealth() == (harsh ? 12 : 11), "lost " + (before - d.mutant.getHealth()));
                h.runAfterDelay(4, () -> {
                    need(h, d.mutant.attack() == (harsh ? MutantPillager.JAMMED : MutantPillager.RELOAD), "does " + d.mutant.attack());
                    if (harsh) need(h, before - d.mutant.getHealth() == 27, "it went off for " + (before - d.mutant.getHealth()));
                });
                h.runAfterDelay(80, () -> h.succeedWhen(() -> need(h, d.mutant.attack() >= 0 && d.mutant.attack() <= MutantPillager.ROCKETS, "never shoots again")));
            });
        });
        // ---- ravager
        attack("ravager_bite", MutantExtra.RAVAGER, MutantRavager.BITE, 3.5, d -> {}, d -> need(d.helper, d.hurt(), "bite missed"));
        attack("ravager_boulders", MutantExtra.RAVAGER, MutantRavager.BOULDERS, 13, d -> d.mutant.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0), d -> need(d.helper, d.hurt(), "boulders missed"));
        test("ravager_gore", 100, h -> {
            Duel<MutantRavager> d = duel(h, MutantExtra.RAVAGER.get(), 10);
            double[] top = {0};
            d.mutant.queueAttack(MutantRavager.GORE);
            h.onEachTick(() -> top[0] = Math.max(top[0], h.relativeVec(d.prey.position()).y));
            h.runAtTickTime(60, () -> { need(h, d.hurt() && top[0] > 4, "tossed to " + top[0]); h.succeed(); });
        });
        test("ravager_roar", 60, h -> {
            Duel<MutantRavager> d = duel(h, MutantExtra.RAVAGER.get(), 5);
            Mob raider = sturdy(h, EntityType.PILLAGER, new Vec3(14.5, 2, 5));
            double at = d.gap();
            var arrow = new net.minecraft.world.entity.projectile.Arrow(h.getLevel(), d.prey);
            d.mutant.queueAttack(MutantRavager.ROAR);
            h.runAtTickTime(18, () -> {
                arrow.setPos(h.absoluteVec(new Vec3(10.5, 4, 9)));
                arrow.setDeltaMovement(0, 0, -1.5);
                h.getLevel().addFreshEntity(arrow);
            });
            h.runAtTickTime(22, () -> need(h, arrow.getDeltaMovement().z > 0.5, "the arrow flies on " + arrow.getDeltaMovement()));
            h.runAtTickTime(35, () -> { need(h, d.hurt() && d.gap() > at + 2.5 && d.prey.hasEffect(MobEffects.MOVEMENT_SLOWDOWN) && raider.getHealth() == 1000, "roar moved it by " + (d.gap() - at)); h.succeed(); });
        });
        test("ravager_kick", 80, h -> {
            Duel<MutantRavager> d = duel(h, MutantExtra.RAVAGER.get(), 4);
            d.mutant.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0);
            d.mutant.moveTo(h.absoluteVec(new Vec3(10.5, 2, 13))); // room to fly
            d.prey.moveTo(h.absoluteVec(new Vec3(10.5, 2, 9.6)));
            d.mutant.queueAttack(MutantRavager.KICK);
            h.runAtTickTime(30, () -> { need(h, d.hurt() && d.gap() > 5, "kicked to " + d.gap()); h.succeed(); });
        });
        for (int id : new int[]{MutantRavager.BITE, MutantRavager.GORE}) test("ravager_shield_" + (id == MutantRavager.BITE ? "bite" : "gore"), 200, h -> {
            boolean near = id == MutantRavager.BITE;
            MutantRavager m = h.spawn(MutantExtra.RAVAGER.get(), new Vec3(10.5, 2, 4));
            Mob foe = sturdy(h, EntityType.HUSK, new Vec3(10.5, 2, near ? 7.4 : 13));
            foe.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.SHIELD));
            foe.startUsingItem(InteractionHand.MAIN_HAND);
            foe.setYRot(180);
            foe.setYHeadRot(180);
            m.setTarget(foe);
            m.queueAttack(id);
            boolean[] was = {false};
            h.onEachTick(() -> {
                if (was[0] || m.attack() != MutantRavager.STUNNED) return;
                was[0] = true;
                need(h, foe.getHealth() == 1000, "the shield did not hold");
                float before = m.getHealth();
                m.hurt(h.getLevel().damageSources().magic(), 10);
                need(h, before - m.getHealth() == 17.5F, "stunned, but lost " + (before - m.getHealth()));
            });
            h.succeedWhen(() -> need(h, was[0] && m.attack() == MutantRavager.ROAR, "stunned " + was[0] + ", now " + m.attack()));
        });
        test("ravager_rider", 60, h -> {
            int riders = 0;
            for (int i = 0; i < 40; i++) {
                MutantRavager m = MutantExtra.RAVAGER.get().create(h.getLevel());
                m.moveTo(h.absoluteVec(new Vec3(10.5, 2, 10.5)));
                ForgeEventFactory.onFinalizeSpawn(m, h.getLevel(), h.getLevel().getCurrentDifficultyAt(m.blockPosition()), MobSpawnType.PATROL, null, null);
                h.getLevel().addFreshEntityWithPassengers(m);
                if (m.getFirstPassenger() instanceof net.minecraft.world.entity.monster.Pillager rider) {
                    riders++;
                    need(h, rider.isHolding(Items.CROSSBOW), "unarmed");
                    m.positionRider(rider);
                    need(h, rider.getY() > m.getY() + 2 && m.getControllingPassenger() == null, "sits at " + (rider.getY() - m.getY()));
                    rider.discard();
                }
                m.discard();
            }
            need(h, riders > 8 && riders < 32, riders + " riders of 40");
            h.succeed();
        });
        // ---- raiders
        for (EntityType<? extends MutantMob> kin : List.of(MutantExtra.EVOKER.get(), MutantExtra.VINDICATOR.get(), MutantExtra.PILLAGER.get(), MutantExtra.RAVAGER.get())) test(kin.toShortString() + "_among_raiders", 200, h -> {
            MutantMob m = h.spawn(kin, new BlockPos(10, 2, 10));
            List<Mob> others = new java.util.ArrayList<>();
            List<EntityType<? extends Mob>> kinds = List.of(EntityType.VINDICATOR, EntityType.PILLAGER, EntityType.EVOKER, EntityType.RAVAGER, EntityType.WITCH, MutantExtra.VINDICATOR.get(), MutantExtra.PILLAGER.get(), MutantExtra.RAVAGER.get());
            for (int i = 0; i < kinds.size(); i++) others.add(h.spawn(kinds.get(i), new BlockPos(3 + i % 4 * 4, 2, i < 4 ? 4 : 16)));
            for (Mob e : others) {
                need(h, m.isAlliedTo(e) && !m.canStrike(e), "strikes " + e);
                need(h, !(e instanceof net.minecraft.world.entity.monster.AbstractIllager) || e.isAlliedTo(m), e + " is no friend");
            }
            others.get(0).hurt(h.getLevel().damageSources().mobAttack(m), 1); // an accident
            h.runAtTickTime(150, () -> {
                for (Mob e : others) need(h, e.getTarget() != m && m.getTarget() != e, e + " fights");
                h.succeed();
            });
        });
        test("vindicators_in_mansions", 40, h -> {
            for (BlockPos p : BlockPos.betweenClosed(1, 6, 1, 19, 6, 19)) h.setBlock(p, Blocks.DARK_OAK_PLANKS);
            h.runAtTickTime(10, () -> { int came = swaps(h, EntityType.VINDICATOR, MutantExtra.VINDICATOR.get(), MobSpawnType.STRUCTURE, 1000, true); need(h, came > 50 && came < 160, "came " + came + " times in 1000"); need(h, swaps(h, EntityType.VINDICATOR, MutantExtra.VINDICATOR.get(), MobSpawnType.EVENT, 200, true) == 0, "breaks raids"); h.succeed(); });
        });
        test("pillagers_in_patrols", 60, h -> {
            for (BlockPos p : BlockPos.betweenClosed(1, 1, 1, 19, 1, 19)) h.setBlock(p, Blocks.GRASS_BLOCK);
            h.runAtTickTime(10, () -> {
                int natural = swaps(h, EntityType.PILLAGER, MutantExtra.PILLAGER.get(), MobSpawnType.NATURAL, 1000, true), patrol = swaps(h, EntityType.PILLAGER, MutantExtra.PILLAGER.get(), MobSpawnType.PATROL, 1000, true), big = swaps(h, EntityType.PILLAGER, MutantExtra.RAVAGER.get(), MobSpawnType.PATROL, 1000, true);
                need(h, natural > 15 && natural < 80 && patrol > 8 && patrol < 60 && big > 2 && big < 40, "came " + natural + ", " + patrol + " and " + big + " times in 1000");
                need(h, swaps(h, EntityType.PILLAGER, MutantExtra.PILLAGER.get(), MobSpawnType.EVENT, 200, true) == 0, "breaks raids");
                h.succeed();
            });
        });
        test("ravagers_in_raids", 60, h -> {
            for (BlockPos p : BlockPos.betweenClosed(1, 1, 1, 19, 1, 19)) h.setBlock(p, Blocks.GRASS_BLOCK);
            h.runAtTickTime(10, () -> {
                need(h, swaps(h, EntityType.RAVAGER, MutantExtra.RAVAGER.get(), MobSpawnType.EVENT, 200, false) == 0, "without a raid");
                net.minecraft.world.entity.raid.Raid raid = new net.minecraft.world.entity.raid.Raid(1, h.getLevel(), h.absolutePos(new BlockPos(10, 2, 10)));
                int came = 0;
                for (int i = 0; i < 200; i++) {
                    var ravager = EntityType.RAVAGER.create(h.getLevel());
                    raid.joinRaid(3, ravager, h.absolutePos(new BlockPos(10, 2, 10)), false);
                    need(h, !ravager.isSpawnCancelled() && ravager.isAddedToWorld(), "the raid lost one");
                    List<MutantRavager> mutants = h.getEntities(MutantExtra.RAVAGER.get(), new BlockPos(10, 2, 10), 14);
                    came += mutants.size();
                    mutants.forEach(m -> { m.getPassengers().forEach(Entity::discard); m.discard(); });
                    raid.removeFromRaid(ravager, true);
                    ravager.discard();
                }
                need(h, came > 15 && came < 75, "came " + came + " times in 200");
                h.succeed();
            });
        });
        test("axe_crossbow_and_horn_work", 160, h -> {
            Player p = h.makeMockPlayer();
            p.moveTo(h.absoluteVec(new Vec3(10.5, 2, 3)));
            p.setYRot(0);
            p.setXRot(0);
            Mob cow = sturdy(h, EntityType.COW, new Vec3(10.5, 2, 9));
            Wolf dog = h.spawn(EntityType.WOLF, new BlockPos(10, 2, 7));
            dog.setNoAi(true);
            dog.tame(p);
            Consumer<Item> use = item -> {
                p.getCooldowns().removeCooldown(item);
                p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
                item.use(h.getLevel(), p, InteractionHand.MAIN_HAND);
                need(h, p.getMainHandItem().getDamageValue() == 1 && p.getCooldowns().isOnCooldown(item), item + " is free to spam");
            };
            Runnable reset = () -> {
                h.getLevel().getEntitiesOfClass(Shard.class, p.getBoundingBox().inflate(30)).forEach(Entity::discard);
                need(h, cow.getHealth() < 1000 && dog.getHealth() == dog.getMaxHealth(), p.getMainHandItem() + ": cow " + cow.getHealth() + ", dog " + dog.getHealth());
                cow.setDeltaMovement(Vec3.ZERO);
                cow.moveTo(h.absoluteVec(new Vec3(10.5, 2, 9)));
                cow.setHealth(1000);
                cow.invulnerableTime = 0;
            };
            Function<Integer, Boolean> flying = n -> h.getLevel().getEntitiesOfClass(Shard.class, p.getBoundingBox().inflate(4)).size() == n;
            use.accept(MutantExtra.EXECUTIONERS_AXE.get());
            need(h, flying.apply(3), "no hatchets");
            need(h, p.getMainHandItem().canDisableShield(new ItemStack(Items.SHIELD), cow, p), "shields hold");
            h.runAtTickTime(20, () -> {
                reset.run();
                p.getMainHandItem().getItem().hurtEnemy(p.getMainHandItem(), cow, p);
                need(h, cow.getHealth() == 1000, "executes the healthy");
                cow.setHealth(300);
                p.getMainHandItem().getItem().hurtEnemy(p.getMainHandItem(), cow, p);
                need(h, cow.getHealth() == 292, "spares the wounded");
                use.accept(MutantExtra.SIEGE_CROSSBOW.get());
                need(h, flying.apply(1), "no bolt");
            });
            h.runAtTickTime(35, () -> {
                need(h, cow.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "not pinned");
                reset.run();
                use.accept(MutantExtra.RAVAGER_HORN.get());
                need(h, flying.apply(1), "no boulder");
            });
            h.runAtTickTime(60, () -> {
                reset.run();
                p.setShiftKeyDown(true);
                use.accept(MutantExtra.RAVAGER_HORN.get());
                need(h, cow.getHealth() < 1000 && cow.getDeltaMovement().y > 0.5 && p.getDeltaMovement().z > 1, "no charge");
                p.setDeltaMovement(Vec3.ZERO);
            });
            h.runAtTickTime(90, () -> {
                reset.run();
                use.accept(MutantExtra.SIEGE_CROSSBOW.get());
                need(h, flying.apply(3), "no rockets");
                use.accept(MutantExtra.EXECUTIONERS_AXE.get());
                need(h, p.hasEffect(MobEffects.DAMAGE_BOOST) && p.hasEffect(MobEffects.MOVEMENT_SPEED), "too calm");
                h.succeed();
            });
        });
        // ---- zombified piglin
        attack("zombified_piglin_cut", MutantExtra.ZOMBIFIED_PIGLIN, MutantZombifiedPiglin.CUT, 3, d -> {}, d -> need(d.helper, d.hurt(), "cut missed"));
        attack("zombified_piglin_grasp", MutantExtra.ZOMBIFIED_PIGLIN, MutantZombifiedPiglin.GRASP, 8, d -> rooted(d.mutant), d -> need(d.helper, d.prey.getHealth() < 1000 - 14, "pulled and cut for " + (1000 - d.prey.getHealth()) + ", now " + d.gap() + " away"));
        test("zombified_piglin_whirl", 140, h -> {
            Duel<MutantZombifiedPiglin> d = duel(h, MutantExtra.ZOMBIFIED_PIGLIN.get(), 6);
            d.mutant.queueAttack(MutantZombifiedPiglin.WHIRL);
            h.runAtTickTime(60, () -> {
                need(h, d.prey.getHealth() < 1000 - 10 && d.mutant.attack() == MutantZombifiedPiglin.DIZZY, "whirl hurt " + d.prey.getHealth() + ", then " + d.mutant.attack());
                need(h, poke(d.mutant) == 17.5F, "not that dizzy");
                h.succeed();
            });
        });
        test("zombified_piglin_horde", 100, h -> {
            Duel<MutantZombifiedPiglin> d = duel(h, MutantExtra.ZOMBIFIED_PIGLIN.get(), 9);
            d.mutant.queueAttack(MutantZombifiedPiglin.HORDE);
            h.runAtTickTime(30, () -> {
                List<net.minecraft.world.entity.monster.ZombifiedPiglin> horde = d.near(net.minecraft.world.entity.monster.ZombifiedPiglin.class);
                need(h, horde.size() == 3 && horde.stream().allMatch(z -> z.getTarget() == d.prey && z.isHolding(Items.GOLDEN_SWORD)), "horde " + horde);
                horde.get(0).tickCount = 1300;
                h.succeedWhen(() -> need(h, d.near(net.minecraft.world.entity.monster.ZombifiedPiglin.class).size() == 2, "nobody leaves"));
            });
        });
        // ---- piglin brute
        attack("piglin_brute_swing", MutantExtra.PIGLIN_BRUTE, MutantPiglinBrute.SWING, 4, d -> {}, d -> need(d.helper, d.hurt(), "swing missed"));
        attack("piglin_brute_slam", MutantExtra.PIGLIN_BRUTE, MutantPiglinBrute.SLAM, 7, d -> rooted(d.mutant), d -> need(d.helper, d.hurt() && d.gap() > 5, "spikes missed"));
        attack("piglin_brute_ram", MutantExtra.PIGLIN_BRUTE, MutantPiglinBrute.RAM, 9, d -> {}, d -> need(d.helper, d.hurt(), "ram missed"));
        test("piglin_brute_hurl", 160, h -> {
            Duel<MutantPiglinBrute> d = duel(h, MutantExtra.PIGLIN_BRUTE.get(), 11);
            rooted(d.mutant);
            boolean[] gone = {false};
            d.mutant.queueAttack(MutantPiglinBrute.HURL);
            h.onEachTick(() -> gone[0] |= d.mutant.isThrown());
            h.succeedWhen(() -> need(h, d.hurt() && gone[0] && !d.mutant.isThrown() && d.near(ThrownCleaver.class).isEmpty(), "hurt " + d.hurt() + ", away " + gone[0]));
        });
        test("piglin_brute_parried", 100, h -> {
            MutantPiglinBrute m = h.spawn(MutantExtra.PIGLIN_BRUTE.get(), new Vec3(10.5, 2, 4));
            Mob foe = shieldBearer(h, new Vec3(10.5, 2, 13));
            rooted(m);
            m.setTarget(foe);
            m.queueAttack(MutantPiglinBrute.HURL);
            h.succeedWhen(() -> {
                need(h, m.attack() == MutantPiglinBrute.STUNNED, "nothing comes back");
                need(h, foe.getHealth() == 1000, "the shield did not hold");
                need(h, poke(m) == 17.5F, "not stunned");
            });
        });
        test("piglin_brute_sheds", 100, h -> {
            Duel<MutantPiglinBrute> d = duel(h, MutantExtra.PIGLIN_BRUTE.get(), 9);
            need(h, d.mutant.getArmorValue() == 14, "armor " + d.mutant.getArmorValue());
            d.mutant.hurt(h.getLevel().damageSources().magic(), 120);
            h.runAtTickTime(30, () -> {
                need(h, d.mutant.isBare() && d.mutant.getArmorValue() == 4 && d.mutant.hasEffect(MobEffects.MOVEMENT_SPEED), "armor " + d.mutant.getArmorValue());
                MutantPiglinBrute copy = MutantExtra.PIGLIN_BRUTE.get().create(h.getLevel());
                copy.load(d.mutant.saveWithoutId(new net.minecraft.nbt.CompoundTag()));
                need(h, copy.isBare() && copy.getArmorValue() == 4, "not saved");
                h.succeed();
            });
        });
        test("piglin_brutes_in_bastions", 40, h -> {
            for (BlockPos p : BlockPos.betweenClosed(1, 7, 1, 19, 7, 19)) h.setBlock(p, Blocks.BLACKSTONE);
            h.runAtTickTime(10, () -> { int came = swaps(h, EntityType.PIGLIN_BRUTE, MutantExtra.PIGLIN_BRUTE.get(), MobSpawnType.STRUCTURE, 300, true); need(h, came > 45 && came < 110, "came " + came + " times in 300"); h.succeed(); });
        });
        // ---- zoglin
        attack("zoglin_rot", MutantExtra.ZOGLIN, MutantZoglin.ROT, 5, d -> rooted(d.mutant), d -> need(d.helper, d.hurt() && d.prey.hasEffect(MobEffects.WITHER), "breath missed"));
        attack("zoglin_thrash", MutantExtra.ZOGLIN, MutantZoglin.THRASH, 3, d -> {}, d -> need(d.helper, d.prey.getHealth() < 1000 - 11, "thrashed for " + (1000 - d.prey.getHealth())));
        test("zoglin_gore_ignores_shields", 60, h -> {
            MutantZoglin m = h.spawn(MutantExtra.ZOGLIN.get(), new Vec3(10.5, 2, 4));
            Mob foe = shieldBearer(h, new Vec3(10.5, 2, 7.2));
            double[] top = {0};
            m.setTarget(foe);
            m.queueAttack(MutantZoglin.GORE);
            h.onEachTick(() -> top[0] = Math.max(top[0], h.relativeVec(foe.position()).y));
            h.runAtTickTime(30, () -> { need(h, foe.getHealth() == 1000 && top[0] > 4, "health " + foe.getHealth() + ", tossed to " + top[0]); h.succeed(); });
        });
        test("zoglin_rampage", 160, h -> {
            Duel<MutantZoglin> d = duel(h, MutantExtra.ZOGLIN.get(), 9);
            d.mutant.queueAttack(MutantZoglin.RAMPAGE);
            h.succeedWhen(() -> need(h, d.hurt() && d.mutant.attack() == MutantZoglin.STUNNED && poke(d.mutant) == 17.5F, "hurt " + d.hurt() + ", attack " + d.mutant.attack())); // there are walls all around
        });
        test("zoglin_hunts_everything", 300, h -> {
            MutantZoglin m = h.spawn(MutantExtra.ZOGLIN.get(), new Vec3(10.5, 2, 10.5));
            m.setHealth(100);
            Mob creeper = h.spawn(EntityType.CREEPER, new BlockPos(14, 2, 14)), pig = h.spawn(EntityType.PIG, new BlockPos(6, 2, 6)), husk = h.spawn(EntityType.HUSK, new BlockPos(6, 2, 15));
            creeper.setNoAi(true);
            husk.setNoAi(true);
            h.succeedWhen(() -> need(h, !pig.isAlive() && !husk.isAlive() && creeper.isAlive() && m.getHealth() > 100, "pig " + pig.getHealth() + ", husk " + husk.getHealth() + ", creeper " + creeper.getHealth() + ", zoglin " + m.getHealth()));
        });
        // ---- strider
        attack("strider_stomp", MutantExtra.STRIDER, MutantStrider.STOMP, 3, d -> {}, d -> need(d.helper, d.hurt(), "stomp missed"));
        attack("strider_spit", MutantExtra.STRIDER, MutantStrider.SPIT, 12, d -> rooted(d.mutant), d -> need(d.helper, d.hurt() && d.prey.isOnFire(), "globs missed"));
        attack("strider_stride", MutantExtra.STRIDER, MutantStrider.STRIDE, 9, d -> {}, d -> need(d.helper, d.hurt(), "went past"));
        test("strider_sweep", 60, h -> {
            Duel<MutantStrider> d = duel(h, MutantExtra.STRIDER.get(), 3);
            d.mutant.queueAttack(MutantStrider.SWEEP);
            h.runAtTickTime(25, () -> { need(h, d.hurt() && d.gap() > 4.5, "swept to " + d.gap()); h.succeed(); });
        });
        test("strider_hates_water", 200, h -> {
            for (BlockPos p : BlockPos.betweenClosed(8, 1, 8, 12, 1, 12)) h.setBlock(p, Blocks.WATER);
            MutantStrider m = h.spawn(MutantExtra.STRIDER.get(), new Vec3(10.5, 1.2, 10.5));
            h.succeedWhen(() -> need(h, m.attack() == MutantStrider.SHIVER && !m.isHot() && m.getHealth() < m.getMaxHealth() && poke(m) == 17.5F, "attack " + m.attack() + ", hot " + m.isHot()));
        });
        test("strider_walks_on_lava", 400, h -> {
            for (BlockPos p : BlockPos.betweenClosed(1, 1, 5, 19, 1, 14)) h.setBlock(p, Blocks.LAVA);
            MutantStrider m = h.spawn(MutantExtra.STRIDER.get(), new Vec3(10.5, 2, 3));
            Vec3 there = h.absoluteVec(new Vec3(10.5, 2, 17));
            double[] low = {9};
            h.onEachTick(() -> {
                low[0] = Math.min(low[0], h.relativeVec(m.position()).y);
                if (m.getNavigation().isDone()) m.getNavigation().moveTo(there.x, there.y, there.z, 1);
            });
            h.succeedWhen(() -> need(h, h.relativeVec(m.position()).z > 15 && low[0] > 1.3 && m.isHot() && m.getHealth() == m.getMaxHealth(), "at " + h.relativeVec(m.position()) + ", lowest " + low[0]));
        });
        test("walled_in_mutants_get_out", 60, h -> {
            for (BlockPos p : BlockPos.betweenClosed(6, 4, 6, 12, 6, 12)) h.setBlock(p, Blocks.STONE);
            MutantPiglinBrute m = h.spawn(MutantExtra.PIGLIN_BRUTE.get(), new Vec3(10.5, 2, 10.5));
            m.setNoAi(false);
            h.runAtTickTime(45, () -> { need(h, !m.isInWall() && m.getHealth() > 214, "health " + m.getHealth() + " at " + h.relativeVec(m.position())); h.succeed(); });
        });
        // ---- their trophies
        relic("cursed_falchion", MutantExtra.CURSED_FALCHION, false, 9, 12, w -> need(w.helper, w.lost() == 4 && w.prey.distanceTo(w.player) < 7, "pulled to " + w.prey.distanceTo(w.player)));
        relic("cursed_falchion", MutantExtra.CURSED_FALCHION, true, 3, 4, w -> need(w.helper, w.lost() == 10, "lost " + w.lost()));
        relic("bastion_flail", MutantExtra.BASTION_FLAIL, false, 8, 30, w -> need(w.helper, w.lost() >= 12 && w.helper.getLevel().getEntitiesOfClass(ThrownCleaver.class, w.player.getBoundingBox().inflate(30)).isEmpty(), "lost " + w.lost()));
        relic("bastion_flail", MutantExtra.BASTION_FLAIL, true, 4, 25, w -> need(w.helper, w.lost() >= 9, "lost " + w.lost()));
        relic("rotten_tusk", MutantExtra.ROTTEN_TUSK, false, 3, 3, w -> need(w.helper, w.lost() == 9 && w.helper.relativeVec(w.prey.position()).y > 2.8, "lost " + w.lost() + " at " + w.helper.relativeVec(w.prey.position())));
        relic("rotten_tusk", MutantExtra.ROTTEN_TUSK, true, 6, 3, w -> need(w.helper, w.lost() == 4 && w.prey.hasEffect(MobEffects.WITHER), "lost " + w.lost()));
        relic("lava_stilt", MutantExtra.LAVA_STILT, false, 6, 3, w -> need(w.helper, w.lost() >= 7 && w.prey.isOnFire() && w.player.getDeltaMovement().z > 1, "lost " + w.lost()));
        relic("lava_stilt", MutantExtra.LAVA_STILT, true, 6, 3, w -> need(w.helper, w.player.hasEffect(MobEffects.FIRE_RESISTANCE) && w.player.hasEffect(MobEffects.MOVEMENT_SPEED), "no effect"));
        // ---- polar bear
        attack("polar_bear_maul", MutantExtra.POLAR_BEAR, MutantPolarBear.MAUL, 3, d -> {}, d -> need(d.helper, d.hurt(), "maul missed"));
        attack("polar_bear_roar", MutantExtra.POLAR_BEAR, MutantPolarBear.ROAR, 6, d -> rooted(d.mutant), d -> need(d.helper, d.hurt() && d.prey.isFullyFrozen(), "not frozen"));
        attack("polar_bear_boulder", MutantExtra.POLAR_BEAR, MutantPolarBear.BOULDER, 12, d -> rooted(d.mutant), d -> need(d.helper, d.hurt() && d.prey.getTicksFrozen() > 100, "boulders missed"));
        test("polar_bear_slide", 100, h -> {
            Duel<MutantPolarBear> d = duel(h, MutantExtra.POLAR_BEAR.get(), 7);
            d.mutant.queueAttack(MutantPolarBear.SLIDE);
            h.succeedWhen(() -> need(h, d.hurt() && d.mutant.attack() == MutantPolarBear.STUNNED && poke(d.mutant) == 17.5F, "hurt " + d.hurt() + ", attack " + d.mutant.attack())); // into the wall
        });
        test("polar_bear_thaws", 40, h -> {
            MutantPolarBear m = h.spawn(MutantExtra.POLAR_BEAR.get(), new BlockPos(10, 2, 10));
            need(h, m.isIcy(), "no ice");
            float before = m.getHealth();
            m.hurt(m.damageSources().mobAttack(m), 10);
            need(h, before - m.getHealth() < 7, "the ice holds nothing off: " + (before - m.getHealth()));
            m.invulnerableTime = 0;
            m.hurt(m.damageSources().onFire(), 1);
            h.runAtTickTime(5, () -> { need(h, !m.isIcy(), "still icy"); h.succeed(); });
        });
        // ---- goat
        attack("goat_butt", MutantExtra.GOAT, MutantGoat.BUTT, 3, d -> {}, d -> need(d.helper, d.hurt() && d.gap() > 4, "butt missed"));
        attack("goat_leap", MutantExtra.GOAT, MutantGoat.LEAP, 9, d -> {}, d -> need(d.helper, d.hurt(), "landed elsewhere"));
        attack("goat_scream", MutantExtra.GOAT, MutantGoat.SCREAM, 7, d -> rooted(d.mutant), d -> need(d.helper, d.hurt() && d.prey.hasEffect(MobEffects.MOVEMENT_SLOWDOWN) && d.gap() > 8.5, "pushed to " + d.gap()));
        test("goat_loses_its_horns", 260, h -> {
            Duel<MutantGoat> d = duel(h, MutantExtra.GOAT.get(), 7);
            d.mutant.queueAttack(MutantGoat.RAM);
            boolean[] twice = {false};
            h.succeedWhen(() -> {
                need(h, d.hurt() && d.mutant.attack() == MutantGoat.STUNNED && d.mutant.horns() < 2, "horns " + d.mutant.horns());
                if (!twice[0]) {
                    twice[0] = true;
                    h.assertItemEntityPresent(Items.GOAT_HORN, new BlockPos(10, 2, 10), 14);
                    MutantGoat copy = MutantExtra.GOAT.get().create(h.getLevel());
                    copy.load(d.mutant.saveWithoutId(new net.minecraft.nbt.CompoundTag()));
                    need(h, copy.horns() == 1, "not saved");
                    d.mutant.queueAttack(MutantGoat.RAM);
                }
                need(h, d.mutant.horns() == 0, "one left");
            });
        });
        // ---- panda
        attack("panda_staff", MutantExtra.PANDA, MutantPanda.STAFF, 3.5, d -> rooted(d.mutant), d -> need(d.helper, d.prey.getHealth() < 1000 - 11, "hit for " + (1000 - d.prey.getHealth())));
        attack("panda_throw", MutantExtra.PANDA, MutantPanda.THROW, 11, d -> rooted(d.mutant), d -> need(d.helper, d.hurt() && d.prey.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "javelins missed"));
        attack("panda_sneeze", MutantExtra.PANDA, MutantPanda.SNEEZE, 5, d -> {}, d -> need(d.helper, d.hurt() && d.gap() > 7, "blown to " + d.gap()));
        test("panda_roll", 160, h -> {
            Duel<MutantPanda> d = duel(h, MutantExtra.PANDA.get(), 8);
            d.mutant.queueAttack(MutantPanda.ROLL);
            h.succeedWhen(() -> need(h, d.hurt() && d.mutant.attack() == MutantPanda.DIZZY && poke(d.mutant) == 17.5F, "hurt " + d.hurt() + ", attack " + d.mutant.attack()));
        });
        test("panda_goes_for_bamboo", 200, h -> {
            Duel<MutantPanda> d = duel(h, MutantExtra.PANDA.get(), 6);
            d.mutant.setHealth(120);
            h.spawnItem(Items.BAMBOO, new BlockPos(12, 2, 6));
            boolean[] fed = {false};
            h.succeedWhen(() -> {
                if (d.mutant.attack() == MutantPanda.EAT && d.mutant.getHealth() > 128) fed[0] = true;
                need(h, fed[0], "not eating");
                if (d.mutant.attack() == MutantPanda.EAT) poke(d.mutant);
                need(h, d.mutant.attack() == MutantPanda.DIZZY && h.getEntities(EntityType.ITEM, new BlockPos(12, 2, 6), 4).isEmpty(), "eats on");
            });
        });
        // ---- fox
        attack("fox_bite", MutantExtra.FOX, MutantFox.BITE, 2.3, d -> {}, d -> need(d.helper, d.prey.getHealth() < 1000 - 8, "one bite at most"));
        attack("fox_pounce", MutantExtra.FOX, MutantFox.POUNCE, 9, d -> {}, d -> need(d.helper, d.hurt(), "missed"));
        attack("fox_foxfire", MutantExtra.FOX, MutantFox.FOXFIRE, 12, d -> rooted(d.mutant), d -> need(d.helper, d.hurt() && d.prey.isOnFire(), "wisps missed"));
        test("fox_gets_stuck", 120, h -> {
            Duel<MutantFox> d = duel(h, MutantExtra.FOX.get(), 9);
            d.mutant.queueAttack(MutantFox.POUNCE);
            h.runAtTickTime(16, () -> d.prey.teleportTo(d.prey.getX() + 5, d.prey.getY(), d.prey.getZ()));
            h.succeedWhen(() -> need(h, d.mutant.attack() == MutantFox.STUCK && poke(d.mutant) == 17.5F && !d.hurt(), "attack " + d.mutant.attack()));
        });
        test("fox_steals", 140, h -> {
            MutantFox m = h.spawn(MutantExtra.FOX.get(), new Vec3(10.5, 2, 5));
            Mob foe = sturdy(h, EntityType.HUSK, new Vec3(10.5, 2, 12));
            foe.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.DIAMOND_SWORD));
            m.setTarget(foe);
            m.queueAttack(MutantFox.STEAL);
            h.succeedWhen(() -> {
                need(h, foe.getMainHandItem().isEmpty(), "still armed");
                if (m.isHolding(Items.DIAMOND_SWORD)) m.hurt(m.damageSources().magic(), 8);
                need(h, m.getMainHandItem().isEmpty() && h.getLevel().getEntitiesOfClass(ItemEntity.class, m.getBoundingBox().inflate(6), i -> i.getItem().is(Items.DIAMOND_SWORD)).size() == 1, "does not let go");
            });
        });
        test("fox_vanishes", 80, h -> {
            Duel<MutantFox> d = duel(h, MutantExtra.FOX.get(), 11);
            d.mutant.queueAttack(MutantFox.VANISH);
            h.runAtTickTime(16, () -> { need(h, d.mutant.isInvisible() && d.gap() < 6, "at " + d.gap()); h.succeed(); });
        });
        // ---- their trophies
        relic("glacier_paw", MutantExtra.GLACIER_PAW, false, 6, 20, w -> need(w.helper, w.lost() >= 8, "lost " + w.lost()));
        relic("glacier_paw", MutantExtra.GLACIER_PAW, true, 5, 3, w -> need(w.helper, w.lost() == 5 && w.prey.isFullyFrozen(), "lost " + w.lost()));
        relic("echo_horn", MutantExtra.ECHO_HORN, false, 6, 10, w -> need(w.helper, w.lost() == 6 && w.prey.distanceTo(w.player) > 9, "blown to " + w.prey.distanceTo(w.player)));
        relic("bamboo_staff", MutantExtra.BAMBOO_STAFF, false, 8, 12, w -> need(w.helper, w.lost() == 7 && w.prey.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "lost " + w.lost()));
        relic("foxfire_tail", MutantExtra.FOXFIRE_TAIL, false, 10, 45, w -> need(w.helper, w.lost() >= 5 && w.prey.isOnFire(), "lost " + w.lost()));
        test("quiet_trophies_work", 40, h -> {
            Player p = h.makeMockPlayer();
            p.moveTo(h.absoluteVec(new Vec3(10.5, 2, 10.5)));
            p.setOnGround(true);
            p.setShiftKeyDown(true);
            Mob husk = h.spawn(EntityType.HUSK, new BlockPos(15, 2, 15));
            husk.setTarget(p);
            Consumer<Item> use = i -> { p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(i)); i.use(h.getLevel(), p, InteractionHand.MAIN_HAND); };
            use.accept(MutantExtra.ECHO_HORN.get());
            need(h, p.getDeltaMovement().y > 1.4 && p.hasEffect(MobEffects.SLOW_FALLING), "no leap");
            p.setHealth(4);
            p.getFoodData().setFoodLevel(5);
            use.accept(MutantExtra.BAMBOO_STAFF.get());
            need(h, p.getHealth() == 12 && p.getFoodData().getFoodLevel() == 11, "health " + p.getHealth());
            use.accept(MutantExtra.FOXFIRE_TAIL.get());
            need(h, p.hasEffect(MobEffects.INVISIBILITY) && husk.getTarget() == null, "still seen");
            h.succeed();
        });
        // ---- squid
        attack("squid_slap", MutantExtra.SQUID, MutantSquid.SLAP, 3.5, d -> flood(d.helper), d -> need(d.helper, d.hurt(), "arms missed"));
        attack("squid_ink", MutantExtra.SQUID, MutantSquid.INK, 5, d -> flood(d.helper), d -> need(d.helper, d.prey.hasEffect(MobEffects.BLINDNESS) && d.gap() > 5.5, "gap " + d.gap()));
        attack("squid_bombs", MutantExtra.SQUID, MutantSquid.BOMBS, 11, d -> rooted(d.mutant), d -> need(d.helper, d.hurt() && d.prey.hasEffect(MobEffects.BLINDNESS), "bombs missed"));
        attack("squid_bombs_in_water", MutantExtra.SQUID, MutantSquid.BOMBS, 9, d -> { flood(d.helper); rooted(d.mutant); }, d -> need(d.helper, d.hurt(), "bombs missed"));
        attack("squid_jet", MutantExtra.SQUID, MutantSquid.JET, 10, d -> flood(d.helper), d -> need(d.helper, d.hurt(), "jet missed"));
        test("squid_holds_on", 160, h -> {
            flood(h);
            Duel<MutantSquid> d = duel(h, MutantExtra.SQUID.get(), 8);
            d.mutant.queueAttack(MutantSquid.GRAB);
            h.runAtTickTime(40, () -> need(h, d.prey.getVehicle() == d.mutant && d.hurt(), "not held"));
            h.runAtTickTime(110, () -> { need(h, d.prey.getVehicle() == null && d.mutant.attack() != MutantSquid.STUNNED && d.prey.getHealth() < 980, "still held, health " + d.prey.getHealth()); h.succeed(); });
        });
        test("squid_lets_go_when_cut", 80, h -> {
            flood(h);
            Duel<MutantSquid> d = duel(h, MutantExtra.SQUID.get(), 6);
            d.mutant.queueAttack(MutantSquid.GRAB);
            h.runAtTickTime(30, () -> { need(h, d.prey.getVehicle() == d.mutant, "not held"); d.mutant.hurt(h.getLevel().damageSources().magic(), 16); });
            h.runAtTickTime(36, () -> { need(h, d.prey.getVehicle() == null && d.mutant.attack() == MutantSquid.STUNNED && poke(d.mutant) == 17.5F, "attack " + d.mutant.attack()); h.succeed(); });
        });
        // ---- glow squid
        attack("glow_squid_tendrils", MutantExtra.GLOW_SQUID, MutantGlowSquid.TENDRILS, 3, d -> flood(d.helper), d -> need(d.helper, d.hurt() && d.prey.hasEffect(MobEffects.POISON), "missed"));
        attack("glow_squid_flash", MutantExtra.GLOW_SQUID, MutantGlowSquid.FLASH, 9, d -> flood(d.helper), d -> need(d.helper, d.hurt() && d.prey.hasEffect(MobEffects.BLINDNESS) && d.prey.hasEffect(MobEffects.GLOWING), "no flash"));
        attack("glow_squid_lure", MutantExtra.GLOW_SQUID, MutantGlowSquid.LURE, 12, d -> { flood(d.helper); rooted(d.mutant); }, d -> need(d.helper, d.gap() < 3 && d.prey.hasEffect(MobEffects.CONFUSION), "still " + d.gap() + " away"));
        attack("glow_squid_orbs", MutantExtra.GLOW_SQUID, MutantGlowSquid.ORBS, 11, d -> { flood(d.helper); rooted(d.mutant); }, d -> need(d.helper, d.prey.getHealth() < 1000 - 7, "orbs missed, health " + d.prey.getHealth()));
        test("glow_squid_flash_spares_those_looking_away", 70, h -> {
            MutantGlowSquid m = h.spawn(MutantExtra.GLOW_SQUID.get(), new Vec3(10.5, 2, 5));
            rooted(m);
            var p = new net.minecraftforge.common.util.FakePlayer(h.getLevel(), new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "watcher"));
            p.moveTo(h.absoluteVec(new Vec3(10.5, 2, 11)));
            Runnable flash = () -> { m.setTarget(p); m.queueAttack(MutantGlowSquid.FLASH); };
            h.getLevel().addFreshEntity(p);
            p.setYHeadRot(0);
            flash.run();
            h.runAtTickTime(24, () -> {
                need(h, !p.hasEffect(MobEffects.BLINDNESS), "looked away for nothing");
                p.setYRot(180);
                p.setYHeadRot(180);
                p.setXRot(-15);
                flash.run();
            });
            h.runAtTickTime(50, () -> { boolean blind = p.hasEffect(MobEffects.BLINDNESS); p.discard(); need(h, blind, "no flash"); h.succeed(); });
        });
        test("glow_squid_goes_out", 130, h -> {
            flood(h);
            MutantGlowSquid m = h.spawn(MutantExtra.GLOW_SQUID.get(), new BlockPos(10, 3, 10));
            need(h, m.glows(), "dark from the start");
            m.hurt(h.getLevel().damageSources().magic(), 31);
            h.runAtTickTime(5, () -> need(h, !m.glows() && poke(m) == 17.5F, "still shining"));
            h.runAtTickTime(100, () -> { need(h, m.glows(), "stays dark"); h.succeed(); });
        });
        // ---- dolphin
        attack("dolphin_snap", MutantExtra.DOLPHIN, MutantDolphin.SNAP, 2.6, d -> flood(d.helper), d -> need(d.helper, d.hurt(), "missed"));
        attack("dolphin_leap", MutantExtra.DOLPHIN, MutantDolphin.LEAP, 10, d -> flood(d.helper), d -> need(d.helper, d.prey.getHealth() <= 985, "landed elsewhere"));
        attack("dolphin_sonar", MutantExtra.DOLPHIN, MutantDolphin.SONAR, 11, d -> { flood(d.helper); rooted(d.mutant); }, d -> need(d.helper, d.prey.getHealth() < 1000 - 8 && d.prey.hasEffect(MobEffects.CONFUSION), "health " + d.prey.getHealth()));
        attack("dolphin_tail", MutantExtra.DOLPHIN, MutantDolphin.TAIL, 3, d -> flood(d.helper), d -> need(d.helper, d.hurt(), "tail missed"));
        for (int id : new int[]{0, 1}) test(id == 0 ? "dolphin_dives_at_prey" : "pufferfish_dives_at_prey", 100, h -> {
            for (BlockPos p : BlockPos.betweenClosed(1, 2, 1, 19, 17, 19)) h.setBlock(p, Blocks.WATER);
            Vec3 high = new Vec3(10.5, 11, 5);
            MutantSwimmer m = id == 0 ? h.spawn(MutantExtra.DOLPHIN.get(), high) : h.spawn(MutantExtra.PUFFERFISH.get(), high);
            Mob prey = sturdy(h, EntityType.HUSK, new Vec3(10.5, 2, 11));
            prey.setNoAi(true);
            m.setTarget(prey);
            m.queueAttack(id == 0 ? MutantDolphin.LEAP : MutantPufferfish.BOUNCE);
            h.succeedWhen(() -> need(h, prey.getHealth() < 1000, "missed, " + m.distanceTo(prey) + " away"));
        });
        test("dolphin_plays", 160, h -> {
            flood(h);
            Duel<MutantDolphin> d = duel(h, MutantExtra.DOLPHIN.get(), 13);
            h.spawnItem(Items.KELP, 14.5F, 4, 7);
            h.succeedWhen(() -> need(h, d.mutant.attack() == MutantDolphin.PLAY && poke(d.mutant) == 17.5F, "attack " + d.mutant.attack()));
        });
        // ---- pufferfish
        attack("pufferfish_bite", MutantExtra.PUFFERFISH, MutantPufferfish.BITE, 2.4, d -> flood(d.helper), d -> need(d.helper, d.hurt(), "missed"));
        attack("pufferfish_puff", MutantExtra.PUFFERFISH, MutantPufferfish.PUFF, 4, d -> flood(d.helper), d -> need(d.helper, d.hurt() && d.prey.hasEffect(MobEffects.POISON) && d.mutant.isPuffed() && d.mutant.getBbWidth() > 2.3, "wide " + d.mutant.getBbWidth()));
        attack("pufferfish_volley", MutantExtra.PUFFERFISH, MutantPufferfish.VOLLEY, 11, d -> { flood(d.helper); rooted(d.mutant); }, d -> need(d.helper, d.hurt() && d.prey.hasEffect(MobEffects.POISON), "spines missed"));
        attack("pufferfish_bounce", MutantExtra.PUFFERFISH, MutantPufferfish.BOUNCE, 7, d -> {}, d -> need(d.helper, d.hurt(), "bounced past"));
        attack("pufferfish_bounce_in_water", MutantExtra.PUFFERFISH, MutantPufferfish.BOUNCE, 7, d -> flood(d.helper), d -> need(d.helper, d.hurt(), "bounced past"));
        test("pufferfish_pricks_and_fizzles", 420, h -> {
            flood(h);
            Duel<MutantPufferfish> d = duel(h, MutantExtra.PUFFERFISH.get(), 6);
            d.mutant.queueAttack(MutantPufferfish.PUFF);
            h.runAtTickTime(60, () -> {
                d.prey.setHealth(1000);
                d.prey.invulnerableTime = 0;
                d.mutant.hurt(h.getLevel().damageSources().mobAttack(d.prey), 5);
                need(h, d.prey.getHealth() == 997, "no spines: " + d.prey.getHealth());
            });
            h.succeedWhen(() -> need(h, h.getTick() > 100 && d.mutant.attack() == MutantPufferfish.FIZZLE && !d.mutant.isPuffed() && poke(d.mutant) == 17.5F, "attack " + d.mutant.attack()));
        });
        // ---- turtle
        attack("turtle_chomp", MutantExtra.TURTLE, MutantTurtle.CHOMP, 3.4, d -> {}, d -> need(d.helper, d.hurt(), "missed"));
        attack("turtle_jet", MutantExtra.TURTLE, MutantTurtle.JET, 7, d -> rooted(d.mutant), d -> need(d.helper, d.hurt() && d.gap() > 7, "pushed to " + d.gap()));
        attack("turtle_scutes", MutantExtra.TURTLE, MutantTurtle.SCUTES, 11, d -> rooted(d.mutant), d -> need(d.helper, d.hurt(), "scutes missed"));
        attack("turtle_shell", MutantExtra.TURTLE, MutantTurtle.SHELL, 4, d -> {}, d -> need(d.helper, d.prey.getHealth() < 986, "no burst"));
        attack("turtle_spin_in_water", MutantExtra.TURTLE, MutantTurtle.SPIN, 7, d -> flood(d.helper), d -> need(d.helper, d.hurt(), "span past"));
        test("turtle_spins_and_flips", 160, h -> {
            Duel<MutantTurtle> d = duel(h, MutantExtra.TURTLE.get(), 8);
            d.prey.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(1);
            d.mutant.queueAttack(MutantTurtle.SPIN);
            h.succeedWhen(() -> need(h, d.hurt() && d.mutant.attack() == MutantTurtle.FLIPPED && poke(d.mutant) == 17.5F, "hurt " + d.hurt() + ", attack " + d.mutant.attack()));
        });
        test("turtle_flips_off_a_shield", 160, h -> {
            MutantTurtle m = h.spawn(MutantExtra.TURTLE.get(), new Vec3(10.5, 2, 5));
            Mob foe = shieldBearer(h, new Vec3(10.5, 2, 12));
            m.setTarget(foe);
            m.queueAttack(MutantTurtle.SPIN);
            h.succeedWhen(() -> need(h, m.attack() == MutantTurtle.FLIPPED && foe.getHealth() == 1000, "attack " + m.attack() + ", foe " + foe.getHealth()));
        });
        test("turtle_shell_holds", 60, h -> {
            Duel<MutantTurtle> d = duel(h, MutantExtra.TURTLE.get(), 12);
            d.mutant.queueAttack(MutantTurtle.SHELL);
            h.runAtTickTime(25, () -> { float lost = poke(d.mutant); need(h, lost > 1 && lost < 2, "lost " + lost); h.succeed(); });
        });
        test("sea_animals_need_the_sea", 40, h -> {
            for (var type : List.of(MutantExtra.SQUID, MutantExtra.GLOW_SQUID, MutantExtra.DOLPHIN, MutantExtra.PUFFERFISH)) {
                MutantMob m = h.spawn(type.get(), new BlockPos(10, 2, 10));
                need(h, poke(m) == 15, m + " is fine on land");
                m.discard();
            }
            MutantTurtle turtle = h.spawn(MutantExtra.TURTLE.get(), new BlockPos(10, 2, 10));
            need(h, poke(turtle) == 10, "turtle is not");
            h.succeed();
        });
        // ---- their trophies
        relic("kraken_ink", MutantExtra.KRAKEN_INK, false, 8, 30, w -> need(w.helper, w.lost() >= 5 && w.prey.hasEffect(MobEffects.BLINDNESS), "lost " + w.lost()));
        relic("kraken_ink", MutantExtra.KRAKEN_INK, true, 7, 16, w -> need(w.helper, w.lost() == 4 && w.prey.distanceTo(w.player) < 4.5, "at " + w.prey.distanceTo(w.player)));
        relic("abyss_lantern", MutantExtra.ABYSS_LANTERN, false, 10, 45, w -> need(w.helper, w.lost() >= 4, "lost " + w.lost()));
        relic("abyss_lantern", MutantExtra.ABYSS_LANTERN, true, 7, 3, w -> need(w.helper, w.lost() == 3 && w.prey.hasEffect(MobEffects.WEAKNESS) && w.player.hasEffect(MobEffects.NIGHT_VISION), "lost " + w.lost()));
        relic("sonar_fin", MutantExtra.SONAR_FIN, false, 12, 3, w -> need(w.helper, w.lost() == 8, "lost " + w.lost()));
        relic("puffer_mace", MutantExtra.PUFFER_MACE, false, 3, 3, w -> need(w.helper, w.lost() >= 8 && w.prey.hasEffect(MobEffects.POISON), "lost " + w.lost()));
        relic("puffer_mace", MutantExtra.PUFFER_MACE, true, 6, 14, w -> need(w.helper, w.lost() >= 4 && w.prey.hasEffect(MobEffects.POISON), "lost " + w.lost()));
        relic("tideworn_shell", MutantExtra.TIDEWORN_SHELL, false, 4, 3, w -> need(w.helper, w.lost() == 9, "lost " + w.lost()));
        test("sea_trophies_protect", 40, h -> {
            Player p = h.makeMockPlayer();
            p.moveTo(h.absoluteVec(new Vec3(10.5, 2, 10.5)));
            p.setShiftKeyDown(true);
            Consumer<Item> use = i -> { p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(i)); i.use(h.getLevel(), p, InteractionHand.MAIN_HAND); };
            use.accept(MutantExtra.SONAR_FIN.get());
            need(h, p.hasEffect(MobEffects.WATER_BREATHING) && p.hasEffect(MobEffects.DOLPHINS_GRACE), "no gills");
            use.accept(MutantExtra.TIDEWORN_SHELL.get());
            p.hurt(h.getLevel().damageSources().generic(), 10);
            need(h, p.getHealth() == 18, "health " + p.getHealth());
            h.succeed();
        });
        // ---- cod
        attack("cod_bite", MutantExtra.COD, MutantCod.BITE, 2.8, d -> flood(d.helper), d -> need(d.helper, d.hurt(), "missed"));
        attack("cod_school", MutantExtra.COD, MutantCod.SCHOOL, 11, d -> { flood(d.helper); rooted(d.mutant); }, d -> need(d.helper, d.prey.getHealth() <= 990 && d.mutant.school() < 3, "health " + d.prey.getHealth() + ", left " + d.mutant.school()));
        attack("cod_whirl", MutantExtra.COD, MutantCod.WHIRL, 5, d -> { flood(d.helper); rooted(d.mutant); }, d -> need(d.helper, d.prey.getHealth() < 990, "health " + d.prey.getHealth()));
        test("cod_rams_the_wall", 120, h -> {
            flood(h);
            Duel<MutantCod> d = duel(h, MutantExtra.COD.get(), 7);
            d.mutant.queueAttack(MutantCod.RAM);
            h.succeedWhen(() -> need(h, d.hurt() && d.mutant.attack() == MutantCod.STUNNED && poke(d.mutant) == 17.5F, "hurt " + d.hurt() + ", attack " + d.mutant.attack()));
        });
        test("cod_school_covers", 40, h -> {
            flood(h);
            MutantCod m = h.spawn(MutantExtra.COD.get(), new BlockPos(10, 3, 10));
            Mob foe = sturdy(h, EntityType.HUSK, new Vec3(10.5, 2, 14));
            h.runAtTickTime(5, () -> {
                float before = m.getHealth();
                m.hurt(h.getLevel().damageSources().indirectMagic(foe, foe), 10);
                need(h, Math.abs(before - m.getHealth() - 5.2F) < 0.01F && m.school() == 5, "lost " + (before - m.getHealth()) + ", left " + m.school());
                h.assertItemEntityPresent(Items.COD, new BlockPos(10, 3, 10), 4);
                h.succeed();
            });
        });
        // ---- salmon
        attack("salmon_snap", MutantExtra.SALMON, MutantSalmon.SNAP, 2.8, d -> flood(d.helper), d -> need(d.helper, d.hurt(), "missed"));
        attack("salmon_surge", MutantExtra.SALMON, MutantSalmon.SURGE, 9, d -> flood(d.helper), d -> need(d.helper, d.prey.getHealth() < 980, "one pass at most, health " + d.prey.getHealth()));
        attack("salmon_leap", MutantExtra.SALMON, MutantSalmon.LEAP, 9, d -> flood(d.helper), d -> need(d.helper, d.prey.getHealth() < 985, "landed elsewhere"));
        attack("salmon_geyser", MutantExtra.SALMON, MutantSalmon.GEYSER, 11, d -> rooted(d.mutant), d -> need(d.helper, d.hurt() && d.prey.getY() > d.helper.absolutePos(BlockPos.ZERO).getY() + 5, "not lifted"));
        test("salmon_is_beached", 100, h -> {
            Duel<MutantSalmon> d = duel(h, MutantExtra.SALMON.get(), 8);
            d.mutant.queueAttack(MutantSalmon.LEAP);
            h.runAtTickTime(16, () -> d.prey.teleportTo(d.prey.getX() + 7, d.prey.getY(), d.prey.getZ()));
            h.succeedWhen(() -> need(h, d.mutant.attack() == MutantSalmon.BEACHED && poke(d.mutant) == 17.5F * 1.5F && !d.hurt(), "attack " + d.mutant.attack()));
        });
        test("salmon_last_run", 40, h -> {
            flood(h);
            MutantSalmon m = h.spawn(MutantExtra.SALMON.get(), new BlockPos(10, 3, 10));
            need(h, !m.glows() && !m.hasEffect(MobEffects.MOVEMENT_SPEED), "early");
            h.runAtTickTime(5, () -> {
                m.hurt(h.getLevel().damageSources().magic(), 70);
                need(h, m.glows() && m.hasEffect(MobEffects.MOVEMENT_SPEED) && m.hasEffect(MobEffects.DAMAGE_BOOST), "does not care");
                h.succeed();
            });
        });
        // ---- tropical fish
        attack("tropical_fish_bite", MutantExtra.TROPICAL_FISH, MutantTropicalFish.BITE, 2.6, d -> flood(d.helper), d -> need(d.helper, d.hurt(), "missed"));
        attack("tropical_fish_thorns", MutantExtra.TROPICAL_FISH, MutantTropicalFish.THORNS, 10, d -> { flood(d.helper); rooted(d.mutant); }, d -> need(d.helper, d.hurt(), "thorns missed"));
        attack("tropical_fish_slash", MutantExtra.TROPICAL_FISH, MutantTropicalFish.SLASH, 9, d -> flood(d.helper), d -> need(d.helper, d.hurt() && d.prey.hasEffect(MobEffects.WITHER), "cut nothing"));
        attack("tropical_fish_bubbles", MutantExtra.TROPICAL_FISH, MutantTropicalFish.BUBBLES, 9, d -> { flood(d.helper); rooted(d.mutant); }, d -> need(d.helper, d.hurt() && d.prey.hasEffect(MobEffects.LEVITATION), "bubbles missed"));
        test("tropical_fish_changes_its_coat", 80, h -> {
            flood(h);
            Duel<MutantTropicalFish> d = duel(h, MutantExtra.TROPICAL_FISH.get(), 12);
            d.mutant.wear(MutantTropicalFish.BLUE);
            MutantTropicalFish copy = MutantExtra.TROPICAL_FISH.get().create(h.getLevel());
            copy.load(d.mutant.saveWithoutId(new net.minecraft.nbt.CompoundTag()));
            need(h, copy.coat() == MutantTropicalFish.BLUE && copy.skin().equals("_blue"), "not saved");
            d.mutant.queueAttack(MutantTropicalFish.MOLT);
            h.runAtTickTime(15, () -> need(h, d.mutant.coat() == MutantTropicalFish.BLUE && poke(d.mutant) == 17.5F, "not exposed"));
            h.runAtTickTime(35, () -> { need(h, d.mutant.coat() != MutantTropicalFish.BLUE, "same coat"); h.succeed(); });
        });
        test("tropical_fish_coats_hold_things_off", 40, h -> {
            flood(h);
            MutantTropicalFish m = h.spawn(MutantExtra.TROPICAL_FISH.get(), new BlockPos(10, 3, 10));
            Mob foe = sturdy(h, EntityType.COW, new Vec3(10.5, 2, 14));
            var arrow = EntityType.ARROW.create(h.getLevel());
            h.runAtTickTime(5, () -> {
                var with = h.getLevel().damageSources();
                net.minecraft.world.damagesource.DamageSource[] harm = {with.mobAttack(foe), with.arrow(arrow, foe), with.magic()};
                for (int coat = 0; coat < 3; coat++) for (int i = 0; i < 3; i++) {
                    m.wear(coat);
                    m.setHealth(m.getMaxHealth());
                    m.invulnerableTime = 0;
                    m.hurt(harm[i], 10);
                    float lost = m.getMaxHealth() - m.getHealth();
                    need(h, i == coat ? lost < 6.1F : lost > 9, "coat " + coat + ", harm " + i + ": lost " + lost);
                }
                need(h, foe.hasEffect(MobEffects.POISON), "no sting");
                h.succeed();
            });
        });
        // ---- axolotl
        attack("axolotl_bite", MutantExtra.AXOLOTL, MutantAxolotl.BITE, 2.8, d -> {}, d -> need(d.helper, d.hurt(), "missed"));
        attack("axolotl_roll", MutantExtra.AXOLOTL, MutantAxolotl.ROLL, 9, d -> {}, d -> need(d.helper, d.hurt(), "rolled past"));
        attack("axolotl_roll_in_water", MutantExtra.AXOLOTL, MutantAxolotl.ROLL, 9, d -> flood(d.helper), d -> need(d.helper, d.hurt(), "rolled past"));
        attack("axolotl_tail", MutantExtra.AXOLOTL, MutantAxolotl.TAIL, 3, d -> {}, d -> need(d.helper, d.hurt() && d.gap() > 4, "only " + d.gap()));
        attack("axolotl_mist", MutantExtra.AXOLOTL, MutantAxolotl.MIST, 5, d -> { rooted(d.mutant); d.mutant.setHealth(100); }, d -> need(d.helper, d.mutant.getHealth() >= 112 && d.prey.hasEffect(MobEffects.WEAKNESS), "health " + d.mutant.getHealth()));
        test("axolotl_plays_dead", 160, h -> {
            MutantAxolotl m = h.spawn(MutantExtra.AXOLOTL.get(), new Vec3(10.5, 2, 5));
            Mob foe = sturdy(h, EntityType.HUSK, new Vec3(10.5, 2, 8));
            foe.setTarget(m);
            m.setTarget(foe);
            m.hurt(h.getLevel().damageSources().magic(), 90);
            h.runAtTickTime(30, () -> need(h, m.attack() == MutantAxolotl.PLAY_DEAD && foe.getTarget() == null && m.getHealth() > 80 && foe.getHealth() == 1000, "attack " + m.attack() + ", health " + m.getHealth()));
            h.runAtTickTime(114, () -> { need(h, m.getHealth() >= 110 && foe.getHealth() < 1000, "health " + m.getHealth() + ", foe " + foe.getHealth()); h.succeed(); });
        });
        test("axolotl_can_be_woken", 60, h -> {
            MutantAxolotl m = h.spawn(MutantExtra.AXOLOTL.get(), new Vec3(10.5, 2, 5));
            m.hurt(h.getLevel().damageSources().magic(), 90);
            h.runAtTickTime(20, () -> need(h, m.attack() == MutantAxolotl.PLAY_DEAD && poke(m) == 17.5F && poke(m) == 17.5F, "attack " + m.attack()));
            h.runAtTickTime(25, () -> { need(h, m.attack() != MutantAxolotl.PLAY_DEAD, "sleeps on"); h.succeed(); });
        });
        test("axolotl_regrows_in_water", 260, h -> {
            flood(h);
            MutantAxolotl m = h.spawn(MutantExtra.AXOLOTL.get(), new BlockPos(10, 3, 10));
            h.runAtTickTime(5, () -> m.hurt(h.getLevel().damageSources().magic(), 40));
            h.runAtTickTime(90, () -> need(h, m.getHealth() == 130, "too soon: " + m.getHealth()));
            h.runAtTickTime(230, () -> { need(h, m.getHealth() >= 134, "health " + m.getHealth()); h.succeed(); });
        });
        // ---- tadpole
        attack("tadpole_bite", MutantExtra.TADPOLE, MutantTadpole.BITE, 2.3, d -> flood(d.helper), d -> need(d.helper, d.hurt(), "missed"));
        attack("tadpole_wriggle", MutantExtra.TADPOLE, MutantTadpole.WRIGGLE, 7, d -> flood(d.helper), d -> need(d.helper, d.hurt(), "wriggled past"));
        attack("tadpole_jelly", MutantExtra.TADPOLE, MutantTadpole.JELLY, 10, d -> rooted(d.mutant), d -> need(d.helper, d.hurt() && d.prey.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "jelly missed"));
        test("tadpole_grows_up", 200, h -> {
            flood(h);
            Duel<MutantTadpole> d = duel(h, MutantExtra.TADPOLE.get(), 12);
            d.mutant.setCustomName(net.minecraft.network.chat.Component.literal("Kermit"));
            h.spawnItem(Items.SLIME_BALL, 12.5F, 3, 6);
            h.succeedWhen(() -> {
                List<MutantFrog> frogs = h.getEntities(MutantExtra.FROG.get(), new BlockPos(10, 3, 6), 14);
                need(h, frogs.size() == 1 && d.mutant.isRemoved() && frogs.get(0).hasCustomName() && frogs.get(0).getTarget() == d.prey, frogs.size() + " frogs");
                need(h, h.getEntities(EntityType.ITEM, new BlockPos(12, 3, 6), 6).isEmpty(), "not eaten");
            });
        });
        test("tadpole_can_be_stopped", 80, h -> {
            flood(h);
            Duel<MutantTadpole> d = duel(h, MutantExtra.TADPOLE.get(), 12);
            d.mutant.queueAttack(MutantTadpole.GROW);
            h.runAtTickTime(30, () -> { need(h, d.mutant.attack() == MutantTadpole.GROW, "does not grow"); poke(d.mutant); poke(d.mutant); });
            h.runAtTickTime(36, () -> { need(h, d.mutant.attack() == MutantTadpole.STUNNED && poke(d.mutant) == 17.5F, "attack " + d.mutant.attack()); h.succeed(); });
        });
        // ---- frog
        attack("frog_snap", MutantExtra.FROG, MutantFrog.SNAP, 2.8, d -> {}, d -> need(d.helper, d.hurt(), "missed"));
        attack("frog_leap", MutantExtra.FROG, MutantFrog.LEAP, 10, d -> {}, d -> need(d.helper, d.prey.getHealth() < 987, "landed elsewhere"));
        attack("frog_croak", MutantExtra.FROG, MutantFrog.CROAK, 6, d -> rooted(d.mutant), d -> need(d.helper, d.hurt() && d.gap() > 8 && d.prey.hasEffect(MobEffects.CONFUSION), "pushed to " + d.gap()));
        test("frog_swallows", 160, h -> {
            Duel<MutantFrog> d = duel(h, MutantExtra.FROG.get(), 11);
            d.mutant.queueAttack(MutantFrog.TONGUE);
            boolean[] in = {false};
            h.succeedWhen(() -> {
                if (d.prey.getVehicle() == d.mutant) in[0] = true;
                need(h, in[0] && d.prey.getVehicle() == null && d.prey.getHealth() < 980 && d.gap() > 3 && d.mutant.attack() != MutantFrog.STUCK, "in " + in[0] + ", health " + d.prey.getHealth());
            });
        });
        test("frog_spits_it_out_when_cut", 90, h -> {
            Duel<MutantFrog> d = duel(h, MutantExtra.FROG.get(), 8);
            d.mutant.queueAttack(MutantFrog.TONGUE);
            boolean[] cut = {false};
            h.succeedWhen(() -> {
                if (!cut[0] && d.prey.getVehicle() == d.mutant && d.mutant.attack() == MutantFrog.SWALLOW) { cut[0] = true; d.mutant.hurt(h.getLevel().damageSources().magic(), 16); }
                need(h, cut[0] && d.prey.getVehicle() == null && d.mutant.attack() == MutantFrog.STUCK && poke(d.mutant) == 17.5F, "attack " + d.mutant.attack());
            });
        });
        for (int how = 0; how < 3; how++) {
            int k = how;
            test("frog_tongue_sticks_to_" + List.of("nothing", "a_wall", "a_shield").get(k), 60, h -> {
                MutantFrog m = h.spawn(MutantExtra.FROG.get(), new Vec3(10.5, 2, 5));
                Mob foe = shieldBearer(h, new Vec3(10.5, 2, 14));
                if (k < 2) foe.stopUsingItem();
                m.setTarget(foe);
                m.queueAttack(MutantFrog.TONGUE);
                if (k == 0) h.runAtTickTime(13, () -> foe.teleportTo(foe.getX() + 4, foe.getY(), foe.getZ()));
                if (k == 1) h.runAtTickTime(13, () -> { for (BlockPos p : BlockPos.betweenClosed(6, 2, 10, 14, 6, 10)) h.setBlock(p, Blocks.STONE); });
                h.succeedWhen(() -> need(h, m.attack() == MutantFrog.STUCK && foe.getHealth() == 1000 && foe.getVehicle() == null && poke(m) == 17.5F, "attack " + m.attack() + ", foe " + foe.getHealth()));
            });
        }
        test("frog_takes_the_color_of_its_home", 40, h -> {
            MutantFrog m = h.spawn(MutantExtra.FROG.get(), new BlockPos(10, 2, 10));
            for (String[] at : new String[][]{{"swamp", ""}, {"snowy_plains", "_cold"}, {"jungle", "_warm"}}) {
                h.getLevel().getServer().getCommands().performPrefixedCommand(h.getLevel().getServer().createCommandSourceStack().withPosition(m.position()), "fillbiome ~-4 ~-4 ~-4 ~4 ~4 ~4 minecraft:" + at[0]);
                m.adapt(h.getLevel());
                need(h, m.skin().equals(at[1]), at[0] + ": " + m.skin());
            }
            MutantFrog copy = MutantExtra.FROG.get().create(h.getLevel());
            copy.load(m.saveWithoutId(new net.minecraft.nbt.CompoundTag()));
            need(h, copy.skin().equals("_warm"), "not saved");
            m.hurt(h.getLevel().damageSources().playerAttack(h.makeMockPlayer()), 1000);
            h.succeedWhen(() -> h.assertItemEntityPresent(Items.PEARLESCENT_FROGLIGHT, new BlockPos(10, 2, 10), 6));
        });
        // ---- their trophies
        relic("shoal_crown", MutantExtra.SHOAL_CROWN, false, 10, 45, w -> need(w.helper, w.lost() >= 5, "lost " + w.lost()));
        relic("cataract_harpoon", MutantExtra.CATARACT_HARPOON, false, 12, 6, w -> need(w.helper, w.lost() == 8 && w.prey.getDeltaMovement().y > 0.2, "lost " + w.lost()));
        relic("cataract_harpoon", MutantExtra.CATARACT_HARPOON, true, 5, 3, w -> need(w.helper, w.lost() == 9, "lost " + w.lost()));
        relic("coral_fan", MutantExtra.CORAL_FAN, false, 7, 16, w -> need(w.helper, w.lost() >= 4, "lost " + w.lost()));
        relic("coral_fan", MutantExtra.CORAL_FAN, true, 5, 12, w -> need(w.helper, w.lost() == 3 && w.prey.getY() > w.player.getY() + 0.5, "at " + w.prey.getY()));
        relic("spawn_sac", MutantExtra.SPAWN_SAC, false, 8, 30, w -> need(w.helper, w.lost() >= 4 && w.prey.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "lost " + w.lost()));
        relic("frog_tongue", MutantExtra.FROG_TONGUE, false, 10, 18, w -> need(w.helper, w.lost() == 7 && w.prey.distanceTo(w.player) < 6, "at " + w.prey.distanceTo(w.player)));
        relic("frog_tongue", MutantExtra.FROG_TONGUE, true, 5, 12, w -> need(w.helper, w.lost() == 5 && w.prey.distanceTo(w.player) > 8, "at " + w.prey.distanceTo(w.player)));
        test("pond_trophies_work", 40, h -> {
            Player p = h.makeMockPlayer();
            p.moveTo(h.absoluteVec(new Vec3(10.5, 2, 10.5)));
            Mob husk = h.spawn(EntityType.HUSK, new BlockPos(15, 2, 15));
            Wolf dog = h.spawn(EntityType.WOLF, new BlockPos(9, 2, 9));
            dog.tame(p);
            dog.setHealth(5);
            Consumer<Item> use = i -> { p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(i)); i.use(h.getLevel(), p, InteractionHand.MAIN_HAND); };
            p.addEffect(new net.minecraft.world.effect.MobEffectInstance(MobEffects.POISON, 200));
            p.setHealth(8);
            use.accept(MutantExtra.REGROWN_GILL.get());
            need(h, p.getHealth() == 14 && !p.hasEffect(MobEffects.POISON) && dog.getHealth() == 11, "health " + p.getHealth() + ", dog " + dog.getHealth());
            use.accept(MutantExtra.FROG_TONGUE.get());
            need(h, p.getDeltaMovement().length() > 0.8, "no pull: " + p.getDeltaMovement());
            p.setShiftKeyDown(true);
            husk.setTarget(p);
            p.getCooldowns().removeCooldown(MutantExtra.REGROWN_GILL.get());
            use.accept(MutantExtra.REGROWN_GILL.get());
            need(h, husk.getTarget() == null && p.hasEffect(MobEffects.INVISIBILITY), "still seen");
            use.accept(MutantExtra.SHOAL_CROWN.get());
            need(h, p.getAbsorptionAmount() == 16, "absorbs " + p.getAbsorptionAmount());
            use.accept(MutantExtra.SPAWN_SAC.get());
            need(h, p.hasEffect(MobEffects.JUMP) && p.hasEffect(MobEffects.WATER_BREATHING), "no legs");
            h.succeed();
        });
        // ---- horse
        attack("horse_stomp", MutantExtra.HORSE, MutantHorse.STOMP, 3, d -> {}, d -> need(d.helper, d.hurt(), "missed"));
        attack("horse_gallop", MutantExtra.HORSE, MutantHorse.GALLOP, 10, d -> {}, d -> need(d.helper, d.hurt(), "ran past"));
        attack("horse_kick", MutantExtra.HORSE, MutantHorse.KICK, 3, d -> {}, d -> need(d.helper, d.hurt() && d.gap() > 6, "only " + d.gap()));
        attack("horse_neigh", MutantExtra.HORSE, MutantHorse.NEIGH, 7, d -> rooted(d.mutant), d -> need(d.helper, d.prey.hasEffect(MobEffects.WEAKNESS) && d.prey.hasEffect(MobEffects.MOVEMENT_SLOWDOWN) && d.mutant.hasEffect(MobEffects.DAMAGE_BOOST), "not impressed"));
        test("horse_hits_the_wall", 120, h -> {
            for (BlockPos p : BlockPos.betweenClosed(4, 2, 16, 17, 6, 16)) h.setBlock(p, Blocks.STONE);
            Duel<MutantHorse> d = duel(h, MutantExtra.HORSE.get(), 9);
            d.mutant.queueAttack(MutantHorse.GALLOP);
            h.runAtTickTime(16, () -> d.prey.teleportTo(d.prey.getX() + 7, d.prey.getY(), d.prey.getZ() - 4));
            h.succeedWhen(() -> need(h, d.mutant.attack() == MutantHorse.STUNNED && poke(d.mutant) == 17.5F, "attack " + d.mutant.attack()));
        });
        test("horse_can_be_bribed", 160, h -> {
            Duel<MutantHorse> d = duel(h, MutantExtra.HORSE.get(), 12);
            rooted(d.mutant);
            d.mutant.setHealth(100);
            h.spawnItem(Items.GOLDEN_CARROT, 12.5F, 2, 6);
            h.succeedWhen(() -> need(h, d.mutant.getTarget() == null && d.mutant.getHealth() >= 116 && h.getEntities(EntityType.ITEM, new BlockPos(12, 2, 6), 4).isEmpty(), "still angry, health " + d.mutant.getHealth()));
        });
        // ---- donkey
        attack("donkey_kick", MutantExtra.DONKEY, MutantDonkey.KICK, 3, d -> {}, d -> need(d.helper, d.hurt() && d.gap() > 5, "only " + d.gap()));
        attack("donkey_cargo", MutantExtra.DONKEY, MutantDonkey.CARGO, 11, d -> rooted(d.mutant), d -> need(d.helper, d.hurt(), "crates missed"));
        attack("donkey_bray", MutantExtra.DONKEY, MutantDonkey.BRAY, 6, d -> rooted(d.mutant), d -> need(d.helper, d.prey.getHealth() < 992 && d.gap() > 7 && d.prey.hasEffect(MobEffects.DIG_SLOWDOWN), "health " + d.prey.getHealth() + ", gap " + d.gap()));
        test("donkey_does_not_move", 60, h -> {
            Duel<MutantDonkey> d = duel(h, MutantExtra.DONKEY.get(), 2.6);
            d.mutant.queueAttack(MutantDonkey.STUBBORN);
            h.runAtTickTime(20, () -> {
                float lost = poke(d.mutant);
                need(h, d.mutant.attack() == MutantDonkey.STUBBORN && Math.abs(lost - 2) < 0.01F, "attack " + d.mutant.attack() + ", lost " + lost);
                d.mutant.invulnerableTime = 0;
                d.mutant.hurt(h.getLevel().damageSources().mobAttack(d.prey), 5);
                need(h, d.hurt(), "takes it");
            });
            h.runAtTickTime(30, () -> { need(h, d.gap() > 5, "only " + d.gap()); h.succeed(); });
        });
        test("donkey_loses_its_load", 200, h -> {
            Duel<MutantDonkey> d = duel(h, MutantExtra.DONKEY.get(), 12);
            rooted(d.mutant);
            h.runAtTickTime(2, () -> {
                for (int i = 0; i < 5; i++) { need(h, d.mutant.packs() == 2, "too soon"); poke(d.mutant); }
                need(h, d.mutant.packs() == 1 && h.getEntities(EntityType.ITEM, new BlockPos(10, 3, 5), 5).size() > 0, "holds: " + d.mutant.packs());
            });
            h.runAtTickTime(6, () -> need(h, d.mutant.attack() == MutantDonkey.SPILL && poke(d.mutant) == 17.5F, "attack " + d.mutant.attack()));
            h.runAtTickTime(90, () -> {
                d.mutant.setHealth(200);
                d.mutant.queueAttack(MutantDonkey.KICK);
            });
            h.runAtTickTime(125, () -> {
                for (int i = 0; i < 5 && d.mutant.packs() > 0; i++) poke(d.mutant);
                need(h, d.mutant.packs() == 0, "holds: " + d.mutant.packs());
                MutantDonkey copy = MutantExtra.DONKEY.get().create(h.getLevel());
                copy.load(d.mutant.saveWithoutId(new net.minecraft.nbt.CompoundTag()));
                need(h, copy.packs() == 0, "not saved");
                h.succeed();
            });
        });
        // ---- mule
        attack("mule_bite", MutantExtra.MULE, MutantMule.BITE, 3, d -> {}, d -> need(d.helper, d.prey.getHealth() < 985, "only one head bites: " + d.prey.getHealth()));
        attack("mule_whirl", MutantExtra.MULE, MutantMule.WHIRL, 5, d -> {}, d -> need(d.helper, d.hurt(), "missed"));
        attack("mule_toss", MutantExtra.MULE, MutantMule.TOSS, 2.8, d -> {}, d -> need(d.helper, d.prey.getHealth() < 983 && d.gap() > 4, "health " + d.prey.getHealth() + ", gap " + d.gap()));
        attack("mule_zigzag", MutantExtra.MULE, MutantMule.ZIGZAG, 9, d -> {}, d -> need(d.helper, d.hurt(), "ran past"));
        test("mule_quarrels_over_food", 60, h -> {
            Duel<MutantMule> d = duel(h, MutantExtra.MULE.get(), 12);
            rooted(d.mutant);
            h.spawnItem(Items.APPLE, 12.5F, 2, 6);
            h.succeedWhen(() -> need(h, d.mutant.attack() == MutantMule.QUARREL && poke(d.mutant) == 17.5F && h.getEntities(EntityType.ITEM, new BlockPos(12, 2, 6), 4).isEmpty(), "attack " + d.mutant.attack()));
        });
        test("mule_quarrels_when_hurt", 40, h -> {
            MutantMule m = h.spawn(MutantExtra.MULE.get(), new BlockPos(10, 2, 10));
            h.runAtTickTime(2, () -> { for (int i = 0; i < 4; i++) poke(m); });
            h.runAtTickTime(6, () -> { need(h, m.attack() != MutantMule.QUARREL, "too soon"); poke(m); });
            h.runAtTickTime(10, () -> { need(h, m.attack() == MutantMule.QUARREL && poke(m) == 17.5F, "attack " + m.attack()); h.succeed(); });
        });
        // ---- skeleton horse
        attack("skeleton_horse_stomp", MutantExtra.SKELETON_HORSE, MutantSkeletonHorse.STOMP, 3, d -> {}, d -> need(d.helper, d.hurt(), "missed"));
        attack("skeleton_horse_bolt", MutantExtra.SKELETON_HORSE, MutantSkeletonHorse.BOLT, 11, d -> rooted(d.mutant), d -> need(d.helper, d.prey.getHealth() < 978, "health " + d.prey.getHealth()));
        attack("skeleton_horse_ribs", MutantExtra.SKELETON_HORSE, MutantSkeletonHorse.RIBS, 10, d -> rooted(d.mutant), d -> need(d.helper, d.hurt(), "ribs missed"));
        attack("skeleton_horse_gallop", MutantExtra.SKELETON_HORSE, MutantSkeletonHorse.GALLOP, 10, d -> {}, d -> need(d.helper, d.hurt(), "ran past"));
        attack("skeleton_horse_riders", MutantExtra.SKELETON_HORSE, MutantSkeletonHorse.RIDERS, 9, d -> rooted(d.mutant), d -> need(d.helper, d.near(net.minecraft.world.entity.monster.Skeleton.class).size() == 2, "nobody came"));
        test("skeleton_horse_bolts_can_be_dodged", 90, h -> {
            Duel<MutantSkeletonHorse> d = duel(h, MutantExtra.SKELETON_HORSE.get(), 9);
            rooted(d.mutant);
            d.mutant.queueAttack(MutantSkeletonHorse.BOLT);
            double x = d.prey.getX();
            for (int i = 0; i < 3; i++) { int k = i; h.runAtTickTime(13 + 16 * i, () -> d.prey.teleportTo(x + (k % 2 == 0 ? 4 : 0), d.prey.getY(), d.prey.getZ())); }
            h.runAtTickTime(60, () -> { need(h, !d.hurt(), "health " + d.prey.getHealth()); h.succeed(); });
        });
        test("skeleton_horse_is_grounded", 60, h -> {
            Duel<MutantSkeletonHorse> d = duel(h, MutantExtra.SKELETON_HORSE.get(), 9);
            h.setBlock(new BlockPos(13, 2, 8), Blocks.LIGHTNING_ROD);
            rooted(d.mutant);
            d.mutant.queueAttack(MutantSkeletonHorse.BOLT);
            h.succeedWhen(() -> need(h, d.mutant.attack() == MutantSkeletonHorse.STUNNED && poke(d.mutant) == 17.5F && !d.hurt(), "attack " + d.mutant.attack()));
        });
        test("skeleton_horse_likes_lightning", 20, h -> {
            MutantSkeletonHorse m = h.spawn(MutantExtra.SKELETON_HORSE.get(), new BlockPos(10, 2, 10));
            m.setHealth(100);
            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(h.getLevel());
            m.thunderHit(h.getLevel(), bolt);
            need(h, m.getHealth() == 120 && !m.hurt(h.getLevel().damageSources().lightningBolt(), 5) && !m.isOnFire(), "health " + m.getHealth());
            h.succeed();
        });
        // ---- zombie horse
        attack("zombie_horse_stomp", MutantExtra.ZOMBIE_HORSE, MutantZombieHorse.STOMP, 3, d -> {}, d -> need(d.helper, d.hurt() && d.prey.hasEffect(MobEffects.HUNGER), "missed"));
        attack("zombie_horse_gallop", MutantExtra.ZOMBIE_HORSE, MutantZombieHorse.GALLOP, 10, d -> {}, d -> need(d.helper, d.prey.getHealth() < 990, "ran past"));
        attack("zombie_horse_vomit", MutantExtra.ZOMBIE_HORSE, MutantZombieHorse.VOMIT, 5, d -> rooted(d.mutant), d -> need(d.helper, d.prey.getHealth() < 990 && d.prey.hasEffect(MobEffects.POISON) && d.prey.hasEffect(MobEffects.HUNGER), "health " + d.prey.getHealth()));
        attack("zombie_horse_head", MutantExtra.ZOMBIE_HORSE, MutantZombieHorse.HEAD, 11, d -> {}, d -> need(d.helper, d.hurt() && d.prey.hasEffect(MobEffects.WITHER), "head lost its way"));
        test("zombie_horse_trail_rots", 160, h -> {
            Duel<MutantZombieHorse> d = duel(h, MutantExtra.ZOMBIE_HORSE.get(), 12);
            Mob late = sturdy(h, EntityType.COW, new Vec3(3, 2, 17));
            d.mutant.queueAttack(MutantZombieHorse.GALLOP);
            h.runAtTickTime(50, () -> { rooted(d.mutant); late.teleportTo(d.mutant.getX(), d.mutant.getY(), h.absoluteVec(new Vec3(0, 0, 7)).z); });
            h.succeedWhen(() -> need(h, late.hasEffect(MobEffects.WITHER) || d.prey.hasEffect(MobEffects.WITHER), "clean"));
        });
        test("zombie_horse_without_a_head", 110, h -> {
            Duel<MutantZombieHorse> d = duel(h, MutantExtra.ZOMBIE_HORSE.get(), 11);
            need(h, !d.mutant.isHeadless(), "born that way");
            d.mutant.queueAttack(MutantZombieHorse.HEAD);
            h.runAtTickTime(30, () -> need(h, d.mutant.isHeadless() && poke(d.mutant) == 17.5F, "still there"));
            h.runAtTickTime(95, () -> { need(h, !d.mutant.isHeadless(), "does not grow back"); h.succeed(); });
        });
        test("zombie_horse_burns_well", 20, h -> {
            MutantZombieHorse m = h.spawn(MutantExtra.ZOMBIE_HORSE.get(), new BlockPos(10, 2, 10));
            float before = m.getHealth();
            m.hurt(h.getLevel().damageSources().onFire(), 10);
            need(h, before - m.getHealth() == 15, "lost " + (before - m.getHealth()));
            h.succeed();
        });
        test("horses_have_their_time", 20, h -> { // mule like other animals, zombie horse by night, skeleton horse in a storm
            h.setBlock(new BlockPos(10, 1, 10), Blocks.GRASS_BLOCK);
            long time = h.getLevel().getDayTime();
            BlockPos at = h.absolutePos(new BlockPos(10, 2, 10));
            int[][] count = new int[3][3];
            for (int when = 0; when < 3; when++) {
                h.getLevel().setDayTime(when == 0 ? 6000 : 18000);
                h.getLevel().setThunderLevel(when == 2 ? 1 : 0);
                h.getLevel().setRainLevel(when == 2 ? 1 : 0);
                h.getLevel().updateSkyBrightness();
                int k = 0;
                for (EntityType<?> type : List.of(MutantExtra.MULE.get(), MutantExtra.ZOMBIE_HORSE.get(), MutantExtra.SKELETON_HORSE.get())) {
                    for (int i = 0; i < 2000; i++) if (net.minecraft.world.entity.SpawnPlacements.checkSpawnRules(type, h.getLevel(), MobSpawnType.NATURAL, at, h.getLevel().random)) count[when][k]++;
                    k++;
                }
            }
            h.getLevel().setDayTime(time);
            h.getLevel().setThunderLevel(0);
            h.getLevel().setRainLevel(0);
            h.getLevel().updateSkyBrightness();
            need(h, count[0][0] > 10 && count[0][0] < 120 && count[0][1] == 0 && count[0][2] == 0 && count[1][1] > 0 && count[1][2] == 0 && count[2][2] > 0, java.util.Arrays.deepToString(count));
            h.succeed();
        });
        // ---- their trophies
        relic("eightfold_shoe", MutantExtra.EIGHTFOLD_SHOE, false, 5, 8, w -> need(w.helper, w.lost() == 10 && w.prey.distanceTo(w.player) > 5, "lost " + w.lost()));
        relic("traders_saddlebag", MutantExtra.TRADERS_SADDLEBAG, false, 10, 30, w -> need(w.helper, w.lost() >= 6, "lost " + w.lost()));
        relic("quarrel_bit", MutantExtra.QUARREL_BIT, false, 4, 6, w -> need(w.helper, w.lost() == 12, "lost " + w.lost()));
        relic("quarrel_bit", MutantExtra.QUARREL_BIT, true, 4, 9, w -> need(w.helper, w.lost() == 5 && w.prey.getY() > w.player.getY() + 2, "at " + w.prey.getY()));
        relic("storm_rib", MutantExtra.STORM_RIB, false, 14, 4, w -> need(w.helper, w.lost() == 12, "lost " + w.lost()));
        relic("storm_rib", MutantExtra.STORM_RIB, true, 8, 4, w -> need(w.helper, w.lost() == 9 && w.prey.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "lost " + w.lost()));
        relic("rotten_skull", MutantExtra.ROTTEN_SKULL, false, 10, 40, w -> need(w.helper, w.lost() >= 5 && w.prey.hasEffect(MobEffects.WITHER), "lost " + w.lost()));
        relic("rotten_skull", MutantExtra.ROTTEN_SKULL, true, 6, 4, w -> need(w.helper, w.lost() >= 3 && w.prey.hasEffect(MobEffects.WITHER) && w.prey.hasEffect(MobEffects.WEAKNESS), "lost " + w.lost()));
        test("stable_trophies_work", 20, h -> {
            Player p = h.makeMockPlayer();
            p.moveTo(h.absoluteVec(new Vec3(10.5, 2, 10.5)));
            p.setShiftKeyDown(true);
            for (Item i : List.of(MutantExtra.EIGHTFOLD_SHOE.get(), MutantExtra.TRADERS_SADDLEBAG.get())) { p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(i)); i.use(h.getLevel(), p, InteractionHand.MAIN_HAND); }
            need(h, p.hasEffect(MobEffects.MOVEMENT_SPEED) && p.hasEffect(MobEffects.JUMP), "not faster");
            need(h, p.getInventory().items.stream().filter(i -> !i.isEmpty()).count() == 2, "nothing in there");
            h.succeed();
        });
        // ---- camel
        attack("camel_slam", MutantExtra.CAMEL, MutantCamel.SLAM, 3.4, d -> {}, d -> need(d.helper, d.hurt(), "missed"));
        attack("camel_dash", MutantExtra.CAMEL, MutantCamel.DASH, 9, d -> {}, d -> need(d.helper, d.hurt() && d.mutant.attack() != MutantCamel.WINDED, "ran past"));
        attack("camel_spit", MutantExtra.CAMEL, MutantCamel.SPIT, 10, d -> rooted(d.mutant), d -> need(d.helper, d.hurt() && d.prey.hasEffect(MobEffects.BLINDNESS), "spit missed"));
        attack("camel_sandstorm", MutantExtra.CAMEL, MutantCamel.SANDSTORM, 5, d -> rooted(d.mutant), d -> need(d.helper, d.prey.getHealth() < 982 && d.prey.hasEffect(MobEffects.BLINDNESS), "health " + d.prey.getHealth()));
        test("camel_runs_out_of_breath", 80, h -> {
            Duel<MutantCamel> d = duel(h, MutantExtra.CAMEL.get(), 9);
            d.mutant.queueAttack(MutantCamel.DASH);
            h.runAtTickTime(16, () -> d.prey.teleportTo(d.prey.getX() + 7, d.prey.getY(), d.prey.getZ() - 6));
            h.succeedWhen(() -> need(h, d.mutant.attack() == MutantCamel.WINDED && poke(d.mutant) == 17.5F && !d.hurt(), "attack " + d.mutant.attack()));
        });
        test("camel_drinks", 100, h -> {
            Duel<MutantCamel> d = duel(h, MutantExtra.CAMEL.get(), 12);
            rooted(d.mutant);
            d.mutant.setHealth(100);
            h.runAtTickTime(85, () -> {
                need(h, d.mutant.humps() == 1 && d.mutant.getHealth() >= 136, "health " + d.mutant.getHealth() + ", humps " + d.mutant.humps());
                MutantCamel copy = MutantExtra.CAMEL.get().create(h.getLevel());
                copy.load(d.mutant.saveWithoutId(new net.minecraft.nbt.CompoundTag()));
                need(h, copy.humps() == 1, "not saved");
                h.succeed();
            });
        });
        test("camel_springs_a_leak", 60, h -> {
            Duel<MutantCamel> d = duel(h, MutantExtra.CAMEL.get(), 12);
            rooted(d.mutant);
            d.mutant.queueAttack(MutantCamel.DRINK);
            h.runAtTickTime(12, () -> { need(h, d.mutant.attack() == MutantCamel.DRINK, "attack " + d.mutant.attack()); poke(d.mutant); poke(d.mutant); });
            h.runAtTickTime(16, () -> { need(h, d.mutant.humps() == 1 && d.mutant.attack() == MutantCamel.WINDED && poke(d.mutant) == 17.5F, "humps " + d.mutant.humps() + ", attack " + d.mutant.attack()); h.succeed(); });
        });
        test("camel_sandstorm_stops_arrows", 40, h -> {
            Duel<MutantCamel> d = duel(h, MutantExtra.CAMEL.get(), 12);
            rooted(d.mutant);
            var arrow = EntityType.ARROW.create(h.getLevel());
            d.mutant.queueAttack(MutantCamel.SANDSTORM);
            h.runAtTickTime(20, () -> {
                need(h, d.mutant.attack() == MutantCamel.SANDSTORM && !d.mutant.hurt(h.getLevel().damageSources().arrow(arrow, d.prey), 9), "arrows get through");
                need(h, poke(d.mutant) == 10, "nothing does");
                h.succeed();
            });
        });
        // ---- llama
        attack("llama_butt", MutantExtra.LLAMA, MutantLlama.BUTT, 2.9, d -> {}, d -> need(d.helper, d.hurt(), "missed"));
        attack("llama_spit", MutantExtra.LLAMA, MutantLlama.SPIT, 10, d -> rooted(d.mutant), d -> need(d.helper, d.prey.getHealth() < 992 && d.prey.hasEffect(MobEffects.WEAKNESS), "health " + d.prey.getHealth()));
        attack("llama_gob", MutantExtra.LLAMA, MutantLlama.GOB, 10, d -> rooted(d.mutant), d -> need(d.helper, d.prey.hasEffect(MobEffects.POISON), "gob missed"));
        attack("llama_caravan", MutantExtra.LLAMA, MutantLlama.CARAVAN, 9, d -> rooted(d.mutant), d -> need(d.helper, d.near(net.minecraft.world.entity.animal.horse.Llama.class).size() == 3, "nobody came"));
        test("llama_runs_dry", 260, h -> {
            Duel<MutantLlama> d = duel(h, MutantExtra.LLAMA.get(), 11);
            rooted(d.mutant);
            for (int i = 0; i < 3; i++) h.runAtTickTime(2 + i * 62, () -> { need(h, d.mutant.attack() != MutantLlama.DRY, "too soon"); d.mutant.queueAttack(MutantLlama.GOB); });
            h.succeedWhen(() -> need(h, d.mutant.attack() == MutantLlama.DRY && poke(d.mutant) == 17.5F, "attack " + d.mutant.attack()));
        });
        test("llama_coats", 20, h -> {
            Set<String> seen = new java.util.HashSet<>();
            for (int i = 0; i < 80; i++) seen.add(MutantExtra.LLAMA.get().create(h.getLevel()).skin());
            need(h, seen.size() == 4, "only " + seen);
            MutantLlama m = MutantExtra.LLAMA.get().create(h.getLevel()), copy = MutantExtra.LLAMA.get().create(h.getLevel());
            m.wear(3);
            copy.load(m.saveWithoutId(new net.minecraft.nbt.CompoundTag()));
            need(h, copy.skin().equals("_gray"), "not saved");
            h.succeed();
        });
        // ---- trader llama
        attack("trader_llama_lance", MutantExtra.TRADER_LLAMA, MutantTraderLlama.LANCE, 10, d -> {}, d -> need(d.helper, d.hurt(), "ran past"));
        attack("trader_llama_whirl", MutantExtra.TRADER_LLAMA, MutantTraderLlama.WHIRL, 3.4, d -> {}, d -> need(d.helper, d.hurt(), "missed"));
        attack("trader_llama_dye", MutantExtra.TRADER_LLAMA, MutantTraderLlama.DYE, 10, d -> rooted(d.mutant), d -> need(d.helper, d.hurt() && (d.prey.isOnFire() || d.prey.hasEffect(MobEffects.POISON) || d.prey.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)), "dye missed"));
        attack("trader_llama_bell", MutantExtra.TRADER_LLAMA, MutantTraderLlama.BELL, 6, d -> { rooted(d.mutant); d.mutant.setHealth(100); }, d -> need(d.helper, d.mutant.getHealth() >= 116 && d.mutant.hasEffect(MobEffects.DAMAGE_RESISTANCE) && d.prey.hasEffect(MobEffects.CONFUSION), "health " + d.mutant.getHealth()));
        test("trader_llama_catches_fire", 120, h -> {
            Duel<MutantTraderLlama> d = duel(h, MutantExtra.TRADER_LLAMA.get(), 12);
            float before = d.mutant.getHealth();
            d.mutant.hurt(h.getLevel().damageSources().mobAttack(d.prey), 10);
            float thick = before - d.mutant.getHealth();
            d.mutant.hurt(h.getLevel().damageSources().inFire(), 20);
            h.runAtTickTime(6, () -> need(h, thick > 4 && thick < 7 && d.mutant.attack() == MutantTraderLlama.PANIC && poke(d.mutant) == 17.5F, "rug let through " + thick + ", attack " + d.mutant.attack()));
            h.runAtTickTime(100, () -> { need(h, d.mutant.attack() != MutantTraderLlama.PANIC && !d.mutant.isOnFire(), "burns on"); h.succeed(); });
        });
        // ---- wandering trader
        attack("wandering_trader_staff", MutantExtra.WANDERING_TRADER, MutantWanderingTrader.STAFF, 2.6, d -> {}, d -> need(d.helper, d.hurt(), "missed"));
        attack("wandering_trader_flasks", MutantExtra.WANDERING_TRADER, MutantWanderingTrader.FLASKS, 9, d -> rooted(d.mutant), d -> need(d.helper, d.hurt() && !d.prey.getActiveEffects().isEmpty(), "flasks missed"));
        attack("wandering_trader_vanish", MutantExtra.WANDERING_TRADER, MutantWanderingTrader.VANISH, 11, d -> rooted(d.mutant), d -> need(d.helper, d.hurt() && !d.mutant.isInvisible() && d.gap() < 6, "gap " + d.gap()));
        attack("wandering_trader_wares", MutantExtra.WANDERING_TRADER, MutantWanderingTrader.WARES, 9, d -> rooted(d.mutant), d -> need(d.helper, d.prey.getHealth() < 992, "health " + d.prey.getHealth()));
        test("wandering_trader_is_found", 60, h -> {
            Duel<MutantWanderingTrader> d = duel(h, MutantExtra.WANDERING_TRADER.get(), 11);
            d.mutant.queueAttack(MutantWanderingTrader.VANISH);
            h.runAtTickTime(28, () -> { need(h, d.mutant.isInvisible(), "still there"); poke(d.mutant); });
            h.runAtTickTime(33, () -> { need(h, d.mutant.attack() == MutantWanderingTrader.STUNNED && !d.mutant.isInvisible() && poke(d.mutant) == 17.5F, "attack " + d.mutant.attack()); h.succeed(); });
        });
        test("wandering_trader_drinks_milk", 110, h -> {
            Duel<MutantWanderingTrader> d = duel(h, MutantExtra.WANDERING_TRADER.get(), 12);
            rooted(d.mutant);
            d.mutant.setHealth(90);
            d.mutant.addEffect(new net.minecraft.world.effect.MobEffectInstance(MobEffects.WEAKNESS, 2000));
            h.succeedWhen(() -> need(h, d.mutant.getHealth() >= 120 && !d.mutant.hasEffect(MobEffects.WEAKNESS), "health " + d.mutant.getHealth()));
        });
        test("wandering_trader_spills_the_milk", 50, h -> {
            Duel<MutantWanderingTrader> d = duel(h, MutantExtra.WANDERING_TRADER.get(), 12);
            rooted(d.mutant);
            d.mutant.queueAttack(MutantWanderingTrader.MILK);
            h.runAtTickTime(16, () -> need(h, poke(d.mutant) == 17.5F && d.mutant.attack() == MutantWanderingTrader.MILK && poke(d.mutant) == 17.5F, "attack " + d.mutant.attack()));
            h.runAtTickTime(20, () -> { need(h, d.mutant.attack() == MutantWanderingTrader.STUNNED, "attack " + d.mutant.attack()); h.succeed(); });
        });
        test("wandering_trader_makes_a_deal", 160, h -> {
            Duel<MutantWanderingTrader> d = duel(h, MutantExtra.WANDERING_TRADER.get(), 12);
            rooted(d.mutant);
            h.spawnItem(Items.EMERALD, 12.5F, 2, 6);
            h.succeedWhen(() -> {
                var goods = h.getEntities(EntityType.ITEM, new BlockPos(10, 2, 8), 9);
                need(h, d.mutant.getTarget() == null && goods.size() == 1 && !goods.get(0).getItem().is(Items.EMERALD), "goods " + goods.size());
            });
        });
        test("traders_come_as_mutants", 60, h -> { // the way the game itself sends them
            for (BlockPos p : BlockPos.betweenClosed(1, 1, 1, 19, 1, 19)) h.setBlock(p, Blocks.GRASS_BLOCK);
            h.runAtTickTime(10, () -> {
                int[] came = new int[2];
                for (int k = 0; k < 2; k++) for (int i = 0; i < 400; i++) {
                    (k == 0 ? EntityType.WANDERING_TRADER : EntityType.TRADER_LLAMA).spawn(h.getLevel(), h.absolutePos(new BlockPos(10, 2, 10)), MobSpawnType.EVENT);
                    List<Mob> there = h.getLevel().getEntitiesOfClass(Mob.class, new AABB(h.absolutePos(new BlockPos(10, 2, 10))).inflate(12));
                    need(h, there.size() == 1, there.size() + " at once");
                    if (there.get(0) instanceof MutantMob) came[k]++;
                    there.get(0).discard();
                }
                need(h, came[0] > 30 && came[0] < 90 && came[1] > 10 && came[1] < 55, java.util.Arrays.toString(came));
                h.succeed();
            });
        });
        // ---- their trophies
        relic("dune_waterskin", MutantExtra.DUNE_WATERSKIN, false, 5, 4, w -> need(w.helper, w.lost() == 6 && w.prey.hasEffect(MobEffects.BLINDNESS), "lost " + w.lost()));
        relic("spit_gland", MutantExtra.SPIT_GLAND, false, 7, 14, w -> need(w.helper, w.lost() >= 4 && w.prey.hasEffect(MobEffects.WEAKNESS), "lost " + w.lost()));
        relic("caravan_lance", MutantExtra.CARAVAN_LANCE, false, 6, 4, w -> need(w.helper, w.lost() == 12, "lost " + w.lost()));
        relic("caravan_lance", MutantExtra.CARAVAN_LANCE, true, 10, 26, w -> need(w.helper, w.lost() >= 5, "lost " + w.lost()));
        relic("peddlers_lantern", MutantExtra.PEDDLERS_LANTERN, false, 10, 26, w -> need(w.helper, w.lost() >= 4 && !w.prey.getActiveEffects().isEmpty(), "lost " + w.lost()));
        test("caravan_trophies_work", 40, h -> {
            Player p = h.makeMockPlayer();
            p.moveTo(h.absoluteVec(new Vec3(10.5, 2, 6.5)));
            p.setYRot(0);
            p.setYHeadRot(0);
            p.setXRot(15);
            p.setShiftKeyDown(true);
            Mob husk = h.spawn(EntityType.HUSK, new BlockPos(16, 2, 16));
            husk.setTarget(p);
            p.setHealth(5);
            p.setSecondsOnFire(5);
            for (Item i : List.of(MutantExtra.DUNE_WATERSKIN.get(), MutantExtra.PEDDLERS_LANTERN.get(), MutantExtra.SPIT_GLAND.get())) { p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(i)); i.use(h.getLevel(), p, InteractionHand.MAIN_HAND); }
            need(h, p.getHealth() == 15 && !p.isOnFire(), "health " + p.getHealth());
            need(h, p.hasEffect(MobEffects.INVISIBILITY) && husk.getTarget() == null, "still seen");
            h.succeedWhen(() -> need(h, !h.getEntities(EntityType.AREA_EFFECT_CLOUD, new BlockPos(10, 2, 10), 9).isEmpty(), "no puddle"));
        });
        // ---- cat
        attack("cat_claw", MutantExtra.CAT, MutantCat.CLAW, 2.6, d -> {}, d -> need(d.helper, d.prey.getHealth() < 988, "health " + d.prey.getHealth()));
        attack("cat_pounce", MutantExtra.CAT, MutantCat.POUNCE, 9, d -> {}, d -> need(d.helper, d.hurt(), "landed elsewhere"));
        attack("cat_hiss", MutantExtra.CAT, MutantCat.HISS, 5, d -> rooted(d.mutant), d -> need(d.helper, d.gap() > 7 && d.prey.hasEffect(MobEffects.WEAKNESS), "only " + d.gap()));
        attack("cat_hairball", MutantExtra.CAT, MutantCat.HAIRBALL, 9, d -> rooted(d.mutant), d -> need(d.helper, d.hurt() && d.prey.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "hairball missed"));
        test("cat_has_lives_left", 200, h -> {
            MutantCat m = h.spawn(MutantExtra.CAT.get(), new BlockPos(10, 2, 10));
            var blow = h.getLevel().damageSources().playerAttack(h.makeMockPlayer());
            for (int i = 0; i < 3; i++) {
                int k = i;
                h.runAtTickTime(4 + i * 60, () -> {
                    need(h, m.lives() == 2 - k && m.isAlive(), "lives " + m.lives());
                    m.invulnerableTime = 0;
                    m.hurt(blow, 10000);
                });
                h.runAtTickTime(8 + i * 60, () -> need(h, k == 2 ? m.isDeadOrDying() : m.isAlive() && m.getHealth() == m.getMaxHealth() / 2 && m.attack() == MutantCat.RISE && poke(m) == 17.5F, "alive " + m.isAlive() + ", health " + m.getHealth() + ", attack " + m.attack()));
            }
            h.runAtTickTime(130, h::succeed);
        });
        test("cat_likes_fish", 60, h -> {
            Duel<MutantCat> d = duel(h, MutantExtra.CAT.get(), 12);
            rooted(d.mutant);
            h.spawnItem(Items.COD, 12.5F, 2, 6);
            h.succeedWhen(() -> need(h, d.mutant.attack() == MutantCat.SNACK && poke(d.mutant) == 17.5F && h.getEntities(EntityType.ITEM, new BlockPos(12, 2, 6), 4).isEmpty(), "attack " + d.mutant.attack()));
        });
        test("cat_scares_creepers", 110, h -> {
            MutantCat m = h.spawn(MutantExtra.CAT.get(), new BlockPos(10, 2, 10));
            rooted(m);
            Mob creeper = h.spawn(EntityType.CREEPER, new BlockPos(13, 2, 10));
            Mob prey = sturdy(h, EntityType.VILLAGER, new Vec3(14, 2, 10));
            creeper.setTarget(prey);
            h.runAtTickTime(90, () -> { need(h, creeper.isAlive() && creeper.getTarget() == null && creeper.distanceTo(m) > 5 && m.getTarget() == null, "gap " + creeper.distanceTo(m)); h.succeed(); });
        });
        test("cat_coats", 20, h -> {
            Set<String> seen = new java.util.HashSet<>();
            for (int i = 0; i < 80; i++) seen.add(MutantExtra.CAT.get().create(h.getLevel()).skin());
            need(h, seen.size() == 4, "only " + seen);
            MutantCat m = MutantExtra.CAT.get().create(h.getLevel()), copy = MutantExtra.CAT.get().create(h.getLevel());
            m.wear(3);
            copy.load(m.saveWithoutId(new net.minecraft.nbt.CompoundTag()));
            need(h, copy.skin().equals("_calico") && copy.lives() == 2, "not saved");
            h.succeed();
        });
        // ---- ocelot
        attack("ocelot_bite", MutantExtra.OCELOT, MutantOcelot.BITE, 2.6, d -> {}, d -> need(d.helper, d.hurt(), "missed"));
        attack("ocelot_slashes", MutantExtra.OCELOT, MutantOcelot.SLASHES, 8, d -> {}, d -> need(d.helper, d.prey.getHealth() < 984, "health " + d.prey.getHealth()));
        attack("ocelot_stalk", MutantExtra.OCELOT, MutantOcelot.STALK, 10, d -> {}, d -> need(d.helper, d.prey.getHealth() < 980 && !d.mutant.isInvisible(), "health " + d.prey.getHealth()));
        test("ocelot_rakes", 120, h -> {
            Duel<MutantOcelot> d = duel(h, MutantExtra.OCELOT.get(), 2.6);
            boolean[] held = {false};
            d.mutant.queueAttack(MutantOcelot.RAKE);
            h.succeedWhen(() -> {
                held[0] |= d.prey.getVehicle() == d.mutant;
                need(h, held[0] && d.prey.getVehicle() == null && d.prey.getHealth() < 975, "held " + held[0] + ", health " + d.prey.getHealth());
            });
        });
        test("ocelot_is_found", 60, h -> {
            Duel<MutantOcelot> d = duel(h, MutantExtra.OCELOT.get(), 13);
            d.mutant.queueAttack(MutantOcelot.STALK);
            h.runAtTickTime(16, () -> { need(h, d.mutant.isInvisible(), "still there"); poke(d.mutant); });
            h.runAtTickTime(20, () -> { need(h, d.mutant.attack() == MutantOcelot.SPOOKED && !d.mutant.isInvisible() && poke(d.mutant) == 17.5F, "attack " + d.mutant.attack()); h.succeed(); });
        });
        test("ocelot_is_spooked_by_a_hard_blow", 40, h -> {
            Duel<MutantOcelot> d = duel(h, MutantExtra.OCELOT.get(), 6);
            h.runAtTickTime(3, () -> { poke(d.mutant); need(h, d.mutant.attack() != MutantOcelot.SPOOKED, "by nothing"); d.mutant.invulnerableTime = 0; d.mutant.hurt(h.getLevel().damageSources().indirectMagic(d.prey, d.prey), 16); });
            h.runAtTickTime(24, () -> { need(h, d.mutant.attack() == MutantOcelot.SPOOKED && d.gap() > 8, "attack " + d.mutant.attack() + ", gap " + d.gap()); h.succeed(); });
        });
        // ---- parrot
        attack("parrot_peck", MutantExtra.PARROT, MutantParrot.PECK, 8, d -> {}, d -> need(d.helper, d.hurt(), "missed"));
        attack("parrot_plumes", MutantExtra.PARROT, MutantParrot.PLUMES, 9, d -> {}, d -> need(d.helper, d.hurt(), "plumes missed"));
        for (int role = 0; role < 3; role++) {
            int r = role;
            attack("parrot_mimics_" + List.of("creeper", "skeleton", "warden").get(role), MutantExtra.PARROT, MutantParrot.MIMIC, role == 0 ? 4 : 9, d -> d.mutant.rehearse(r), d -> need(d.helper, d.hurt(), "missed"));
        }
        test("parrot_chokes_on_a_cookie", 60, h -> {
            Duel<MutantParrot> d = duel(h, MutantExtra.PARROT.get(), 12);
            h.spawnItem(Items.COOKIE, 12.5F, 2, 6);
            h.succeedWhen(() -> need(h, d.mutant.attack() == MutantParrot.CHOKE && d.mutant.getHealth() < 110 && d.mutant.onGround() && poke(d.mutant) == 17.5F, "attack " + d.mutant.attack() + ", health " + d.mutant.getHealth()));
        });
        test("parrot_dances", 120, h -> {
            Duel<MutantParrot> d = duel(h, MutantExtra.PARROT.get(), 12);
            BlockPos at = new BlockPos(13, 2, 6);
            h.setBlock(at, Blocks.JUKEBOX);
            var box = (net.minecraft.world.level.block.entity.JukeboxBlockEntity) h.getBlockEntity(at);
            box.setFirstItem(new ItemStack(Items.MUSIC_DISC_CAT));
            boolean[] danced = {false};
            h.runAtTickTime(50, () -> { danced[0] = d.mutant.attack() == MutantParrot.DANCE && poke(d.mutant) == 17.5F; box.removeItem(0, 1); });
            h.runAtTickTime(60, () -> { need(h, danced[0] && d.mutant.attack() != MutantParrot.DANCE, "danced " + danced[0] + ", attack " + d.mutant.attack()); h.succeed(); });
        });
        // ---- bat
        attack("bat_bite", MutantExtra.BAT, MutantBat.BITE, 8, d -> d.mutant.setHealth(60), d -> need(d.helper, d.hurt() && d.mutant.getHealth() >= 70, "health " + d.mutant.getHealth()));
        attack("bat_screech", MutantExtra.BAT, MutantBat.SCREECH, 7, d -> {}, d -> need(d.helper, d.prey.getHealth() < 992 && d.prey.hasEffect(MobEffects.DARKNESS), "health " + d.prey.getHealth()));
        attack("bat_swarm", MutantExtra.BAT, MutantBat.SWARM, 10, d -> {}, d -> need(d.helper, d.prey.getHealth() < 993, "health " + d.prey.getHealth()));
        attack("bat_swoop", MutantExtra.BAT, MutantBat.SWOOP, 9, d -> {}, d -> need(d.helper, d.hurt(), "missed"));
        test("bat_finds_the_wall", 120, h -> {
            for (BlockPos p : BlockPos.betweenClosed(3, 2, 15, 18, 9, 15)) h.setBlock(p, Blocks.STONE);
            Duel<MutantBat> d = duel(h, MutantExtra.BAT.get(), 9);
            d.mutant.queueAttack(MutantBat.SWOOP);
            h.runAtTickTime(16, () -> d.prey.teleportTo(d.prey.getX() + 7, d.prey.getY(), d.prey.getZ() - 8));
            h.succeedWhen(() -> need(h, d.mutant.attack() == MutantBat.STUNNED && poke(d.mutant) == 17.5F, "attack " + d.mutant.attack()));
        });
        test("bat_can_be_outshouted", 60, h -> {
            Duel<MutantBat> d = duel(h, MutantExtra.BAT.get(), 12);
            d.mutant.queueAttack(MutantBat.SCREECH);
            h.runAtTickTime(8, () -> { poke(d.mutant); need(h, d.mutant.attack() == MutantBat.SCREECH, "attack " + d.mutant.attack()); poke(d.mutant); });
            h.runAtTickTime(30, () -> { need(h, d.mutant.attack() == MutantBat.STUNNED && d.mutant.onGround() && !d.hurt(), "attack " + d.mutant.attack()); h.succeed(); });
        });
        // ---- mooshroom
        attack("mooshroom_gore", MutantExtra.MOOSHROOM, MutantMooshroom.GORE, 3, d -> {}, d -> need(d.helper, d.hurt(), "missed"));
        attack("mooshroom_spores", MutantExtra.MOOSHROOM, MutantMooshroom.SPORES, 6, d -> { rooted(d.mutant); d.mutant.setBrown(false); }, d -> need(d.helper, d.prey.getHealth() < 992 && d.prey.hasEffect(MobEffects.POISON), "health " + d.prey.getHealth()));
        attack("mooshroom_brown_spores", MutantExtra.MOOSHROOM, MutantMooshroom.SPORES, 6, d -> { rooted(d.mutant); d.mutant.setBrown(true); }, d -> need(d.helper, d.hurt() && !d.prey.hasEffect(MobEffects.POISON) && !d.prey.getActiveEffects().isEmpty(), "health " + d.prey.getHealth()));
        attack("mooshroom_lob", MutantExtra.MOOSHROOM, MutantMooshroom.LOB, 11, d -> rooted(d.mutant), d -> need(d.helper, d.hurt() && d.prey.hasEffect(MobEffects.CONFUSION), "missed"));
        attack("mooshroom_ring", MutantExtra.MOOSHROOM, MutantMooshroom.RING, 5, d -> rooted(d.mutant), d -> need(d.helper, d.hurt() && d.prey.getY() > d.mutant.getY() + 1, "not thrown"));
        test("mooshroom_feasts_on_itself", 90, h -> {
            Duel<MutantMooshroom> d = duel(h, MutantExtra.MOOSHROOM.get(), 12);
            rooted(d.mutant);
            d.mutant.setHealth(100);
            h.succeedWhen(() -> need(h, d.mutant.getHealth() >= 140, "health " + d.mutant.getHealth()));
        });
        test("mooshroom_is_shorn", 40, h -> {
            Duel<MutantMooshroom> d = duel(h, MutantExtra.MOOSHROOM.get(), 12);
            rooted(d.mutant);
            d.mutant.setHealth(100);
            Player p = h.makeMockPlayer();
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.SHEARS));
            h.runAtTickTime(2, () -> p.interactOn(d.mutant, InteractionHand.MAIN_HAND));
            h.runAtTickTime(6, () -> {
                need(h, d.mutant.isBare() && d.mutant.attack() == MutantMooshroom.STUNNED && poke(d.mutant) == 17.5F && !d.mutant.isShearable(new ItemStack(Items.SHEARS), h.getLevel(), d.mutant.blockPosition()), "bare " + d.mutant.isBare() + ", attack " + d.mutant.attack());
                need(h, h.getEntities(EntityType.ITEM, new BlockPos(10, 3, 5), 5).size() > 0, "no mushrooms");
                MutantMooshroom copy = MutantExtra.MOOSHROOM.get().create(h.getLevel());
                copy.load(d.mutant.saveWithoutId(new net.minecraft.nbt.CompoundTag()));
                need(h, copy.isBare(), "not saved");
                h.succeed();
            });
        });
        test("mooshroom_changes_color", 20, h -> {
            MutantMooshroom m = h.spawn(MutantExtra.MOOSHROOM.get(), new BlockPos(10, 2, 10));
            m.setBrown(false);
            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(h.getLevel());
            for (int i = 0; i < 3; i++) m.thunderHit(h.getLevel(), bolt);
            need(h, m.skin().equals("_brown") && m.getHealth() == m.getMaxHealth(), "skin " + m.skin());
            m.thunderHit(h.getLevel(), EntityType.LIGHTNING_BOLT.create(h.getLevel()));
            need(h, m.skin().isEmpty(), "stays brown");
            h.succeed();
        });
        test("village_cats_come_as_mutants", 20, h -> { // the way the game itself sends them, which is not the usual one
            for (BlockPos p : BlockPos.betweenClosed(1, 1, 1, 19, 1, 19)) h.setBlock(p, Blocks.GRASS_BLOCK);
            h.runAtTickTime(10, () -> {
                int came = 0;
                try {
                    var spawn = net.minecraft.world.entity.npc.CatSpawner.class.getDeclaredMethod("spawnCat", BlockPos.class, net.minecraft.server.level.ServerLevel.class);
                    spawn.setAccessible(true);
                    for (int i = 0; i < 400; i++) {
                        spawn.invoke(new net.minecraft.world.entity.npc.CatSpawner(), h.absolutePos(new BlockPos(10, 2, 10)), h.getLevel());
                        List<Mob> there = h.getLevel().getEntitiesOfClass(Mob.class, new AABB(h.absolutePos(new BlockPos(10, 2, 10))).inflate(12));
                        need(h, there.size() == 1, there.size() + " at once");
                        if (there.get(0) instanceof MutantCat) came++;
                        there.get(0).discard();
                    }
                } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
                need(h, came > 8 && came < 60, "came " + came);
                h.succeed();
            });
        });
        // ---- their trophies
        relic("ninth_bell", MutantExtra.NINTH_BELL, false, 5, 8, w -> need(w.helper, w.lost() == 4 && w.prey.distanceTo(w.player) > 6 && w.prey.hasEffect(MobEffects.WEAKNESS), "lost " + w.lost()));
        relic("stalkers_claw", MutantExtra.STALKERS_CLAW, false, 4, 4, w -> need(w.helper, w.lost() == 15, "lost " + w.lost()));
        relic("mimic_crest", MutantExtra.MIMIC_CREST, false, 7, 12, w -> need(w.helper, w.lost() >= 4, "lost " + w.lost()));
        relic("mimic_crest", MutantExtra.MIMIC_CREST, true, 4, 10, w -> need(w.helper, w.lost() == 11 && w.prey.distanceTo(w.player) > 5, "lost " + w.lost()));
        relic("echo_wing", MutantExtra.ECHO_WING, false, 10, 45, w -> need(w.helper, w.lost() >= 4, "lost " + w.lost()));
        relic("echo_wing", MutantExtra.ECHO_WING, true, 10, 3, w -> need(w.helper, w.prey.hasEffect(MobEffects.GLOWING) && w.prey.hasEffect(MobEffects.DARKNESS) && w.player.hasEffect(MobEffects.SLOW_FALLING), "not heard"));
        relic("spore_staff", MutantExtra.SPORE_STAFF, false, 7, 14, w -> need(w.helper, w.lost() >= 9 && w.prey.getY() > w.player.getY() + 1, "at " + w.prey.getY()));
        test("wild_trophies_work", 20, h -> {
            Player p = h.makeMockPlayer();
            p.moveTo(h.absoluteVec(new Vec3(10.5, 2, 10.5)));
            Mob husk = h.spawn(EntityType.HUSK, new BlockPos(15, 2, 15));
            p.setShiftKeyDown(true);
            p.setHealth(5);
            p.addEffect(new net.minecraft.world.effect.MobEffectInstance(MobEffects.POISON, 200));
            for (Item i : List.of(MutantExtra.SPORE_STAFF.get(), MutantExtra.NINTH_BELL.get(), MutantExtra.STALKERS_CLAW.get())) { p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(i)); i.use(h.getLevel(), p, InteractionHand.MAIN_HAND); }
            need(h, p.getHealth() == 13 && !p.hasEffect(MobEffects.POISON), "health " + p.getHealth());
            need(h, p.hasEffect(MobEffects.DAMAGE_RESISTANCE) && p.hasEffect(MobEffects.REGENERATION) && p.hasEffect(MobEffects.NIGHT_VISION) && p.hasEffect(MobEffects.DAMAGE_BOOST) && husk.hasEffect(MobEffects.GLOWING), "no effect");
            h.succeed();
        });
        test("mutants_come_in_caves", 20, h -> { // not up on the surface above them
            for (BlockPos p : BlockPos.betweenClosed(1, 9, 1, 19, 9, 19)) h.setBlock(p, Blocks.STONE);
            h.runAtTickTime(10, () -> {
                int bats = 0, spiders = 0;
                for (int i = 0; i < 2400; i++) {
                    boolean bat = i % 2 == 0;
                    Mob one = (bat ? EntityType.BAT : EntityType.CAVE_SPIDER).create(h.getLevel());
                    one.moveTo(h.absoluteVec(new Vec3(10.5, 2, 10.5)));
                    ForgeEventFactory.onFinalizeSpawn(one, h.getLevel(), h.getLevel().getCurrentDifficultyAt(one.blockPosition()), bat ? MobSpawnType.NATURAL : MobSpawnType.SPAWNER, null, null);
                    for (MutantMob m : h.getLevel().getEntitiesOfClass(MutantMob.class, new AABB(h.absolutePos(BlockPos.ZERO)).expandTowards(20, 16, 20))) {
                        need(h, m.getY() < h.absolutePos(new BlockPos(0, 8, 0)).getY(), "on the roof");
                        if (m instanceof MutantBat) bats++;
                        if (m instanceof MutantCaveSpider) spiders++;
                        m.discard();
                    }
                }
                need(h, bats > 3 && bats < 40 && spiders > 10 && spiders < 60, "came " + bats + ", " + spiders);
                h.succeed();
            });
        });
        // ---- allay
        attack("allay_throw", MutantExtra.ALLAY, MutantAllay.THROW, 9, d -> {}, d -> need(d.helper, d.hurt(), "chests missed"));
        attack("allay_gather", MutantExtra.ALLAY, MutantAllay.GATHER, 9, d -> {}, d -> need(d.helper, d.hurt(), "health " + d.prey.getHealth()));
        attack("allay_song", MutantExtra.ALLAY, MutantAllay.SONG, 10, d -> {}, d -> need(d.helper, d.prey.getHealth() < 991, "health " + d.prey.getHealth()));
        test("allay_snatches", 80, h -> {
            Duel<MutantAllay> d = duel(h, MutantExtra.ALLAY.get(), 8);
            d.prey.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND_SWORD));
            d.mutant.queueAttack(MutantAllay.SNATCH);
            h.succeedWhen(() -> need(h, d.hurt() && d.prey.getMainHandItem().isEmpty() && d.near(ItemEntity.class).stream().anyMatch(i -> i.getItem().is(Items.DIAMOND_SWORD)), "still holds " + d.prey.getMainHandItem()));
        });
        test("allay_dances_for_a_shard", 60, h -> {
            Duel<MutantAllay> d = duel(h, MutantExtra.ALLAY.get(), 12);
            h.spawnItem(Items.AMETHYST_SHARD, 12.5F, 2, 6);
            h.succeedWhen(() -> need(h, d.mutant.attack() == MutantAllay.DANCE && poke(d.mutant) == 17.5F && d.near(Allay.class).size() == 1 && d.near(ItemEntity.class).isEmpty(), "attack " + d.mutant.attack()));
        });
        // ---- sniffer
        attack("sniffer_butt", MutantExtra.SNIFFER, MutantSniffer.BUTT, 3.4, d -> {}, d -> need(d.helper, d.hurt(), "missed"));
        attack("sniffer_clods", MutantExtra.SNIFFER, MutantSniffer.CLODS, 12, d -> rooted(d.mutant), d -> need(d.helper, d.hurt(), "clods missed"));
        attack("sniffer_sow", MutantExtra.SNIFFER, MutantSniffer.SOW, 5, d -> rooted(d.mutant), d -> need(d.helper, d.hurt() && (d.prey.isOnFire() || d.prey.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)), "nothing grew there"));
        attack("sniffer_flop", MutantExtra.SNIFFER, MutantSniffer.FLOP, 9, d -> {}, d -> need(d.helper, d.hurt(), "landed elsewhere"));
        test("sniffer_sneezes", 90, h -> {
            Duel<MutantSniffer> d = duel(h, MutantExtra.SNIFFER.get(), 9);
            rooted(d.mutant);
            double[] closest = {d.gap()};
            d.mutant.queueAttack(MutantSniffer.SNEEZE);
            h.succeedWhen(() -> {
                closest[0] = Math.min(closest[0], d.gap());
                need(h, closest[0] < 5.5 && d.hurt() && d.gap() > closest[0] + 4, "from " + closest[0] + " to " + d.gap());
            });
        });
        test("sniffer_digs_for_seeds", 260, h -> {
            Duel<MutantSniffer> d = duel(h, MutantExtra.SNIFFER.get(), 13);
            rooted(d.mutant);
            h.spawnItem(Items.TORCHFLOWER_SEEDS, 11.5F, 2, 10.5F); // half way, so a leap to the prey does not take it out of reach
            boolean[] soft = {false};
            h.succeedWhen(() -> {
                if (!soft[0] && d.mutant.attack() == MutantSniffer.DIG) soft[0] = poke(d.mutant) == 17.5F && d.near(ItemEntity.class).isEmpty();
                need(h, soft[0] && d.near(ItemEntity.class).stream().anyMatch(i -> i.getItem().is(Items.TORCHFLOWER) || i.getItem().is(Items.PITCHER_PLANT)), "soft " + soft[0]);
            });
        });
        // ---- cave spider
        attack("cave_spider_bite", MutantExtra.CAVE_SPIDER, MutantCaveSpider.BITE, 2.4, d -> {}, d -> need(d.helper, d.hurt() && d.prey.hasEffect(MobEffects.POISON), "missed"));
        attack("cave_spider_flurry", MutantExtra.CAVE_SPIDER, MutantCaveSpider.FLURRY, 6, d -> {}, d -> need(d.helper, d.prey.getHealth() < 986 && d.prey.hasEffect(MobEffects.POISON) && d.prey.getEffect(MobEffects.POISON).getAmplifier() > 0, "health " + d.prey.getHealth()));
        attack("cave_spider_venom", MutantExtra.CAVE_SPIDER, MutantCaveSpider.VENOM, 9, d -> rooted(d.mutant), d -> need(d.helper, d.hurt() && d.prey.hasEffect(MobEffects.POISON), "missed"));
        attack("cave_spider_quills", MutantExtra.CAVE_SPIDER, MutantCaveSpider.QUILLS, 3.5, d -> rooted(d.mutant), d -> need(d.helper, d.hurt() && d.prey.hasEffect(MobEffects.POISON), "missed"));
        attack("cave_spider_drop", MutantExtra.CAVE_SPIDER, MutantCaveSpider.DROP, 7, d -> {}, d -> need(d.helper, d.prey.getHealth() < 988, "health " + d.prey.getHealth()));
        test("cave_spider_falls_off_its_thread", 60, h -> {
            Duel<MutantCaveSpider> d = duel(h, MutantExtra.CAVE_SPIDER.get(), 8);
            d.mutant.queueAttack(MutantCaveSpider.DROP);
            h.runAtTickTime(28, () -> { need(h, d.mutant.getY() > d.prey.getY() + 3 && d.mutant.attack() == MutantCaveSpider.DROP, "height " + (d.mutant.getY() - d.prey.getY())); poke(d.mutant); });
            h.runAtTickTime(50, () -> { need(h, d.mutant.attack() == MutantCaveSpider.STUNNED && d.mutant.onGround() && poke(d.mutant) == 17.5F && !d.hurt(), "attack " + d.mutant.attack()); h.succeed(); });
        });
        test("cave_spider_venom_builds_up", 10, h -> {
            Mob cow = sturdy(h, EntityType.COW, new Vec3(10, 2, 10));
            var m = h.spawn(MutantExtra.CAVE_SPIDER.get(), new BlockPos(5, 2, 5));
            for (int i = 0; i < 6; i++) {
                Shard dart = new Shard(MutantExtra.VENOM.get(), h.getLevel(), m);
                dart.setPos(cow.getX() - 1.5, cow.getY() + 0.7, cow.getZ());
                dart.shoot(1, 0, 0, 1.5F, 0);
                h.getLevel().addFreshEntity(dart);
                cow.invulnerableTime = 0;
                for (int t = 0; t < 4 && dart.isAlive(); t++) dart.tick();
            }
            need(h, cow.hasEffect(MobEffects.POISON) && cow.getEffect(MobEffects.POISON).getAmplifier() == 3, "effects " + cow.getActiveEffects());
            m.addEffect(new net.minecraft.world.effect.MobEffectInstance(MobEffects.POISON, 100));
            need(h, !m.hasEffect(MobEffects.POISON), "poisoned itself");
            h.succeed();
        });
        // ---- vex
        attack("vex_slash", MutantExtra.VEX, MutantVex.SLASH, 3, d -> {}, d -> need(d.helper, d.prey.getHealth() < 978, "health " + d.prey.getHealth()));
        attack("vex_blades", MutantExtra.VEX, MutantVex.BLADES, 10, d -> {}, d -> need(d.helper, d.prey.getHealth() < 988, "health " + d.prey.getHealth()));
        attack("vex_sink", MutantExtra.VEX, MutantVex.SINK, 9, d -> {}, d -> need(d.helper, d.hurt() && d.prey.getY() > d.helper.absolutePos(new BlockPos(0, 2, 0)).getY() + 0.5, "health " + d.prey.getHealth()));
        test("vex_goes_through_walls", 60, h -> {
            for (BlockPos p : BlockPos.betweenClosed(1, 2, 10, 19, 9, 11)) h.setBlock(p, Blocks.OBSIDIAN);
            Duel<MutantVex> d = duel(h, MutantExtra.VEX.get(), 10);
            d.mutant.queueAttack(MutantVex.LUNGE);
            h.succeedWhen(() -> need(h, d.hurt() && d.mutant.getHealth() == d.mutant.getMaxHealth(), "stuck at " + d.mutant.getZ()));
        });
        test("vex_calls_the_others", 60, h -> {
            Duel<MutantVex> d = duel(h, MutantExtra.VEX.get(), 9);
            d.mutant.queueAttack(MutantVex.CALL);
            h.succeedWhen(() -> need(h, d.near(Vex.class).size() == 3 && d.near(Vex.class).stream().allMatch(v -> v.getTarget() == d.prey && d.mutant.isAlliedTo(v)), "only " + d.near(Vex.class).size()));
        });
        test("vex_bounces_off_a_shield", 60, h -> {
            MutantVex m = h.spawn(MutantExtra.VEX.get(), new BlockPos(10, 2, 5));
            m.setTarget(shieldBearer(h, new Vec3(10.5, 2, 13)));
            m.queueAttack(MutantVex.LUNGE);
            h.succeedWhen(() -> need(h, m.attack() == MutantVex.STUNNED && m.onGround() && poke(m) == 17.5F, "attack " + m.attack()));
        });
        test("odd_ones_come_as_mutants", 20, h -> {
            for (BlockPos p : BlockPos.betweenClosed(1, 1, 1, 19, 1, 19)) h.setBlock(p, Blocks.GRASS_BLOCK);
            h.runAtTickTime(10, () -> {
                int allays = swaps(h, EntityType.ALLAY, MutantExtra.ALLAY.get(), MobSpawnType.STRUCTURE, 200, true), spiders = swaps(h, EntityType.CAVE_SPIDER, MutantExtra.CAVE_SPIDER.get(), MobSpawnType.SPAWNER, 800, true), vexes = swaps(h, EntityType.VEX, MutantExtra.VEX.get(), MobSpawnType.MOB_SUMMONED, 800, true);
                need(h, allays > 15 && allays < 75 && spiders > 4 && spiders < 45 && vexes > 4 && vexes < 45, "came " + allays + ", " + spiders + ", " + vexes);
                need(h, swaps(h, EntityType.VEX, MutantExtra.VEX.get(), MobSpawnType.COMMAND, 100, true) == 0, "came by command");
                h.succeed();
            });
        });
        // ---- their trophies
        relic("gatherers_chime", MutantExtra.GATHERERS_CHIME, false, 10, 45, w -> need(w.helper, w.lost() >= 4, "lost " + w.lost()));
        relic("primeval_seed", MutantExtra.PRIMEVAL_SEED, false, 7, 14, w -> need(w.helper, w.lost() >= 9 && w.prey.isOnFire(), "lost " + w.lost()));
        relic("venom_fang", MutantExtra.VENOM_FANG, false, 7, 12, w -> need(w.helper, w.lost() >= 4 && w.prey.hasEffect(MobEffects.POISON), "lost " + w.lost()));
        relic("venom_fang", MutantExtra.VENOM_FANG, true, 5, 3, w -> need(w.helper, w.lost() >= 4 && w.prey.hasEffect(MobEffects.POISON) && w.prey.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "lost " + w.lost()));
        relic("vexing_blade", MutantExtra.VEXING_BLADE, false, 10, 45, w -> need(w.helper, w.lost() >= 5, "lost " + w.lost()));
        test("vexing_blade_steps_through_walls", 20, h -> {
            for (BlockPos p : BlockPos.betweenClosed(1, 2, 8, 19, 9, 10)) h.setBlock(p, Blocks.OBSIDIAN);
            Player p = h.makeMockPlayer();
            p.moveTo(h.absoluteVec(new Vec3(10.5, 2, 6.5)));
            p.setYRot(0);
            p.setShiftKeyDown(true);
            ItemStack blade = new ItemStack(MutantExtra.VEXING_BLADE.get());
            p.setItemInHand(InteractionHand.MAIN_HAND, blade);
            blade.getItem().use(h.getLevel(), p, InteractionHand.MAIN_HAND);
            need(h, p.getZ() > h.absoluteVec(new Vec3(0, 0, 11)).z && h.getLevel().noCollision(p), "at " + (p.getZ() - h.absoluteVec(Vec3.ZERO).z));
            h.succeed();
        });
        test("gatherers_chime_and_primeval_seed_help", 20, h -> {
            Player p = h.makeMockPlayer();
            p.moveTo(h.absoluteVec(new Vec3(10.5, 2, 10.5)));
            p.setShiftKeyDown(true);
            ItemEntity far = h.spawnItem(Items.DIAMOND, 17.5F, 2, 17.5F);
            h.setBlock(new BlockPos(11, 1, 10), Blocks.FARMLAND);
            h.setBlock(new BlockPos(11, 2, 10), Blocks.WHEAT);
            for (Item i : List.of(MutantExtra.GATHERERS_CHIME.get(), MutantExtra.PRIMEVAL_SEED.get())) { p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(i)); i.use(h.getLevel(), p, InteractionHand.MAIN_HAND); }
            need(h, far.distanceTo(p) < 1 && p.hasEffect(MobEffects.REGENERATION), "gap " + far.distanceTo(p));
            need(h, h.getBlockState(new BlockPos(11, 2, 10)).getValue(net.minecraft.world.level.block.CropBlock.AGE) > 0, "did not grow");
            h.succeed();
        });
        // ---- illusioner
        attack("illusioner_slash", MutantExtra.ILLUSIONER, MutantIllusioner.SLASH, 2.4, d -> {}, d -> need(d.helper, d.hurt() && d.gap() > 3, "gap " + d.gap()));
        attack("illusioner_volley", MutantExtra.ILLUSIONER, MutantIllusioner.VOLLEY, 10, d -> {}, d -> need(d.helper, d.hurt(), "arrows missed"));
        attack("illusioner_rain", MutantExtra.ILLUSIONER, MutantIllusioner.RAIN, 10, d -> rooted(d.mutant), d -> need(d.helper, d.prey.getHealth() < 991, "health " + d.prey.getHealth()));
        attack("illusioner_dazzle", MutantExtra.ILLUSIONER, MutantIllusioner.DAZZLE, 9, d -> rooted(d.mutant), d -> need(d.helper, d.hurt() && d.prey.hasEffect(MobEffects.BLINDNESS), "saw it coming"));
        test("illusioner_is_found_out", 90, h -> {
            Duel<MutantIllusioner> d = duel(h, MutantExtra.ILLUSIONER.get(), 7);
            d.mutant.queueAttack(MutantIllusioner.MIRROR);
            h.runAtTickTime(26, () -> {
                List<MutantIllusioner> images = d.mutant.images();
                need(h, images.size() >= 3 && !d.mutant.isImage(), images.size() + " images");
                poke(images.get(0));
                need(h, images.get(0).isRemoved() && d.mutant.images().size() == images.size() - 1 && d.near(ItemEntity.class).isEmpty(), "still there");
                need(h, images.stream().noneMatch(Entity::shouldBeSaved) && d.mutant.shouldBeSaved(), "would be saved");
                poke(d.mutant);
            });
            h.runAtTickTime(30, () -> { need(h, d.mutant.images().isEmpty() && d.mutant.attack() == MutantIllusioner.STUNNED && poke(d.mutant) == 17.5F, "attack " + d.mutant.attack()); h.succeed(); });
        });
        test("illusioner_lands_in_sight", 40, h -> {
            for (BlockPos p : BlockPos.betweenClosed(1, 2, 13, 19, 7, 13)) h.setBlock(p, Blocks.STONE);
            MutantIllusioner m = h.spawn(MutantExtra.ILLUSIONER.get(), new BlockPos(10, 2, 4));
            Mob prey = sturdy(h, EntityType.HUSK, new Vec3(10.5, 2, 10.5));
            m.setTarget(prey);
            m.queueAttack(MutantIllusioner.MIRROR);
            h.runAtTickTime(21, () -> {
                List<MutantIllusioner> all = new ArrayList<>(m.images());
                need(h, !all.isEmpty(), "alone");
                all.add(m);
                all.forEach(one -> need(h, one.hasLineOfSight(prey), "behind the wall at " + h.relativeVec(one.position())));
                h.succeed();
            });
        });
        test("illusions_are_harmless_and_end", 460, h -> {
            Duel<MutantIllusioner> d = duel(h, MutantExtra.ILLUSIONER.get(), 7);
            d.mutant.queueAttack(MutantIllusioner.MIRROR);
            int[] counted = {0};
            h.runAtTickTime(24, () -> {
                counted[0] = d.mutant.images().size();
                d.mutant.setNoAi(true);
                d.prey.setHealth(1000);
            });
            h.runAtTickTime(200, () -> need(h, counted[0] >= 3 && d.mutant.images().size() == counted[0] && d.prey.getHealth() > 984, "images " + d.mutant.images().size() + ", health " + d.prey.getHealth()));
            h.runAtTickTime(445, () -> { need(h, d.mutant.images().isEmpty() && d.mutant.isAlive(), "last forever"); h.succeed(); });
        });
        // ---- giant
        attack("giant_stomp", MutantExtra.GIANT, MutantGiant.STOMP, 4, d -> {}, d -> need(d.helper, d.hurt(), "stomp missed"));
        attack("giant_smash", MutantExtra.GIANT, MutantGiant.SMASH, 8, d -> rooted(d.mutant), d -> need(d.helper, d.hurt() && d.prey.getY() > d.mutant.getY() + 1.5, "smash missed"));
        attack("giant_hurls_a_tree", MutantExtra.GIANT, MutantGiant.HURL, 13, d -> rooted(d.mutant), d -> need(d.helper, d.hurt(), "tree missed"));
        attack("giant_roar", MutantExtra.GIANT, MutantGiant.ROAR, 8, d -> { rooted(d.mutant); d.mutant.setHealth(300); }, d -> need(d.helper, d.prey.hasEffect(MobEffects.WEAKNESS) && d.near(Zombie.class).size() == 3, "zombies " + d.near(Zombie.class).size()));
        test("giant_grabs_and_throws", 130, h -> {
            Duel<MutantGiant> d = duel(h, MutantExtra.GIANT.get(), 4.5);
            boolean[] held = {false};
            d.mutant.queueAttack(MutantGiant.GRAB);
            h.succeedWhen(() -> {
                held[0] |= d.prey.getVehicle() == d.mutant && d.prey.getY() > d.mutant.getY() + 3;
                need(h, held[0] && d.prey.getVehicle() == null && d.prey.getHealth() < 980 && d.gap() > 6, "held " + held[0] + ", gap " + d.gap());
            });
        });
        test("giant_falls_to_its_knees", 40, h -> {
            Duel<MutantGiant> d = duel(h, MutantExtra.GIANT.get(), 5);
            rooted(d.mutant);
            var kick = h.getLevel().damageSources().mobAttack(d.prey);
            h.runAtTickTime(4, () -> { for (int i = 0; i < 2; i++) { d.mutant.invulnerableTime = 0; d.mutant.hurt(kick, 20); } });
            h.runAtTickTime(6, () -> need(h, d.mutant.attack() != MutantGiant.KNEEL, "too early, " + d.mutant.getHealth()));
            h.runAtTickTime(8, () -> { d.mutant.invulnerableTime = 0; d.mutant.hurt(kick, 20); });
            h.runAtTickTime(12, () -> { need(h, d.mutant.attack() == MutantGiant.KNEEL && poke(d.mutant) == 17.5F, "attack " + d.mutant.attack() + ", health " + d.mutant.getHealth()); h.succeed(); });
        });
        test("giant_walks_through_leaves", 160, h -> {
            for (BlockPos p : BlockPos.betweenClosed(1, 2, 11, 19, 10, 12)) h.setBlock(p, Blocks.OAK_LEAVES.defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true));
            Duel<MutantGiant> d = duel(h, MutantExtra.GIANT.get(), 12);
            h.succeedWhen(() -> need(h, d.mutant.getZ() > h.absoluteVec(new Vec3(0, 0, 11.5)).z, "stuck at " + (d.mutant.getZ() - h.absoluteVec(Vec3.ZERO).z)));
        });
        // ---- elder guardian
        attack("elder_guardian_beams", MutantExtra.ELDER_GUARDIAN, MutantElderGuardian.BEAM, 11, d -> flood(d.helper), d -> need(d.helper, d.prey.getHealth() <= 980, "health " + d.prey.getHealth()));
        attack("elder_guardian_prisms", MutantExtra.ELDER_GUARDIAN, MutantElderGuardian.PRISMS, 11, d -> flood(d.helper), d -> need(d.helper, d.prey.getHealth() < 989, "health " + d.prey.getHealth()));
        attack("elder_guardian_ram", MutantExtra.ELDER_GUARDIAN, MutantElderGuardian.RAM, 10, d -> flood(d.helper), d -> need(d.helper, d.hurt(), "went past"));
        attack("elder_guardian_judgement", MutantExtra.ELDER_GUARDIAN, MutantElderGuardian.JUDGEMENT, 12, d -> flood(d.helper), d -> need(d.helper, d.hurt() && d.prey.hasEffect(MobEffects.DIG_SLOWDOWN), "not guilty"));
        test("elder_guardian_maelstrom", 110, h -> {
            Duel<MutantElderGuardian> d = duel(h, MutantExtra.ELDER_GUARDIAN.get(), 11);
            flood(h);
            double[] closest = {d.gap()};
            d.mutant.queueAttack(MutantElderGuardian.MAELSTROM);
            h.succeedWhen(() -> {
                closest[0] = Math.min(closest[0], d.gap());
                need(h, closest[0] < 6 && d.prey.getHealth() < 985 && d.gap() > closest[0] + 2, "from " + closest[0] + " to " + d.gap());
            });
        });
        test("elder_guardian_calls", 60, h -> {
            Duel<MutantElderGuardian> d = duel(h, MutantExtra.ELDER_GUARDIAN.get(), 9);
            flood(h);
            d.mutant.queueAttack(MutantElderGuardian.CALL);
            h.succeedWhen(() -> need(h, d.near(Guardian.class).size() == 2, d.near(Guardian.class).size() + " came"));
        });
        test("elder_guardian_loses_its_plates", 40, h -> {
            flood(h);
            MutantElderGuardian m = h.spawn(MutantExtra.ELDER_GUARDIAN.get(), new BlockPos(10, 4, 10));
            m.setNoAi(true);
            var shot = h.getLevel().damageSources().magic();
            float[] first = {0};
            h.runAtTickTime(2, () -> {
                for (int i = 0; i < 4; i++) {
                    m.invulnerableTime = 0;
                    float before = m.getHealth();
                    m.hurt(shot, 20);
                    if (i == 0) first[0] = before - m.getHealth();
                    need(h, m.plates() == 3 - i, "plates " + m.plates());
                }
                need(h, Math.abs(first[0] - 8) < 0.1, "first " + first[0]);
                MutantElderGuardian copy = MutantExtra.ELDER_GUARDIAN.get().create(h.getLevel());
                copy.load(m.saveWithoutId(new net.minecraft.nbt.CompoundTag()));
                need(h, copy.plates() == 0, "not saved");
                m.setNoAi(false);
            });
            h.runAtTickTime(8, () -> {
                m.invulnerableTime = 0;
                float before = m.getHealth();
                m.hurt(shot, 10);
                need(h, m.attack() == MutantElderGuardian.STUN && Math.abs(before - m.getHealth() - 15) < 0.1, "attack " + m.attack() + ", lost " + (before - m.getHealth()));
                h.succeed();
            });
        });
        test("elder_guardian_mends", 300, h -> {
            flood(h);
            MutantElderGuardian m = h.spawn(MutantExtra.ELDER_GUARDIAN.get(), new BlockPos(10, 4, 10));
            m.hurt(h.getLevel().damageSources().magic(), 20);
            need(h, m.plates() == 3, "plates " + m.plates());
            h.runAtTickTime(200, () -> need(h, m.plates() == 3, "too early"));
            h.succeedWhen(() -> need(h, m.plates() == 4, "plates " + m.plates()));
        });
        test("elder_guardians_come_as_mutants", 20, h -> h.runAtTickTime(10, () -> {
            flood(h);
            int came = swaps(h, EntityType.ELDER_GUARDIAN, MutantExtra.ELDER_GUARDIAN.get(), MobSpawnType.STRUCTURE, 200, true);
            need(h, came > 15 && came < 75, "came " + came);
            h.succeed();
        }));
        // ---- their trophies
        relic("mirage_glass", MutantExtra.MIRAGE_GLASS, false, 10, 30, w -> need(w.helper, w.lost() >= 5, "lost " + w.lost()));
        relic("mirage_glass", MutantExtra.MIRAGE_GLASS, true, 7, 3, w -> need(w.helper, w.prey.hasEffect(MobEffects.BLINDNESS) && w.prey.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "no flash"));
        relic("colossus_knuckle", MutantExtra.COLOSSUS_KNUCKLE, false, 5, 6, w -> need(w.helper, w.lost() == 13 && w.prey.getY() > w.player.getY() + 1.5, "lost " + w.lost()));
        relic("colossus_knuckle", MutantExtra.COLOSSUS_KNUCKLE, true, 10, 32, w -> need(w.helper, w.lost() >= 14, "lost " + w.lost()));
        relic("elders_prism", MutantExtra.ELDERS_PRISM, false, 11, 50, w -> need(w.helper, w.lost() >= 6, "lost " + w.lost()));
        relic("elders_prism", MutantExtra.ELDERS_PRISM, true, 9, 3, w -> need(w.helper, w.lost() == 8 && w.prey.hasEffect(MobEffects.DIG_SLOWDOWN), "lost " + w.lost()));
        // ---- warden
        attack("warden_claw", MutantExtra.WARDEN, MutantWarden.CLAW, 3, d -> rooted(d.mutant), d -> need(d.helper, d.hurt(), "claws missed"));
        attack("warden_slam", MutantExtra.WARDEN, MutantWarden.SLAM, 9, d -> rooted(d.mutant), d -> need(d.helper, d.hurt() && d.prey.hasEffect(MobEffects.DARKNESS), "spikes missed"));
        attack("warden_rings", MutantExtra.WARDEN, MutantWarden.RINGS, 8, d -> rooted(d.mutant), d -> need(d.helper, d.prey.getHealth() < 975, "health " + d.prey.getHealth()));
        attack("warden_souls", MutantExtra.WARDEN, MutantWarden.SOULS, 12, d -> rooted(d.mutant), d -> need(d.helper, d.prey.getHealth() < 987, "health " + d.prey.getHealth()));
        attack("warden_burrows", MutantExtra.WARDEN, MutantWarden.BURROW, 11, d -> rooted(d.mutant), d -> need(d.helper, d.hurt() && d.gap() < 5, "gap " + d.gap()));
        test("warden_booms_through_walls", 60, h -> {
            for (int y = 2; y < 8; y++) for (int x = 6; x < 15; x++) h.setBlock(new BlockPos(x, y, 11), Blocks.STONE);
            Duel<MutantWarden> d = duel(h, MutantExtra.WARDEN.get(), 9);
            rooted(d.mutant);
            d.mutant.queueAttack(MutantWarden.SONIC);
            h.succeedWhen(() -> need(h, d.prey.getHealth() < 985, "health " + d.prey.getHealth()));
        });
        test("warden_chokes_on_its_boom", 80, h -> {
            Duel<MutantWarden> d = duel(h, MutantExtra.WARDEN.get(), 9);
            rooted(d.mutant);
            d.mutant.queueAttack(MutantWarden.SONIC);
            var shot = h.getLevel().damageSources().magic();
            h.runAtTickTime(8, () -> { d.mutant.invulnerableTime = 0; d.mutant.hurt(shot, 14); });
            h.runAtTickTime(12, () -> { need(h, d.mutant.attack() == MutantWarden.SONIC, "too early"); d.mutant.invulnerableTime = 0; d.mutant.hurt(shot, 14); });
            h.runAtTickTime(16, () -> need(h, d.mutant.attack() == MutantWarden.DEAFENED && poke(d.mutant) == 17.5F, "attack " + d.mutant.attack()));
            h.runAtTickTime(60, () -> { need(h, d.prey.getHealth() == 1000, "it boomed"); h.succeed(); });
        });
        test("warden_rings_pass_under_jumpers", 90, h -> {
            Duel<MutantWarden> d = duel(h, MutantExtra.WARDEN.get(), 8);
            rooted(d.mutant);
            d.mutant.queueAttack(MutantWarden.RINGS);
            h.onEachTick(() -> d.prey.setOnGround(false));
            h.runAtTickTime(80, () -> { need(h, d.prey.getHealth() == 1000, "health " + d.prey.getHealth()); h.succeed(); });
        });
        test("warden_hears_and_forgets", 420, h -> {
            for (BlockPos p : BlockPos.betweenClosed(1, 1, 1, 19, 1, 19)) h.setBlock(p, Blocks.STONE);
            MutantWarden m = h.spawn(MutantExtra.WARDEN.get(), new BlockPos(3, 2, 3));
            rooted(m);
            Mob cow = sturdy(h, EntityType.COW, new Vec3(17, 2, 17));
            cow.setInvulnerable(true); // every hit would be heard as well
            h.runAtTickTime(20, () -> {
                need(h, m.getTarget() == null, "sees");
                h.getLevel().gameEvent(cow, net.minecraft.world.level.gameevent.GameEvent.STEP, cow.position());
                need(h, m.getTarget() == cow, "did not hear it");
            });
            h.runAtTickTime(100, () -> need(h, m.getTarget() == cow, "forgets too soon"));
            boolean[] sniffed = {false};
            h.succeedWhen(() -> { sniffed[0] |= m.attack() == MutantWarden.SNIFF; need(h, h.getTick() > 300 && sniffed[0] && m.getTarget() == null, "sniffed " + sniffed[0] + ", target " + m.getTarget()); });
        });
        test("warden_smells_whoever_is_near", 80, h -> {
            MutantWarden m = h.spawn(MutantExtra.WARDEN.get(), new BlockPos(6, 2, 6));
            rooted(m);
            Mob cow = sturdy(h, EntityType.COW, new Vec3(13, 2, 6));
            m.queueAttack(MutantWarden.SNIFF);
            h.runAtTickTime(30, () -> need(h, m.getTarget() == null, "too early"));
            h.succeedWhen(() -> need(h, m.getTarget() == cow, "no nose"));
        });
        test("warden_follows_a_snowball", 200, h -> {
            for (BlockPos p : BlockPos.betweenClosed(1, 1, 1, 19, 1, 19)) h.setBlock(p, Blocks.STONE);
            MutantWarden m = h.spawn(MutantExtra.WARDEN.get(), new BlockPos(4, 2, 4));
            h.runAtTickTime(10, () -> {
                var ball = new net.minecraft.world.entity.projectile.Snowball(h.getLevel(), h.absoluteVec(Vec3.ZERO).x + 15, h.absoluteVec(Vec3.ZERO).y + 5, h.absoluteVec(Vec3.ZERO).z + 15);
                h.getLevel().addFreshEntity(ball);
            });
            h.succeedWhen(() -> need(h, m.position().distanceTo(h.absoluteVec(new Vec3(15, 2, 15))) < 4, "did not come: " + m.position().subtract(h.absoluteVec(Vec3.ZERO)) + ", way " + m.getNavigation().getTargetPos()));
        });
        test("warden_hates_bells", 60, h -> {
            h.setBlock(new BlockPos(16, 2, 16), Blocks.BELL);
            MutantWarden m = h.spawn(MutantExtra.WARDEN.get(), new BlockPos(5, 2, 5));
            rooted(m);
            Runnable ring = () -> ((net.minecraft.world.level.block.BellBlock) Blocks.BELL).attemptToRing(h.getLevel(), h.absolutePos(new BlockPos(16, 2, 16)), net.minecraft.core.Direction.NORTH);
            h.runAtTickTime(10, ring);
            Runnable again = ring::run; // the helper keeps one time per object
            h.runAtTickTime(14, () -> { need(h, m.attack() == MutantWarden.DEAFENED && poke(m) == 17.5F, "attack " + m.attack()); m.queueAttack(MutantWarden.SNIFF); });
            h.runAtTickTime(20, again);
            h.runAtTickTime(26, () -> { need(h, m.attack() == MutantWarden.SNIFF, "gets used to nothing"); h.succeed(); });
        });
        test("wardens_come_as_mutants", 20, h -> h.runAtTickTime(10, () -> {
            for (BlockPos p : BlockPos.betweenClosed(1, 9, 1, 19, 9, 19)) h.setBlock(p, Blocks.STONE); // they live in caves
            int came = swaps(h, EntityType.WARDEN, MutantExtra.WARDEN.get(), MobSpawnType.TRIGGERED, 200, true);
            need(h, came > 25 && came < 80, "came " + came);
            came = 0;
            for (int i = 0; i < 200; i++) { // exactly what a shrieker does
                net.minecraft.util.SpawnUtil.trySpawnMob(EntityType.WARDEN, MobSpawnType.TRIGGERED, h.getLevel(), h.absolutePos(new BlockPos(10, 2, 10)), 20, 5, 6, net.minecraft.util.SpawnUtil.Strategy.ON_TOP_OF_COLLIDER);
                List<MutantWarden> mutants = h.getEntities(MutantExtra.WARDEN.get(), new BlockPos(10, 2, 10), 16);
                List<net.minecraft.world.entity.monster.warden.Warden> plain = h.getEntities(EntityType.WARDEN, new BlockPos(10, 2, 10), 16);
                need(h, mutants.size() + plain.size() == 1, mutants.size() + " and " + plain.size());
                came += mutants.size();
                mutants.forEach(Entity::discard);
                plain.forEach(Entity::discard);
            }
            need(h, came > 25 && came < 80, "shriekers: " + came);
            h.succeed();
        }));
        relic("heart_of_the_deep", MutantExtra.HEART_OF_THE_DEEP, false, 14, 3, w -> need(w.helper, w.lost() == 14, "lost " + w.lost()));
        relic("heart_of_the_deep", MutantExtra.HEART_OF_THE_DEEP, true, 8, 30, w -> need(w.helper, w.lost() >= 10 && w.prey.hasEffect(MobEffects.DARKNESS), "lost " + w.lost()));
        // ---- wither
        attack("wither_skulls", MutantExtra.WITHER, MutantWither.SKULLS, 12, d -> {}, d -> need(d.helper, d.prey.getHealth() < 985 && d.prey.getHealth() < 1000, "health " + d.prey.getHealth()));
        attack("wither_reaps", MutantExtra.WITHER, MutantWither.REAP, 3, d -> d.mutant.setHealth(500), d -> need(d.helper, d.hurt() && d.mutant.getHealth() >= 512, "health " + d.mutant.getHealth()));
        attack("wither_charge", MutantExtra.WITHER, MutantWither.CHARGE, 11, d -> {}, d -> need(d.helper, d.hurt(), "went past"));
        attack("wither_graves", MutantExtra.WITHER, MutantWither.GRAVES, 10, d -> {}, d -> need(d.helper, d.hurt(), "ribs missed"));
        attack("wither_calls", MutantExtra.WITHER, MutantWither.CALL, 9, d -> {}, d -> need(d.helper, d.near(WitherSkeleton.class).size() == 3, d.near(WitherSkeleton.class).size() + " came"));
        test("wither_nova_costs_it", 120, h -> {
            Duel<MutantWither> d = duel(h, MutantExtra.WITHER.get(), 7);
            d.mutant.queueAttack(MutantWither.NOVA);
            h.runAtTickTime(60, () -> need(h, !d.hurt(), "too early"));
            h.runAtTickTime(76, () -> need(h, d.prey.getHealth() <= 975, "health " + d.prey.getHealth()));
            h.runAtTickTime(90, () -> { need(h, d.mutant.attack() == MutantWither.SPENT && poke(d.mutant) == 17.5F, "attack " + d.mutant.attack()); h.succeed(); });
        });
        test("wither_shrugs_off_arrows", 10, h -> {
            MutantWither m = h.spawn(MutantExtra.WITHER.get(), new BlockPos(10, 3, 10));
            var arrow = h.getLevel().damageSources().arrow(EntityType.ARROW.create(h.getLevel()), null);
            need(h, m.hurt(arrow, 5), "from the start");
            m.setHealth(400);
            m.invulnerableTime = 0;
            need(h, !m.hurt(arrow, 5) && m.hurt(h.getLevel().damageSources().magic(), 5), "not armored");
            need(h, !m.addEffect(new MobEffectInstance(MobEffects.POISON, 100)), "poisoned");
            h.succeed();
        });
        test("wither_breaks_walls", 80, h -> {
            for (int y = 2; y < 8; y++) for (int x = 6; x < 15; x++) h.setBlock(new BlockPos(x, y, 11), Blocks.OAK_PLANKS);
            Duel<MutantWither> d = duel(h, MutantExtra.WITHER.get(), 12);
            d.mutant.queueAttack(MutantWither.CHARGE);
            h.succeedWhen(() -> need(h, d.hurt(), "stuck behind a fence"));
        });
        test("withers_come_as_mutants", 20, h -> h.runAtTickTime(10, () -> {
            int came = 0;
            for (int i = 0; i < 400; i++) {
                var plain = EntityType.WITHER.create(h.getLevel());
                plain.moveTo(h.absoluteVec(new Vec3(10.5, 2, 10.5)));
                if (i >= 100) plain.makeInvulnerable(); // as the soul sand does
                h.getLevel().addFreshEntity(plain);
                List<MutantWither> mutants = h.getEntities(MutantExtra.WITHER.get(), new BlockPos(10, 2, 10), 9);
                need(h, mutants.size() == (plain.isAddedToWorld() ? 0 : 1) && (i >= 100 || mutants.isEmpty()), "one too many");
                came += mutants.size();
                mutants.forEach(Entity::discard);
                plain.discard();
            }
            need(h, came > 25 && came < 85, "came " + came);
            h.succeed();
        }));
        // ---- ender dragon
        attack("ender_dragon_bite", MutantExtra.ENDER_DRAGON, MutantEnderDragon.BITE, 6, d -> rooted(d.mutant), d -> need(d.helper, d.hurt(), "snapped at nothing"));
        attack("ender_dragon_tail", MutantExtra.ENDER_DRAGON, MutantEnderDragon.TAIL, 6, d -> rooted(d.mutant), d -> need(d.helper, d.hurt() && d.gap() > 8, "gap " + d.gap()));
        attack("ender_dragon_breath", MutantExtra.ENDER_DRAGON, MutantEnderDragon.BREATH, 9, d -> rooted(d.mutant), d -> need(d.helper, d.prey.getHealth() <= 982 && !d.near(AreaEffectCloud.class).isEmpty(), "health " + d.prey.getHealth()));
        attack("ender_dragon_fire", MutantExtra.ENDER_DRAGON, MutantEnderDragon.FIRE, 12, d -> rooted(d.mutant), d -> need(d.helper, d.hurt() && !d.near(AreaEffectCloud.class).isEmpty(), "fire missed"));
        attack("ender_dragon_dive", MutantExtra.ENDER_DRAGON, MutantEnderDragon.DIVE, 11, d -> {}, d -> need(d.helper, d.hurt(), "landed elsewhere"));
        attack("ender_dragon_gust", MutantExtra.ENDER_DRAGON, MutantEnderDragon.GUST, 6, d -> rooted(d.mutant), d -> need(d.helper, d.hurt() && d.gap() > 9, "gap " + d.gap()));
        test("ender_dragon_lands_again", 200, h -> {
            Duel<MutantEnderDragon> d = duel(h, MutantExtra.ENDER_DRAGON.get(), 10);
            double[] top = {0};
            d.mutant.queueAttack(MutantEnderDragon.DIVE);
            h.succeedWhen(() -> {
                top[0] = Math.max(top[0], d.mutant.getY() - d.prey.getY());
                need(h, h.getTick() > 90 && top[0] > 7 && d.mutant.onGround() && !d.mutant.isNoGravity(), "top " + top[0]);
            });
        });
        test("ender_dragon_hangs_on_its_crystals", 160, h -> {
            Duel<MutantEnderDragon> d = duel(h, MutantExtra.ENDER_DRAGON.get(), 8);
            rooted(d.mutant);
            d.mutant.setHealth(500);
            d.mutant.queueAttack(MutantEnderDragon.CRYSTALS);
            float[] health = {0};
            h.runAtTickTime(75, () -> {
                health[0] = d.mutant.getHealth();
                need(h, d.mutant.crystals().size() == 3 && health[0] >= 530, d.mutant.crystals().size() + " crystals, health " + health[0]);
                need(h, d.mutant.crystals().stream().noneMatch(Entity::shouldBeSaved), "would be saved");
                var hit = h.getLevel().damageSources().generic();
                d.mutant.crystals().get(0).hurt(hit, 1);
                need(h, d.mutant.crystals().size() == 2 && d.mutant.getHealth() == health[0] - 40, "health " + d.mutant.getHealth());
                d.mutant.crystals().forEach(c -> c.hurt(hit, 1));
                need(h, d.mutant.getHealth() == health[0] - 120, "health " + d.mutant.getHealth());
            });
            h.runAtTickTime(80, () -> { need(h, d.mutant.attack() == MutantEnderDragon.STUNNED && poke(d.mutant) == 17.5F, "attack " + d.mutant.attack()); h.succeed(); });
        });
        // ---- their trophies
        relic("soulreaper", MutantExtra.SOULREAPER, false, 11, 50, w -> need(w.helper, w.lost() >= 9, "lost " + w.lost()));
        relic("soulreaper", MutantExtra.SOULREAPER, true, 4, 3, w -> need(w.helper, w.lost() >= 10, "lost " + w.lost()));
        relic("wyrm_horn", MutantExtra.WYRM_HORN, false, 9, 3, w -> need(w.helper, w.lost() == 14, "lost " + w.lost()));
        relic("wyrm_horn", MutantExtra.WYRM_HORN, true, 5, 8, w -> need(w.helper, w.lost() == 5 && w.prey.distanceTo(w.player) > 7, "lost " + w.lost() + ", " + w.prey.distanceTo(w.player)));
        // ---- killer bunny
        attack("killer_bunny_bite", MutantExtra.KILLER_BUNNY, MutantKillerBunny.BITE, 1.8, d -> { rooted(d.mutant); d.mutant.setHealth(150); }, d -> need(d.helper, d.hurt() && d.mutant.getHealth() >= 155, "health " + d.mutant.getHealth()));
        attack("killer_bunny_lunge", MutantExtra.KILLER_BUNNY, MutantKillerBunny.LUNGE, 8, d -> d.mutant.setHealth(150), d -> need(d.helper, d.prey.getHealth() <= 988 && d.mutant.getHealth() >= 154, "health " + d.prey.getHealth()));
        attack("killer_bunny_flurry", MutantExtra.KILLER_BUNNY, MutantKillerBunny.FLURRY, 4, d -> rooted(d.mutant), d -> need(d.helper, d.prey.getHealth() <= 985, "health " + d.prey.getHealth()));
        test("killer_bunny_hits_the_wall", 60, h -> {
            for (int y = 2; y < 6; y++) for (int x = 5; x < 16; x++) h.setBlock(new BlockPos(x, y, 12), Blocks.STONE);
            Duel<MutantKillerBunny> d = duel(h, MutantExtra.KILLER_BUNNY.get(), 5);
            d.prey.moveTo(h.absoluteVec(new Vec3(10.5, 2, 14.5)));
            d.mutant.queueAttack(MutantKillerBunny.LUNGE);
            h.succeedWhen(() -> need(h, d.mutant.attack() == MutantKillerBunny.STUNNED && poke(d.mutant) == 17.5F, "attack " + d.mutant.attack()));
        });
        test("killer_bunny_shakes_its_prey", 100, h -> {
            Duel<MutantKillerBunny> d = duel(h, MutantExtra.KILLER_BUNNY.get(), 4);
            d.mutant.queueAttack(MutantKillerBunny.THROAT);
            h.runAtTickTime(45, () -> need(h, d.prey.getVehicle() == d.mutant, "not in its mouth"));
            h.succeedWhen(() -> need(h, h.getTick() > 45 && d.prey.getVehicle() == null && d.prey.getHealth() <= 979 && d.gap() > 3, "health " + d.prey.getHealth() + ", gap " + d.gap()));
        });
        test("killer_bunny_lets_go_when_beaten", 60, h -> {
            Duel<MutantKillerBunny> d = duel(h, MutantExtra.KILLER_BUNNY.get(), 4);
            d.mutant.queueAttack(MutantKillerBunny.THROAT);
            h.succeedWhen(() -> {
                if (d.prey.getVehicle() == d.mutant) poke(d.mutant);
                need(h, d.mutant.attack() == MutantKillerBunny.STUNNED && d.prey.getVehicle() == null, "attack " + d.mutant.attack() + ", " + d.prey.getVehicle());
            });
        });
        attack("killer_bunny_calls", MutantExtra.KILLER_BUNNY, MutantKillerBunny.CALL, 8, d -> {}, d -> need(d.helper, d.near(Rabbit.class).size() == 3 && d.near(Rabbit.class).stream().allMatch(r -> r.getVariant() == Rabbit.Variant.EVIL), "nobody came"));
        test("killer_bunny_hates_explosions", 40, h -> {
            Duel<MutantKillerBunny> d = duel(h, MutantExtra.KILLER_BUNNY.get(), 6);
            rooted(d.mutant);
            float before = d.mutant.getHealth();
            h.runAtTickTime(5, () -> d.mutant.hurt(h.getLevel().damageSources().explosion(null, null), 20));
            h.runAtTickTime(12, () -> { need(h, d.mutant.attack() == MutantKillerBunny.STUNNED && before - d.mutant.getHealth() > 30, "lost " + (before - d.mutant.getHealth())); h.succeed(); });
        });
        test("killer_bunny_hunts_wolves", 60, h -> {
            MutantKillerBunny m = h.spawn(MutantExtra.KILLER_BUNNY.get(), new BlockPos(10, 2, 5));
            Mob wolf = sturdy(h, EntityType.WOLF, new Vec3(10.5, 2, 9));
            h.succeedWhen(() -> need(h, m.getTarget() == wolf, "ignores the wolf"));
        });
        test("killer_bunnies_among_the_rabbits", 20, h -> h.runAtTickTime(10, () -> {
            for (BlockPos p : BlockPos.betweenClosed(1, 1, 1, 19, 1, 19)) h.setBlock(p, Blocks.GRASS_BLOCK);
            int came = 0, kin = 0;
            for (int i = 0; i < 1500; i++) {
                Rabbit one = EntityType.RABBIT.create(h.getLevel());
                one.moveTo(h.absoluteVec(new Vec3(10.5, 2, 10.5)));
                ForgeEventFactory.onFinalizeSpawn(one, h.getLevel(), h.getLevel().getCurrentDifficultyAt(one.blockPosition()), MobSpawnType.NATURAL, null, null);
                for (MutantMob m : h.getLevel().getEntitiesOfClass(MutantMob.class, one.getBoundingBox().inflate(4))) {
                    if (m.getType() == MutantExtra.KILLER_BUNNY.get()) came++; else kin++;
                    m.discard();
                }
            }
            need(h, came > 3 && kin > came, came + " killers, " + kin + " others");
            h.succeed();
        }));
        // ---- spider jockey
        attack("spider_jockey_bite", MutantExtra.SPIDER_JOCKEY, MutantSpiderJockey.BITE, 3, d -> rooted(d.mutant), d -> need(d.helper, d.hurt() && d.prey.hasEffect(MobEffects.POISON), "no poison"));
        attack("spider_jockey_volley", MutantExtra.SPIDER_JOCKEY, MutantSpiderJockey.VOLLEY, 12, d -> rooted(d.mutant), d -> need(d.helper, d.prey.getHealth() <= 985, "health " + d.prey.getHealth()));
        attack("spider_jockey_ambush", MutantExtra.SPIDER_JOCKEY, MutantSpiderJockey.AMBUSH, 11, d -> {}, d -> need(d.helper, d.prey.getHealth() <= 988 && d.mutant.onGround(), "health " + d.prey.getHealth()));
        attack("spider_jockey_snare", MutantExtra.SPIDER_JOCKEY, MutantSpiderJockey.SNARE, 12, d -> rooted(d.mutant), d -> need(d.helper, d.hurt() && d.gap() < 9, "gap " + d.gap()));
        attack("spider_jockey_scuttle", MutantExtra.SPIDER_JOCKEY, MutantSpiderJockey.SCUTTLE, 9, d -> half(d.mutant, MutantJockey.MOUNT), d -> need(d.helper, d.hurt(), "went past"));
        attack("spider_jockey_backflip", MutantExtra.SPIDER_JOCKEY, MutantSpiderJockey.BACKFLIP, 1.8, d -> { rooted(d.mutant); half(d.mutant, MutantJockey.RIDER); }, d -> need(d.helper, d.prey.getHealth() <= 985 && d.gap() > 3, "health " + d.prey.getHealth() + ", gap " + d.gap()));
        test("spider_jockey_climbs", 200, h -> {
            for (int y = 2; y < 7; y++) for (int x = 1; x < 20; x++) h.setBlock(new BlockPos(x, y, 10), Blocks.STONE);
            Duel<MutantSpiderJockey> d = duel(h, MutantExtra.SPIDER_JOCKEY.get(), 10);
            h.succeedWhen(() -> need(h, d.mutant.getY() > h.absolutePos(new BlockPos(0, 6, 0)).getY(), "stays below"));
        });
        jockey("spider_jockey", MutantExtra.SPIDER_JOCKEY, MutantExtra.RATTLEBOW);
        // ---- chicken jockey
        attack("chicken_jockey_peck", MutantExtra.CHICKEN_JOCKEY, MutantChickenJockey.PECK, 2.4, d -> rooted(d.mutant), d -> need(d.helper, d.prey.getHealth() <= 986, "health " + d.prey.getHealth()));
        attack("chicken_jockey_joust", MutantExtra.CHICKEN_JOCKEY, MutantChickenJockey.JOUST, 10, d -> {}, d -> need(d.helper, d.prey.getHealth() <= 987 && d.prey.getHealth() > 960, "health " + d.prey.getHealth()));
        test("chicken_jockey_hits_the_wall", 90, h -> {
            for (int y = 2; y < 6; y++) for (int x = 5; x < 16; x++) h.setBlock(new BlockPos(x, y, 13), Blocks.STONE);
            Duel<MutantChickenJockey> d = duel(h, MutantExtra.CHICKEN_JOCKEY.get(), 10);
            d.mutant.queueAttack(MutantChickenJockey.JOUST);
            h.succeedWhen(() -> need(h, d.mutant.attack() == MutantJockey.GRIEF && poke(d.mutant) == 17.5F, "attack " + d.mutant.attack()));
        });
        attack("chicken_jockey_swoop", MutantExtra.CHICKEN_JOCKEY, MutantChickenJockey.SWOOP, 9, d -> {}, d -> need(d.helper, d.prey.getHealth() <= 991 && !d.near(Shard.class).isEmpty(), "health " + d.prey.getHealth()));
        attack("chicken_jockey_hatch", MutantExtra.CHICKEN_JOCKEY, MutantChickenJockey.HATCH, 8, d -> {}, d -> need(d.helper, d.near(Zombie.class).size() == 3 && d.near(Zombie.class).stream().allMatch(z -> z.isBaby() && !z.isPassenger()), "no children"));
        attack("chicken_jockey_flurry", MutantExtra.CHICKEN_JOCKEY, MutantChickenJockey.FLURRY, 1.9, d -> { rooted(d.mutant); half(d.mutant, MutantJockey.RIDER); }, d -> need(d.helper, d.prey.getHealth() <= 978, "health " + d.prey.getHealth()));
        attack("chicken_jockey_tantrum", MutantExtra.CHICKEN_JOCKEY, MutantChickenJockey.TANTRUM, 2.4, d -> { rooted(d.mutant); half(d.mutant, MutantJockey.RIDER); }, d -> need(d.helper, d.prey.getHealth() <= 990, "health " + d.prey.getHealth()));
        jockey("chicken_jockey", MutantExtra.CHICKEN_JOCKEY, MutantExtra.JOUSTING_LANCE);
        // ---- charged creeper
        attack("charged_creeper_shock", MutantExtra.CHARGED_CREEPER, MutantChargedCreeper.SHOCK, 2.6, d -> rooted(d.mutant), d -> need(d.helper, d.hurt(), "missed"));
        test("charged_creeper_arcs", 60, h -> {
            Duel<MutantChargedCreeper> d = duel(h, MutantExtra.CHARGED_CREEPER.get(), 9);
            rooted(d.mutant);
            Mob near = sturdy(h, EntityType.COW, new Vec3(14.5, 2, 15)), next = sturdy(h, EntityType.COW, new Vec3(18.5, 2, 15)), hidden = sturdy(h, EntityType.COW, new Vec3(5.5, 2, 14));
            for (int y = 2; y < 7; y++) for (int z = 10; z < 19; z++) h.setBlock(new BlockPos(8, y, z), Blocks.STONE);
            d.mutant.queueAttack(MutantChargedCreeper.ARC);
            h.runAtTickTime(40, () -> { need(h, d.hurt() && near.getHealth() < 1000 && next.getHealth() < 1000 && hidden.getHealth() == 1000, d.prey.getHealth() + " " + near.getHealth() + " " + next.getHealth() + " " + hidden.getHealth()); h.succeed(); });
        });
        test("charged_creeper_fence", 160, h -> {
            Duel<MutantChargedCreeper> d = duel(h, MutantExtra.CHARGED_CREEPER.get(), 9);
            rooted(d.mutant);
            d.mutant.queueAttack(MutantChargedCreeper.FENCE);
            h.runAtTickTime(60, () -> {
                List<StormRod> rods = d.near(StormRod.class);
                need(h, rods.size() == 3 && !d.hurt(), rods.size() + " rods");
            });
            boolean[] shocked = {false};
            h.onEachTick(() -> {
                shocked[0] |= d.prey.hasEffect(MobEffects.MOVEMENT_SLOWDOWN);
                List<StormRod> rods = d.near(StormRod.class);
                if (h.getTick() > 60 && !shocked[0] && rods.size() == 3) d.prey.moveTo(rods.get(0).position().add(rods.get(1).position()).scale(0.5)); // its other attacks throw it out again
            });
            h.runAtTickTime(155, () -> { need(h, shocked[0] && d.near(StormRod.class).isEmpty(), "shocked " + shocked[0]); h.succeed(); });
        });
        attack("charged_creeper_blink", MutantExtra.CHARGED_CREEPER, MutantChargedCreeper.BLINK, 11, d -> rooted(d.mutant), d -> need(d.helper, d.hurt() && d.mutant.getZ() > d.helper.absolutePos(new BlockPos(0, 0, 13)).getZ(), "still there"));
        test("charged_creeper_overloads", 80, h -> {
            Duel<MutantChargedCreeper> d = duel(h, MutantExtra.CHARGED_CREEPER.get(), 5);
            rooted(d.mutant);
            h.setBlock(new BlockPos(12, 2, 6), Blocks.GLASS);
            Creeper small = h.spawn(EntityType.CREEPER, new BlockPos(6, 2, 8));
            small.setNoAi(true);
            d.mutant.queueAttack(MutantChargedCreeper.OVERLOAD);
            h.runAtTickTime(40, () -> need(h, !d.hurt(), "too early"));
            h.runAtTickTime(60, () -> {
                need(h, d.prey.getHealth() < 985 && small.isPowered() && small.isAlive(), "health " + d.prey.getHealth());
                h.assertBlockPresent(Blocks.GLASS, new BlockPos(12, 2, 6));
                h.succeed();
            });
        });
        test("charged_creeper_fizzles_out", 60, h -> {
            Duel<MutantChargedCreeper> d = duel(h, MutantExtra.CHARGED_CREEPER.get(), 4);
            rooted(d.mutant);
            d.mutant.queueAttack(MutantChargedCreeper.OVERLOAD);
            for (int t : new int[]{10, 18, 26}) h.runAtTickTime(t, () -> poke(d.mutant));
            h.runAtTickTime(55, () -> { need(h, d.mutant.attack() == MutantChargedCreeper.STUNNED && !d.mutant.glows() && !d.hurt() && poke(d.mutant) == 17.5F, "attack " + d.mutant.attack()); h.succeed(); });
        });
        test("charged_creeper_feeds_on_lightning", 20, h -> {
            MutantChargedCreeper m = h.spawn(MutantExtra.CHARGED_CREEPER.get(), new BlockPos(10, 2, 10));
            m.setHealth(100);
            m.thunderHit(h.getLevel(), EntityType.LIGHTNING_BOLT.create(h.getLevel()));
            need(h, m.getHealth() == 140 && !m.isOnFire() && !m.hurt(h.getLevel().damageSources().lightningBolt(), 5), "health " + m.getHealth());
            h.succeed();
        });
        test("odd_ones_mutate_into_their_own", 20, h -> {
            Vec3 at = h.absoluteVec(new Vec3(10.5, 2, 10.5));
            var level = h.getLevel();
            Supplier<Rabbit> evil = () -> { Rabbit r = EntityType.RABBIT.create(level); r.setVariant(Rabbit.Variant.EVIL); return r; };
            Supplier<Creeper> charged = () -> { Creeper c = EntityType.CREEPER.create(level); CompoundTag t = new CompoundTag(); t.putBoolean("powered", true); c.readAdditionalSaveData(t); return c; };
            Supplier<Mob> child = () -> { Zombie z = EntityType.ZOMBIE.create(level); z.setBaby(true); return z; };
            mutates(h, evil.get(), null, false, MutantExtra.KILLER_BUNNY.get());
            mutates(h, EntityType.RABBIT.create(level), null, false, MutantExtra.RABBIT.get());
            mutates(h, charged.get(), null, false, MutantExtra.CHARGED_CREEPER.get());
            mutates(h, EntityType.CREEPER.create(level), null, false, MutantExtra.COW.get());
            for (boolean rider : new boolean[]{false, true}) {
                mutates(h, EntityType.SPIDER.create(level), EntityType.SKELETON.create(level), rider, MutantExtra.SPIDER_JOCKEY.get());
                mutates(h, EntityType.CAVE_SPIDER.create(level), EntityType.STRAY.create(level), rider, MutantExtra.SPIDER_JOCKEY.get());
                mutates(h, EntityType.CHICKEN.create(level), child.get(), rider, MutantExtra.CHICKEN_JOCKEY.get());
            }
            mutates(h, EntityType.SPIDER.create(level), null, false, MutantExtra.SPIDER.get());
            mutates(h, EntityType.CHICKEN.create(level), null, false, MutantExtra.CHICKEN.get());
            // a mutant that merely spawns beside a charged creeper is left alone
            Creeper creeper = charged.get();
            creeper.moveTo(at);
            level.addFreshEntity(creeper);
            var cow = h.spawn(MutantExtra.COW.get(), new Vec3(11.5, 2, 10.5));
            need(h, cow.isAlive() && creeper.isAlive(), "took the neighbour");
            h.succeed();
        });
        // ---- their trophies
        relic("vorpal_fang", MutantExtra.VORPAL_FANG, false, 4, 3, w -> need(w.helper, w.lost() == 9, "lost " + w.lost()));
        relic("vorpal_fang", MutantExtra.VORPAL_FANG, true, 10, 40, w -> need(w.helper, w.lost() >= 14, "lost " + w.lost()));
        relic("rattlebow", MutantExtra.RATTLEBOW, false, 9, 20, w -> need(w.helper, w.lost() >= 6, "lost " + w.lost()));
        relic("rattlebow", MutantExtra.RATTLEBOW, true, 11, 30, w -> need(w.helper, w.prey.distanceTo(w.player) < 9, "at " + w.prey.distanceTo(w.player)));
        relic("jousting_lance", MutantExtra.JOUSTING_LANCE, false, 6, 3, w -> need(w.helper, w.lost() == 13, "lost " + w.lost()));
        relic("jousting_lance", MutantExtra.JOUSTING_LANCE, true, 3, 30, w -> need(w.helper, w.lost() > 0 && w.player.hasEffect(MobEffects.SLOW_FALLING), "lost " + w.lost()));
        relic("storm_core", MutantExtra.STORM_CORE, false, 12, 3, w -> need(w.helper, w.lost() == 12, "lost " + w.lost()));
        relic("storm_core", MutantExtra.STORM_CORE, true, 9, 3, w -> need(w.helper, w.lost() == 10 && w.prey.distanceTo(w.player) < 5, "lost " + w.lost() + ", " + w.prey.distanceTo(w.player)));
        test("maul_fist_and_grimoire_work", 140, h -> {
            Player p = h.makeMockPlayer();
            p.moveTo(h.absoluteVec(new Vec3(10.5, 2, 3)));
            p.setYRot(0);
            p.setXRot(0);
            Mob cow = sturdy(h, EntityType.COW, new Vec3(10.5, 2, 10));
            Wolf dog = h.spawn(EntityType.WOLF, new BlockPos(10, 2, 7));
            dog.setNoAi(true);
            dog.tame(p);
            Consumer<Item> use = item -> {
                p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
                item.use(h.getLevel(), p, InteractionHand.MAIN_HAND);
                need(h, p.getMainHandItem().getDamageValue() == 1 && p.getCooldowns().isOnCooldown(item), item + " is free to spam");
            };
            Runnable unharmed = () -> {
                need(h, cow.getHealth() < 1000 && dog.getHealth() == dog.getMaxHealth(), p.getMainHandItem() + ": cow " + cow.getHealth() + ", dog " + dog.getHealth());
                cow.setDeltaMovement(Vec3.ZERO);
                cow.moveTo(h.absoluteVec(new Vec3(10.5, 2, 10)));
                cow.setHealth(1000);
                cow.invulnerableTime = 0;
            };
            use.accept(MutantExtra.MASTERS_MAUL.get());
            need(h, h.getLevel().getEntitiesOfClass(Shard.class, p.getBoundingBox().inflate(4)).size() == 5, "no emeralds");
            h.runAtTickTime(20, () -> {
                h.getLevel().getEntitiesOfClass(Shard.class, p.getBoundingBox().inflate(30)).forEach(Entity::discard);
                cow.setHealth(999);
                unharmed.run();
                use.accept(MutantExtra.ROCKET_FIST.get());
            });
            h.runAtTickTime(60, () -> {
                unharmed.run();
                p.getMainHandItem().getItem().hurtEnemy(p.getMainHandItem(), cow, p);
                need(h, cow.getDeltaMovement().y > 0.3, "no uppercut");
                cow.setDeltaMovement(Vec3.ZERO);
                use.accept(MutantExtra.FANG_GRIMOIRE.get());
            });
            h.runAtTickTime(90, () -> {
                unharmed.run();
                p.getCooldowns().removeCooldown(MutantExtra.FANG_GRIMOIRE.get());
                p.getCooldowns().removeCooldown(MutantExtra.MASTERS_MAUL.get());
                p.getCooldowns().removeCooldown(MutantExtra.ROCKET_FIST.get());
                dog.moveTo(h.absoluteVec(new Vec3(4, 2, 4)));
                p.setShiftKeyDown(true);
                use.accept(MutantExtra.FANG_GRIMOIRE.get());
                use.accept(MutantExtra.ROCKET_FIST.get());
                need(h, p.hasEffect(MobEffects.DAMAGE_RESISTANCE) && p.hasEffect(MobEffects.ABSORPTION), "no iron skin");
                p.setLastHurtMob(cow);
                use.accept(MutantExtra.MASTERS_MAUL.get());
                List<IronGolem> hired = h.getLevel().getEntitiesOfClass(IronGolem.class, p.getBoundingBox().inflate(8));
                need(h, hired.size() == 1 && hired.get(0).isPlayerCreated() && hired.get(0).getTarget() == cow, "nobody came");
                hired.get(0).discard();
            });
            h.runAtTickTime(115, () -> { need(h, cow.getHealth() <= 1000 - 14 && cow.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "maw missed " + cow.getHealth()); h.succeed(); });
        });
        // ---- animals keep the peace until somebody breaks it
        Map<Supplier<? extends EntityType<? extends MutantAnimal>>, EntityType<? extends Mob>> kinds = new LinkedHashMap<>();
        kinds.put(MutantExtra.WOLF, EntityType.WOLF); kinds.put(MutantExtra.CHICKEN, EntityType.CHICKEN); kinds.put(MutantExtra.SHEEP, EntityType.SHEEP);
        kinds.put(MutantExtra.COW, EntityType.COW); kinds.put(MutantExtra.BEE, EntityType.BEE); kinds.put(MutantExtra.RABBIT, EntityType.RABBIT);
        kinds.put(MutantExtra.VILLAGER, EntityType.VILLAGER); kinds.put(MutantExtra.GOLEM, EntityType.IRON_GOLEM);
        kinds.put(MutantExtra.ZOMBIFIED_PIGLIN, EntityType.ZOMBIFIED_PIGLIN);
        kinds.put(MutantExtra.STRIDER, EntityType.STRIDER);
        kinds.put(MutantExtra.POLAR_BEAR, EntityType.POLAR_BEAR);
        kinds.put(MutantExtra.GOAT, EntityType.GOAT);
        kinds.put(MutantExtra.PANDA, EntityType.PANDA);
        kinds.put(MutantExtra.FOX, EntityType.FOX);
        kinds.put(MutantExtra.SQUID, EntityType.SQUID);
        kinds.put(MutantExtra.GLOW_SQUID, EntityType.GLOW_SQUID);
        kinds.put(MutantExtra.DOLPHIN, EntityType.DOLPHIN);
        kinds.put(MutantExtra.PUFFERFISH, EntityType.PUFFERFISH);
        kinds.put(MutantExtra.TURTLE, EntityType.TURTLE);
        kinds.put(MutantExtra.COD, EntityType.COD);
        kinds.put(MutantExtra.SALMON, EntityType.SALMON);
        kinds.put(MutantExtra.TROPICAL_FISH, EntityType.TROPICAL_FISH);
        kinds.put(MutantExtra.AXOLOTL, EntityType.AXOLOTL);
        kinds.put(MutantExtra.TADPOLE, EntityType.TADPOLE);
        kinds.put(MutantExtra.FROG, EntityType.FROG);
        kinds.put(MutantExtra.HORSE, EntityType.HORSE);
        kinds.put(MutantExtra.DONKEY, EntityType.DONKEY);
        kinds.put(MutantExtra.MULE, EntityType.MULE);
        kinds.put(MutantExtra.SKELETON_HORSE, EntityType.SKELETON_HORSE);
        kinds.put(MutantExtra.ZOMBIE_HORSE, EntityType.ZOMBIE_HORSE);
        kinds.put(MutantExtra.CAMEL, EntityType.CAMEL);
        kinds.put(MutantExtra.LLAMA, EntityType.LLAMA);
        kinds.put(MutantExtra.TRADER_LLAMA, EntityType.TRADER_LLAMA);
        kinds.put(MutantExtra.WANDERING_TRADER, EntityType.WANDERING_TRADER);
        kinds.put(MutantExtra.CAT, EntityType.CAT);
        kinds.put(MutantExtra.OCELOT, EntityType.OCELOT);
        kinds.put(MutantExtra.PARROT, EntityType.PARROT);
        kinds.put(MutantExtra.BAT, EntityType.BAT);
        kinds.put(MutantExtra.MOOSHROOM, EntityType.MOOSHROOM);
        kinds.put(MutantExtra.ALLAY, EntityType.ALLAY);
        kinds.put(MutantExtra.SNIFFER, EntityType.SNIFFER);
        kinds.forEach((type, kin) -> {
            test(kin.toShortString() + "_keeps_the_peace", 160, h -> {
                MutantAnimal m = h.spawn(type.get(), new BlockPos(6, 2, 6));
                Mob golem = h.spawn(EntityType.IRON_GOLEM, new BlockPos(12, 2, 12));
                Mob villager = sturdy(h, EntityType.VILLAGER, new Vec3(9, 2, 6));
                h.onEachTick(() -> need(h, m.getTarget() == null && golem.getTarget() == null, "picks a fight: " + m.getTarget() + " / " + golem.getTarget()));
                h.runAtTickTime(90, () -> {
                    need(h, villager.getHealth() == 1000 && m.getHealth() == m.getMaxHealth(), "somebody got hurt");
                    h.succeed();
                });
            });
            test(kin.toShortString() + "_defends_the_herd", 200, h -> {
                MutantAnimal m = h.spawn(type.get(), new BlockPos(6, 2, 6));
                Mob one = h.spawn(kin, new BlockPos(12, 2, 12)), foe = sturdy(h, EntityType.HUSK, new Vec3(14, 2, 12)), bystander = sturdy(h, EntityType.COW, new Vec3(12.5, 2, 13));
                if (kin == EntityType.PUFFERFISH || kin == EntityType.BAT || kin == EntityType.PARROT || kin == EntityType.ALLAY) one.setNoAi(true); // would sting the bystander itself
                h.runAtTickTime(10, () -> one.hurt(h.getLevel().damageSources().mobAttack(foe), 1)); // by then everybody can be seen
                h.succeedWhen(() -> need(h, foe.getHealth() < 1000 && bystander.getHealth() == 1000 && one.getHealth() >= one.getMaxHealth() - 1, "foe " + foe.getHealth() + ", bystander " + bystander.getHealth() + ", one of the herd " + one.getHealth()));
            });
            if (!Set.of(EntityType.ALLAY, EntityType.SNIFFER, EntityType.BEE, EntityType.ZOMBIFIED_PIGLIN, EntityType.STRIDER, EntityType.TADPOLE, EntityType.MULE, EntityType.SKELETON_HORSE, EntityType.ZOMBIE_HORSE, EntityType.TRADER_LLAMA, EntityType.WANDERING_TRADER).contains(kin)) test(kin.toShortString() + "_joins_herds", 40, h -> {
                for (BlockPos p : BlockPos.betweenClosed(1, 1, 1, 19, 1, 19)) h.setBlock(p, Blocks.GRASS_BLOCK);
                boolean swims = type.get().create(h.getLevel()) instanceof MutantSwimmer s && !s.walks();
                if (swims) flood(h);
                h.runAtTickTime(10, () -> { // the chunks around may take a moment to accept entities
                    int came = 0;
                    boolean settled = kin == EntityType.VILLAGER || kin == EntityType.IRON_GOLEM || kin == EntityType.CAMEL; // those are only built into villages
                    for (int i = 0; i < 1200; i++) {
                        Mob one = kin.create(h.getLevel());
                        one.moveTo(h.absoluteVec(new Vec3(10.5, 2, 10.5)));
                        ForgeEventFactory.onFinalizeSpawn(one, h.getLevel(), h.getLevel().getCurrentDifficultyAt(one.blockPosition()), settled && i >= 200 ? MobSpawnType.STRUCTURE : MobSpawnType.NATURAL, null, null);
                        List<? extends MutantAnimal> mutants = h.getEntities(type.get(), new BlockPos(10, 2, 10), 9);
                        need(h, !settled || i >= 200 || mutants.isEmpty(), "comes out of nowhere");
                        List<MutantKillerBunny> beasts = h.getEntities(MutantExtra.KILLER_BUNNY.get(), new BlockPos(10, 2, 10), 9);
                        need(h, mutants.size() + beasts.size() == (one.isSpawnCancelled() ? 1 : 0) && (beasts.isEmpty() || kin == EntityType.RABBIT), "one too many");
                        beasts.forEach(Entity::discard);
                        for (MutantAnimal m : mutants) {
                            came++;
                            need(h, (!m.removeWhenFarAway(1e6) || m.requiresCustomPersistence()) != (swims || kin == EntityType.AXOLOTL || kin == EntityType.BAT), "vanishes: " + swims);
                            m.discard();
                        }
                    }
                    need(h, came > 0 && came < (kin == EntityType.CAMEL ? 450 : 200), "came " + came + " times in 1200");
                    h.succeed();
                });
            });
        });
        test("animal_trophies_work", 60, h -> {
            Player p = h.makeMockPlayer();
            p.moveTo(h.absoluteVec(new Vec3(10.5, 2, 4)));
            p.setYRot(0);
            p.setXRot(0);
            Mob near = sturdy(h, EntityType.COW, new Vec3(10.5, 2, 8)), far = sturdy(h, EntityType.COW, new Vec3(11, 2, 12)), behind = sturdy(h, EntityType.COW, new Vec3(10.5, 2, 1.5));
            Wolf dog = h.spawn(EntityType.WOLF, new BlockPos(9, 2, 7));
            dog.setNoAi(true);
            dog.tame(p);
            Consumer<Item> use = item -> {
                p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
                item.use(h.getLevel(), p, InteractionHand.MAIN_HAND);
                need(h, p.getMainHandItem().getDamageValue() == 1 && p.getCooldowns().isOnCooldown(item), item + " is free to spam");
            };
            use.accept(MutantExtra.THUNDER_HORN.get());
            need(h, near.getHealth() < 1000 && far.getHealth() < 1000 && dog.getHealth() == dog.getMaxHealth(), "chain: " + near.getHealth() + ", " + far.getHealth() + ", dog " + dog.getHealth());
            use.accept(MutantExtra.GALE_WING.get());
            need(h, near.getDeltaMovement().z > 0.5 && behind.getDeltaMovement().z == 0 && dog.getDeltaMovement().z == 0 && p.hasEffect(MobEffects.SLOW_FALLING), "gust");
            p.setShiftKeyDown(true);
            use.accept(MutantExtra.THUNDER_HORN.get());
            need(h, p.hasEffect(MobEffects.ABSORPTION), "no cloak");
            use.accept(MutantExtra.GALE_WING.get());
            need(h, h.getLevel().getEntitiesOfClass(Shard.class, p.getBoundingBox().inflate(4)).size() == 5, "no eggs");
            use.accept(MutantExtra.ALPHA_FANG.get());
            need(h, h.getLevel().getEntitiesOfClass(Wolf.class, p.getBoundingBox().inflate(5), w -> w != dog && w.isTame()).size() == 3, "no pack");
            p.setShiftKeyDown(false);
            h.runAtTickTime(30, () -> {
                for (Mob cow : List.of(near, far)) cow.setHealth(1000);
                near.setDeltaMovement(Vec3.ZERO);
                near.moveTo(h.absoluteVec(new Vec3(10.5, 2, 7)));
                near.invulnerableTime = 0;
                use.accept(MutantExtra.ALPHA_FANG.get());
                need(h, near.getHealth() <= 991 && near.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "the leap hurts nobody, " + near.getHealth());
                h.succeed();
            });
        });
        // ---- everyone fights on their own, dies and pays out
        Map<String, Supplier<? extends EntityType<? extends MutantMob>>> mobs = new LinkedHashMap<>();
        mobs.put("spider", MutantExtra.SPIDER); mobs.put("drowned", MutantExtra.DROWNED); mobs.put("slime", MutantExtra.SLIME); mobs.put("witch", MutantExtra.WITCH); mobs.put("piglin", MutantExtra.PIGLIN);
        mobs.put("ghast", MutantExtra.GHAST); mobs.put("guardian", MutantExtra.GUARDIAN); mobs.put("stray", MutantExtra.STRAY);
        mobs.put("silverfish", MutantExtra.SILVERFISH); mobs.put("endermite", MutantExtra.ENDERMITE); mobs.put("magma_cube", MutantExtra.MAGMA_CUBE);
        mobs.put("wolf", MutantExtra.WOLF); mobs.put("chicken", MutantExtra.CHICKEN); mobs.put("sheep", MutantExtra.SHEEP);
        mobs.put("cow", MutantExtra.COW); mobs.put("bee", MutantExtra.BEE); mobs.put("rabbit", MutantExtra.RABBIT);
        mobs.put("villager", MutantExtra.VILLAGER); mobs.put("golem", MutantExtra.GOLEM); mobs.put("evoker", MutantExtra.EVOKER);
        mobs.put("vindicator", MutantExtra.VINDICATOR); mobs.put("pillager", MutantExtra.PILLAGER); mobs.put("ravager", MutantExtra.RAVAGER);
        mobs.put("zombified_piglin", MutantExtra.ZOMBIFIED_PIGLIN); mobs.put("piglin_brute", MutantExtra.PIGLIN_BRUTE); mobs.put("zoglin", MutantExtra.ZOGLIN); mobs.put("strider", MutantExtra.STRIDER);
        mobs.put("polar_bear", MutantExtra.POLAR_BEAR); mobs.put("goat", MutantExtra.GOAT); mobs.put("panda", MutantExtra.PANDA); mobs.put("fox", MutantExtra.FOX);
        mobs.put("squid", MutantExtra.SQUID); mobs.put("glow_squid", MutantExtra.GLOW_SQUID); mobs.put("dolphin", MutantExtra.DOLPHIN); mobs.put("pufferfish", MutantExtra.PUFFERFISH); mobs.put("turtle", MutantExtra.TURTLE);
        mobs.put("cod", MutantExtra.COD); mobs.put("salmon", MutantExtra.SALMON); mobs.put("tropical_fish", MutantExtra.TROPICAL_FISH); mobs.put("axolotl", MutantExtra.AXOLOTL); mobs.put("tadpole", MutantExtra.TADPOLE); mobs.put("frog", MutantExtra.FROG);
        mobs.put("horse", MutantExtra.HORSE); mobs.put("donkey", MutantExtra.DONKEY); mobs.put("mule", MutantExtra.MULE); mobs.put("skeleton_horse", MutantExtra.SKELETON_HORSE); mobs.put("zombie_horse", MutantExtra.ZOMBIE_HORSE);
        mobs.put("camel", MutantExtra.CAMEL); mobs.put("llama", MutantExtra.LLAMA); mobs.put("trader_llama", MutantExtra.TRADER_LLAMA); mobs.put("wandering_trader", MutantExtra.WANDERING_TRADER);
        mobs.put("cat", MutantExtra.CAT); mobs.put("ocelot", MutantExtra.OCELOT); mobs.put("parrot", MutantExtra.PARROT); mobs.put("bat", MutantExtra.BAT); mobs.put("mooshroom", MutantExtra.MOOSHROOM);
        mobs.put("allay", MutantExtra.ALLAY); mobs.put("sniffer", MutantExtra.SNIFFER); mobs.put("cave_spider", MutantExtra.CAVE_SPIDER); mobs.put("vex", MutantExtra.VEX);
        mobs.put("illusioner", MutantExtra.ILLUSIONER); mobs.put("giant", MutantExtra.GIANT); mobs.put("elder_guardian", MutantExtra.ELDER_GUARDIAN);
        mobs.put("warden", MutantExtra.WARDEN);
        mobs.put("wither", MutantExtra.WITHER); mobs.put("ender_dragon", MutantExtra.ENDER_DRAGON);
        mobs.put("killer_bunny", MutantExtra.KILLER_BUNNY); mobs.put("spider_jockey", MutantExtra.SPIDER_JOCKEY); mobs.put("chicken_jockey", MutantExtra.CHICKEN_JOCKEY); mobs.put("charged_creeper", MutantExtra.CHARGED_CREEPER);
        Map<String, Supplier<Item>> trophies = new java.util.HashMap<>(Map.of("spider", MutantExtra.WEB_SLINGER, "drowned", MutantExtra.DROWNED_ANCHOR, "slime", MutantExtra.SLIME_CORE, "witch", MutantExtra.WITCH_FLASK, "piglin", MutantExtra.GILDED_CLEAVER,
                "ghast", MutantExtra.WAILING_HEART, "guardian", MutantExtra.ABYSSAL_EYE, "stray", MutantExtra.GLACIAL_BOW));
        trophies.putAll(Map.of("silverfish", MutantExtra.STONEGNAWER, "endermite", MutantExtra.RIFT_SCYTHE, "magma_cube", MutantExtra.VOLCANIC_GAUNTLET, "wolf", MutantExtra.ALPHA_FANG, "chicken", MutantExtra.GALE_WING, "sheep", MutantExtra.THUNDER_HORN));
        trophies.putAll(Map.of("cow", MutantExtra.STAMPEDE_BELL, "bee", MutantExtra.QUEENS_STINGER, "rabbit", MutantExtra.LUCKY_PAW, "villager", MutantExtra.MASTERS_MAUL, "golem", MutantExtra.ROCKET_FIST, "evoker", MutantExtra.FANG_GRIMOIRE));
        trophies.putAll(Map.of("vindicator", MutantExtra.EXECUTIONERS_AXE, "pillager", MutantExtra.SIEGE_CROSSBOW, "ravager", MutantExtra.RAVAGER_HORN));
        trophies.putAll(Map.of("zombified_piglin", MutantExtra.CURSED_FALCHION, "piglin_brute", MutantExtra.BASTION_FLAIL, "zoglin", MutantExtra.ROTTEN_TUSK, "strider", MutantExtra.LAVA_STILT));
        trophies.put("polar_bear", MutantExtra.GLACIER_PAW); trophies.put("goat", MutantExtra.ECHO_HORN); trophies.put("panda", MutantExtra.BAMBOO_STAFF); trophies.put("fox", MutantExtra.FOXFIRE_TAIL);
        trophies.put("squid", MutantExtra.KRAKEN_INK); trophies.put("glow_squid", MutantExtra.ABYSS_LANTERN); trophies.put("dolphin", MutantExtra.SONAR_FIN); trophies.put("pufferfish", MutantExtra.PUFFER_MACE); trophies.put("turtle", MutantExtra.TIDEWORN_SHELL);
        trophies.put("cod", MutantExtra.SHOAL_CROWN); trophies.put("salmon", MutantExtra.CATARACT_HARPOON); trophies.put("tropical_fish", MutantExtra.CORAL_FAN); trophies.put("axolotl", MutantExtra.REGROWN_GILL); trophies.put("tadpole", MutantExtra.SPAWN_SAC); trophies.put("frog", MutantExtra.FROG_TONGUE);
        trophies.put("horse", MutantExtra.EIGHTFOLD_SHOE); trophies.put("donkey", MutantExtra.TRADERS_SADDLEBAG); trophies.put("mule", MutantExtra.QUARREL_BIT); trophies.put("skeleton_horse", MutantExtra.STORM_RIB); trophies.put("zombie_horse", MutantExtra.ROTTEN_SKULL);
        trophies.put("camel", MutantExtra.DUNE_WATERSKIN); trophies.put("llama", MutantExtra.SPIT_GLAND); trophies.put("trader_llama", MutantExtra.CARAVAN_LANCE); trophies.put("wandering_trader", MutantExtra.PEDDLERS_LANTERN);
        trophies.put("cat", MutantExtra.NINTH_BELL); trophies.put("ocelot", MutantExtra.STALKERS_CLAW); trophies.put("parrot", MutantExtra.MIMIC_CREST); trophies.put("bat", MutantExtra.ECHO_WING); trophies.put("mooshroom", MutantExtra.SPORE_STAFF);
        trophies.put("allay", MutantExtra.GATHERERS_CHIME); trophies.put("sniffer", MutantExtra.PRIMEVAL_SEED); trophies.put("cave_spider", MutantExtra.VENOM_FANG); trophies.put("vex", MutantExtra.VEXING_BLADE);
        trophies.put("illusioner", MutantExtra.MIRAGE_GLASS); trophies.put("giant", MutantExtra.COLOSSUS_KNUCKLE); trophies.put("elder_guardian", MutantExtra.ELDERS_PRISM);
        trophies.put("warden", MutantExtra.HEART_OF_THE_DEEP);
        trophies.put("wither", MutantExtra.SOULREAPER); trophies.put("ender_dragon", MutantExtra.WYRM_HORN);
        trophies.put("killer_bunny", MutantExtra.VORPAL_FANG); trophies.put("spider_jockey", MutantExtra.RATTLEBOW); trophies.put("chicken_jockey", MutantExtra.JOUSTING_LANCE); trophies.put("charged_creeper", MutantExtra.STORM_CORE);
        mobs.forEach((name, type) -> {
            test(name + "_hunts_villager", 600, h -> {
                MutantMob m = h.spawn(type.get(), new BlockPos(4, 2, 4));
                Villager villager = h.spawn(EntityType.VILLAGER, new BlockPos(16, 2, 16));
                if (m instanceof MutantSwimmer s && !s.walks()) { // helpless on land; must not win by drowning anybody either
                    for (BlockPos p : BlockPos.betweenClosed(1, 2, 1, 19, 9, 19)) // a tank with a lid, they leap
                        if (p.getX() == 1 || p.getX() == 19 || p.getZ() == 1 || p.getZ() == 19 || p.getY() == 9) h.setBlock(p, Blocks.GLASS);
                        else if (p.getY() < 6) h.setBlock(p, Blocks.WATER);
                    villager.addEffect(new net.minecraft.world.effect.MobEffectInstance(MobEffects.WATER_BREATHING, 2000));
                }
                h.onEachTick(() -> { // rift orbs would carry it off into the other arenas
                    if (m.getTarget() == null ? m instanceof MutantAnimal : m.getTarget() != villager) { // neutral ones do not start fights; others may see somebody in the next arena
                        if (m.getTarget() != null) System.out.println("[distracted] " + name + " by " + m.getTarget());
                        m.setTarget(villager);
                    }
                    Vec3 at = h.relativeVec(villager.position());
                    if (villager.isAlive() && !new AABB(0, 1, 0, 20, 13, 20).contains(at)) villager.teleportTo(h.absoluteVec(new Vec3(12, 2, 12)).x, h.absoluteVec(new Vec3(12, 2, 12)).y, h.absoluteVec(new Vec3(12, 2, 12)).z);
                });
                h.succeedWhen(() -> need(h, !villager.isAlive(), "villager survived with " + villager.getHealth() + " at " + h.relativeVec(villager.position()) + ", hunter " + m.getHealth() + (m.isRemoved() ? " gone" : "") + " at " + h.relativeVec(m.position()) + " wants " + (m.getTarget() == null ? null : m.getTarget() == villager ? "it" : m.getTarget() + " at " + h.relativeVec(m.getTarget().position()))));
            });
            test(name + "_drops_trophy", 160, h -> {
                MutantMob m = h.spawn(type.get(), new BlockPos(10, 2, 10));
                h.onEachTick(() -> { if (m.isAlive()) m.hurt(h.getLevel().damageSources().playerAttack(h.makeMockPlayer()), 10000); }); // one of them needs killing twice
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
            Map<Item, Class<? extends Entity>> shots = Map.of(MutantExtra.WEB_SLINGER.get(), WebShot.class, MutantExtra.DROWNED_ANCHOR.get(), TidalWave.class, MutantExtra.WITCH_FLASK.get(), ThrownPotion.class, MutantExtra.GILDED_CLEAVER.get(), ThrownCleaver.class, MutantExtra.WAILING_HEART.get(), LargeFireball.class);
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
        test("eye_and_bow_work", 80, h -> {
            Player p = h.makeMockPlayer();
            p.moveTo(h.absoluteVec(new Vec3(10, 2, 3)));
            p.setYRot(0);
            p.setXRot(8);
            Cow near = h.spawn(EntityType.COW, new BlockPos(10, 2, 7)), far = h.spawn(EntityType.COW, new BlockPos(10, 2, 10));
            for (Cow c : List.of(near, far)) c.goalSelector.removeAllGoals(g -> true);
            Player victim = h.makeMockPlayer(); // creative, so out of bounds
            victim.setPos(h.absoluteVec(new Vec3(12, 2, 5)));
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(MutantExtra.ABYSSAL_EYE.get()));
            p.getMainHandItem().use(h.getLevel(), p, InteractionHand.MAIN_HAND);
            need(h, near.getHealth() <= 1 && far.getHealth() <= 1, "beam does not pierce: " + near.getHealth() + ", " + far.getHealth());
            p.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 1000));
            p.setShiftKeyDown(true);
            p.getMainHandItem().use(h.getLevel(), p, InteractionHand.MAIN_HAND);
            need(h, p.hasEffect(MobEffects.WATER_BREATHING) && !p.hasEffect(MobEffects.DIG_SLOWDOWN), "no blessing");
            h.runAtTickTime(20, () -> { // after the beam's invulnerability window
                p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(MutantExtra.WAILING_HEART.get()));
                p.getMainHandItem().use(h.getLevel(), p, InteractionHand.MAIN_HAND);
                need(h, near.hasEffect(MobEffects.WEAKNESS) && near.getDeltaMovement().z > 1 && !victim.hasEffect(MobEffects.WEAKNESS), "wail hits the wrong ones");
                near.setDeltaMovement(Vec3.ZERO);
                ItemStack bow = new ItemStack(MutantExtra.GLACIAL_BOW.get());
                p.setItemInHand(InteractionHand.MAIN_HAND, bow);
                bow.use(h.getLevel(), p, InteractionHand.MAIN_HAND);
                need(h, h.getLevel().getEntitiesOfClass(Spike.class, p.getBoundingBox().expandTowards(0, 0, 18).inflate(3)).size() == 14 && p.getCooldowns().isOnCooldown(bow.getItem()), "no ice spikes");
                p.getInventory().add(new ItemStack(Items.ARROW, 3));
                bow.releaseUsing(h.getLevel(), p, bow.getUseDuration() - 20);
                List<Arrow> arrows = h.getLevel().getEntitiesOfClass(Arrow.class, p.getBoundingBox().inflate(4));
                need(h, arrows.size() == 1 && arrows.get(0).getPierceLevel() == 1 && arrows.get(0).getBaseDamage() == 3, "wrong arrow " + arrows.size() + (arrows.isEmpty() ? "" : " pierce " + arrows.get(0).getPierceLevel() + " damage " + arrows.get(0).getBaseDamage()));
            });
            h.runAtTickTime(60, () -> { need(h, !near.isAlive(), "cow survived the spikes"); h.succeed(); });
        });
        test("stonegnawer_works", 40, h -> {
            for (BlockPos p : BlockPos.betweenClosed(8, 2, 8, 12, 6, 9)) h.setBlock(p, Blocks.STONE);
            h.setBlock(new BlockPos(9, 3, 8), Blocks.OBSIDIAN);
            var p = new net.minecraftforge.common.util.FakePlayer(h.getLevel(), new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "gnawer"));
            p.moveTo(h.absoluteVec(new Vec3(10.5, 2, 5)));
            p.setYRot(0);
            ItemStack pick = new ItemStack(MutantExtra.STONEGNAWER.get());
            p.setItemInHand(InteractionHand.MAIN_HAND, pick);
            p.setShiftKeyDown(true);
            p.gameMode.destroyBlock(h.absolutePos(new BlockPos(10, 6, 8)));
            need(h, pick.getDamageValue() == 1, "sneaking should dig one block, wear " + pick.getDamageValue());
            p.setShiftKeyDown(false);
            p.gameMode.destroyBlock(h.absolutePos(new BlockPos(10, 3, 8)));
            for (BlockPos b : BlockPos.betweenClosed(9, 2, 8, 11, 4, 8)) h.assertBlockPresent(b.equals(new BlockPos(9, 3, 8)) ? Blocks.OBSIDIAN : Blocks.AIR, b.immutable());
            h.assertBlockPresent(Blocks.STONE, 10, 3, 9);
            need(h, pick.getDamageValue() == 9, "wear " + pick.getDamageValue());
            pick.use(h.getLevel(), p, InteractionHand.MAIN_HAND);
            need(h, h.getLevel().getEntitiesOfClass(Shard.class, p.getBoundingBox().inflate(4)).size() == 5, "no scales");
            h.succeed();
        });
        test("scythe_and_gauntlet_work", 100, h -> {
            Player p = h.makeMockPlayer();
            p.moveTo(h.absoluteVec(new Vec3(10.5, 2, 3)));
            p.setYRot(0);
            p.setXRot(0);
            Mob between = sturdy(h, EntityType.COW, new Vec3(10.5, 2.4, 7));
            between.setNoGravity(true); // eye level with the player
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(MutantExtra.RIFT_SCYTHE.get()));
            p.getMainHandItem().use(h.getLevel(), p, InteractionHand.MAIN_HAND);
            double moved = p.getZ() - h.absoluteVec(new Vec3(0, 0, 3)).z;
            need(h, moved > 9 && between.getHealth() < 1000, "no blink: " + moved + ", " + between.getHealth());
            p.moveTo(h.absoluteVec(new Vec3(10.5, 2, 3)));
            p.setShiftKeyDown(true);
            p.getMainHandItem().use(h.getLevel(), p, InteractionHand.MAIN_HAND);
            Vec3 start = between.position();
            h.runAtTickTime(20, () -> {
                need(h, between.position().distanceTo(start) > 1, "the orb moved nobody");
                h.getLevel().getEntitiesOfClass(Shard.class, p.getBoundingBox().inflate(20)).forEach(Entity::discard);
                between.setNoGravity(false);
                between.moveTo(h.absoluteVec(new Vec3(10.5, 2, 9)));
                between.setHealth(1000);
                p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(MutantExtra.VOLCANIC_GAUNTLET.get()));
                p.getMainHandItem().use(h.getLevel(), p, InteractionHand.MAIN_HAND);
                need(h, p.hasEffect(MobEffects.FIRE_RESISTANCE) && h.getLevel().getEntitiesOfClass(Shard.class, p.getBoundingBox().inflate(6)).size() == 12, "no eruption");
                p.setShiftKeyDown(false);
                p.getMainHandItem().use(h.getLevel(), p, InteractionHand.MAIN_HAND);
                need(h, h.getLevel().getEntitiesOfClass(Spike.class, p.getBoundingBox().inflate(20)).size() == 12, "no spikes");
            });
            h.runAtTickTime(80, () -> { need(h, between.getHealth() < 1000 && p.getHealth() == p.getMaxHealth(), "spikes missed, " + between.getHealth()); h.succeed(); });
        });
        // ---- data
        test("spawns_in_biomes", 20, h -> {
            var biomes = h.getLevel().registryAccess().registryOrThrow(Registries.BIOME);
            Map.ofEntries(Map.entry(Biomes.PLAINS, List.of("spider", "witch", "bee", "giant")), Map.entry(Biomes.MEADOW, List.of("bee")), Map.entry(Biomes.OCEAN, List.of("drowned")), Map.entry(Biomes.RIVER, List.of("drowned")), Map.entry(Biomes.SWAMP, List.of("slime", "spider")), Map.entry(Biomes.NETHER_WASTES, List.of("piglin", "ghast", "magma_cube")), Map.entry(Biomes.SOUL_SAND_VALLEY, List.of("ghast")), Map.entry(Biomes.BASALT_DELTAS, List.of("ghast", "magma_cube")), Map.entry(Biomes.SNOWY_PLAINS, List.of("stray")), Map.entry(Biomes.ICE_SPIKES, List.of("stray")), Map.entry(Biomes.WINDSWEPT_HILLS, List.of("silverfish")), Map.entry(Biomes.STONY_PEAKS, List.of("silverfish")), Map.entry(Biomes.END_HIGHLANDS, List.of("endermite", "ender_dragon")), Map.entry(Biomes.OLD_GROWTH_PINE_TAIGA, List.of("sniffer")), Map.entry(Biomes.DARK_FOREST, List.of("evoker", "vindicator", "spider", "illusioner"))).forEach((biome, names) -> {
                var spawns = biomes.getOrThrow(biome).getMobSettings().getMobs(MobCategory.MONSTER).unwrap();
                for (String n : names) need(h, spawns.stream().anyMatch(s -> s.type == mobs.get(n).get()), n + " missing in " + biome.location());
            });
            need(h, biomes.getOrThrow(Biomes.THE_END).getMobSettings().getMobs(MobCategory.MONSTER).unwrap().stream().noneMatch(m -> mobs.values().stream().anyMatch(t -> t.get() == m.type)), "the dragon fights alone");
            need(h, biomes.getOrThrow(Biomes.MUSHROOM_FIELDS).getMobSettings().getMobs(MobCategory.MONSTER).unwrap().stream().noneMatch(s -> mobs.values().stream().anyMatch(t -> t.get() == s.type)), "mushroom fields must stay safe");
            h.succeed();
        });
        return TESTS;
    }
}
