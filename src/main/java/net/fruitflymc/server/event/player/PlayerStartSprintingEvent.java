package net.fruitflymc.server.event.player;

import net.fruitflymc.server.entity.Player;
import net.fruitflymc.server.event.trait.PlayerInstanceEvent;
import org.jetbrains.annotations.NotNull;

/**
 * Fired when a player starts sprinting.
 */
public record PlayerStartSprintingEvent(@NotNull Player player) implements PlayerInstanceEvent {
    @Override
    public @NotNull Player getPlayer() {
        return player;
    }
}
