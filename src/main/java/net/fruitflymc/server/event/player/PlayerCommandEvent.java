package net.fruitflymc.server.event.player;

import net.fruitflymc.server.entity.Player;
import net.fruitflymc.server.event.CancellableEvent;
import net.fruitflymc.server.event.trait.PlayerEvent;
import org.jetbrains.annotations.NotNull;

/**
 * Fired when a player executes a command string.
 */
public final class PlayerCommandEvent implements PlayerEvent, CancellableEvent {

    private final Player player;
    private String command;
    private boolean cancelled;

    public PlayerCommandEvent(@NotNull Player player, @NotNull String command) {
        this.player = player;
        this.command = command;
    }

    @Override
    public @NotNull Player getPlayer() {
        return player;
    }

    public @NotNull String getCommand() {
        return command;
    }

    public void setCommand(@NotNull String command) {
        this.command = command;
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
