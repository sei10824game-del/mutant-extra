package io.github.mutantextra.client;

import io.github.mutantextra.entity.MutantJockey;
import io.github.mutantextra.entity.MutantWither;
import io.github.mutantextra.entity.MutantElderGuardian;
import io.github.mutantextra.entity.MutantIllusioner;
import io.github.mutantextra.entity.MutantVex;
import io.github.mutantextra.entity.MutantAllay;
import io.github.mutantextra.entity.MutantMooshroom;
import io.github.mutantextra.entity.MutantBat;
import io.github.mutantextra.entity.MutantParrot;
import io.github.mutantextra.entity.MutantCat;
import io.github.mutantextra.entity.MutantCamel;
import io.github.mutantextra.entity.MutantZombieHorse;
import io.github.mutantextra.entity.MutantDonkey;
import io.github.mutantextra.entity.MutantFrog;
import io.github.mutantextra.entity.MutantCod;
import io.github.mutantextra.entity.MutantPufferfish;
import io.github.mutantextra.entity.MutantSwimmer;
import io.github.mutantextra.entity.MutantFox;
import io.github.mutantextra.entity.MutantGoat;
import io.github.mutantextra.entity.MutantPolarBear;
import io.github.mutantextra.entity.MutantStrider;
import io.github.mutantextra.entity.MutantPiglinBrute;
import io.github.mutantextra.entity.MutantPillager;
import io.github.mutantextra.entity.MutantVindicator;
import io.github.mutantextra.entity.MutantEvoker;
import io.github.mutantextra.entity.MutantGolem;
import io.github.mutantextra.entity.MutantGhast;
import io.github.mutantextra.entity.MutantGuardian;
import io.github.mutantextra.entity.MutantMob;
import io.github.mutantextra.entity.MutantStray;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/** One model class for all mutants: procedural idle and walk from {@link Gait}, then the keyframed attack or death on top. */
class MutantModel<T extends MutantMob> extends HierarchicalModel<T> {
    interface Gait<T extends MutantMob> { void pose(MutantModel<T> model, T mob, float swing, float amount, float age); }

    private final ModelPart root;
    private final Map<String, ModelPart> parts = new HashMap<>();
    private final Gait<T> gait;
    private final AnimationDefinition[] attacks;
    private final AnimationDefinition death;

    MutantModel(ModelPart root, Function<ResourceLocation, RenderType> type, Gait<T> gait, AnimationDefinition[] attacks, AnimationDefinition death) {
        super(type);
        this.root = root;
        this.gait = gait;
        this.attacks = attacks;
        this.death = death;
    }

    @Override
    public ModelPart root() { return root; }

    ModelPart part(String name) { return parts.computeIfAbsent(name, n -> getAnyDescendantWithName(n).orElseThrow()); }

    @Override
    public void setupAnim(T mob, float swing, float amount, float age, float yaw, float pitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        gait.pose(this, mob, swing, Math.min(amount, 1), age);
        if (mob.isDeadOrDying()) {
            animate(mob.deathAnim, death, age);
            return;
        }
        getAnyDescendantWithName("head").ifPresent(head -> {
            head.yRot += Mth.clamp(yaw, -50, 50) * Mth.DEG_TO_RAD;
            head.xRot += Mth.clamp(pitch, -35, 35) * Mth.DEG_TO_RAD;
        });
        for (int i = 0; i < attacks.length; i++) animate(mob.attackAnims[i], attacks[i], age);
    }

    // ---- gaits ----

    static void spider(MutantModel<?> m, MutantMob mob, float swing, float amount, float age) {
        float breath = Mth.sin(age * 0.09F);
        m.part("body").y += breath * 0.5F;
        m.part("abdomen").xRot += breath * 0.035F;
        crawl(m, 4, swing, amount);
        for (int s = -1; s <= 1; s += 2) m.part(s < 0 ? "fang_r" : "fang_l").xRot += Mth.sin(age * 0.25F + s) * 0.07F;
        for (int i = 0; i < 5; i++) pulse(m.part("sac" + i), 1 + Mth.sin(age * 0.15F + i * 1.7F) * 0.07F);
    }

    /** Any number of leg pairs, stepping one after another. */
    private static void crawl(MutantModel<?> m, int pairs, float swing, float amount) {
        for (int i = 0; i < pairs; i++) {
            for (int s = -1; s <= 1; s += 2) {
                String side = s < 0 ? "_r" : "_l";
                float phase = swing * 1.1F + i * Mth.HALF_PI + (s > 0 ? Mth.PI : 0);
                ModelPart leg = m.part("leg" + i + side);
                leg.yRot += Mth.cos(phase) * 0.42F * amount * s;
                leg.zRot -= Math.max(0, Mth.sin(phase)) * 0.5F * amount * s;
                m.part("shin" + i + side).zRot += Math.max(0, Mth.sin(phase)) * 0.35F * amount * s;
            }
        }
    }

    private static void biped(MutantModel<?> m, float swing, float amount, float age, float pace) {
        float step = Mth.cos(swing * pace), breath = Mth.sin(age * 0.07F);
        m.part("leg_r").xRot += step * 0.7F * amount;
        m.part("leg_l").xRot -= step * 0.7F * amount;
        m.part("shin_r").xRot += Math.max(0, Mth.sin(swing * pace)) * 0.7F * amount;
        m.part("shin_l").xRot += Math.max(0, -Mth.sin(swing * pace)) * 0.7F * amount;
        m.part("belly").zRot += step * 0.07F * amount;
        m.part("belly").yRot += step * 0.12F * amount;
        m.part("belly").xRot += breath * 0.02F + 0.08F * amount;
        m.part("chest").xRot += breath * 0.025F;
        m.part("arm_r").xRot -= step * 0.35F * amount;
        m.part("arm_l").xRot += step * 0.45F * amount;
        m.part("arm_r").zRot += breath * 0.03F;
        m.part("arm_l").zRot -= breath * 0.03F;
        m.part("body_root").y -= Math.abs(Mth.sin(swing * pace)) * 1.4F * amount;
        m.part("jaw").xRot += Math.max(0, breath) * 0.1F;
    }

    static void drowned(MutantModel<?> m, MutantMob mob, float swing, float amount, float age) {
        biped(m, swing, amount, age, 0.55F);
        m.part("weed0").xRot += Mth.sin(age * 0.1F) * 0.12F;
        if (mob.isInWater() && !mob.onGround()) { // swimming: lean into it and kick
            m.part("body_root").xRot += 0.5F * amount;
            m.part("leg_r").xRot += 0.5F + Mth.sin(age * 0.35F) * 0.35F;
            m.part("leg_l").xRot += 0.5F - Mth.sin(age * 0.35F) * 0.35F;
        }
    }

    static void piglin(MutantModel<?> m, io.github.mutantextra.entity.MutantPiglin mob, float swing, float amount, float age) {
        biped(m, swing, amount, age, 0.6F);
        m.part("cleaver").visible = !mob.isUnarmed();
        m.part("ear_r").zRot += Mth.sin(age * 0.08F) * 0.06F + 0.15F * amount;
        m.part("ear_l").zRot -= Mth.sin(age * 0.08F) * 0.06F + 0.15F * amount;
        m.part("flap_f").xRot -= Math.abs(Mth.cos(swing * 0.6F)) * 0.6F * amount;
        m.part("flap_b").xRot += Math.abs(Mth.cos(swing * 0.6F)) * 0.6F * amount;
    }

    static void witch(MutantModel<?> m, MutantMob mob, float swing, float amount, float age) {
        float breath = Mth.sin(age * 0.08F), step = Mth.cos(swing * 0.7F);
        m.part("torso").xRot += breath * 0.03F + 0.1F * amount;
        m.part("torso").zRot += step * 0.06F * amount;
        m.part("skirt").zRot -= step * 0.05F * amount;
        m.part("hem").xRot += Mth.sin(swing * 0.7F) * 0.12F * amount;
        m.part("body_root").y -= Math.abs(step) * amount;
        String[] arms = {"arm_r", "low_l", "arm_l", "low_r"};
        for (int i = 0; i < 4; i++) {
            m.part(arms[i]).xRot += Mth.sin(age * 0.11F + i * 1.6F) * 0.09F + step * (i < 2 ? 0.15F : -0.15F) * amount;
            m.part(arms[i]).zRot += Mth.cos(age * 0.07F + i * 1.6F) * 0.05F;
        }
        m.part("hat3").zRot += Mth.sin(age * 0.09F) * 0.08F;
        m.part("hat4").zRot += Mth.sin(age * 0.09F - 0.6F) * 0.15F;
        m.part("drip").yScale = 1 + Mth.sin(age * 0.12F) * 0.25F;
        for (int i = 0; i < 3; i++) {
            float rise = (age * 0.03F + i * 0.37F) % 1;
            m.part("bubble" + i).y -= rise * 4;
            pulse(m.part("bubble" + i), Mth.sin(rise * Mth.PI) * 1.1F);
        }
    }

    static void slime(MutantModel<?> m, io.github.mutantextra.entity.MutantSlime mob, float swing, float amount, float age) {
        float squish = Mth.lerp(Mth.frac(age), mob.squishO, mob.squish), stretch = 1 + squish * 0.45F + Mth.sin(age * 0.12F) * 0.025F;
        ModelPart body = m.part("body");
        body.yScale = stretch;
        body.xScale = body.zScale = 1 / Mth.sqrt(stretch);
        m.part("core").y += Mth.sin(age * 0.1F) * 0.8F;
        m.part("core").yRot += Mth.sin(age * 0.05F) * 0.08F;
        String[] junk = {"skull", "femur", "sword"};
        for (int i = 0; i < 3; i++) { // half-digested leftovers drift around
            m.part(junk[i]).y += Mth.sin(age * 0.06F + i * 2) * 1.2F;
            m.part(junk[i]).yRot += age * 0.01F;
        }
        m.part("arm_r").zRot += 0.1F + Mth.sin(age * 0.1F) * 0.08F - squish * 0.5F;
        m.part("arm_l").zRot -= 0.1F + Mth.sin(age * 0.1F + 1) * 0.08F - squish * 0.5F;
    }

