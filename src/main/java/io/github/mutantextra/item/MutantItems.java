package io.github.mutantextra.item;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import io.github.mutantextra.entity.IceSpike;
import io.github.mutantextra.entity.MutantGuardian;
import io.github.mutantextra.entity.MutantMob;
import io.github.mutantextra.entity.ThrownCleaver;
import io.github.mutantextra.entity.TidalWave;
import io.github.mutantextra.entity.WebShot;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** The trophies: one signature item per mutant, each handing its owner the mutant's own trick. */
public final class MutantItems {
    private MutantItems() {}

    /** Shared plumbing: durability, cooldown, tooltip and optional melee stats. */
    private abstract static class Trophy extends Item {
        private final Multimap<Attribute, AttributeModifier> stats;
        private final int cooldown;

        Trophy(int durability, int cooldown, double damage, double speed) {
            super(new Properties().durability(durability).rarity(Rarity.RARE));
            this.cooldown = cooldown;
            stats = damage == 0 ? ImmutableMultimap.of() : ImmutableMultimap.of(
                    Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Weapon modifier", damage - 1, AttributeModifier.Operation.ADDITION),
                    Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_UUID, "Weapon modifier", speed - 4, AttributeModifier.Operation.ADDITION));
        }

        /** Server side only; returns the cooldown in ticks. */
        protected abstract int activate(ServerLevel level, Player player, ItemStack stack);

        /** Hook for movement, which the owning client has to predict itself. */
        protected void activateBoth(Player player) {}

        protected int cooldown() { return cooldown; }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            activateBoth(player);
            if (level instanceof ServerLevel server) {
                player.getCooldowns().addCooldown(this, activate(server, player, stack));
                stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }

