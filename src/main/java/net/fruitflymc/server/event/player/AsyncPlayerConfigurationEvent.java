package net.fruitflymc.server.event.player;

import net.fruitflymc.server.coordinate.Pos;
import net.fruitflymc.server.entity.Player;
import net.fruitflymc.server.event.trait.PlayerEvent;
import net.fruitflymc.server.instance.Instance;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Called asynchronously while a joining player is being configured before spawning,
 *.
 * Use {@link #setSpawningInstance(Instance)} to choose where the player spawns.
 */
public final class AsyncPlayerConfigurationEvent implements PlayerEvent {

    private final Player player;
    private final boolean isFirstJoin;
    private @Nullable Instance spawningInstance;

    public AsyncPlayerConfigurationEvent(@NotNull Player player, boolean isFirstJoin) {
        this.player = player;
        this.isFirstJoin = isFirstJoin;
    }

    @Override
    public @NotNull Player getPlayer() {
        return player;
    }

    public boolean isFirstJoin() {
        return isFirstJoin;
    }

    public @Nullable Instance getSpawningInstance() {
        return spawningInstance;
    }

    public void setSpawningInstance(@Nullable Instance spawningInstance) {
        this.spawningInstance = spawningInstance;
    }

    public @NotNull Pos getRespawnPoint() {
        return player.getRespawnPoint();
    }

    public void setRespawnPoint(@NotNull Pos respawnPoint) {
        player.setRespawnPoint(respawnPoint);
    }
}
