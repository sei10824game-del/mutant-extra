package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;

/** Ball of web. The normal kind leaves a sticky trap, the reeling kind drags whatever it hits to the shooter (or a player to a block). */
public class WebShot extends ThrowableItemProjectile {
    private static final EntityDataAccessor<Boolean> REEL = SynchedEntityData.defineId(WebShot.class, EntityDataSerializers.BOOLEAN);

    public WebShot(EntityType<? extends WebShot> type, Level level) { super(type, level); }

    public WebShot(Level level, LivingEntity owner, boolean reel) {
        super(MutantExtra.WEB_SHOT.get(), owner, level);
        entityData.set(REEL, reel);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(REEL, false);
    }

    public boolean reels() { return entityData.get(REEL); }

    @Override
    protected Item getDefaultItem() { return Items.COBWEB; }

    @Override
    protected boolean canHitEntity(Entity e) { return super.canHitEntity(e) && !(getOwner() instanceof MutantMob m && !m.canStrike(e)); }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        Entity e = result.getEntity(), owner = getOwner();
        if (level().isClientSide) return;
        e.hurt(damageSources().thrown(this, owner), 4);
        if (reels() && owner != null) {
            Vec3 d = owner.position().subtract(e.position());
            double resist = e instanceof LivingEntity l && !(e instanceof Player) ? 1 - l.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE) : 1;
            e.setDeltaMovement(d.normalize().scale(Math.min(2.6, d.length() * 0.17) * resist).add(0, 0.35 * resist, 0));
            e.hurtMarked = true;
        } else {
            if (e instanceof LivingEntity l) l.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2), owner);
            placeWeb(e.blockPosition());
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (level().isClientSide) return;
        if (!reels()) placeWeb(result.getBlockPos().relative(result.getDirection()));
        else if (getOwner() instanceof Player player) {
            Vec3 d = result.getLocation().subtract(player.position());
            player.setDeltaMovement(d.normalize().scale(Math.min(2.4, 0.5 + d.length() * 0.11)).add(0, 0.25, 0));
            player.resetFallDistance();
            player.hurtMarked = true;
        }
    }

    private void placeWeb(BlockPos pos) {
        Entity owner = getOwner();
        boolean allowed = owner instanceof Player p ? p.mayBuild() && level().mayInteract(p, pos) : ForgeEventFactory.getMobGriefingEvent(level(), owner);
        if (allowed && level().getBlockState(pos).canBeReplaced() && level().getFluidState(pos).isEmpty())
            level().setBlockAndUpdate(pos, MutantExtra.STICKY_WEB.get().defaultBlockState());
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (level().isClientSide) return;
        playSound(SoundEvents.SLIME_BLOCK_PLACE, 1, 1.3F);
        discard();
    }

    @Override
    protected float getGravity() { return reels() ? 0.01F : 0.03F; }
}
