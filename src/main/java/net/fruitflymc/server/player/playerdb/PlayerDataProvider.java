package net.fruitflymc.server.player.playerdb;

import net.fruitflymc.server.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.Closeable;
import java.io.IOException;
import java.util.UUID;

/**
 * Persistence interface for loading and saving {@link Player} state,
 *.
 */
public interface PlayerDataProvider extends Closeable {

    void save(@NotNull Player player) throws IOException;

    void save(@NotNull PlayerData data) throws IOException;

    @Nullable PlayerData load(@NotNull UUID uuid) throws IOException;

    @Override
    default void close() throws IOException {
    }
}
