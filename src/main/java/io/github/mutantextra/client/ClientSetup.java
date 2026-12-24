package io.github.mutantextra.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.github.mutantextra.MutantExtra;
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
import org.joml.Matrix4f;

import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

@Mod.EventBusSubscriber(modid = MutantExtra.ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
final class ClientSetup {
    private ClientSetup() {}

    private static final Map<String, Supplier<LayerDefinition>> LAYERS = Map.of("spider", Geometry::spider, "drowned", Geometry::drowned, "slime", Geometry::slime, "witch", Geometry::witch,
            "piglin", Geometry::piglin, "wave", Geometry::wave, "hex_bolt", Geometry::hex_bolt);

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
        event.registerEntityRenderer(MutantExtra.TIDAL_WAVE.get(), c -> new Simple<>(c, "wave", RenderType::entityTranslucent, false));
        event.registerEntityRenderer(MutantExtra.HEX_BOLT.get(), c -> new Simple<>(c, "hex_bolt", RenderType::entityCutoutNoCull, true));
        event.registerEntityRenderer(MutantExtra.THROWN_CLEAVER.get(), Cleaver::new);
    }

    private static class Mutant<T extends MutantMob> extends MobRenderer<T, MutantModel<T>> {
        private final ResourceLocation texture;

        Mutant(EntityRendererProvider.Context context, String name, Function<ResourceLocation, RenderType> type, MutantModel.Gait<T> gait, AnimationDefinition[] attacks, AnimationDefinition death, float shadow) {
            super(context, new MutantModel<>(context.bakeLayer(layer(name)), type, gait, attacks, death), shadow);
            texture = texture(name);
            RenderType glow = RenderType.eyes(texture(name + "_glow"));
            addLayer(new EyesLayer<>(this) {
                @Override
                public RenderType renderType() { return glow; }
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
        public ResourceLocation getTextureLocation(T mob) { return texture; }

        @Override
        protected float getFlipDegrees(T mob) { return 0; } // deaths are animated instead of tipping over
    }

    /** Fixed little models for projectiles. */
    private static class Simple<T extends Entity> extends EntityRenderer<T> {
        private final ModelPart model;
        private final RenderType type;
        private final ResourceLocation texture;
        private final boolean glowing;

        Simple(EntityRendererProvider.Context context, String name, Function<ResourceLocation, RenderType> type, boolean glowing) {
            super(context);
            model = context.bakeLayer(layer(name));
            texture = texture(name);
            this.type = type.apply(texture);
            this.glowing = glowing;
        }

        @Override
        public void render(T e, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
            pose.pushPose();
            float age = e.tickCount + partial;
            if (glowing) {
                pose.translate(0, e.getBbHeight() / 2, 0);
                pose.mulPose(Axis.YP.rotationDegrees(Mth.rotLerp(partial, e.yRotO, e.getYRot())));
                pose.mulPose(Axis.ZP.rotationDegrees(age * 14));
                pose.scale(-1.3F, -1.3F, -1.3F);
            } else {
                float grow = Mth.clamp(Math.min(age / 5, (TidalWave.LIFE + 1 - age) / 6), 0.05F, 1);
                pose.mulPose(Axis.YP.rotationDegrees(180 - e.getYRot()));
                pose.scale(-1.15F, -1.15F * grow * (1 + Mth.sin(age * 0.6F) * 0.06F), 1.15F);
                pose.translate(0, -1.5F, 0);
            }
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
            Vec3 d = owner.getPosition(partial).add(0, owner.getBbHeight() * 0.7, 0).subtract(web.getPosition(partial));
            Vec3 side = new Vec3(-d.z, 0, d.x).normalize().scale(0.03);
            VertexConsumer out = buffers.getBuffer(RenderType.leash());
            Matrix4f matrix = pose.last().pose();
            for (int i = 0; i <= 16; i++) {
                float t = i / 16F, sag = Mth.sin(t * Mth.PI) * -0.25F, shade = i % 2 == 0 ? 0.95F : 0.8F;
                out.vertex(matrix, (float) (d.x * t - side.x), (float) (d.y * t) + sag + 0.25F, (float) (d.z * t - side.z)).color(shade, shade, shade, 1).uv2(light).endVertex();
                out.vertex(matrix, (float) (d.x * t + side.x), (float) (d.y * t) + sag + 0.31F, (float) (d.z * t + side.z)).color(shade, shade, shade, 1).uv2(light).endVertex();
            }
        }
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
