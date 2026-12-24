package net.fruitflymc.server.event.entity;

import net.fruitflymc.server.entity.Entity;
import net.fruitflymc.server.event.trait.EntityInstanceEvent;
import org.jetbrains.annotations.NotNull;

/**
 * Fired when an entity is removed/despawned.
 */
public record EntityDespawnEvent(@NotNull Entity entity) implements EntityInstanceEvent {

    @Override
    public @NotNull Entity getEntity() {
        return entity;
    }
}
