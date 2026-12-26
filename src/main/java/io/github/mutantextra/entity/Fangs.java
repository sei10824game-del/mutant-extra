package io.github.mutantextra.entity;

import io.github.mutantextra.MutantExtra;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Evoker fangs that know friend from foe: the usual small ones, and a maw that swallows you to the hips and holds on. */
public class Fangs extends Spike {
    public static final int LIFE = 22;

    public Fangs(EntityType<? extends Fangs> type, Level level) { super(type, level); }

    private static void summon(EntityType<Fangs> type, LivingEntity owner, double x, double y, double z, float yaw, int delay, float damage) {
        double floor = floor(owner.level(), x, y, z);
        if (!Double.isNaN(floor)) place(new Fangs(type, owner.level()), owner, new Vec3(x, floor, z), yaw, delay, damage);
    }

    /** {@code rows} lines fanning out from the caster, biting one after another. */
    public static void lines(LivingEntity owner, float yaw, int rows, int length, float damage) {
        for (int i = 0; i < rows; i++) {
            float turn = yaw + (i - (rows - 1) / 2F) * 17;
            Vec3 dir = Vec3.directionFromRotation(0, turn);
            for (int j = 1; j <= length; j++) summon(MutantExtra.FANGS.get(), owner, owner.getX() + dir.x * j * 1.25, owner.getY(), owner.getZ() + dir.z * j * 1.25, turn, j, damage);
        }
    }

    public static void ring(LivingEntity owner, double radius, int count, int delay, float damage) {
        for (int i = 0; i < count; i++) {
            float a = i * Mth.TWO_PI / count;
            summon(MutantExtra.FANGS.get(), owner, owner.getX() + Mth.cos(a) * radius, owner.getY(), owner.getZ() + Mth.sin(a) * radius, a * Mth.RAD_TO_DEG, delay, damage);
        }
    }

    public static void maw(LivingEntity owner, Vec3 at, int delay, float damage) { summon(MutantExtra.MAW.get(), owner, at.x, at.y, at.z, owner.getYRot(), delay, damage); }

    public boolean isMaw() { return getType() == MutantExtra.MAW.get(); }

    @Override
    public void tick() {
        super.tick();
        if (isMaw() && age() < 0 && level() instanceof ServerLevel server) server.sendParticles(ParticleTypes.WITCH, getX(), getY() + 0.1, getZ(), 6, getBbWidth() / 3, 0.05, getBbWidth() / 3, 0); // get out of there
    }

    @Override
    protected int sting() { return 8; }

    @Override
    protected int life() { return LIFE; }

    @Override
    protected void touch(LivingEntity e) {
        if (isMaw()) e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 6));
    }

    @Override
    protected void crack() { playSound(SoundEvents.EVOKER_FANGS_ATTACK, isMaw() ? 2 : 0.7F, isMaw() ? 0.5F : 0.85F + random.nextFloat() * 0.2F); }

    @Override
    protected void shatter(ServerLevel level, int count) { level.sendParticles(ParticleTypes.CRIT, getX(), getY() + 0.6, getZ(), count, getBbWidth() / 3, 0.3, getBbWidth() / 3, 0.1); }
}