    static void ghast(MutantModel<?> m, MutantGhast mob, float swing, float amount, float age) {
        m.part("body").y += Mth.sin(age * 0.06F) * 2;
        m.part("body").xRot += amount * 0.12F;
        boolean calm = mob.attack() == MutantMob.NONE && !mob.isDeadOrDying();
        m.part("lid_r").visible = m.part("lid_l").visible = calm;
        if (calm) m.part("jaw").xRot += Math.max(0, Mth.sin(age * 0.05F)) * 0.06F;
        String[] joints = {"", "b", "c"};
        for (int i = 0; i < 7; i++) {
            for (int j = 0; j < 3; j++) {
                ModelPart joint = m.part("tent" + i + joints[j]);
                joint.xRot += Mth.sin(age * 0.1F + i * 1.3F - j * 0.8F) * 0.07F * (j + 1) + amount * 0.25F;
                joint.zRot += Mth.cos(age * 0.08F + i * 2.1F - j * 0.8F) * 0.05F * (j + 1);
            }
        }
        float clasp = mob.isVehicle() ? 0.5F : 0;
        for (int s = -1; s <= 1; s += 2) {
            String side = s < 0 ? "_r" : "_l";
            m.part("arm" + side).zRot += (Mth.sin(age * 0.07F + s) * 0.06F + clasp) * s;
            m.part("arm" + side).xRot += amount * 0.3F - clasp * 0.3F;
            m.part("arm2" + side).xRot += Mth.sin(age * 0.09F + s) * 0.1F - clasp * 0.6F;
            m.part("arm3" + side).xRot += Mth.sin(age * 0.09F + s - 0.8F) * 0.14F + clasp;
        }
    }

    static void guardian(MutantModel<?> m, MutantGuardian mob, float swing, float amount, float age) {
        float beat = age * 0.12F + swing * 0.5F, sweep = 0.08F + 0.22F * amount;
        for (int i = 0; i < 3; i++) m.part("tail" + i).yRot += Mth.sin(beat - i * 0.7F) * sweep * (1 + i * 0.4F);
        m.part("head").yRot -= Mth.sin(beat) * 0.12F * amount;
        m.part("head").y += Mth.sin(age * 0.07F) * 0.8F;
        for (int s = -1; s <= 1; s += 2) {
            m.part(s < 0 ? "fin_r" : "fin_l").zRot += Mth.sin(age * 0.11F) * (0.14F + 0.2F * amount) * s;
            m.part(s < 0 ? "fin2_r" : "fin2_l").zRot += Mth.sin(age * 0.11F - 0.9F) * 0.2F * s;
        }
        m.part("jaw").xRot += Math.max(0, Mth.sin(age * 0.08F)) * 0.12F;
        float in = (1 - Mth.lerp(Mth.frac(age), mob.spinesO, mob.spines)) * 11, quiver = Mth.sin(age * 1.3F) * 0.25F * (1 - Math.min(1, amount * 2));
        for (int i = 0; i < 15; i++) { // slide every spine along its own axis
            ModelPart spine = m.part("spine" + i);
            float depth = in + quiver, side = Mth.cos(spine.xRot);
            spine.x -= Mth.sin(spine.zRot) * side * depth;
            spine.y += Mth.cos(spine.zRot) * side * depth;
            spine.z += Mth.sin(spine.xRot) * depth;
        }
        float blink = mob.attack() == MutantMob.NONE && !mob.isDeadOrDying() ? Math.max(0, 1 - Math.abs(age % 90 - 4) / 3) : 0;
        m.part("lid_u").y += blink * 8;
        m.part("lid_d").y -= blink * 6;
        if (!mob.isInWater() && !mob.isDeadOrDying()) m.part("head").zRot += Mth.sin(age * 0.4F) * 0.12F; // gasping on the beach
    }

    static void stray(MutantModel<?> m, MutantMob mob, float swing, float amount, float age) {
        biped(m, swing, amount, age, 0.6F);
        m.part("nock").visible = mob.attack() == MutantStray.VOLLEY || mob.attack() == MutantStray.RAIN;
        m.part("cape").xRot += 0.05F + Mth.sin(age * 0.08F) * 0.05F + amount * 0.55F;
        m.part("cape2").xRot += Mth.sin(age * 0.08F - 0.8F) * 0.07F + amount * 0.2F;
        m.part("flap_f").xRot -= Math.abs(Mth.cos(swing * 0.6F)) * 0.6F * amount;
        m.part("flap_b").xRot += Math.abs(Mth.cos(swing * 0.6F)) * 0.6F * amount;
        pulse(m.part("heart"), 1 + Mth.sin(age * 0.13F) * 0.1F);
    }

    static void silverfish(MutantModel<?> m, MutantMob mob, float swing, float amount, float age) {
        crawl(m, 4, swing, amount);
        m.part("body").y += Mth.sin(age * 0.1F) * 0.4F;
        m.part("body").yRot += Mth.sin(swing * 0.9F) * 0.07F * amount;
        for (int i = 1; i < 4; i++) m.part("seg" + i).yRot += Mth.sin(swing * 0.9F - i * 0.9F) * 0.2F * amount + Mth.sin(age * 0.07F - i * 0.8F) * 0.04F;
        for (int i = 0; i < 3; i++) m.part("cerci" + i).yRot += Mth.sin(age * 0.13F + i * 2) * 0.1F;
        for (int s = -1; s <= 1; s += 2) {
            String side = s < 0 ? "_r" : "_l";
            m.part("ant" + side).xRot += Mth.sin(age * 0.17F + s) * 0.12F;
            m.part("ant2" + side).xRot += Mth.sin(age * 0.17F + s - 0.8F) * 0.2F;
            m.part("jaw" + side).yRot += Mth.sin(age * 0.2F) * 0.08F * s;
        }
    }

    static void endermite(MutantModel<?> m, MutantMob mob, float swing, float amount, float age) {
        crawl(m, 3, swing, amount);
        float breath = Mth.sin(age * 0.1F);
        m.part("body").y += breath * 0.5F;
        m.part("thorax").xRot += breath * 0.03F + 0.08F * amount;
        for (int i = 1; i < 4; i++) {
            m.part("seg" + i).xRot += Mth.sin(age * 0.09F - i * 0.7F) * 0.05F;
            m.part("seg" + i).yRot += Mth.sin(age * 0.06F - i * 0.6F) * 0.06F;
        }
        m.part("orb").yRot += age * 0.06F;
        m.part("orb").zRot += age * 0.04F;
        pulse(m.part("orb"), 1 + Mth.sin(age * 0.2F) * 0.08F);
        for (int s = -1; s <= 1; s += 2) {
            String side = s < 0 ? "_r" : "_l";
            m.part("claw" + side).xRot += Mth.sin(age * 0.1F + s) * 0.06F + Mth.cos(swing * 0.8F) * 0.2F * amount * s;
            m.part("jaw" + side).zRot += Mth.sin(age * 0.3F) * 0.1F * s;
        }
    }

    /** The layers drift apart in the air and clap together on landing, like those of the vanilla cube. */
    static void magmaCube(MutantModel<?> m, io.github.mutantextra.entity.MutantMagmaCube mob, float swing, float amount, float age) {
        float squish = Mth.lerp(Mth.frac(age), mob.squishO, mob.squish);
        for (int i = 1; i < 5; i++) m.part("lay" + i).y -= Math.max(0, squish) * 4 + Math.max(0, Mth.sin(age * 0.1F - i * 0.5F)) * 0.7F;
        float flat = 1 + Math.min(0, squish) * 0.35F;
        m.root.yScale = flat;
        m.root.xScale = m.root.zScale = 1 / Mth.sqrt(flat);
        m.part("lava").y += Mth.sin(age * 0.15F) * 0.8F;
        m.part("arm_r").zRot += 0.06F + Mth.sin(age * 0.08F) * 0.05F + Math.max(0, squish) * 0.6F;
        m.part("arm_l").zRot -= 0.06F + Mth.sin(age * 0.08F + 1) * 0.05F + Math.max(0, squish) * 0.6F;
    }

    /** Diagonal pairs of legs, as in every four-legged walk. */
    private static void trot(MutantModel<?> m, float swing, float amount, float pace) {
        for (int i = 0; i < 4; i++) {
            String leg = i < 2 ? "fore" : "hind", side = i % 2 == 0 ? "_r" : "_l";
            float phase = swing * pace + (i == 0 || i == 3 ? 0 : Mth.PI);
            m.part(leg + side).xRot += Mth.cos(phase) * 0.75F * amount;
            m.part(leg + "shin" + side).xRot += Math.max(0, Mth.sin(phase)) * (i < 2 ? -0.6F : 0.6F) * amount;
        }
        m.part("trunk").y -= Math.abs(Mth.sin(swing * pace)) * 1.2F * amount;
    }

    static void wolf(MutantModel<?> m, io.github.mutantextra.entity.MutantWolf mob, float swing, float amount, float age) {
        trot(m, swing, amount, 0.62F);
        boolean angry = mob.isAggressive() || mob.attack() != MutantMob.NONE;
        float breath = Mth.sin(age * 0.1F), wag = Mth.sin(age * (mob.isTame() ? 0.45F : 0.08F)) * (mob.isTame() ? 0.4F : 0.12F);
        m.part("collar").visible = mob.isTame();
        m.part("chest").xRot += breath * 0.02F;
        m.part("neck").xRot += breath * 0.03F + 0.25F * amount;
        m.part("jaw").xRot += 0.08F + Math.max(0, Mth.sin(age * 0.25F)) * 0.08F;
        m.part("tail1").yRot += wag;
        m.part("tail2").yRot += wag * 0.8F;
        m.part("tail1").xRot += mob.isTame() ? 0.5F : angry ? 0.55F : -0.15F;
        for (int s = -1; s <= 1; s += 2) m.part(s < 0 ? "ear_r" : "ear_l").xRot -= angry ? 0.5F : Mth.sin(age * 0.06F + s) * 0.06F;
        if (mob.attack() == io.github.mutantextra.entity.MutantWolf.MAUL && mob.isVehicle()) m.part("neck").yRot += Mth.sin(age * 0.8F) * 0.38F;
        if (!mob.isSitting() || mob.isDeadOrDying()) return;
        m.part("trunk").xRot -= 0.42F;
        m.part("trunk").y += 4.5F;
        for (String side : new String[]{"_r", "_l"}) {
            m.part("fore" + side).xRot += 0.42F;
            m.part("hind" + side).xRot -= 0.95F;
            m.part("hindshin" + side).xRot += 1.5F;
            m.part("hindfoot" + side).xRot -= 0.15F;
        }
        m.part("neck").xRot += 0.35F;
    }

    static void chicken(MutantModel<?> m, MutantMob mob, float swing, float amount, float age) {
        float step = Mth.cos(swing * 0.6F), breath = Mth.sin(age * 0.09F);
        m.part("leg_r").xRot += step * 0.8F * amount;
        m.part("leg_l").xRot -= step * 0.8F * amount;
        m.part("shin_r").xRot += Math.max(0, Mth.sin(swing * 0.6F)) * 0.6F * amount;
        m.part("shin_l").xRot += Math.max(0, -Mth.sin(swing * 0.6F)) * 0.6F * amount;
        m.part("belly").zRot += step * 0.06F * amount;
        m.part("belly").xRot += breath * 0.02F;
        float bob = Mth.cos(swing * 1.2F) * amount; // the head stays put while the body walks under it
        m.part("neck").xRot += bob * 0.22F + breath * 0.03F;
        m.part("neck2").xRot -= bob * 0.25F;
        m.part("wattle").xRot += Mth.sin(age * 0.2F) * 0.12F - bob * 0.3F;
        for (int i = 0; i < 5; i++) m.part("fan" + i).xRot += Mth.sin(age * 0.08F + i * 0.5F) * 0.05F;
        boolean flying = !mob.onGround() && !mob.isDeadOrDying() && !mob.isInWater();
        float flap = flying ? 1.1F + Mth.sin(age * 1.1F) * 0.7F : 0.04F + breath * 0.03F;
        for (int s = -1; s <= 1; s += 2) {
            m.part(s < 0 ? "wing_r" : "wing_l").zRot -= flap * s;
            m.part(s < 0 ? "wing2_r" : "wing2_l").zRot -= flying ? Mth.sin(age * 1.1F - 0.7F) * 0.35F * s : 0;
        }
    }

