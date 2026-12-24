package net.fruitflymc.server.event.player;

import net.fruitflymc.server.coordinate.Pos;
import net.fruitflymc.server.entity.Player;
import net.fruitflymc.server.event.CancellableEvent;
import net.fruitflymc.server.event.trait.PlayerInstanceEvent;
import org.jetbrains.annotations.NotNull;

/**
 * Fired when a player moves or rotates.
 */
public final class PlayerMoveEvent implements PlayerInstanceEvent, CancellableEvent {

    private final Player player;
    private Pos newPosition;
    private final boolean onGround;
    private boolean cancelled;

    public PlayerMoveEvent(@NotNull Player player, @NotNull Pos newPosition, boolean onGround) {
        this.player = player;
        this.newPosition = newPosition;
        this.onGround = onGround;
    }

    @Override
    public @NotNull Player getPlayer() {
        return player;
    }

    public @NotNull Pos getNewPosition() {
        return newPosition;
    }

    public void setNewPosition(@NotNull Pos newPosition) {
        this.newPosition = newPosition;
    }

    public boolean isOnGround() {
        return onGround;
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
