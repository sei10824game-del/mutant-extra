package io.github.mutantextra.client;

import io.github.mutantextra.entity.StormRod;
import io.github.mutantextra.entity.MutantFox;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.model.EvokerFangsModel;
import io.github.mutantextra.entity.MutantGolem;
import io.github.mutantextra.entity.Fangs;
import io.github.mutantextra.entity.Stampede;
import net.minecraft.client.model.CowModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.world.entity.animal.Cow;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.github.mutantextra.MutantExtra;
import io.github.mutantextra.entity.Spike;
import io.github.mutantextra.entity.MutantGuardian;
import io.github.mutantextra.entity.MutantMob;
import io.github.mutantextra.entity.ThrownCleaver;
import io.github.mutantextra.entity.TidalWave;
import io.github.mutantextra.entity.WebShot;
import net.minecraft.client.Minecraft;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.joml.Matrix4f;

import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

import static java.util.Map.entry;

@Mod.EventBusSubscriber(modid = MutantExtra.ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
final class ClientSetup {
    private ClientSetup() {}

    private static final Map<String, Supplier<LayerDefinition>> LAYERS = Map.ofEntries(
            entry("spider", Geometry::spider), entry("drowned", Geometry::drowned), entry("slime", Geometry::slime), entry("witch", Geometry::witch), entry("piglin", Geometry::piglin), entry("ghast", Geometry::ghast), entry("guardian", Geometry::guardian),
            entry("stray", Geometry::stray), entry("wave", Geometry::wave), entry("hex_bolt", Geometry::hex_bolt), entry("spine", Geometry::spine), entry("tear", Geometry::tear), entry("ice_spike", Geometry::ice_spike),
            entry("silverfish", Geometry::silverfish), entry("endermite", Geometry::endermite), entry("magma_cube", Geometry::magma_cube), entry("scale", Geometry::scale), entry("rift_orb", Geometry::rift_orb), entry("magma_bomb", Geometry::magma_bomb), entry("magma_spike", Geometry::magma_spike), entry("rift_spike", Geometry::rift_spike),
            entry("wolf", Geometry::wolf), entry("chicken", Geometry::chicken), entry("sheep", Geometry::sheep), entry("egg", Geometry::egg), entry("feather", Geometry::feather), entry("wool_ball", Geometry::wool_ball),
            entry("cow", Geometry::cow), entry("bee", Geometry::bee), entry("rabbit", Geometry::rabbit), entry("stinger", Geometry::stinger), entry("honey_glob", Geometry::honey_glob), entry("carrot", Geometry::carrot),
            entry("villager", Geometry::villager), entry("golem", Geometry::golem), entry("evoker", Geometry::evoker), entry("emerald", Geometry::emerald), entry("anvil", Geometry::anvil), entry("iron_fist", Geometry::iron_fist),
            entry("vindicator", Geometry::vindicator), entry("pillager", Geometry::pillager), entry("ravager", Geometry::ravager), entry("hatchet", Geometry::hatchet), entry("ballista_bolt", Geometry::ballista_bolt),
            entry("quarrel", Geometry::quarrel), entry("rocket", Geometry::rocket), entry("boulder", Geometry::boulder), entry("zombified_piglin", Geometry::zombified_piglin), entry("piglin_brute", Geometry::piglin_brute), entry("zoglin", Geometry::zoglin), entry("strider", Geometry::strider), entry("blackstone_spike", Geometry::blackstone_spike), entry("lava_glob", Geometry::lava_glob), entry("flail_ball", Geometry::flail_ball), entry("ice_boulder", Geometry::ice_boulder), entry("bamboo_javelin", Geometry::bamboo_javelin), entry("foxfire", Geometry::foxfire), entry("polar_bear", Geometry::polar_bear), entry("goat", Geometry::goat), entry("panda", Geometry::panda), entry("fox", Geometry::fox), entry("ink_bomb", Geometry::ink_bomb), entry("glow_orb", Geometry::glow_orb), entry("puffer_spine", Geometry::puffer_spine), entry("thrown_scute", Geometry::thrown_scute), entry("squid", Geometry::squid), entry("glow_squid", Geometry::glow_squid), entry("dolphin", Geometry::dolphin), entry("pufferfish", Geometry::pufferfish), entry("turtle", Geometry::turtle), entry("cod_dart", Geometry::cod_dart), entry("coral_thorn", Geometry::coral_thorn), entry("bubble", Geometry::bubble), entry("jelly_glob", Geometry::jelly_glob), entry("cod", Geometry::cod), entry("salmon", Geometry::salmon), entry("tropical_fish", Geometry::tropical_fish), entry("axolotl", Geometry::axolotl), entry("tadpole", Geometry::tadpole), entry("frog", Geometry::frog), entry("crate", Geometry::crate), entry("rib", Geometry::rib), entry("horse_head", Geometry::horse_head), entry("horse", Geometry::horse), entry("donkey", Geometry::donkey), entry("mule", Geometry::mule), entry("skeleton_horse", Geometry::skeleton_horse), entry("zombie_horse", Geometry::zombie_horse), entry("sand_spit", Geometry::sand_spit), entry("llama_spit", Geometry::llama_spit), entry("dye_bomb", Geometry::dye_bomb), entry("flask", Geometry::flask), entry("camel", Geometry::camel), entry("llama", Geometry::llama), entry("trader_llama", Geometry::trader_llama), entry("wandering_trader", Geometry::wandering_trader), entry("hairball", Geometry::hairball), entry("plume", Geometry::plume), entry("batling", Geometry::batling), entry("toadstool_bomb", Geometry::toadstool_bomb), entry("toadstool", Geometry::toadstool), entry("cat", Geometry::cat), entry("ocelot", Geometry::ocelot), entry("parrot", Geometry::parrot), entry("bat", Geometry::bat), entry("mooshroom", Geometry::mooshroom), entry("treasure", Geometry::treasure), entry("refrain", Geometry::refrain), entry("clod", Geometry::clod), entry("venom", Geometry::venom), entry("venom_quill", Geometry::venom_quill), entry("ghost_blade", Geometry::ghost_blade), entry("torchflower", Geometry::torchflower), entry("pitcher_plant", Geometry::pitcher_plant), entry("allay", Geometry::allay), entry("sniffer", Geometry::sniffer), entry("cave_spider", Geometry::cave_spider), entry("vex", Geometry::vex), entry("star_arrow", Geometry::star_arrow), entry("uprooted_tree", Geometry::uprooted_tree), entry("prism", Geometry::prism), entry("illusioner", Geometry::illusioner), entry("giant", Geometry::giant), entry("elder_guardian", Geometry::elder_guardian), entry("sculk_spike", Geometry::sculk_spike), entry("lost_soul", Geometry::lost_soul), entry("warden", Geometry::warden), entry("soul_skull", Geometry::soul_skull), entry("dragon_fire", Geometry::dragon_fire), entry("grave_rib", Geometry::grave_rib), entry("wither", Geometry::wither), entry("ender_dragon", Geometry::ender_dragon), entry("bone_arrow", Geometry::bone_arrow), entry("holy_orb", Geometry::holy_orb), entry("storm_rod", Geometry::storm_rod), entry("killer_bunny", Geometry::killer_bunny), entry("spider_jockey", Geometry::spider_jockey), entry("chicken_jockey", Geometry::chicken_jockey), entry("charged_creeper", Geometry::charged_creeper));

    private static ModelLayerLocation layer(String name) { return new ModelLayerLocation(new ResourceLocation(MutantExtra.ID, name), "main"); }

    private static ResourceLocation texture(String name) { return new ResourceLocation(MutantExtra.ID, "textures/entity/" + name + ".png"); }

    @SubscribeEvent
    static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) { LAYERS.forEach((name, layer) -> event.registerLayerDefinition(layer(name), layer)); }

    @SubscribeEvent
    static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(MutantExtra.SPIDER.get(), c -> new Mutant<>(c, "spider", RenderType::entityCutoutNoCull, MutantModel::spider, Anims.SPIDER, Anims.SPIDER_DEATH, 1.4F));
        event.registerEntityRenderer(MutantExtra.DROWNED.get(), c -> new Mutant<>(c, "drowned", RenderType::entityCutoutNoCull, MutantModel::drowned, Anims.DROWNED, Anims.DROWNED_DEATH, 1));
        event.registerEntityRenderer(MutantExtra.SLIME.get(), c -> new Mutant<>(c, "slime", RenderType::entityTranslucent, MutantModel::slime, Anims.SLIME, Anims.SLIME_DEATH, 1.3F));
        event.registerEntityRenderer(MutantExtra.WITCH.get(), c -> new Mutant<>(c, "witch", RenderType::entityCutoutNoCull, MutantModel::witch, Anims.WITCH, Anims.WITCH_DEATH, 0.8F));
        event.registerEntityRenderer(MutantExtra.PIGLIN.get(), c -> new Mutant<>(c, "piglin", RenderType::entityCutoutNoCull, MutantModel::piglin, Anims.PIGLIN, Anims.PIGLIN_DEATH, 1));
        event.registerEntityRenderer(MutantExtra.ACID_GLOB.get(), c -> new ThrownItemRenderer<>(c, 1.6F, false));
        event.registerEntityRenderer(MutantExtra.WEB_SHOT.get(), Web::new);
        event.registerEntityRenderer(MutantExtra.TIDAL_WAVE.get(), c -> new Simple<>(c, "wave", RenderType::entityTranslucent, false, (wave, pose, age, partial) -> {
            pose.mulPose(Axis.YP.rotationDegrees(180 - wave.getYRot()));
            grow(pose, 1.15F, age, TidalWave.LIFE);
        }));
        event.registerEntityRenderer(MutantExtra.HEX_BOLT.get(), c -> new Simple<>(c, "hex_bolt", RenderType::entityCutoutNoCull, true, (bolt, pose, age, partial) -> {
            pose.translate(0, bolt.getBbHeight() / 2, 0);
            pose.mulPose(Axis.YP.rotationDegrees(Mth.rotLerp(partial, bolt.yRotO, bolt.getYRot())));
            pose.mulPose(Axis.ZP.rotationDegrees(age * 14));
            pose.scale(-1.3F, -1.3F, -1.3F);
        }));
        event.registerEntityRenderer(MutantExtra.SPINE.get(), c -> new Simple<>(c, "spine", RenderType::entityCutoutNoCull, false, ClientSetup::alongFlight));
        event.registerEntityRenderer(MutantExtra.TEAR.get(), c -> new Simple<>(c, "tear", RenderType::entityCutoutNoCull, true, ClientSetup::alongFlight));
        event.registerEntityRenderer(MutantExtra.ICE_SPIKE.get(), c -> new Simple<>(c, "ice_spike", RenderType::entityTranslucent, false, ClientSetup::sprout));
        event.registerEntityRenderer(MutantExtra.MAGMA_SPIKE.get(), c -> new Simple<>(c, "magma_spike", RenderType::entityCutoutNoCull, true, ClientSetup::sprout));
        event.registerEntityRenderer(MutantExtra.RIFT_SPIKE.get(), c -> new Simple<>(c, "rift_spike", RenderType::entityTranslucent, true, ClientSetup::sprout));
        event.registerEntityRenderer(MutantExtra.SCALE.get(), c -> new Simple<>(c, "scale", RenderType::entityCutoutNoCull, false, ClientSetup::alongFlight));
        event.registerEntityRenderer(MutantExtra.RIFT_ORB.get(), c -> new Simple<>(c, "rift_orb", RenderType::entityCutoutNoCull, true, ClientSetup::tumble));
        event.registerEntityRenderer(MutantExtra.MAGMA_BOMB.get(), c -> new Simple<>(c, "magma_bomb", RenderType::entityCutoutNoCull, true, ClientSetup::tumble));
        event.registerEntityRenderer(MutantExtra.GHAST.get(), c -> new Mutant<>(c, "ghast", RenderType::entityCutoutNoCull, MutantModel::ghast, Anims.GHAST, Anims.GHAST_DEATH, 2));
        event.registerEntityRenderer(MutantExtra.GUARDIAN.get(), c -> new Beamer<>(c, "guardian", MutantModel::guardian, Anims.GUARDIAN, Anims.GUARDIAN_DEATH, 1.4F));
        event.registerEntityRenderer(MutantExtra.STRAY.get(), c -> new Mutant<>(c, "stray", RenderType::entityCutoutNoCull, MutantModel::stray, Anims.STRAY, Anims.STRAY_DEATH, 0.8F));
        event.registerEntityRenderer(MutantExtra.SILVERFISH.get(), c -> new Mutant<>(c, "silverfish", RenderType::entityCutoutNoCull, MutantModel::silverfish, Anims.SILVERFISH, Anims.SILVERFISH_DEATH, 1.2F));
        event.registerEntityRenderer(MutantExtra.ENDERMITE.get(), c -> new Mutant<>(c, "endermite", RenderType::entityCutoutNoCull, MutantModel::endermite, Anims.ENDERMITE, Anims.ENDERMITE_DEATH, 1));
        event.registerEntityRenderer(MutantExtra.MAGMA_CUBE.get(), c -> new Mutant<>(c, "magma_cube", RenderType::entityCutoutNoCull, MutantModel::magmaCube, Anims.MAGMA_CUBE, Anims.MAGMA_CUBE_DEATH, 1.5F));
        event.registerEntityRenderer(MutantExtra.WOLF.get(), c -> new Mutant<>(c, "wolf", RenderType::entityCutoutNoCull, MutantModel::wolf, Anims.WOLF, Anims.WOLF_DEATH, 1));
        event.registerEntityRenderer(MutantExtra.CHICKEN.get(), c -> new Mutant<>(c, "chicken", RenderType::entityCutoutNoCull, MutantModel::chicken, Anims.CHICKEN, Anims.CHICKEN_DEATH, 0.9F));
        event.registerEntityRenderer(MutantExtra.SHEEP.get(), c -> new Mutant<>(c, "sheep", RenderType::entityCutoutNoCull, MutantModel::sheep, Anims.SHEEP, Anims.SHEEP_DEATH, 1.3F));
        event.registerEntityRenderer(MutantExtra.EGG.get(), c -> new Simple<>(c, "egg", RenderType::entityCutoutNoCull, true, ClientSetup::tumble));
        event.registerEntityRenderer(MutantExtra.FEATHER.get(), c -> new Simple<>(c, "feather", RenderType::entityCutoutNoCull, false, ClientSetup::alongFlight));
        event.registerEntityRenderer(MutantExtra.WOOL_BALL.get(), c -> new Simple<>(c, "wool_ball", RenderType::entityCutoutNoCull, true, ClientSetup::tumble));
        event.registerEntityRenderer(MutantExtra.COW.get(), c -> new Mutant<>(c, "cow", RenderType::entityCutoutNoCull, MutantModel::cow, Anims.COW, Anims.COW_DEATH, 1.3F));
        event.registerEntityRenderer(MutantExtra.BEE.get(), c -> new Mutant<>(c, "bee", RenderType::entityTranslucent, MutantModel::bee, Anims.BEE, Anims.BEE_DEATH, 1));
        event.registerEntityRenderer(MutantExtra.RABBIT.get(), c -> new Mutant<>(c, "rabbit", RenderType::entityCutoutNoCull, MutantModel::rabbit, Anims.RABBIT, Anims.RABBIT_DEATH, 0.8F));
        event.registerEntityRenderer(MutantExtra.STINGER.get(), c -> new Simple<>(c, "stinger", RenderType::entityCutoutNoCull, false, ClientSetup::alongFlight));
        event.registerEntityRenderer(MutantExtra.HONEY.get(), c -> new Simple<>(c, "honey_glob", RenderType::entityCutoutNoCull, true, ClientSetup::tumble));
        event.registerEntityRenderer(MutantExtra.CARROT.get(), c -> new Simple<>(c, "carrot", RenderType::entityCutoutNoCull, false, ClientSetup::alongFlight));
        event.registerEntityRenderer(MutantExtra.STAMPEDE.get(), Herd::new);
        event.registerEntityRenderer(MutantExtra.VILLAGER.get(), c -> new Mutant<>(c, "villager", RenderType::entityCutoutNoCull, MutantModel::villager, Anims.VILLAGER, Anims.VILLAGER_DEATH, 0.9F));
        event.registerEntityRenderer(MutantExtra.GOLEM.get(), Cracked::new);
        event.registerEntityRenderer(MutantExtra.EVOKER.get(), c -> new Mutant<>(c, "evoker", RenderType::entityCutoutNoCull, MutantModel::evoker, Anims.EVOKER, Anims.EVOKER_DEATH, 0.7F));
        event.registerEntityRenderer(MutantExtra.EMERALD.get(), c -> new Simple<>(c, "emerald", RenderType::entityCutoutNoCull, true, ClientSetup::alongFlight));
        event.registerEntityRenderer(MutantExtra.ANVIL.get(), c -> new Simple<>(c, "anvil", RenderType::entityCutoutNoCull, false, ClientSetup::tumble));
        event.registerEntityRenderer(MutantExtra.IRON_FIST.get(), c -> new Simple<>(c, "iron_fist", RenderType::entityCutoutNoCull, false, (fist, pose, age, partial) -> {
            Vec3 v = fist.getDeltaMovement();
            pose.translate(0, fist.getBbHeight() / 2, 0);
            pose.mulPose(Axis.YP.rotationDegrees((float) Mth.atan2(v.x, v.z) * Mth.RAD_TO_DEG));
            pose.mulPose(Axis.XP.rotationDegrees((float) -Mth.atan2(v.y, v.horizontalDistance()) * Mth.RAD_TO_DEG));
            pose.mulPose(Axis.ZP.rotationDegrees(age * 25));
            pose.scale(-1, 1, -1);
        }));
        event.registerEntityRenderer(MutantExtra.VINDICATOR.get(), c -> new Mutant<>(c, "vindicator", RenderType::entityCutoutNoCull, MutantModel::vindicator, Anims.VINDICATOR, Anims.VINDICATOR_DEATH, 0.9F));
        event.registerEntityRenderer(MutantExtra.PILLAGER.get(), c -> new Mutant<>(c, "pillager", RenderType::entityCutoutNoCull, MutantModel::pillager, Anims.PILLAGER, Anims.PILLAGER_DEATH, 0.8F));
        event.registerEntityRenderer(MutantExtra.RAVAGER.get(), c -> new Mutant<>(c, "ravager", RenderType::entityCutoutNoCull, MutantModel::ravager, Anims.RAVAGER, Anims.RAVAGER_DEATH, 1.7F));
        event.registerEntityRenderer(MutantExtra.HATCHET.get(), c -> new Simple<>(c, "hatchet", RenderType::entityCutoutNoCull, false, (hatchet, pose, age, partial) -> {
            pose.translate(0, hatchet.getBbHeight() / 2, 0);
            pose.mulPose(Axis.YP.rotationDegrees(Mth.rotLerp(partial, hatchet.yRotO, hatchet.getYRot())));
            pose.mulPose(Axis.XP.rotationDegrees(age * 40)); // over and over
            pose.scale(-1.1F, -1.1F, 1.1F);
        }));
        event.registerEntityRenderer(MutantExtra.BALLISTA_BOLT.get(), c -> new Simple<>(c, "ballista_bolt", RenderType::entityCutoutNoCull, false, ClientSetup::alongFlight));
        event.registerEntityRenderer(MutantExtra.QUARREL.get(), c -> new Simple<>(c, "quarrel", RenderType::entityCutoutNoCull, false, ClientSetup::alongFlight));
        event.registerEntityRenderer(MutantExtra.ROCKET.get(), c -> new Simple<>(c, "rocket", RenderType::entityCutoutNoCull, true, ClientSetup::alongFlight));
        event.registerEntityRenderer(MutantExtra.BOULDER.get(), c -> new Simple<>(c, "boulder", RenderType::entityCutoutNoCull, false, ClientSetup::tumble));
        event.registerEntityRenderer(MutantExtra.ZOMBIFIED_PIGLIN.get(), c -> new Mutant<>(c, "zombified_piglin", RenderType::entityCutoutNoCull, MutantModel::zombifiedPiglin, Anims.ZOMBIFIED_PIGLIN, Anims.ZOMBIFIED_PIGLIN_DEATH, 1));
        event.registerEntityRenderer(MutantExtra.PIGLIN_BRUTE.get(), c -> new Mutant<>(c, "piglin_brute", RenderType::entityCutoutNoCull, MutantModel::piglinBrute, Anims.PIGLIN_BRUTE, Anims.PIGLIN_BRUTE_DEATH, 1.2F));
        event.registerEntityRenderer(MutantExtra.ZOGLIN.get(), c -> new Mutant<>(c, "zoglin", RenderType::entityCutoutNoCull, MutantModel::zoglin, Anims.ZOGLIN, Anims.ZOGLIN_DEATH, 1.4F));
        event.registerEntityRenderer(MutantExtra.STRIDER.get(), c -> new Mutant<>(c, "strider", RenderType::entityCutoutNoCull, MutantModel::strider, Anims.STRIDER, Anims.STRIDER_DEATH, 1.3F));
        event.registerEntityRenderer(MutantExtra.BLACKSTONE_SPIKE.get(), c -> new Simple<>(c, "blackstone_spike", RenderType::entityCutoutNoCull, false, ClientSetup::sprout));
        event.registerEntityRenderer(MutantExtra.LAVA_GLOB.get(), c -> new Simple<>(c, "lava_glob", RenderType::entityCutoutNoCull, true, ClientSetup::alongFlight));
        event.registerEntityRenderer(MutantExtra.FLAIL_BALL.get(), Flail::new);
        event.registerEntityRenderer(MutantExtra.ICE_BOULDER.get(), c -> new Simple<>(c, "ice_boulder", RenderType::entityCutoutNoCull, false, ClientSetup::alongFlight));
        event.registerEntityRenderer(MutantExtra.BAMBOO_JAVELIN.get(), c -> new Simple<>(c, "bamboo_javelin", RenderType::entityCutoutNoCull, false, ClientSetup::alongFlight));
        event.registerEntityRenderer(MutantExtra.FOXFIRE.get(), c -> new Simple<>(c, "foxfire", RenderType::entityCutoutNoCull, true, ClientSetup::alongFlight));
        event.registerEntityRenderer(MutantExtra.POLAR_BEAR.get(), c -> new Mutant<>(c, "polar_bear", RenderType::entityCutoutNoCull, MutantModel::polarBear, Anims.POLAR_BEAR, Anims.POLAR_BEAR_DEATH, 1.4F));
        event.registerEntityRenderer(MutantExtra.GOAT.get(), c -> new Mutant<>(c, "goat", RenderType::entityCutoutNoCull, MutantModel::goat, Anims.GOAT, Anims.GOAT_DEATH, 1.1F));
        event.registerEntityRenderer(MutantExtra.PANDA.get(), c -> new Mutant<>(c, "panda", RenderType::entityCutoutNoCull, MutantModel::panda, Anims.PANDA, Anims.PANDA_DEATH, 1.2F));
        event.registerEntityRenderer(MutantExtra.FOX.get(), Thief::new);
        event.registerEntityRenderer(MutantExtra.INK_BOMB.get(), c -> new Simple<>(c, "ink_bomb", RenderType::entityCutoutNoCull, false, ClientSetup::alongFlight));
        event.registerEntityRenderer(MutantExtra.GLOW_ORB.get(), c -> new Simple<>(c, "glow_orb", RenderType::entityCutoutNoCull, true, ClientSetup::alongFlight));
        event.registerEntityRenderer(MutantExtra.PUFFER_SPINE.get(), c -> new Simple<>(c, "puffer_spine", RenderType::entityCutoutNoCull, false, ClientSetup::alongFlight));
        event.registerEntityRenderer(MutantExtra.THROWN_SCUTE.get(), c -> new Simple<>(c, "thrown_scute", RenderType::entityCutoutNoCull, false, ClientSetup::tumble));
        event.registerEntityRenderer(MutantExtra.SQUID.get(), c -> new Mutant<>(c, "squid", RenderType::entityCutoutNoCull, MutantModel::squid, Anims.SQUID, Anims.SQUID_DEATH, 1.2F));
        event.registerEntityRenderer(MutantExtra.GLOW_SQUID.get(), c -> new Mutant<>(c, "glow_squid", RenderType::entityCutoutNoCull, MutantModel::glowSquid, Anims.GLOW_SQUID, Anims.GLOW_SQUID_DEATH, 1));
        event.registerEntityRenderer(MutantExtra.DOLPHIN.get(), c -> new Mutant<>(c, "dolphin", RenderType::entityCutoutNoCull, MutantModel::dolphin, Anims.DOLPHIN, Anims.DOLPHIN_DEATH, 1.1F));
        event.registerEntityRenderer(MutantExtra.PUFFERFISH.get(), c -> new Mutant<>(c, "pufferfish", RenderType::entityCutoutNoCull, MutantModel::pufferfish, Anims.PUFFERFISH, Anims.PUFFERFISH_DEATH, 1));
        event.registerEntityRenderer(MutantExtra.TURTLE.get(), c -> new Mutant<>(c, "turtle", RenderType::entityCutoutNoCull, MutantModel::turtle, Anims.TURTLE, Anims.TURTLE_DEATH, 1.5F));
        event.registerEntityRenderer(MutantExtra.COD_DART.get(), c -> new Simple<>(c, "cod_dart", RenderType::entityCutoutNoCull, false, ClientSetup::alongFlight));
        event.registerEntityRenderer(MutantExtra.CORAL_THORN.get(), c -> new Simple<>(c, "coral_thorn", RenderType::entityCutoutNoCull, false, ClientSetup::alongFlight));
        event.registerEntityRenderer(MutantExtra.BUBBLE.get(), c -> new Simple<>(c, "bubble", RenderType::entityCutoutNoCull, false, ClientSetup::tumble));
        event.registerEntityRenderer(MutantExtra.JELLY_GLOB.get(), c -> new Simple<>(c, "jelly_glob", RenderType::entityCutoutNoCull, false, ClientSetup::alongFlight));
        event.registerEntityRenderer(MutantExtra.COD.get(), c -> new Mutant<>(c, "cod", RenderType::entityCutoutNoCull, MutantModel::cod, Anims.COD, Anims.COD_DEATH, 1));
        event.registerEntityRenderer(MutantExtra.SALMON.get(), c -> new Mutant<>(c, "salmon", RenderType::entityCutoutNoCull, MutantModel::salmon, Anims.SALMON, Anims.SALMON_DEATH, 1));
        event.registerEntityRenderer(MutantExtra.TROPICAL_FISH.get(), c -> new Mutant<>(c, "tropical_fish", RenderType::entityCutoutNoCull, MutantModel::tropicalFish, Anims.TROPICAL_FISH, Anims.TROPICAL_FISH_DEATH, 0.8F));
        event.registerEntityRenderer(MutantExtra.AXOLOTL.get(), c -> new Mutant<>(c, "axolotl", RenderType::entityCutoutNoCull, MutantModel::axolotl, Anims.AXOLOTL, Anims.AXOLOTL_DEATH, 1.1F));
        event.registerEntityRenderer(MutantExtra.TADPOLE.get(), c -> new Mutant<>(c, "tadpole", RenderType::entityCutoutNoCull, MutantModel::tadpole, Anims.TADPOLE, Anims.TADPOLE_DEATH, 0.8F));
        event.registerEntityRenderer(MutantExtra.FROG.get(), c -> new Mutant<>(c, "frog", RenderType::entityCutoutNoCull, MutantModel::frog, Anims.FROG, Anims.FROG_DEATH, 1.3F));
        event.registerEntityRenderer(MutantExtra.CRATE.get(), c -> new Simple<>(c, "crate", RenderType::entityCutoutNoCull, false, ClientSetup::tumble));
        event.registerEntityRenderer(MutantExtra.RIB.get(), c -> new Simple<>(c, "rib", RenderType::entityCutoutNoCull, false, ClientSetup::alongFlight));
        event.registerEntityRenderer(MutantExtra.HORSE_HEAD.get(), c -> new Simple<>(c, "horse_head", RenderType::entityCutoutNoCull, false, ClientSetup::alongFlight));
        event.registerEntityRenderer(MutantExtra.HORSE.get(), c -> new Mutant<>(c, "horse", RenderType::entityCutoutNoCull, MutantModel::horse, Anims.HORSE, Anims.HORSE_DEATH, 1.2F));
        event.registerEntityRenderer(MutantExtra.DONKEY.get(), c -> new Mutant<>(c, "donkey", RenderType::entityCutoutNoCull, MutantModel::donkey, Anims.DONKEY, Anims.DONKEY_DEATH, 1.2F));
        event.registerEntityRenderer(MutantExtra.MULE.get(), c -> new Mutant<>(c, "mule", RenderType::entityCutoutNoCull, MutantModel::mule, Anims.MULE, Anims.MULE_DEATH, 1.2F));
        event.registerEntityRenderer(MutantExtra.SKELETON_HORSE.get(), c -> new Mutant<>(c, "skeleton_horse", RenderType::entityCutoutNoCull, MutantModel::skeletonHorse, Anims.SKELETON_HORSE, Anims.SKELETON_HORSE_DEATH, 1));
        event.registerEntityRenderer(MutantExtra.ZOMBIE_HORSE.get(), c -> new Mutant<>(c, "zombie_horse", RenderType::entityCutoutNoCull, MutantModel::zombieHorse, Anims.ZOMBIE_HORSE, Anims.ZOMBIE_HORSE_DEATH, 1.2F));
        event.registerEntityRenderer(MutantExtra.SAND_SPIT.get(), c -> new Simple<>(c, "sand_spit", RenderType::entityCutoutNoCull, false, ClientSetup::tumble));
        event.registerEntityRenderer(MutantExtra.LLAMA_SPIT.get(), c -> new Simple<>(c, "llama_spit", RenderType::entityCutoutNoCull, true, ClientSetup::alongFlight));
        event.registerEntityRenderer(MutantExtra.DYE_BOMB.get(), c -> new Simple<>(c, "dye_bomb", RenderType::entityCutoutNoCull, false, ClientSetup::tumble));
        event.registerEntityRenderer(MutantExtra.FLASK.get(), c -> new Simple<>(c, "flask", RenderType::entityCutoutNoCull, true, ClientSetup::tumble));
        event.registerEntityRenderer(MutantExtra.CAMEL.get(), c -> new Mutant<>(c, "camel", RenderType::entityCutoutNoCull, MutantModel::camel, Anims.CAMEL, Anims.CAMEL_DEATH, 1.3F));
        event.registerEntityRenderer(MutantExtra.LLAMA.get(), c -> new Mutant<>(c, "llama", RenderType::entityCutoutNoCull, MutantModel::llama, Anims.LLAMA, Anims.LLAMA_DEATH, 1.2F));
        event.registerEntityRenderer(MutantExtra.TRADER_LLAMA.get(), c -> new Mutant<>(c, "trader_llama", RenderType::entityCutoutNoCull, MutantModel::traderLlama, Anims.TRADER_LLAMA, Anims.TRADER_LLAMA_DEATH, 1.2F));
        event.registerEntityRenderer(MutantExtra.WANDERING_TRADER.get(), c -> new Mutant<>(c, "wandering_trader", RenderType::entityCutoutNoCull, MutantModel::trader, Anims.WANDERING_TRADER, Anims.WANDERING_TRADER_DEATH, 1));
        event.registerEntityRenderer(MutantExtra.HAIRBALL.get(), c -> new Simple<>(c, "hairball", RenderType::entityCutoutNoCull, false, ClientSetup::tumble));
        event.registerEntityRenderer(MutantExtra.PLUME.get(), c -> new Simple<>(c, "plume", RenderType::entityCutoutNoCull, false, ClientSetup::alongFlight));
        event.registerEntityRenderer(MutantExtra.BATLING.get(), c -> new Simple<>(c, "batling", RenderType::entityCutoutNoCull, false, ClientSetup::alongFlight));
        event.registerEntityRenderer(MutantExtra.TOADSTOOL_BOMB.get(), c -> new Simple<>(c, "toadstool_bomb", RenderType::entityCutoutNoCull, false, ClientSetup::tumble));
        event.registerEntityRenderer(MutantExtra.TOADSTOOL.get(), c -> new Simple<>(c, "toadstool", RenderType::entityCutoutNoCull, false, ClientSetup::sprout));
        event.registerEntityRenderer(MutantExtra.CAT.get(), c -> new Mutant<>(c, "cat", RenderType::entityCutoutNoCull, MutantModel::cat, Anims.CAT, Anims.CAT_DEATH, 0.9F));
        event.registerEntityRenderer(MutantExtra.OCELOT.get(), c -> new Mutant<>(c, "ocelot", RenderType::entityCutoutNoCull, MutantModel::ocelot, Anims.OCELOT, Anims.OCELOT_DEATH, 0.9F));
        event.registerEntityRenderer(MutantExtra.PARROT.get(), c -> new Mutant<>(c, "parrot", RenderType::entityCutoutNoCull, MutantModel::parrot, Anims.PARROT, Anims.PARROT_DEATH, 0.8F));
        event.registerEntityRenderer(MutantExtra.BAT.get(), c -> new Mutant<>(c, "bat", RenderType::entityCutoutNoCull, MutantModel::bat, Anims.BAT, Anims.BAT_DEATH, 0.8F));
        event.registerEntityRenderer(MutantExtra.MOOSHROOM.get(), c -> new Mutant<>(c, "mooshroom", RenderType::entityCutoutNoCull, MutantModel::mooshroom, Anims.MOOSHROOM, Anims.MOOSHROOM_DEATH, 1.3F));
        event.registerEntityRenderer(MutantExtra.TREASURE.get(), c -> new Simple<>(c, "treasure", RenderType::entityCutoutNoCull, false, ClientSetup::tumble));
        event.registerEntityRenderer(MutantExtra.REFRAIN.get(), c -> new Simple<>(c, "refrain", RenderType::entityCutoutNoCull, true, ClientSetup::alongFlight));
        event.registerEntityRenderer(MutantExtra.CLOD.get(), c -> new Simple<>(c, "clod", RenderType::entityCutoutNoCull, false, ClientSetup::tumble));
        event.registerEntityRenderer(MutantExtra.VENOM.get(), c -> new Simple<>(c, "venom", RenderType::entityCutoutNoCull, true, ClientSetup::alongFlight));
        event.registerEntityRenderer(MutantExtra.VENOM_QUILL.get(), c -> new Simple<>(c, "venom_quill", RenderType::entityCutoutNoCull, false, ClientSetup::alongFlight));
        event.registerEntityRenderer(MutantExtra.GHOST_BLADE.get(), c -> new Simple<>(c, "ghost_blade", RenderType::entityCutoutNoCull, false, ClientSetup::alongFlight));
        event.registerEntityRenderer(MutantExtra.TORCHFLOWER.get(), c -> new Simple<>(c, "torchflower", RenderType::entityCutoutNoCull, true, ClientSetup::sprout));
        event.registerEntityRenderer(MutantExtra.PITCHER_PLANT.get(), c -> new Simple<>(c, "pitcher_plant", RenderType::entityCutoutNoCull, false, ClientSetup::sprout));
        event.registerEntityRenderer(MutantExtra.ALLAY.get(), c -> new Mutant<>(c, "allay", RenderType::entityCutoutNoCull, MutantModel::allay, Anims.ALLAY, Anims.ALLAY_DEATH, 0.8F));
        event.registerEntityRenderer(MutantExtra.SNIFFER.get(), c -> new Mutant<>(c, "sniffer", RenderType::entityCutoutNoCull, MutantModel::sniffer, Anims.SNIFFER, Anims.SNIFFER_DEATH, 1.7F));
        event.registerEntityRenderer(MutantExtra.CAVE_SPIDER.get(), c -> new Mutant<>(c, "cave_spider", RenderType::entityCutoutNoCull, MutantModel::caveSpider, Anims.CAVE_SPIDER, Anims.CAVE_SPIDER_DEATH, 0.9F));
        event.registerEntityRenderer(MutantExtra.VEX.get(), c -> new Mutant<>(c, "vex", RenderType::entityCutoutNoCull, MutantModel::vex, Anims.VEX, Anims.VEX_DEATH, 0.7F));
        event.registerEntityRenderer(MutantExtra.STAR_ARROW.get(), c -> new Simple<>(c, "star_arrow", RenderType::entityCutoutNoCull, true, ClientSetup::alongFlight));
        event.registerEntityRenderer(MutantExtra.UPROOTED_TREE.get(), c -> new Simple<>(c, "uprooted_tree", RenderType::entityCutoutNoCull, false, ClientSetup::tumble));
        event.registerEntityRenderer(MutantExtra.PRISM.get(), c -> new Simple<>(c, "prism", RenderType::entityCutoutNoCull, false, ClientSetup::alongFlight));
        event.registerEntityRenderer(MutantExtra.ILLUSIONER.get(), c -> new Mutant<>(c, "illusioner", RenderType::entityCutoutNoCull, MutantModel::illusioner, Anims.ILLUSIONER, Anims.ILLUSIONER_DEATH, 0.7F));
        event.registerEntityRenderer(MutantExtra.GIANT.get(), c -> new Mutant<>(c, "giant", RenderType::entityCutoutNoCull, MutantModel::giant, Anims.GIANT, Anims.GIANT_DEATH, 2.6F));
        event.registerEntityRenderer(MutantExtra.ELDER_GUARDIAN.get(), c -> new Beamer<>(c, "elder_guardian", MutantModel::elderGuardian, Anims.ELDER_GUARDIAN, Anims.ELDER_GUARDIAN_DEATH, 2));
        event.registerEntityRenderer(MutantExtra.SCULK_SPIKE.get(), c -> new Simple<>(c, "sculk_spike", RenderType::entityCutoutNoCull, true, ClientSetup::sprout));
        event.registerEntityRenderer(MutantExtra.LOST_SOUL.get(), c -> new Simple<>(c, "lost_soul", RenderType::entityCutoutNoCull, true, ClientSetup::alongFlight));
        event.registerEntityRenderer(MutantExtra.WARDEN.get(), c -> new Mutant<>(c, "warden", RenderType::entityCutoutNoCull, MutantModel::warden, Anims.WARDEN, Anims.WARDEN_DEATH, 1.5F));
        event.registerEntityRenderer(MutantExtra.SOUL_SKULL.get(), c -> new Simple<>(c, "soul_skull", RenderType::entityCutoutNoCull, false, ClientSetup::alongFlight));
        event.registerEntityRenderer(MutantExtra.DRAGON_FIRE.get(), c -> new Simple<>(c, "dragon_fire", RenderType::entityCutoutNoCull, true, ClientSetup::tumble));
        event.registerEntityRenderer(MutantExtra.GRAVE_RIB.get(), c -> new Simple<>(c, "grave_rib", RenderType::entityCutoutNoCull, false, ClientSetup::sprout));
        event.registerEntityRenderer(MutantExtra.MENDING_CRYSTAL.get(), net.minecraft.client.renderer.entity.EndCrystalRenderer::new);
        event.registerEntityRenderer(MutantExtra.WITHER.get(), c -> new Mutant<>(c, "wither", RenderType::entityCutoutNoCull, MutantModel::wither, Anims.WITHER, Anims.WITHER_DEATH, 1.2F));
        event.registerEntityRenderer(MutantExtra.ENDER_DRAGON.get(), c -> new Mutant<>(c, "ender_dragon", RenderType::entityCutoutNoCull, MutantModel::enderDragon, Anims.ENDER_DRAGON, Anims.ENDER_DRAGON_DEATH, 2.6F));
        event.registerEntityRenderer(MutantExtra.BONE_ARROW.get(), c -> new Simple<>(c, "bone_arrow", RenderType::entityCutoutNoCull, true, ClientSetup::alongFlight));
        event.registerEntityRenderer(MutantExtra.HOLY_ORB.get(), c -> new Simple<>(c, "holy_orb", RenderType::entityCutoutNoCull, true, ClientSetup::tumble));
        event.registerEntityRenderer(MutantExtra.STORM_ROD.get(), c -> new Simple<>(c, "storm_rod", RenderType::entityCutoutNoCull, true, ClientSetup::stand));
        event.registerEntityRenderer(MutantExtra.KILLER_BUNNY.get(), c -> new Mutant<>(c, "killer_bunny", RenderType::entityCutoutNoCull, MutantModel::killerBunny, Anims.KILLER_BUNNY, Anims.KILLER_BUNNY_DEATH, 0.8F));
        event.registerEntityRenderer(MutantExtra.SPIDER_JOCKEY.get(), c -> new Mutant<>(c, "spider_jockey", RenderType::entityCutoutNoCull, MutantModel::spiderJockey, Anims.SPIDER_JOCKEY, Anims.SPIDER_JOCKEY_DEATH, 1.4F));
        event.registerEntityRenderer(MutantExtra.CHICKEN_JOCKEY.get(), c -> new Mutant<>(c, "chicken_jockey", RenderType::entityCutoutNoCull, MutantModel::chickenJockey, Anims.CHICKEN_JOCKEY, Anims.CHICKEN_JOCKEY_DEATH, 0.9F));
        event.registerEntityRenderer(MutantExtra.CHARGED_CREEPER.get(), c -> new Mutant<>(c, "charged_creeper", RenderType::entityCutoutNoCull, MutantModel::chargedCreeper, Anims.CHARGED_CREEPER, Anims.CHARGED_CREEPER_DEATH, 1));
        event.registerEntityRenderer(MutantExtra.FANGS.get(), Bite::new);
        event.registerEntityRenderer(MutantExtra.MAW.get(), Bite::new);
        event.registerEntityRenderer(MutantExtra.THROWN_CLEAVER.get(), Cleaver::new);
    }

    @SubscribeEvent
    static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> { // same as the vanilla bow
            ItemProperties.register(MutantExtra.GLACIAL_BOW.get(), new ResourceLocation("pull"), (stack, level, user, seed) -> user == null || user.getUseItem() != stack ? 0 : (stack.getUseDuration() - user.getUseItemRemainingTicks()) / 20F);
            ItemProperties.register(MutantExtra.GLACIAL_BOW.get(), new ResourceLocation("pulling"), (stack, level, user, seed) -> user != null && user.isUsingItem() && user.getUseItem() == stack ? 1 : 0);
        });
    }

    private static <T extends Entity> void alongFlight(T e, PoseStack pose, float age, float partial) {
        pose.translate(0, e.getBbHeight() / 2, 0);
        pose.mulPose(Axis.YP.rotationDegrees(Mth.rotLerp(partial, e.yRotO, e.getYRot())));
        pose.mulPose(Axis.XP.rotationDegrees(-Mth.lerp(partial, e.xRotO, e.getXRot())));
        pose.scale(-1.2F, 1.2F, -1.2F);
    }

    private static void sprout(Spike spike, PoseStack pose, float age, float partial) {
        pose.mulPose(Axis.YP.rotationDegrees(spike.getYRot()));
        grow(pose, spike.age() < 0 ? 0 : 1.1F, (spike.age() + partial) * 2, Spike.LIFE * 2);
    }

    private static void stand(StormRod rod, PoseStack pose, float age, float partial) {
        pose.mulPose(Axis.YP.rotationDegrees(rod.getYRot()));
        grow(pose, rod.age() < 0 ? 0 : 1, rod.age() + partial, StormRod.LIFE);
    }

    private static <T extends Entity> void tumble(T e, PoseStack pose, float age, float partial) {
        pose.translate(0, e.getBbHeight() / 2, 0);
        pose.mulPose(Axis.YP.rotationDegrees(age * 13));
        pose.mulPose(Axis.XP.rotationDegrees(age * 17));
        pose.scale(1.3F, 1.3F, 1.3F);
    }

    /** Something that rises from the ground, sways and sinks back at the end of its life. */
    private static void grow(PoseStack pose, float size, float age, int life) {
        float grow = Mth.clamp(Math.min(age / 5, (life + 1 - age) / 6), 0.05F, 1);
        pose.scale(-size, -size * grow * (1 + Mth.sin(age * 0.6F) * 0.06F), size);
        pose.translate(0, -1.5F, 0);
    }

    private static class Mutant<T extends MutantMob> extends MobRenderer<T, MutantModel<T>> {
        private final String name;

        Mutant(EntityRendererProvider.Context context, String name, Function<ResourceLocation, RenderType> type, MutantModel.Gait<T> gait, AnimationDefinition[] attacks, AnimationDefinition death, float shadow) {
            super(context, new MutantModel<>(context.bakeLayer(layer(name)), type, gait, attacks, death), shadow);
            this.name = name;
            addLayer(new RenderLayer<>(this) {
                @Override
                public void render(PoseStack pose, MultiBufferSource buffers, int light, T mob, float swing, float amount, float partial, float age, float yaw, float pitch) {
                    if (mob.glows() && !mob.isInvisible()) getParentModel().renderToBuffer(pose, buffers.getBuffer(RenderType.eyes(texture(name + mob.skin() + "_glow"))), 0xF00000, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
                }
            });
        }

        @Override
        public void render(T mob, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
            // Jelly hides whatever is drawn after it, so a swallowed victim has to be drawn first to show through.
            Minecraft mc = Minecraft.getInstance();
            for (Entity rider : mob.getPassengers()) {
                if (rider == mc.getCameraEntity() && mc.options.getCameraType().isFirstPerson()) continue;
                Vec3 at = rider.getPosition(partial).subtract(mob.getPosition(partial));
                entityRenderDispatcher.render(rider, at.x, at.y, at.z, rider.getViewYRot(partial), partial, pose, buffers, light);
            }
            super.render(mob, yaw, partial, pose, buffers, light);
        }

        @Override
        public ResourceLocation getTextureLocation(T mob) { return texture(name + mob.skin()); }

        @Override
        protected void scale(T mob, PoseStack pose, float partial) { pose.scale(mob.bulk(), mob.bulk(), mob.bulk()); }

        @Override
        protected float getFlipDegrees(T mob) { return 0; } // deaths are animated instead of tipping over
    }

    /** Whatever the fox took hangs in its mouth. */
    private static class Thief extends Mutant<MutantFox> {
        Thief(EntityRendererProvider.Context context) {
            super(context, "fox", RenderType::entityCutoutNoCull, MutantModel::fox, Anims.FOX, Anims.FOX_DEATH, 0.9F);
            addLayer(new RenderLayer<>(this) {
                @Override
                public void render(PoseStack pose, MultiBufferSource buffers, int light, MutantFox mob, float swing, float amount, float partial, float age, float yaw, float pitch) {
                    if (mob.getMainHandItem().isEmpty()) return;
                    pose.pushPose();
                    for (String bone : new String[]{"body_root", "trunk", "belly", "chest", "neck", "head", "jaw"}) getParentModel().part(bone).translateAndRotate(pose);
                    pose.translate(0, 0, -0.45F);
                    pose.mulPose(Axis.XP.rotationDegrees(90));
                    pose.scale(1.5F, 1.5F, 1.5F);
                    context.getItemInHandRenderer().renderItem(mob, mob.getMainHandItem(), ItemDisplayContext.GROUND, false, pose, buffers, light);
                    pose.popPose();
                }
            });
        }
    }

    /** Shows how much of the golem is left, like the vanilla one. */
    private static class Cracked extends Mutant<MutantGolem> {
        private static final ResourceLocation[] CRACKS = {texture("golem_cracks_1"), texture("golem_cracks_2"), texture("golem_cracks_3")};

        Cracked(EntityRendererProvider.Context context) {
            super(context, "golem", RenderType::entityCutoutNoCull, MutantModel::golem, Anims.GOLEM, Anims.GOLEM_DEATH, 1.5F);
            addLayer(new RenderLayer<>(this) {
                @Override
                public void render(PoseStack pose, MultiBufferSource buffers, int light, MutantGolem mob, float swing, float amount, float partial, float age, float yaw, float pitch) {
                    if (mob.cracks() > 0 && !mob.isInvisible()) renderColoredCutoutModel(getParentModel(), CRACKS[mob.cracks() - 1], pose, buffers, light, mob, 1, 1, 1);
                }
            });
        }
    }

    /** The evoker's fangs, in two sizes. */
    private static class Bite extends EntityRenderer<Fangs> {
        private static final ResourceLocation FANGS = new ResourceLocation("textures/entity/illager/evoker_fangs.png");
        private final EvokerFangsModel<Fangs> model;

        Bite(EntityRendererProvider.Context context) {
            super(context);
            model = new EvokerFangsModel<>(context.bakeLayer(ModelLayers.EVOKER_FANGS));
        }

        @Override
        public void render(Fangs e, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
            float t = Math.min(1, (e.age() + partial) / 20F), size = (e.isMaw() ? 3 : 1) * Math.min(1, (1 - t) * 10);
            if (e.age() < 0 || size <= 0) return;
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(90 - e.getYRot()));
            pose.scale(-2 * size, -2 * size, 2 * size);
            pose.translate(0, -0.626F, 0);
            pose.scale(0.5F, 0.5F, 0.5F);
            model.setupAnim(e, t, 0, 0, e.getYRot(), 0);
            model.renderToBuffer(pose, buffers.getBuffer(model.renderType(FANGS)), light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
            pose.popPose();
            super.render(e, yaw, partial, pose, buffers, light);
        }

        @Override
        public ResourceLocation getTextureLocation(Fangs e) { return FANGS; }
    }

    /** The mutant guardian and its beam: a thin aiming thread while it charges, then the real thing. */
    private static class Beamer<T extends MutantGuardian> extends Mutant<T> {
        private static final RenderType BEAM = RenderType.entityCutoutNoCull(new ResourceLocation("textures/entity/guardian_beam.png"));

        Beamer(EntityRendererProvider.Context context, String name, MutantModel.Gait<T> gait, AnimationDefinition[] attacks, AnimationDefinition death, float shadow) { super(context, name, RenderType::entityCutoutNoCull, gait, attacks, death, shadow); }

        @Override
        public boolean shouldRender(T mob, Frustum frustum, double x, double y, double z) { return mob.attack() == MutantGuardian.BEAM || super.shouldRender(mob, frustum, x, y, z); }

        @Override
        public void render(T mob, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
            super.render(mob, yaw, partial, pose, buffers, light);
            float t = mob.attackAnims[MutantGuardian.BEAM].getAccumulatedTime() / 50F;
            if (mob.attack() != MutantGuardian.BEAM || !mob.isAlive() || t < 4 || t > MutantGuardian.BEAM_END + 1) return;
            for (float turn : mob.beams()) ray(mob, t, mob.getEyePosition(partial), mob.getViewVector(partial).yRot(turn), pose, buffers);
        }

        private void ray(T mob, float t, Vec3 from, Vec3 dir, PoseStack pose, MultiBufferSource buffers) {
            boolean burning = t >= MutantGuardian.BEAM_START;
            float charge = Math.min(1, t / MutantGuardian.BEAM_START), width = burning ? 0.42F + Mth.sin(t * 1.7F) * 0.05F : 0.05F + charge * 0.06F;
            float start = mob.getBbWidth() * 0.65F, length = (float) MutantGuardian.beamEnd(mob, from, dir, MutantGuardian.BEAM_RANGE).distanceTo(from);
            int red = burning ? 255 : 90 + (int) (charge * 150), green = burning ? 245 : 50 + (int) (charge * 130), blue = burning ? 215 : 170 - (int) (charge * 60);
            pose.pushPose();
            pose.translate(0, mob.getEyeHeight(), 0);
            pose.mulPose(Axis.YP.rotationDegrees(90 - (float) Mth.atan2(dir.z, dir.x) * Mth.RAD_TO_DEG));
            pose.mulPose(Axis.XP.rotationDegrees((float) Math.acos(dir.y) * Mth.RAD_TO_DEG));
            pose.mulPose(Axis.YP.rotationDegrees(t * 9));
            VertexConsumer out = buffers.getBuffer(BEAM);
            float v0 = -t * 0.12F % 1, v1 = v0 + (length - start) * 1.2F;
            for (int i = 0; i < 4; i++) {
                float x = Mth.cos(i * Mth.PI / 4) * width, z = Mth.sin(i * Mth.PI / 4) * width;
                corner(out, pose, -x, start, -z, 0, v0, red, green, blue);
                corner(out, pose, -x, length, -z, 0, v1, red, green, blue);
                corner(out, pose, x, length, z, 0.4999F, v1, red, green, blue);
                corner(out, pose, x, start, z, 0.4999F, v0, red, green, blue);
            }
            if (burning) {
                VertexConsumer glow = buffers.getBuffer(RenderType.lightning());
                shaft(glow, pose, start, length, width * 0.35F, 255, 225, 190, 200);
                shaft(glow, pose, start, length, width * 0.8F, 255, 90, 60, 90);
            }
            pose.popPose();
        }

        /** A square tube, visible from inside and outside. */
        private static void shaft(VertexConsumer out, PoseStack pose, float start, float length, float r, int red, int green, int blue, int alpha) {
            Matrix4f matrix = pose.last().pose();
            for (int i = 0; i < 8; i++) {
                float a = i / 2 * Mth.HALF_PI, b = a + Mth.HALF_PI, from = i % 2 == 0 ? a : b, to = i % 2 == 0 ? b : a;
                out.vertex(matrix, Mth.cos(from) * r, start, Mth.sin(from) * r).color(red, green, blue, alpha).endVertex();
                out.vertex(matrix, Mth.cos(from) * r, length, Mth.sin(from) * r).color(red, green, blue, alpha).endVertex();
                out.vertex(matrix, Mth.cos(to) * r, length, Mth.sin(to) * r).color(red, green, blue, alpha).endVertex();
                out.vertex(matrix, Mth.cos(to) * r, start, Mth.sin(to) * r).color(red, green, blue, alpha).endVertex();
            }
        }

        private static void corner(VertexConsumer out, PoseStack pose, float x, float y, float z, float u, float v, int red, int green, int blue) {
            out.vertex(pose.last().pose(), x, y, z).color(red, green, blue, 255).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(0xF000F0).normal(pose.last().normal(), 0, 1, 0).endVertex();
        }
    }

    private interface Placer<T> { void place(T e, PoseStack pose, float age, float partial); }

    /** Fixed little models for projectiles. */
    private static class Simple<T extends Entity> extends EntityRenderer<T> {
        private final ModelPart model;
        private final RenderType type;
        private final ResourceLocation texture;
        private final boolean glowing;
        private final Placer<T> placer;

        Simple(EntityRendererProvider.Context context, String name, Function<ResourceLocation, RenderType> type, boolean glowing, Placer<T> placer) {
            super(context);
            model = context.bakeLayer(layer(name));
            texture = texture(name);
            this.type = type.apply(texture);
            this.glowing = glowing;
            this.placer = placer;
        }

        @Override
        public void render(T e, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
            pose.pushPose();
            placer.place(e, pose, e.tickCount + partial, partial);
            model.render(pose, buffers.getBuffer(type), glowing ? 0xF000F0 : light, OverlayTexture.NO_OVERLAY);
            pose.popPose();
            super.render(e, yaw, partial, pose, buffers, light);
        }

        @Override
        public ResourceLocation getTextureLocation(T e) { return texture; }
    }

    /** Cobweb ball; the reeling kind trails a strand back to whoever shot it. */
    private static class Web extends ThrownItemRenderer<WebShot> {
        Web(EntityRendererProvider.Context context) { super(context, 1.2F, false); }

        @Override
        public boolean shouldRender(WebShot web, Frustum frustum, double x, double y, double z) { return web.reels() || super.shouldRender(web, frustum, x, y, z); }

        @Override
        public void render(WebShot web, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
            super.render(web, yaw, partial, pose, buffers, light);
            Entity owner = web.getOwner();
            if (!web.reels() || owner == null) return;
            strand(web, owner, partial, pose, buffers, light, 0.03, 0.95F);
        }
    }

    /** A line from something in the air back to whoever holds the other end. */
    private static void strand(Entity e, Entity owner, float partial, PoseStack pose, MultiBufferSource buffers, int light, double width, float bright) {
        Vec3 d = owner.getPosition(partial).add(0, owner.getBbHeight() * 0.7, 0).subtract(e.getPosition(partial)), side = new Vec3(-d.z, 0, d.x).normalize().scale(width);
        VertexConsumer out = buffers.getBuffer(RenderType.leash());
        Matrix4f matrix = pose.last().pose();
        for (int i = 0; i <= 16; i++) {
            float t = i / 16F, sag = Mth.sin(t * Mth.PI) * -0.25F, shade = i % 2 == 0 ? bright : bright * 0.84F;
            out.vertex(matrix, (float) (d.x * t - side.x), (float) (d.y * t) + sag + 0.25F, (float) (d.z * t - side.z)).color(shade, shade, shade, 1).uv2(light).endVertex();
            out.vertex(matrix, (float) (d.x * t + side.x), (float) (d.y * t) + sag + 0.25F + (float) width * 2, (float) (d.z * t + side.z)).color(shade, shade, shade, 1).uv2(light).endVertex();
        }
    }

    /** The ball of a flail on a very long chain. */
    private static class Flail extends Simple<ThrownCleaver> {
        Flail(EntityRendererProvider.Context context) { super(context, "flail_ball", RenderType::entityCutoutNoCull, false, ClientSetup::tumble); }

        @Override
        public boolean shouldRender(ThrownCleaver ball, Frustum frustum, double x, double y, double z) { return true; }

        @Override
        public void render(ThrownCleaver ball, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
            super.render(ball, yaw, partial, pose, buffers, light);
            if (ball.getOwner() != null) strand(ball, ball.getOwner(), partial, pose, buffers, light, 0.07, 0.34F);
        }
    }

    /** Ordinary cows at full gallop. */
    private static class Herd extends EntityRenderer<Stampede> {
        private static final ResourceLocation COW = new ResourceLocation("textures/entity/cow/cow.png");
        private final CowModel<Cow> model;

        Herd(EntityRendererProvider.Context context) {
            super(context);
            model = new CowModel<>(context.bakeLayer(ModelLayers.COW));
            model.young = false;
            shadowRadius = 0.7F;
        }

        @Override
        public void render(Stampede e, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
            float age = e.tickCount + partial + e.getId() * 3;
            pose.pushPose();
            pose.translate(0, Math.abs(Mth.sin(age * 0.6F)) * 0.1F, 0);
            pose.mulPose(Axis.YP.rotationDegrees(180 - e.getYRot()));
            pose.mulPose(Axis.XP.rotationDegrees(Mth.sin(age * 0.6F) * 7));
            pose.scale(-1, -1, 1);
            pose.translate(0, -1.501F, 0);
            model.setupAnim(null, age * 0.9F, 0.6F, age, 0, 12);
            model.renderToBuffer(pose, buffers.getBuffer(model.renderType(COW)), light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
            pose.popPose();
            super.render(e, yaw, partial, pose, buffers, light);
        }

        @Override
        public ResourceLocation getTextureLocation(Stampede e) { return COW; }
    }

    private static class Cleaver extends EntityRenderer<ThrownCleaver> {
        private final ItemRenderer items;
        private final ItemStack stack = new ItemStack(MutantExtra.GILDED_CLEAVER.get());

        Cleaver(EntityRendererProvider.Context context) {
            super(context);
            items = context.getItemRenderer();
        }

        @Override
        public void render(ThrownCleaver e, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
            pose.pushPose();
            pose.translate(0, 0.3, 0);
            pose.mulPose(Axis.XP.rotationDegrees(90));
            pose.mulPose(Axis.ZP.rotationDegrees((e.tickCount + partial) * 42));
            pose.scale(2.4F, 2.4F, 2.4F);
            items.renderStatic(stack, ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY, pose, buffers, e.level(), e.getId());
            pose.popPose();
            super.render(e, yaw, partial, pose, buffers, light);
        }

        @Override
        public ResourceLocation getTextureLocation(ThrownCleaver e) { return InventoryMenu.BLOCK_ATLAS; }
    }
}
