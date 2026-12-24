package net.fruitflymc.server.instance.block;

import net.fruitflymc.server.network.BedrockBlockPalette;
import net.fruitflymc.server.tag.Tag;
import net.fruitflymc.server.tag.TagHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Internal implementation of {@link Block}, backed by {@link VanillaBlockRegistry}
 * default states and deterministic FNV-1a Bedrock block runtime IDs.
 */
final class BlockImpl implements Block {

    private static final AtomicInteger NEXT_ID = new AtomicInteger(0);
    private static final Map<String, BlockImpl> BY_NAME = new ConcurrentHashMap<>();
    private static final Map<Integer, BlockImpl> BY_STATE_ID = new ConcurrentHashMap<>();

    private final int id;
    private final int stateId;
    private final String name;
    private final boolean solid;
    private final boolean liquid;
    private final boolean air;
    private final Map<String, String> properties;
    private final TagHandler tagHandler;
    private final @Nullable BlockHandler handler;
    private final BlockImpl defaultState;

    private BlockImpl(
            int id,
            int stateId,
            @NotNull String name,
            boolean solid,
            boolean liquid,
            boolean air,
            @NotNull Map<String, String> properties,
            @NotNull TagHandler tagHandler,
            @Nullable BlockHandler handler,
            @Nullable BlockImpl defaultState
    ) {
        this.id = id;
        this.stateId = stateId;
        this.name = name;
        this.solid = solid;
        this.liquid = liquid;
        this.air = air;
        this.properties = Map.copyOf(properties);
        this.tagHandler = tagHandler;
        this.handler = handler;
        this.defaultState = defaultState == null ? this : defaultState;
    }

    static BlockImpl register(@NotNull String name, boolean solid, boolean liquid, boolean air) {
        String normalized = normalize(name);
        return BY_NAME.computeIfAbsent(normalized, n -> {
            int id = NEXT_ID.getAndIncrement();
            Map<String, String> props = VanillaBlockRegistry.get().defaultProperties(n);
            int hash = BedrockBlockPalette.computeHash(n, props);
            BlockImpl block = new BlockImpl(
                    id,
                    hash,
                    n,
                    solid,
                    liquid,
                    air,
                    props,
                    TagHandler.newConcurrent(),
                    null,
                    null
            );
            BY_STATE_ID.putIfAbsent(hash, block);
            BedrockBlockPalette.register(block, hash);
            return block;
        });
    }

    static @Nullable Block fromNamespaceId(@NotNull String namespaceId) {
        String lower = normalize(namespaceId);
        BlockImpl existing = BY_NAME.get(lower);
        if (existing != null) {
            return existing;
        }
        VanillaBlockRegistry.BlockStateEntry vanilla = VanillaBlockRegistry.get().defaultState(lower);
        if (vanilla == null) {
            return null;
        }
        return registerWithDefaults(lower, vanilla.properties());
    }

    static @NotNull Block fromNamespaceIdOrRegister(@NotNull String namespaceId) {
        String lower = normalize(namespaceId);
        Block existing = fromNamespaceId(lower);
        if (existing != null) {
            return existing;
        }
        boolean isAir = "minecraft:air".equals(lower);
        boolean isLiquid = isLiquidName(lower);
        return register(lower, inferSolid(lower, isLiquid, isAir), isLiquid, isAir);
    }

    private static BlockImpl registerWithDefaults(@NotNull String lower, @NotNull Map<String, String> defaultProps) {
        return BY_NAME.computeIfAbsent(lower, n -> {
            int id = NEXT_ID.getAndIncrement();
            boolean isAir = "minecraft:air".equals(n);
            boolean isLiquid = isLiquidName(n);
            boolean solid = inferSolid(n, isLiquid, isAir);
            int hash = BedrockBlockPalette.computeHash(n, defaultProps);
            BlockImpl block = new BlockImpl(
                    id,
                    hash,
                    n,
                    solid,
                    isLiquid,
                    isAir,
                    defaultProps,
                    TagHandler.newConcurrent(),
                    null,
                    null
            );
            BY_STATE_ID.putIfAbsent(hash, block);
            BedrockBlockPalette.register(block, hash);
            return block;
        });
    }

