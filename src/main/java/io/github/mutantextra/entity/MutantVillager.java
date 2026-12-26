package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Does every job of the village at once. An overhead blow that hits nobody leaves its anvil stuck in the ground. */
public class MutantVillager extends MutantAnimal {
    public static final int HAMMER = 0, SMASH = 1, EMERALDS = 2, ANVILS = 3, BELL = 4, STUCK = 5;
    public static final int PARDON = 8;
    private static final int RESTOCK = 600;
    private static final List<ResourceLocation> WARES = List.of(BuiltInLootTables.ARMORER_GIFT, BuiltInLootTables.BUTCHER_GIFT, BuiltInLootTables.CARTOGRAPHER_GIFT, BuiltInLootTables.CLERIC_GIFT, BuiltInLootTables.FARMER_GIFT,
            BuiltInLootTables.FISHERMAN_GIFT, BuiltInLootTables.FLETCHER_GIFT, BuiltInLootTables.LEATHERWORKER_GIFT, BuiltInLootTables.LIBRARIAN_GIFT, BuiltInLootTables.MASON_GIFT, BuiltInLootTables.SHEPHERD_GIFT,
            BuiltInLootTables.TOOLSMITH_GIFT, BuiltInLootTables.WEAPONSMITH_GIFT);

    private int soldOut; // ponytail: not saved, a reload restocks

    public MutantVillager(EntityType<? extends MutantVillager> type, Level level) {
        super(type, level, AbstractVillager.class, new Attack(26, 10, 0, 3), new Attack(32, 70, 0, 4), new Attack(36, 80, 3, 18), new Attack(42, 140, 5, 22), new Attack(44, 900, 2, 24), new Attack(60, 0, 0, -1));
    }

    public static AttributeSupplier.Builder attributes() { return stats(170, 9, 0.29, 4); }

    /** Villagers, their golems, and the mutants of both stand together. */
    static boolean isVillageFolk(Entity e) { return e instanceof AbstractVillager || e instanceof IronGolem || e instanceof MutantVillager || e instanceof MutantGolem; }

    @Override
    public boolean isAlliedTo(Entity e) { return isVillageFolk(e) && e != getTarget() && e != getLastHurtByMob() || super.isAlliedTo(e); }

    @Override
    protected boolean canStart(int id, LivingEntity target) { return id != BELL || getHealth() < getMaxHealth() * 0.8F; }

