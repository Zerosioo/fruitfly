package net.fruitflymc.server.instance;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

/**
 * Persistence interface for loading and saving chunks (e.g., MCDB/LevelDB or Anvil),
 *.
 */
public interface IChunkLoader {

    @NotNull CompletableFuture<@Nullable Chunk> loadChunk(@NotNull Instance instance, int chunkX, int chunkZ);

    @NotNull CompletableFuture<Void> saveChunk(@NotNull Chunk chunk);

    default @NotNull CompletableFuture<Void> saveInstance(@NotNull Instance instance) {
        return CompletableFuture.completedFuture(null);
    }

    default boolean supportsParallelLoading() {
        return true;
    }

    default boolean supportsParallelSaving() {
        return true;
    }

    static @NotNull IChunkLoader noop() {
        return new IChunkLoader() {
            @Override
            public @NotNull CompletableFuture<@Nullable Chunk> loadChunk(@NotNull Instance instance, int chunkX, int chunkZ) {
                return CompletableFuture.completedFuture(null);
            }

            @Override
            public @NotNull CompletableFuture<Void> saveChunk(@NotNull Chunk chunk) {
                return CompletableFuture.completedFuture(null);
            }
        };
    }
}
