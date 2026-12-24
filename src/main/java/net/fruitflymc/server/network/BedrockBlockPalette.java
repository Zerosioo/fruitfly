package net.fruitflymc.server.network;

import net.fruitflymc.server.instance.block.Block;
import net.fruitflymc.server.instance.block.VanillaBlockRegistry;
import org.cloudburstmc.nbt.NBTOutputStream;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtUtils;
import org.cloudburstmc.protocol.bedrock.data.definitions.BlockDefinition;
import org.cloudburstmc.protocol.bedrock.data.definitions.SimpleBlockDefinition;
import org.cloudburstmc.protocol.common.SimpleDefinitionRegistry;
import org.jetbrains.annotations.NotNull;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Computes Bedrock FNV-1a 32-bit hashed block runtime IDs (used when
 * {@code blockNetworkIdsHashed = true} in {@code StartGamePacket}).
 */
public final class BedrockBlockPalette {

    private static final int FNV1_32_INIT = 0x811c9dc5;
    private static final int FNV1_PRIME_32 = 0x01000193;

    private static final Map<Block, Integer> RUNTIME_ID_CACHE = new ConcurrentHashMap<>();
    private static final Map<Integer, Block> REVERSE_CACHE = new ConcurrentHashMap<>();

    static {
        for (Block block : Block.values()) {
            int hash = runtimeId(block);
            REVERSE_CACHE.putIfAbsent(hash, block);
        }
    }

    private BedrockBlockPalette() {
    }

    public static int runtimeId(@NotNull Block block) {
        return RUNTIME_ID_CACHE.computeIfAbsent(block, BedrockBlockPalette::computeHash);
    }

    public static void register(@NotNull Block block, int hash) {
        RUNTIME_ID_CACHE.putIfAbsent(block, hash);
        REVERSE_CACHE.putIfAbsent(hash, block);
    }

    public static @NotNull Block fromRuntimeId(int runtimeId) {
        return REVERSE_CACHE.getOrDefault(runtimeId, Block.AIR);
    }

    public static int computeHash(@NotNull Block block) {
        return computeHash(block.name(), block.properties());
    }

    public static int computeHash(@NotNull String name, @NotNull Map<String, String> properties) {
        if ("minecraft:unknown".equals(name)) {
            return -2;
        }
        TreeMap<String, Object> sortedStates = new TreeMap<>();
        for (Map.Entry<String, String> entry : properties.entrySet()) {
            sortedStates.put(entry.getKey(), parseStateValue(entry.getValue()));
        }

        NbtMap tag = NbtMap.builder().putString("name", name).putCompound("states", NbtMap.fromMap(sortedStates)).build();

        ByteArrayOutputStream baos = REUSABLE_BAOS.get();
        baos.reset();
        try (NBTOutputStream nbtOut = NbtUtils.createWriterLE(baos)) {
            nbtOut.writeTag(tag);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to serialize block NBT for hashing: " + name, e);
        }
        byte[] bytes = baos.toByteArray();

        int hash = FNV1_32_INIT;
        for (byte b : bytes) {
            hash ^= (b & 0xFF);
            hash *= FNV1_PRIME_32;
        }
        return hash;
    }

    private static final ThreadLocal<ByteArrayOutputStream> REUSABLE_BAOS =
            ThreadLocal.withInitial(() -> new ByteArrayOutputStream(256));

    private static volatile SimpleDefinitionRegistry<BlockDefinition> CACHED_DEFINITION_REGISTRY;
    private static volatile int CACHED_BLOCK_COUNT = -1;

    public static @NotNull SimpleDefinitionRegistry<BlockDefinition> toBedrockBlockDefinitionRegistry() {
        int currentCount = Block.values().size();
        SimpleDefinitionRegistry<BlockDefinition> cached = CACHED_DEFINITION_REGISTRY;
        if (cached != null && CACHED_BLOCK_COUNT == currentCount) {
            return cached;
        }
        synchronized (BedrockBlockPalette.class) {
            currentCount = Block.values().size();
            cached = CACHED_DEFINITION_REGISTRY;
            if (cached == null || CACHED_BLOCK_COUNT != currentCount) {
                SimpleDefinitionRegistry.Builder<BlockDefinition> builder = SimpleDefinitionRegistry.builder();
                Set<Integer> seenRuntimeIds = new HashSet<>(20000);
                for (Block block : Block.values()) {
                    int id = runtimeId(block);
                    if (seenRuntimeIds.add(id)) {
                        builder.add(new SimpleBlockDefinition(block.name(), id, NbtMap.EMPTY));
                    }
                }
                for (VanillaBlockRegistry.BlockStateEntry entry : VanillaBlockRegistry.get().allStates()) {
                    int id = computeHash(entry.name(), entry.properties());
                    if (seenRuntimeIds.add(id)) {
                        builder.add(new SimpleBlockDefinition(entry.name(), id, NbtMap.EMPTY));
                    }
                }
                cached = builder.build();
                CACHED_DEFINITION_REGISTRY = cached;
                CACHED_BLOCK_COUNT = currentCount;
            }
            return cached;
        }
    }

    private static Object parseStateValue(@NotNull String val) {
        if ("true".equalsIgnoreCase(val)) return (byte) 1;
        if ("false".equalsIgnoreCase(val)) return (byte) 0;
        try {
            return Integer.parseInt(val);
        } catch (NumberFormatException ignored) {
            return val;
        }
    }
}
