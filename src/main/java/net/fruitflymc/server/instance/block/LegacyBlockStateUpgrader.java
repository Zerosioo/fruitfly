package net.fruitflymc.server.instance.block;

import org.cloudburstmc.nbt.NBTInputStream;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.BufferedInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;

/**
 * Upgrades pre-1.13 legacy block {@code (name, meta)} pairs to modern Bedrock block states
 * using {@code fruitfly/legacy_states.nbt}.
 */
public final class LegacyBlockStateUpgrader {

    private record LegacyKey(@NotNull String name, int meta) {
    }

    public record UpgradedState(@NotNull String name, @NotNull Map<String, String> properties, int version) {
    }

    private static volatile @Nullable LegacyBlockStateUpgrader INSTANCE;

    private final Map<LegacyKey, UpgradedState> mappings;

    private LegacyBlockStateUpgrader(@NotNull Map<LegacyKey, UpgradedState> mappings) {
        this.mappings = Collections.unmodifiableMap(mappings);
    }

    public static @NotNull LegacyBlockStateUpgrader get() {
        LegacyBlockStateUpgrader inst = INSTANCE;
        if (inst == null) {
            synchronized (LegacyBlockStateUpgrader.class) {
                inst = INSTANCE;
                if (inst == null) {
                    inst = load();
                    INSTANCE = inst;
                }
            }
        }
        return inst;
    }

    private static @NotNull LegacyBlockStateUpgrader load() {
        Map<LegacyKey, UpgradedState> map = new HashMap<>(4096);
        try (InputStream raw = LegacyBlockStateUpgrader.class.getClassLoader().getResourceAsStream("fruitfly/legacy_states.nbt")) {
            if (raw != null) {
                try (NBTInputStream in = NbtUtils.createNetworkReader(new BufferedInputStream(raw, 32768))) {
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
                        NbtMap legacy = tag.getCompound("legacy");
                        NbtMap updated = tag.getCompound("updated");
                        if (legacy == null || updated == null) {
                            continue;
                        }
                        String oldName = legacy.getString("name", "").toLowerCase(Locale.ROOT);
                        int oldMeta = legacy.getShort("meta", (short) 0);
                        String newName = updated.getString("name", "").toLowerCase(Locale.ROOT);
                        if (oldName.isEmpty() || newName.isEmpty()) {
                            continue;
                        }
                        Map<String, String> props = VanillaBlockRegistry.nbtStatesToStringMap(updated.getCompound("states"));
                        int ver = updated.getInt("version", 0);
                        map.put(new LegacyKey(oldName, oldMeta), new UpgradedState(newName, props, ver));
                    }
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load fruitfly/legacy_states.nbt", e);
        }
        return new LegacyBlockStateUpgrader(map);
    }

    public @NotNull Optional<UpgradedState> upgrade(@NotNull String name, int meta) {
        String lower = name.toLowerCase(Locale.ROOT);
        String normalized = lower.contains(":") ? lower : "minecraft:" + lower;
        UpgradedState exact = mappings.get(new LegacyKey(normalized, meta));
        if (exact != null) {
            return Optional.of(exact);
        }
        UpgradedState zero = mappings.get(new LegacyKey(normalized, 0));
        return Optional.ofNullable(zero);
    }

    public int size() {
        return mappings.size();
    }
}
