package io.github.mutantextra.item;

import io.github.mutantextra.entity.Brood;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.animal.IronGolem;
import io.github.mutantextra.entity.Fangs;
import io.github.mutantextra.entity.Stampede;
import net.minecraft.world.effect.MobEffectCategory;
import io.github.mutantextra.entity.MutantWolf;
import io.github.mutantextra.entity.MutantChicken;
import io.github.mutantextra.entity.MutantSheep;
import net.minecraft.world.entity.OwnableEntity;
import io.github.mutantextra.MutantExtra;
import io.github.mutantextra.entity.Shard;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.ForgeEventFactory;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import io.github.mutantextra.entity.Spike;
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

    /** Trophies spare friends and pets. */
    public static boolean mayHarm(Player player, LivingEntity e) { return e != player && player.canAttack(e) && !player.isAlliedTo(e) && !(e instanceof Player other && !player.canHarmPlayer(other)) && !(e instanceof OwnableEntity pet && player.getUUID().equals(pet.getOwnerUUID())); }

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
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(8), x -> mayHarm(player, x))) {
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
                Spike.line(MutantExtra.ICE_SPIKE.get(), server, player, player.position().add(Vec3.directionFromRotation(0, player.getYRot()).scale(1.6)), player.getYRot(), 14, 8);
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

    /** Mutant Silverfish: a pickaxe that eats three by three blocks, one by one while sneaking; use it to fling stone scales. */
    public static class Stonegnawer extends PickaxeItem {
        private static boolean gnawing; // breaking a neighbour ends up in mineBlock again

        public Stonegnawer() { super(Tiers.DIAMOND, 1, -2.8F, new Properties().durability(1400).rarity(Rarity.RARE)); }

        @Override
        public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity user) {
            super.mineBlock(stack, level, state, pos, user);
            float hardness = state.getDestroySpeed(level, pos);
            if (gnawing || !(user instanceof ServerPlayer player) || player.isShiftKeyDown() || hardness <= 0 || !stack.isCorrectToolForDrops(state)) return true;
            Direction.Axis axis = Direction.getNearest(player.getLookAngle().x, player.getLookAngle().y, player.getLookAngle().z).getAxis();
            gnawing = true;
            try {
                for (BlockPos p : BlockPos.betweenClosed(pos.offset(axis == Direction.Axis.X ? 0 : -1, axis == Direction.Axis.Y ? 0 : -1, axis == Direction.Axis.Z ? 0 : -1),
                        pos.offset(axis == Direction.Axis.X ? 0 : 1, axis == Direction.Axis.Y ? 0 : 1, axis == Direction.Axis.Z ? 0 : 1))) {
                    BlockState other = level.getBlockState(p);
                    float speed = other.getDestroySpeed(level, p);
                    // nothing much harder than the block the player worked on, so stone cannot be used to skip obsidian
                    if (!p.equals(pos) && !stack.isEmpty() && speed > 0 && speed <= hardness + 1.5F && stack.isCorrectToolForDrops(other)) player.gameMode.destroyBlock(p.immutable());
                }
            } finally {
                gnawing = false;
            }
            return true;
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (!level.isClientSide) {
                for (int i = -2; i <= 2; i++) shoot(MutantExtra.SCALE.get(), level, player, i * 9, 1.8F);
                play(level, player, SoundEvents.DEEPSLATE_TILES_BREAK, 1);
                player.getCooldowns().addCooldown(this, 30);
                stack.hurtAndBreak(2, player, p -> p.broadcastBreakEvent(hand));
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }

        @Override
        public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lines, TooltipFlag flag) {
            lines.add(Component.translatable(getDescriptionId() + ".tooltip").withStyle(ChatFormatting.GRAY));
        }
    }

    private static void shoot(EntityType<Shard> type, Level level, Player player, float yaw, float speed) {
        Shard shard = new Shard(type, level, player);
        shard.setPos(player.getEyePosition().add(0, -0.3, 0));
        shard.shootFromRotation(player, player.getXRot(), player.getYRot() + yaw, 0, speed, 0.5F);
        level.addFreshEntity(shard);
    }

    /** Mutant Endermite: step through space and cut whatever stood in between; sneak to send others away instead. */
    public static class RiftScythe extends Trophy {
        private static final double RANGE = 10;

        public RiftScythe() { super(500, 40, 9, 1.4); }

        @Override
        protected int activate(ServerLevel level, Player player, ItemStack stack) {
            if (player.isShiftKeyDown()) {
                shoot(MutantExtra.RIFT_ORB.get(), level, player, 0, 1.5F);
                play(level, player, SoundEvents.SHULKER_SHOOT, 0.8F);
                return 60;
            }
            Vec3 from = player.position(), eye = player.getEyePosition(), look = player.getLookAngle();
            double reach = MutantGuardian.beamEnd(player, eye, look, RANGE).distanceTo(eye);
            while (reach > 0.5 && !level.noCollision(player, player.getBoundingBox().move(look.scale(reach)))) reach -= 0.25;
            if (reach <= 0.5) return 10;
            Vec3 to = from.add(look.scale(reach));
            var event = ForgeEventFactory.onEnderTeleport(player, to.x, to.y, to.z);
            if (event.isCanceled()) return 10;
            MutantGuardian.beam(player, eye, look, reach, e -> e != player && e.isAlive() && !player.isAlliedTo(e), e -> e.hurt(level.damageSources().playerAttack(player), 9));
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, from.x, from.y + 1, from.z, 40, 0.3, 0.6, 0.3, 0.05);
            player.stopRiding();
            player.teleportTo(event.getTargetX(), event.getTargetY(), event.getTargetZ());
            player.resetFallDistance();
            play(level, player, SoundEvents.ENDERMAN_TELEPORT, 1.3F);
            return cooldown();
        }
    }

    /** Mutant Magma Cube: punch the ground and it answers in a line; sneak to erupt in every direction. */
    public static class VolcanicGauntlet extends Trophy {
        public VolcanicGauntlet() { super(420, 50, 8, 1.2); }

        @Override
        protected int activate(ServerLevel level, Player player, ItemStack stack) {
            Vec3 at = player.position();
            if (player.isShiftKeyDown()) {
                for (int i = 0; i < 12; i++) Shard.lob(MutantExtra.MAGMA_BOMB.get(), player, at.add(0, 2, 0), at.add(new Vec3(3 + i % 3 * 1.8, 0, 0).yRot(i * Mth.TWO_PI / 12)), 26);
                player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 200));
                play(level, player, SoundEvents.FIRECHARGE_USE, 0.5F);
                return 200;
            }
            Spike.line(MutantExtra.MAGMA_SPIKE.get(), level, player, at.add(Vec3.directionFromRotation(0, player.getYRot()).scale(1.6)), player.getYRot(), 12, 9);
            play(level, player, SoundEvents.GENERIC_EXPLODE, 1.4F);
            return cooldown();
        }

        @Override
        public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
            target.setSecondsOnFire(5);
            return super.hurtEnemy(stack, target, attacker);
        }
    }

    /** Mutant Wolf: a tearing leap; sneak to call a pack that fights for you. */
    public static class AlphaFang extends Trophy {
        public AlphaFang() { super(480, 30, 8, 1.7); }

        @Override
        protected void activateBoth(Player player) {
            Vec3 look = player.getLookAngle();
            if (!player.isShiftKeyDown()) player.setDeltaMovement(look.x * 1.5, Math.max(0.28, look.y * 0.9), look.z * 1.5);
        }

        @Override
        protected int activate(ServerLevel level, Player player, ItemStack stack) {
            if (player.isShiftKeyDown()) {
                MutantWolf.callPack(player, player, 3);
                play(level, player, SoundEvents.WOLF_HOWL, 0.8F);
                return 1200;
            }
            Vec3 look = player.getLookAngle();
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().expandTowards(look.scale(5)).inflate(0.7), x -> mayHarm(player, x) && player.hasLineOfSight(x))) {
                if (e.hurt(level.damageSources().playerAttack(player), 9)) e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 2), player);
            }
            play(level, player, SoundEvents.PHANTOM_BITE, 0.8F);
            return cooldown();
        }
    }

    /** Mutant Chicken: a gust that carries you up and everyone else away; sneak to throw a clutch of exploding eggs. */
    public static class GaleWing extends Trophy {
        public GaleWing() { super(320, 80, 0, 0); }

        @Override
        protected void activateBoth(Player player) {
            if (!player.isShiftKeyDown()) player.setDeltaMovement(player.getDeltaMovement().multiply(1, 0, 1).add(0, 0.95, 0));
        }

        @Override
        protected int activate(ServerLevel level, Player player, ItemStack stack) {
            if (player.isShiftKeyDown()) {
                for (int i = -2; i <= 2; i++) shoot(MutantExtra.EGG.get(), level, player, i * 8, 1.1F);
                play(level, player, SoundEvents.CHICKEN_EGG, 0.6F);
                return 60;
            }
            MutantChicken.gust(player, player.getLookAngle(), 8, e -> mayHarm(player, e));
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 80));
            play(level, player, SoundEvents.ENDER_DRAGON_FLAP, 1.2F);
            return cooldown();
        }
    }

    /** Mutant Sheep: lightning that jumps from the one you look at to those around; sneak to wrap yourself in wool. */
    public static class ThunderHorn extends Trophy {
        public ThunderHorn() { super(320, 45, 0, 0); }

        @Override
        protected int activate(ServerLevel level, Player player, ItemStack stack) {
            if (player.isShiftKeyDown()) {
                player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 600, 1));
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 120));
                play(level, player, SoundEvents.WOOL_PLACE, 0.6F);
                return 600;
            }
            Vec3 eye = player.getEyePosition(), look = player.getLookAngle();
            LivingEntity first = level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(14), x -> mayHarm(player, x) && x.getBoundingBox().getCenter().subtract(eye).normalize().dot(look) > 0.93 && player.hasLineOfSight(x))
                    .stream().min(java.util.Comparator.comparingDouble(player::distanceToSqr)).orElse(null);
            play(level, player, SoundEvents.GOAT_HORN_BREAK, 0.7F);
            if (first == null) return 10;
            MutantSheep.chain(player, eye.add(look.scale(0.8)).add(0, -0.3, 0), first, 5, x -> mayHarm(player, x), x -> x.hurt(level.damageSources().indirectMagic(player, player), 9));
            return cooldown();
        }
    }

    /** Mutant Cow: a herd that runs down whatever is in front of you; sneak for a gulp of milk that only undoes what is bad for you. */
    public static class StampedeBell extends Trophy {
        public StampedeBell() { super(300, 160, 0, 0); }

        @Override
        protected int activate(ServerLevel level, Player player, ItemStack stack) {
            if (player.isShiftKeyDown()) {
                for (MobEffect effect : player.getActiveEffects().stream().map(MobEffectInstance::getEffect).filter(e -> e.getCategory() == MobEffectCategory.HARMFUL).toList()) player.removeEffect(effect);
                player.heal(4);
                play(level, player, SoundEvents.COW_MILK, 0.8F);
                return 200;
            }
            Stampede.call(player, player.getYRot(), 5, 9);
            play(level, player, SoundEvents.BELL_BLOCK, 0.8F);
            play(level, player, SoundEvents.COW_AMBIENT, 0.5F);
            return cooldown();
        }
    }

    /** Mutant Bee: poisons with every stab and throws a fan of stings; sneak to throw honey and lick your fingers. */
    public static class QueensStinger extends Trophy {
        public QueensStinger() { super(420, 30, 6, 2.4); }

        @Override
        protected int activate(ServerLevel level, Player player, ItemStack stack) {
            if (player.isShiftKeyDown()) {
                shoot(MutantExtra.HONEY.get(), level, player, 0, 1);
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1));
                play(level, player, SoundEvents.HONEY_BLOCK_BREAK, 0.7F);
                return 160;
            }
            for (int i = -1; i <= 1; i++) shoot(MutantExtra.STINGER.get(), level, player, i * 7, 2);
            play(level, player, SoundEvents.BEE_STING, 1);
            return cooldown();
        }

        @Override
        public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
            target.addEffect(new MobEffectInstance(MobEffects.POISON, 80), attacker);
            return super.hurtEnemy(stack, target, attacker);
        }
    }

    /** Mutant Rabbit: kicks the one in front of you out of sight, or you across the field if nobody is there; sneak for speed, leaps and luck. */
    public static class LuckyPaw extends Trophy {
        public LuckyPaw() { super(420, 30, 7, 1.6); }

        @Nullable
        private static LivingEntity inReach(Player player) {
            Vec3 look = player.getLookAngle();
            return player.level().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().expandTowards(look.scale(3)).inflate(0.4), e -> mayHarm(player, e) && e.position().subtract(player.position()).dot(look) > 0 && player.hasLineOfSight(e))
                    .stream().min(java.util.Comparator.comparingDouble(player::distanceToSqr)).orElse(null);
        }

        @Override
        protected void activateBoth(Player player) {
            if (player.isShiftKeyDown()) return;
            Vec3 look = player.getLookAngle();
            if (inReach(player) != null) player.setDeltaMovement(look.x * -0.5, 0.3, look.z * -0.5);
            else player.setDeltaMovement(look.x * 1.3, 0.8, look.z * 1.3);
        }

        @Override
        protected int activate(ServerLevel level, Player player, ItemStack stack) {
            if (player.isShiftKeyDown()) {
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 400, 1));
                player.addEffect(new MobEffectInstance(MobEffects.JUMP, 400, 1));
                player.addEffect(new MobEffectInstance(MobEffects.LUCK, 1200));
                play(level, player, SoundEvents.RABBIT_ATTACK, 0.7F);
                return 900;
            }
            LivingEntity victim = inReach(player);
            if (victim != null && victim.hurt(level.damageSources().playerAttack(player), 10)) MutantMob.push(victim, player.getLookAngle(), 2.8, 0.6);
            play(level, player, victim == null ? SoundEvents.RABBIT_JUMP : SoundEvents.PLAYER_ATTACK_KNOCKBACK, 0.6F);
            return cooldown();
        }
    }

    /** Mutant Villager: an anvil on a stick that throws emeralds; sneak to hire a golem for a minute. */
    public static class MastersMaul extends Trophy {
        public MastersMaul() { super(700, 40, 12, 0.9); }

        @Override
        protected int activate(ServerLevel level, Player player, ItemStack stack) {
            if (player.isShiftKeyDown()) {
                IronGolem golem = EntityType.IRON_GOLEM.create(level);
                if (golem == null) return 20;
                golem.setPlayerCreated(true);
                Brood.release(player, golem, player.getLastHurtMob(), 2.2, 0.3);
                play(level, player, SoundEvents.BELL_BLOCK, 0.8F);
                return 1200;
            }
            for (int i = -2; i <= 2; i++) shoot(MutantExtra.EMERALD.get(), level, player, i * 6, 1.9F);
            play(level, player, SoundEvents.AMETHYST_CLUSTER_BREAK, 0.9F);
            return cooldown();
        }

        @Override
        public boolean canDisableShield(ItemStack stack, ItemStack shield, LivingEntity entity, LivingEntity attacker) { return true; }
    }

    /** Mutant Iron Golem: a fist that flies out and comes back, and tosses whoever it punches; sneak to turn to iron. */
    public static class RocketFist extends Trophy {
        public RocketFist() { super(600, 50, 9, 1.4); }

        @Override
        protected int activate(ServerLevel level, Player player, ItemStack stack) {
            if (player.isShiftKeyDown()) {
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 2));
                player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 400, 1));
                play(level, player, SoundEvents.IRON_GOLEM_REPAIR, 0.6F);
                return 600;
            }
            ThrownCleaver fist = new ThrownCleaver(MutantExtra.IRON_FIST.get(), level, player, 11);
            Vec3 look = player.getLookAngle(), from = player.getEyePosition().add(look);
            fist.setPos(from.x, from.y - 0.6, from.z);
            fist.setDeltaMovement(look.scale(1.3));
            level.addFreshEntity(fist);
            play(level, player, SoundEvents.PISTON_EXTEND, 0.6F);
            return cooldown();
        }

        @Override
        public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
            target.setDeltaMovement(target.getDeltaMovement().add(0, 0.45 * (1 - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE)), 0));
            target.hurtMarked = true;
            return super.hurtEnemy(stack, target, attacker);
        }
    }

    /** Mutant Evoker: fangs along the ground; sneak to open a maw under whatever you look at. */
    public static class FangGrimoire extends Trophy {
        public FangGrimoire() { super(350, 60, 0, 0); }

        @Override
        protected int activate(ServerLevel level, Player player, ItemStack stack) {
            if (!player.isShiftKeyDown()) {
                Fangs.lines(player, player.getYRot(), 3, 12, 7);
                play(level, player, SoundEvents.EVOKER_CAST_SPELL, 1);
                return cooldown();
            }
            Vec3 eye = player.getEyePosition(), end = eye.add(player.getLookAngle().scale(18));
            var hit = ProjectileUtil.getEntityHitResult(level, player, eye, end, player.getBoundingBox().expandTowards(end.subtract(eye)).inflate(1), e -> e instanceof LivingEntity l && l.isAlive() && mayHarm(player, l), 0.4F);
            Fangs.maw(player, hit != null && player.hasLineOfSight(hit.getEntity()) ? hit.getEntity().position() : level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getLocation(), 6, 14);
            play(level, player, SoundEvents.EVOKER_PREPARE_WOLOLO, 0.6F);
            return 140;
        }
    }

    /** Mutant Vindicator: finishes off the wounded, breaks shields and comes with three hatchets; sneak to lose your temper. */
    public static class ExecutionersAxe extends Trophy {
        public ExecutionersAxe() { super(750, 50, 13, 0.9); }

        @Override
        protected int activate(ServerLevel level, Player player, ItemStack stack) {
            if (player.isShiftKeyDown()) {
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 200, 1));
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200, 1));
                play(level, player, SoundEvents.VINDICATOR_CELEBRATE, 0.6F);
                return 900;
            }
            for (int i = -1; i <= 1; i++) shoot(MutantExtra.HATCHET.get(), level, player, i * 7, 1.8F);
            play(level, player, SoundEvents.TRIDENT_THROW, 0.7F);
            return cooldown();
        }

        @Override
        public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
            if (target.isAlive() && target.getHealth() < target.getMaxHealth() * 0.35F) {
                target.invulnerableTime = 0;
                target.hurt(attacker instanceof Player player ? target.damageSources().playerAttack(player) : target.damageSources().mobAttack(attacker), 8);
            }
            return super.hurtEnemy(stack, target, attacker);
        }

        @Override
        public boolean canDisableShield(ItemStack stack, ItemStack shield, LivingEntity entity, LivingEntity attacker) { return true; }
    }

    /** Mutant Pillager: a bolt that nails its victim to the spot; sneak for three rockets. */
    public static class SiegeCrossbow extends Trophy {
        public SiegeCrossbow() { super(500, 45, 4, 1.6); }

        @Override
        protected int activate(ServerLevel level, Player player, ItemStack stack) {
            boolean rockets = player.isShiftKeyDown();
            if (rockets) for (int i = -1; i <= 1; i++) shoot(MutantExtra.ROCKET.get(), level, player, i * 9, 1.5F);
            else shoot(MutantExtra.BALLISTA_BOLT.get(), level, player, 0, 3);
            play(level, player, rockets ? SoundEvents.FIREWORK_ROCKET_LAUNCH : SoundEvents.CROSSBOW_SHOOT, 0.7F);
            return rockets ? 140 : cooldown();
        }
    }

    /** Mutant Ravager: digs up a boulder and hurls it; sneak to charge and toss everybody in the way. */
    public static class RavagerHorn extends Trophy {
        public RavagerHorn() { super(650, 60, 10, 1.1); }

        private static Vec3 heading(Player player) { return Vec3.directionFromRotation(0, player.getYRot()); }

        @Override
        protected void activateBoth(Player player) {
            if (player.isShiftKeyDown()) player.setDeltaMovement(heading(player).scale(2).add(0, 0.3, 0));
        }

        @Override
        protected int activate(ServerLevel level, Player player, ItemStack stack) {
            if (!player.isShiftKeyDown()) {
                shoot(MutantExtra.BOULDER.get(), level, player, 0, 1.4F);
                play(level, player, SoundEvents.GRAVEL_BREAK, 0.5F);
                return cooldown();
            }
            Vec3 way = heading(player);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().expandTowards(way.scale(8)).inflate(1, 0.5, 1), x -> mayHarm(player, x) && player.hasLineOfSight(x))) {
                if (e.hurt(level.damageSources().playerAttack(player), 11)) MutantMob.push(e, way, 0.7, 0.9);
            }
            play(level, player, SoundEvents.RAVAGER_ROAR, 0.9F);
            return 160;
        }
    }
}
