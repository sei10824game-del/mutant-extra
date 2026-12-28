package io.github.mutantextra;

import com.mojang.logging.LogUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashMap;
import java.util.Map;

/** Teaches Mutant Monsters' Chemical X about our mutants. Its conversions are a config map without an API, hence the reflection. */
final class ChemicalXCompat {
    static final String MOD = "mutantmonsters";
    private static final ResourceLocation SKULL_SPIRIT = new ResourceLocation(MOD, "skull_spirit"), CHEMICAL_X = new ResourceLocation(MOD, "chemical_x");
    private static boolean broken;

    private ChemicalXCompat() {}

    /** Chemical X leaves bosses alone because it knows no mutants of them. The wither and the dragon get their skull spirit from here. */
    static void onSplash(ProjectileImpactEvent event) {
        if (!(event.getProjectile() instanceof ThrownPotion potion) || !(potion.level() instanceof ServerLevel level)
                || PotionUtils.getMobEffects(potion.getItem()).stream().noneMatch(e -> CHEMICAL_X.equals(ForgeRegistries.MOB_EFFECTS.getKey(e.getEffect())))) return;
        for (Mob boss : level.getEntitiesOfClass(Mob.class, potion.getBoundingBox().inflate(4, 2, 4), m -> m.isAlive() && (m instanceof WitherBoss || m instanceof EnderDragon))) {
            CompoundTag spirit = new CompoundTag();
            spirit.putString("id", SKULL_SPIRIT.toString());
            spirit.putUUID("Target", boss.getUUID());
            Entity made = EntityType.loadEntityRecursive(spirit, level, e -> { e.setPos(boss.position()); return e; });
            if (made != null) level.addFreshEntity(made);
        }
    }

    /** Chemical X spawns a skull spirit first and looks the conversion up later, so this also survives config reloads. */
    @SuppressWarnings("unchecked")
    static void onJoin(EntityJoinLevelEvent event) {
        if (broken || event.getLevel().isClientSide || !SKULL_SPIRIT.equals(ForgeRegistries.ENTITY_TYPES.getKey(event.getEntity().getType()))) return;
        try {
            Class<?> configClass = Class.forName("fuzs.mutantmonsters.config.ServerConfig");
            Object holder = Class.forName("fuzs.mutantmonsters.MutantMonsters").getField("CONFIG").get(null);
            Object config = Class.forName("fuzs.puzzleslib.api.config.v3.ConfigHolder").getMethod("get", Class.class).invoke(holder, configClass);
            var field = configClass.getField("mutantXConversions");
            Map<EntityType<?>, EntityType<?>> map = new HashMap<>((Map<EntityType<?>, EntityType<?>>) field.get(config));
            boolean changed = false;
            for (EntityType<?> mutant : MutantExtra.mutants()) { // mutant_spider belongs to spider, and so on
                ResourceLocation plain = new ResourceLocation(ForgeRegistries.ENTITY_TYPES.getKey(mutant).getPath().substring("mutant_".length()));
                changed |= ForgeRegistries.ENTITY_TYPES.containsKey(plain) && map.putIfAbsent(ForgeRegistries.ENTITY_TYPES.getValue(plain), mutant) == null;
            }
            if (changed) field.set(config, map);
        } catch (ReflectiveOperationException | ClassCastException e) {
            broken = true;
            LogUtils.getLogger().warn("Mutant Monsters changed its config, Chemical X will not create Mutant Extra mobs", e);
        }
    }
}
