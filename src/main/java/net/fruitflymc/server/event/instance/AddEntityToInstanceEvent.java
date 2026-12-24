package net.fruitflymc.server.event.instance;

import net.fruitflymc.server.entity.Entity;
import net.fruitflymc.server.event.CancellableEvent;
import net.fruitflymc.server.event.trait.EntityEvent;
import net.fruitflymc.server.event.trait.InstanceEvent;
import net.fruitflymc.server.instance.Instance;
import org.jetbrains.annotations.NotNull;

/**
 * Fired when an entity is added to an {@link Instance}.
 */
public final class AddEntityToInstanceEvent implements InstanceEvent, EntityEvent, CancellableEvent {

    private final Instance instance;
    private final Entity entity;
    private boolean cancelled;

    public AddEntityToInstanceEvent(@NotNull Instance instance, @NotNull Entity entity) {
        this.instance = instance;
        this.entity = entity;
    }

    @Override
    public @NotNull Instance getInstance() {
        return instance;
    }

    @Override
    public @NotNull Entity getEntity() {
        return entity;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
    }
}