    static void sheep(MutantModel<?> m, io.github.mutantextra.entity.MutantSheep mob, float swing, float amount, float age) {
        trot(m, swing, amount, 0.6F);
        for (String part : new String[]{"wool", "ruff", "puff", "forewool_r", "forewool_l", "hindwool_r", "hindwool_l", "tail_wool"}) m.part(part).visible = mob.isWoolly();
        float breath = Mth.sin(age * 0.07F);
        pulse(m.part("wool"), 1 + breath * 0.012F);
        m.part("neck").xRot += breath * 0.03F + 0.1F * amount;
        m.part("jaw").xRot += Math.max(0, Mth.sin(age * 0.18F)) * 0.12F;
        m.part("tail1").yRot += Mth.sin(age * 0.25F) * 0.15F;
        for (int s = -1; s <= 1; s += 2) m.part(s < 0 ? "ear_r" : "ear_l").zRot += Mth.sin(age * 0.11F + s) * 0.1F;
    }

    static void cow(MutantModel<?> m, MutantMob mob, float swing, float amount, float age) {
        trot(m, swing, amount, 0.55F);
        float breath = Mth.sin(age * 0.07F);
        m.part("chest").xRot += breath * 0.012F;
        m.part("neck").xRot += breath * 0.03F + 0.1F * amount;
        m.part("bell").xRot += Mth.sin(age * 0.09F) * 0.06F + Mth.cos(swing * 0.55F) * 0.5F * amount;
        m.part("tail1").yRot += Mth.sin(age * 0.09F) * 0.22F;
        m.part("tail2").yRot += Mth.sin(age * 0.09F - 0.8F) * 0.3F;
        if (!mob.isAggressive()) m.part("jaw").yRot += Mth.sin(age * 0.3F) * 0.12F * Math.max(0, Mth.sin(age * 0.02F)); // chews the cud
        for (int s = -1; s <= 1; s += 2) m.part(s < 0 ? "ear_r" : "ear_l").zRot += Math.max(0, Mth.sin(age * 0.13F + s * 2)) * 0.25F * s;
    }

    static void bee(MutantModel<?> m, io.github.mutantextra.entity.MutantBee mob, float swing, float amount, float age) {
        m.part("stinger").visible = mob.isArmed();
        boolean flying = mob.attack() != io.github.mutantextra.entity.MutantBee.GROGGY && !mob.isDeadOrDying();
        float breath = Mth.sin(age * 0.12F);
        if (flying) {
            m.part("trunk").y += Mth.sin(age * 0.15F) * 1.6F;
            m.part("trunk").xRot += 0.3F * amount;
        }
        for (int s = -1; s <= 1; s += 2) {
            String side = s < 0 ? "_r" : "_l";
            m.part("wing" + side).zRot += flying ? Mth.sin(age * 2.3F) * 0.6F * s : 0.55F * s;
            m.part("wing2" + side).zRot += flying ? Mth.sin(age * 2.3F - 0.9F) * 0.5F * s : 0.4F * s;
            m.part("antenna" + side).xRot += Mth.sin(age * 0.13F + s) * 0.12F;
            m.part("mandible" + side).yRot += Math.max(0, Mth.sin(age * 0.22F)) * 0.2F * s;
            for (int i = 0; i < 3; i++) m.part("leg" + i + side).xRot += flying ? Mth.sin(age * 0.12F + i) * 0.08F + 0.3F * amount : 0;
        }
        for (String part : new String[]{"abdomen", "abdomen2", "abdomen3"}) m.part(part).xRot += breath * 0.03F;
        pulse(m.part("hive"), 1 + breath * 0.015F);
    }

    static void rabbit(MutantModel<?> m, io.github.mutantextra.entity.MutantRabbit mob, float swing, float amount, float age) {
        float phase = swing * 0.55F, hop = Math.max(0, Mth.sin(phase)), push = Mth.cos(phase), breath = Mth.sin(age * (mob.isFrenzied() ? 0.35F : 0.11F));
        m.part("trunk").y -= hop * 7 * amount;
        m.part("trunk").xRot += 0.18F * amount - push * 0.12F * amount;
        for (int s = -1; s <= 1; s += 2) {
            String side = s < 0 ? "_r" : "_l";
            m.part("leg" + side).xRot += (hop > 0 ? push : 0) * 0.9F * amount;
            m.part("shin" + side).xRot -= hop * 0.6F * amount;
            m.part("foot" + side).xRot += hop * 0.7F * amount;
            m.part("arm" + side).xRot += -hop * 0.4F * amount + breath * 0.03F;
            m.part("ear" + side).xRot += hop * 0.35F * amount + (mob.isFrenzied() ? 0.5F : Mth.sin(age * 0.05F + s) * 0.06F - Math.max(0, Mth.sin(age * 0.09F + s * 1.7F) - 0.85F) * 1.6F);
        }
        m.part("belly").xRot += breath * 0.03F;
        m.part("teeth").y += Math.max(0, Mth.sin(age * 0.9F)) * Math.max(0, Mth.sin(age * 0.04F)) * 0.35F;
        m.part("tail1").yRot += Mth.sin(age * 0.5F) * Math.max(0, Mth.sin(age * 0.05F)) * 0.3F;
    }

    static void villager(MutantModel<?> m, MutantMob mob, float swing, float amount, float age) {
        biped(m, swing, amount, age, 0.62F);
        float step = Mth.cos(swing * 0.62F);
        m.part("bell").zRot += step * 0.5F * amount + Mth.sin(age * 0.05F) * 0.05F;
        m.part("quill").zRot += Mth.sin(age * 0.13F) * 0.08F + step * 0.1F * amount;
        m.part("nose").zRot += step * 0.12F * amount;
        m.part("nose").xRot += Math.max(0, Mth.sin(age * 0.8F)) * Math.max(0, Mth.sin(age * 0.03F) - 0.8F) * 0.6F;
        m.part("apron").xRot -= Math.abs(step) * 0.2F * amount;
    }

    static void golem(MutantModel<?> m, MutantGolem mob, float swing, float amount, float age) {
        biped(m, swing, amount, age, 0.42F);
        float step = Mth.cos(swing * 0.42F);
        m.part("body_root").zRot += step * 0.05F * amount;
        m.part("fist_r").visible = !mob.isFistless();
        m.part("vine_r").xRot += Mth.sin(age * 0.06F) * 0.06F + step * 0.2F * amount;
        m.part("vine_l").xRot += Mth.sin(age * 0.06F + 1) * 0.06F - step * 0.2F * amount;
        m.part("poppy").zRot += Mth.sin(age * 0.05F) * 0.1F + step * 0.15F * amount;
        pulse(m.part("core"), 1 + Mth.sin(age * 0.1F) * 0.05F);
    }

    static void evoker(MutantModel<?> m, MutantEvoker mob, float swing, float amount, float age) {
        float breath = Mth.sin(age * 0.07F), step = Mth.cos(swing * 0.6F);
        m.part("body_root").y += breath * 0.5F - Math.abs(step) * 0.6F * amount;
        m.part("torso").xRot += breath * 0.02F + 0.14F * amount;
        m.part("skirt").zRot += step * 0.04F * amount;
        m.part("robe_mid").xRot += Mth.sin(swing * 0.6F) * 0.08F * amount + 0.1F * amount;
        m.part("hem").xRot += Mth.sin(swing * 0.6F - 0.8F) * 0.12F * amount + 0.12F * amount;
        m.part("cape").xRot += 0.35F * amount + Mth.sin(age * 0.06F) * 0.03F;
        m.part("nose").zRot += step * 0.08F * amount;
        m.part("halo").zRot += age * 0.02F;
        for (int i = 0; i < 6; i++) m.part("tooth" + i).y += Mth.sin(age * 0.1F + i * Mth.PI / 3) * 0.8F;
        for (String side : new String[]{"_r", "_l"}) {
            float s = side.equals("_r") ? 0 : 1.7F;
            m.part("arm" + side).xRot += Mth.sin(age * 0.06F + s) * 0.06F + (s == 0 ? step : -step) * 0.15F * amount;
            for (int i = 0; i < 3; i++) m.part("finger" + i + side).xRot += Mth.sin(age * 0.17F + i * 0.9F + s) * 0.16F;
            pulse(m.part("spell" + side), 0.85F + Mth.sin(age * 0.3F + s) * 0.15F);
            m.part("spell" + side).yRot += age * 0.15F;
        }
        boolean rising = mob.attack() == MutantEvoker.REVIVE; // that is where it goes
        m.part("totem").visible = mob.isAlive() && (mob.hasTotem() || rising);
        if (rising) return;
        m.part("totem").y += Mth.sin(age * 0.09F) * 1.2F;
        m.part("totem").yRot += age * 0.05F;
    }

    static void vindicator(MutantModel<?> m, MutantVindicator mob, float swing, float amount, float age) {
        biped(m, swing, amount, age, mob.isDoorless() ? 0.5F : 0.62F);
        m.part("door").visible = !mob.isDoorless();
        m.part("door").zRot += Mth.cos(swing * 0.62F) * 0.07F * amount;
        if (mob.isDoorless()) m.part("belly").xRot += 0.12F * amount; // nothing in the way any more, it runs bent over
        for (int i = 0; i < 3; i++) m.part("spare" + i).zRot += Mth.sin(swing * 0.62F + i) * 0.05F * amount;
    }

    static void pillager(MutantModel<?> m, MutantMob mob, float swing, float amount, float age) {
        biped(m, swing, amount, age, 0.6F);
        float step = Mth.cos(swing * 0.6F);
        m.part("bolt").visible = mob.attack() != MutantPillager.RELOAD && mob.attack() != MutantPillager.JAMMED;
        m.part("bow").xRot -= step * 0.15F * amount;
        m.part("coat").xRot += 0.35F * amount + Mth.sin(age * 0.06F) * 0.03F;
        m.part("cloth").xRot += 0.4F * amount + Mth.sin(age * 0.08F) * 0.05F;
        m.part("cloth").zRot += Mth.sin(age * 0.05F) * 0.04F;
        m.part("quiver").zRot += step * 0.08F * amount;
    }

