package net.fruitflymc.server.event.entity;

import net.fruitflymc.server.coordinate.Pos;
import net.fruitflymc.server.entity.Entity;
import net.fruitflymc.server.event.CancellableEvent;
import net.fruitflymc.server.event.trait.EntityInstanceEvent;
import org.jetbrains.annotations.NotNull;

/**
 * Fired when an entity is teleported.
 */
public final class EntityTeleportEvent implements EntityInstanceEvent, CancellableEvent {

    private final Entity entity;
    private Pos newPosition;
    private boolean cancelled;

    public EntityTeleportEvent(@NotNull Entity entity, @NotNull Pos newPosition) {
        this.entity = entity;
        this.newPosition = newPosition;
    }

    @Override
    public @NotNull Entity getEntity() {
        return entity;
    }

    public @NotNull Pos getNewPosition() {
        return newPosition;
    }

    public void setNewPosition(@NotNull Pos newPosition) {
        this.newPosition = newPosition;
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
