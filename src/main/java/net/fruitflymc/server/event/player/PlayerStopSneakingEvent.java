package net.fruitflymc.server.event.player;

import net.fruitflymc.server.entity.Player;
import net.fruitflymc.server.event.trait.PlayerInstanceEvent;
import org.jetbrains.annotations.NotNull;

/**
 * Fired when a player stops sneaking.
 */
public record PlayerStopSneakingEvent(@NotNull Player player) implements PlayerInstanceEvent {
    @Override
    public @NotNull Player getPlayer() {
        return player;
    }
}
