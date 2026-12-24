package net.fruitflymc.server.event.player;

import net.fruitflymc.server.entity.GameMode;
import net.fruitflymc.server.entity.Player;
import net.fruitflymc.server.event.CancellableEvent;
import net.fruitflymc.server.event.trait.PlayerEvent;
import org.jetbrains.annotations.NotNull;

/**
 * Fired when a player's {@link GameMode} is about to change.
 */
public final class PlayerGameModeChangeEvent implements PlayerEvent, CancellableEvent {

    private final Player player;
    private GameMode newGameMode;
    private boolean cancelled;

    public PlayerGameModeChangeEvent(@NotNull Player player, @NotNull GameMode newGameMode) {
        this.player = player;
        this.newGameMode = newGameMode;
    }

    @Override
    public @NotNull Player getPlayer() {
        return player;
    }

    public @NotNull GameMode getNewGameMode() {
        return newGameMode;
    }

    public void setNewGameMode(@NotNull GameMode newGameMode) {
        this.newGameMode = newGameMode;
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
