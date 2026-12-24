package net.fruitflymc.server.world.biome;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Collections;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Bedrock biome definitions covering all 89 biomes from Fruitfly.
 */
public record Biome(int id, @NotNull String name, float temperature, float downfall) {

    private static final Map<Integer, Biome> BY_ID = new ConcurrentHashMap<>();
    private static final Map<String, Biome> BY_NAME = new ConcurrentHashMap<>();

    public static final Biome OCEAN = register(0, "minecraft:ocean", 0.5f, 0.5f);
    public static final Biome PLAINS = register(1, "minecraft:plains", 0.8f, 0.4f);
    public static final Biome DESERT = register(2, "minecraft:desert", 2.0f, 0.0f);
    public static final Biome WINDSWEPT_HILLS = register(3, "minecraft:extreme_hills", 0.2f, 0.3f);
    public static final Biome FOREST = register(4, "minecraft:forest", 0.7f, 0.8f);
    public static final Biome TAIGA = register(5, "minecraft:taiga", 0.25f, 0.8f);
    public static final Biome SWAMP = register(6, "minecraft:swampland", 0.8f, 0.9f);
    public static final Biome RIVER = register(7, "minecraft:river", 0.5f, 0.5f);
    public static final Biome NETHER_WASTES = register(8, "minecraft:hell", 2.0f, 0.0f);
    public static final Biome THE_END = register(9, "minecraft:the_end", 0.5f, 0.5f);
    public static final Biome LEGACY_FROZEN_OCEAN = register(10, "minecraft:legacy_frozen_ocean", 0.0f, 0.5f);
    public static final Biome FROZEN_RIVER = register(11, "minecraft:frozen_river", 0.0f, 0.5f);
    public static final Biome SNOWY_PLAINS = register(12, "minecraft:ice_plains", 0.0f, 0.5f);
    public static final Biome SNOWY_MOUNTAINS = register(13, "minecraft:ice_mountains", 0.0f, 0.5f);
    public static final Biome MUSHROOM_FIELDS = register(14, "minecraft:mushroom_island", 0.9f, 1.0f);
    public static final Biome MUSHROOM_FIELD_SHORE = register(15, "minecraft:mushroom_island_shore", 0.9f, 1.0f);
    public static final Biome BEACH = register(16, "minecraft:beach", 0.8f, 0.4f);
    public static final Biome DESERT_HILLS = register(17, "minecraft:desert_hills", 2.0f, 0.0f);
    public static final Biome WOODED_HILLS = register(18, "minecraft:forest_hills", 0.7f, 0.8f);
    public static final Biome TAIGA_HILLS = register(19, "minecraft:taiga_hills", 0.25f, 0.8f);
    public static final Biome MOUNTAIN_EDGE = register(20, "minecraft:extreme_hills_edge", 0.2f, 0.3f);
    public static final Biome JUNGLE = register(21, "minecraft:jungle", 0.95f, 0.9f);
    public static final Biome JUNGLE_HILLS = register(22, "minecraft:jungle_hills", 0.95f, 0.9f);
    public static final Biome JUNGLE_EDGE = register(23, "minecraft:jungle_edge", 0.95f, 0.8f);
    public static final Biome DEEP_OCEAN = register(24, "minecraft:deep_ocean", 0.5f, 0.5f);
    public static final Biome STONY_SHORE = register(25, "minecraft:stone_beach", 0.2f, 0.3f);
    public static final Biome SNOWY_BEACH = register(26, "minecraft:cold_beach", 0.05f, 0.3f);
    public static final Biome BIRCH_FOREST = register(27, "minecraft:birch_forest", 0.6f, 0.6f);
    public static final Biome BIRCH_FOREST_HILLS = register(28, "minecraft:birch_forest_hills", 0.6f, 0.6f);
    public static final Biome DARK_FOREST = register(29, "minecraft:roofed_forest", 0.7f, 0.8f);
    public static final Biome SNOWY_TAIGA = register(30, "minecraft:cold_taiga", -0.5f, 0.4f);
    public static final Biome SNOWY_TAIGA_HILLS = register(31, "minecraft:cold_taiga_hills", -0.5f, 0.4f);
    public static final Biome OLD_GROWTH_PINE_TAIGA = register(32, "minecraft:mega_taiga", 0.3f, 0.8f);
    public static final Biome GIANT_TREE_TAIGA_HILLS = register(33, "minecraft:mega_taiga_hills", 0.3f, 0.8f);
    public static final Biome WINDSWEPT_FOREST = register(34, "minecraft:extreme_hills_plus_trees", 0.2f, 0.3f);
    public static final Biome SAVANNA = register(35, "minecraft:savanna", 1.2f, 0.0f);
    public static final Biome SAVANNA_PLATEAU = register(36, "minecraft:savanna_plateau", 1.0f, 0.0f);
    public static final Biome BADLANDS = register(37, "minecraft:mesa", 2.0f, 0.0f);
    public static final Biome WOODED_BADLANDS_PLATEAU = register(38, "minecraft:mesa_plateau_stone", 2.0f, 0.0f);
    public static final Biome BADLANDS_PLATEAU = register(39, "minecraft:mesa_plateau", 2.0f, 0.0f);
    public static final Biome WARM_OCEAN = register(40, "minecraft:warm_ocean", 0.5f, 0.5f);
    public static final Biome DEEP_WARM_OCEAN = register(41, "minecraft:deep_warm_ocean", 0.5f, 0.5f);
    public static final Biome LUKEWARM_OCEAN = register(42, "minecraft:lukewarm_ocean", 0.5f, 0.5f);
    public static final Biome DEEP_LUKEWARM_OCEAN = register(43, "minecraft:deep_lukewarm_ocean", 0.5f, 0.5f);
    public static final Biome COLD_OCEAN = register(44, "minecraft:cold_ocean", 0.5f, 0.5f);
    public static final Biome DEEP_COLD_OCEAN = register(45, "minecraft:deep_cold_ocean", 0.5f, 0.5f);
    public static final Biome FROZEN_OCEAN = register(46, "minecraft:frozen_ocean", 0.0f, 0.5f);
    public static final Biome DEEP_FROZEN_OCEAN = register(47, "minecraft:deep_frozen_ocean", 0.5f, 0.5f);
    public static final Biome BAMBOO_JUNGLE = register(48, "minecraft:bamboo_jungle", 0.95f, 0.9f);
    public static final Biome BAMBOO_JUNGLE_HILLS = register(49, "minecraft:bamboo_jungle_hills", 0.95f, 0.9f);
    public static final Biome SUNFLOWER_PLAINS = register(129, "minecraft:sunflower_plains", 0.8f, 0.4f);
    public static final Biome DESERT_LAKES = register(130, "minecraft:desert_mutated", 2.0f, 0.0f);
    public static final Biome WINDSWEPT_GRAVELLY_HILLS = register(131, "minecraft:extreme_hills_mutated", 0.2f, 0.3f);
    public static final Biome FLOWER_FOREST = register(132, "minecraft:flower_forest", 0.7f, 0.8f);
    public static final Biome TAIGA_MOUNTAINS = register(133, "minecraft:taiga_mutated", 0.25f, 0.8f);
    public static final Biome SWAMP_HILLS = register(134, "minecraft:swampland_mutated", 0.8f, 0.5f);
    public static final Biome ICE_SPIKES = register(140, "minecraft:ice_plains_spikes", 0.0f, 1.0f);
    public static final Biome MODIFIED_JUNGLE = register(149, "minecraft:jungle_mutated", 0.95f, 0.9f);
    public static final Biome MODIFIED_JUNGLE_EDGE = register(151, "minecraft:jungle_edge_mutated", 0.95f, 0.8f);
    public static final Biome OLD_GROWTH_BIRCH_FOREST = register(155, "minecraft:birch_forest_mutated", 0.6f, 0.6f);
    public static final Biome TALL_BIRCH_HILLS = register(156, "minecraft:birch_forest_hills_mutated", 0.7f, 0.8f);
    public static final Biome DARK_FOREST_HILLS = register(157, "minecraft:roofed_forest_mutated", 0.7f, 0.8f);
    public static final Biome SNOWY_TAIGA_MOUNTAINS = register(158, "minecraft:cold_taiga_mutated", -0.5f, 0.4f);
    public static final Biome OLD_GROWTH_SPRUCE_TAIGA = register(160, "minecraft:redwood_taiga_mutated", 0.25f, 0.8f);
    public static final Biome GIANT_SPRUCE_TAIGA_HILLS = register(161, "minecraft:redwood_taiga_hills_mutated", 0.3f, 0.8f);
    public static final Biome GRAVELLY_MOUNTAINS_PLUS = register(162, "minecraft:extreme_hills_plus_trees_mutated", 0.2f, 0.3f);
    public static final Biome WINDSWEPT_SAVANNA = register(163, "minecraft:savanna_mutated", 2.0f, 0.0f);
    public static final Biome SHATTERED_SAVANNA_PLATEAU = register(164, "minecraft:savanna_plateau_mutated", 1.0f, 0.5f);
    public static final Biome ERODED_BADLANDS = register(165, "minecraft:mesa_bryce", 2.0f, 0.0f);
    public static final Biome MODIFIED_WOODED_BADLANDS_PLATEAU = register(166, "minecraft:mesa_plateau_stone_mutated", 2.0f, 0.0f);
    public static final Biome MODIFIED_BADLANDS_PLATEAU = register(167, "minecraft:mesa_plateau_mutated", 2.0f, 0.0f);
    public static final Biome SOUL_SAND_VALLEY = register(178, "minecraft:soulsand_valley", 2.0f, 0.0f);
    public static final Biome CRIMSON_FOREST = register(179, "minecraft:crimson_forest", 2.0f, 0.0f);
    public static final Biome WARPED_FOREST = register(180, "minecraft:warped_forest", 2.0f, 0.0f);
    public static final Biome BASALT_DELTAS = register(181, "minecraft:basalt_deltas", 2.0f, 0.0f);
    public static final Biome JAGGED_PEAKS = register(182, "minecraft:jagged_peaks", -0.7f, 0.9f);
    public static final Biome FROZEN_PEAKS = register(183, "minecraft:frozen_peaks", -0.7f, 0.9f);
    public static final Biome SNOWY_SLOPES = register(184, "minecraft:snowy_slopes", -0.3f, 0.9f);
    public static final Biome GROVE = register(185, "minecraft:grove", -0.2f, 0.8f);
    public static final Biome MEADOW = register(186, "minecraft:meadow", 0.3f, 0.8f);
    public static final Biome LUSH_CAVES = register(187, "minecraft:lush_caves", 0.9f, 0.0f);
    public static final Biome DRIPSTONE_CAVES = register(188, "minecraft:dripstone_caves", 0.2f, 0.0f);
    public static final Biome STONY_PEAKS = register(189, "minecraft:stony_peaks", 1.0f, 0.3f);
    public static final Biome DEEP_DARK = register(190, "minecraft:deep_dark", 0.8f, 0.4f);
    public static final Biome MANGROVE_SWAMP = register(191, "minecraft:mangrove_swamp", 0.8f, 0.9f);
    public static final Biome CHERRY_GROVE = register(192, "minecraft:cherry_grove", 0.3f, 0.8f);
    public static final Biome PALE_GARDEN = register(193, "minecraft:pale_garden", 0.7f, 0.8f);
    public static final Biome SULFUR_CAVES = register(194, "minecraft:sulfur_caves", 0.8f, 0.4f);
    public static final Biome DAPPLED_FOREST = register(195, "minecraft:dappled_forest", 0.6f, 0.6f);
    public static final Biome ICE_CAVES = register(196, "minecraft:ice_caves", 0.0f, 0.0f);

    public static @NotNull Biome register(int id, @NotNull String name, float temperature, float downfall) {
        String normalized = name.contains(":") ? name.toLowerCase(Locale.ROOT) : "minecraft:" + name.toLowerCase(Locale.ROOT);
        Biome biome = new Biome(id, normalized, temperature, downfall);
        BY_ID.put(id, biome);
        BY_NAME.put(normalized, biome);
        return biome;
    }

    public static @NotNull Biome fromId(int id) {
        return BY_ID.getOrDefault(id, PLAINS);
    }

    public static @Nullable Biome fromName(@NotNull String name) {
        String normalized = name.contains(":") ? name.toLowerCase(Locale.ROOT) : "minecraft:" + name.toLowerCase(Locale.ROOT);
        return BY_NAME.get(normalized);
    }

    public static @NotNull Collection<Biome> values() {
        return Collections.unmodifiableCollection(BY_ID.values());
    }

    public boolean canRain() {
        return downfall > 0.0f && temperature >= 0.15f;
    }

    public boolean canSnow() {
        return downfall > 0.0f && temperature < 0.15f;
    }
}
