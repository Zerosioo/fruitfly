package net.fruitflymc.server.world.mcdb;

import net.fruitflymc.server.coordinate.Pos;
import net.fruitflymc.server.coordinate.Vec;
import net.fruitflymc.server.instance.Chunk;
import net.fruitflymc.server.instance.DimensionType;
import net.fruitflymc.server.instance.IChunkLoader;
import net.fruitflymc.server.instance.Instance;
import net.fruitflymc.server.world.WorldSettings;
import org.iq80.leveldb.CompressionType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

/**
 * {@link IChunkLoader} backed by a Bedrock {@link MCDBDatabase}
 * (LevelDB chunk/subchunk storage + {@code level.dat}).
 */
public final class MCDBChunkLoader implements IChunkLoader, AutoCloseable {

    private final MCDBDatabase database;
    private final @Nullable Runnable closeHook;

    public MCDBChunkLoader(@NotNull Path worldDirectory) throws IOException {
        this(MCDBDatabase.open(worldDirectory), null);
    }

    public MCDBChunkLoader(@NotNull Path worldDirectory, @NotNull CompressionType compression) throws IOException {
        this(MCDBDatabase.open(worldDirectory, compression), null);
    }

    public MCDBChunkLoader(@NotNull MCDBDatabase database) {
        this(database, null);
    }

    MCDBChunkLoader(@NotNull MCDBDatabase database, @Nullable Runnable closeHook) {
        this.database = database;
        this.closeHook = closeHook;
    }

    public static @NotNull MCDBChunkLoader open(@NotNull Path worldDirectory) {
        try {
            return new MCDBChunkLoader(worldDirectory);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to open MCDB world at " + worldDirectory, e);
        }
    }

    /**
     * Opens a {@code .mcworld} ZIP archive in a managed temporary directory cleaned up on {@link #close()}.
     */
    public static @NotNull MCDBChunkLoader openMcWorld(@NotNull Path mcworldFile) {
        try {
            return McWorldArchive.openTemp(mcworldFile);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to open.mcworld at " + mcworldFile, e);
        }
    }

    /**
     * Extracts a {@code .mcworld} ZIP archive to {@code extractDirectory} and opens it.
     */
    public static @NotNull MCDBChunkLoader openMcWorld(@NotNull Path mcworldFile, @NotNull Path extractDirectory) {
        try {
            McWorldArchive.extract(mcworldFile, extractDirectory);
            return new MCDBChunkLoader(extractDirectory);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to extract/open.mcworld at " + mcworldFile, e);
        }
    }

    /**
     * Exports the current database directory to a {@code .mcworld} archive.
     */
    public @NotNull Path exportMcWorld(@NotNull Path mcworldFile) throws IOException {
        database.flushLevelDat();
        return McWorldArchive.export(database.getDirectory(), mcworldFile);
    }

    /**
     * Saves all loaded chunks + settings of {@code instance} and exports the world to {@code mcworldFile}.
     */
    public @NotNull Path exportMcWorld(@NotNull Instance instance, @NotNull Path mcworldFile) throws IOException {
        saveInstance(instance).join();
        return McWorldArchive.export(database.getDirectory(), mcworldFile);
    }

    public @NotNull MCDBDatabase getDatabase() {
        return database;
    }

    public @NotNull WorldSettings getWorldSettings() {
        return database.getSettings();
    }

    @Override
    public @NotNull CompletableFuture<@Nullable Chunk> loadChunk(@NotNull Instance instance, int chunkX, int chunkZ) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return database.loadColumn(instance, chunkX, chunkZ);
            } catch (IOException e) {
                throw new CompletionException(e);
            }
        });
    }

    @Override
    public @NotNull CompletableFuture<Void> saveChunk(@NotNull Chunk chunk) {
        return CompletableFuture.runAsync(() -> {
            try {
                database.storeColumn(chunk);
            } catch (IOException e) {
                throw new CompletionException(e);
            }
        });
    }

    @Override
    public @NotNull CompletableFuture<Void> saveInstance(@NotNull Instance instance) {
        return CompletableFuture.runAsync(() -> {
            List<CompletableFuture<Void>> futures = new ArrayList<>();
            for (Chunk chunk : instance.getChunks()) {
                futures.add(saveChunk(chunk));
            }
            CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new)).join();
            try {
                database.saveSettings(instance.getSettings());
                database.flushLevelDat();
            } catch (IOException e) {
                throw new CompletionException(e);
            }
        });
    }

    public @NotNull Set<Long> getColumnPositions(@NotNull DimensionType dimension) {
        return database.columnPositions(dimension);
    }

    public @Nullable Pos loadPlayerSpawnPosition(@NotNull UUID uuid) throws IOException {
        return database.loadPlayerSpawnPosition(uuid);
    }

    public void savePlayerSpawnPosition(@NotNull UUID uuid, @NotNull Vec pos) throws IOException {
        database.savePlayerSpawnPosition(uuid, pos);
    }

    @Override
    public void close() throws IOException {
        try {
            database.close();
        } finally {
            if (closeHook != null) {
                closeHook.run();
            }
        }
    }
}
