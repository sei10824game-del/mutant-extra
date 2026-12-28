package io.github.mutantextra;

import org.jetbrains.annotations.Nullable;
import net.minecraft.world.entity.Mob;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Rabbit;
import io.github.mutantextra.entity.MutantChargedCreeper;
import io.github.mutantextra.entity.MutantChickenJockey;
import io.github.mutantextra.entity.MutantSpiderJockey;
import io.github.mutantextra.entity.MutantKillerBunny;
import io.github.mutantextra.entity.StormRod;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.resource.PathPackResources;
import io.github.mutantextra.entity.MutantEnderDragon;
import io.github.mutantextra.entity.MutantWither;
import io.github.mutantextra.entity.MendingCrystal;
import io.github.mutantextra.entity.MutantWarden;
import io.github.mutantextra.entity.MutantElderGuardian;
import io.github.mutantextra.entity.MutantGiant;
import io.github.mutantextra.entity.MutantIllusioner;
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
import io.github.mutantextra.entity.MutantSwimmer;
import io.github.mutantextra.entity.MutantTurtle;
import io.github.mutantextra.entity.MutantPufferfish;
import io.github.mutantextra.entity.MutantDolphin;
import io.github.mutantextra.entity.MutantGlowSquid;
import io.github.mutantextra.entity.MutantSquid;
import io.github.mutantextra.entity.MutantFox;
import io.github.mutantextra.entity.MutantPanda;
import io.github.mutantextra.entity.MutantGoat;
import io.github.mutantextra.entity.MutantPolarBear;
import io.github.mutantextra.item.Relics;
import io.github.mutantextra.entity.MutantStrider;
import io.github.mutantextra.entity.MutantZoglin;
import io.github.mutantextra.entity.MutantPiglinBrute;
import io.github.mutantextra.entity.MutantZombifiedPiglin;
import java.nio.file.Path;
import java.util.List;
import io.github.mutantextra.entity.MutantRavager;
import io.github.mutantextra.entity.MutantPillager;
import io.github.mutantextra.entity.MutantVindicator;
import io.github.mutantextra.entity.MutantRaider;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.core.Direction;
import java.util.Set;
import io.github.mutantextra.entity.MutantEvoker;
import io.github.mutantextra.entity.MutantGolem;
import io.github.mutantextra.entity.MutantVillager;
import io.github.mutantextra.entity.Fangs;
import io.github.mutantextra.entity.MutantCow;
import io.github.mutantextra.entity.MutantBee;
import io.github.mutantextra.entity.MutantRabbit;
import io.github.mutantextra.entity.Stampede;
import io.github.mutantextra.entity.MutantAnimal;
import io.github.mutantextra.entity.MutantWolf;
import io.github.mutantextra.entity.MutantChicken;
import io.github.mutantextra.entity.MutantSheep;
import net.minecraft.util.Mth;
import net.minecraft.tags.BlockTags;
import java.util.Map;
import io.github.mutantextra.entity.AcidGlob;
import io.github.mutantextra.entity.HexBolt;
import io.github.mutantextra.entity.MutantDrowned;
import io.github.mutantextra.entity.MutantGhast;
import io.github.mutantextra.entity.MutantGuardian;
import io.github.mutantextra.entity.MutantStray;
import io.github.mutantextra.entity.Shard;
import io.github.mutantextra.entity.Spike;
import io.github.mutantextra.entity.MutantMob;
import io.github.mutantextra.entity.MutantPiglin;
import io.github.mutantextra.entity.Brood;
import io.github.mutantextra.entity.MutantEndermite;
import io.github.mutantextra.entity.MutantMagmaCube;
import io.github.mutantextra.entity.MutantSilverfish;
import io.github.mutantextra.entity.MutantSlime;
import io.github.mutantextra.entity.MutantSpider;
import io.github.mutantextra.entity.MutantWitch;
import io.github.mutantextra.entity.ThrownCleaver;
import io.github.mutantextra.entity.TidalWave;
import io.github.mutantextra.entity.WebShot;
import io.github.mutantextra.item.MutantItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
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
import net.minecraftforge.event.entity.living.MobSpawnEvent;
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

