package io.github.mutantextra.harness;

import io.github.mutantextra.MutantExtra;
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
        for (BlockPos p : BlockPos.betweenClosed(-12, -60, -6, 12, -52, 22)) if (!level.getBlockState(p).isAir()) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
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
            if (water) for (BlockPos p : BlockPos.betweenClosed(-8, -60, -5, 8, -56, 14)) level.setBlock(p, (p.getX() == -8 || p.getX() == 8 || p.getZ() == -5 || p.getZ() == 14 ? Blocks.GLASS : Blocks.WATER).defaultBlockState(), 2);
            camera(level, water ? 6.4 : 4.5 + distance * 0.4, water ? 2.6 : 2.4, distance / 2 + (water ? 0 : 1.5), 1.4, distance / 2);
        });
        run(8, level -> {
            current = type.create(level);
            current.moveTo(STAGE.x, STAGE.y + (water ? 1 : 0), STAGE.z, 0, 0);
            level.addFreshEntity(current);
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
            run(12, level -> camera(level, v[0], v[1], v[2], 1.35, 0));
            photo(name + "_view" + i);
        }
    }

    private static void death(String name, EntityType<? extends MutantMob> type) {
        run(3, level -> { clear(level); camera(level, 6.5, 2.6, 1.5, 1, 0); });
        run(8, level -> {
            current = type.create(level);
            current.moveTo(STAGE.x, STAGE.y, STAGE.z, 0, 0);
            current.setNoAi(true);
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
    }

    /** Runs the vanilla spawner for a real player, just out of tracking range, and reports how rare the mutant is. */
    private static void spawns(String biome, boolean water, EntityType<?> want) {
        run(20, level -> {
            clear(level);
            level.setDayTime(18000);
            for (ServerPlayer p : level.players()) { p.setGameMode(GameType.CREATIVE); p.teleportTo(level, 0, -60, 0, 0, 0); }
            for (String c : List.of("forceload add 88 24 120 56", "fillbiome 88 -64 24 120 -52 56 " + biome, "fill 92 -60 28 116 -54 52 " + (water ? "water" : "air")))
                level.getServer().getCommands().performPrefixedCommand(level.getServer().createCommandSourceStack(), c);
        });
        run(5, level -> {
            int others = 0, calls = 0, found = 0, kin = 0;
            String usual = EntityType.getKey(want).getPath().substring(7);
            long end = System.currentTimeMillis() + 4000;
            while (System.currentTimeMillis() < end) {
                calls++;
                net.minecraft.world.level.NaturalSpawner.spawnCategoryForPosition(net.minecraft.world.entity.MobCategory.MONSTER, level, new BlockPos(104, water ? -57 : -60, 40));
                for (Mob m : level.getEntitiesOfClass(Mob.class, new net.minecraft.world.phys.AABB(70, -64, 10, 136, -40, 70))) {
                    if (m.getType() == want) found++; else others++;
                    if (EntityType.getKey(m.getType()).getPath().equals(usual)) kin++;
                    m.discard();
                }
            }
            System.out.println("[spawn] " + biome + " " + EntityType.getKey(want) + " x" + found + " vs " + kin + " " + usual + " among " + others + " others, " + calls + " calls");
        });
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
        if (wants("spawns")) {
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
        }
    }
}
