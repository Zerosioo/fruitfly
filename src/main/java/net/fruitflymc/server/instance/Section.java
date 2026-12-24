package net.fruitflymc.server.instance;

import io.netty.buffer.ByteBuf;
import net.fruitflymc.server.instance.block.Block;
import net.fruitflymc.server.network.BedrockBlockPalette;
import net.fruitflymc.server.world.biome.Biome;
import org.cloudburstmc.protocol.common.util.VarInts;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

/**
 * A 16x16x16 sub-chunk section storing blocks and biomes with lazy array allocation
 * so uniform air or biome sections consume minimal heap memory.
 */
public final class Section {

    public static final int SIZE = 16;
    public static final int VOLUME = SIZE * SIZE * SIZE;

    private @Nullable Block[] blocks;
    private @NotNull Block uniformBlock = Block.AIR;
    private @Nullable Biome[] biomes;
    private @NotNull Biome uniformBiome = Biome.PLAINS;
    private boolean empty = true;

    public Section() {
    }

    public @NotNull Block getBlock(int x, int y, int z) {
        Block[] arr = this.blocks;
        return arr != null ? arr[index(x, y, z)] : uniformBlock;
    }

    public void setBlock(int x, int y, int z, @NotNull Block block) {
        Block[] arr = this.blocks;
        if (arr == null) {
            if (block.equals(uniformBlock)) {
                return;
            }
            arr = new Block[VOLUME];
            Arrays.fill(arr, uniformBlock);
            this.blocks = arr;
        }
        arr[index(x, y, z)] = block;
        if (!block.isAir()) {
            empty = false;
        }
    }

    public @NotNull Biome getBiome(int x, int y, int z) {
        Biome[] arr = this.biomes;
        return arr != null ? arr[index(x, y, z)] : uniformBiome;
    }

    public void setBiome(int x, int y, int z, @NotNull Biome biome) {
        Biome[] arr = this.biomes;
        if (arr == null) {
            if (biome.equals(uniformBiome)) {
                return;
            }
            arr = new Biome[VOLUME];
            Arrays.fill(arr, uniformBiome);
            this.biomes = arr;
        }
        arr[index(x, y, z)] = biome;
    }

    public void fill(@NotNull Block block) {
        this.blocks = null;
        this.uniformBlock = block;
        this.empty = block.isAir();
    }

    public void fillBiome(@NotNull Biome biome) {
        this.biomes = null;
        this.uniformBiome = biome;
    }

    public boolean isEmpty() {
        if (empty) return true;
        Block[] arr = this.blocks;
        if (arr == null) {
            empty = uniformBlock.isAir();
            return empty;
        }
        for (Block b : arr) {
            if (!b.isAir()) return false;
        }
        this.blocks = null;
        this.uniformBlock = Block.AIR;
        this.empty = true;
        return true;
    }

    /**
     * Writes this section in Bedrock SubChunk format (version 8, 1 block layer).
     * Bedrock block ordering inside a subchunk is YZX: {@code (x << 8) | (z << 4) | y}.
     */
    public void writeBedrockSubChunk(@NotNull ByteBuf buf) {
        writeBedrockSubChunk(buf, 0);
    }

