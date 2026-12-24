package net.fruitflymc.server.entity;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Collections;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Bedrock entity type registry.
 */
public final class EntityType {

    private static final AtomicInteger NEXT_ID = new AtomicInteger(1);
    private static final Map<String, EntityType> BY_NAME = new ConcurrentHashMap<>();

    public static final EntityType PLAYER = register("minecraft:player", 0.6f, 1.8f);
    public static final EntityType ZOMBIE = register("minecraft:zombie", 0.6f, 1.95f);
    public static final EntityType SKELETON = register("minecraft:skeleton", 0.6f, 1.99f);
    public static final EntityType CREEPER = register("minecraft:creeper", 0.6f, 1.7f);
    public static final EntityType SPIDER = register("minecraft:spider", 1.4f, 0.9f);
    public static final EntityType COW = register("minecraft:cow", 0.9f, 1.4f);
    public static final EntityType PIG = register("minecraft:pig", 0.9f, 0.9f);
    public static final EntityType SHEEP = register("minecraft:sheep", 0.9f, 1.3f);
    public static final EntityType CHICKEN = register("minecraft:chicken", 0.4f, 0.7f);
    public static final EntityType VILLAGER = register("minecraft:villager_v2", 0.6f, 1.9f);
    public static final EntityType IRON_GOLEM = register("minecraft:iron_golem", 1.4f, 2.7f);
    public static final EntityType ARMOR_STAND = register("minecraft:armor_stand", 0.5f, 1.975f);
    public static final EntityType ITEM = register("minecraft:item", 0.25f, 0.25f);
    public static final EntityType XP_ORB = register("minecraft:xp_orb", 0.25f, 0.25f);
    public static final EntityType FALLING_BLOCK = register("minecraft:falling_block", 0.98f, 0.98f);
    public static final EntityType ARROW = register("minecraft:arrow", 0.5f, 0.5f);
    public static final EntityType SNOWBALL = register("minecraft:snowball", 0.25f, 0.25f);
    public static final EntityType EGG = register("minecraft:egg", 0.25f, 0.25f);
    public static final EntityType ENDER_PEARL = register("minecraft:ender_pearl", 0.25f, 0.25f);
    public static final EntityType SPLASH_POTION = register("minecraft:splash_potion", 0.25f, 0.25f);
    public static final EntityType LINGERING_POTION = register("minecraft:lingering_potion", 0.25f, 0.25f);
    public static final EntityType XP_BOTTLE = register("minecraft:xp_bottle", 0.25f, 0.25f);
    public static final EntityType TNT = register("minecraft:tnt", 0.98f, 0.98f);
    public static final EntityType LIGHTNING_BOLT = register("minecraft:lightning_bolt", 0f, 0f);
    public static final EntityType AREA_EFFECT_CLOUD = register("minecraft:area_effect_cloud", 2.0f, 0.5f);
    public static final EntityType FIREWORKS_ROCKET = register("minecraft:fireworks_rocket", 0.25f, 0.25f);
    public static final EntityType ENDER_CRYSTAL = register("minecraft:ender_crystal", 2.0f, 2.0f);

    private final int id;
    private final String name;
    private final float width;
    private final float height;

    private EntityType(int id, @NotNull String name, float width, float height) {
        this.id = id;
        this.name = name;
        this.width = width;
        this.height = height;
    }

    public static @NotNull EntityType register(@NotNull String name, float width, float height) {
        String normalized = name.contains(":") ? name.toLowerCase(Locale.ROOT) : "minecraft:" + name.toLowerCase(Locale.ROOT);
        return BY_NAME.computeIfAbsent(normalized, n -> new EntityType(NEXT_ID.getAndIncrement(), n, width, height));
    }

    public static @Nullable EntityType fromNamespaceId(@NotNull String namespaceId) {
        String normalized = namespaceId.contains(":") ? namespaceId : "minecraft:" + namespaceId;
        return BY_NAME.get(normalized.toLowerCase(Locale.ROOT));
    }

    public static @NotNull Collection<EntityType> values() {
        return Collections.unmodifiableCollection(BY_NAME.values());
    }

    public int id() {
        return id;
    }

    public @NotNull String name() {
        return name;
    }

    public float width() {
        return width;
    }

    public float height() {
        return height;
    }

    @Override
    public String toString() {
        return name;
    }
}
