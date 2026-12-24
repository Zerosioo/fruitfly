package net.fruitflymc.server.instance;

import net.fruitflymc.server.entity.Player;
import net.fruitflymc.server.instance.block.Block;
import net.fruitflymc.server.tag.Tag;
import net.fruitflymc.server.tag.TagHandler;
import net.fruitflymc.server.world.biome.Biome;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

/**
 * Represents a 16x16 chunk column inside an {@link Instance}.
 */
public abstract class Chunk implements Block.Getter, Block.Setter, TagHandler {

    public static final int CHUNK_SIZE_X = 16;
    public static final int CHUNK_SIZE_Z = 16;
    public static final int CHUNK_SECTION_SIZE = 16;

    protected final Instance instance;
    protected final int chunkX;
    protected final int chunkZ;
    protected final int minSection;
    protected final int maxSection;
    protected final Set<Player> viewers = new CopyOnWriteArraySet<>();
    protected final TagHandler tagHandler = TagHandler.newConcurrent();

    protected Chunk(@NotNull Instance instance, int chunkX, int chunkZ) {
        this.instance = instance;
        this.chunkX = chunkX;
        this.chunkZ = chunkZ;
        this.minSection = instance.getDimensionType().minSection();
        this.maxSection = instance.getDimensionType().maxSection();
    }

    public @NotNull Instance getInstance() {
        return instance;
    }

    public int getChunkX() {
        return chunkX;
    }

    public int getChunkZ() {
        return chunkZ;
    }

    public int getMinSection() {
        return minSection;
    }

    public int getMaxSection() {
        return maxSection;
    }

    public abstract @NotNull Section getSection(int sectionY);

    public abstract @NotNull Biome getBiome(int x, int y, int z);

    public abstract void setBiome(int x, int y, int z, @NotNull Biome biome);

    public abstract void sendChunk(@NotNull Player player);

    public abstract boolean isLoaded();

    public @NotNull Set<Player> getViewers() {
        return Collections.unmodifiableSet(viewers);
    }

    public boolean addViewer(@NotNull Player player) {
        boolean added = viewers.add(player);
        if (added) {
            sendChunk(player);
        }
        return added;
    }

    public boolean removeViewer(@NotNull Player player) {
        return viewers.remove(player);
    }

    public long index() {
        return (((long) chunkX) << 32) | (chunkZ & 0xffffffffL);
    }

    public static long index(int chunkX, int chunkZ) {
        return (((long) chunkX) << 32) | (chunkZ & 0xffffffffL);
    }

    @Override
    public <T> @Nullable T getTag(@NotNull Tag<T> tag) {
        return tagHandler.getTag(tag);
    }

    @Override
    public <T> void setTag(@NotNull Tag<T> tag, @Nullable T value) {
        tagHandler.setTag(tag, value);
    }

    @Override
    public @NotNull TagHandler newHandler() {
        return tagHandler.newHandler();
    }
}
