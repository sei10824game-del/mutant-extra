package io.github.mutantextra.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/** Four-armed alchemist: keeps her distance, vanishes in a cloud of bats when cornered, and must be interrupted when she drinks. */
public class MutantWitch extends MutantMob {
    public static final int CLAW = 0, BARRAGE = 1, HEX = 2, CAULDRON = 3, DRINK = 4;
    private static final Potion[] BREWS = {Potions.HARMING, Potions.SLOWNESS, Potions.POISON, Potions.WEAKNESS};
    private static final float INTERRUPT_DAMAGE = 12;

    private final List<Bat> bats = new ArrayList<>();
    private int blinkCooldown;
    private float hurtWhileDrinking;

    public MutantWitch(EntityType<? extends MutantWitch> type, Level level) {
        super(type, level, new Attack(18, 20, 0, 1.8), new Attack(30, 60, 3, 16), new Attack(36, 100, 4, 24), new Attack(44, 160, 0, 5), new Attack(40, 400, 0, 40));
    }

    public static AttributeSupplier.Builder attributes() { return stats(120, 7, 0.27, 2); }

    @Override
    protected double preferredGap() { return 7; }

    @Override
    protected boolean canStart(int id, LivingEntity target) { return id != DRINK || getHealth() < getMaxHealth() * 0.4F; }

