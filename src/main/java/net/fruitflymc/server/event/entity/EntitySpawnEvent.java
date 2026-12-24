package net.fruitflymc.server.event.entity;

import net.fruitflymc.server.entity.Entity;
import net.fruitflymc.server.event.trait.EntityInstanceEvent;
import net.fruitflymc.server.instance.Instance;
import org.jetbrains.annotations.NotNull;

/**
 * Fired when an entity spawns into an {@link Instance}.
 */
public record EntitySpawnEvent(@NotNull Entity entity, @NotNull Instance spawnInstance)
        implements EntityInstanceEvent {

    @Override
    public @NotNull Entity getEntity() {
        return entity;
    }

    @Override
    public @NotNull Instance getInstance() {
        return spawnInstance;
    }
}
