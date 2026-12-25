package io.github.mutantextra.entity;

import java.util.function.Predicate;
import io.github.mutantextra.MutantExtra;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.Tags;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Terror of the coop: explosive eggs, talons, gales. It still cannot resist seeds. */
public class MutantChicken extends MutantAnimal {
    public static final int PECK = 0, EGGS = 1, TALONS = 2, GALE = 3, CROW = 4, FEED = 5;
    private static final Ingredient SEEDS = Ingredient.of(Tags.Items.SEEDS);

    public MutantChicken(EntityType<? extends MutantChicken> type, Level level) {
        super(type, level, Chicken.class, new Attack(26, 10, 0, 2.4), new Attack(44, 90, 5, 22), new Attack(70, 110, 4, 16), new Attack(40, 130, 0, 9), new Attack(44, 400, 0, 12), new Attack(80, 260, 0, 40));
    }

    public static AttributeSupplier.Builder attributes() { return stats(120, 8, 0.35, 2); }

    @Override
    protected boolean canStart(int id, LivingEntity target) { return id == TALONS ? onGround() : id != FEED || nearbyItem(SEEDS, 8) != null; }

    @Override
    protected int choose(List<Integer> usable) { return usable.contains(FEED) ? FEED : super.choose(usable); }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case PECK -> {
                if (tick < 20) face(target, 25);
                if (tick != 6 && tick != 12 && tick != 18) return;
                strike(ahead(2, 1.6), 1.8, 0.55F, 0.15, 0.05, e -> e.invulnerableTime = 0); // every peck counts
                sound(SoundEvents.EVOKER_FANGS_ATTACK, 1, 1.7F);
            }
            case EGGS -> {
                face(target, 20);
                if (tick == 4) sound(SoundEvents.CHICKEN_HURT, 3, 0.5F);
                if (tick < 12 || tick > 32 || tick % 5 != 2) return;
                Vec3 at = target == null ? ahead(8, 0) : target.position().add(target.getDeltaMovement().multiply(10, 0, 10)).add(random.nextGaussian() * 0.9, 0, random.nextGaussian() * 0.9);
                Shard.lob(MutantExtra.EGG.get(), this, position().add(0, 2.4, 0).subtract(forward().scale(0.6)), at, 24);
                sound(SoundEvents.CHICKEN_EGG, 2, 0.6F);
            }
            case TALONS -> {
                if (tick < 9) face(target, 25);
                if (tick == 9) {
                    setDeltaMovement(0, 1.05, 0);
                    hasImpulse = true;
                    sound(SoundEvents.ENDER_DRAGON_FLAP, 2, 1.3F);
                }
                if (tick > 9 && tick < 24) face(target, 30);
                if (tick == 24) {
                    Vec3 d = (target == null ? ahead(6, 0) : target.position()).subtract(position());
                    setDeltaMovement(d.normalize().scale(1.5));
                    hasImpulse = true;
                    sound(SoundEvents.CHICKEN_HURT, 3, 0.4F);
                }
                if (tick > 25 && (onGround() || isInWater() || target != null && gapTo(target) < 0.5)) {
                    strike(position().add(0, 0.6, 0), 2.8, 1.5F, 0.9, 0.3);
                    particles(ParticleTypes.SWEEP_ATTACK, position().add(0, 0.8, 0), 3, 0.8, 0);
                    sound(SoundEvents.PLAYER_ATTACK_CRIT, 2, 0.6F);
                    endAttack();
                }
            }
            case GALE -> {
                if (tick < 10) face(target, 25);
                if (tick < 10 || tick > 30 || tick % 5 != 0) return;
                gust(this, forward(), 9, this::canStrike);
                if (target != null) for (int i = -1; i <= 1; i++) {
                    Shard quill = new Shard(MutantExtra.FEATHER.get(), level(), this);
                    quill.setPos(ahead(1, 1.9));
                    Vec3 d = target.position().add(0, target.getBbHeight() / 2, 0).subtract(quill.position()).yRot(i * 0.2F);
                    quill.shoot(d.x, d.y, d.z, 1.4F, 4);
                    level().addFreshEntity(quill);
                }
                sound(SoundEvents.ENDER_DRAGON_FLAP, 1.6F, 1.2F);
            }
            case CROW -> {
                if (tick < 8) face(target, 20);
                if (tick != 14) return;
                sound(SoundEvents.CHICKEN_AMBIENT, 6, 0.35F);
                sound(SoundEvents.RAID_HORN.value(), 12, 1.6F);
                addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 160));
                for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(12), this::canStrike)) {
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 2), this);
                    e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 160), this);
                    if (e.getMobType() == MobType.UNDEAD) e.setSecondsOnFire(8); // it is morning when it says so
                }
                for (int i = 0; i < 16; i++) particles(ParticleTypes.NOTE, position().add(new Vec3(3.5, 1.5, 0).yRot(i * Mth.PI / 8)), 1, 0.1, 1);
            }
            case FEED -> {
                ItemEntity seeds = nearbyItem(SEEDS, 9);
                if (tick > 12 && seeds == null && tick % 10 == 0) endAttack();
                if (seeds == null) return;
                face(seeds, 20);
                if (distanceTo(seeds) > 2.4) getNavigation().moveTo(seeds, 1);
                else if (tick % 8 == 0) {
                    ItemStack stack = seeds.getItem();
                    particles(new ItemParticleOption(ParticleTypes.ITEM, stack.copy()), seeds.position(), 8, 0.2, 0.05);
                    stack.shrink(1);
                    if (stack.isEmpty()) seeds.discard();
                    else seeds.setItem(stack);
                    sound(SoundEvents.GENERIC_EAT, 1.2F, 1.4F);
                }
            }
            default -> {}
        }
    }

    /** Blows {@code victims} in front of {@code source} away. Also used by its trophy. */
    public static void gust(LivingEntity source, Vec3 dir, double reach, Predicate<LivingEntity> victims) {
        for (LivingEntity e : source.level().getEntitiesOfClass(LivingEntity.class, source.getBoundingBox().inflate(reach), victims)) {
            Vec3 d = e.position().subtract(source.position());
            if (d.length() > reach || new Vec3(d.x, 0, d.z).normalize().dot(new Vec3(dir.x, 0, dir.z).normalize()) < 0.4 || !source.hasLineOfSight(e)) continue;
            push(e, d, 0.95, 0.35);
        }
        if (source.level() instanceof net.minecraft.server.level.ServerLevel server) for (int i = 0; i < 14; i++) {
            Vec3 v = dir.yRot((source.getRandom().nextFloat() - 0.5F) * 1.4F);
            server.sendParticles(ParticleTypes.CLOUD, source.getX() + v.x, source.getY() + 0.4 + source.getRandom().nextDouble() * 1.6, source.getZ() + v.z, 0, v.x, 0.05, v.z, 0.9);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) { return super.hurt(source, attack() == FEED ? amount * 1.5F : amount); }

    @Override
    public void aiStep() {
        super.aiStep();
        Vec3 v = getDeltaMovement();
        if (!onGround() && v.y < 0 && attack() != TALONS) setDeltaMovement(v.multiply(1, 0.6, 1));
    }

    @Override
    protected SoundEvent getAmbientSound() { return SoundEvents.CHICKEN_AMBIENT; }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.CHICKEN_HURT; }

    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.CHICKEN_DEATH; }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) { playSound(SoundEvents.CHICKEN_STEP, 0.7F, 0.5F); }
}
