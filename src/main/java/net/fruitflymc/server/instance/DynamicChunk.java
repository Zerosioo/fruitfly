package net.fruitflymc.server.instance;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.fruitflymc.server.entity.Player;
import net.fruitflymc.server.instance.block.Block;
import net.fruitflymc.server.world.biome.Biome;
import org.cloudburstmc.protocol.bedrock.packet.LevelChunkPacket;
import org.jetbrains.annotations.NotNull;

/**
 * Default dynamically-allocated {@link Chunk} implementation backed by {@link Section}s.
 */
public class DynamicChunk extends Chunk {

    private final Section[] sections;
    private volatile boolean loaded = true;

    public DynamicChunk(@NotNull Instance instance, int chunkX, int chunkZ) {
        super(instance, chunkX, chunkZ);
        int count = maxSection - minSection;
        this.sections = new Section[count];
        for (int i = 0; i < count; i++) {
            this.sections[i] = new Section();
        }
    }

    @Override
    public @NotNull Section getSection(int sectionY) {
        int idx = sectionY - minSection;
        if (idx < 0 || idx >= sections.length) {
            throw new IndexOutOfBoundsException("Section Y " + sectionY + " out of bounds [" + minSection + ", " + maxSection + ")");
        }
        return sections[idx];
    }

    @Override
    public @NotNull Block getBlock(int x, int y, int z) {
        int sectionY = Math.floorDiv(y, 16);
        if (sectionY < minSection || sectionY >= maxSection) {
            return Block.AIR;
        }
        return getSection(sectionY).getBlock(x & 0xF, y & 0xF, z & 0xF);
    }

    @Override
    public void setBlock(int x, int y, int z, @NotNull Block block) {
        int sectionY = Math.floorDiv(y, 16);
        if (sectionY < minSection || sectionY >= maxSection) {
            return;
        }
        getSection(sectionY).setBlock(x & 0xF, y & 0xF, z & 0xF, block);
    }

    @Override
    public @NotNull Biome getBiome(int x, int y, int z) {
        int sectionY = Math.floorDiv(y, 16);
        if (sectionY < minSection || sectionY >= maxSection) {
            return Biome.PLAINS;
        }
        return getSection(sectionY).getBiome(x & 0xF, y & 0xF, z & 0xF);
    }

    @Override
    public void setBiome(int x, int y, int z, @NotNull Biome biome) {
        int sectionY = Math.floorDiv(y, 16);
        if (sectionY < minSection || sectionY >= maxSection) {
            return;
        }
        getSection(sectionY).setBiome(x & 0xF, y & 0xF, z & 0xF, biome);
    }

    @Override
    public boolean isLoaded() {
        return loaded;
    }

    public void unload() {
        this.loaded = false;
    }

    @Override
    public void sendChunk(@NotNull Player player) {
        LevelChunkPacket packet = createBedrockPacket();
        player.sendPacket(packet);
    }

    /**
     * Serializes this chunk into a Bedrock {@link LevelChunkPacket}.
     */
    public @NotNull LevelChunkPacket createBedrockPacket() {
        int highestNonEmpty = 0;
        for (int i = sections.length - 1; i >= 0; i--) {
            if (!sections[i].isEmpty()) {
                highestNonEmpty = i + 1;
                break;
            }
        }
        int subChunksToSend = Math.max(1, highestNonEmpty);

        ByteBuf buf = Unpooled.buffer(4096);
        int minSectionY = instance.getDimensionType().minY() >> 4;
        for (int i = 0; i < subChunksToSend; i++) {
            sections[i].writeBedrockSubChunk(buf, minSectionY + i);
        }
        // Write 3D biome sections for full column height
        for (Section section : sections) {
            section.writeBedrockBiomePalette(buf);
        }
        // Border blocks count = 0
        buf.writeByte(0);

        LevelChunkPacket packet = new LevelChunkPacket();
        packet.setChunkX(chunkX);
        packet.setChunkZ(chunkZ);
        packet.setDimension(instance.getDimensionType().bedrockDimensionId());
        packet.setSubChunksLength(subChunksToSend);
        packet.setCachingEnabled(false);
        packet.setRequestSubChunks(false);
        packet.setData(buf);
        return packet;
    }
}
