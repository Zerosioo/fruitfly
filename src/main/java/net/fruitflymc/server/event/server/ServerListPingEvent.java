package net.fruitflymc.server.event.server;

import net.fruitflymc.server.event.Event;
import org.jetbrains.annotations.NotNull;

import java.net.SocketAddress;

/**
 * Called when a Bedrock client pings the server via RakNet unconnected ping (MOTD response).
 */
public final class ServerListPingEvent implements Event {

    private final SocketAddress remoteAddress;
    private String motd;
    private String subMotd;
    private int playerCount;
    private int maxPlayers;
    private String gameType = "Survival";

    public ServerListPingEvent(
            @NotNull SocketAddress remoteAddress,
            @NotNull String motd,
            @NotNull String subMotd,
            int playerCount,
            int maxPlayers
    ) {
        this.remoteAddress = remoteAddress;
        this.motd = motd;
        this.subMotd = subMotd;
        this.playerCount = playerCount;
        this.maxPlayers = maxPlayers;
    }

    public @NotNull SocketAddress getRemoteAddress() {
        return remoteAddress;
    }

    public @NotNull String getMotd() {
        return motd;
    }

    public void setMotd(@NotNull String motd) {
        this.motd = motd;
    }

    public @NotNull String getSubMotd() {
        return subMotd;
    }

    public void setSubMotd(@NotNull String subMotd) {
        this.subMotd = subMotd;
    }

    public int getPlayerCount() {
        return playerCount;
    }

    public void setPlayerCount(int playerCount) {
        this.playerCount = playerCount;
    }

    public int getMaxPlayers() {
        return maxPlayers;
    }

    public void setMaxPlayers(int maxPlayers) {
        this.maxPlayers = maxPlayers;
    }

    public @NotNull String getGameType() {
        return gameType;
    }

    public void setGameType(@NotNull String gameType) {
        this.gameType = gameType;
    }
}
