package net.fruitflymc.server.item;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.util.Map;

/**
 * Consumable food nutrition table.
 */
public record FoodInfo(int foodPoints, float saturation, boolean alwaysEdible, @NotNull Duration consumeDuration) {

    public static final Duration DEFAULT_EAT_DURATION = Duration.ofMillis(1600);

    private static final Map<String, FoodInfo> REGISTRY = Map.ofEntries(
            Map.entry("minecraft:apple", new FoodInfo(4, 2.4f, false, DEFAULT_EAT_DURATION)),
            Map.entry("minecraft:golden_apple", new FoodInfo(4, 9.6f, true, DEFAULT_EAT_DURATION)),
            Map.entry("minecraft:enchanted_golden_apple", new FoodInfo(4, 9.6f, true, DEFAULT_EAT_DURATION)),
            Map.entry("minecraft:melon_slice", new FoodInfo(2, 1.2f, false, DEFAULT_EAT_DURATION)),
            Map.entry("minecraft:sweet_berries", new FoodInfo(2, 1.2f, false, DEFAULT_EAT_DURATION)),
            Map.entry("minecraft:glow_berries", new FoodInfo(2, 0.4f, false, DEFAULT_EAT_DURATION)),
            Map.entry("minecraft:chorus_fruit", new FoodInfo(4, 2.4f, true, DEFAULT_EAT_DURATION)),
            Map.entry("minecraft:carrot", new FoodInfo(3, 3.6f, false, DEFAULT_EAT_DURATION)),
            Map.entry("minecraft:golden_carrot", new FoodInfo(6, 14.4f, false, DEFAULT_EAT_DURATION)),
            Map.entry("minecraft:potato", new FoodInfo(1, 0.6f, false, DEFAULT_EAT_DURATION)),
            Map.entry("minecraft:baked_potato", new FoodInfo(5, 6.0f, false, DEFAULT_EAT_DURATION)),
            Map.entry("minecraft:poisonous_potato", new FoodInfo(2, 1.2f, false, DEFAULT_EAT_DURATION)),
            Map.entry("minecraft:beetroot", new FoodInfo(1, 1.2f, false, DEFAULT_EAT_DURATION)),
            Map.entry("minecraft:dried_kelp", new FoodInfo(1, 0.6f, false, Duration.ofMillis(800))),
            Map.entry("minecraft:beef", new FoodInfo(3, 1.8f, false, DEFAULT_EAT_DURATION)),
            Map.entry("minecraft:cooked_beef", new FoodInfo(8, 12.8f, false, DEFAULT_EAT_DURATION)),
            Map.entry("minecraft:porkchop", new FoodInfo(3, 1.8f, false, DEFAULT_EAT_DURATION)),
            Map.entry("minecraft:cooked_porkchop", new FoodInfo(8, 12.8f, false, DEFAULT_EAT_DURATION)),
            Map.entry("minecraft:mutton", new FoodInfo(2, 1.2f, false, DEFAULT_EAT_DURATION)),
            Map.entry("minecraft:cooked_mutton", new FoodInfo(6, 9.6f, false, DEFAULT_EAT_DURATION)),
            Map.entry("minecraft:chicken", new FoodInfo(2, 1.2f, false, DEFAULT_EAT_DURATION)),
            Map.entry("minecraft:cooked_chicken", new FoodInfo(6, 7.2f, false, DEFAULT_EAT_DURATION)),
            Map.entry("minecraft:rabbit", new FoodInfo(3, 1.8f, false, DEFAULT_EAT_DURATION)),
            Map.entry("minecraft:cooked_rabbit", new FoodInfo(5, 6.0f, false, DEFAULT_EAT_DURATION)),
            Map.entry("minecraft:cod", new FoodInfo(2, 0.4f, false, DEFAULT_EAT_DURATION)),
            Map.entry("minecraft:cooked_cod", new FoodInfo(5, 6.0f, false, DEFAULT_EAT_DURATION)),
            Map.entry("minecraft:salmon", new FoodInfo(2, 0.4f, false, DEFAULT_EAT_DURATION)),
            Map.entry("minecraft:cooked_salmon", new FoodInfo(6, 9.6f, false, DEFAULT_EAT_DURATION)),
            Map.entry("minecraft:tropical_fish", new FoodInfo(1, 0.2f, false, DEFAULT_EAT_DURATION)),
            Map.entry("minecraft:pufferfish", new FoodInfo(1, 0.2f, false, DEFAULT_EAT_DURATION)),
            Map.entry("minecraft:bread", new FoodInfo(5, 6.0f, false, DEFAULT_EAT_DURATION)),
            Map.entry("minecraft:cookie", new FoodInfo(2, 0.4f, false, DEFAULT_EAT_DURATION)),
            Map.entry("minecraft:pumpkin_pie", new FoodInfo(8, 4.8f, false, DEFAULT_EAT_DURATION)),
            Map.entry("minecraft:mushroom_stew", new FoodInfo(6, 7.2f, false, DEFAULT_EAT_DURATION)),
            Map.entry("minecraft:beetroot_soup", new FoodInfo(6, 7.2f, false, DEFAULT_EAT_DURATION)),
            Map.entry("minecraft:rabbit_stew", new FoodInfo(10, 12.0f, false, DEFAULT_EAT_DURATION)),
            Map.entry("minecraft:suspicious_stew", new FoodInfo(6, 7.2f, true, DEFAULT_EAT_DURATION)),
            Map.entry("minecraft:rotten_flesh", new FoodInfo(4, 0.8f, false, DEFAULT_EAT_DURATION)),
            Map.entry("minecraft:spider_eye", new FoodInfo(2, 3.2f, false, DEFAULT_EAT_DURATION)),
            Map.entry("minecraft:honey_bottle", new FoodInfo(6, 1.2f, true, Duration.ofMillis(2000)))
    );

    public static @Nullable FoodInfo forMaterial(@NotNull Material material) {
        return REGISTRY.get(material.name());
    }
}
