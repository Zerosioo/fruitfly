package net.fruitflymc.server.event.entity;

import net.fruitflymc.server.entity.Entity;
import net.fruitflymc.server.event.trait.EntityInstanceEvent;
import org.jetbrains.annotations.NotNull;

/**
 * Fired each tick for a ticking {@link Entity}.
 */
public record EntityTickEvent(@NotNull Entity entity) implements EntityInstanceEvent {

    @Override
    public @NotNull Entity getEntity() {
        return entity;
    }
}
