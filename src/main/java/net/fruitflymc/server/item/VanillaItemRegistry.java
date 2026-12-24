package net.fruitflymc.server.item;

import org.cloudburstmc.nbt.NBTInputStream;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtUtils;
import org.cloudburstmc.protocol.bedrock.data.definitions.ItemDefinition;
import org.cloudburstmc.protocol.bedrock.data.definitions.SimpleItemDefinition;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemVersion;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;

/**
 * Lazy-loaded registry of all vanilla Bedrock items from {@code fruitfly/vanilla_items.nbt}
 *.
 */
public final class VanillaItemRegistry {

    public record ItemEntry(
            @NotNull String name,
            int runtimeId,
            boolean componentBased,
            int version,
            @NotNull NbtMap componentData
    ) {
        public @NotNull ItemDefinition toBedrockDefinition() {
            return new SimpleItemDefinition(
                    name,
                    runtimeId,
                    ItemVersion.from(version),
                    componentBased,
                    componentData.isEmpty() ? null : componentData
            );
        }
    }

    private static volatile @Nullable VanillaItemRegistry INSTANCE;

    private final Map<String, ItemEntry> byName;
    private final Map<Integer, ItemEntry> byRuntimeId;
    private final List<ItemDefinition> bedrockDefinitions;

    private VanillaItemRegistry(
            @NotNull Map<String, ItemEntry> byName,
            @NotNull Map<Integer, ItemEntry> byRuntimeId,
            @NotNull List<ItemDefinition> bedrockDefinitions
    ) {
        this.byName = Collections.unmodifiableMap(byName);
        this.byRuntimeId = Collections.unmodifiableMap(byRuntimeId);
        this.bedrockDefinitions = List.copyOf(bedrockDefinitions);
    }

    public static @NotNull VanillaItemRegistry get() {
        VanillaItemRegistry inst = INSTANCE;
        if (inst == null) {
            synchronized (VanillaItemRegistry.class) {
                inst = INSTANCE;
                if (inst == null) {
                    inst = load();
                    INSTANCE = inst;
                }
            }
        }
        return inst;
    }

    private static @NotNull VanillaItemRegistry load() {
        Map<String, ItemEntry> names = new LinkedHashMap<>(2048);
        Map<Integer, ItemEntry> rids = new LinkedHashMap<>(2048);
        List<ItemDefinition> defs = new ArrayList<>(2048);

        try (InputStream raw = VanillaItemRegistry.class.getClassLoader().getResourceAsStream("fruitfly/vanilla_items.nbt")) {
            if (raw != null) {
                try (NBTInputStream in = NbtUtils.createNetworkReader(new BufferedInputStream(raw, 32768))) {
                    Object tag = in.readTag();
                    if (tag instanceof NbtMap root) {
                        for (Map.Entry<String, Object> e : root.entrySet()) {
                            if (!(e.getValue() instanceof NbtMap data)) continue;
                            String name = normalize(e.getKey());
                            int runtimeId = data.getInt("runtime_id", 0);
                            boolean componentBased = data.getBoolean("component_based", false);
                            int version = data.getInt("version", 0);
                            NbtMap componentData = data.getCompound("data", NbtMap.EMPTY);
                            ItemEntry entry = new ItemEntry(name, runtimeId, componentBased, version, componentData);
                            names.put(name, entry);
                            rids.putIfAbsent(runtimeId, entry);
                            defs.add(entry.toBedrockDefinition());
                        }
                    }
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load fruitfly/vanilla_items.nbt", e);
        }

        return new VanillaItemRegistry(names, rids, defs);
    }

    public @Nullable ItemEntry get(@NotNull String name) {
        return byName.get(normalize(name));
    }

    public @Nullable ItemEntry getByRuntimeId(int runtimeId) {
        return byRuntimeId.get(runtimeId);
    }

    public int runtimeId(@NotNull String name, int fallback) {
        ItemEntry entry = get(name);
        return entry != null ? entry.runtimeId() : fallback;
    }

    public boolean isKnown(@NotNull String name) {
        return byName.containsKey(normalize(name));
    }

    public int size() {
        return byName.size();
    }

    public @NotNull Set<String> allItemNames() {
        return byName.keySet();
    }

    public @NotNull List<ItemDefinition> toBedrockItemDefinitions() {
        return bedrockDefinitions;
    }

    private static String normalize(@NotNull String name) {
        String lower = name.toLowerCase(Locale.ROOT);
        return lower.contains(":") ? lower : "minecraft:" + lower;
    }
}
