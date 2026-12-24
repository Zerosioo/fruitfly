package net.fruitflymc.server.event.player;

import net.fruitflymc.server.entity.Player;
import net.fruitflymc.server.event.trait.PlayerInstanceEvent;
import net.fruitflymc.server.instance.Instance;
import org.jetbrains.annotations.NotNull;

/**
 * Fired when a player spawns into an {@link Instance}.
 */
public record PlayerSpawnEvent(@NotNull Player player, @NotNull Instance spawnInstance, boolean isFirstSpawn)
        implements PlayerInstanceEvent {

    @Override
    public @NotNull Player getPlayer() {
        return player;
    }

    @Override
    public @NotNull Instance getInstance() {
        return spawnInstance;
    }
}
