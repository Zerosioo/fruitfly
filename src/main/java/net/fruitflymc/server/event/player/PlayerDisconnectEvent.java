package net.fruitflymc.server.event.player;

import net.fruitflymc.server.entity.Player;
import net.fruitflymc.server.event.trait.PlayerEvent;
import org.jetbrains.annotations.NotNull;

/**
 * Fired when a player disconnects from the server.
 */
public record PlayerDisconnectEvent(@NotNull Player player) implements PlayerEvent {

    @Override
    public @NotNull Player getPlayer() {
        return player;
    }
}