    static void ravager(MutantModel<?> m, MutantMob mob, float swing, float amount, float age) {
        trot(m, swing, amount, 0.42F);
        float breath = Mth.sin(age * 0.07F);
        m.part("chest").xRot += breath * 0.01F;
        m.part("neck").xRot += breath * 0.03F + Mth.sin(swing * 0.42F) * 0.06F * amount;
        m.part("jaw").xRot += Math.max(0, breath) * 0.08F;
        m.part("ring").xRot += Mth.cos(swing * 0.42F) * 0.4F * amount;
        m.part("tail1").yRot += Mth.sin(age * 0.09F) * 0.22F;
        m.part("tail2").yRot += Mth.sin(age * 0.09F - 0.8F) * 0.3F;
        for (int s = -1; s <= 1; s += 2) {
            m.part(s < 0 ? "flag_r" : "flag_l").xRot += 0.4F * amount + Mth.sin(age * 0.09F + s) * 0.08F;
            m.part(s < 0 ? "ear_r" : "ear_l").zRot += Math.max(0, Mth.sin(age * 0.13F + s * 2)) * 0.25F * s;
        }
    }

    static void zombifiedPiglin(MutantModel<?> m, MutantMob mob, float swing, float amount, float age) {
        biped(m, swing, amount, age, 0.55F);
        m.part("ear_l").zRot -= Mth.sin(age * 0.08F) * 0.06F + 0.15F * amount;
        m.part("flap_f").xRot -= Math.abs(Mth.cos(swing * 0.55F)) * 0.6F * amount;
        m.part("flap_b").xRot += Math.abs(Mth.cos(swing * 0.55F)) * 0.6F * amount;
        for (int i = 0; i < 4; i++) m.part("claw" + i).xRot += Mth.sin(age * 0.2F + i * 1.3F) * 0.15F; // never quite still
        m.part("belly").zRot += Mth.sin(swing * 0.275F) * 0.08F * amount; // one leg is lighter than the other
    }

    static void piglinBrute(MutantModel<?> m, MutantPiglinBrute mob, float swing, float amount, float age) {
        biped(m, swing, amount, age, 0.5F);
        for (String piece : new String[]{"breast", "helm", "pauldron_r", "pauldron_l"}) m.part(piece).visible = !mob.isBare();
        m.part("chain0").visible = !mob.isThrown();
        m.part("chain0").xRot += Mth.cos(swing * 0.5F - 0.6F) * 0.5F * amount + Mth.sin(age * 0.07F) * 0.05F;
        m.part("ear_r").zRot += Mth.sin(age * 0.08F) * 0.06F + 0.15F * amount;
        m.part("ear_l").zRot -= Mth.sin(age * 0.08F) * 0.06F + 0.15F * amount;
        m.part("flap_f").xRot -= Math.abs(Mth.cos(swing * 0.5F)) * 0.6F * amount;
        m.part("flap_b").xRot += Math.abs(Mth.cos(swing * 0.5F)) * 0.6F * amount;
    }

    static void zoglin(MutantModel<?> m, MutantMob mob, float swing, float amount, float age) {
        trot(m, swing, amount, 0.6F);
        float breath = Mth.sin(age * 0.11F);
        m.part("neck").xRot += breath * 0.04F + Mth.sin(swing * 0.6F) * 0.08F * amount;
        m.part("neck").zRot += Mth.sin(age * 0.045F) * 0.09F; // the neck does not hold it straight any more
        m.part("jaw").xRot += 0.1F + Math.max(0, breath) * 0.16F;
        m.part("rump").zRot += Mth.cos(swing * 0.6F) * 0.06F * amount;
        m.part("tail1").yRot += Mth.sin(age * 0.1F) * 0.25F;
        for (int s = -1; s <= 1; s += 2) m.part(s < 0 ? "ear_r" : "ear_l").zRot += Mth.sin(age * 0.12F + s) * 0.08F;
    }

    static void strider(MutantModel<?> m, MutantStrider mob, float swing, float amount, float age) {
        trot(m, swing, amount, 0.36F);
        float breath = Mth.sin(age * 0.06F), sway = Mth.sin(swing * 0.36F);
        m.part("trunk").zRot += sway * 0.07F * amount;
        m.part("chest").xRot += breath * 0.015F;
        m.part("jaw").xRot += Math.max(0, breath) * 0.1F;
        m.part("crest").xRot += Mth.sin(age * 0.08F) * 0.06F - 0.3F * amount;
        for (int i = 0; i < 3; i++) for (int s = -1; s <= 1; s += 2) m.part("hair" + i + (s < 0 ? "_r" : "_l")).zRot -= (Mth.sin(age * 0.09F + i) * 0.08F + (0.25F + sway * 0.2F) * amount) * s;
        if (!mob.isHot()) m.part("chest").zRot += Mth.sin(age * 2.1F) * 0.02F; // cold
    }

    static void polarBear(MutantModel<?> m, MutantPolarBear mob, float swing, float amount, float age) {
        trot(m, swing, amount, 0.5F);
        float breath = Mth.sin(age * 0.07F);
        for (String ice : new String[]{"ice_back", "ice_rump", "ice_brow", "ice_arm_r", "ice_arm_l", "beard0", "beard1", "beard2"}) m.part(ice).visible = mob.isIcy();
        m.part("chest").xRot += breath * 0.015F;
        m.part("neck").xRot += breath * 0.03F + Mth.sin(swing * 0.5F) * 0.05F * amount;
        m.part("neck").yRot += Mth.sin(age * 0.03F) * 0.08F;
        m.part("jaw").xRot += Math.max(0, breath) * 0.1F;
        m.part("rump").zRot += Mth.cos(swing * 0.5F) * 0.05F * amount;
    }

    static void goat(MutantModel<?> m, MutantGoat mob, float swing, float amount, float age) {
        trot(m, swing, amount, 0.65F);
        float breath = Mth.sin(age * 0.09F);
        m.part("horn_r").visible = mob.horns() > 1;
        m.part("stump_r").visible = mob.horns() < 2;
        m.part("horn_l").visible = mob.horns() > 0;
        m.part("stump_l").visible = mob.horns() == 0;
        m.part("neck").xRot += breath * 0.03F + Mth.sin(swing * 0.65F) * 0.08F * amount;
        m.part("jaw").yRot += Mth.sin(age * 0.25F) * 0.12F; // always chewing
        m.part("beard").xRot += Mth.sin(age * 0.09F) * 0.08F;
        m.part("ear_r").zRot += Mth.sin(age * 0.07F) * 0.1F;
        m.part("ear_l").zRot -= Mth.sin(age * 0.07F + 1) * 0.1F;
        m.part("tail1").yRot += Mth.sin(age * 0.4F) * 0.3F;
    }

    static void panda(MutantModel<?> m, MutantMob mob, float swing, float amount, float age) {
        biped(m, swing, amount, age, 0.6F);
        m.part("spin").zRot += Mth.cos(swing * 0.6F) * 0.08F * amount; // waddles
        m.part("ear_r").zRot += Mth.sin(age * 0.05F) * 0.05F;
        m.part("ear_l").zRot -= Mth.sin(age * 0.05F) * 0.05F;
        m.part("flap_f").xRot -= Math.abs(Mth.cos(swing * 0.6F)) * 0.4F * amount;
    }

    static void fox(MutantModel<?> m, MutantFox mob, float swing, float amount, float age) {
        trot(m, swing, amount, 0.8F);
        float breath = Mth.sin(age * 0.1F);
        m.part("neck").xRot += breath * 0.03F + 0.12F * amount;
        m.part("chest").xRot += breath * 0.015F;
        for (int i = 0; i < 9; i++) {
            float sway = Mth.sin(age * 0.08F + i * 0.7F);
            m.part("tail" + i).yRot += sway * 0.08F;
            m.part("tail" + i).xRot += Mth.cos(age * 0.06F + i) * 0.06F - 0.35F * amount;
            m.part("tailb" + i).xRot += sway * 0.12F;
            m.part("tailc" + i).yRot += Mth.sin(age * 0.08F + i * 0.7F - 0.8F) * 0.2F;
            m.part("flame" + i).visible = mob.getHealth() > mob.getMaxHealth() * i / 9; // one light goes out after the other
            pulse(m.part("flame" + i), 1.1F + Mth.sin(age * 0.5F + i * 2) * 0.25F);
        }
        m.part("ear_r").zRot += Math.max(0, Mth.sin(age * 0.05F) - 0.9F) * 3;
        m.part("ear_l").zRot -= Math.max(0, Mth.sin(age * 0.04F + 2) - 0.9F) * 3;
    }

    /** Noses up and down with the way it swims. */
    private static float dive(MutantMob mob) { return Mth.clamp((float) -mob.getDeltaMovement().y * 1.8F, -0.6F, 0.6F); }

    /** The arms of a squid open and close with every stroke. */
    private static void arms(MutantModel<?> m, float age, float amount, float reach) {
        float stroke = Mth.sin(age * (0.09F + 0.1F * amount));
        for (int i = 0; i < 8; i++) {
            float wave = Mth.sin(age * 0.09F + i * 0.8F);
            m.part("armt" + i).xRot -= (0.12F + stroke * 0.18F) * reach;
            m.part("armt" + i).zRot += wave * 0.07F;
            m.part("armb" + i).xRot += stroke * 0.2F * reach + wave * 0.08F;
            m.part("armc" + i).xRot += Mth.sin(age * 0.09F + i * 0.8F - 0.8F) * 0.22F;
        }
        m.part("trunk").y += stroke * 1.5F;
        m.part("mantle").xScale *= 1 - stroke * 0.03F;
        m.part("mantle").zScale *= 1 - stroke * 0.03F;
        for (int s = -1; s <= 1; s += 2) m.part(s < 0 ? "fin_r" : "fin_l").zRot += Mth.sin(age * 0.18F) * 0.2F * s;
    }

    static void squid(MutantModel<?> m, MutantMob mob, float swing, float amount, float age) {
        arms(m, age, amount, 1);
        m.part("trunk").xRot += 0.35F * amount + dive(mob) * 0.5F;
        for (int s = -1; s <= 1; s += 2) {
            String side = s < 0 ? "_r" : "_l";
            m.part("feeler" + side).xRot += Mth.sin(age * 0.06F + s) * 0.15F;
            m.part("feelerb" + side).xRot += Mth.sin(age * 0.06F + s - 0.7F) * 0.2F;
            m.part("club" + side).xRot += Mth.sin(age * 0.06F + s - 1.4F) * 0.25F;
        }
    }

    static void glowSquid(MutantModel<?> m, MutantMob mob, float swing, float amount, float age) {
        arms(m, age, amount, 0.8F);
        float stroke = Mth.sin(age * (0.09F + 0.1F * amount));
        m.part("trunk").xRot += 0.3F * amount + dive(mob) * 0.5F;
        for (int i = 0; i < 8; i++) m.part("cloak" + i).xRot -= (0.1F + stroke * 0.16F) * 0.8F;
        m.part("lure").xRot += Mth.sin(age * 0.05F) * 0.1F;
        m.part("lure").zRot += Mth.sin(age * 0.04F) * 0.12F;
        m.part("lure2").xRot += Mth.sin(age * 0.05F - 0.8F) * 0.15F;
        pulse(m.part("lamp"), mob.glows() ? 1 + Mth.sin(age * 0.12F) * 0.08F : 0.7F);
    }

