package net.fruitflymc.server.player.playerdb;

import net.fruitflymc.server.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.UUID;

/**
 * Stores each player's state as {@code <uuid>.json} in a directory,
 *.
 */
public final class JsonPlayerProvider implements PlayerDataProvider {

    private final Path directory;

    public JsonPlayerProvider(@NotNull Path directory) throws IOException {
        this.directory = Objects.requireNonNull(directory, "directory");
        Files.createDirectories(directory);
    }

    public @NotNull Path getDirectory() {
        return directory;
    }

    @Override
    public void save(@NotNull Player player) throws IOException {
        save(PlayerData.fromPlayer(player));
    }

    @Override
    public void save(@NotNull PlayerData data) throws IOException {
        Files.createDirectories(directory);
        Path file = directory.resolve(data.uuid() + ".json");
        Files.writeString(file, data.toJson(), StandardCharsets.UTF_8);
    }

    @Override
    public @Nullable PlayerData load(@NotNull UUID uuid) throws IOException {
        Path file = directory.resolve(uuid + ".json");
        if (!Files.exists(file)) {
            return null;
        }
        String raw = Files.readString(file, StandardCharsets.UTF_8);
        return PlayerData.fromJson(raw);
    }
}
