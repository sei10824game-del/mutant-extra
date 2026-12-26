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