    static void dolphin(MutantModel<?> m, MutantSwimmer mob, float swing, float amount, float age) {
        float beat = Mth.sin(age * (0.14F + 0.2F * amount)), reach = 0.12F + 0.3F * amount;
        m.part("trunk").xRot += dive(mob) - beat * reach * 0.2F;
        m.part("trunk").y += beat * 0.8F;
        m.part("tail1").xRot += beat * reach;
        m.part("tail2").xRot += Mth.sin(age * (0.14F + 0.2F * amount) - 0.7F) * reach * 1.2F;
        m.part("fluke").xRot += Mth.sin(age * (0.14F + 0.2F * amount) - 1.4F) * reach * 1.4F;
        m.part("head").xRot += beat * reach * 0.3F;
        for (int s = -1; s <= 1; s += 2) m.part(s < 0 ? "fin_r" : "fin_l").zRot += Mth.sin(age * 0.1F) * 0.12F * s;
        if (mob.isStranded() && mob.isAlive()) m.part("trunk").zRot += 0.5F;
    }

    static void pufferfish(MutantModel<?> m, MutantPufferfish mob, float swing, float amount, float age) {
        float size = Mth.lerp(Mth.frac(age), mob.sizeO, mob.size), beat = Mth.sin(age * (0.3F + 0.3F * amount));
        m.part("trunk").y += (1 - size) * 9 + Mth.sin(age * 0.08F) * 1.2F;
        m.part("trunk").xRot += dive(mob) * 0.6F;
        ModelPart ball = m.part("ball");
        ball.xScale *= 0.58F + size * 0.42F;
        ball.yScale *= 0.48F + size * 0.52F;
        ball.zScale *= 0.8F + size * 0.2F;
        for (int i = 0; i < 30; i++) m.part("spk" + i).yScale *= 0.25F + size * 0.85F;
        m.part("tail1").yRot += beat * 0.3F;
        m.part("fluke").yRot += Mth.sin(age * (0.3F + 0.3F * amount) - 0.8F) * 0.4F;
        for (int s = -1; s <= 1; s += 2) m.part(s < 0 ? "fin_r" : "fin_l").yRot += Mth.sin(age * 0.5F) * 0.4F * s;
        m.part("jaw").xRot += Math.max(0, Mth.sin(age * 0.15F)) * 0.25F;
    }

    static void turtle(MutantModel<?> m, MutantSwimmer mob, float swing, float amount, float age) {
        float breath = Mth.sin(age * 0.05F);
        if (mob.isInWater()) { // flies with its flippers
            float stroke = Mth.sin(age * (0.1F + 0.12F * amount));
            for (int s = -1; s <= 1; s += 2) {
                String side = s < 0 ? "_r" : "_l";
                m.part("fore" + side).zRot -= (0.9F + stroke * 0.5F) * s;
                m.part("hind" + side).xRot += 0.9F + Mth.sin(age * 0.12F + s) * 0.15F;
            }
            m.part("trunk").xRot += dive(mob) * 0.6F;
            m.part("trunk").y += stroke;
        } else trot(m, swing, amount, 0.6F);
        m.part("neck").xRot += breath * 0.05F;
        m.part("neck").yRot += Mth.sin(age * 0.025F) * 0.12F;
        m.part("jaw").xRot += Math.max(0, breath) * 0.1F;
        m.part("tail1").yRot += Mth.sin(age * 0.08F) * 0.2F;
    }

    /** Swims with its tail, from side to side. */
    private static void fish(MutantModel<?> m, MutantSwimmer mob, float amount, float age) {
        float pace = age * (0.25F + 0.35F * amount), reach = 0.15F + 0.3F * amount;
        m.part("trunk").xRot += dive(mob);
        m.part("trunk").y += Mth.sin(age * 0.08F);
        m.part("belly").yRot += Mth.sin(pace + 0.8F) * reach * 0.25F;
        m.part("head").yRot -= Mth.sin(pace) * reach * 0.35F;
        m.part("tail1").yRot += Mth.sin(pace) * reach;
        m.part("fluke").yRot += Mth.sin(pace - 1.4F) * reach * 1.4F;
        for (int s = -1; s <= 1; s += 2) m.part(s < 0 ? "fin_r" : "fin_l").yRot += Mth.sin(age * 0.3F) * 0.25F * s;
        m.part("jaw").xRot += Math.max(0, Mth.sin(age * 0.12F)) * 0.15F;
        if (mob.isStranded() && mob.isAlive()) m.part("trunk").zRot += 1.35F;
    }

    static void cod(MutantModel<?> m, MutantCod mob, float swing, float amount, float age) {
        fish(m, mob, amount, age);
        m.part("tail2").yRot += Mth.sin(age * (0.25F + 0.35F * amount) - 0.7F) * (0.15F + 0.3F * amount) * 1.2F;
        boolean whirl = mob.attack() == MutantCod.WHIRL;
        for (int i = 0; i < MutantCod.SUBJECTS; i++) {
            m.part("fish" + i).visible = i < mob.school() && mob.isAlive();
            m.part("fish" + i).yRot += age * (whirl ? 0.45F : 0.09F);
            m.part("fish" + i).y += Mth.sin(age * 0.07F + i * 1.7F) * 2.5F;
            if (whirl) m.part("fishb" + i).z *= 1.9F;
            m.part("fisht" + i).yRot += Mth.sin(age * 0.6F + i) * 0.5F;
        }
    }

    static void salmon(MutantModel<?> m, MutantSwimmer mob, float swing, float amount, float age) {
        fish(m, mob, amount, age);
        m.part("tail2").yRot += Mth.sin(age * (0.25F + 0.35F * amount) - 0.7F) * (0.15F + 0.3F * amount) * 1.2F;
    }

    static void tropicalFish(MutantModel<?> m, MutantSwimmer mob, float swing, float amount, float age) {
        fish(m, mob, amount, age);
        m.part("streamer").yRot += Mth.sin(age * 0.2F - 1) * 0.25F;
        m.part("streamer2").yRot += Mth.sin(age * 0.2F - 1.6F) * 0.25F;
        m.part("streamer").xRot -= 0.3F * amount;
        m.part("streamer2").xRot += 0.3F * amount;
    }

    static void axolotl(MutantModel<?> m, MutantSwimmer mob, float swing, float amount, float age) {
        float pace = age * (0.12F + 0.25F * amount), reach = 0.14F + 0.35F * amount;
        if (mob.isInWater()) {
            m.part("trunk").xRot += dive(mob);
            m.part("trunk").y += Mth.sin(age * 0.08F);
            for (int s = -1; s <= 1; s += 2) {
                String side = s < 0 ? "_r" : "_l";
                m.part("fore" + side).xRot += 0.9F + Mth.sin(age * 0.15F + s) * 0.2F;
                m.part("hind" + side).xRot += 1.1F + Mth.sin(age * 0.15F - s) * 0.2F;
            }
        } else trot(m, swing, amount, 0.8F);
        m.part("tail1").yRot += Mth.sin(pace) * reach;
        m.part("tail2").yRot += Mth.sin(pace - 0.9F) * reach * 1.3F;
        m.part("neck").yRot -= Mth.sin(pace) * reach * 0.25F;
        for (int i = 0; i < 3; i++) for (int s = -1; s <= 1; s += 2) m.part("gill" + i + (s < 0 ? "_r" : "_l")).yRot += Mth.sin(age * 0.1F - i * 0.7F) * 0.16F * s;
        m.part("jaw").xRot += Math.max(0, Mth.sin(age * 0.06F)) * 0.08F;
    }

    static void tadpole(MutantModel<?> m, MutantSwimmer mob, float swing, float amount, float age) {
        float pace = age * (0.3F + 0.5F * amount), reach = 0.2F + 0.35F * amount;
        m.part("trunk").xRot += dive(mob);
        m.part("trunk").y += Mth.sin(age * 0.1F);
        m.part("ball").yRot -= Mth.sin(pace + 0.6F) * reach * 0.3F;
        for (int i = 1; i < 4; i++) m.part("tail" + i).yRot += Mth.sin(pace - i * 0.8F) * reach;
        for (int s = -1; s <= 1; s += 2) {
            String side = s < 0 ? "_r" : "_l";
            m.part("leg" + side).xRot += Mth.sin(age * 0.2F + s) * 0.25F;
            m.part("gill" + side).yRot += Mth.sin(age * 0.25F) * 0.3F * s;
        }
        m.part("jaw").xRot += Math.max(0, Mth.sin(age * 0.2F)) * 0.2F;
        if (mob.isStranded() && mob.isAlive()) m.part("trunk").zRot += 0.6F;
    }

    static void frog(MutantModel<?> m, MutantFrog mob, float swing, float amount, float age) {
        if (mob.isInWater()) { // both legs at once
            float kick = Mth.sin(age * (0.12F + 0.15F * amount));
            m.part("trunk").xRot += dive(mob) + 0.15F;
            for (int s = -1; s <= 1; s += 2) {
                String side = s < 0 ? "_r" : "_l";
                m.part("hind" + side).xRot += 0.8F + kick * 0.5F;
                m.part("hind" + side).zRot -= 0.3F * s;
                m.part("hindshin" + side).xRot -= 0.8F + kick * 0.7F;
                m.part("foot" + side).xRot += 1.2F + kick * 0.3F;
                m.part("fore" + side).xRot += 0.8F;
            }
        } else {
            trot(m, swing, amount, 0.5F);
            m.part("trunk").y -= Math.abs(Mth.sin(swing * 0.5F)) * 3 * amount;
        }
        float breath = Math.max(0, Mth.sin(age * 0.09F));
        m.part("sac").yScale *= 0.8F + breath * 0.35F;
        for (int s = -1; s <= 1; s += 2) if (mob.isAlive() && (int) age % 90 < 4) m.part(s < 0 ? "eye_r" : "eye_l").yScale *= 0.55F;
        float reach = Mth.lerp(Mth.frac(age), mob.tongueO, mob.tongue) * 16; // it comes out of the mouth without end
        m.part("tongue").visible = m.part("tip").visible = reach > 1;
        m.part("tongue").zScale *= 1 + reach / 13;
        m.part("tip").z -= reach;
        m.part("tongue").xRot += 0.19F; // down to where the others have their middle
        m.part("tip").y += reach * 0.19F;
        m.part("jaw").xRot += Math.min(0.45F, reach * 0.03F);
    }

