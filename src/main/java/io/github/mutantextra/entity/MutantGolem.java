package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** The village's last wall. Blocks whatever comes from the front and pays it back; a pickaxe, or a blow from behind, breaks its stance. */
public class MutantGolem extends MutantAnimal {
    public static final int SWING = 0, FIST = 1, GUARD = 2, SPIN = 3, POUND = 4, STAGGERED = 5;
    private static final int RELEASE = 52;
    private static final float REPAIR = 25;
    private static final EntityDataAccessor<Boolean> FISTLESS = SynchedEntityData.defineId(MutantGolem.class, EntityDataSerializers.BOOLEAN);

    private float absorbed;
    private int spareFist;

    public MutantGolem(EntityType<? extends MutantGolem> type, Level level) {
        super(type, level, AbstractVillager.class, new Attack(26, 12, 0, 3), new Attack(36, 110, 4, 16), new Attack(76, 220, 0, 8), new Attack(62, 160, 0, 7), new Attack(48, 120, 0, 8), new Attack(80, 0, 0, -1));
    }

    public static AttributeSupplier.Builder attributes() { return stats(260, 14, 0.25, 10); }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(FISTLESS, false);
    }

    public boolean isFistless() { return entityData.get(FISTLESS); }

    void catchFist() {
        entityData.set(FISTLESS, false);
        sound(SoundEvents.IRON_GOLEM_REPAIR, 1.5F, 0.7F);
    }

    /** 0 when whole, 3 when about to fall apart. */
    public int cracks() { return Mth.clamp(3 - (int) (getHealth() / getMaxHealth() * 4), 0, 3); }

    @Override
    public boolean isAlliedTo(Entity e) { return MutantVillager.isVillageFolk(e) && e != getTarget() && e != getLastHurtByMob() || super.isAlliedTo(e); }

    @Override
    protected void addTargetGoals() {
        super.addTargetGoals();
        targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Mob.class, 5, false, false, MutantGolem::isMonster));
    }

    /** Creepers are left alone for the sake of the houses. */
    private static boolean isMonster(Entity e) { return e instanceof Enemy && !(e instanceof Creeper) && !(e instanceof MutantAnimal animal && animal.isHarmless()); }

    @Override
    public boolean canStrike(Entity e) { return super.canStrike(e) || isMonster(e) && e.isAlive() && e != this && !isAlliedTo(e); }

    @Override
    protected boolean canStart(int id, LivingEntity target) { return id != FIST && id != SPIN || !isFistless(); }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case SWING -> {
                if (tick < 8) face(target, 20);
                if (tick != 9) return;
                strike(ahead(2.8, 1.5), 2.5, 1, 0.35, 1.05);
                sound(SoundEvents.IRON_GOLEM_ATTACK, 2, 0.6F);
            }
            case FIST -> {
                if (tick < 13) face(target, 25);
                if (tick == 5) sound(SoundEvents.PISTON_CONTRACT, 2, 0.6F);
                if (tick != 14) return;
                ThrownCleaver fist = new ThrownCleaver(MutantExtra.IRON_FIST.get(), level(), this, (float) getAttributeValue(Attributes.ATTACK_DAMAGE));
                Vec3 from = ahead(2.2, 1.9);
                fist.setPos(from.x, from.y, from.z);
                fist.setDeltaMovement((target == null ? forward() : target.position().add(0, target.getBbHeight() * 0.4, 0).subtract(from).normalize()).scale(1.2));
                level().addFreshEntity(fist);
                entityData.set(FISTLESS, true);
                spareFist = 100;
                sound(SoundEvents.PISTON_EXTEND, 3, 0.5F);
                sound(SoundEvents.FIREWORK_ROCKET_LAUNCH, 2, 0.6F);
            }
            case GUARD -> {
                if (tick < RELEASE) face(target, 9);
                if (tick == 1) {
                    absorbed = 0;
                    sound(SoundEvents.ANVIL_PLACE, 1.5F, 0.6F);
                }
                if (tick == RELEASE) release();
            }
            case SPIN -> {
                if (tick == 2) sound(SoundEvents.PISTON_CONTRACT, 2, 0.5F);
                if (tick < 12 || tick > 50) return;
                Vec3 to = target == null ? forward() : target.position().subtract(position());
                if (to.horizontalDistance() > 1) setDeltaMovement(new Vec3(to.x, 0, to.z).normalize().scale(0.26).add(0, getDeltaMovement().y, 0));
                if (tick % 5 != 2) return;
                strike(position().add(0, 1.6, 0), 3.5, 0.5F, 0.9, 0.25);
                particles(ParticleTypes.SWEEP_ATTACK, position().add(0, 1.8, 0), 5, 1.6, 0);
                sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2, 0.5F);
            }
            case POUND -> {
                if (tick < 10) face(target, 12);
                if (tick == 12 || tick == 22 || tick == 32) ripple((tick - 12) / 10);
            }
            case STAGGERED -> {
                if (tick == 1) sound(SoundEvents.IRON_GOLEM_DAMAGE, 3, 0.6F);
                if (tick % 5 == 0 && tick < 70) particles(ParticleTypes.ELECTRIC_SPARK, ahead(1, 2.2), 8, 0.6, 0.1);
                if (tick % 9 == 0 && tick < 70) particles(ParticleTypes.LARGE_SMOKE, position().add(0, 3, 0), 4, 0.5, 0.02);
            }
            default -> {}
        }
    }

    /** Three waves, each further out than the last; whoever stands between them, or jumps, is safe. */
    private void ripple(int wave) {
        double inner = wave == 0 ? 0 : wave * 2.7 + 0.3, outer = wave * 2.7 + 3.2, mid = (Math.max(inner, 1.6) + outer) / 2;
        for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(outer, 1, outer), this::canStrike)) {
            double d = e.position().subtract(position()).horizontalDistance();
            if (e.onGround() && d >= inner && d <= outer && hit(e, 0.75F)) push(e, e.position().subtract(position()), 0.3, 0.6);
        }
        int count = 14 + wave * 10;
        for (int i = 0; i < count; i++) particles(new BlockParticleOption(ParticleTypes.BLOCK, getBlockStateOn()), position().add(new Vec3(mid, 0.1, 0).yRot(i * Mth.TWO_PI / count)), 7, 0.4, 0.2);
        sound(SoundEvents.GENERIC_EXPLODE, 1.2F, 0.7F - wave * 0.1F);
        sound(SoundEvents.IRON_GOLEM_STEP, 3, 0.5F);
    }

    /** Everything it took while blocking, back at once. */
    private void release() {
        float damage = Math.min(22, 6 + absorbed * 0.5F);
        for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(5, 1, 5), this::canStrike)) {
            if (e.hurt(damageSources().mobAttack(this), damage)) push(e, e.position().subtract(position()), 1.5, 0.5);
        }
        for (int i = 0; i < 24; i++) particles(ParticleTypes.CLOUD, position().add(new Vec3(3.4, 1.2, 0).yRot(i * Mth.PI / 12)), 2, 0.2, 0.1);
        particles(ParticleTypes.EXPLOSION, ahead(1.6, 2), 2, 0.6, 0);
        sound(SoundEvents.ANVIL_LAND, 2, 0.5F);
    }

    private static boolean isPickaxe(DamageSource source) { return source.getDirectEntity() instanceof LivingEntity miner && miner.getMainHandItem().is(ItemTags.PICKAXES); }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurt(source, amount);
        boolean pick = isPickaxe(source);
        Vec3 from = source.getSourcePosition();
        if (attack() == GUARD && attackTick < RELEASE && from != null) {
            Vec3 d = from.subtract(position());
            if (pick || new Vec3(d.x, 0, d.z).normalize().dot(forward()) < 0) queueAttack(STAGGERED);
            else {
                absorbed += amount;
                sound(SoundEvents.ANVIL_LAND, 0.6F, 1.6F);
                if (source.is(DamageTypeTags.IS_PROJECTILE)) return false;
                amount *= 0.15F;
            }
        }
        int cracks = cracks();
        boolean hurt = super.hurt(source, attack() == STAGGERED ? amount * 2 : pick ? amount * 1.5F : amount);
        if (cracks() > cracks) {
            sound(SoundEvents.IRON_GOLEM_DAMAGE, 2, 0.8F);
            particles(new BlockParticleOption(ParticleTypes.BLOCK, net.minecraft.world.level.block.Blocks.IRON_BLOCK.defaultBlockState()), position().add(0, 2.4, 0), 40, 1, 0.1);
        }
        return hurt;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide && isFistless() && --spareFist <= 0) catchFist(); // it got lost somewhere
    }

    /** Whoever repairs it cannot be that bad. */
    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!stack.is(Items.IRON_INGOT) || getHealth() >= getMaxHealth()) return super.mobInteract(player, hand);
        if (level().isClientSide) return InteractionResult.CONSUME;
        heal(REPAIR);
        if (!player.getAbilities().instabuild) stack.shrink(1);
        sound(SoundEvents.IRON_GOLEM_REPAIR, 1.5F, 0.8F);
        if (getTarget() == player) {
            setTarget(null);
            setLastHurtByMob(null);
        } else if (getTarget() == null && random.nextInt(3) == 0) spawnAtLocation(Items.POPPY, 2);
        return InteractionResult.SUCCESS;
    }

    @Override
    protected boolean floatsFreely() { return true; } // sinks, in fact

    @Override
    public boolean canBreatheUnderwater() { return true; }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.IRON_GOLEM_HURT; }

    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.IRON_GOLEM_DEATH; }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) { playSound(SoundEvents.IRON_GOLEM_STEP, 1.2F, 0.6F); }
}