    public void writeBedrockSubChunk(@NotNull ByteBuf buf, int sectionY) {
        buf.writeByte(9); // SubChunk version 9
        buf.writeByte(1); // 1 block storage layer
        buf.writeByte(sectionY);

        if (this.blocks == null) {
            buf.writeByte((0 << 1) | 1);
            VarInts.writeInt(buf, BedrockBlockPalette.runtimeId(uniformBlock));
            return;
        }

        List<Block> palette = new ArrayList<>();
        Map<Block, Integer> paletteIndex = new HashMap<>();
        int[] indices = new int[VOLUME];

        for (int x = 0; x < SIZE; x++) {
            for (int z = 0; z < SIZE; z++) {
                for (int y = 0; y < SIZE; y++) {
                    Block block = getBlock(x, y, z);
                    Integer idx = paletteIndex.get(block);
                    if (idx == null) {
                        idx = palette.size();
                        palette.add(block);
                        paletteIndex.put(block, idx);
                    }
                    int bedrockIdx = (x << 8) | (z << 4) | y;
                    indices[bedrockIdx] = idx;
                }
            }
        }

        if (palette.size() == 1) {
            // 0-bit runtime palette
            buf.writeByte((0 << 1) | 1);
            VarInts.writeInt(buf, BedrockBlockPalette.runtimeId(palette.getFirst()));
            return;
        }

        int bitsPerBlock = chooseBitsPerBlock(palette.size());
        buf.writeByte((bitsPerBlock << 1) | 1);

        int blocksPerWord = 32 / bitsPerBlock;
        int wordsCount = (VOLUME + blocksPerWord - 1) / blocksPerWord;
        for (int w = 0; w < wordsCount; w++) {
            int word = 0;
            for (int i = 0; i < blocksPerWord; i++) {
                int blockIdx = w * blocksPerWord + i;
                if (blockIdx >= VOLUME) break;
                word |= (indices[blockIdx] << (i * bitsPerBlock));
            }
            buf.writeIntLE(word);
        }

        VarInts.writeInt(buf, palette.size());
        for (Block b : palette) {
            VarInts.writeInt(buf, BedrockBlockPalette.runtimeId(b));
        }
    }

    /**
     * Writes a single-biome paletted storage for Bedrock 3D biomes.
     */
    public void writeBedrockBiomePalette(@NotNull ByteBuf buf) {
        if (this.biomes == null) {
            buf.writeByte((0 << 1) | 1);
            VarInts.writeInt(buf, uniformBiome.id());
            return;
        }
        Biome first = biomes[0];
        boolean uniform = true;
        for (int i = 1; i < VOLUME; i++) {
            if (!biomes[i].equals(first)) {
                uniform = false;
                break;
            }
        }
        if (uniform) {
            buf.writeByte((0 << 1) | 1);
            VarInts.writeInt(buf, first.id());
            return;
        }
        // Fallback: multi-biome palette
        List<Biome> palette = new ArrayList<>();
        Map<Biome, Integer> paletteIndex = new HashMap<>();
        int[] indices = new int[VOLUME];
        for (int x = 0; x < SIZE; x++) {
            for (int z = 0; z < SIZE; z++) {
                for (int y = 0; y < SIZE; y++) {
                    Biome b = getBiome(x, y, z);
                    Integer idx = paletteIndex.get(b);
                    if (idx == null) {
                        idx = palette.size();
                        palette.add(b);
                        paletteIndex.put(b, idx);
                    }
                    indices[(x << 8) | (z << 4) | y] = idx;
                }
            }
        }
        int bits = chooseBitsPerBlock(palette.size());
        buf.writeByte((bits << 1) | 1);
        int perWord = 32 / bits;
        int words = (VOLUME + perWord - 1) / perWord;
        for (int w = 0; w < words; w++) {
            int word = 0;
            for (int i = 0; i < perWord; i++) {
                int idx = w * perWord + i;
                if (idx >= VOLUME) break;
                word |= (indices[idx] << (i * bits));
            }
            buf.writeIntLE(word);
        }
        VarInts.writeInt(buf, palette.size());
        for (Biome b : palette) {
            VarInts.writeInt(buf, b.id());
        }
    }

    private static int chooseBitsPerBlock(int paletteSize) {
        int raw = 32 - Integer.numberOfLeadingZeros(paletteSize - 1);
        if (raw <= 1) return 1;
        if (raw <= 2) return 2;
        if (raw <= 3) return 3;
        if (raw <= 4) return 4;
        if (raw <= 5) return 5;
        if (raw <= 6) return 6;
        if (raw <= 8) return 8;
        return 16;
    }

    private static int index(int x, int y, int z) {
        return ((y & 0xF) << 8) | ((z & 0xF) << 4) | (x & 0xF);
    }
}
