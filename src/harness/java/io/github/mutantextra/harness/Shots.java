package io.github.mutantextra.harness;

import io.github.mutantextra.entity.MutantMooshroom;
import io.github.mutantextra.entity.MutantParrot;
import io.github.mutantextra.entity.MutantCat;
import io.github.mutantextra.entity.MutantLlama;
import net.minecraft.world.item.Items;
import io.github.mutantextra.entity.MutantHorse;
import io.github.mutantextra.entity.MutantAxolotl;
import io.github.mutantextra.entity.MutantFrog;
import io.github.mutantextra.entity.MutantPufferfish;
import io.github.mutantextra.entity.MutantTurtle;
import io.github.mutantextra.entity.MutantVindicator;
import io.github.mutantextra.entity.MutantPillager;
import io.github.mutantextra.entity.MutantRavager;
import io.github.mutantextra.entity.MutantEvoker;
import io.github.mutantextra.entity.MutantGolem;
import io.github.mutantextra.entity.MutantVillager;
import io.github.mutantextra.entity.MutantSilverfish;
import io.github.mutantextra.entity.MutantEndermite;
import io.github.mutantextra.entity.MutantMagmaCube;
import io.github.mutantextra.MutantExtra;
import io.github.mutantextra.entity.MutantGhast;
import io.github.mutantextra.entity.MutantGuardian;
import io.github.mutantextra.entity.MutantStray;
import io.github.mutantextra.entity.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.function.Consumer;

/** Drives the real client through a flat world and photographs every mutant. ./gradlew runClient -Pharness -Pshots=all|spider,... */
@Mod.EventBusSubscriber(modid = MutantExtra.ID, value = Dist.CLIENT)
public class Shots {
    private record Step(int delay, Consumer<ServerLevel> server, String photo) {}

    private static final String MODE = System.getProperty("mutantextra.shots", "");
    private static final Deque<Step> STEPS = new ArrayDeque<>();
    private static final Vec3 STAGE = new Vec3(0.5, -60, 0.5);
    private static boolean opened, planned;
    private static int wait;

    @SubscribeEvent
    static void tick(TickEvent.ClientTickEvent event) {
        if (MODE.isEmpty() || event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (!opened && mc.screen instanceof TitleScreen && mc.getOverlay() == null) {
            opened = true;
            mc.options.pauseOnLostFocus = false;
            mc.options.renderDistance().set(5);
            mc.options.fov().set(60);
            GameRules rules = new GameRules();
            for (var rule : List.of(GameRules.RULE_DAYLIGHT, GameRules.RULE_WEATHER_CYCLE, GameRules.RULE_DOMOBSPAWNING)) rules.getRule(rule).set(false, null);
            mc.createWorldOpenFlows().createFreshLevel("shots" + System.currentTimeMillis(), new LevelSettings("shots", GameType.CREATIVE, false, Difficulty.NORMAL, true, rules, WorldDataConfiguration.DEFAULT),
                    new WorldOptions(0, false, false), reg -> reg.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions());
            return;
        }
        MinecraftServer server = mc.getSingleplayerServer();
        if (mc.player == null || server == null || mc.level == null) return;
        if (!planned) {
            planned = true;
            System.out.println("[shots] GL " + org.lwjgl.opengl.GL11.glGetString(org.lwjgl.opengl.GL11.GL_VERSION));
            mc.setScreen((Screen) null);
            mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE);
            plan();
            wait = 60;
        }
        if (busy || wait-- > 0) return;
        Step step = STEPS.poll();
        if (step == null) {
            mc.stop();
            return;
        }
        if (step.photo != null) Screenshot.grab(mc.gameDirectory, step.photo + ".png", mc.getMainRenderTarget(), c -> {});
        if (step.server != null) {
            busy = true;
            server.execute(() -> { try { step.server.accept(server.overworld()); } finally { busy = false; } });
        }
        wait = step.delay;
    }

    private static void run(int delay, Consumer<ServerLevel> action) { STEPS.add(new Step(delay, action, null)); }

    private static void photo(String name) { STEPS.add(new Step(0, null, name)); }

    /** Puts the spectator at an offset from the stage, looking at a point above it. */
    private static void camera(ServerLevel level, double dx, double dy, double dz, double lookY, double lookZ) {
        Vec3 eye = STAGE.add(dx, dy, dz), at = STAGE.add(0, lookY, lookZ), d = at.subtract(eye);
        for (ServerPlayer p : level.players()) {
            p.setGameMode(GameType.SPECTATOR);
            p.teleportTo(level, eye.x, eye.y - 1.62, eye.z, (float) Math.toDegrees(Math.atan2(-d.x, d.z)), (float) -Math.toDegrees(Math.atan2(d.y, d.horizontalDistance())));
            p.getAbilities().flying = true;
            p.onUpdateAbilities();
        }
    }

    private static void clear(ServerLevel level) {
        List<Entity> all = new java.util.ArrayList<>();
        level.getAllEntities().forEach(all::add);
        for (Entity e : all) if (e != null && !(e instanceof ServerPlayer)) e.discard();
        for (BlockPos p : BlockPos.betweenClosed(-15, -60, -6, 15, -51, 22)) if (!level.getBlockState(p).isAir()) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
    }

