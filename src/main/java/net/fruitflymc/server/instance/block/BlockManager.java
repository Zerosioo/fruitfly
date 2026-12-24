package net.fruitflymc.server.instance.block;

import net.fruitflymc.server.instance.block.customblock.CustomBlockDefinition;
import org.cloudburstmc.protocol.bedrock.data.BlockPropertyData;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * Registers custom {@link BlockHandler}s and {@link CustomBlockDefinition}s,
 * and custom block definitions.
 */
public final class BlockManager {

    private final Map<String, Supplier<BlockHandler>> handlers = new ConcurrentHashMap<>();
    private final Map<String, CustomBlockDefinition> customBlocks = new ConcurrentHashMap<>();

    public void registerHandler(@NotNull String namespaceId, @NotNull Supplier<BlockHandler> supplier) {
        Objects.requireNonNull(namespaceId, "namespaceId");
        Objects.requireNonNull(supplier, "supplier");
        handlers.put(namespaceId, supplier);
    }

    public @NotNull Block registerCustomBlock(@NotNull CustomBlockDefinition definition) {
        Objects.requireNonNull(definition, "definition");
        customBlocks.put(definition.identifier(), definition);
        return definition.block();
    }

    public @Nullable CustomBlockDefinition getCustomBlock(@NotNull String identifier) {
        return customBlocks.get(identifier);
    }

    public @NotNull Collection<CustomBlockDefinition> getCustomBlocks() {
        return Collections.unmodifiableCollection(customBlocks.values());
    }

    private volatile @Nullable List<BlockPropertyData> cachedVanillaProperties;

    public @NotNull List<BlockPropertyData> getBedrockBlockProperties() {
        List<BlockPropertyData> vanillaProps = this.cachedVanillaProperties;
        if (vanillaProps == null) {
            List<VanillaBlockRegistry.DataDrivenBlock> dataDriven = VanillaBlockRegistry.get().dataDrivenBlocks();
            List<BlockPropertyData> built = new ArrayList<>(dataDriven.size());
            for (VanillaBlockRegistry.DataDrivenBlock block : dataDriven) {
                built.add(new BlockPropertyData(block.name(), block.components()));
            }
            vanillaProps = List.copyOf(built);
            this.cachedVanillaProperties = vanillaProps;
        }
        if (customBlocks.isEmpty()) {
            return vanillaProps;
        }
        List<BlockPropertyData> combined = new ArrayList<>(vanillaProps.size() + customBlocks.size());
        combined.addAll(vanillaProps);
        for (CustomBlockDefinition custom : customBlocks.values()) {
            combined.add(custom.toBedrockPropertyData());
        }
        return combined;
    }

    public @Nullable BlockHandler getHandler(@NotNull String namespaceId) {
        Supplier<BlockHandler> supplier = handlers.get(namespaceId);
        return supplier != null ? supplier.get() : null;
    }

    public @NotNull BlockHandler getHandlerOrDummy(@NotNull String namespaceId) {
        BlockHandler handler = getHandler(namespaceId);
        if (handler != null) {
            return handler;
        }
        return new BlockHandler() {
            @Override
            public @NotNull String getNamespaceId() {
                return namespaceId;
            }
        };
    }
}