    /** What all of them do: walk, breathe, swish the tail, twitch an ear. */
    private static void horselike(MutantModel<?> m, float swing, float amount, float age) {
        trot(m, swing, amount, 0.6F);
        float breath = Mth.sin(age * 0.07F);
        m.part("neck").xRot += breath * 0.04F + Mth.cos(swing * 0.6F) * 0.12F * amount + 0.2F * amount;
        m.part("jaw").yRot += Mth.sin(age * 0.2F) * 0.06F;
        m.part("tail1").zRot += Mth.sin(age * 0.09F) * 0.2F;
        m.part("tail1").xRot += 0.5F * amount;
        m.part("tail2").zRot += Mth.sin(age * 0.09F - 0.8F) * 0.25F;
    }

    private static void ears(MutantModel<?> m, String set, float age) {
        m.part(set + "_r").xRot += (int) age % 70 < 5 ? 0.35F : 0;
        m.part(set + "_l").xRot += (int) age % 90 < 5 ? 0.35F : 0;
    }

    static void horse(MutantModel<?> m, MutantMob mob, float swing, float amount, float age) {
        horselike(m, swing, amount, age);
        ears(m, "ear", age);
        for (int i = 0; i < 4; i++) { // the inner four step in between
            String leg = i < 2 ? "foreb" : "hindb", side = i % 2 == 0 ? "_r" : "_l";
            float phase = swing * 0.6F + (i == 0 || i == 3 ? Mth.HALF_PI : -Mth.HALF_PI);
            m.part(leg + side).xRot += Mth.cos(phase) * 0.7F * amount;
            m.part(leg + "shin" + side).xRot += Math.max(0, Mth.sin(phase)) * (i < 2 ? -0.6F : 0.6F) * amount;
        }
        m.part("rein_r").xRot += Mth.sin(age * 0.07F) * 0.1F;
        m.part("rein_l").xRot += Mth.sin(age * 0.07F + 0.5F) * 0.1F;
    }

    static void donkey(MutantModel<?> m, MutantDonkey mob, float swing, float amount, float age) {
        horselike(m, swing, amount, age);
        ears(m, "ear", age);
        m.part("pack_r").visible = mob.packs() > 0;
        m.part("pack_l").visible = mob.packs() > 1;
        m.part("pack_r").zRot += Mth.sin(swing * 0.6F) * 0.12F * amount;
        m.part("pack_l").zRot += Mth.sin(swing * 0.6F) * 0.12F * amount;
    }

    static void mule(MutantModel<?> m, MutantMob mob, float swing, float amount, float age) {
        horselike(m, swing, amount, age);
        ears(m, "ear", age);
        ears(m, "ear2", age + 40);
        m.part("neck2").xRot += Mth.sin(age * 0.07F + 1.4F) * 0.05F + Mth.cos(swing * 0.6F + 1) * 0.12F * amount + 0.2F * amount;
        m.part("neck2").yRot += Mth.sin(age * 0.03F) * 0.12F;
        m.part("neck").yRot += Mth.sin(age * 0.037F + 2) * 0.12F;
        m.part("jaw2").yRot += Mth.sin(age * 0.23F) * 0.08F;
    }

    static void skeletonHorse(MutantModel<?> m, MutantMob mob, float swing, float amount, float age) {
        horselike(m, swing, amount, age);
        m.part("jaw").xRot += Math.max(0, Mth.sin(age * 0.5F)) * 0.06F + Math.max(0, Mth.sin(age * 0.05F)) * 0.15F;
        for (int i = 0; i < 5; i++) for (int s = -1; s <= 1; s += 2) m.part("rib" + i + (s < 0 ? "_r" : "_l")).zRot += Mth.sin(age * 0.07F - i * 0.3F) * 0.05F * s;
    }

    static void zombieHorse(MutantModel<?> m, MutantZombieHorse mob, float swing, float amount, float age) {
        horselike(m, swing, amount, age);
        m.part("head").visible = !mob.isHeadless();
        m.part("stump").visible = mob.isHeadless();
        m.part("neck").zRot += Mth.sin(age * 0.04F) * 0.08F;
        m.part("jaw").xRot += Mth.sin(age * 0.13F) * 0.08F;
        m.part("trunk").zRot += Mth.sin(swing * 0.3F) * 0.06F * amount;
        if (mob.isHeadless()) m.part("neck").yRot += Mth.sin(age * 0.4F) * 0.4F;
    }

    static void camel(MutantModel<?> m, MutantCamel mob, float swing, float amount, float age) {
        float step = swing * 0.5F, breath = Mth.sin(age * 0.06F);
        for (int i = 0; i < 4; i++) { // both legs of one side together
            String leg = i < 2 ? "fore" : "hind", side = i % 2 == 0 ? "_r" : "_l";
            float phase = step + (i % 2 == 0 ? 0 : Mth.PI) + (i < 2 ? 0 : 0.5F);
            m.part(leg + side).xRot += Mth.cos(phase) * 0.55F * amount;
            m.part(leg + "shin" + side).xRot += Math.max(0, Mth.sin(phase)) * (i < 2 ? -0.5F : 0.5F) * amount;
        }
        m.part("trunk").zRot += Mth.cos(step) * 0.05F * amount;
        m.part("neck").xRot += breath * 0.03F + Mth.cos(step * 2) * 0.07F * amount;
        m.part("nape").xRot -= breath * 0.03F + Mth.cos(step * 2) * 0.05F * amount;
        m.part("jaw").zRot += Mth.sin(age * 0.16F) * 0.12F; // chews all day
        ears(m, "ear", age);
        m.part("tail1").zRot += Mth.sin(age * 0.08F) * 0.18F;
        for (int i = 0; i < 2; i++) {
            var hump = m.part("hump" + i);
            hump.yScale = i < mob.humps() ? 1 + breath * 0.02F : 0.3F;
            hump.xRot += Mth.sin(step * 2 + i) * 0.05F * amount;
        }
        m.part("tassel_r").xRot += Mth.sin(step) * 0.2F * amount;
        m.part("tassel_l").xRot += Mth.sin(step) * 0.2F * amount;
    }

    static void llama(MutantModel<?> m, MutantMob mob, float swing, float amount, float age) {
        trot(m, swing, amount, 0.6F);
        float breath = Mth.sin(age * 0.07F);
        m.part("neck").xRot += breath * 0.02F + Mth.cos(swing * 0.6F) * 0.08F * amount + 0.12F * amount;
        m.part("head").zRot += Mth.sin(age * 0.05F) * 0.05F;
        m.part("jaw").zRot += Mth.sin(age * 0.2F) * 0.14F;
        pulse(m.part("pouch"), 1 + Mth.sin(age * 0.12F) * 0.08F);
        ears(m, "ear", age);
        m.part("tail1").zRot += Mth.sin(age * 0.11F) * 0.2F;
    }

    static void traderLlama(MutantModel<?> m, MutantMob mob, float swing, float amount, float age) {
        llama(m, mob, swing, amount, age);
        float step = Mth.cos(swing * 0.6F);
        m.part("lance_r").xRot += step * 0.04F * amount - 0.05F;
        m.part("lance_l").xRot -= step * 0.04F * amount + 0.05F;
        m.part("bell").zRot += step * 0.4F * amount;
        m.part("lantern").zRot += step * 0.2F * amount + Mth.sin(age * 0.06F) * 0.05F;
        m.part("fringe_r").zRot += Math.abs(step) * 0.12F * amount;
        m.part("fringe_l").zRot -= Math.abs(step) * 0.12F * amount;
    }

    static void trader(MutantModel<?> m, MutantMob mob, float swing, float amount, float age) {
        biped(m, swing, amount, age, 0.62F);
        float step = Mth.cos(swing * 0.62F);
        m.part("skirt_f").xRot -= Math.abs(step) * 0.5F * amount;
        m.part("skirt_b").xRot += Math.abs(step) * 0.4F * amount;
        m.part("lamp").xRot += Mth.sin(age * 0.07F) * 0.08F + step * 0.3F * amount;
        m.part("lamp").zRot += Mth.sin(age * 0.05F) * 0.06F;
        m.part("scarf").xRot -= 0.25F * amount + Mth.sin(age * 0.08F) * 0.04F;
        m.part("nose").zRot += step * 0.1F * amount;
        for (int s = -1; s <= 1; s += 2) {
            String side = s < 0 ? "_r" : "_l";
            m.part("spare" + side).xRot += Mth.sin(age * 0.06F + s) * 0.08F;
            m.part("sparefore" + side).zRot += Mth.sin(age * 0.09F + s) * 0.1F;
        }
    }

    private static void prowl(MutantModel<?> m, float swing, float amount, float age) {
        trot(m, swing, amount, 0.7F);
        float breath = Mth.sin(age * 0.09F);
        m.part("neck").xRot += breath * 0.03F + 0.15F * amount;
        m.part("chest").xRot += Mth.cos(swing * 0.7F) * 0.05F * amount;
        ears(m, "ear", age);
        m.part("whisker_r").zRot += Mth.sin(age * 0.31F) * 0.06F;
        m.part("whisker_l").zRot -= Mth.sin(age * 0.31F) * 0.06F;
    }

    private static void curl(MutantModel<?> m, int tail, float amount, float age) {
        float wave = age * 0.1F + tail * 1.9F;
        m.part("tail" + tail).yRot += Mth.sin(wave) * 0.25F;
        m.part("tail" + tail).xRot -= 0.5F * amount;
        m.part("tailb" + tail).yRot += Mth.sin(wave - 0.8F) * 0.35F;
        m.part("tailc" + tail).yRot += Mth.sin(wave - 1.6F) * 0.45F;
    }

    static void cat(MutantModel<?> m, MutantCat mob, float swing, float amount, float age) {
        prowl(m, swing, amount, age);
        curl(m, 0, amount, age);
        curl(m, 1, amount, age);
        m.part("bell").zRot += Mth.cos(swing * 0.7F) * 0.4F * amount;
        for (int i = 0; i < 9; i++) { // three of them for every life
            var life = m.part("life" + i);
            life.visible = i < mob.lives() * 3 + 3;
            float a = age * 0.05F + i * Mth.TWO_PI / 9;
            life.x = Mth.sin(a) * 13;
            life.z = Mth.cos(a) * 13 + 4;
            life.y += Mth.sin(age * 0.12F + i) * 1.2F;
        }
    }

    static void ocelot(MutantModel<?> m, MutantMob mob, float swing, float amount, float age) {
        prowl(m, swing, amount, age);
        curl(m, 0, amount, age);
        for (int i = 0; i < 5; i++) m.part("leaf" + i).zRot += Mth.sin(age * 0.08F + i) * 0.08F;
    }