import static java.util.Map.entry;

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
    public static final RegistryObject<EntityType<MutantGhast>> GHAST = mutant("mutant_ghast", MutantGhast::new, 4, 4.4F, 0xE6E5E8, 0xFF8A24);
    public static final RegistryObject<EntityType<MutantGuardian>> GUARDIAN = mutant("mutant_guardian", MutantGuardian::new, 2.9F, 2.8F, 0x387264, 0xE0342E);
    public static final RegistryObject<EntityType<MutantStray>> STRAY = mutant("mutant_stray", MutantStray::new, 1.4F, 3.5F, 0x455462, 0xA3D8F5);
    public static final RegistryObject<EntityType<MutantSilverfish>> SILVERFISH = mutant("mutant_silverfish", MutantSilverfish::new, 2.1F, 1.5F, 0x777F86, 0x5D7A3A);
    public static final RegistryObject<EntityType<MutantEndermite>> ENDERMITE = mutant("mutant_endermite", MutantEndermite::new, 1.6F, 2.3F, 0x251537, 0xE58CFF);
    public static final RegistryObject<EntityType<MutantMagmaCube>> MAGMA_CUBE = mutant("mutant_magma_cube", MutantMagmaCube::new, 2.6F, 2.9F, 0x42241C, 0xFF8A1E);
    public static final RegistryObject<EntityType<MutantWolf>> WOLF = mutant("mutant_wolf", MutantWolf::new, 1.8F, 2.1F, 0x969AA2, 0x2B2D35);
    public static final RegistryObject<EntityType<MutantChicken>> CHICKEN = mutant("mutant_chicken", MutantChicken::new, 1.6F, 3.1F, 0xF1EDE4, 0xDE3A2E);
    public static final RegistryObject<EntityType<MutantSheep>> SHEEP = mutant("mutant_sheep", MutantSheep::new, 2.2F, 2.6F, 0xE4E3E8, 0x7AD8FF);
    public static final RegistryObject<EntityType<MutantCow>> COW = mutant("mutant_cow", MutantCow::new, 2.2F, 2.7F, 0x4A2E1E, 0xEFE6D6);
    public static final RegistryObject<EntityType<MutantBee>> BEE = mutant("mutant_bee", MutantBee::new, 1.8F, 1.8F, 0xF2BF46, 0x20160E);
    public static final RegistryObject<EntityType<MutantRabbit>> RABBIT = mutant("mutant_rabbit", MutantRabbit::new, 1.4F, 2.9F, 0xB8A690, 0xF08424);

    public static final RegistryObject<EntityType<MutantVillager>> VILLAGER = mutant("mutant_villager", MutantVillager::new, 1.7F, 3, 0x5A3E32, 0x2CE070);
    public static final RegistryObject<EntityType<MutantGolem>> GOLEM = mutant("mutant_iron_golem", MutantGolem::new, 2.6F, 3.8F, 0xD2CCC2, 0x5A9038);
    public static final RegistryObject<EntityType<MutantEvoker>> EVOKER = mutant("mutant_evoker", MutantEvoker::new, 1.2F, 3.2F, 0x1D1C20, 0xF4C640);

    public static final RegistryObject<EntityType<MutantVindicator>> VINDICATOR = mutant("mutant_vindicator", MutantVindicator::new, 1.5F, 3, 0x959B9B, 0x8A1A1A);
    public static final RegistryObject<EntityType<MutantPillager>> PILLAGER = mutant("mutant_pillager", MutantPillager::new, 1.2F, 3.2F, 0x2F413E, 0xE8E4DA);
    public static final RegistryObject<EntityType<MutantRavager>> RAVAGER = mutant("mutant_ravager", MutantRavager::new, 2.9F, 3.1F, 0x5B534F, 0x9A322A);

    public static final RegistryObject<EntityType<MutantZombifiedPiglin>> ZOMBIFIED_PIGLIN = mutant("mutant_zombified_piglin", MutantZombifiedPiglin::new, 1.7F, 2.9F, 0xE6A39A, 0x5F8A4A);
    public static final RegistryObject<EntityType<MutantPiglinBrute>> PIGLIN_BRUTE = mutant("mutant_piglin_brute", MutantPiglinBrute::new, 2, 3.3F, 0x6A3028, 0xF4C238);
    public static final RegistryObject<EntityType<MutantZoglin>> ZOGLIN = mutant("mutant_zoglin", MutantZoglin::new, 2.3F, 2.5F, 0xC48A80, 0xECE4CC);
    public static final RegistryObject<EntityType<MutantStrider>> STRIDER = mutant("mutant_strider", MutantStrider::new, 2.4F, 4.2F, 0x8A343A, 0xFF7A1A);
    public static final RegistryObject<EntityType<MutantPolarBear>> POLAR_BEAR = mutant("mutant_polar_bear", MutantPolarBear::new, 2.3F, 2.6F, 0xF0F0EA, 0x78BCE8);
    public static final RegistryObject<EntityType<MutantGoat>> GOAT = mutant("mutant_goat", MutantGoat::new, 1.7F, 2.7F, 0xD4CEC0, 0x6A5C4C);
    public static final RegistryObject<EntityType<MutantPanda>> PANDA = mutant("mutant_panda", MutantPanda::new, 2, 3.1F, 0xF0ECE2, 0x1A191E);
    public static final RegistryObject<EntityType<MutantFox>> FOX = mutant("mutant_fox", MutantFox::new, 1.5F, 1.9F, 0xD8742A, 0x5ACCF8);
    public static final RegistryObject<EntityType<MutantSquid>> SQUID = mutant("mutant_squid", MutantSquid::new, 2.2F, 3.4F, 0x1E2A4C, 0x9A86A0);
    public static final RegistryObject<EntityType<MutantGlowSquid>> GLOW_SQUID = mutant("mutant_glow_squid", MutantGlowSquid::new, 1.9F, 3.2F, 0x12545A, 0x7AFFE8);
    public static final RegistryObject<EntityType<MutantDolphin>> DOLPHIN = mutant("mutant_dolphin", MutantDolphin::new, 1.9F, 1.5F, 0x567C98, 0xC04A4E);
    public static final RegistryObject<EntityType<MutantPufferfish>> PUFFERFISH = mutant("mutant_pufferfish", MutantPufferfish::new, 2.4F, 2.5F, 0xF0B42E, 0xF4E6B8);
    public static final RegistryObject<EntityType<MutantTurtle>> TURTLE = mutant("mutant_turtle", MutantTurtle::new, 2.7F, 1.9F, 0x447838, 0x9C944C);
    public static final RegistryObject<EntityType<MutantCod>> COD = mutant("mutant_cod", MutantCod::new, 1.9F, 1.9F, 0x9C7E4E, 0xF0C040);
    public static final RegistryObject<EntityType<MutantSalmon>> SALMON = mutant("mutant_salmon", MutantSalmon::new, 1.8F, 1.7F, 0xB03E36, 0x4E6C54);
    public static final RegistryObject<EntityType<MutantTropicalFish>> TROPICAL_FISH = mutant("mutant_tropical_fish", MutantTropicalFish::new, 1.5F, 2.4F, 0xFF8A34, 0xF8F4EE);
    public static final RegistryObject<EntityType<MutantAxolotl>> AXOLOTL = mutant("mutant_axolotl", MutantAxolotl::new, 2.2F, 1.5F, 0xF0A8C8, 0xA82A66);
    public static final RegistryObject<EntityType<MutantTadpole>> TADPOLE = mutant("mutant_tadpole", MutantTadpole::new, 1.6F, 1.4F, 0x5A442A, 0xE8D096);
    public static final RegistryObject<EntityType<MutantFrog>> FROG = mutant("mutant_frog", MutantFrog::new, 2.5F, 1.8F, 0xB2702E, 0xE2D8B6);
    public static final RegistryObject<EntityType<MutantHorse>> HORSE = mutant("mutant_horse", MutantHorse::new, 1.9F, 2.6F, 0x8C4E2C, 0xF0C040);
    public static final RegistryObject<EntityType<MutantDonkey>> DONKEY = mutant("mutant_donkey", MutantDonkey::new, 1.9F, 2.4F, 0x847A70, 0x8C5E30);
    public static final RegistryObject<EntityType<MutantMule>> MULE = mutant("mutant_mule", MutantMule::new, 2, 2.6F, 0x5E3C28, 0xA0968A);
    public static final RegistryObject<EntityType<MutantSkeletonHorse>> SKELETON_HORSE = mutant("mutant_skeleton_horse", MutantSkeletonHorse::new, 1.8F, 2.6F, 0xBAB8AE, 0x5AC8F4);
    public static final RegistryObject<EntityType<MutantZombieHorse>> ZOMBIE_HORSE = mutant("mutant_zombie_horse", MutantZombieHorse::new, 1.9F, 2.6F, 0x528056, 0x923A3A);
    public static final RegistryObject<EntityType<MutantCamel>> CAMEL = mutant("mutant_camel", MutantCamel::new, 2, 3.2F, 0xC08C4E, 0x3AB4DC);
    public static final RegistryObject<EntityType<MutantLlama>> LLAMA = mutant("mutant_llama", MutantLlama::new, 1.9F, 3, 0xD8BC84, 0x8AA04E);
    public static final RegistryObject<EntityType<MutantTraderLlama>> TRADER_LLAMA = mutant("mutant_trader_llama", MutantTraderLlama::new, 1.9F, 3, 0x2C52A8, 0xF4C640);
    public static final RegistryObject<EntityType<MutantWanderingTrader>> WANDERING_TRADER = mutant("mutant_wandering_trader", MutantWanderingTrader::new, 1.4F, 2.8F, 0x224080, 0xD49C28);
    public static final RegistryObject<EntityType<MutantCat>> CAT = mutant("mutant_cat", MutantCat::new, 1.4F, 1.9F, 0xB09A78, 0x5AE0A0);
    public static final RegistryObject<EntityType<MutantOcelot>> OCELOT = mutant("mutant_ocelot", MutantOcelot::new, 1.4F, 1.9F, 0xD8A040, 0x40280F);
    public static final RegistryObject<EntityType<MutantParrot>> PARROT = mutant("mutant_parrot", MutantParrot::new, 1.3F, 2.1F, 0xE03020, 0x2A6AD0);
    public static final RegistryObject<EntityType<MutantBat>> BAT = mutant("mutant_bat", MutantBat::new, 1.3F, 2.1F, 0x463238, 0x8A4854);
    public static final RegistryObject<EntityType<MutantMooshroom>> MOOSHROOM = mutant("mutant_mooshroom", MutantMooshroom::new, 2, 2.7F, 0xB02420, 0xEFE8D8);
    public static final RegistryObject<EntityType<MutantAllay>> ALLAY = mutant("mutant_allay", MutantAllay::new, 1.3F, 2.3F, 0x5AC0F4, 0x2A62C4);
    public static final RegistryObject<EntityType<MutantSniffer>> SNIFFER = mutant("mutant_sniffer", MutantSniffer::new, 2.7F, 2.6F, 0x8E3C26, 0x52883E);
    public static final RegistryObject<EntityType<MutantCaveSpider>> CAVE_SPIDER = mutant("mutant_cave_spider", MutantCaveSpider::new, 1.5F, 1.3F, 0x14424A, 0x4AFFC8);
    public static final RegistryObject<EntityType<MutantVex>> VEX = mutant("mutant_vex", MutantVex::new, 1.3F, 2.3F, 0x7690AC, 0xF03A28);
    public static final RegistryObject<EntityType<MutantIllusioner>> ILLUSIONER = mutant("mutant_illusioner", MutantIllusioner::new, 0.95F, 2.9F, 0x1F3F98, 0x8ABCF4);
    public static final RegistryObject<EntityType<MutantGiant>> GIANT = mutant("mutant_giant", MutantGiant::new, 3.4F, 8.4F, 0x527E42, 0x1C8488);
    public static final RegistryObject<EntityType<MutantElderGuardian>> ELDER_GUARDIAN = mutant("mutant_elder_guardian", MutantElderGuardian::new, 2.9F, 2.9F, 0xC8C2AA, 0x7E44B8);
    public static final RegistryObject<EntityType<MutantWarden>> WARDEN = mutant("mutant_warden", MutantWarden::new, 2.2F, 3.9F, 0x0F2A34, 0x29DFEB);
    public static final RegistryObject<EntityType<MutantWither>> WITHER = mutant("mutant_wither", MutantWither::new, 2.4F, 4.4F, 0x141418, 0x9ACCFF);
    public static final RegistryObject<EntityType<MutantEnderDragon>> ENDER_DRAGON = mutant("mutant_ender_dragon", MutantEnderDragon::new, 4.4F, 4.2F, 0x16141C, 0xD878FF);
    public static final RegistryObject<EntityType<MutantKillerBunny>> KILLER_BUNNY = mutant("mutant_killer_bunny", MutantKillerBunny::new, 1.3F, 1.7F, 0xF4EEE6, 0x9E1614);
    public static final RegistryObject<EntityType<MutantSpiderJockey>> SPIDER_JOCKEY = mutant("mutant_spider_jockey", MutantSpiderJockey::new, 2.5F, 3.5F, 0x42301F, 0xCEC6AA);
    public static final RegistryObject<EntityType<MutantChickenJockey>> CHICKEN_JOCKEY = mutant("mutant_chicken_jockey", MutantChickenJockey::new, 1.6F, 3.2F, 0xF0EAE0, 0x5A9A4E);
    public static final RegistryObject<EntityType<MutantChargedCreeper>> CHARGED_CREEPER = mutant("mutant_charged_creeper", MutantChargedCreeper::new, 1.6F, 3.4F, 0x379038, 0x5CE0FF);
    public static final RegistryObject<EntityType<WebShot>> WEB_SHOT = projectile("web_shot", WebShot::new, 0.5F, 0.5F);
    public static final RegistryObject<EntityType<AcidGlob>> ACID_GLOB = projectile("acid_glob", AcidGlob::new, 0.6F, 0.6F);
    public static final RegistryObject<EntityType<TidalWave>> TIDAL_WAVE = projectile("tidal_wave", TidalWave::new, 2.2F, 1.6F);
    public static final RegistryObject<EntityType<HexBolt>> HEX_BOLT = projectile("hex_bolt", HexBolt::new, 0.45F, 0.45F);
    public static final RegistryObject<EntityType<Shard>> SPINE = projectile("spine", Shard::new, 0.35F, 0.35F);
    public static final RegistryObject<EntityType<Shard>> TEAR = projectile("scalding_tear", Shard::new, 0.35F, 0.35F);
    public static final RegistryObject<EntityType<Spike>> ICE_SPIKE = projectile("ice_spike", Spike::new, 0.8F, 1.7F);
    public static final RegistryObject<EntityType<Spike>> MAGMA_SPIKE = projectile("magma_spike", Spike::new, 0.8F, 1.7F);
    public static final RegistryObject<EntityType<Spike>> RIFT_SPIKE = projectile("rift_spike", Spike::new, 0.8F, 1.7F);
    public static final RegistryObject<EntityType<Shard>> SCALE = projectile("scale", Shard::new, 0.35F, 0.35F);
    public static final RegistryObject<EntityType<Shard>> RIFT_ORB = projectile("rift_orb", Shard::new, 0.5F, 0.5F);
    public static final RegistryObject<EntityType<Shard>> MAGMA_BOMB = projectile("magma_bomb", Shard::new, 0.5F, 0.5F);
    public static final RegistryObject<EntityType<Shard>> EGG = projectile("volatile_egg", Shard::new, 0.4F, 0.4F);
    public static final RegistryObject<EntityType<Shard>> FEATHER = projectile("quill", Shard::new, 0.35F, 0.35F);
    public static final RegistryObject<EntityType<Shard>> WOOL_BALL = projectile("charged_wool", Shard::new, 0.6F, 0.6F);
    public static final RegistryObject<EntityType<Shard>> STINGER = projectile("stinger", Shard::new, 0.3F, 0.3F);
    public static final RegistryObject<EntityType<Shard>> HONEY = projectile("honey_glob", Shard::new, 0.5F, 0.5F);
    public static final RegistryObject<EntityType<Shard>> CARROT = projectile("carrot_dart", Shard::new, 0.35F, 0.35F);
    public static final RegistryObject<EntityType<Stampede>> STAMPEDE = projectile("stampeding_cow", Stampede::new, 0.9F, 1.4F);
    public static final RegistryObject<EntityType<Shard>> EMERALD = projectile("emerald_shard", Shard::new, 0.35F, 0.35F);
    public static final RegistryObject<EntityType<Shard>> ANVIL = projectile("thrown_anvil", Shard::new, 0.8F, 0.8F);
    public static final RegistryObject<EntityType<Shard>> HATCHET = projectile("thrown_hatchet", Shard::new, 0.6F, 0.6F);
    public static final RegistryObject<EntityType<Shard>> BALLISTA_BOLT = projectile("ballista_bolt", Shard::new, 0.5F, 0.5F);
    public static final RegistryObject<EntityType<Shard>> QUARREL = projectile("quarrel", Shard::new, 0.3F, 0.3F);
    public static final RegistryObject<EntityType<Shard>> ROCKET = projectile("siege_rocket", Shard::new, 0.4F, 0.4F);
    public static final RegistryObject<EntityType<Shard>> BOULDER = projectile("boulder", Shard::new, 1, 1);
    public static final RegistryObject<EntityType<ThrownCleaver>> FLAIL_BALL = projectile("flail_ball", ThrownCleaver::new, 0.9F, 0.9F);
    public static final RegistryObject<EntityType<Spike>> BLACKSTONE_SPIKE = projectile("blackstone_spike", Spike::new, 0.8F, 1.7F);
    public static final RegistryObject<EntityType<Shard>> LAVA_GLOB = projectile("lava_glob", Shard::new, 0.5F, 0.5F);
    public static final RegistryObject<EntityType<Shard>> ICE_BOULDER = projectile("ice_boulder", Shard::new, 0.8F, 0.8F);
    public static final RegistryObject<EntityType<Shard>> BAMBOO_JAVELIN = projectile("bamboo_javelin", Shard::new, 0.4F, 0.4F);
    public static final RegistryObject<EntityType<Shard>> FOXFIRE = projectile("foxfire", Shard::new, 0.4F, 0.4F);
    public static final RegistryObject<EntityType<Shard>> INK_BOMB = projectile("ink_bomb", Shard::new, 0.6F, 0.6F);
    public static final RegistryObject<EntityType<Shard>> GLOW_ORB = projectile("glow_orb", Shard::new, 0.4F, 0.4F);
    public static final RegistryObject<EntityType<Shard>> PUFFER_SPINE = projectile("puffer_spine", Shard::new, 0.3F, 0.3F);
    public static final RegistryObject<EntityType<Shard>> THROWN_SCUTE = projectile("thrown_scute", Shard::new, 0.5F, 0.4F);
    public static final RegistryObject<EntityType<Shard>> COD_DART = projectile("cod_dart", Shard::new, 0.5F, 0.4F);
    public static final RegistryObject<EntityType<Shard>> CORAL_THORN = projectile("coral_thorn", Shard::new, 0.4F, 0.4F);
    public static final RegistryObject<EntityType<Shard>> BUBBLE = projectile("bubble", Shard::new, 0.7F, 0.7F);
    public static final RegistryObject<EntityType<Shard>> JELLY_GLOB = projectile("jelly_glob", Shard::new, 0.6F, 0.6F);
    public static final RegistryObject<EntityType<Shard>> CRATE = projectile("crate", Shard::new, 0.7F, 0.7F);
    public static final RegistryObject<EntityType<Shard>> RIB = projectile("rib", Shard::new, 0.4F, 0.4F);
    public static final RegistryObject<EntityType<Shard>> HORSE_HEAD = projectile("horse_head", Shard::new, 0.8F, 0.8F);
    public static final RegistryObject<EntityType<Shard>> SAND_SPIT = projectile("sand_spit", Shard::new, 0.6F, 0.6F);
    public static final RegistryObject<EntityType<Shard>> LLAMA_SPIT = projectile("llama_spit", Shard::new, 0.4F, 0.4F);
    public static final RegistryObject<EntityType<Shard>> DYE_BOMB = projectile("dye_bomb", Shard::new, 0.6F, 0.6F);
    public static final RegistryObject<EntityType<Shard>> FLASK = projectile("flask", Shard::new, 0.5F, 0.5F);
    public static final RegistryObject<EntityType<Shard>> HAIRBALL = projectile("hairball", Shard::new, 0.5F, 0.5F);
    public static final RegistryObject<EntityType<Shard>> PLUME = projectile("plume", Shard::new, 0.35F, 0.35F);
    public static final RegistryObject<EntityType<Shard>> BATLING = projectile("batling", Shard::new, 0.5F, 0.4F);
    public static final RegistryObject<EntityType<Shard>> TOADSTOOL_BOMB = projectile("toadstool_bomb", Shard::new, 0.7F, 0.7F);
    public static final RegistryObject<EntityType<Spike>> TOADSTOOL = projectile("toadstool", Spike::new, 0.9F, 1.4F);
    public static final RegistryObject<EntityType<Shard>> TREASURE = projectile("treasure", Shard::new, 0.8F, 0.8F);
    public static final RegistryObject<EntityType<Shard>> REFRAIN = projectile("refrain", Shard::new, 0.5F, 0.5F);
    public static final RegistryObject<EntityType<Shard>> CLOD = projectile("clod", Shard::new, 0.8F, 0.8F);
    public static final RegistryObject<EntityType<Shard>> VENOM = projectile("venom", Shard::new, 0.4F, 0.4F);
    public static final RegistryObject<EntityType<Shard>> VENOM_QUILL = projectile("venom_quill", Shard::new, 0.35F, 0.35F);
    public static final RegistryObject<EntityType<Shard>> GHOST_BLADE = projectile("ghost_blade", Shard::new, 0.5F, 0.5F);
    public static final RegistryObject<EntityType<Spike>> TORCHFLOWER = projectile("torchflower", Spike::new, 0.9F, 1.8F);
    public static final RegistryObject<EntityType<Spike>> PITCHER_PLANT = projectile("pitcher_plant", Spike::new, 0.9F, 1.7F);
    public static final RegistryObject<EntityType<Shard>> STAR_ARROW = projectile("star_arrow", Shard::new, 0.4F, 0.4F);
    public static final RegistryObject<EntityType<Shard>> UPROOTED_TREE = projectile("uprooted_tree", Shard::new, 1.6F, 1.6F);
    public static final RegistryObject<EntityType<Shard>> PRISM = projectile("prism", Shard::new, 0.5F, 0.5F);
    public static final RegistryObject<EntityType<Spike>> SCULK_SPIKE = projectile("sculk_spike", Spike::new, 0.8F, 1.8F);
    public static final RegistryObject<EntityType<Shard>> LOST_SOUL = projectile("lost_soul", Shard::new, 0.6F, 0.6F);
    public static final RegistryObject<EntityType<Shard>> SOUL_SKULL = projectile("soul_skull", Shard::new, 0.5F, 0.5F);
    public static final RegistryObject<EntityType<Shard>> DRAGON_FIRE = projectile("dragon_fire", Shard::new, 0.9F, 0.9F);
    public static final RegistryObject<EntityType<Spike>> GRAVE_RIB = projectile("grave_rib", Spike::new, 0.8F, 1.8F);
    public static final RegistryObject<EntityType<MendingCrystal>> MENDING_CRYSTAL = projectile("mending_crystal", MendingCrystal::new, 1.6F, 1.8F);
    public static final RegistryObject<EntityType<Shard>> BONE_ARROW = projectile("bone_arrow", Shard::new, 0.4F, 0.4F);
    public static final RegistryObject<EntityType<Shard>> HOLY_ORB = projectile("holy_orb", Shard::new, 0.6F, 0.6F);
    public static final RegistryObject<EntityType<StormRod>> STORM_ROD = projectile("storm_rod", StormRod::new, 0.5F, 2.1F);
    public static final RegistryObject<EntityType<Fangs>> FANGS = projectile("fangs", Fangs::new, 0.5F, 0.8F);
    public static final RegistryObject<EntityType<Fangs>> MAW = projectile("maw", Fangs::new, 2.4F, 2.2F);
    public static final RegistryObject<EntityType<ThrownCleaver>> IRON_FIST = projectile("iron_fist", ThrownCleaver::new, 1, 1);
    public static final RegistryObject<EntityType<ThrownCleaver>> THROWN_CLEAVER = projectile("thrown_cleaver", ThrownCleaver::new, 1, 0.6F);

    public static final RegistryObject<Item> WEB_SLINGER = ITEMS.register("web_slinger", MutantItems.WebSlinger::new);
    public static final RegistryObject<Item> DROWNED_ANCHOR = ITEMS.register("drowned_anchor", MutantItems.DrownedAnchor::new);
    public static final RegistryObject<Item> SLIME_CORE = ITEMS.register("slime_core", MutantItems.SlimeCore::new);
    public static final RegistryObject<Item> WITCH_FLASK = ITEMS.register("witch_flask", MutantItems.WitchFlask::new);
    public static final RegistryObject<Item> GILDED_CLEAVER = ITEMS.register("gilded_cleaver", MutantItems.GildedCleaver::new);
    public static final RegistryObject<Item> WAILING_HEART = ITEMS.register("wailing_heart", MutantItems.WailingHeart::new);
    public static final RegistryObject<Item> ABYSSAL_EYE = ITEMS.register("abyssal_eye", MutantItems.AbyssalEye::new);
    public static final RegistryObject<Item> GLACIAL_BOW = ITEMS.register("glacial_bow", MutantItems.GlacialBow::new);
    public static final RegistryObject<Item> STONEGNAWER = ITEMS.register("stonegnawer", MutantItems.Stonegnawer::new);
    public static final RegistryObject<Item> RIFT_SCYTHE = ITEMS.register("rift_scythe", MutantItems.RiftScythe::new);
    public static final RegistryObject<Item> VOLCANIC_GAUNTLET = ITEMS.register("volcanic_gauntlet", MutantItems.VolcanicGauntlet::new);
    public static final RegistryObject<Item> ALPHA_FANG = ITEMS.register("alpha_fang", MutantItems.AlphaFang::new);
    public static final RegistryObject<Item> GALE_WING = ITEMS.register("gale_wing", MutantItems.GaleWing::new);
    public static final RegistryObject<Item> THUNDER_HORN = ITEMS.register("thunder_horn", MutantItems.ThunderHorn::new);
    public static final RegistryObject<Item> STAMPEDE_BELL = ITEMS.register("stampede_bell", MutantItems.StampedeBell::new);
    public static final RegistryObject<Item> QUEENS_STINGER = ITEMS.register("queens_stinger", MutantItems.QueensStinger::new);
    public static final RegistryObject<Item> LUCKY_PAW = ITEMS.register("lucky_paw", MutantItems.LuckyPaw::new);
    public static final RegistryObject<Item> MASTERS_MAUL = ITEMS.register("masters_maul", MutantItems.MastersMaul::new);
    public static final RegistryObject<Item> ROCKET_FIST = ITEMS.register("rocket_fist", MutantItems.RocketFist::new);
    public static final RegistryObject<Item> FANG_GRIMOIRE = ITEMS.register("fang_grimoire", MutantItems.FangGrimoire::new);
    public static final RegistryObject<Item> EXECUTIONERS_AXE = ITEMS.register("executioners_axe", MutantItems.ExecutionersAxe::new);
    public static final RegistryObject<Item> SIEGE_CROSSBOW = ITEMS.register("siege_crossbow", MutantItems.SiegeCrossbow::new);
    public static final RegistryObject<Item> RAVAGER_HORN = ITEMS.register("ravager_horn", MutantItems.RavagerHorn::new);
    public static final RegistryObject<Item> CURSED_FALCHION = ITEMS.register("cursed_falchion", Relics::cursedFalchion);
    public static final RegistryObject<Item> BASTION_FLAIL = ITEMS.register("bastion_flail", Relics::bastionFlail);
    public static final RegistryObject<Item> ROTTEN_TUSK = ITEMS.register("rotten_tusk", Relics::rottenTusk);
    public static final RegistryObject<Item> LAVA_STILT = ITEMS.register("lava_stilt", Relics::lavaStilt);
    public static final RegistryObject<Item> GLACIER_PAW = ITEMS.register("glacier_paw", Relics::glacierPaw);
    public static final RegistryObject<Item> ECHO_HORN = ITEMS.register("echo_horn", Relics::echoHorn);
    public static final RegistryObject<Item> BAMBOO_STAFF = ITEMS.register("bamboo_staff", Relics::bambooStaff);
    public static final RegistryObject<Item> FOXFIRE_TAIL = ITEMS.register("foxfire_tail", Relics::foxfireTail);
    public static final RegistryObject<Item> KRAKEN_INK = ITEMS.register("kraken_ink", Relics::krakenInk);
    public static final RegistryObject<Item> ABYSS_LANTERN = ITEMS.register("abyss_lantern", Relics::abyssLantern);
    public static final RegistryObject<Item> SONAR_FIN = ITEMS.register("sonar_fin", Relics::sonarFin);
    public static final RegistryObject<Item> PUFFER_MACE = ITEMS.register("puffer_mace", Relics::pufferMace);
    public static final RegistryObject<Item> TIDEWORN_SHELL = ITEMS.register("tideworn_shell", Relics::tidewornShell);
    public static final RegistryObject<Item> SHOAL_CROWN = ITEMS.register("shoal_crown", Relics::shoalCrown);
    public static final RegistryObject<Item> CATARACT_HARPOON = ITEMS.register("cataract_harpoon", Relics::cataractHarpoon);
    public static final RegistryObject<Item> CORAL_FAN = ITEMS.register("coral_fan", Relics::coralFan);
    public static final RegistryObject<Item> REGROWN_GILL = ITEMS.register("regrown_gill", Relics::regrownGill);
    public static final RegistryObject<Item> SPAWN_SAC = ITEMS.register("spawn_sac", Relics::spawnSac);
    public static final RegistryObject<Item> FROG_TONGUE = ITEMS.register("frog_tongue", Relics::frogTongue);
    public static final RegistryObject<Item> EIGHTFOLD_SHOE = ITEMS.register("eightfold_shoe", Relics::eightfoldShoe);
    public static final RegistryObject<Item> TRADERS_SADDLEBAG = ITEMS.register("traders_saddlebag", Relics::tradersSaddlebag);
    public static final RegistryObject<Item> QUARREL_BIT = ITEMS.register("quarrel_bit", Relics::quarrelBit);
    public static final RegistryObject<Item> STORM_RIB = ITEMS.register("storm_rib", Relics::stormRib);
    public static final RegistryObject<Item> ROTTEN_SKULL = ITEMS.register("rotten_skull", Relics::rottenSkull);
    public static final RegistryObject<Item> DUNE_WATERSKIN = ITEMS.register("dune_waterskin", Relics::duneWaterskin);
    public static final RegistryObject<Item> SPIT_GLAND = ITEMS.register("spit_gland", Relics::spitGland);
    public static final RegistryObject<Item> CARAVAN_LANCE = ITEMS.register("caravan_lance", Relics::caravanLance);
    public static final RegistryObject<Item> PEDDLERS_LANTERN = ITEMS.register("peddlers_lantern", Relics::peddlersLantern);
    public static final RegistryObject<Item> NINTH_BELL = ITEMS.register("ninth_bell", Relics::ninthBell);
    public static final RegistryObject<Item> STALKERS_CLAW = ITEMS.register("stalkers_claw", Relics::stalkersClaw);
    public static final RegistryObject<Item> MIMIC_CREST = ITEMS.register("mimic_crest", Relics::mimicCrest);
    public static final RegistryObject<Item> ECHO_WING = ITEMS.register("echo_wing", Relics::echoWing);
    public static final RegistryObject<Item> SPORE_STAFF = ITEMS.register("spore_staff", Relics::sporeStaff);
    public static final RegistryObject<Item> GATHERERS_CHIME = ITEMS.register("gatherers_chime", Relics::gatherersChime);
    public static final RegistryObject<Item> PRIMEVAL_SEED = ITEMS.register("primeval_seed", Relics::primevalSeed);
    public static final RegistryObject<Item> VENOM_FANG = ITEMS.register("venom_fang", Relics::venomFang);
    public static final RegistryObject<Item> VEXING_BLADE = ITEMS.register("vexing_blade", Relics::vexingBlade);
    public static final RegistryObject<Item> MIRAGE_GLASS = ITEMS.register("mirage_glass", Relics::mirageGlass);
    public static final RegistryObject<Item> COLOSSUS_KNUCKLE = ITEMS.register("colossus_knuckle", Relics::colossusKnuckle);
    public static final RegistryObject<Item> ELDERS_PRISM = ITEMS.register("elders_prism", Relics::eldersPrism);
    public static final RegistryObject<Item> HEART_OF_THE_DEEP = ITEMS.register("heart_of_the_deep", Relics::heartOfTheDeep);
    public static final RegistryObject<Item> SOULREAPER = ITEMS.register("soulreaper", Relics::soulreaper);
    public static final RegistryObject<Item> WYRM_HORN = ITEMS.register("wyrm_horn", Relics::wyrmHorn);
    public static final RegistryObject<Item> VORPAL_FANG = ITEMS.register("vorpal_fang", Relics::vorpalFang);
    public static final RegistryObject<Item> RATTLEBOW = ITEMS.register("rattlebow", Relics::rattlebow);
    public static final RegistryObject<Item> JOUSTING_LANCE = ITEMS.register("jousting_lance", Relics::joustingLance);
    public static final RegistryObject<Item> STORM_CORE = ITEMS.register("storm_core", Relics::stormCore);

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
        bus.addListener(MutantExtra::openBossesToMutation);
        ENTITIES.register(bus);
        ITEMS.register(bus);
        BLOCKS.register(bus);
        TABS.register(bus);
        bus.addListener(MutantExtra::attributes);
        bus.addListener(MutantExtra::spawnRules);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, CONFIG);
        MinecraftForge.EVENT_BUS.addListener(MutantItems.SlimeCore::onFall);
        MinecraftForge.EVENT_BUS.addListener(MutantExtra::keepPreyInside);
        MinecraftForge.EVENT_BUS.addListener(Brood::onJoin);
        MinecraftForge.EVENT_BUS.addListener(MutantCat::onJoin);
        MinecraftForge.EVENT_BUS.addListener(MutantWither::onJoin);
        MinecraftForge.EVENT_BUS.addListener(MutantExtra::keepOddOnes);
        MinecraftForge.EVENT_BUS.addListener(Brood::onTick);
        MinecraftForge.EVENT_BUS.addListener(Brood::onTame);
        MinecraftForge.EVENT_BUS.addListener(MutantAnimal::onTarget);
        MinecraftForge.EVENT_BUS.addListener(MutantExtra::swapSpawn);
        if (ModList.get().isLoaded(ChemicalXCompat.MOD)) {
            MinecraftForge.EVENT_BUS.addListener(ChemicalXCompat::onJoin);
            MinecraftForge.EVENT_BUS.addListener(ChemicalXCompat::onSplash);
        }
    }

    static List<? extends EntityType<?>> mutants() { return ENTITIES.getEntries().stream().filter(e -> e.getId().getPath().startsWith("mutant_")).map(RegistryObject::get).toList(); }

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
        event.put(GHAST.get(), MutantGhast.attributes().build());
        event.put(GUARDIAN.get(), MutantGuardian.attributes().build());
        event.put(STRAY.get(), MutantStray.attributes().build());
        event.put(SILVERFISH.get(), MutantSilverfish.attributes().build());
        event.put(ENDERMITE.get(), MutantEndermite.attributes().build());
        event.put(MAGMA_CUBE.get(), MutantMagmaCube.attributes().build());
        event.put(WOLF.get(), MutantWolf.attributes().build());
        event.put(CHICKEN.get(), MutantChicken.attributes().build());
        event.put(SHEEP.get(), MutantSheep.attributes().build());
        event.put(COW.get(), MutantCow.attributes().build());
        event.put(BEE.get(), MutantBee.attributes().build());
        event.put(RABBIT.get(), MutantRabbit.attributes().build());
        event.put(VILLAGER.get(), MutantVillager.attributes().build());
        event.put(GOLEM.get(), MutantGolem.attributes().build());
        event.put(EVOKER.get(), MutantEvoker.attributes().build());
        event.put(VINDICATOR.get(), MutantVindicator.attributes().build());
        event.put(PILLAGER.get(), MutantPillager.attributes().build());
        event.put(RAVAGER.get(), MutantRavager.attributes().build());
        event.put(ZOMBIFIED_PIGLIN.get(), MutantZombifiedPiglin.attributes().build());
        event.put(PIGLIN_BRUTE.get(), MutantPiglinBrute.attributes().build());
        event.put(ZOGLIN.get(), MutantZoglin.attributes().build());
        event.put(STRIDER.get(), MutantStrider.attributes().build());
        event.put(POLAR_BEAR.get(), MutantPolarBear.attributes().build());
        event.put(GOAT.get(), MutantGoat.attributes().build());
        event.put(PANDA.get(), MutantPanda.attributes().build());
        event.put(FOX.get(), MutantFox.attributes().build());
        event.put(SQUID.get(), MutantSquid.attributes().build());
        event.put(GLOW_SQUID.get(), MutantGlowSquid.attributes().build());
        event.put(DOLPHIN.get(), MutantDolphin.attributes().build());
        event.put(PUFFERFISH.get(), MutantPufferfish.attributes().build());
        event.put(TURTLE.get(), MutantTurtle.attributes().build());
        event.put(COD.get(), MutantCod.attributes().build());
        event.put(SALMON.get(), MutantSalmon.attributes().build());
        event.put(TROPICAL_FISH.get(), MutantTropicalFish.attributes().build());
        event.put(AXOLOTL.get(), MutantAxolotl.attributes().build());
        event.put(TADPOLE.get(), MutantTadpole.attributes().build());
        event.put(FROG.get(), MutantFrog.attributes().build());
        event.put(HORSE.get(), MutantHorse.attributes().build());
        event.put(DONKEY.get(), MutantDonkey.attributes().build());
        event.put(MULE.get(), MutantMule.attributes().build());
        event.put(SKELETON_HORSE.get(), MutantSkeletonHorse.attributes().build());
        event.put(ZOMBIE_HORSE.get(), MutantZombieHorse.attributes().build());
        event.put(CAMEL.get(), MutantCamel.attributes().build());
        event.put(LLAMA.get(), MutantLlama.attributes().build());
        event.put(TRADER_LLAMA.get(), MutantTraderLlama.attributes().build());
        event.put(WANDERING_TRADER.get(), MutantWanderingTrader.attributes().build());
        event.put(CAT.get(), MutantCat.attributes().build());
        event.put(OCELOT.get(), MutantOcelot.attributes().build());
        event.put(PARROT.get(), MutantParrot.attributes().build());
        event.put(BAT.get(), MutantBat.attributes().build());
        event.put(MOOSHROOM.get(), MutantMooshroom.attributes().build());
        event.put(ALLAY.get(), MutantAllay.attributes().build());
        event.put(SNIFFER.get(), MutantSniffer.attributes().build());
        event.put(CAVE_SPIDER.get(), MutantCaveSpider.attributes().build());
        event.put(VEX.get(), MutantVex.attributes().build());
        event.put(ILLUSIONER.get(), MutantIllusioner.attributes().build());
        event.put(GIANT.get(), MutantGiant.attributes().build());
        event.put(ELDER_GUARDIAN.get(), MutantElderGuardian.attributes().build());
        event.put(WARDEN.get(), MutantWarden.attributes().build());
        event.put(WITHER.get(), MutantWither.attributes().build());
        event.put(ENDER_DRAGON.get(), MutantEnderDragon.attributes().build());
        event.put(KILLER_BUNNY.get(), MutantKillerBunny.attributes().build());
        event.put(SPIDER_JOCKEY.get(), MutantSpiderJockey.attributes().build());
        event.put(CHICKEN_JOCKEY.get(), MutantChickenJockey.attributes().build());
        event.put(CHARGED_CREEPER.get(), MutantChargedCreeper.attributes().build());
    }

    /** Rarity rolls bring every mutant to a few percent of its ordinary counterpart, whose biome weights differ a lot. */
    private static void spawnRules(SpawnPlacementRegisterEvent event) {
        ground(event, SPIDER, 1);
        ground(event, SLIME, 3);
        ground(event, WITCH, 5);
        ground(event, EVOKER, 1);
        ground(event, VINDICATOR, 1);
        ground(event, ENDERMITE, 5);
        event.register(SILVERFISH.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, // caves only
                (type, level, reason, pos, random) -> Monster.checkMonsterSpawnRules(type, level, reason, pos, random) && (reason == MobSpawnType.SPAWNER || !level.canSeeSky(pos))
                        && MutantMob.checkSpawn(level, pos, random, 1), SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(MAGMA_CUBE.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> Monster.checkAnyLightMonsterSpawnRules(type, level, reason, pos, random) && MutantMob.checkSpawn(level, pos, random, 1), SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(STRAY.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> Monster.checkMonsterSpawnRules(type, level, reason, pos, random) && (reason == MobSpawnType.SPAWNER || level.canSeeSky(pos))
                        && MutantMob.checkSpawn(level, pos, random, 1), SpawnPlacementRegisterEvent.Operation.REPLACE);
        nether(event, ZOMBIFIED_PIGLIN);
        nether(event, ZOGLIN);
        event.register(STRIDER.get(), SpawnPlacements.Type.IN_LAVA, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, // on the surface of the lava sea
                (type, level, reason, pos, random) -> {
                    BlockPos.MutableBlockPos top = pos.mutable();
                    while (level.getFluidState(top).is(FluidTags.LAVA)) top.move(Direction.UP);
                    return level.getBlockState(top).isAir() && MutantMob.checkSpawn(level, pos, random, 1);
                }, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(GHAST.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> level.getDifficulty() != net.minecraft.world.Difficulty.PEACEFUL && Monster.checkMobSpawnRules(type, level, reason, pos, random)
                        && MutantMob.checkSpawn(level, pos, random, 20), SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(PIGLIN.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> Monster.checkAnyLightMonsterSpawnRules(type, level, reason, pos, random) && !level.getBlockState(pos.below()).is(Blocks.NETHER_WART_BLOCK)
                        && MutantMob.checkSpawn(level, pos, random, 2), SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(BEE.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, // out in the sun, like its small sisters
                (type, level, reason, pos, random) -> reason == MobSpawnType.SPAWNER || level.getBlockState(pos.below()).is(BlockTags.ANIMALS_SPAWNABLE_ON) && level.getRawBrightness(pos, 0) > 8 && !level.getLevel().isNight()
                        && MutantMob.checkSpawn(level, pos, random, 1), SpawnPlacementRegisterEvent.Operation.REPLACE);
        ground(event, ZOMBIE_HORSE, 4);
        ground(event, SPIDER_JOCKEY, 1);
        ground(event, CHICKEN_JOCKEY, 1);
        event.register(CHARGED_CREEPER.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, // thunderstorms make them
                (type, level, reason, pos, random) -> (reason == MobSpawnType.SPAWNER || level.getLevel().isThundering() && level.canSeeSky(pos)) && Monster.checkMonsterSpawnRules(type, level, reason, pos, random) && MutantMob.checkSpawn(level, pos, random, 1), SpawnPlacementRegisterEvent.Operation.REPLACE);
        ground(event, ENDER_DRAGON, 200); // hardly anything else spawns out there
        ground(event, ILLUSIONER, 3);
        ground(event, GIANT, 10);
        event.register(SNIFFER.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, // nobody ever told it that they are extinct
                (type, level, reason, pos, random) -> level.getBlockState(pos.below()).is(BlockTags.ANIMALS_SPAWNABLE_ON) && level.getRawBrightness(pos, 0) > 8 && MutantMob.checkSpawn(level, pos, random, 40), SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(SKELETON_HORSE.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, // the storm brings it
                (type, level, reason, pos, random) -> level.getLevel().isThundering() && level.canSeeSky(pos) && Monster.checkMonsterSpawnRules(type, level, reason, pos, random) && MutantMob.checkSpawn(level, pos, random, 1), SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(MULE.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, // horses and donkeys meet out here
                (type, level, reason, pos, random) -> level.getBlockState(pos.below()).is(BlockTags.ANIMALS_SPAWNABLE_ON) && level.getRawBrightness(pos, 0) > 8 && MutantMob.checkSpawn(level, pos, random, 40), SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(TADPOLE.get(), SpawnPlacements.Type.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> MutantMob.checkSpawn(level, pos, random, 20), SpawnPlacementRegisterEvent.Operation.REPLACE); // its kind only ever hatches
        event.register(DROWNED.get(), SpawnPlacements.Type.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> level.getFluidState(pos.below()).is(FluidTags.WATER) && level.getDifficulty() != net.minecraft.world.Difficulty.PEACEFUL
                        && Monster.isDarkEnoughToSpawn(level, pos, random) && MutantMob.checkSpawn(level, pos, random, 150), SpawnPlacementRegisterEvent.Operation.REPLACE);
    }

    /** There is no night down there. */
    private static <T extends MutantMob> void nether(SpawnPlacementRegisterEvent event, Supplier<EntityType<T>> mutant) {
        event.register(mutant.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> Monster.checkAnyLightMonsterSpawnRules(type, level, reason, pos, random) && MutantMob.checkSpawn(level, pos, random, 1), SpawnPlacementRegisterEvent.Operation.REPLACE);
    }

    private static <T extends MutantMob> void ground(SpawnPlacementRegisterEvent event, Supplier<EntityType<T>> mutant, int rarity) {
        event.register(mutant.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> Monster.checkMonsterSpawnRules(type, level, reason, pos, random) && MutantMob.checkSpawn(level, pos, random, rarity), SpawnPlacementRegisterEvent.Operation.REPLACE);
    }

    /** The place of one natural spawn, taken by a mutant once in {@code rarity} times. */
    private record Swap(Supplier<? extends EntityType<? extends MutantMob>> mutant, int rarity, Set<MobSpawnType> when) {}

    private static final Set<MobSpawnType> WILD = Set.of(MobSpawnType.NATURAL, MobSpawnType.CHUNK_GENERATION), BUILT = Set.of(MobSpawnType.STRUCTURE), ROAMING = Set.of(MobSpawnType.NATURAL, MobSpawnType.PATROL), RAID = Set.of(MobSpawnType.EVENT), HOMELY = Set.of(MobSpawnType.NATURAL, MobSpawnType.STRUCTURE), VISIT = Set.of(MobSpawnType.EVENT);

    /** Monuments only list guardians, with the lowest weight there is: a second entry would halve them. Mutant animals turn up among their herds, by day, which monster spawns cannot do; some are built into villages and mansions; pillagers come from outposts and patrols. */
    private static final Map<EntityType<?>, Swap> SWAPS = Map.ofEntries(entry(EntityType.GUARDIAN, new Swap(GUARDIAN, 40, WILD)), entry(EntityType.WOLF, new Swap(WOLF, 30, WILD)), entry(EntityType.CHICKEN, new Swap(CHICKEN, 75, WILD)),
            entry(EntityType.SHEEP, new Swap(SHEEP, 75, WILD)), entry(EntityType.COW, new Swap(COW, 75, WILD)), entry(EntityType.RABBIT, new Swap(RABBIT, 20, WILD)),
            entry(EntityType.VILLAGER, new Swap(VILLAGER, 40, BUILT)), entry(EntityType.IRON_GOLEM, new Swap(GOLEM, 8, BUILT)), entry(EntityType.EVOKER, new Swap(EVOKER, 4, BUILT)), entry(EntityType.VINDICATOR, new Swap(VINDICATOR, 10, BUILT)),
            entry(EntityType.POLAR_BEAR, new Swap(POLAR_BEAR, 20, WILD)), entry(EntityType.GOAT, new Swap(GOAT, 30, WILD)), entry(EntityType.PANDA, new Swap(PANDA, 12, WILD)), entry(EntityType.FOX, new Swap(FOX, 20, WILD)),
            entry(EntityType.CAT, new Swap(CAT, 15, HOMELY)), entry(EntityType.OCELOT, new Swap(OCELOT, 25, WILD)), entry(EntityType.PARROT, new Swap(PARROT, 30, WILD)), entry(EntityType.BAT, new Swap(BAT, 80, WILD)), entry(EntityType.MOOSHROOM, new Swap(MOOSHROOM, 25, WILD)),
            entry(EntityType.ALLAY, new Swap(ALLAY, 5, BUILT)), entry(EntityType.CAVE_SPIDER, new Swap(CAVE_SPIDER, 40, Set.of(MobSpawnType.SPAWNER))), entry(EntityType.VEX, new Swap(VEX, 40, Set.of(MobSpawnType.MOB_SUMMONED))),
            entry(EntityType.ELDER_GUARDIAN, new Swap(ELDER_GUARDIAN, 5, BUILT)),
            entry(EntityType.WARDEN, new Swap(WARDEN, 4, Set.of(MobSpawnType.TRIGGERED))),
            entry(EntityType.CAMEL, new Swap(CAMEL, 3, BUILT)), entry(EntityType.LLAMA, new Swap(LLAMA, 20, WILD)), entry(EntityType.TRADER_LLAMA, new Swap(TRADER_LLAMA, 14, VISIT)), entry(EntityType.WANDERING_TRADER, new Swap(WANDERING_TRADER, 7, VISIT)),
            entry(EntityType.HORSE, new Swap(HORSE, 15, WILD)), entry(EntityType.DONKEY, new Swap(DONKEY, 12, WILD)),
            entry(EntityType.COD, new Swap(COD, 120, WILD)), entry(EntityType.SALMON, new Swap(SALMON, 100, WILD)), entry(EntityType.TROPICAL_FISH, new Swap(TROPICAL_FISH, 160, WILD)), entry(EntityType.AXOLOTL, new Swap(AXOLOTL, 20, WILD)), entry(EntityType.FROG, new Swap(FROG, 15, WILD)),
            entry(EntityType.SQUID, new Swap(SQUID, 60, WILD)), entry(EntityType.GLOW_SQUID, new Swap(GLOW_SQUID, 50, WILD)), entry(EntityType.DOLPHIN, new Swap(DOLPHIN, 40, WILD)), entry(EntityType.PUFFERFISH, new Swap(PUFFERFISH, 40, WILD)), entry(EntityType.TURTLE, new Swap(TURTLE, 20, WILD)),
            entry(EntityType.PIGLIN_BRUTE, new Swap(PIGLIN_BRUTE, 4, BUILT)), entry(EntityType.PILLAGER, new Swap(PILLAGER, 25, ROAMING)), entry(EntityType.RAVAGER, new Swap(RAVAGER, 5, RAID)));

    private static void swapSpawn(MobSpawnEvent.FinalizeSpawn event) {
        Swap swap = SWAPS.get(event.getEntity().getType());
        MobSpawnType type = event.getSpawnType();
        if (swap == null || !swap.when.contains(type)) return;
        if (type == MobSpawnType.TRIGGERED && !(event.getEntity().checkSpawnRules(event.getLevel(), type) && event.getEntity().checkSpawnObstruction(event.getLevel()))) return; // a shrieker tries many places, most of them in vain
        boolean generating = type == MobSpawnType.STRUCTURE || type == MobSpawnType.CHUNK_GENERATION, raid = swap.when == RAID; // not VISIT, though both are events
        if (event.getEntity() instanceof Raider raider && (raider.isPatrolLeader() || raid && raider.getCurrentRaid() == null)) return;
        BlockPos pos = event.getEntity().blockPosition();
        ServerLevelAccessor level = event.getLevel();
        RandomSource random = level.getRandom();
        if (!MutantMob.checkSpawn(level, pos, random, swap.rarity)) return;
        boolean beast = event.getEntity() instanceof Rabbit && level.getDifficulty() != net.minecraft.world.Difficulty.PEACEFUL && random.nextInt(4) == 0;
        MutantMob mutant = (type == MobSpawnType.PATROL && random.nextInt(3) == 0 ? RAVAGER : beast ? KILLER_BUNNY : swap.mutant).get().create(level.getLevel()); // some patrols bring the big one, and not every rabbit is harmless
        if (mutant == null) return;
        for (int i = 0; i < 72; i++) { // much bigger, so it needs a roomier spot nearby
            int x = pos.getX() + random.nextInt(9) - 4, z = pos.getZ() + random.nextInt(9) - 4;
            if (generating) { // must not look at the neighbours of its chunk; fits everything up to 3 blocks wide
                x = Mth.clamp(x, (pos.getX() & ~15) + 1, (pos.getX() & ~15) + 14);
                z = Mth.clamp(z, (pos.getZ() & ~15) + 1, (pos.getZ() & ~15) + 14);
            }
            boolean swims = mutant instanceof MutantGuardian || mutant instanceof MutantSwimmer && level.getFluidState(pos).is(FluidTags.WATER), covered = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ()) > pos.getY() + 1, indoors = !swims && (covered || swap.when == BUILT && !(mutant instanceof MutantAnimal));
            BlockPos at = new BlockPos(x, swims ? pos.getY() + random.nextInt(5) - 2 : indoors ? pos.getY() + (i < 24 ? 0 : random.nextInt(8) - 3) : level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
            for (int down = 0; indoors && down < 5 && level.getBlockState(at.below()).isAir(); down++) at = at.below(); // ruins have few level floors
            mutant.moveTo(at, event.getEntity().getYRot(), 0);
            boolean fits = Math.abs(at.getY() - pos.getY()) < 9 && (swims ? level.getFluidState(at).is(FluidTags.WATER) : indoors ? level.getBlockState(at.below()).isFaceSturdy(level, at.below(), Direction.UP) : level.getFluidState(at).isEmpty() && level.getBlockState(at.below()).is(BlockTags.RABBITS_SPAWNABLE_ON)); // grass, snow and sand
            if (!fits || !level.noCollision(mutant) || !mutant.checkSpawnObstruction(level)) continue;
            if (type == MobSpawnType.TRIGGERED && mutant.getBoundingBox().intersects(event.getEntity().getBoundingBox())) continue; // in the way of the other the shrieker would call yet another one
            if (swap.when == BUILT) mutant.setPersistenceRequired(); // waits for visitors like the others in the mansion
            if (!raid) event.setSpawnCancelled(true); // a raid counts its members and would wait forever: there it comes on top
            ForgeEventFactory.onFinalizeSpawn(mutant, level, event.getDifficulty(), type, null, null);
            level.addFreshEntityWithPassengers(mutant);
            return;
        }
    }

    /** Killer bunnies, jockeys and charged creepers share their type with the ordinary ones, and the type is all that mutating potions look at. */
    private static void keepOddOnes(EntityJoinLevelEvent event) {
        if (event.loadedFromDisk() || !(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof Mob mutant) || !ForgeRegistries.ENTITY_TYPES.getKey(mutant.getType()).getPath().startsWith("mutant_")) return;
        for (Mob old : level.getEntitiesOfClass(Mob.class, mutant.getBoundingBox(), e -> e != mutant && e.position().distanceToSqr(mutant.position()) < 0.01)) { // still there while its mutant appears
            EntityType<? extends MutantMob> odd = oddOne(old);
            MutantMob one = odd == null || odd == mutant.getType() ? null : odd.create(level);
            if (one == null) continue;
            event.setCanceled(true);
            Entity mount = old.getRootVehicle();
            one.moveTo(mount.getX(), mount.getY(), mount.getZ(), old.getYRot(), 0);
            one.setCustomName(mutant.getCustomName());
            if (mutant.isPersistenceRequired()) one.setPersistenceRequired();
            List.copyOf(mount.getPassengers()).forEach(Entity::discard);
            mount.discard();
            level.addFreshEntity(one);
            return;
        }
    }

    @Nullable
    private static EntityType<? extends MutantMob> oddOne(Mob one) {
        if (one instanceof Rabbit rabbit && rabbit.getVariant() == Rabbit.Variant.EVIL) return KILLER_BUNNY.get();
        if (one instanceof Creeper creeper && creeper.isPowered()) return CHARGED_CREEPER.get();
        Entity mount = one.getRootVehicle(), rider = mount.getFirstPassenger();
        return mount instanceof Spider && rider instanceof AbstractSkeleton ? SPIDER_JOCKEY.get() : mount instanceof Chicken && rider instanceof Zombie zombie && zombie.isBaby() ? CHICKEN_JOCKEY.get() : null;
    }

    /** Mutant More's potions leave the wither and the dragon alone, as it has no mutants of them. A pack on top is the only one sure to be read after its own. */
    private static void openBossesToMutation(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.SERVER_DATA || !ModList.get().isLoaded("mutantmore")) return;
        Path path = ModList.get().getModFileById(ID).getFile().findResource("over_mutantmore");
        event.addRepositorySource(packs -> packs.accept(Pack.readMetaAndCreate(ID + "/over_mutantmore", Component.literal("Mutant Extra"), true,
                id -> new PathPackResources(id, true, path), PackType.SERVER_DATA, Pack.Position.TOP, PackSource.BUILT_IN)));
    }

    /** Sneaking does not get you out of the grip of a mutant; hurting it does. */
    private static void keepPreyInside(EntityMountEvent event) {
        if (event.isDismounting() && event.getEntityBeingMounted() instanceof MutantMob mutant && mutant.isHolding() && mutant.isAlive() && !mutant.isRemoved()
                && event.getEntityMounting() instanceof LivingEntity prey && prey.isAlive() && !prey.isRemoved()) event.setCanceled(true);
    }
}
