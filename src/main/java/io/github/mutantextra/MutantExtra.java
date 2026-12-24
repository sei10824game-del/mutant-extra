package io.github.mutantextra;

import io.github.mutantextra.entity.AcidGlob;
import io.github.mutantextra.entity.HexBolt;
import io.github.mutantextra.entity.MutantDrowned;
import io.github.mutantextra.entity.MutantMob;
import io.github.mutantextra.entity.MutantPiglin;
import io.github.mutantextra.entity.MutantSlime;
import io.github.mutantextra.entity.MutantSpider;
import io.github.mutantextra.entity.MutantWitch;
import io.github.mutantextra.entity.ThrownCleaver;
import io.github.mutantextra.entity.TidalWave;
import io.github.mutantextra.entity.WebShot;
import io.github.mutantextra.item.MutantItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.EntityMountEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

@Mod(MutantExtra.ID)
public class MutantExtra {
    public static final String ID = "mutantextra";

    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);

    public static final RegistryObject<EntityType<MutantSpider>> SPIDER = mutant("mutant_spider", MutantSpider::new, 2.4F, 1.9F, 0x2C211D, 0xA6FF3A);
    public static final RegistryObject<EntityType<MutantDrowned>> DROWNED = mutant("mutant_drowned", MutantDrowned::new, 1.8F, 2.9F, 0x3A776B, 0xCF4568);
    public static final RegistryObject<EntityType<MutantSlime>> SLIME = mutant("mutant_slime", MutantSlime::new, 2.4F, 2.2F, 0x55B83C, 0xF4FF8A);
    public static final RegistryObject<EntityType<MutantWitch>> WITCH = mutant("mutant_witch", MutantWitch::new, 1.2F, 3.1F, 0x38204B, 0x7DFF4A);
    public static final RegistryObject<EntityType<MutantPiglin>> PIGLIN = mutant("mutant_piglin", MutantPiglin::new, 1.9F, 2.9F, 0xB86757, 0xF7C93C);

    public static final RegistryObject<EntityType<WebShot>> WEB_SHOT = projectile("web_shot", WebShot::new, 0.5F, 0.5F);
    public static final RegistryObject<EntityType<AcidGlob>> ACID_GLOB = projectile("acid_glob", AcidGlob::new, 0.6F, 0.6F);
    public static final RegistryObject<EntityType<TidalWave>> TIDAL_WAVE = projectile("tidal_wave", TidalWave::new, 2.2F, 1.6F);
    public static final RegistryObject<EntityType<HexBolt>> HEX_BOLT = projectile("hex_bolt", HexBolt::new, 0.45F, 0.45F);
    public static final RegistryObject<EntityType<ThrownCleaver>> THROWN_CLEAVER = projectile("thrown_cleaver", ThrownCleaver::new, 1, 0.6F);

    public static final RegistryObject<Item> WEB_SLINGER = ITEMS.register("web_slinger", MutantItems.WebSlinger::new);
    public static final RegistryObject<Item> DROWNED_ANCHOR = ITEMS.register("drowned_anchor", MutantItems.DrownedAnchor::new);
    public static final RegistryObject<Item> SLIME_CORE = ITEMS.register("slime_core", MutantItems.SlimeCore::new);
    public static final RegistryObject<Item> WITCH_FLASK = ITEMS.register("witch_flask", MutantItems.WitchFlask::new);
    public static final RegistryObject<Item> GILDED_CLEAVER = ITEMS.register("gilded_cleaver", MutantItems.GildedCleaver::new);

    public static final RegistryObject<Block> STICKY_WEB = BLOCKS.register("sticky_web", () -> new StickyWebBlock(BlockBehaviour.Properties.copy(Blocks.COBWEB).strength(1).noLootTable()));

    private static final ForgeConfigSpec.BooleanValue SPAWNING;
    private static final ForgeConfigSpec CONFIG;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        SPAWNING = builder.comment("Let mutants spawn naturally. Rates can be tuned with a data pack: data/mutantextra/forge/biome_modifier").define("naturalSpawning", true);
        CONFIG = builder.build();
        TABS.register("main", () -> CreativeModeTab.builder().title(Component.translatable("itemGroup.mutantextra")).icon(() -> GILDED_CLEAVER.get().getDefaultInstance())
                .displayItems((params, out) -> ITEMS.getEntries().forEach(item -> out.accept(item.get()))).build());
    }

    public MutantExtra() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ENTITIES.register(bus);
        ITEMS.register(bus);
        BLOCKS.register(bus);
        TABS.register(bus);
        bus.addListener(MutantExtra::attributes);
        bus.addListener(MutantExtra::spawnRules);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, CONFIG);
        MinecraftForge.EVENT_BUS.addListener(MutantItems.SlimeCore::onFall);
        MinecraftForge.EVENT_BUS.addListener(MutantExtra::keepPreyInside);
        if (ModList.get().isLoaded(ChemicalXCompat.MOD)) MinecraftForge.EVENT_BUS.addListener(ChemicalXCompat::onJoin);
    }

    public static boolean spawningEnabled() { return SPAWNING.get(); }

    private static <T extends MutantMob> RegistryObject<EntityType<T>> mutant(String name, EntityType.EntityFactory<T> factory, float width, float height, int egg, int spots) {
        RegistryObject<EntityType<T>> type = ENTITIES.register(name, () -> EntityType.Builder.of(factory, MobCategory.MONSTER).sized(width, height).clientTrackingRange(10).build(name));
        ITEMS.register(name + "_spawn_egg", () -> new ForgeSpawnEggItem(type, egg, spots, new Item.Properties()));
        return type;
    }

    private static <T extends Entity> RegistryObject<EntityType<T>> projectile(String name, EntityType.EntityFactory<T> factory, float width, float height) {
        return ENTITIES.register(name, () -> EntityType.Builder.of(factory, MobCategory.MISC).sized(width, height).clientTrackingRange(6).updateInterval(2).build(name));
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(SPIDER.get(), MutantSpider.attributes().build());
        event.put(DROWNED.get(), MutantDrowned.attributes().build());
        event.put(SLIME.get(), MutantSlime.attributes().build());
        event.put(WITCH.get(), MutantWitch.attributes().build());
        event.put(PIGLIN.get(), MutantPiglin.attributes().build());
    }

    /** Rarity rolls bring every mutant to a few percent of its ordinary counterpart, whose biome weights differ a lot. */
    private static void spawnRules(SpawnPlacementRegisterEvent event) {
        ground(event, SPIDER, 1);
        ground(event, SLIME, 3);
        ground(event, WITCH, 5);
        event.register(PIGLIN.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> Monster.checkAnyLightMonsterSpawnRules(type, level, reason, pos, random) && !level.getBlockState(pos.below()).is(Blocks.NETHER_WART_BLOCK)
                        && MutantMob.checkSpawn(level, pos, random, 6), SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(DROWNED.get(), SpawnPlacements.Type.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> level.getFluidState(pos.below()).is(FluidTags.WATER) && level.getDifficulty() != net.minecraft.world.Difficulty.PEACEFUL
                        && Monster.isDarkEnoughToSpawn(level, pos, random) && MutantMob.checkSpawn(level, pos, random, 200), SpawnPlacementRegisterEvent.Operation.REPLACE);
    }

    private static <T extends MutantMob> void ground(SpawnPlacementRegisterEvent event, Supplier<EntityType<T>> mutant, int rarity) {
        event.register(mutant.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> Monster.checkMonsterSpawnRules(type, level, reason, pos, random) && MutantMob.checkSpawn(level, pos, random, rarity), SpawnPlacementRegisterEvent.Operation.REPLACE);
    }

    /** Sneaking does not get you out of a mutant slime; hurting it does. */
    private static void keepPreyInside(EntityMountEvent event) {
        if (event.isDismounting() && event.getEntityBeingMounted() instanceof MutantSlime slime && slime.isHolding() && slime.isAlive() && !slime.isRemoved()
                && event.getEntityMounting() instanceof LivingEntity prey && prey.isAlive() && !prey.isRemoved()) event.setCanceled(true);
    }
}
