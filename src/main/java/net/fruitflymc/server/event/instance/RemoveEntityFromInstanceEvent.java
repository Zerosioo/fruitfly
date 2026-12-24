package net.fruitflymc.server.event.instance;

import net.fruitflymc.server.entity.Entity;
import net.fruitflymc.server.event.trait.EntityEvent;
import net.fruitflymc.server.event.trait.InstanceEvent;
import net.fruitflymc.server.instance.Instance;
import org.jetbrains.annotations.NotNull;

/**
 * Fired when an entity is removed from an {@link Instance}.
 */
public record RemoveEntityFromInstanceEvent(@NotNull Instance instance, @NotNull Entity entity)
        implements InstanceEvent, EntityEvent {

    @Override
    public @NotNull Instance getInstance() {
        return instance;
    }

    @Override
    public @NotNull Entity getEntity() {
        return entity;
    }
}