    private static void flap(MutantModel<?> m, MutantMob mob, float amount, float age, float pace, boolean flying) {
        if (flying) m.part("trunk").y += Mth.sin(age * pace) * 1.8F;
        for (int s = -1; s <= 1; s += 2) {
            String side = s < 0 ? "_r" : "_l";
            m.part("wing" + side).zRot += (flying ? Mth.sin(age * pace) * 0.7F : 0.9F) * s;
            m.part("wingtip" + side).zRot += (flying ? Mth.sin(age * pace - 0.9F) * 0.6F : 0.3F) * s;
            m.part("leg" + side).xRot += flying ? 0.35F * amount + Mth.sin(age * 0.11F + s) * 0.07F : 0;
        }
        m.part("trunk").xRot += flying ? 0.3F * amount : 0;
    }

    static void parrot(MutantModel<?> m, MutantMob mob, float swing, float amount, float age) {
        boolean flying = mob.attack() != MutantParrot.CHOKE && !mob.isDeadOrDying();
        flap(m, mob, amount, age, 0.6F, flying);
        float excited = mob.isAggressive() ? 0.35F : 0;
        for (int i = 0; i < 4; i++) m.part("crest" + i).xRot += Mth.sin(age * 0.1F + i * 0.5F) * 0.08F + excited;
        m.part("tail1").xRot += Mth.sin(age * 0.3F) * 0.06F;
        m.part("head").zRot += (int) age % 120 < 20 ? 0.35F : 0;
    }

    static void bat(MutantModel<?> m, MutantMob mob, float swing, float amount, float age) {
        flap(m, mob, amount, age, 0.75F, mob.attack() != MutantBat.STUNNED && !mob.isDeadOrDying());
        ears(m, "ear", age);
        m.part("ear_r").yRot += Mth.sin(age * 0.21F) * 0.2F;
        m.part("ear_l").yRot += Mth.sin(age * 0.17F + 1) * 0.2F;
    }

    static void mooshroom(MutantModel<?> m, MutantMooshroom mob, float swing, float amount, float age) {
        trot(m, swing, amount, 0.55F);
        float breath = Mth.sin(age * 0.06F);
        m.part("neck").xRot += breath * 0.03F + 0.1F * amount;
        m.part("jaw").zRot += Mth.sin(age * 0.15F) * 0.08F;
        ears(m, "ear", age);
        m.part("tail1").zRot += Mth.sin(age * 0.08F) * 0.25F;
        for (int i = 0; i < 6; i++) {
            var cap = m.part("cap" + i);
            cap.visible = !mob.isBare();
            cap.zRot += Mth.sin(age * 0.07F + i * 1.3F) * 0.05F + Mth.sin(swing * 0.55F + i) * 0.08F * amount;
            pulse(cap, 1 + Mth.sin(age * 0.09F + i) * 0.025F);
        }
    }

    private static void beat(MutantModel<?> m, float age, float pace, float reach) {
        for (int s = -1; s <= 1; s += 2) {
            String side = s < 0 ? "_r" : "_l";
            m.part("wing" + side).yRot += Mth.sin(age * pace) * reach * s;
            m.part("wingtip" + side).yRot += Mth.sin(age * pace - 0.8F) * reach * 0.7F * s;
            m.part("arm" + side).xRot += Mth.sin(age * 0.09F + s) * 0.1F;
        }
        m.part("trunk").y += Mth.sin(age * 0.13F) * 1.6F;
    }

    static void allay(MutantModel<?> m, MutantMob mob, float swing, float amount, float age) {
        boolean flying = mob.attack() != MutantAllay.DANCE && !mob.isDeadOrDying();
        if (flying) beat(m, age, 0.8F, 0.55F);
        m.part("trunk").xRot += flying ? 0.35F * amount : 0;
        for (int s = -1; s <= 1; s += 2) m.part(s < 0 ? "lowwing_r" : "lowwing_l").yRot += Mth.sin(age * 0.8F - 1.4F) * 0.4F * s;
        m.part("veil").xRot += Mth.sin(age * 0.12F) * 0.08F + 0.4F * amount;
        m.part("wisp").xRot += Mth.sin(age * 0.12F - 0.8F) * 0.2F + 0.3F * amount;
        for (int i = 0; i < 3; i++) m.part("lock" + i).xRot += Mth.sin(age * 0.1F + i) * 0.07F;
        pulse(m.part("heart"), 1 + Mth.sin(age * 0.16F) * 0.15F);
        for (int i = 0; i < 4; i++) { // the collection
            var loot = m.part("loot" + i);
            float a = age * 0.045F + i * Mth.HALF_PI;
            loot.x = Mth.sin(a) * 17;
            loot.z = Mth.cos(a) * 17;
            loot.y += Mth.sin(age * 0.1F + i * 1.7F) * 2;
            loot.yRot = a * 1.6F;
            loot.zRot = Mth.sin(age * 0.07F + i) * 0.3F;
        }
    }

    static void sniffer(MutantModel<?> m, MutantMob mob, float swing, float amount, float age) {
        String[] legs = {"fore", "mid", "hind"};
        for (int i = 0; i < 3; i++) for (int s = -1; s <= 1; s += 2) {
            String side = s < 0 ? "_r" : "_l";
            float phase = swing * 0.6F + i * 2.1F + (s > 0 ? Mth.PI : 0);
            m.part(legs[i] + side).xRot += Mth.cos(phase) * 0.55F * amount;
            m.part(legs[i] + "shin" + side).xRot += Math.max(0, Mth.sin(phase)) * 0.6F * amount;
        }
        float breath = Mth.sin(age * 0.05F);
        m.part("trunk").y += Math.abs(Mth.sin(swing * 0.6F)) * -1.2F * amount;
        m.part("belly").zRot += Mth.sin(swing * 0.6F) * 0.05F * amount;
        m.part("neck").xRot += breath * 0.04F;
        m.part("snout").xRot += Math.max(0, Mth.sin(age * 0.5F)) * ((int) age % 90 < 30 ? -0.14F : -0.03F); // always smelling something
        m.part("tail1").yRot += Mth.sin(age * 0.09F) * 0.3F;
        for (int s = -1; s <= 1; s += 2) m.part(s < 0 ? "ear_r" : "ear_l").zRot += (Mth.sin(age * 0.08F) * 0.06F - Math.abs(Mth.sin(swing * 0.6F)) * 0.3F * amount) * s;
        for (int i = 0; i < 3; i++) m.part("flower" + i).zRot += Mth.sin(age * 0.07F + i * 1.4F) * 0.08F;
        for (int i = 0; i < 2; i++) m.part("pod" + i).zRot += Mth.sin(age * 0.06F + i * 2.1F) * 0.07F;
    }

    static void caveSpider(MutantModel<?> m, MutantMob mob, float swing, float amount, float age) {
        float breath = Mth.sin(age * 0.14F);
        m.part("body").y += breath * 0.5F;
        m.part("abdomen").xRot += breath * 0.05F;
        crawl(m, 4, swing * 1.4F, amount);
        for (int s = -1; s <= 1; s += 2) {
            m.part(s < 0 ? "fang_r" : "fang_l").xRot += Mth.sin(age * 0.35F + s) * 0.1F;
            m.part(s < 0 ? "palp_r" : "palp_l").xRot += Mth.sin(age * 0.5F + s) * 0.18F;
        }
        for (int i = 0; i < 5; i++) pulse(m.part("sac" + i), 1 + Mth.sin(age * 0.2F + i * 1.7F) * 0.09F);
    }

    static void vex(MutantModel<?> m, MutantMob mob, float swing, float amount, float age) {
        boolean flying = mob.attack() != MutantVex.STUNNED && !mob.isDeadOrDying();
        if (flying) beat(m, age, 0.9F, 0.45F);
        m.part("trunk").xRot += flying ? 0.4F * amount : 0;
        m.part("tail0").xRot += Mth.sin(age * 0.15F) * 0.12F + 0.4F * amount;
        m.part("tailb0").xRot += Mth.sin(age * 0.15F - 0.9F) * 0.2F + 0.3F * amount;
        for (int s = -1; s <= 1; s += 2) {
            m.part(s < 0 ? "rag_r" : "rag_l").xRot += Mth.sin(age * 0.17F + s) * 0.15F + 0.4F * amount;
            m.part(s < 0 ? "ear_r" : "ear_l").yRot += Mth.sin(age * 0.11F + s) * 0.12F * s;
        }
        pulse(m.part("heart"), 1 + Mth.sin(age * 0.3F) * 0.2F);
    }

    static void illusioner(MutantModel<?> m, MutantIllusioner mob, float swing, float amount, float age) {
        biped(m, swing, amount, age, 0.65F);
        m.part("cape").xRot += 0.05F + Mth.sin(age * 0.08F) * 0.05F + amount * 0.6F;
        m.part("cape2").xRot += Mth.sin(age * 0.08F - 0.8F) * 0.08F + amount * 0.25F;
        m.part("skirt_f").xRot -= Math.abs(Mth.cos(swing * 0.65F)) * 0.6F * amount;
        m.part("skirt_b").xRot += Math.abs(Mth.cos(swing * 0.65F)) * 0.6F * amount;
        m.part("hat").zRot += Mth.sin(age * 0.07F) * 0.05F;
        m.part("hat2").zRot += Mth.sin(age * 0.07F - 0.7F) * 0.12F;
        pulse(m.part("orb"), 1 + Mth.sin(age * 0.15F) * 0.12F);
        for (int i = 0; i < 4; i++) { // the ones that are out on business are missing here
            var mirror = m.part("mirror" + i);
            float a = age * 0.05F + i * Mth.HALF_PI;
            mirror.x = Mth.sin(a) * 18;
            mirror.z = Mth.cos(a) * 18;
            mirror.y += Mth.sin(age * 0.09F + i * 1.6F) * 2;
            mirror.yRot = a;
        }
    }

    static void giant(MutantModel<?> m, MutantMob mob, float swing, float amount, float age) {
        biped(m, swing, amount, age * 0.6F, 0.3F);
        m.part("tree").zRot += Mth.sin(age * 0.04F) * 0.05F + Mth.cos(swing * 0.3F) * 0.1F * amount;
        m.part("hut").zRot += Mth.cos(swing * 0.3F) * 0.05F * amount;
        m.part("head").zRot += Mth.cos(swing * 0.3F) * 0.08F * amount;
        m.part("shackle_r").xRot += Mth.sin(age * 0.05F) * 0.06F;
        m.part("shackle_l").xRot -= Mth.sin(age * 0.05F) * 0.06F;
    }

    static void elderGuardian(MutantModel<?> m, MutantElderGuardian mob, float swing, float amount, float age) {
        guardian(m, mob, swing * 0.7F, amount, age * 0.7F);
        for (int i = 0; i < 4; i++) {
            m.part("beard" + i).xRot += Mth.sin(age * 0.08F + i) * 0.12F + 0.5F * amount;
            var plate = m.part("shield" + i);
            plate.visible = i < mob.plates();
            float a = age * 0.03F + i * Mth.HALF_PI;
            plate.x = Mth.sin(a) * 38;
            plate.z = Mth.cos(a) * 38;
            plate.y += Mth.sin(age * 0.06F + i * 1.5F) * 5;
            plate.yRot = a;
        }
    }