    @Override
    protected int choose(List<Integer> usable) { return usable.contains(DRINK) ? DRINK : super.choose(usable); }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        if (id != CAULDRON || tick < 18) face(target, 25);
        switch (id) {
            case CLAW -> {
                if (tick == 8) {
                    sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.5F, 1.2F);
                    strike(ahead(1.8, 1.4), 1.9, 1, 0.8, 0.25);
                }
            }
            case BARRAGE -> {
                if (target != null && tick >= 10 && tick <= 22 && (tick - 10) % 4 == 0) throwPotion(target, BREWS[(tick - 10) / 4]);
            }
            case HEX -> {
                if (tick == 4) sound(SoundEvents.EVOKER_PREPARE_ATTACK, 2, 0.8F);
                if (target != null && (tick == 14 || tick == 18 || tick == 22)) {
                    HexBolt bolt = new HexBolt(level(), this, target);
                    Vec3 side = forward().yRot((tick - 18) * 0.35F);
                    bolt.setPos(getX() + side.x, getY() + 2.6, getZ() + side.z);
                    bolt.setDeltaMovement(side.scale(0.45).add(0, 0.12, 0));
                    level().addFreshEntity(bolt);
                    sound(SoundEvents.EVOKER_CAST_SPELL, 1.5F, 1.3F);
                }
            }
            case CAULDRON -> {
                if (tick == 6) sound(SoundEvents.BREWING_STAND_BREW, 2.5F, 0.6F);
                if (tick == 22) {
                    strike(position(), 4.6, 1.2F, 1.5, 0.5);
                    sound(SoundEvents.GENERIC_SPLASH, 2, 0.7F);
                    sound(SoundEvents.LAVA_EXTINGUISH, 1.5F, 0.7F);
                    particles(ParticleTypes.WITCH, position().add(0, 0.6, 0), 80, 2.4, 0.2);
                    for (int i = 0; i < 5; i++) {
                        Vec3 at = position().add(new Vec3(3.2, 0.1, 0).yRot(i * 1.2566F));
                        AreaEffectCloud cloud = new AreaEffectCloud(level(), at.x, at.y, at.z);
                        cloud.setOwner(this);
                        cloud.setRadius(2);
                        cloud.setWaitTime(5);
                        cloud.setDuration(110);
                        cloud.setRadiusPerTick(-0.012F);
                        cloud.setFixedColor(0x6BFF3A);
                        cloud.addEffect(new MobEffectInstance(MobEffects.POISON, 70, 1));
                        level().addFreshEntity(cloud);
                    }
                }
            }
            case DRINK -> {
                if (tick == 0) hurtWhileDrinking = 0;
                if (tick % 5 == 0 && tick < 32) sound(SoundEvents.WITCH_DRINK, 1.5F, 0.7F);
                if (hurtWhileDrinking >= INTERRUPT_DAMAGE) {
                    sound(SoundEvents.GLASS_BREAK, 2, 0.8F);
                    particles(ParticleTypes.SPLASH, position().add(0, 2, 0), 30, 0.4, 0.2);
                    endAttack();
                } else if (tick == 32) {
                    heal(35);
                    particles(ParticleTypes.HEART, position().add(0, 2.6, 0), 10, 0.7, 0.1);
                }
            }
            default -> {}
        }
    }

    private void throwPotion(LivingEntity target, Potion potion) {
        ThrownPotion bottle = new ThrownPotion(level(), this);
        bottle.setItem(PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION), target.isInvertedHealAndHarm() && potion == Potions.HARMING ? Potions.HEALING : potion));
        Vec3 d = target.position().add(target.getDeltaMovement().multiply(6, 0, 6)).subtract(bottle.position());
        bottle.shoot(d.x, d.y + d.horizontalDistance() * 0.22, d.z, 0.95F, 9);
        level().addFreshEntity(bottle);
        sound(SoundEvents.WITCH_THROW, 1.5F, 0.7F);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        float health = getHealth();
        if (!super.hurt(source, amount)) return false;
        if (level().isClientSide || !isAlive()) return true;
        hurtWhileDrinking += health - getHealth();
        if (source.getDirectEntity() instanceof LivingEntity foe && blinkCooldown == 0 && attack() != DRINK && gapTo(foe) < 4 && random.nextFloat() < 0.4F) blink(foe);
        return true;
    }

    /** Leaves a flurry of short-lived bats behind and reappears out of reach. */
    private void blink(LivingEntity from) {
        Vec3 old = position();
        for (int i = 0; i < 16; i++) {
            Vec3 to = from.position().add(new Vec3(8 + random.nextInt(5), 0, 0).yRot(random.nextFloat() * 6.283F));
            if (!randomTeleport(to.x, to.y + random.nextInt(5) - 1, to.z, false)) continue;
            blinkCooldown = 100;
            for (int b = 0; b < 5; b++) {
                Bat bat = EntityType.BAT.create(level());
                if (bat == null) continue;
                bat.moveTo(old.x, old.y + 1 + random.nextDouble(), old.z, random.nextFloat() * 360, 0);
                bat.setResting(false);
                level().addFreshEntity(bat);
                bats.add(bat);
            }
            level().playSound(null, old.x, old.y, old.z, SoundEvents.BAT_TAKEOFF, getSoundSource(), 2, 0.7F);
            particles(ParticleTypes.LARGE_SMOKE, old.add(0, 1.5, 0), 40, 0.6, 0.05);
            particles(ParticleTypes.WITCH, position().add(0, 1.5, 0), 40, 0.6, 0.05);
            return;
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide) {
            if (random.nextInt(4) == 0) level().addParticle(ParticleTypes.WITCH, getRandomX(0.6), getY() + 2.4, getRandomZ(0.6), 0, 0.05, 0);
        } else {
            if (blinkCooldown > 0) blinkCooldown--;
            if (blinkCooldown == 40 || !isAlive()) clearBats();
        }
    }

    private void clearBats() {
        bats.forEach(Entity::discard);
        bats.clear();
    }

    @Override
    public void remove(RemovalReason reason) {
        clearBats();
        super.remove(reason);
    }

    @Override
    protected float getDamageAfterMagicAbsorb(DamageSource source, float amount) {
        amount = super.getDamageAfterMagicAbsorb(source, amount);
        if (source.getEntity() == this) return 0;
        return source.is(DamageTypeTags.WITCH_RESISTANT_TO) ? amount * 0.15F : amount;
    }

    @Override
    public boolean isAffectedByPotions() { return false; }

    @Override
    public boolean isAlliedTo(Entity e) { return e instanceof Witch || e instanceof MutantWitch || super.isAlliedTo(e); }

    @Override
    protected SoundEvent getAmbientSound() { return SoundEvents.WITCH_AMBIENT; }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.WITCH_HURT; }

    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.WITCH_DEATH; }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) { playSound(SoundEvents.WOOL_STEP, 0.4F, 0.6F); }
}