    @Override
    protected void tickAttack(int id, int tick, @Nullable LivingEntity target) {
        switch (id) {
            case HAMMER -> {
                if (tick < 17) face(target, 15);
                if (tick != 9 && tick != 18) return;
                sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2, 0.5F);
                if (strike(ahead(2.6, 1.3), 2.5, 0.8F, 0.8, 0.2) > 0) sound(SoundEvents.ANVIL_HIT, 1, 0.8F);
            }
            case SMASH -> {
                if (tick < 12) face(target, 20);
                if (tick == 3) sound(SoundEvents.VILLAGER_HURT, 3, 0.5F);
                if (tick != 16) return;
                int hits = strike(ahead(3.2, 0.4), 2.4, 1.7F, 0.5, 0.5);
                particles(new BlockParticleOption(ParticleTypes.BLOCK, getBlockStateOn()), ahead(3.2, 0.1), 60, 1, 0.3);
                sound(SoundEvents.ANVIL_LAND, 2, 0.6F);
                if (hits == 0) queueAttack(STUCK);
            }
            case EMERALDS -> {
                if (tick < 28) face(target, 20);
                if (tick != 10 && tick != 18 && tick != 26) return;
                Vec3 from = ahead(1.2, 1.9), d = target == null ? forward() : target.position().add(0, target.getBbHeight() / 2, 0).subtract(from).normalize();
                for (int i = -2; i <= 2; i++) {
                    Shard gem = new Shard(MutantExtra.EMERALD.get(), level(), this);
                    gem.setPos(from);
                    Vec3 v = d.yRot(i * 0.13F);
                    gem.shoot(v.x, v.y, v.z, 1.5F, 2);
                    level().addFreshEntity(gem);
                }
                sound(SoundEvents.AMETHYST_CLUSTER_BREAK, 2, 0.9F);
            }
            case ANVILS -> {
                if (tick < 32) face(target, 12);
                if (tick != 14 && tick != 22 && tick != 30) return;
                Vec3 to = target == null ? ahead(8, 0) : target.position().add(target.getDeltaMovement().multiply(10, 0, 10)).add((random.nextDouble() - 0.5) * 2, 0, (random.nextDouble() - 0.5) * 2);
                Shard.lob(MutantExtra.ANVIL.get(), this, ahead(0, 3.3), to, 26);
                sound(SoundEvents.TRIDENT_THROW, 2, 0.4F);
            }
            case BELL -> {
                if (tick == 8 || tick == 14 || tick == 20) sound(SoundEvents.BELL_BLOCK, 4, 0.8F);
                if (tick == 14) for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(24), this::canStrike)) e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200), this);
                if (tick != 26) return;
                IronGolem golem = EntityType.IRON_GOLEM.create(level());
                if (golem == null) return;
                Brood.release(this, golem, 2.6, 0.3);
                sound(SoundEvents.IRON_GOLEM_REPAIR, 2, 0.7F);
            }
            case STUCK -> {
                if (tick == 4 || tick == 26) sound(SoundEvents.VILLAGER_NO, 2, 0.6F);
                if (tick % 9 == 8 && tick < 50) particles(new BlockParticleOption(ParticleTypes.BLOCK, getBlockStateOn()), ahead(3.2, 0.1), 10, 0.5, 0.1);
                if (tick == 53) sound(SoundEvents.ANVIL_PLACE, 1, 1.4F);
            }
            default -> {}
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) { return super.hurt(source, attack() == STUCK ? amount * 1.5F : amount); }

    @Override
    public void aiStep() {
        super.aiStep();
        if (soldOut > 0) soldOut--;
    }

    /** Everything has its price: a surprise for one emerald, forgiveness for a few more. */
    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!stack.is(Items.EMERALD)) return super.mobInteract(player, hand);
        if (!(level() instanceof ServerLevel server)) return InteractionResult.CONSUME;
        boolean angry = getTarget() == player;
        if (angry ? stack.getCount() < PARDON : getTarget() != null || soldOut > 0) {
            sound(SoundEvents.VILLAGER_NO, 1.5F, 0.6F);
            return InteractionResult.CONSUME;
        }
        if (!player.getAbilities().instabuild) stack.shrink(angry ? PARDON : 1);
        sound(SoundEvents.VILLAGER_YES, 1.5F, 0.6F);
        particles(ParticleTypes.HAPPY_VILLAGER, position().add(0, 2.4, 0), 14, 0.7, 0.02);
        if (angry) {
            setTarget(null);
            setLastHurtByMob(null);
            return InteractionResult.SUCCESS;
        }
        soldOut = RESTOCK;
        LootParams params = new LootParams.Builder(server).withParameter(LootContextParams.ORIGIN, position()).withParameter(LootContextParams.THIS_ENTITY, this).create(LootContextParamSets.GIFT);
        for (ItemStack ware : server.getServer().getLootData().getLootTable(WARES.get(random.nextInt(WARES.size()))).getRandomItems(params)) BehaviorUtils.throwItem(this, ware, player.position());
        return InteractionResult.SUCCESS;
    }

    /** It ends for this one as it does for every villager. */
    @Override
    public void thunderHit(ServerLevel level, LightningBolt bolt) {
        EntityType<MutantWitch> witch = MutantExtra.WITCH.get();
        if (level.getDifficulty() == Difficulty.PEACEFUL || !isAlive() || !ForgeEventFactory.canLivingConvert(this, witch, timer -> {})) {
            super.thunderHit(level, bolt);
            return;
        }
        MutantWitch turned = convertTo(witch, false);
        if (turned == null) return;
        turned.setPersistenceRequired();
        ForgeEventFactory.onLivingConvert(this, turned);
    }

    @Override
    protected SoundEvent getAmbientSound() { return SoundEvents.VILLAGER_AMBIENT; }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.VILLAGER_HURT; }

    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.VILLAGER_DEATH; }
}