    private static LivingEntity prey(ServerLevel level, double z) {
        Mob prey = EntityType.VILLAGER.create(level);
        prey.moveTo(STAGE.x, STAGE.y, STAGE.z + z, 180, 0);
        prey.removeAllGoals(g -> true);
        prey.getBrain().removeAllBehaviors();
        prey.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000);
        prey.setHealth(1000);
        level.addFreshEntity(prey);
        return prey;
    }

    private static MutantMob current;
    private static volatile boolean busy; // the server is still working on the last step

    /** Attack scene: camera to the side, photos at the given ticks after the attack starts. */
    private static <T extends MutantMob> void scene(String name, EntityType<T> type, int attack, double distance, boolean water, int... ticks) {
        run(4, level -> {
            clear(level);
            boolean elder = type == MutantExtra.ELDER_GUARDIAN.get();
            int w = elder ? 14 : 8;
            if (water) for (BlockPos p : BlockPos.betweenClosed(-w, -60, -5, w, elder ? -51 : -56, 14)) level.setBlock(p, (Math.abs(p.getX()) == w || p.getZ() == -5 || p.getZ() == 14 ? Blocks.GLASS : Blocks.WATER).defaultBlockState(), 2);
            if (elder) camera(level, 11, 6.5, distance / 2 + 2, 1.6, distance / 2 - 1);
            else if (type == MutantExtra.ENDER_DRAGON.get()) camera(level, 13 + distance * 0.5, 5.5, distance / 2 + 1, 3, distance / 2 - 1);
            else if (type == MutantExtra.WITHER.get()) camera(level, 8 + distance * 0.4, 3.4, distance / 2 + 1.5, 2.2, distance / 2);
            else if (type == MutantExtra.SPIDER_JOCKEY.get() || type == MutantExtra.CHICKEN_JOCKEY.get() || type == MutantExtra.CHARGED_CREEPER.get()) camera(level, 6 + distance * 0.4, 3, distance / 2 + 1.5, 1.9, distance / 2);
            else if (type == MutantExtra.GIANT.get()) camera(level, 14 + distance * 0.5, 7, distance / 2 + 2, 4.4, distance / 2);
            else if (type == MutantExtra.GHAST.get()) camera(level, 13, 5, distance / 2 + 3, 4, distance / 2);
            else camera(level, water ? 6.4 : 4.5 + distance * 0.4, water ? 2.6 : 2.4, distance / 2 + (water ? 0 : 1.5), 1.4, distance / 2);
        });
        run(8, level -> {
            current = type.create(level);
            current.moveTo(STAGE.x, STAGE.y + (water ? 1 : 0), STAGE.z, 0, 0);
            if (current instanceof io.github.mutantextra.entity.MutantJockey && attack > 3 && attack != 6) MutantTests.half(current, attack == 5 || type == MutantExtra.CHICKEN_JOCKEY.get() && attack == 4 ? 2 : 1);
            level.addFreshEntity(current);
            if (name.endsWith("_treat")) level.addFreshEntity(new net.minecraft.world.entity.item.ItemEntity(level, STAGE.x + 1, STAGE.y, STAGE.z + 2.4, new ItemStack(type == MutantExtra.HORSE.get() ? Items.GOLDEN_CARROT : type == MutantExtra.CAT.get() ? Items.COD : type == MutantExtra.ALLAY.get() ? Items.AMETHYST_SHARD : type == MutantExtra.SNIFFER.get() ? Items.TORCHFLOWER_SEEDS : type == MutantExtra.PARROT.get() ? Items.COOKIE : Items.EMERALD)));
            current.setTarget(prey(level, distance));
            current.queueAttack(attack);
        });
        int now = 8;
        for (int t : ticks) {
            int gap = Math.max(0, t + 2 - now);
            run(gap, level -> {});
            photo(name + "_" + t);
            now += gap + 2;
        }
    }

    private static void portrait(String name, EntityType<? extends MutantMob> type) {
        double[][] views = {{2.7, 2.2, 5.2}, {-5.6, 2.4, 1.2}, {2.6, 3.4, -5.2}};
        run(5, level -> {
            clear(level);
            level.setDayTime(5000);
            MutantMob m = type.create(level);
            m.moveTo(STAGE.x, STAGE.y, STAGE.z, 0, 0);
            m.setNoAi(true);
            level.addFreshEntity(m);
        });
        for (int i = 0; i < 3; i++) {
            double[] v = views[i];
            double far = Math.max(1, Math.max(type.getWidth() / 2.3, type.getHeight() / 3.4));
            run(12, level -> camera(level, v[0] * far, v[1] * far, v[2] * far, 1.35 * far, 0));
            photo(name + "_view" + i);
        }
    }

    private static void death(String name, EntityType<? extends MutantMob> type) {
        run(3, level -> { clear(level); if (type == MutantExtra.ENDER_DRAGON.get()) camera(level, 15, 6, 4, 1.6, 0); else if (type == MutantExtra.GIANT.get()) camera(level, 17, 6.5, 3, 3.6, 0); else camera(level, type == MutantExtra.GHAST.get() ? 11 : 6.5, 2.6, 1.5, 1, 0); });
        run(8, level -> {
            current = type.create(level);
            current.moveTo(STAGE.x, STAGE.y, STAGE.z, 0, 0);
            current.setNoAi(true);
            if (name.endsWith("_alone")) MutantTests.half(current, 2);
            level.addFreshEntity(current);
        });
        run(12, level -> current.kill());
        photo(name + "_death_12");
        run(10, level -> {});
        photo(name + "_death_22");
        run(12, level -> {});
        photo(name + "_death_34");
        run(12, level -> {});
    }

    private static void held(Item item, String name) {
        run(14, level -> {
            clear(level);
            var stand = EntityType.HUSK.create(level);
            stand.moveTo(STAGE.x, STAGE.y, STAGE.z, 0, 0);
            stand.setNoAi(true);
            stand.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(item));
            level.addFreshEntity(stand);
            camera(level, -2.2, 1.6, 2.4, 1, 0);
        });
        photo("item_" + name);
        run(55, level -> {
            clear(level);
            for (ServerPlayer p : level.players()) {
                p.setGameMode(GameType.CREATIVE);
                p.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(item));
            }
        });
        photo("first_" + name);
        if (!(item instanceof net.minecraft.world.item.BowItem)) return;
        run(26, level -> Minecraft.getInstance().options.keyUse.setDown(true));
        photo("first_" + name + "_drawn");
        run(10, level -> Minecraft.getInstance().options.keyUse.setDown(false));
    }

    /** Runs the vanilla spawner for a real player, just out of tracking range, and reports how rare the mutant is. */
    private static void spawns(String biome, boolean water, EntityType<?> want) {
        run(20, level -> {
            clear(level);
            level.setDayTime(want == MutantExtra.BEE.get() ? 1000 : 18000);
            for (ServerPlayer p : level.players()) { p.setGameMode(GameType.CREATIVE); p.teleportTo(level, 0, -60, 0, 0, 0); }
            for (String c : List.of("fill 88 -51 24 120 -51 56 " + (want == MutantExtra.SILVERFISH.get() ? "stone" : "air"), "forceload add 88 24 120 56", "fillbiome 88 -64 24 120 -52 56 " + biome, "fill 92 -60 28 116 -54 52 " + (water ? "water" : want == MutantExtra.STRIDER.get() ? "lava" : "air")))
                level.getServer().getCommands().performPrefixedCommand(level.getServer().createCommandSourceStack(), c);
        });
        count(biome, new BlockPos(104, water || want == MutantExtra.STRIDER.get() ? -57 : -60, 40), want);
    }

    /** A real ocean monument, flooded because a flat world has no sea; guardians spawn by its structure rules, not by biome. */
    private static void monument() {
        run(40, level -> {
            for (ServerPlayer p : level.players()) { p.setGameMode(GameType.CREATIVE); p.getAbilities().flying = true; p.onUpdateAbilities(); p.teleportTo(level, 104, 45, 80, 0, 0); }
            var structure = level.registryAccess().registryOrThrow(Registries.STRUCTURE).getOrThrow(net.minecraft.world.level.levelgen.structure.BuiltinStructures.OCEAN_MONUMENT);
            var chunks = level.getChunkSource();
            var home = new net.minecraft.world.level.ChunkPos(6, 2);
            var start = structure.generate(level.registryAccess(), chunks.getGenerator(), new net.minecraft.world.level.biome.FixedBiomeSource(level.registryAccess().registryOrThrow(Registries.BIOME).getHolderOrThrow(net.minecraft.world.level.biome.Biomes.DEEP_OCEAN)), chunks.randomState(), level.getStructureManager(), 0, home, 0, level, biome -> true);
            var box = start.getBoundingBox();
            net.minecraft.world.level.ChunkPos.rangeClosed(new net.minecraft.world.level.ChunkPos(box.minX() >> 4, box.minZ() >> 4), new net.minecraft.world.level.ChunkPos(box.maxX() >> 4, box.maxZ() >> 4)).forEach(c -> {
                level.getChunk(c.x, c.z).addReferenceForStructure(structure, home.toLong());
                start.placeInChunk(level, level.structureManager(), chunks.getGenerator(), level.random, new net.minecraft.world.level.levelgen.structure.BoundingBox(c.getMinBlockX(), -64, c.getMinBlockZ(), c.getMaxBlockX(), 319, c.getMaxBlockZ()), c);
            });
            level.getChunk(home.x, home.z).setStartForStructure(structure, start);
            for (BlockPos p : BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) if (level.getBlockState(p).isAir()) level.setBlock(p, Blocks.WATER.defaultBlockState(), 2);
            System.out.println("[shots] monument " + box);
            monument = box.getCenter();
        });
        count("monument", null, MutantExtra.GUARDIAN.get());
    }

    private static BlockPos monument;

    private static void count(String place, BlockPos at, EntityType<?> want) { run(5, level -> count(level, place, at == null ? monument : at, want)); }

    private static void count(ServerLevel level, String place, BlockPos at, EntityType<?> want) {
        int others = 0, calls = 0, found = 0, kin = 0;
        String usual = EntityType.getKey(want).getPath().substring(7);
        long end = System.currentTimeMillis() + 4000;
        while (System.currentTimeMillis() < end) {
            calls++;
            net.minecraft.world.level.NaturalSpawner.spawnCategoryForPosition(net.minecraft.world.entity.MobCategory.MONSTER, level, place.equals("monument") ? at.offset(16 * (calls % 3 - 1), 0, 16 * (calls / 3 % 3 - 1)) : at);
            for (Mob m : level.getEntitiesOfClass(Mob.class, new net.minecraft.world.phys.AABB(at).inflate(40, 20, 40))) {
                if (m.getType() == want) found++; else others++;
                if (EntityType.getKey(m.getType()).getPath().equals(usual)) kin++;
                m.discard();
            }
        }
        System.out.println("[spawn] " + place + " " + EntityType.getKey(want) + " x" + found + " vs " + kin + " " + usual + " among " + others + " others, " + calls + " calls");
    }

    /** Everything a mutant can do. One line per attack, in the order of their ids: name, distance, ticks to take pictures at. */
    private static <T extends MutantMob> void show(String name, EntityType<T> type, boolean water, String... attacks) {
        if (!wants(name)) return;
        portrait(name, type);
        for (int i = 0; i < attacks.length; i++) {
            String[] a = attacks[i].split(" ");
            scene(name + "_" + a[0], type, i, Double.parseDouble(a[1]), water, java.util.stream.IntStream.range(2, a.length).map(k -> Integer.parseInt(a[k])).toArray());
        }
        death(name, type);
        if (type == MutantExtra.SPIDER_JOCKEY.get() || type == MutantExtra.CHICKEN_JOCKEY.get()) death(name + "_alone", type);
    }

    private static boolean wants(String name) { return MODE.equals("all") || List.of(MODE.split(",")).contains(name); }

    private static void plan() {
        if (wants("spider")) {
            var t = MutantExtra.SPIDER.get();
            portrait("spider", t);
            scene("spider_bite", t, MutantSpider.BITE, 3, false, 5);
            scene("spider_pounce", t, MutantSpider.POUNCE, 9, false, 8, 17);
            scene("spider_web", t, MutantSpider.WEB, 9, false, 9, 18);
            scene("spider_reel", t, MutantSpider.REEL, 12, false, 12);
            scene("spider_brood", t, MutantSpider.BROOD, 7, false, 22);
            death("spider", t);
        }
        if (wants("drowned")) {
            var t = MutantExtra.DROWNED.get();
            portrait("drowned", t);
            scene("drowned_sweep", t, MutantDrowned.SWEEP, 3, false, 6, 10);
            scene("drowned_slam", t, MutantDrowned.SLAM, 9, false, 13, 26);
            scene("drowned_tridents", t, MutantDrowned.TRIDENTS, 10, false, 16);
            scene("drowned_whirlpool", t, MutantDrowned.WHIRLPOOL, 6, true, 14, 30);
            scene("drowned_dash", t, MutantDrowned.DASH, 8, true, 9, 13);
            death("drowned", t);
        }
        if (wants("slime")) {
            var t = MutantExtra.SLIME.get();
            portrait("slime", t);
            scene("slime_slap", t, MutantSlime.SLAP, 3, false, 6, 9);
            scene("slime_leap", t, MutantSlime.LEAP, 8, false, 9, 20);
            scene("slime_engulf", t, MutantSlime.ENGULF, 3, false, 30);
            scene("slime_spit", t, MutantSlime.SPIT, 9, false, 20, 30);
            death("slime", t);
        }
        if (wants("witch")) {
            var t = MutantExtra.WITCH.get();
            portrait("witch", t);
            scene("witch_barrage", t, MutantWitch.BARRAGE, 8, false, 14, 22);
            scene("witch_hex", t, MutantWitch.HEX, 9, false, 16, 26);
            scene("witch_cauldron", t, MutantWitch.CAULDRON, 4, false, 18, 26);
            scene("witch_drink", t, MutantWitch.DRINK, 8, false, 18);
            death("witch", t);
        }
        if (wants("piglin")) {
            var t = MutantExtra.PIGLIN.get();
            portrait("piglin", t);
            scene("piglin_cleave", t, MutantPiglin.CLEAVE, 3, false, 6, 10);
            scene("piglin_slam", t, MutantPiglin.SLAM, 3, false, 12, 18);
            scene("piglin_charge", t, MutantPiglin.CHARGE, 9, false, 20);
            scene("piglin_throw", t, MutantPiglin.THROW, 9, false, 11, 20);
            scene("piglin_warcry", t, MutantPiglin.WARCRY, 7, false, 22);
            scene("piglin_admire", t, MutantPiglin.ADMIRE, 7, false, 30);
            scene("piglin_stun", t, MutantPiglin.STUN, 7, false, 20);
            death("piglin", t);
        }
        if (wants("ghast")) {
            var t = MutantExtra.GHAST.get();
            portrait("ghast", t);
            scene("ghast_barrage", t, MutantGhast.BARRAGE, 11, false, 14, 26);
            scene("ghast_grab", t, MutantGhast.GRAB, 8, false, 12, 38, 48);
            scene("ghast_wail", t, MutantGhast.WAIL, 8, false, 16);
            scene("ghast_tears", t, MutantGhast.TEARS, 7, false, 50);
            scene("ghast_lash", t, MutantGhast.LASH, 5, false, 11);
            scene("ghast_fallen", t, MutantGhast.FALLEN, 9, false, 50);
            death("ghast", t);
        }
        if (wants("guardian")) {
            var t = MutantExtra.GUARDIAN.get();
            portrait("guardian", t);
            scene("guardian_beam", t, MutantGuardian.BEAM, 11, true, 24, 50);
            scene("guardian_beamland", t, MutantGuardian.BEAM, 11, false, 24, 50);
            scene("guardian_spines", t, MutantGuardian.SPINES, 8, true, 15);
            scene("guardian_charge", t, MutantGuardian.CHARGE, 9, true, 15);
            scene("guardian_curse", t, MutantGuardian.CURSE, 7, true, 27);
            scene("guardian_tail", t, MutantGuardian.TAIL, 4, true, 9);
            scene("guardian_stun", t, MutantGuardian.STUN, 7, true, 20);
            death("guardian", t);
        }
        if (wants("stray")) {
            var t = MutantExtra.STRAY.get();
            portrait("stray", t);
            scene("stray_volley", t, MutantStray.VOLLEY, 10, false, 15, 19);
            scene("stray_glacier", t, MutantStray.GLACIER, 8, false, 12, 24);
            scene("stray_rain", t, MutantStray.RAIN, 9, false, 13, 40);
            scene("stray_bash", t, MutantStray.BASH, 3, false, 5, 9);
            scene("stray_blizzard", t, MutantStray.BLIZZARD, 5, false, 40);
            death("stray", t);
        }
        if (wants("silverfish")) {
            var t = MutantExtra.SILVERFISH.get();
            portrait("silverfish", t);
            scene("silverfish_bite", t, MutantSilverfish.BITE, 3, false, 4, 7);
            scene("silverfish_burrow", t, MutantSilverfish.BURROW, 9, false, 8, 28, 48, 52);
            scene("silverfish_scales", t, MutantSilverfish.SCALES, 8, false, 9, 15);
            scene("silverfish_roll", t, MutantSilverfish.ROLL, 9, false, 11, 20);
            scene("silverfish_swarm", t, MutantSilverfish.SWARM, 8, false, 12, 26);
            scene("silverfish_flipped", t, MutantSilverfish.FLIPPED, 8, false, 25);
            death("silverfish", t);
        }
        if (wants("endermite")) {
            var t = MutantExtra.ENDERMITE.get();
            portrait("endermite", t);
            scene("endermite_slash", t, MutantEndermite.SLASH, 2.6, false, 7, 13);
            scene("endermite_blink", t, MutantEndermite.BLINK, 9, false, 13, 17);
            scene("endermite_orbs", t, MutantEndermite.ORBS, 9, false, 11, 20);
            scene("endermite_spikes", t, MutantEndermite.SPIKES, 6, false, 11, 24);
            scene("endermite_swarm", t, MutantEndermite.SWARM, 8, false, 15, 26);
            death("endermite", t);
        }
        if (wants("magma_cube")) {
            var t = MutantExtra.MAGMA_CUBE.get();
            portrait("magma_cube", t);
            scene("magma_cube_smash", t, MutantMagmaCube.SMASH, 3.4, false, 7, 11);
            scene("magma_cube_leap", t, MutantMagmaCube.LEAP, 10, false, 9, 20, 36);
            scene("magma_cube_erupt", t, MutantMagmaCube.ERUPT, 9, false, 24, 44);
            scene("magma_cube_spikes", t, MutantMagmaCube.SPIKES, 9, false, 11, 24);
            scene("magma_cube_cooled", t, MutantMagmaCube.COOLED, 8, false, 40);
            death("magma_cube", t);
        }
        if (wants("wolf")) {
            var t = MutantExtra.WOLF.get();
            portrait("wolf", t);
            scene("wolf_bite", t, MutantWolf.BITE, 2.8, false, 3, 6);
            scene("wolf_lunge", t, MutantWolf.LUNGE, 9, false, 8, 13);
            scene("wolf_maul", t, MutantWolf.MAUL, 2.8, false, 24, 53);
            scene("wolf_dash", t, MutantWolf.DASH, 9, false, 9, 12);
            scene("wolf_howl", t, MutantWolf.HOWL, 8, false, 16, 30);
            death("wolf", t);
            for (boolean sit : new boolean[]{false, true}) {
                run(5, level -> {
                    clear(level);
                    MutantWolf m = t.create(level);
                    m.moveTo(STAGE.x, STAGE.y, STAGE.z, 0, 0);
                    var tag = new net.minecraft.nbt.CompoundTag();
                    m.saveWithoutId(tag);
                    tag.putUUID("Owner", level.players().get(0).getUUID());
                    tag.putBoolean("Sitting", sit);
                    tag.putBoolean("NoAI", true);
                    m.load(tag);
                    level.addFreshEntity(m);
                });
                run(12, level -> camera(level, 4, 2.4, 3.6, 1.2, 0));
                photo("wolf_tame_" + sit);
            }
        }
        if (wants("chicken")) {
            var t = MutantExtra.CHICKEN.get();
            portrait("chicken", t);
            scene("chicken_peck", t, MutantChicken.PECK, 2.8, false, 5, 7);
            scene("chicken_eggs", t, MutantChicken.EGGS, 10, false, 18, 38);
            scene("chicken_talons", t, MutantChicken.TALONS, 8, false, 14, 26);
            scene("chicken_gale", t, MutantChicken.GALE, 6, false, 13, 22);
            scene("chicken_crow", t, MutantChicken.CROW, 7, false, 17);
            scene("chicken_feed", t, MutantChicken.FEED, 8, false, 9);
            death("chicken", t);
        }
        if (wants("sheep2")) {
            scene("sheep_spark", MutantExtra.SHEEP.get(), MutantSheep.SPARK, 6, false, 15, 17, 18);
            scene("sheep_stomp", MutantExtra.SHEEP.get(), MutantSheep.STOMP, 6, false, 13, 18, 20);
        }
        if (wants("sheep")) {
            var t = MutantExtra.SHEEP.get();
            portrait("sheep", t);
            scene("sheep_butt", t, MutantSheep.BUTT, 3, false, 6, 10);
            scene("sheep_spark", t, MutantSheep.SPARK, 8, false, 15, 19);
            scene("sheep_wool", t, MutantSheep.WOOL, 9, false, 18, 32);
            scene("sheep_stomp", t, MutantSheep.STOMP, 6, false, 13, 20);
            scene("sheep_graze", t, MutantSheep.GRAZE, 8, false, 20);
            run(0, level -> { if (current instanceof MutantSheep s) s.setWoolly(false); });
            run(4, level -> {});
            photo("sheep_graze_shorn");
            death("sheep", t);
        }
        if (wants("cow")) {
            var t = MutantExtra.COW.get();
            portrait("cow", t);
            scene("cow_gore", t, MutantCow.GORE, 3, false, 5, 10);
            scene("cow_charge", t, MutantCow.CHARGE, 10, false, 8, 24);
            scene("cow_milk", t, MutantCow.MILK, 6, false, 18, 30);
            scene("cow_stampede", t, MutantCow.STAMPEDE, 11, false, 16, 34);
            scene("cow_quake", t, MutantCow.QUAKE, 5, false, 11, 17);
            scene("cow_stunned", t, MutantCow.STUNNED, 7, false, 30);
            death("cow", t);
        }
        if (wants("villager")) {
            var t = MutantExtra.VILLAGER.get();
            portrait("villager", t);
            scene("villager_hammer", t, MutantVillager.HAMMER, 3, false, 6, 9, 18);
            scene("villager_smash", t, MutantVillager.SMASH, 3.2, false, 13, 17);
            scene("villager_emeralds", t, MutantVillager.EMERALDS, 9, false, 12, 20);
            scene("villager_anvils", t, MutantVillager.ANVILS, 10, false, 16, 34);
            scene("villager_bell", t, MutantVillager.BELL, 8, false, 12, 32);
            scene("villager_stuck", t, MutantVillager.STUCK, 7, false, 14, 53);
            death("villager", t);
        }
        if (wants("golem")) {
            var t = MutantExtra.GOLEM.get();
            portrait("golem", t);
            scene("golem_swing", t, MutantGolem.SWING, 3.4, false, 6, 11);
            scene("golem_fist", t, MutantGolem.FIST, 10, false, 12, 18, 30);
            scene("golem_guard", t, MutantGolem.GUARD, 4, false, 30, 54);
            scene("golem_spin", t, MutantGolem.SPIN, 6, false, 20, 27);
            scene("golem_pound", t, MutantGolem.POUND, 7, false, 10, 23, 33);
            scene("golem_staggered", t, MutantGolem.STAGGERED, 7, false, 30);
            death("golem", t);
        }
        if (wants("vindicator")) {
            var t = MutantExtra.VINDICATOR.get();
            portrait("vindicator", t);
            scene("vindicator_chop", t, MutantVindicator.CHOP, 3, false, 5, 9, 18);
            scene("vindicator_hatchets", t, MutantVindicator.HATCHETS, 9, false, 7, 12, 20);
            scene("vindicator_leap", t, MutantVindicator.LEAP, 9, false, 8, 17, 26, 34);
            scene("vindicator_rush", t, MutantVindicator.RUSH, 7, false, 9, 17, 35);
            scene("vindicator_rage", t, MutantVindicator.RAGE, 7, false, 9, 14, 25, 40, 60);
            scene("vindicator_stunned", t, MutantVindicator.STUNNED, 7, false, 30);
            death("vindicator", t);
        }
        if (wants("pillager")) {
            var t = MutantExtra.PILLAGER.get();
            portrait("pillager", t);
            scene("pillager_bolt", t, MutantPillager.BOLT, 11, false, 16, 22, 26);
            scene("pillager_barrage", t, MutantPillager.BARRAGE, 9, false, 20, 30);
            scene("pillager_rockets", t, MutantPillager.ROCKETS, 11, false, 16, 26, 36);
            scene("pillager_butt", t, MutantPillager.BUTT, 2.8, false, 5, 9, 17);
            scene("pillager_banner", t, MutantPillager.BANNER, 8, false, 16, 36);
            scene("pillager_reload", t, MutantPillager.RELOAD, 8, false, 24, 40);
            scene("pillager_jammed", t, MutantPillager.JAMMED, 8, false, 4, 30);
            death("pillager", t);
        }
        if (wants("ravager")) {
            var t = MutantExtra.RAVAGER.get();
            portrait("ravager", t);
            scene("ravager_bite", t, MutantRavager.BITE, 3.6, false, 6, 10);
            scene("ravager_gore", t, MutantRavager.GORE, 11, false, 12, 22, 30);
            scene("ravager_roar", t, MutantRavager.ROAR, 5, false, 11, 18, 26);
            scene("ravager_boulders", t, MutantRavager.BOULDERS, 11, false, 14, 23, 34, 46);
            scene("ravager_kick", t, MutantRavager.KICK, -3.6, false, 6, 9);
            scene("ravager_stunned", t, MutantRavager.STUNNED, 7, false, 30);
            run(3, level -> { clear(level); camera(level, 7, 3.4, 4.5, 2.4, 0); });
            run(12, level -> { // with somebody in the saddle
                MutantMob m = t.create(level);
                m.moveTo(STAGE.x, STAGE.y, STAGE.z, 0, 0);
                m.setNoAi(true);
                level.addFreshEntity(m);
                var rider = EntityType.PILLAGER.create(level);
                rider.moveTo(STAGE.x, STAGE.y, STAGE.z, 0, 0);
                rider.setNoAi(true);
                rider.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(net.minecraft.world.item.Items.CROSSBOW));
                level.addFreshEntity(rider);
                rider.startRiding(m, true);
            });
            photo("ravager_rider");
            death("ravager", t);
        }
        show("zombified_piglin", MutantExtra.ZOMBIFIED_PIGLIN.get(), false, "cut 3 8 12", "whirl 6 14 30", "grasp 7 14 17 27", "horde 7 12 30", "dizzy 7 24");
        show("piglin_brute", MutantExtra.PIGLIN_BRUTE.get(), false, "swing 4 8 13", "slam 6 16 20 26", "hurl 10 10 18 24 34", "ram 9 10 20", "shed 6 9 13 30", "stunned 7 24");
        show("zoglin", MutantExtra.ZOGLIN.get(), false, "gore 3 7 12", "rampage 10 6 14 40", "rot 5 12 24 34", "thrash 3 9 14", "stunned 7 24");
        show("strider", MutantExtra.STRIDER.get(), false, "stomp 3 10 15", "spit 10 14 24 34", "stride 9 8 18 26", "sweep 3 8 13", "shiver 7 24");
        show("polar_bear", MutantExtra.POLAR_BEAR.get(), false, "maul 3 10 16", "roar 6 14 26", "boulder 11 13 22 30", "slide 9 16 26", "stunned 7 24");
        show("goat", MutantExtra.GOAT.get(), false, "butt 3 8 12", "ram 10 10 20 30", "leap 9 10 22 40", "scream 7 16 28", "stunned 7 24");
        show("panda", MutantExtra.PANDA.get(), false, "staff 4 10 22", "roll 9 14 20 28", "throw 10 14 22", "sneeze 5 15 19", "eat 7 24 40", "dizzy 7 24");
        show("fox", MutantExtra.FOX.get(), false, "bite 3 7 15", "pounce 9 9 18 26", "foxfire 11 20 32 44", "steal 8 6 14", "vanish 9 6 14", "stuck 6 24");
        show("squid", MutantExtra.SQUID.get(), true, "slap 3.5 7 10 20", "ink 5 12 20", "grab 7 14 30 60", "bombs 10 12 24 36", "jet 10 14 20 26", "stunned 7 24");
        show("glow_squid", MutantExtra.GLOW_SQUID.get(), true, "tendrils 3 9 18", "flash 7 14 16", "lure 10 20 50", "orbs 11 16 30 44", "blackout 7 24");
        show("dolphin", MutantExtra.DOLPHIN.get(), true, "snap 2.6 5 8", "leap 10 12 20 28", "sonar 10 12 21", "tail 3 7 11", "play 9 20 40");
        show("pufferfish", MutantExtra.PUFFERFISH.get(), true, "bite 2.4 6 9", "puff 4 6 10 16", "bounce 7 10 16 30", "volley 10 14 24", "fizzle 6 10 40");
        show("turtle", MutantExtra.TURTLE.get(), false, "chomp 3.4 7 11", "spin 9 12 20 30", "jet 8 16 30", "scutes 11 14 20 28", "shell 5 20 61", "flipped 7 24");
        if (wants("pufferfish")) scene("pufferfish_stranded", MutantExtra.PUFFERFISH.get(), MutantPufferfish.FIZZLE, 6, false, 6, 44);
        if (wants("swimming")) scene("turtle_swimming", MutantExtra.TURTLE.get(), MutantTurtle.CHOMP, 9, true, 30, 40);
        show("cod", MutantExtra.COD.get(), true, "bite 2.8 6 9", "school 9 14 24 36", "ram 9 13 20", "whirl 5 20 40", "stunned 7 24");
        show("salmon", MutantExtra.SALMON.get(), true, "snap 2.8 7 10", "surge 8 12 18 42", "leap 8 12 24", "geyser 8 10 17", "beached 7 24");
        show("tropical_fish", MutantExtra.TROPICAL_FISH.get(), true, "bite 2.6 5 8", "thorns 9 14 20 28", "slash 8 13 18", "bubbles 8 14 24 36", "molt 7 21 26 40");
        show("axolotl", MutantExtra.AXOLOTL.get(), false, "bite 2.8 6 9", "roll 9 14 22", "tail 3 8 13", "mist 5 13 26", "dead 6 24 60 101");
        show("tadpole", MutantExtra.TADPOLE.get(), true, "bite 2.3 4 7", "wriggle 8 14 22", "jelly 8 12 22 32", "grow 7 40 112 124", "stunned 7 24");
        show("frog", MutantExtra.FROG.get(), false, "snap 2.8 6 9", "tongue 10 12 16 19 26", "swallow 7 1", "leap 10 13 22 40", "croak 6 16 27", "stuck 6 10 30");
        if (wants("pond")) {
            scene("frog_meal", MutantExtra.FROG.get(), MutantFrog.TONGUE, 6, false, 30, 45, 60, 85);
            scene("axolotl_swimming", MutantExtra.AXOLOTL.get(), MutantAxolotl.ROLL, 9, true, 6, 20, 56);
            scene("frog_swimming", MutantExtra.FROG.get(), MutantFrog.CROAK, 9, true, 16, 60, 70);
            spawns("minecraft:swamp", true, MutantExtra.TADPOLE.get());
        }
        show("horse", MutantExtra.HORSE.get(), false, "stomp 3 12 18 24", "gallop 10 8 20 30", "kick 3 9 12 16", "neigh 7 12 18 26", "treat 7 20 40", "stunned 7 24");
        if (wants("treat")) scene("horse_treat", MutantExtra.HORSE.get(), MutantHorse.TREAT, 7, false, 1, 20, 40, 66);
        show("donkey", MutantExtra.DONKEY.get(), false, "kick 3 9 12 16", "cargo 9 12 20 32", "bray 7 14 20 34", "stubborn 5 4 30 70", "spill 7 20");
        show("mule", MutantExtra.MULE.get(), false, "bite 3 9 14 20", "whirl 5 14 24 34", "toss 2.8 8 13 22 28", "zigzag 10 8 20 34", "quarrel 7 12 22 40");
        show("skeleton_horse", MutantExtra.SKELETON_HORSE.get(), false, "stomp 3 12 18 24", "bolt 9 16 21 37", "ribs 9 12 16 28", "gallop 10 8 20", "riders 9 12 23 30", "stunned 7 24");
        show("zombie_horse", MutantExtra.ZOMBIE_HORSE.get(), false, "stomp 3 12 18 24", "gallop 10 8 20 40", "vomit 6 12 20 32", "head 9 9 15 24 50 80");
        show("camel", MutantExtra.CAMEL.get(), false, "slam 3.4 10 16 20", "dash 9 10 17 24", "spit 9 15 21 30", "sandstorm 5 20 40 60", "drink 6 12 30 60", "winded 7 24");
        show("llama", MutantExtra.LLAMA.get(), false, "butt 2.9 6 10 14", "spit 9 12 20 33", "gob 9 18 23 34 44", "caravan 9 14 24", "dry 6 12 40");
        show("trader_llama", MutantExtra.TRADER_LLAMA.get(), false, "lance 10 10 20 34", "whirl 3.4 12 15 20", "dye 9 12 20 34 44", "bell 6 13 25", "panic 6 10 30");
        show("wandering_trader", MutantExtra.WANDERING_TRADER.get(), false, "staff 2.6 6 10 20", "flasks 9 12 16 30 40", "vanish 9 10 20 42 48 54", "wares 9 12 20 36", "milk 6 12 40", "treat 6 10 40 50", "stunned 6 24");
        if (wants("coats")) for (String coat : new String[]{"creamy", "white", "brown", "gray"}) run(6, level -> {
            if (coat.equals("creamy")) { clear(level); camera(level, 9, 3.2, 3, 1.6, 3); }
            MutantLlama one = MutantExtra.LLAMA.get().create(level);
            int i = List.of("creamy", "white", "brown", "gray").indexOf(coat);
            one.wear(i);
            one.moveTo(STAGE.x, STAGE.y, STAGE.z - 3 + i * 3.4, 60, 0);
            one.setNoAi(true);
            level.addFreshEntity(one);
        });
        if (wants("coats")) { run(10, level -> {}); photo("llama_coats"); }
        show("cat", MutantExtra.CAT.get(), false, "claw 2.6 5 8 19 30", "pounce 9 10 19 24", "hiss 5 10 14 22", "hairball 8 9 26 34", "treat 6 20 50", "rise 6 6 24 30");
        show("ocelot", MutantExtra.OCELOT.get(), false, "bite 2.6 6 9", "slashes 8 6 11 28", "rake 2.6 7 14 22 40", "stalk 9 8 14 40", "spooked 5 8 20 50");
        show("parrot", MutantExtra.PARROT.get(), false, "peck 8 8 14 20", "plumes 8 11 16 28", "mimic 6 8 24 37 42", "dance 6 1", "treat 6 10 40");
        show("bat", MutantExtra.BAT.get(), false, "bite 8 8 14 20", "screech 7 12 16 27", "swarm 8 12 22 40", "swoop 9 10 18 26", "stunned 6 10 40");
        show("mooshroom", MutantExtra.MOOSHROOM.get(), false, "gore 3 8 11 15", "spores 6 12 20 36", "lob 9 12 18 36", "ring 5 12 18 23 30", "feast 6 20 40", "stunned 6 24");
        if (wants("skins")) {
            run(6, level -> { clear(level); camera(level, 13, 3.4, 3, 1.4, 3); });
            run(10, level -> {
                for (int i = 0; i < 11; i++) {
                    MutantMob one = (i < 4 ? MutantExtra.CAT : i < 9 ? MutantExtra.PARROT : MutantExtra.MOOSHROOM).get().create(level);
                    if (one instanceof MutantCat cat) cat.wear(i);
                    if (one instanceof MutantParrot parrot) parrot.wear(i - 4);
                    if (one instanceof MutantMooshroom shroom) shroom.setBrown(i == 10);
                    one.moveTo(STAGE.x - (i < 4 ? 0 : i < 9 ? 1 : 5), STAGE.y + (i > 3 && i < 9 ? 3 : 0), STAGE.z - 3 + (i < 4 ? i * 3.6 : i < 9 ? (i - 4) * 3.2 - 1 : (i - 9) * 7 + 1), -60, 0);
                    one.setNoAi(true);
                    level.addFreshEntity(one);
                }
            });
            photo("wild_skins");
        }
        show("allay", MutantExtra.ALLAY.get(), false, "throw 9 9 14 22", "snatch 8 8 14 20", "gather 7 14 38 48", "song 9 14 24 40", "treat 6 10 40");
        show("sniffer", MutantExtra.SNIFFER.get(), false, "butt 3.4 8 12 16", "clods 11 12 18 30", "sow 5 12 20 26 34", "sneeze 9 20 38 43 50", "flop 9 14 24 32", "treat 7 20 60");
        show("cave_spider", MutantExtra.CAVE_SPIDER.get(), false, "bite 2.4 5 8", "flurry 6 6 11 16", "venom 9 10 14 24", "quills 5 12 18 30", "drop 7 7 20 40 58", "stunned 5 10 40");
        show("vex", MutantExtra.VEX.get(), false, "slash 3 6 9 20 31", "lunge 9 8 14 34", "blades 9 12 20 36", "sink 8 14 20 34 40", "call 7 20 26", "stunned 5 10 40");
        show("illusioner", MutantExtra.ILLUSIONER.get(), false, "slash 2.4 6 10 15", "volley 9 8 13 26", "rain 9 12 30 44", "dazzle 8 12 22 28", "mirror 6 10 16 22 34", "stunned 6 24");
        show("elder_guardian", MutantExtra.ELDER_GUARDIAN.get(), true, "beam 11 24 40", "prisms 11 20 40", "ram 9 8 15", "judgement 9 18 26", "maelstrom 9 24 54", "stun 8 24", "call 9 26");
        show("giant", MutantExtra.GIANT.get(), false, "stomp 4 10 17", "smash 8 18 27 32", "grab 4.5 14 24 50 63 68", "hurl 14 12 30 40 52", "roar 9 12 24", "kneel 8 30");
        show("warden", MutantExtra.WARDEN.get(), false, "claw 3 6 10 18 22", "slam 8 16 22 32", "sonic 9 14 30 35 42", "rings 8 12 20 36 48", "souls 9 20 34 48", "burrow 9 8 16 30 48 56 64", "sniff 8 14 30", "deafened 7 14 60");
        show("wither", MutantExtra.WITHER.get(), false, "skulls 11 14 26 40", "reap 3 8 13 21", "charge 11 12 22 30", "graves 10 14 24 40", "nova 8 30 66 72", "spent 7 12 60", "call 9 26");
        show("ender_dragon", MutantExtra.ENDER_DRAGON.get(), false, "bite 6 6 11", "tail 6 8 13 17 22", "breath 9 14 26 50", "fire 12 19 34 62", "dive 11 6 20 36 46 54 64", "crystals 9 24 50", "gust 6 8 14 26", "stunned 8 14 60");
        show("killer_bunny", MutantExtra.KILLER_BUNNY.get(), false, "bite 1.8 3 6 10", "lunge 7 8 13 17 24", "flurry 4 10 13 20 28", "throat 4 9 14 28 36 66", "call 7 7 20", "stunned 5 8 40");
        show("spider_jockey", MutantExtra.SPIDER_JOCKEY.get(), false, "bite 3 3 7", "volley 10 9 13 26", "ambush 9 8 13 20 28 36", "snare 9 7 10 16 30", "scuttle 7 6 12 20", "backflip 2.4 5 9 14 20", "split 7 6 13 18 28", "grief 5 10 40");
        show("chicken_jockey", MutantExtra.CHICKEN_JOCKEY.get(), false, "peck 2.6 4 7 12", "joust 11 10 17 24 30", "swoop 7 7 11 20 30 38", "hatch 6 10 20 30", "flurry 2.2 4 7 24 37", "tantrum 3 7 16 24", "split 7 6 13 18 28", "grief 5 10 40");
        show("charged_creeper", MutantExtra.CHARGED_CREEPER.get(), false, "shock 2.6 5 10", "arc 9 14 21 26", "fence 8 12 24 40", "blink 9 10 17 20 26", "overload 6 10 30 45 48 54", "stunned 5 10 50");
        if (wants("evoker")) {
            var t = MutantExtra.EVOKER.get();
            portrait("evoker", t);
            scene("evoker_ring", t, MutantEvoker.RING, 3, false, 9, 22);
            scene("evoker_lines", t, MutantEvoker.LINES, 11, false, 14, 28);
            scene("evoker_maw", t, MutantEvoker.MAW, 8, false, 18, 30);
            scene("evoker_vexes", t, MutantEvoker.VEXES, 8, false, 20, 28);
            scene("evoker_lift", t, MutantEvoker.LIFT, 9, false, 35, 50);
            scene("evoker_revive", t, MutantEvoker.REVIVE, 7, false, 12, 30);
            scene("evoker_dazed", t, MutantEvoker.DAZED, 7, false, 30);
            death("evoker", t);
        }
        if (wants("bee")) {
            var t = MutantExtra.BEE.get();
            portrait("bee", t);
            scene("bee_sting", t, MutantBee.STING, 8, false, 11, 17);
            scene("bee_needles", t, MutantBee.NEEDLES, 9, false, 14, 20);
            scene("bee_honey", t, MutantBee.HONEY, 8, false, 14, 34);
            scene("bee_swarm", t, MutantBee.SWARM, 8, false, 12, 20);
            scene("bee_buzz", t, MutantBee.BUZZ, 4, false, 18);
            scene("bee_groggy", t, MutantBee.GROGGY, 7, false, 50);
            death("bee", t);
        }
        if (wants("rabbit")) {
            var t = MutantExtra.RABBIT.get();
            portrait("rabbit", t);
            scene("rabbit_jab", t, MutantRabbit.JAB, 2.6, false, 4, 9);
            scene("rabbit_kick", t, MutantRabbit.KICK, 2.6, false, 8, 13);
            scene("rabbit_bounce", t, MutantRabbit.BOUNCE, 8, false, 12, 18, 30);
            scene("rabbit_carrots", t, MutantRabbit.CARROTS, 9, false, 9, 13);
            scene("rabbit_frenzy", t, MutantRabbit.FRENZY, 7, false, 10, 18);
            scene("rabbit_cower", t, MutantRabbit.COWER, 7, false, 24);
            death("rabbit", t);
        }
        if (wants("spawns") || wants("monument")) monument();
        if (wants("spawns") || wants("villagespawns")) spawns("minecraft:dark_forest", false, MutantExtra.EVOKER.get());
        if (wants("spawns") || wants("raidspawns")) spawns("minecraft:dark_forest", false, MutantExtra.VINDICATOR.get());
        if (wants("spawns") || wants("beespawns")) {
            spawns("minecraft:plains", false, MutantExtra.BEE.get());
            spawns("minecraft:meadow", false, MutantExtra.BEE.get());
        }
        if (wants("herd")) scene("cow_stampede", MutantExtra.COW.get(), MutantCow.STAMPEDE, 11, false, 34);
        if (wants("spawns") || wants("newspawns")) {
            spawns("minecraft:windswept_hills", false, MutantExtra.SILVERFISH.get());
            spawns("minecraft:stony_peaks", false, MutantExtra.SILVERFISH.get());
            spawns("minecraft:end_highlands", false, MutantExtra.ENDERMITE.get());
            spawns("minecraft:nether_wastes", false, MutantExtra.MAGMA_CUBE.get());
            spawns("minecraft:basalt_deltas", false, MutantExtra.MAGMA_CUBE.get());
        }
        if (wants("spawns")) {
            spawns("minecraft:snowy_plains", false, MutantExtra.STRAY.get());
            spawns("minecraft:nether_wastes", false, MutantExtra.GHAST.get());
            spawns("minecraft:soul_sand_valley", false, MutantExtra.GHAST.get());
            spawns("minecraft:basalt_deltas", false, MutantExtra.GHAST.get());
            spawns("minecraft:plains", false, MutantExtra.SPIDER.get());
            spawns("minecraft:plains", false, MutantExtra.WITCH.get());
            spawns("minecraft:swamp", false, MutantExtra.SLIME.get());
            spawns("minecraft:river", true, MutantExtra.DROWNED.get());
            spawns("minecraft:ocean", true, MutantExtra.DROWNED.get());
            spawns("minecraft:nether_wastes", false, MutantExtra.PIGLIN.get());
        }
        if (wants("items")) {
            held(MutantExtra.DROWNED_ANCHOR.get(), "anchor");
            held(MutantExtra.GILDED_CLEAVER.get(), "cleaver");
            held(MutantExtra.WEB_SLINGER.get(), "slinger");
            held(MutantExtra.SLIME_CORE.get(), "core");
            held(MutantExtra.WITCH_FLASK.get(), "flask");
            held(MutantExtra.WAILING_HEART.get(), "heart");
            held(MutantExtra.ABYSSAL_EYE.get(), "eye");
            held(MutantExtra.GLACIAL_BOW.get(), "bow");
        }
        if (wants("items") || wants("animalitems")) {
            held(MutantExtra.ALPHA_FANG.get(), "fang");
            held(MutantExtra.GALE_WING.get(), "wing");
            held(MutantExtra.THUNDER_HORN.get(), "horn");
        }
        if (wants("items") || wants("farmitems")) {
            held(MutantExtra.STAMPEDE_BELL.get(), "bell");
            held(MutantExtra.QUEENS_STINGER.get(), "stinger");
            held(MutantExtra.LUCKY_PAW.get(), "paw");
        }
        if (wants("spawns") || wants("oddspawns")) {
            spawns("minecraft:plains", false, MutantExtra.SPIDER_JOCKEY.get());
            spawns("minecraft:plains", false, MutantExtra.CHICKEN_JOCKEY.get());
            spawns("minecraft:plains", false, MutantExtra.CHARGED_CREEPER.get()); // none in fine weather
            run(130, level -> level.setWeatherParameters(0, 100000, true, true));
            spawns("minecraft:plains", false, MutantExtra.CHARGED_CREEPER.get());
            run(5, level -> level.setWeatherParameters(100000, 0, false, false));
        }
        if (wants("spawns") || wants("netherspawns")) {
            spawns("minecraft:nether_wastes", false, MutantExtra.ZOMBIFIED_PIGLIN.get());
            spawns("minecraft:crimson_forest", false, MutantExtra.ZOGLIN.get());
            spawns("minecraft:nether_wastes", false, MutantExtra.STRIDER.get());
        }
        if (wants("items") || wants("netheritems")) {
            held(MutantExtra.CURSED_FALCHION.get(), "falchion");
            held(MutantExtra.BASTION_FLAIL.get(), "flail");
            held(MutantExtra.ROTTEN_TUSK.get(), "tusk");
            held(MutantExtra.LAVA_STILT.get(), "stilt");
        }
        if (wants("items") || wants("items2")) {
            held(MutantExtra.GLACIER_PAW.get(), "paw");
            held(MutantExtra.ECHO_HORN.get(), "horn");
            held(MutantExtra.BAMBOO_STAFF.get(), "staff");
            held(MutantExtra.FOXFIRE_TAIL.get(), "tail");
        }
        if (wants("items") || wants("items3")) {
            held(MutantExtra.KRAKEN_INK.get(), "sac");
            held(MutantExtra.ABYSS_LANTERN.get(), "lantern");
            held(MutantExtra.SONAR_FIN.get(), "fin");
            held(MutantExtra.PUFFER_MACE.get(), "mace");
            held(MutantExtra.TIDEWORN_SHELL.get(), "shell");
        }
        if (wants("items") || wants("items4")) {
            held(MutantExtra.SHOAL_CROWN.get(), "crown");
            held(MutantExtra.CATARACT_HARPOON.get(), "harpoon");
            held(MutantExtra.CORAL_FAN.get(), "fan");
            held(MutantExtra.REGROWN_GILL.get(), "gill");
            held(MutantExtra.SPAWN_SAC.get(), "sac2");
            held(MutantExtra.FROG_TONGUE.get(), "tongue");
        }
        if (wants("items") || wants("items5")) {
            held(MutantExtra.EIGHTFOLD_SHOE.get(), "shoe");
            held(MutantExtra.TRADERS_SADDLEBAG.get(), "saddlebag");
            held(MutantExtra.QUARREL_BIT.get(), "bit");
            held(MutantExtra.STORM_RIB.get(), "rib");
            held(MutantExtra.ROTTEN_SKULL.get(), "skull");
        }
        if (wants("items") || wants("items6")) {
            held(MutantExtra.DUNE_WATERSKIN.get(), "waterskin");
            held(MutantExtra.SPIT_GLAND.get(), "gland");
            held(MutantExtra.CARAVAN_LANCE.get(), "lance");
            held(MutantExtra.PEDDLERS_LANTERN.get(), "lantern");
        }
        if (wants("items") || wants("items7")) {
            held(MutantExtra.NINTH_BELL.get(), "bell");
            held(MutantExtra.STALKERS_CLAW.get(), "claw2");
            held(MutantExtra.MIMIC_CREST.get(), "crest");
            held(MutantExtra.ECHO_WING.get(), "echo");
            held(MutantExtra.SPORE_STAFF.get(), "spore");
        }
        if (wants("items") || wants("items8")) {
            held(MutantExtra.GATHERERS_CHIME.get(), "chime");
            held(MutantExtra.PRIMEVAL_SEED.get(), "seed");
            held(MutantExtra.VENOM_FANG.get(), "venomfang");
            held(MutantExtra.VEXING_BLADE.get(), "vexblade");
        }
        if (wants("items") || wants("items9")) {
            held(MutantExtra.MIRAGE_GLASS.get(), "mirage");
            held(MutantExtra.COLOSSUS_KNUCKLE.get(), "knuckle");
            held(MutantExtra.ELDERS_PRISM.get(), "prismeye");
        }
        if (wants("items") || wants("items10")) {
            held(MutantExtra.HEART_OF_THE_DEEP.get(), "deepheart");
        }
        if (wants("items") || wants("items11")) {
            held(MutantExtra.SOULREAPER.get(), "soulreaper");
            held(MutantExtra.WYRM_HORN.get(), "wyrmhorn");
        }
        if (wants("items") || wants("items12")) {
            held(MutantExtra.VORPAL_FANG.get(), "vorpalfang");
            held(MutantExtra.RATTLEBOW.get(), "rattlebow");
            held(MutantExtra.JOUSTING_LANCE.get(), "lance");
            held(MutantExtra.STORM_CORE.get(), "stormcore");
        }
        if (wants("items") || wants("raiditems")) {
            held(MutantExtra.EXECUTIONERS_AXE.get(), "executioner");
            held(MutantExtra.SIEGE_CROSSBOW.get(), "crossbow");
            held(MutantExtra.RAVAGER_HORN.get(), "horn");
        }
        if (wants("items") || wants("villageitems")) {
            held(MutantExtra.MASTERS_MAUL.get(), "maul");
            held(MutantExtra.ROCKET_FIST.get(), "fist");
            held(MutantExtra.FANG_GRIMOIRE.get(), "grimoire");
        }
        if (wants("items") || wants("newitems")) {
            held(MutantExtra.STONEGNAWER.get(), "gnawer");
            held(MutantExtra.RIFT_SCYTHE.get(), "scythe");
            held(MutantExtra.VOLCANIC_GAUNTLET.get(), "gauntlet");
        }
    }
}
