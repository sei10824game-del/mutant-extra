package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.IForgeShearable;
import net.minecraftforge.event.ForgeEventFactory;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

/** A living thundercloud. The charged wool soaks up blows until it is shorn or burnt off; grass brings it back. */
public class MutantSheep extends MutantAnimal implements IForgeShearable {
    public static final int BUTT = 0, SPARK = 1, WOOL = 2, STOMP = 3, GRAZE = 4;
    private static final float GRAZE_BREAK_DAMAGE = 12;
    private static final EntityDataAccessor<Boolean> WOOLLY = SynchedEntityData.defineId(MutantSheep.class, EntityDataSerializers.BOOLEAN);

    private float grazeDamage;

    public MutantSheep(EntityType<? extends MutantSheep> type, Level level) {
        super(type, level, Sheep.class, new Attack(22, 12, 0, 2.6), new Attack(40, 110, 0, 13), new Attack(36, 100, 5, 22), new Attack(66, 150, 2, 12), new Attack(60, 200, 0, 40));
    }

    public static AttributeSupplier.Builder attributes() { return stats(160, 9, 0.31, 2); }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(WOOLLY, true);
    }

    public boolean isWoolly() { return entityData.get(WOOLLY); }

    public void setWoolly(boolean woolly) { entityData.set(WOOLLY, woolly); }

    private boolean onGrass() { return level().getBlockState(blockPosition().below()).is(Blocks.GRASS_BLOCK); }

    @Override
    protected boolean canStart(int id, LivingEntity target) {
        return switch (id) {
            case SPARK, WOOL -> isWoolly();
            case STOMP -> onGround();
            case GRAZE -> !isWoolly() && onGrass();
            default -> true;
        };
    }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case BUTT -> {
                if (tick < 9) face(target, 20);
                if (tick == 10) {
                    if (strike(ahead(2.3, 1.1), 2.1, 1.2F, 2.1, 0.4) > 0) sound(SoundEvents.GOAT_RAM_IMPACT, 2, 0.6F);
                    sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.5F, 0.6F);
                }
            }
            case SPARK -> {
                face(target, 15);
                if (tick < 18) {
                    particles(ParticleTypes.ELECTRIC_SPARK, position().add(0, 1.6, 0), 3 + tick / 2, 1.1, 0.3);
                    if (tick % 6 == 2) sound(SoundEvents.BEE_LOOP_AGGRESSIVE, 1.5F, 1.6F + tick * 0.02F);
                }
                if (tick != 18 || target == null) return;
                float damage = (float) getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
                chain(this, position().add(0, 2.2, 0), target, 5, this::canStrike, e -> e.hurt(damageSources().indirectMagic(this, this), damage * 0.9F));
            }
            case WOOL -> {
                face(target, 20);
                if (tick != 10 && tick != 16 && tick != 22) return;
                Vec3 at = target == null ? ahead(8, 0) : target.position().add(target.getDeltaMovement().multiply(8, 0, 8));
                Shard.lob(MutantExtra.WOOL_BALL.get(), this, position().add(0, 2.6, 0), at, 20);
                sound(SoundEvents.WOOL_BREAK, 2.5F, 0.6F);
            }
            case STOMP -> {
                int step = tick % 20;
                if (step < 8) face(target, 25);
                if (step == 8 && tick < 60) {
                    Vec3 d = target == null ? forward().scale(3) : target.position().subtract(position());
                    Vec3 flat = new Vec3(d.x, 0, d.z);
                    setDeltaMovement(flat.normalize().scale(Math.min(0.75, flat.length() * 0.14)).add(0, 0.4, 0)); // eleven ticks in the air
                    hasImpulse = true;
                    sound(SoundEvents.SHEEP_AMBIENT, 2, 0.4F);
                }
                if (step == 19) {
                    strike(position(), 3.6, 0.8F, 0.4, 0.5);
                    particles(new BlockParticleOption(ParticleTypes.BLOCK, getBlockStateOn()), position().add(0, 0.2, 0), 70, 1.8, 0.2);
                    sound(SoundEvents.GENERIC_EXPLODE, 0.8F, 0.9F);
                }
            }
            case GRAZE -> {
                if (tick == 0) grazeDamage = 0;
                if (tick % 8 == 4) {
                    particles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.GRASS_BLOCK.defaultBlockState()), ahead(1.6, 0.2), 14, 0.3, 0.1);
                    sound(SoundEvents.GRASS_BREAK, 1.2F, 0.7F);
                }
                if (tick != 50 || !onGrass()) return;
                if (ForgeEventFactory.getMobGriefingEvent(level(), this)) level().setBlock(blockPosition().below(), Blocks.DIRT.defaultBlockState(), 2);
                setWoolly(true);
                heal(15);
                sound(SoundEvents.WOOL_PLACE, 2.5F, 0.6F);
            }
            default -> {}
        }
    }

    /** Lightning jumping from one victim to the next, each within reach and sight of the last. Also used by its trophy. */
    public static void chain(LivingEntity source, Vec3 from, LivingEntity first, int jumps, Predicate<LivingEntity> victims, Consumer<LivingEntity> onHit) {
        if (!(source.level() instanceof ServerLevel server)) return;
        List<LivingEntity> struck = new ArrayList<>();
        for (LivingEntity next = first; next != null && struck.size() < jumps; ) {
            Vec3 to = next.position().add(0, next.getBbHeight() * 0.6, 0), d = to.subtract(from);
            Vec3 at = from;
            int steps = Math.max(2, (int) (d.length() * 1.5));
            for (int i = 1; i <= steps; i++) { // a jagged arc
                Vec3 corner = from.add(d.scale((double) i / steps)).add(i == steps ? Vec3.ZERO : new Vec3(source.getRandom().nextGaussian() * 0.22, source.getRandom().nextGaussian() * 0.22, source.getRandom().nextGaussian() * 0.22));
                for (int k = 0; k < 12; k++) {
                    Vec3 p = at.lerp(corner, k / 12.0);
                    server.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y, p.z, 1, 0, 0, 0, 0);
                }
                at = corner;
            }
            onHit.accept(next);
            struck.add(next);
            server.playSound(null, to.x, to.y, to.z, SoundEvents.LIGHTNING_BOLT_IMPACT, source.getSoundSource(), 0.7F, 1.5F);
            LivingEntity last = next;
            from = to;
            next = server.getEntitiesOfClass(LivingEntity.class, last.getBoundingBox().inflate(6), e -> e != source && e.isAlive() && !struck.contains(e) && victims.test(e) && last.hasLineOfSight(e))
                    .stream().min(Comparator.comparingDouble(last::distanceToSqr)).orElse(null);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (isWoolly() && !source.is(DamageTypeTags.BYPASSES_ARMOR) && !source.is(DamageTypeTags.IS_FIRE)) amount *= source.is(DamageTypeTags.IS_PROJECTILE) ? 0.25F : 0.5F;
        float before = getHealth();
        if (!super.hurt(source, amount)) return false;
        if (level().isClientSide) return true;
        if (isWoolly() && source.is(DamageTypeTags.IS_FIRE)) {
            setWoolly(false);
            particles(ParticleTypes.LARGE_SMOKE, position().add(0, 1.6, 0), 40, 1.1, 0.05);
            sound(SoundEvents.FIRE_EXTINGUISH, 2, 0.6F);
        }
        if (attack() == GRAZE && (grazeDamage += before - getHealth()) >= GRAZE_BREAK_DAMAGE) endAttack();
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && !isWoolly() && getTarget() == null && attack() == NONE && random.nextInt(300) == 0 && onGrass()) queueAttack(GRAZE);
    }

    // ---- shears
    @Override
    public boolean isShearable(@NotNull ItemStack item, Level level, BlockPos pos) { return isWoolly() && isAlive(); }

    @NotNull
    @Override
    public List<ItemStack> onSheared(@Nullable Player player, @NotNull ItemStack item, Level level, BlockPos pos, int fortune) {
        setWoolly(false);
        sound(SoundEvents.SHEEP_SHEAR, 2, 0.7F);
        if (player != null && !player.isCreative()) setTarget(player);
        List<ItemStack> wool = new ArrayList<>();
        for (int i = 6 + random.nextInt(5); i > 0; i--) wool.add(new ItemStack(Items.WHITE_WOOL));
        return wool;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Sheared", !isWoolly());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setWoolly(!tag.getBoolean("Sheared"));
    }

    @Override
    protected SoundEvent getAmbientSound() { return SoundEvents.SHEEP_AMBIENT; }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.SHEEP_HURT; }

    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.SHEEP_DEATH; }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) { playSound(SoundEvents.SHEEP_STEP, 0.7F, 0.5F); }
}
