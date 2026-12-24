package net.fruitflymc.server.instance;

import net.fruitflymc.server.event.EventDispatcher;
import net.fruitflymc.server.event.instance.InstanceRegisterEvent;
import net.fruitflymc.server.event.instance.InstanceUnregisterEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Registry and lifecycle manager for world {@link Instance}s,
 *.
 */
public final class InstanceManager {

    private final Map<UUID, Instance> instances = new ConcurrentHashMap<>();

    public @NotNull InstanceContainer createInstanceContainer() {
        return createInstanceContainer(DimensionType.OVERWORLD);
    }

    public @NotNull InstanceContainer createInstanceContainer(@NotNull DimensionType dimensionType) {
        InstanceContainer container = new InstanceContainer(UUID.randomUUID(), dimensionType);
        registerInstance(container);
        return container;
    }

    public @NotNull InstanceContainer createInstanceContainer(@NotNull IChunkLoader chunkLoader) {
        return createInstanceContainer(DimensionType.OVERWORLD, chunkLoader);
    }

    public @NotNull InstanceContainer createInstanceContainer(@NotNull DimensionType dimensionType, @NotNull IChunkLoader chunkLoader) {
        InstanceContainer container = new InstanceContainer(UUID.randomUUID(), dimensionType, chunkLoader);
        if (chunkLoader instanceof net.fruitflymc.server.world.mcdb.MCDBChunkLoader mcdb) {
            container.applySettings(mcdb.getWorldSettings());
        }
        registerInstance(container);
        return container;
    }

    public @NotNull InstanceContainer createInstanceContainer(@NotNull java.nio.file.Path mcdbWorldDirectory) {
        return createInstanceContainer(DimensionType.OVERWORLD, mcdbWorldDirectory);
    }

    public @NotNull InstanceContainer createInstanceContainer(@NotNull DimensionType dimensionType, @NotNull java.nio.file.Path mcdbWorldDirectory) {
        return createInstanceContainer(dimensionType, net.fruitflymc.server.world.mcdb.MCDBChunkLoader.open(mcdbWorldDirectory));
    }

    public @NotNull InstanceContainer loadMcWorld(@NotNull java.nio.file.Path mcworldFile) {
        return loadMcWorld(DimensionType.OVERWORLD, mcworldFile);
    }

    public @NotNull InstanceContainer loadMcWorld(@NotNull DimensionType dimensionType, @NotNull java.nio.file.Path mcworldFile) {
        return createInstanceContainer(dimensionType, net.fruitflymc.server.world.mcdb.MCDBChunkLoader.openMcWorld(mcworldFile));
    }

    public @NotNull InstanceContainer loadMcWorld(
            @NotNull DimensionType dimensionType,
            @NotNull java.nio.file.Path mcworldFile,
            @NotNull java.nio.file.Path extractDirectory
    ) {
        return createInstanceContainer(dimensionType, net.fruitflymc.server.world.mcdb.MCDBChunkLoader.openMcWorld(mcworldFile, extractDirectory));
    }

    public @NotNull SharedInstance createSharedInstance(@NotNull InstanceContainer instanceContainer) {
        SharedInstance shared = new SharedInstance(UUID.randomUUID(), instanceContainer);
        registerInstance(shared);
        return shared;
    }

    public void registerInstance(@NotNull Instance instance) {
        Objects.requireNonNull(instance, "instance");
        if (instances.putIfAbsent(instance.getUniqueId(), instance) == null) {
            EventDispatcher.call(new InstanceRegisterEvent(instance));
        }
    }

    public void unregisterInstance(@NotNull Instance instance) {
        Objects.requireNonNull(instance, "instance");
        if (instances.remove(instance.getUniqueId(), instance)) {
            EventDispatcher.call(new InstanceUnregisterEvent(instance));
        }
    }

    public @Nullable Instance getInstance(@NotNull UUID uuid) {
        return instances.get(uuid);
    }

    public @NotNull Set<Instance> getInstances() {
        return Collections.unmodifiableSet(new LinkedHashSet<>(instances.values()));
    }

    public void tick(long timeMillis) {
        for (Instance instance : instances.values()) {
            instance.tick(timeMillis);
        }
    }
}
