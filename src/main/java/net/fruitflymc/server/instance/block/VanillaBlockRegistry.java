package net.fruitflymc.server.instance.block;

import org.cloudburstmc.nbt.NBTInputStream;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtType;
import org.cloudburstmc.nbt.NbtUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.BufferedInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;

/**
 * Lazy-loaded registry of all vanilla Bedrock block states ({@code fruitfly/block_states.nbt})
 * and data-driven vanilla blocks ({@code fruitfly/data_driven_blocks.nbt}).
 */
public final class VanillaBlockRegistry {

    public record BlockStateEntry(
            @NotNull String name,
            @NotNull Map<String, String> properties,
            int version,
            int paletteIndex
    ) {
    }

    public record DataDrivenBlock(
            @NotNull String name,
            @NotNull NbtMap components
    ) {
    }

    private static volatile @Nullable VanillaBlockRegistry INSTANCE;

    private final List<BlockStateEntry> states;
    private final Map<String, BlockStateEntry> defaultStates;
    private final List<DataDrivenBlock> dataDrivenBlocks;

    private VanillaBlockRegistry(
            @NotNull List<BlockStateEntry> states,
            @NotNull Map<String, BlockStateEntry> defaultStates,
            @NotNull List<DataDrivenBlock> dataDrivenBlocks
    ) {
        this.states = List.copyOf(states);
        this.defaultStates = Collections.unmodifiableMap(defaultStates);
        this.dataDrivenBlocks = List.copyOf(dataDrivenBlocks);
    }

    public static @NotNull VanillaBlockRegistry get() {
        VanillaBlockRegistry inst = INSTANCE;
        if (inst == null) {
            synchronized (VanillaBlockRegistry.class) {
                inst = INSTANCE;
                if (inst == null) {
                    inst = load();
                    INSTANCE = inst;
                }
            }
        }
        return inst;
    }

    private static @NotNull VanillaBlockRegistry load() {
        List<BlockStateEntry> entries = new ArrayList<>(18000);
        Map<String, BlockStateEntry> defaults = new LinkedHashMap<>(2048);

        try (InputStream raw = VanillaBlockRegistry.class.getClassLoader().getResourceAsStream("fruitfly/block_states.nbt")) {
            if (raw != null) {
                try (NBTInputStream in = NbtUtils.createNetworkReader(new BufferedInputStream(raw, 65536))) {
                    int idx = 0;
                    while (true) {
                        Object obj;
                        try {
                            obj = in.readTag();
                        } catch (EOFException eof) {
                            break;
                        }
                        if (!(obj instanceof NbtMap tag)) {
                            continue;
                        }
                        String name = tag.getString("name", "").toLowerCase(Locale.ROOT);
                        if (name.isEmpty()) {
                            continue;
                        }
                        NbtMap statesTag = tag.getCompound("states");
                        Map<String, String> props = nbtStatesToStringMap(statesTag);
                        int version = tag.getInt("version", 0);
                        BlockStateEntry entry = new BlockStateEntry(name, props, version, idx++);
                        entries.add(entry);
                        defaults.putIfAbsent(name, entry);
                    }
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load fruitfly/block_states.nbt", e);
        }

        List<DataDrivenBlock> ddb = new ArrayList<>();
        try (InputStream raw = VanillaBlockRegistry.class.getClassLoader().getResourceAsStream("fruitfly/data_driven_blocks.nbt")) {
            if (raw != null) {
                try (NBTInputStream in = NbtUtils.createReaderLE(new BufferedInputStream(raw, 16384))) {
                    Object obj = in.readTag();
                    if (obj instanceof NbtMap root) {
                        List<NbtMap> list = root.getList("blocks", NbtType.COMPOUND);
                        if (list != null) {
                            for (NbtMap b : list) {
                                String name = b.getString("name", "").toLowerCase(Locale.ROOT);
                                NbtMap comp = b.getCompound("components", NbtMap.EMPTY);
                                if (!name.isEmpty()) {
                                    ddb.add(new DataDrivenBlock(name, comp));
                                }
                            }
                        }
                    }
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load fruitfly/data_driven_blocks.nbt", e);
        }

        return new VanillaBlockRegistry(entries, defaults, ddb);
    }

    public static @NotNull Map<String, String> nbtStatesToStringMap(@Nullable NbtMap states) {
        if (states == null || states.isEmpty()) {
            return Map.of();
        }
        TreeMap<String, String> map = new TreeMap<>();
        for (Map.Entry<String, Object> e : states.entrySet()) {
            Object v = e.getValue();
            if (v instanceof Byte b) {
                map.put(e.getKey(), b != 0 ? "true" : "false");
            } else if (v instanceof Boolean b) {
                map.put(e.getKey(), b ? "true" : "false");
            } else if (v != null) {
                map.put(e.getKey(), v.toString());
            }
        }
        return Collections.unmodifiableMap(map);
    }

    public @NotNull List<BlockStateEntry> allStates() {
        return states;
    }

    public @NotNull Set<String> allBlockNames() {
        return defaultStates.keySet();
    }

    public boolean isKnownBlock(@NotNull String name) {
        return defaultStates.containsKey(normalize(name));
    }

    public @Nullable BlockStateEntry defaultState(@NotNull String name) {
        return defaultStates.get(normalize(name));
    }

    public @NotNull Map<String, String> defaultProperties(@NotNull String name) {
        BlockStateEntry entry = defaultState(name);
        return entry != null ? entry.properties() : Map.of();
    }

    public @NotNull Map<String, String> fillMissingProperties(
            @NotNull String name,
            @NotNull Map<String, String> partial
    ) {
        Map<String, String> defaults = defaultProperties(name);
        if (defaults.isEmpty()) {
            return partial;
        }
        if (partial.isEmpty()) {
            return defaults;
        }
        Map<String, String> merged = new TreeMap<>(defaults);
        merged.putAll(partial);
        return Collections.unmodifiableMap(merged);
    }

    public @NotNull List<DataDrivenBlock> dataDrivenBlocks() {
        return dataDrivenBlocks;
    }

    private static @NotNull String normalize(@NotNull String name) {
        String lower = name.toLowerCase(Locale.ROOT);
        return lower.contains(":") ? lower : "minecraft:" + lower;
    }
}
