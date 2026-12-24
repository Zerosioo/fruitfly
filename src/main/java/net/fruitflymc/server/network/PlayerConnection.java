package net.fruitflymc.server.network;

import net.fruitflymc.server.entity.Player;
import net.fruitflymc.server.text.Component;
import org.cloudburstmc.protocol.bedrock.packet.BedrockPacket;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.net.SocketAddress;

public abstract class PlayerConnection {

    private volatile @Nullable Player player;

    public @Nullable Player getPlayer() {
        return player;
    }

    public void setPlayer(@Nullable Player player) {
        this.player = player;
    }

    public abstract void sendPacket(@NotNull BedrockPacket packet);

    public abstract void sendPacketImmediately(@NotNull BedrockPacket packet);

    public abstract void disconnect(@NotNull Component reason);

    public abstract boolean isOnline();

    public abstract @NotNull SocketAddress getRemoteAddress();

    public int getLatency() {
        return 0;
    }
}
