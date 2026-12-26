package io.github.mutantextra;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashMap;
import java.util.Map;

/** Teaches Mutant Monsters' Chemical X about our mutants. Its conversions are a config map without an API, hence the reflection. */
final class ChemicalXCompat {
    static final String MOD = "mutantmonsters";
    private static final ResourceLocation SKULL_SPIRIT = new ResourceLocation(MOD, "skull_spirit");
    private static boolean broken;

    private ChemicalXCompat() {}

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
            boolean changed = map.putIfAbsent(EntityType.SPIDER, MutantExtra.SPIDER.get()) == null;
            changed |= map.putIfAbsent(EntityType.DROWNED, MutantExtra.DROWNED.get()) == null;
            changed |= map.putIfAbsent(EntityType.SLIME, MutantExtra.SLIME.get()) == null;
            changed |= map.putIfAbsent(EntityType.WITCH, MutantExtra.WITCH.get()) == null;
            changed |= map.putIfAbsent(EntityType.PIGLIN, MutantExtra.PIGLIN.get()) == null;
            changed |= map.putIfAbsent(EntityType.GHAST, MutantExtra.GHAST.get()) == null;
            changed |= map.putIfAbsent(EntityType.GUARDIAN, MutantExtra.GUARDIAN.get()) == null;
            changed |= map.putIfAbsent(EntityType.STRAY, MutantExtra.STRAY.get()) == null;
            changed |= map.putIfAbsent(EntityType.SILVERFISH, MutantExtra.SILVERFISH.get()) == null;
            changed |= map.putIfAbsent(EntityType.ENDERMITE, MutantExtra.ENDERMITE.get()) == null;
            changed |= map.putIfAbsent(EntityType.MAGMA_CUBE, MutantExtra.MAGMA_CUBE.get()) == null;
            changed |= map.putIfAbsent(EntityType.WOLF, MutantExtra.WOLF.get()) == null;
            changed |= map.putIfAbsent(EntityType.CHICKEN, MutantExtra.CHICKEN.get()) == null;
            changed |= map.putIfAbsent(EntityType.SHEEP, MutantExtra.SHEEP.get()) == null;
            changed |= map.putIfAbsent(EntityType.COW, MutantExtra.COW.get()) == null;
            changed |= map.putIfAbsent(EntityType.BEE, MutantExtra.BEE.get()) == null;
            changed |= map.putIfAbsent(EntityType.RABBIT, MutantExtra.RABBIT.get()) == null;
            changed |= map.putIfAbsent(EntityType.VILLAGER, MutantExtra.VILLAGER.get()) == null;
            changed |= map.putIfAbsent(EntityType.IRON_GOLEM, MutantExtra.GOLEM.get()) == null;
            changed |= map.putIfAbsent(EntityType.EVOKER, MutantExtra.EVOKER.get()) == null;
            changed |= map.putIfAbsent(EntityType.VINDICATOR, MutantExtra.VINDICATOR.get()) == null;
            changed |= map.putIfAbsent(EntityType.PILLAGER, MutantExtra.PILLAGER.get()) == null;
            changed |= map.putIfAbsent(EntityType.RAVAGER, MutantExtra.RAVAGER.get()) == null;
            if (changed) field.set(config, map);
        } catch (ReflectiveOperationException | ClassCastException e) {
            broken = true;
            LogUtils.getLogger().warn("Mutant Monsters changed its config, Chemical X will not create Mutant Extra mobs", e);
        }
    }
}
