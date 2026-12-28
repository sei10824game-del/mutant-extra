package io.github.mutantextra.entity;

import org.jetbrains.annotations.Nullable;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraftforge.event.ForgeEventFactory;
import io.github.mutantextra.item.MutantItems;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.AreaEffectCloud;
import java.util.Map;
import java.util.function.BiConsumer;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.animal.Chicken;
import io.github.mutantextra.MutantExtra;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

import static java.util.Map.entry;

/** The small missiles: guardian spines, scalding tears, silverfish scales, rift orbs, magma bombs, exploding eggs, quills, charged wool, bee stings, honey, carrots, emeralds, anvils and whatever raiders throw. None of them cares about water. */
public class Shard extends Projectile {
    private static final double LOB_GRAVITY = 0.05;

    private record Kind(float damage, double gravity, int life, ParticleOptions trail, ParticleOptions burst, SoundEvent sound, @Nullable BiConsumer<Shard, LivingEntity> effect) {
        Kind(float damage, double gravity, int life, ParticleOptions trail, ParticleOptions burst, SoundEvent sound) { this(damage, gravity, life, trail, burst, sound, null); }
    }

    private static final Kind SPINE = new Kind(7, 0.006, 30, ParticleTypes.CRIT, ParticleTypes.CRIT, SoundEvents.TRIDENT_HIT_GROUND), TEAR = new Kind(5, 0.04, 100, ParticleTypes.CLOUD, ParticleTypes.CLOUD, SoundEvents.FIRE_EXTINGUISH),
            SCALE = new Kind(6, 0.02, 40, ParticleTypes.CRIT, ParticleTypes.CRIT, SoundEvents.DEEPSLATE_TILES_HIT), ORB = new Kind(6, 0, 60, ParticleTypes.PORTAL, ParticleTypes.REVERSE_PORTAL, SoundEvents.CHORUS_FRUIT_TELEPORT),
            BOMB = new Kind(7, LOB_GRAVITY, 120, ParticleTypes.FLAME, ParticleTypes.LAVA, SoundEvents.GENERIC_EXPLODE), EGG = new Kind(7, LOB_GRAVITY, 120, ParticleTypes.SMOKE, ParticleTypes.EXPLOSION, SoundEvents.GENERIC_EXPLODE),
            WOOL = new Kind(4, LOB_GRAVITY, 120, ParticleTypes.ELECTRIC_SPARK, ParticleTypes.CLOUD, SoundEvents.WOOL_BREAK), HONEY = new Kind(3, LOB_GRAVITY, 120, ParticleTypes.DRIPPING_HONEY, ParticleTypes.LANDING_HONEY, SoundEvents.HONEY_BLOCK_PLACE),
            EMERALD = new Kind(5, 0.01, 40, ParticleTypes.HAPPY_VILLAGER, ParticleTypes.HAPPY_VILLAGER, SoundEvents.AMETHYST_BLOCK_HIT), ANVIL = new Kind(11, LOB_GRAVITY, 120, ParticleTypes.CRIT, ParticleTypes.POOF, SoundEvents.ANVIL_LAND),
            HATCHET = new Kind(8, 0.02, 60, ParticleTypes.CRIT, ParticleTypes.CRIT, SoundEvents.TRIDENT_HIT_GROUND), BOLT = new Kind(16, 0.005, 40, ParticleTypes.CRIT, ParticleTypes.CLOUD, SoundEvents.ANVIL_LAND),
            QUARREL = new Kind(5, 0.02, 60, ParticleTypes.CRIT, ParticleTypes.CRIT, SoundEvents.ARROW_HIT), ROCKET = new Kind(9, LOB_GRAVITY, 120, ParticleTypes.FIREWORK, ParticleTypes.FIREWORK, SoundEvents.FIREWORK_ROCKET_LARGE_BLAST),
            BOULDER = new Kind(12, LOB_GRAVITY, 120, ParticleTypes.POOF, ParticleTypes.POOF, SoundEvents.GRAVEL_BREAK),
            LAVA_GLOB = new Kind(7, LOB_GRAVITY, 120, ParticleTypes.LAVA, ParticleTypes.LAVA, SoundEvents.LAVA_EXTINGUISH),
            ICE_BOULDER = new Kind(9, LOB_GRAVITY, 120, ParticleTypes.SNOWFLAKE, ParticleTypes.SNOWFLAKE, SoundEvents.GLASS_BREAK, (s, e) -> {
                if (e.canFreeze()) e.setTicksFrozen(e.getTicksRequiredToFreeze() + 100);
            }),
            BAMBOO_JAVELIN = new Kind(7, 0.02, 60, ParticleTypes.CRIT, ParticleTypes.CRIT, SoundEvents.BAMBOO_BREAK, (s, e) -> e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 2))),
            FOXFIRE = new Kind(5, 0, 90, ParticleTypes.SOUL_FIRE_FLAME, ParticleTypes.SOUL_FIRE_FLAME, SoundEvents.FIRE_EXTINGUISH, (s, e) -> e.setSecondsOnFire(4)),
            INK_BOMB = new Kind(5, LOB_GRAVITY, 120, ParticleTypes.SQUID_INK, ParticleTypes.SQUID_INK, SoundEvents.SLIME_ATTACK, (s, e) -> e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 100))),
            GLOW_ORB = new Kind(4, 0, 100, ParticleTypes.GLOW, ParticleTypes.GLOW, SoundEvents.AMETHYST_BLOCK_HIT, (s, e) -> e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100))),
            PUFFER_SPINE = new Kind(4, 0.01, 50, ParticleTypes.CRIT, ParticleTypes.CRIT, SoundEvents.PUFFER_FISH_STING, (s, e) -> e.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1))),
            THROWN_SCUTE = new Kind(6, 0.012, 50, ParticleTypes.CRIT, ParticleTypes.CRIT, SoundEvents.SHIELD_BLOCK),
            COD_DART = new Kind(5, 0, 90, ParticleTypes.BUBBLE, ParticleTypes.BUBBLE_POP, SoundEvents.COD_FLOP),
            CORAL_THORN = new Kind(4, 0.01, 50, ParticleTypes.CRIT, ParticleTypes.CRIT, SoundEvents.TRIDENT_HIT),
            BUBBLE = new Kind(4, 0, 110, ParticleTypes.BUBBLE_POP, ParticleTypes.BUBBLE_POP, SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, (s, e) -> { e.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 35, 1)); e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 70, 3)); }),
            JELLY_GLOB = new Kind(4, LOB_GRAVITY, 120, ParticleTypes.ITEM_SLIME, ParticleTypes.ITEM_SLIME, SoundEvents.SLIME_BLOCK_BREAK, (s, e) -> e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 3))),
            CRATE = new Kind(8, LOB_GRAVITY, 120, ParticleTypes.CRIT, ParticleTypes.POOF, SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR),
            RIB = new Kind(5, 0.01, 50, ParticleTypes.ELECTRIC_SPARK, ParticleTypes.ELECTRIC_SPARK, SoundEvents.SKELETON_HURT),
            HORSE_HEAD = new Kind(9, 0, 100, ParticleTypes.ITEM_SLIME, ParticleTypes.ITEM_SLIME, SoundEvents.ZOMBIE_HORSE_HURT, (s, e) -> e.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 1))),
            SAND_SPIT = new Kind(6, LOB_GRAVITY, 120, ParticleTypes.SPIT, ParticleTypes.SPIT, SoundEvents.SLIME_ATTACK, (s, e) -> { e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 50)); e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1)); }),
            LLAMA_SPIT = new Kind(4, 0.02, 50, ParticleTypes.SPIT, ParticleTypes.SPIT, SoundEvents.SLIME_ATTACK, (s, e) -> e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60))),
            DYE_BOMB = new Kind(6, LOB_GRAVITY, 120, ParticleTypes.ENTITY_EFFECT, ParticleTypes.WAX_ON, SoundEvents.SLIME_BLOCK_BREAK, (s, e) -> { switch (e.getRandom().nextInt(3)) { case 0 -> e.setSecondsOnFire(4); case 1 -> e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 2)); default -> e.addEffect(new MobEffectInstance(MobEffects.POISON, 100)); } }),
            FLASK = new Kind(5, LOB_GRAVITY, 120, ParticleTypes.WITCH, ParticleTypes.WITCH, SoundEvents.SPLASH_POTION_BREAK, (s, e) -> e.addEffect(switch (e.getRandom().nextInt(4)) { case 0 -> new MobEffectInstance(MobEffects.POISON, 140, 1); case 1 -> new MobEffectInstance(MobEffects.WEAKNESS, 200); case 2 -> new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 160, 2); default -> new MobEffectInstance(MobEffects.WITHER, 100, 1); })),
            HAIRBALL = new Kind(5, LOB_GRAVITY, 120, ParticleTypes.SPIT, ParticleTypes.POOF, SoundEvents.SLIME_ATTACK, (s, e) -> { e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 3)); e.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 140)); }),
            PLUME = new Kind(4, 0.01, 50, ParticleTypes.CRIT, ParticleTypes.CRIT, SoundEvents.ARROW_HIT),
            BATLING = new Kind(4, 0, 110, ParticleTypes.SMOKE, ParticleTypes.POOF, SoundEvents.BAT_DEATH),
            TOADSTOOL_BOMB = new Kind(7, LOB_GRAVITY, 120, ParticleTypes.CRIMSON_SPORE, ParticleTypes.POOF, SoundEvents.FUNGUS_BREAK, (s, e) -> e.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 160))),
            TREASURE = new Kind(8, LOB_GRAVITY, 120, ParticleTypes.END_ROD, ParticleTypes.POOF, SoundEvents.CHEST_CLOSE),
            REFRAIN = new Kind(4, 0, 110, ParticleTypes.GLOW, ParticleTypes.GLOW, SoundEvents.AMETHYST_BLOCK_HIT),
            CLOD = new Kind(9, LOB_GRAVITY, 120, ParticleTypes.POOF, ParticleTypes.POOF, SoundEvents.ROOTED_DIRT_BREAK, (s, e) -> e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1))),
            VENOM = new Kind(4, 0.015, 60, ParticleTypes.ITEM_SLIME, ParticleTypes.ITEM_SLIME, SoundEvents.SLIME_BLOCK_BREAK, (s, e) -> MutantCaveSpider.envenom(e, s.getOwner())),
            VENOM_QUILL = new Kind(4, 0.01, 40, ParticleTypes.CRIT, ParticleTypes.CRIT, SoundEvents.ARROW_HIT, (s, e) -> MutantCaveSpider.envenom(e, s.getOwner())),
            GHOST_BLADE = new Kind(5, 0, 90, ParticleTypes.CRIMSON_SPORE, ParticleTypes.CRIT, SoundEvents.TRIDENT_HIT),
            STAR_ARROW = new Kind(5, 0.012, 60, ParticleTypes.ENCHANTED_HIT, ParticleTypes.ENCHANTED_HIT, SoundEvents.ARROW_HIT),
            UPROOTED_TREE = new Kind(16, LOB_GRAVITY, 140, ParticleTypes.CAMPFIRE_COSY_SMOKE, ParticleTypes.EXPLOSION, SoundEvents.GENERIC_EXPLODE, (s, e) -> e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2))),
            PRISM = new Kind(6, 0, 130, ParticleTypes.WITCH, ParticleTypes.ENCHANTED_HIT, SoundEvents.AMETHYST_CLUSTER_BREAK),
            LOST_SOUL = new Kind(7, 0, 120, ParticleTypes.SCULK_SOUL, ParticleTypes.SCULK_SOUL, SoundEvents.SOUL_ESCAPE, (s, e) -> e.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100))),
            SOUL_SKULL = new Kind(9, 0, 120, ParticleTypes.SMOKE, ParticleTypes.SOUL_FIRE_FLAME, SoundEvents.WITHER_BREAK_BLOCK, (s, e) -> e.addEffect(new MobEffectInstance(MobEffects.WITHER, 160, 1))),
            DRAGON_FIRE = new Kind(11, LOB_GRAVITY, 140, ParticleTypes.DRAGON_BREATH, ParticleTypes.DRAGON_BREATH, SoundEvents.DRAGON_FIREBALL_EXPLODE, (s, e) -> MutantMob.push(e, e.position().subtract(s.position()), 0.5, 0.3)),
            BONE_ARROW = new Kind(6, 0.012, 60, ParticleTypes.CRIT, ParticleTypes.CRIT, SoundEvents.ARROW_HIT),
            HOLY_ORB = new Kind(16, LOB_GRAVITY, 120, ParticleTypes.END_ROD, ParticleTypes.EXPLOSION, SoundEvents.GENERIC_EXPLODE),
            STINGER = new Kind(4, 0.01, 40, ParticleTypes.CRIT, ParticleTypes.CRIT, SoundEvents.BEE_STING), CARROT = new Kind(6, 0.03, 60, ParticleTypes.CRIT, ParticleTypes.CRIT, SoundEvents.CROP_BREAK), FEATHER = new Kind(5, 0.01, 30, ParticleTypes.CRIT, ParticleTypes.CLOUD, SoundEvents.WOOL_HIT);

    @Nullable
    private LivingEntity prey;
    private double pace;

    public Shard(EntityType<? extends Shard> type, Level level) { super(type, level); }

    public Shard(EntityType<? extends Shard> type, Level level, LivingEntity owner) {
        this(type, level);
        setOwner(owner);
    }

    private static final Map<EntityType<?>, Kind> KINDS = Map.ofEntries(entry(MutantExtra.SPINE.get(), SPINE), entry(MutantExtra.HOLY_ORB.get(), HOLY_ORB), entry(MutantExtra.BONE_ARROW.get(), BONE_ARROW), entry(MutantExtra.DRAGON_FIRE.get(), DRAGON_FIRE), entry(MutantExtra.SOUL_SKULL.get(), SOUL_SKULL), entry(MutantExtra.LOST_SOUL.get(), LOST_SOUL), entry(MutantExtra.PRISM.get(), PRISM), entry(MutantExtra.UPROOTED_TREE.get(), UPROOTED_TREE), entry(MutantExtra.STAR_ARROW.get(), STAR_ARROW), entry(MutantExtra.GHOST_BLADE.get(), GHOST_BLADE), entry(MutantExtra.VENOM_QUILL.get(), VENOM_QUILL), entry(MutantExtra.VENOM.get(), VENOM), entry(MutantExtra.CLOD.get(), CLOD), entry(MutantExtra.REFRAIN.get(), REFRAIN), entry(MutantExtra.TREASURE.get(), TREASURE), entry(MutantExtra.TOADSTOOL_BOMB.get(), TOADSTOOL_BOMB), entry(MutantExtra.BATLING.get(), BATLING), entry(MutantExtra.PLUME.get(), PLUME), entry(MutantExtra.HAIRBALL.get(), HAIRBALL), entry(MutantExtra.FLASK.get(), FLASK), entry(MutantExtra.DYE_BOMB.get(), DYE_BOMB), entry(MutantExtra.LLAMA_SPIT.get(), LLAMA_SPIT), entry(MutantExtra.SAND_SPIT.get(), SAND_SPIT), entry(MutantExtra.HORSE_HEAD.get(), HORSE_HEAD), entry(MutantExtra.RIB.get(), RIB), entry(MutantExtra.CRATE.get(), CRATE), entry(MutantExtra.JELLY_GLOB.get(), JELLY_GLOB), entry(MutantExtra.BUBBLE.get(), BUBBLE), entry(MutantExtra.CORAL_THORN.get(), CORAL_THORN), entry(MutantExtra.COD_DART.get(), COD_DART), entry(MutantExtra.THROWN_SCUTE.get(), THROWN_SCUTE), entry(MutantExtra.PUFFER_SPINE.get(), PUFFER_SPINE), entry(MutantExtra.GLOW_ORB.get(), GLOW_ORB), entry(MutantExtra.INK_BOMB.get(), INK_BOMB), entry(MutantExtra.FOXFIRE.get(), FOXFIRE), entry(MutantExtra.BAMBOO_JAVELIN.get(), BAMBOO_JAVELIN), entry(MutantExtra.ICE_BOULDER.get(), ICE_BOULDER), entry(MutantExtra.LAVA_GLOB.get(), LAVA_GLOB), entry(MutantExtra.EMERALD.get(), EMERALD), entry(MutantExtra.ANVIL.get(), ANVIL), entry(MutantExtra.HATCHET.get(), HATCHET), entry(MutantExtra.BALLISTA_BOLT.get(), BOLT), entry(MutantExtra.QUARREL.get(), QUARREL), entry(MutantExtra.ROCKET.get(), ROCKET), entry(MutantExtra.BOULDER.get(), BOULDER), entry(MutantExtra.TEAR.get(), TEAR), entry(MutantExtra.SCALE.get(), SCALE), entry(MutantExtra.RIFT_ORB.get(), ORB),
            entry(MutantExtra.MAGMA_BOMB.get(), BOMB), entry(MutantExtra.EGG.get(), EGG), entry(MutantExtra.WOOL_BALL.get(), WOOL), entry(MutantExtra.FEATHER.get(), FEATHER), entry(MutantExtra.HONEY.get(), HONEY), entry(MutantExtra.STINGER.get(), STINGER), entry(MutantExtra.CARROT.get(), CARROT));

    private Kind kind() { return KINDS.get(getType()); }

    /** Throws one that bursts, in an arc that ends at {@code to} after {@code flight} ticks. */
    public static void lob(EntityType<Shard> type, LivingEntity owner, Vec3 from, Vec3 to, int flight) {
        Shard shard = new Shard(type, owner.level(), owner);
        shard.setPos(from);
        Vec3 d = to.subtract(from);
        shard.setDeltaMovement(d.x / flight, d.y / flight + LOB_GRAVITY * (flight - 1) / 2, d.z / flight);
        owner.level().addFreshEntity(shard);
    }

    /** Bends its way towards somebody. */
    public Shard chase(@Nullable LivingEntity prey) {
        this.prey = prey;
        return this;
    }

    private static boolean bursts(Kind kind) { return kind.gravity == LOB_GRAVITY; }

    @Override
    protected void defineSynchedData() {}

    @Override
    public void tick() {
        super.tick();
        HitResult result = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (!level().isClientSide && result.getType() != HitResult.Type.MISS) onHit(result);
        if (isRemoved()) return;
        setPos(position().add(getDeltaMovement()));
        updateRotation();
        Kind kind = kind();
        setDeltaMovement(getDeltaMovement().add(0, -kind.gravity, 0));
        if (prey != null && prey.isAlive() && tickCount > 5) {
            if (pace == 0) pace = getDeltaMovement().length(); // turning around costs speed: without this it would never get back up to it
            setDeltaMovement(getDeltaMovement().lerp(prey.getBoundingBox().getCenter().subtract(position()).normalize().scale(pace), 0.16));
            hasImpulse = true;
        }
        if (level().isClientSide) level().addParticle(kind == SPINE && isInWater() ? ParticleTypes.BUBBLE : kind.trail, getX(), getY(), getZ(), 0, 0, 0);
        else if (tickCount > kind.life) discard();
    }

    @Override
    protected boolean canHitEntity(Entity e) { return super.canHitEntity(e) && !(getOwner() instanceof MutantMob m && !m.canStrike(e)) && !(getOwner() instanceof Player player && e instanceof LivingEntity l && !MutantItems.mayHarm(player, l)); }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        Kind kind = kind();
        if (bursts(kind)) return;
        LivingEntity owner = getOwner() instanceof LivingEntity l ? l : null;
        if (!result.getEntity().hurt(damageSources().mobProjectile(this, owner), kind.damage) || !(result.getEntity() instanceof LivingEntity e)) return;
        if (kind == TEAR) e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120), owner);
        else if (kind == ORB) displace(e);
        else {
            if (kind == BOLT) e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 4), owner); // nailed to the spot
            if (kind.effect != null) kind.effect.accept(this, e);
            if (kind == STINGER) e.addEffect(new MobEffectInstance(MobEffects.POISON, 100), owner);
            MutantMob.push(e, getDeltaMovement(), 0.6, 0.1);
        }
    }

    /** Like a bite of chorus fruit. Bosses stay where they are. */
    private void displace(LivingEntity e) {
        if (!e.canChangeDimensions() || !e.isAlive()) return;
        for (int i = 0; i < 16; i++) if (MutantEndermite.teleport(e, e.position().add((random.nextDouble() - 0.5) * 16, random.nextInt(9) - 4, (random.nextDouble() - 0.5) * 16))) return;
    }

    /** Stays on the ground for a while, and so does everybody who steps into it. */
    private void puddle() {
        AreaEffectCloud honey = new AreaEffectCloud(level(), getX(), getY(), getZ());
        if (getOwner() instanceof LivingEntity owner) honey.setOwner(owner);
        honey.setRadius(1.9F);
        honey.setDuration(100);
        honey.setWaitTime(0);
        honey.setParticle(ParticleTypes.LANDING_HONEY);
        honey.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 3));
        level().addFreshEntity(honey);
    }

    /** The usual odds of a thrown egg. */
    private void hatch() {
        Chicken chick = EntityType.CHICKEN.create(level());
        if (chick == null) return;
        chick.setAge(-24000);
        chick.moveTo(getX(), getY(), getZ(), getYRot(), 0);
        level().addFreshEntity(chick);
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        Kind kind = kind();
        if (bursts(kind)) {
            Entity owner = getOwner();
            for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(1.5), x -> x != owner && canHitEntity(x))) {
                if (!e.hurt(damageSources().mobProjectile(this, owner instanceof LivingEntity l ? l : null), kind.damage)) continue;
                if (kind.effect != null) kind.effect.accept(this, e);
                else if (kind == BOMB || kind == LAVA_GLOB) e.setSecondsOnFire(4);
                else if (kind == EGG || kind == ANVIL || kind == ROCKET || kind == BOULDER) MutantMob.push(e, e.position().subtract(position()), 0.7, 0.35);
                else e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 3)); // tangled up
            }
            if (kind == HONEY) puddle();
            if (kind == DRAGON_FIRE && owner instanceof MutantEnderDragon dragon) MutantEnderDragon.cloud(level(), position(), dragon);
            if (kind == LAVA_GLOB && !level().isClientSide && level().getBlockState(blockPosition()).isAir() && ForgeEventFactory.getMobGriefingEvent(level(), owner)) level().setBlockAndUpdate(blockPosition(), BaseFireBlock.getState(level(), blockPosition()));
            if (kind == EGG && random.nextInt(8) == 0) hatch();
        }
        if (level() instanceof ServerLevel server) server.sendParticles(kind.burst, getX(), getY(), getZ(), kind == BOMB || kind == ORB || kind == WOOL ? 14 : kind == ROCKET || kind == BOULDER ? 40 : kind == EGG ? 1 : 5, 0.15, 0.1, 0.15, 0.03);
        playSound(kind.sound, 0.4F, 1.6F);
        discard();
    }
}