    static @NotNull Block fromStateId(int stateId) {
        BlockImpl impl = BY_STATE_ID.get(stateId);
        if (impl != null) {
            return impl;
        }
        return BedrockBlockPalette.fromRuntimeId(stateId);
    }

    static @NotNull Collection<Block> values() {
        return Collections.unmodifiableCollection(BY_NAME.values());
    }

    private static String normalize(@NotNull String name) {
        String lower = name.toLowerCase(Locale.ROOT);
        return lower.contains(":") ? lower : "minecraft:" + lower;
    }

    private static boolean isLiquidName(@NotNull String lower) {
        return "minecraft:water".equals(lower) || "minecraft:flowing_water".equals(lower)
                || "minecraft:lava".equals(lower) || "minecraft:flowing_lava".equals(lower);
    }

    private static boolean inferSolid(@NotNull String lower, boolean isLiquid, boolean isAir) {
        if (isAir || isLiquid) return false;
        return !lower.equals("minecraft:fire")
                && !lower.equals("minecraft:soul_fire")
                && !lower.equals("minecraft:torch")
                && !lower.equals("minecraft:soul_torch")
                && !lower.equals("minecraft:redstone_torch")
                && !lower.equals("minecraft:unlit_redstone_torch")
                && !lower.equals("minecraft:redstone_wire")
                && !lower.equals("minecraft:short_grass")
                && !lower.equals("minecraft:tallgrass")
                && !lower.equals("minecraft:portal")
                && !lower.equals("minecraft:end_portal")
                && !lower.endsWith("_sapling")
                && !lower.endsWith("_button");
    }

    @Override
    public @NotNull String name() {
        return name;
    }

    @Override
    public int id() {
        return id;
    }

    @Override
    public int stateId() {
        return stateId;
    }

    @Override
    public boolean isSolid() {
        return solid;
    }

    @Override
    public boolean isLiquid() {
        return liquid;
    }

    @Override
    public boolean isAir() {
        return air;
    }

    @Override
    public @NotNull Block defaultState() {
        return defaultState;
    }

    @Override
    public @NotNull Map<String, String> properties() {
        return properties;
    }

    @Override
    public @Nullable String getProperty(@NotNull String key) {
        return properties.get(key);
    }

    @Override
    public @NotNull Block withProperty(@NotNull String key, @NotNull String value) {
        TreeMap<String, String> next = new TreeMap<>(this.properties);
        next.put(key, value);
        int hash = BedrockBlockPalette.computeHash(name, next);
        BlockImpl variant = new BlockImpl(id, hash, name, solid, liquid, air, next, tagHandler.newHandler(), handler, defaultState);
        BY_STATE_ID.putIfAbsent(hash, variant);
        BedrockBlockPalette.register(variant, hash);
        return variant;
    }

    @Override
    public @NotNull Block withProperties(@NotNull Map<String, String> properties) {
        TreeMap<String, String> next = new TreeMap<>(this.properties);
        next.putAll(properties);
        int hash = BedrockBlockPalette.computeHash(name, next);
        BlockImpl variant = new BlockImpl(id, hash, name, solid, liquid, air, next, tagHandler.newHandler(), handler, defaultState);
        BY_STATE_ID.putIfAbsent(hash, variant);
        BedrockBlockPalette.register(variant, hash);
        return variant;
    }

    @Override
    public <T> @NotNull Block withTag(@NotNull Tag<T> tag, @Nullable T value) {
        TagHandler next = tagHandler.newHandler();
        next.setTag(tag, value);
        return new BlockImpl(id, stateId, name, solid, liquid, air, properties, next, handler, defaultState);
    }

    @Override
    public @NotNull Block withHandler(@Nullable BlockHandler handler) {
        return new BlockImpl(id, stateId, name, solid, liquid, air, properties, tagHandler.newHandler(), handler, defaultState);
    }

    @Override
    public @Nullable BlockHandler handler() {
        return handler;
    }

    @Override
    public <T> @Nullable T getTag(@NotNull Tag<T> tag) {
        return tagHandler.getTag(tag);
    }

    @Override
    public boolean hasTag(@NotNull Tag<?> tag) {
        return tagHandler.hasTag(tag);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BlockImpl other)) return false;
        return name.equals(other.name) && properties.equals(other.properties);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, properties);
    }

    @Override
    public String toString() {
        return properties.isEmpty() ? name : name + properties;
    }
}
