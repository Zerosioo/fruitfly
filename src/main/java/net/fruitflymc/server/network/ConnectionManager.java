package net.fruitflymc.server.network;

import net.fruitflymc.server.entity.Player;
import net.fruitflymc.server.event.EventDispatcher;
import net.fruitflymc.server.event.player.PlayerDisconnectEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tracks online players and active {@link PlayerConnection}s,
 *.
 */
public final class ConnectionManager {

    private final Map<UUID, Player> playersByUuid = new ConcurrentHashMap<>();
    private final Map<String, Player> playersByName = new ConcurrentHashMap<>();

    public void registerPlayer(@NotNull Player player) {
        playersByUuid.put(player.getUuid(), player);
        playersByName.put(player.getUsername().toLowerCase(Locale.ROOT), player);
    }

    public void removePlayer(@NotNull Player player) {
        boolean removed = playersByUuid.remove(player.getUuid(), player);
        playersByName.remove(player.getUsername().toLowerCase(Locale.ROOT), player);
        if (removed) {
            EventDispatcher.call(new PlayerDisconnectEvent(player));
            player.remove();
        }
    }

    public @NotNull Collection<Player> getOnlinePlayers() {
        return Collections.unmodifiableCollection(playersByUuid.values());
    }

    public int getOnlinePlayerCount() {
        return playersByUuid.size();
    }

    public @Nullable Player getOnlinePlayerByUuid(@NotNull UUID uuid) {
        return playersByUuid.get(uuid);
    }

    public @Nullable Player getOnlinePlayerByUsername(@NotNull String username) {
        return playersByName.get(username.toLowerCase(Locale.ROOT));
    }

    public @Nullable Player findOnlinePlayer(@NotNull String query) {
        Player exact = getOnlinePlayerByUsername(query);
        if (exact != null) return exact;
        String lower = query.toLowerCase(Locale.ROOT);
        for (Player p : playersByUuid.values()) {
            if (p.getUsername().toLowerCase(Locale.ROOT).startsWith(lower)) {
                return p;
            }
        }
        return null;
    }

    public void shutdown() {
        for (Player player : playersByUuid.values().toArray(Player[]::new)) {
            player.kick("Server closed");
            removePlayer(player);
        }
    }
}
