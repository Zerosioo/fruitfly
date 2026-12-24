package net.fruitflymc.server.instance;

import net.fruitflymc.server.coordinate.Point;
import net.fruitflymc.server.coordinate.Vec;
import net.fruitflymc.server.instance.block.Block;
import net.fruitflymc.server.instance.generator.GenerationUnit;
import net.fruitflymc.server.instance.generator.Generator;
import net.fruitflymc.server.instance.generator.UnitModifier;
import net.fruitflymc.server.world.biome.Biome;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/**
 * Primary world container owning chunks, chunk loading, and procedural generation,
 *.
 */
public class InstanceContainer extends Instance {

    private final Map<Long, Chunk> chunks = new ConcurrentHashMap<>();
    private final Map<Long, CompletableFuture<Chunk>> loadingChunks = new ConcurrentHashMap<>();
    private volatile @Nullable Generator generator;
    private volatile IChunkLoader chunkLoader = IChunkLoader.noop();

    public InstanceContainer(@NotNull UUID uniqueId, @NotNull DimensionType dimensionType) {
        super(uniqueId, dimensionType);
    }

    public InstanceContainer(@NotNull UUID uniqueId, @NotNull DimensionType dimensionType, @NotNull IChunkLoader chunkLoader) {
        super(uniqueId, dimensionType);
        this.chunkLoader = Objects.requireNonNull(chunkLoader);
    }

    @Override
    public @Nullable Generator getGenerator() {
        return generator;
    }

    @Override
    public void setGenerator(@Nullable Generator generator) {
        this.generator = generator;
    }

    public @NotNull IChunkLoader getChunkLoader() {
        return chunkLoader;
    }

    public void setChunkLoader(@NotNull IChunkLoader chunkLoader) {
        this.chunkLoader = Objects.requireNonNull(chunkLoader);
    }

    @Override
    public @NotNull CompletableFuture<Chunk> loadChunk(int chunkX, int chunkZ) {
        long key = Chunk.index(chunkX, chunkZ);
        Chunk existing = chunks.get(key);
        if (existing != null) {
            return CompletableFuture.completedFuture(existing);
        }
        CompletableFuture<Chunk> future = loadingChunks.computeIfAbsent(key, k ->
                chunkLoader.loadChunk(this, chunkX, chunkZ).thenApply(loaded -> {
                    Chunk chunk = loaded != null ? loaded : generateChunk(chunkX, chunkZ);
                    chunks.put(key, chunk);
                    return chunk;
                })
        );
        future.whenComplete((chunk, err) -> loadingChunks.remove(key, future));
        return future;
    }

    @Override
    public @NotNull CompletableFuture<@Nullable Chunk> loadOptionalChunk(int chunkX, int chunkZ) {
        long key = Chunk.index(chunkX, chunkZ);
        Chunk existing = chunks.get(key);
        if (existing != null) {
            return CompletableFuture.completedFuture(existing);
        }
        return chunkLoader.loadChunk(this, chunkX, chunkZ).thenApply(loaded -> {
            if (loaded != null) {
                chunks.put(key, loaded);
            }
            return loaded;
        });
    }

    private @NotNull Chunk generateChunk(int chunkX, int chunkZ) {
        DynamicChunk chunk = new DynamicChunk(this, chunkX, chunkZ);
        Generator gen = this.generator;
        if (gen != null) {
            ChunkGenerationUnit unit = new ChunkGenerationUnit(chunk, dimensionType);
            gen.generate(unit);
            for (Consumer<GenerationUnit> forked : unit.forkedTasks) {
                forked.accept(unit);
            }
        }
        return chunk;
    }

    @Override
    public @Nullable Chunk getChunk(int chunkX, int chunkZ) {
        return chunks.get(Chunk.index(chunkX, chunkZ));
    }

    @Override
    public @NotNull Collection<Chunk> getChunks() {
        return Collections.unmodifiableCollection(chunks.values());
    }

    @Override
    public void unloadChunk(@NotNull Chunk chunk) {
        chunks.remove(chunk.index());
        if (chunk instanceof DynamicChunk dc) {
            dc.unload();
        }
    }

    @Override
    public @NotNull CompletableFuture<Void> saveChunksToStorage() {
        List<CompletableFuture<Void>> futures = new ArrayList<>();
        for (Chunk chunk : chunks.values()) {
            futures.add(chunkLoader.saveChunk(chunk));
        }
        return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
    }

    private static final class ChunkGenerationUnit implements GenerationUnit, UnitModifier {
        private final DynamicChunk chunk;
        private final int startX;
        private final int minY;
        private final int maxY;
        private final int startZ;
        private final List<Consumer<GenerationUnit>> forkedTasks = new ArrayList<>();

        private ChunkGenerationUnit(@NotNull DynamicChunk chunk, @NotNull DimensionType dim) {
            this.chunk = chunk;
            this.startX = chunk.getChunkX() << 4;
            this.minY = dim.minY();
            this.maxY = dim.maxY();
            this.startZ = chunk.getChunkZ() << 4;
        }

        @Override
        public @NotNull UnitModifier modifier() {
            return this;
        }

        @Override
        public @NotNull Point absoluteStart() {
            return new Vec(startX, minY, startZ);
        }

        @Override
        public @NotNull Point absoluteEnd() {
            return new Vec(startX + 16, maxY, startZ + 16);
        }

        @Override
        public @NotNull Point size() {
            return new Vec(16, maxY - minY, 16);
        }

        @Override
        public void fork(@NotNull Consumer<GenerationUnit> consumer) {
            forkedTasks.add(consumer);
        }

        @Override
        public void setBlock(int x, int y, int z, @NotNull Block block) {
            if (y < minY || y >= maxY) return;
            if (x < startX || x >= startX + 16 || z < startZ || z >= startZ + 16) return;
            chunk.setBlock(x, y, z, block);
        }

        @Override
        public void fillHeight(int minHeight, int maxHeight, @NotNull Block block) {
            int fromY = Math.max(this.minY, minHeight);
            int toY = Math.min(this.maxY, maxHeight);
            for (int y = fromY; y < toY; y++) {
                for (int x = 0; x < 16; x++) {
                    for (int z = 0; z < 16; z++) {
                        chunk.setBlock(x, y, z, block);
                    }
                }
            }
        }

        @Override
        public void fill(@NotNull Block block) {
            fillHeight(minY, maxY, block);
        }

        @Override
        public void fill(@NotNull Point start, @NotNull Point end, @NotNull Block block) {
            int x0 = Math.max(startX, start.blockX());
            int x1 = Math.min(startX + 16, end.blockX());
            int y0 = Math.max(minY, start.blockY());
            int y1 = Math.min(maxY, end.blockY());
            int z0 = Math.max(startZ, start.blockZ());
            int z1 = Math.min(startZ + 16, end.blockZ());
            for (int x = x0; x < x1; x++) {
                for (int y = y0; y < y1; y++) {
                    for (int z = z0; z < z1; z++) {
                        chunk.setBlock(x, y, z, block);
                    }
                }
            }
        }

        @Override
        public void setBiome(int x, int y, int z, @NotNull Biome biome) {
            if (y < minY || y >= maxY) return;
            chunk.setBiome(x, y, z, biome);
        }

        @Override
        public void fillBiome(@NotNull Biome biome) {
            for (int sec = chunk.getMinSection(); sec < chunk.getMaxSection(); sec++) {
                chunk.getSection(sec).fillBiome(biome);
            }
        }
    }
}