    static void warden(MutantModel<?> m, MutantMob mob, float swing, float amount, float age) {
        biped(m, swing, amount, age, 0.45F);
        float rate = mob.isAggressive() ? 0.5F : 0.21F, beat = Math.max(0, Mth.sin(age * rate));
        pulse(m.part("heart"), 1 + beat * beat * beat * 0.35F);
        m.part("ribs_r").yRot += beat * 0.08F;
        m.part("ribs_l").yRot -= beat * 0.08F;
        for (int i = 0; i < 4; i++) m.part("petal" + i).xScale = m.part("petal" + i).zScale = 1 + Mth.sin(age * 0.1F + i) * 0.1F;
        float twitch = Mth.sin(age * 0.6F) * Math.max(0, Mth.sin(age * 0.11F)) * 0.16F; // always listening
        m.part("tendril_r").zRot += twitch;
        m.part("tendril_l").zRot -= twitch;
        m.part("whisker_r").zRot -= twitch;
        m.part("whisker_l").zRot += twitch;
        m.part("head").zRot += Mth.cos(swing * 0.45F) * 0.06F * amount;
    }

    static void wither(MutantModel<?> m, MutantWither mob, float swing, float amount, float age) {
        m.part("body_root").y += Mth.sin(age * 0.08F) * 2;
        m.part("chest").xRot += amount * 0.25F + Mth.sin(age * 0.08F) * 0.03F;
        for (int i = 0; i < 3; i++) m.part("tail" + i).xRot += Mth.sin(age * 0.09F - i * 0.7F) * 0.09F + amount * 0.12F;
        m.part("tail0").zRot += Mth.sin(age * 0.05F) * 0.08F;
        for (int i = 0; i < 4; i++) m.part("veil" + i).xRot += Mth.sin(age * 0.1F + i * 1.3F) * 0.08F + amount * 0.6F;
        pulse(m.part("core"), (mob.isArmored() ? 1.2F : 1) + Mth.sin(age * (mob.isArmored() ? 0.5F : 0.15F)) * 0.12F);
        for (int i = 0; i < 2; i++) { // every head minds its own business
            String side = i == 0 ? "_r" : "_l";
            m.part("head" + side).yRot += Mth.sin(age * 0.06F + i * 2.2F) * 0.25F;
            m.part("head" + side).xRot += Mth.sin(age * 0.045F + i * 1.7F) * 0.12F;
            m.part("jaw" + side).xRot += Math.max(0, Mth.sin(age * 0.09F + i * 3)) * 0.2F;
            m.part("skull" + side).yRot += Mth.sin(age * 0.07F + i * 1.1F) * 0.3F;
            m.part("arm" + side).xRot += Mth.sin(age * 0.07F + i * 1.5F) * 0.06F;
            m.part("scythe" + side).xRot += Mth.sin(age * 0.07F + i * 1.5F - 0.6F) * 0.08F;
        }
    }

    static void enderDragon(MutantModel<?> m, MutantMob mob, float swing, float amount, float age) {
        boolean aloft = !mob.onGround();
        if (!aloft) trot(m, swing, amount, 0.28F);
        float breath = Mth.sin(age * 0.06F), beat = Mth.sin(age * (aloft ? 0.35F : 0.06F));
        for (int i = 0; i < 2; i++) {
            String side = i == 0 ? "_r" : "_l";
            float s = i == 0 ? 1 : -1;
            m.part("wing" + side).zRot += s * (aloft ? -0.35F + beat * 0.65F : 0.75F + beat * 0.04F); // folded up while it walks
            m.part("wingtip" + side).zRot += s * (aloft ? Mth.sin(age * 0.35F - 0.9F) * 0.5F : -2.1F);
            m.part("wing" + side).yRot += aloft ? 0 : s * 0.5F;
            if (aloft) {
                m.part("fore" + side).xRot += 0.9F;
                m.part("hind" + side).xRot += 0.9F;
            }
        }
        m.part("neck").xRot += breath * 0.04F;
        m.part("neck2").xRot -= breath * 0.03F;
        m.part("jaw").xRot += Math.max(0, breath) * 0.08F;
        for (int i = 0; i < 6; i++) {
            m.part("tail" + i).yRot += Mth.sin(age * 0.07F - i * 0.55F) * 0.1F + Mth.sin(swing * 0.28F - i * 0.5F) * 0.06F * amount;
            m.part("tail" + i).xRot += Mth.sin(age * 0.05F - i * 0.4F) * 0.03F;
        }
    }

    static void killerBunny(MutantModel<?> m, MutantMob mob, float swing, float amount, float age) {
        trot(m, swing, amount, 0.85F);
        float breath = Mth.sin(age * 0.16F);
        m.part("trunk").xRot += Mth.cos(swing * 0.85F) * 0.12F * amount;
        m.part("neck").xRot += breath * 0.04F + 0.2F * amount;
        m.part("jaw").xRot += Math.max(0, breath) * 0.16F;
        m.part("tail").yRot += Mth.sin(age * 0.4F) * 0.12F;
        ears(m, "ear", age);
        for (int i = 0; i < 3; i++) m.part("skull" + i).zRot += Mth.sin(age * 0.12F + i) * 0.12F + Mth.sin(swing * 0.85F + i) * 0.3F * amount;
        m.part("whisker_r").zRot += Mth.sin(age * 0.6F) * 0.08F;
        m.part("whisker_l").zRot -= Mth.sin(age * 0.6F) * 0.08F;
    }

    /** What both jockeys share: the missing half is hidden, and a rider without a mount stands on his own feet. */
    private static void jockey(MutantModel<?> m, MutantJockey mob, String mount, float stand, float swing, float amount, float age) {
        ModelPart rider = m.part("rider");
        m.part(mount).visible = mob.half() != MutantJockey.RIDER;
        rider.visible = mob.half() != MutantJockey.MOUNT;
        float breath = Mth.sin(age * 0.08F);
        m.part("rbelly").xRot += breath * 0.04F;
        m.part("rjaw").xRot += Math.max(0, breath) * 0.12F;
        if (mob.half() != MutantJockey.RIDER) {
            rider.y += breath * 0.4F - Math.abs(Mth.sin(swing * 0.8F)) * 1.2F * amount;
            m.part("rbelly").xRot += 0.12F * amount;
            return;
        }
        float step = Mth.cos(swing * 0.75F);
        rider.y = -stand - Math.abs(Mth.sin(swing * 0.75F)) * amount;
        rider.z = 0;
        for (int s = -1; s <= 1; s += 2) {
            String side = s < 0 ? "_r" : "_l";
            m.part("rleg" + side).setRotation(-step * s * 0.8F * amount, 0, -0.06F * s);
            m.part("rshin" + side).setRotation(Math.max(0, -Mth.sin(swing * 0.75F) * s) * 0.8F * amount, 0, 0);
        }
        m.part("rbelly").yRot += step * 0.12F * amount;
    }

    static void spiderJockey(MutantModel<?> m, MutantJockey mob, float swing, float amount, float age) {
        jockey(m, mob, "body", 20.5F, swing, amount, age);
        float breath = Mth.sin(age * 0.09F);
        m.part("body").y += breath * 0.5F;
        m.part("abdomen").xRot += breath * 0.035F;
        crawl(m, 4, swing, amount);
        for (int s = -1; s <= 1; s += 2) m.part(s < 0 ? "fang_r" : "fang_l").xRot += Mth.sin(age * 0.25F + s) * 0.07F;
        for (int i = 0; i < 2; i++) m.part("cocoon" + i).zRot += Mth.sin(age * 0.11F + i * 2) * 0.12F;
        m.part("rcape").xRot += 0.04F + breath * 0.04F + amount * 0.6F;
        m.part("rein_r").xRot += Mth.sin(swing * 0.8F) * 0.2F * amount;
        m.part("rein_l").xRot -= Mth.sin(swing * 0.8F) * 0.2F * amount;
    }

    static void chickenJockey(MutantModel<?> m, MutantJockey mob, float swing, float amount, float age) {
        jockey(m, mob, "bird", 12.5F, swing, amount, age);
        float step = Mth.cos(swing * 0.75F), breath = Mth.sin(age * 0.1F);
        boolean flying = !mob.onGround();
        for (int s = -1; s <= 1; s += 2) {
            String side = s < 0 ? "_r" : "_l";
            m.part("leg" + side).xRot += flying ? 0.5F : step * s * 0.85F * amount;
            m.part("shin" + side).xRot += flying ? 0.3F : Math.max(0, Mth.sin(swing * 0.75F) * s) * 0.7F * amount;
            m.part("wing" + side).zRot -= (flying ? 1 + Mth.sin(age * 1.4F) * 0.6F : 0.05F + breath * 0.04F) * s;
            m.part("wing2" + side).zRot -= flying ? Mth.sin(age * 1.4F - 0.7F) * 0.5F * s : 0;
        }
        m.part("bird").y -= Math.abs(Mth.sin(swing * 0.75F)) * 1.4F * amount;
        m.part("neck").xRot += Mth.sin(swing * 1.5F) * 0.2F * amount + breath * 0.03F;
        m.part("neck").z -= Mth.sin(swing * 1.5F) * 1.5F * amount;
        m.part("wattle").xRot += breath * 0.1F + Mth.sin(swing * 1.5F) * 0.3F * amount;
        for (int i = 0; i < 5; i++) m.part("fan" + i).zRot += Mth.sin(age * 0.09F + i) * 0.03F;
        m.part("pennant").yRot += Mth.sin(age * 0.2F) * 0.25F;
    }

    static void chargedCreeper(MutantModel<?> m, MutantMob mob, float swing, float amount, float age) {
        trot(m, swing, amount, 0.7F);
        float breath = Mth.sin(age * 0.08F);
        m.part("neck").xRot += breath * 0.025F + 0.12F * amount;
        m.part("neck").zRot += Mth.cos(swing * 0.35F) * 0.06F * amount;
        pulse(m.part("core"), 1 + Mth.sin(age * 0.5F) * 0.1F);
        for (int i = 0; i < 3; i++) m.part("rod" + i).zRot += Mth.sin(age * 0.13F + i * 2) * 0.05F;
        for (int i = 0; i < 4; i++) { // never where they were a moment ago
            ModelPart spark = m.part("spark" + i);
            float a = age * 0.12F + i * Mth.HALF_PI;
            spark.visible = mob.glows() && mob.isAlive() && ((int) (age * 0.6F) + i * 3) % 5 != 0;
            spark.x = Mth.sin(a) * 15;
            spark.z = Mth.cos(a) * 15;
            spark.y += Mth.sin(age * 0.21F + i * 1.7F) * 8;
            spark.yRot = a;
            spark.zRot = (int) (age * 0.6F) * 1.3F + i;
        }
    }

    private static void pulse(ModelPart part, float scale) { part.xScale = part.yScale = part.zScale = scale; }
}