        @Override
        public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
            if (!stats.isEmpty()) stack.hurtAndBreak(1, attacker, p -> p.broadcastBreakEvent(EquipmentSlot.MAINHAND));
            return true;
        }

        @Override
        public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
            return slot == EquipmentSlot.MAINHAND ? stats : ImmutableMultimap.of();
        }

        @Override
        public int getEnchantmentValue() { return 14; }

        @Override
        public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lines, TooltipFlag flag) {
            lines.add(Component.translatable(getDescriptionId() + ".tooltip").withStyle(ChatFormatting.GRAY));
        }
    }

    private static void play(Level level, Player player, net.minecraft.sounds.SoundEvent sound, float pitch) {
        level.playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, 1, pitch);
    }

    /** Mutant Spider: a reeling line; sneak to fire a sticky trap instead. */
    public static class WebSlinger extends Trophy {
        public WebSlinger() { super(320, 14, 0, 0); }

        @Override
        protected int activate(ServerLevel level, Player player, ItemStack stack) {
            WebShot web = new WebShot(level, player, !player.isShiftKeyDown());
            web.shootFromRotation(player, player.getXRot(), player.getYRot(), 0, 2.4F, 0.3F);
            level.addFreshEntity(web);
            play(level, player, SoundEvents.LLAMA_SPIT, 1.4F);
            return cooldown();
        }
    }

    /** Mutant Drowned: a crushing weapon that sends out a tidal wave. */
    public static class DrownedAnchor extends Trophy {
        public DrownedAnchor() { super(900, 60, 12, 0.8); }

        @Override
        protected int activate(ServerLevel level, Player player, ItemStack stack) {
            int side = player.isInWaterRainOrBubble() ? 1 : 0;
            for (int i = -side; i <= side; i++) {
                TidalWave wave = new TidalWave(level, player, 9);
                wave.launch(player.position().add(player.getForward().multiply(1.2, 0, 1.2)).add(0, 0.2, 0), player.getYRot() + i * 28);
                level.addFreshEntity(wave);
            }
            play(level, player, SoundEvents.GENERIC_SPLASH, 0.7F);
            play(level, player, SoundEvents.TRIDENT_RIPTIDE_1, 0.7F);
            return cooldown();
        }
    }

    /** Mutant Slime: launches you upwards; the landing is a shockwave instead of fall damage. */
    public static class SlimeCore extends Trophy {
        private static final String SLAMMING = "mutantextra_slamming";

        public SlimeCore() { super(200, 30, 0, 0); }

        @Override
        protected void activateBoth(Player player) {
            Vec3 look = player.getLookAngle();
            if (player.onGround()) player.setDeltaMovement(look.x * 0.7, 1.25, look.z * 0.7);
            else player.setDeltaMovement(look.x * 0.5, -1.8, look.z * 0.5);
        }

        @Override
        protected int activate(ServerLevel level, Player player, ItemStack stack) {
            player.getPersistentData().putLong(SLAMMING, level.getGameTime());
            play(level, player, SoundEvents.SLIME_JUMP, 0.5F);
            level.sendParticles(ParticleTypes.ITEM_SLIME, player.getX(), player.getY(), player.getZ(), 25, 0.4, 0.1, 0.4, 0.1);
            return player.onGround() ? 8 : cooldown(); // short enough to dive during the same jump
        }

        public static void onFall(LivingFallEvent event) {
            if (!(event.getEntity() instanceof Player player) || !player.getPersistentData().contains(SLAMMING)) return;
            long age = player.level().getGameTime() - player.getPersistentData().getLong(SLAMMING);
            player.getPersistentData().remove(SLAMMING);
            if (age > 200 || !(player.level() instanceof ServerLevel level)) return;
            float power = Math.min(event.getDistance(), 14);
            event.setCanceled(true);
            if (power < 3) return;
            double radius = 2 + power * 0.2;
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(radius, 1.5, radius), x -> x != player && x.isAlive() && !player.isAlliedTo(x))) {
                if (e.hurt(level.damageSources().playerAttack(player), power)) e.knockback(1, player.getX() - e.getX(), player.getZ() - e.getZ());
            }
            level.sendParticles(ParticleTypes.ITEM_SLIME, player.getX(), player.getY() + 0.1, player.getZ(), 80, radius / 2, 0.1, radius / 2, 0.2);
            play(level, player, SoundEvents.SLIME_SQUISH, 0.4F);
        }
    }

    /** Mutant Witch: throws a random harmful brew; sneak to drink a random helpful one. */
    public static class WitchFlask extends Trophy {
        private static final Potion[] HARM = {Potions.STRONG_HARMING, Potions.STRONG_POISON, Potions.SLOWNESS, Potions.WEAKNESS};
        private static final MobEffect[] HELP = {MobEffects.REGENERATION, MobEffects.DAMAGE_BOOST, MobEffects.MOVEMENT_SPEED, MobEffects.DAMAGE_RESISTANCE, MobEffects.FIRE_RESISTANCE};

        public WitchFlask() { super(240, 40, 0, 0); }

        @Override
        protected int activate(ServerLevel level, Player player, ItemStack stack) {
            if (player.isShiftKeyDown()) {
                player.addEffect(new MobEffectInstance(HELP[player.getRandom().nextInt(HELP.length)], 400, 1));
                play(level, player, SoundEvents.WITCH_DRINK, 1);
                return 300;
            }
            ThrownPotion bottle = new ThrownPotion(level, player);
            bottle.setItem(PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION), HARM[player.getRandom().nextInt(HARM.length)]));
            bottle.shootFromRotation(player, player.getXRot(), player.getYRot(), -10, 0.9F, 1);
            level.addFreshEntity(bottle);
            play(level, player, SoundEvents.SPLASH_POTION_THROW, 0.7F);
            return cooldown();
        }
    }

    /** Mutant Piglin: heavy blade whose golden echo flies out and comes back. */
    public static class GildedCleaver extends Trophy {
        public GildedCleaver() { super(750, 50, 11, 1); }

        @Override
        protected int activate(ServerLevel level, Player player, ItemStack stack) {
            ThrownCleaver cleaver = new ThrownCleaver(level, player, 9);
            Vec3 look = player.getLookAngle(), from = player.getEyePosition().add(look.scale(0.8));
            cleaver.setPos(from.x, from.y - 0.3, from.z);
            cleaver.setDeltaMovement(look.scale(1.25));
            level.addFreshEntity(cleaver);
            play(level, player, SoundEvents.TRIDENT_THROW, 0.6F);
            return cooldown();
        }

        @Override
        public boolean canDisableShield(ItemStack stack, ItemStack shield, LivingEntity entity, LivingEntity attacker) { return true; }
    }

    /** Mutant Ghast: spits a fireball that spares the scenery; sneak to wail everyone away. */
    public static class WailingHeart extends Trophy {
        public WailingHeart() { super(260, 45, 0, 0); }

        @Override
        protected int activate(ServerLevel level, Player player, ItemStack stack) {
            Vec3 look = player.getLookAngle(), mouth = player.getEyePosition().add(look);
            if (player.isShiftKeyDown()) {
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(8), x -> x != player && player.canAttack(x) && !player.isAlliedTo(x) && !(x instanceof Player other && !player.canHarmPlayer(other)))) {
                    if (!player.hasLineOfSight(e)) continue;
                    MutantMob.push(e, e.position().subtract(player.position()), 1.8, 0.5);
                    e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 160, 1), player);
                }
                level.sendParticles(ParticleTypes.SONIC_BOOM, mouth.x, mouth.y, mouth.z, 1, 0, 0, 0, 0);
                play(level, player, SoundEvents.GHAST_SCREAM, 0.5F);
                return 120;
            }
            LargeFireball ball = new LargeFireball(level, player, look.x, look.y, look.z, 2) {
                @Override
                protected void onHit(HitResult result) {
                    if (level().isClientSide || isRemoved()) return;
                    if (result instanceof EntityHitResult hit) onHitEntity(hit);
                    level().explode(this, getX(), getY(), getZ(), 2.4F, Level.ExplosionInteraction.NONE);
                    discard();
                }
            };
            ball.setPos(mouth.add(0, -0.4, 0));
            level.addFreshEntity(ball);
            play(level, player, SoundEvents.GHAST_SHOOT, 0.7F);
            return cooldown();
        }
    }

    /** Mutant Guardian: a piercing beam; sneak for a diver's blessing that also lifts mining fatigue. */
    public static class AbyssalEye extends Trophy {
        public AbyssalEye() { super(320, 36, 0, 0); }

        @Override
        protected int activate(ServerLevel level, Player player, ItemStack stack) {
            if (player.isShiftKeyDown()) {
                player.removeEffect(MobEffects.DIG_SLOWDOWN);
                for (MobEffect effect : new MobEffect[]{MobEffects.WATER_BREATHING, MobEffects.NIGHT_VISION, MobEffects.DOLPHINS_GRACE}) player.addEffect(new MobEffectInstance(effect, 1200));
                play(level, player, SoundEvents.CONDUIT_ACTIVATE, 1);
                return 400;
            }
            Vec3 from = player.getEyePosition().add(0, -0.25, 0), look = player.getLookAngle();
            Vec3 end = MutantGuardian.beam(player, from, look, 28, e -> e != player && e.isAlive() && !player.isAlliedTo(e), e -> e.hurt(level.damageSources().indirectMagic(player, player), 9));
            double length = end.subtract(from).length();
            for (double d = 1; d < length; d += 0.4) {
                Vec3 at = from.add(look.scale(d));
                level.sendParticles(ParticleTypes.GLOW, at.x, at.y, at.z, 1, 0.02, 0.02, 0.02, 0);
            }
            play(level, player, SoundEvents.GUARDIAN_ATTACK, 1.6F);
            return cooldown();
        }
    }

    /** Mutant Stray: every arrow chills and pierces; sneak to send ice spikes along the ground. */
    public static class GlacialBow extends BowItem {
        public GlacialBow() { super(new Properties().durability(700).rarity(Rarity.RARE)); }

        @Override
        public AbstractArrow customArrow(AbstractArrow arrow) {
            if (arrow instanceof Arrow tipped) tipped.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 2));
            arrow.setPierceLevel((byte) (arrow.getPierceLevel() + 1));
            arrow.setBaseDamage(arrow.getBaseDamage() + 1);
            return arrow;
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            if (!player.isShiftKeyDown()) return super.use(level, player, hand);
            ItemStack stack = player.getItemInHand(hand);
            if (level instanceof ServerLevel server) {
                IceSpike.line(server, player, player.position().add(Vec3.directionFromRotation(0, player.getYRot()).scale(1.6)), player.getYRot(), 14, 8);
                play(level, player, SoundEvents.PLAYER_HURT_FREEZE, 0.6F);
                player.getCooldowns().addCooldown(this, 80);
                stack.hurtAndBreak(2, player, p -> p.broadcastBreakEvent(hand));
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }

        @Override
        public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lines, TooltipFlag flag) {
            lines.add(Component.translatable(getDescriptionId() + ".tooltip").withStyle(ChatFormatting.GRAY));
        }
    }
}
