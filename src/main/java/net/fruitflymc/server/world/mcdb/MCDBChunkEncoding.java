package net.fruitflymc.server.world.mcdb;

import net.fruitflymc.server.instance.Chunk;
import net.fruitflymc.server.instance.DynamicChunk;
import net.fruitflymc.server.instance.Section;
import net.fruitflymc.server.instance.block.Block;
import net.fruitflymc.server.world.biome.Biome;
import org.cloudburstmc.nbt.NBTInputStream;
import org.cloudburstmc.nbt.NBTOutputStream;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.*;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.*;

/**
 * Disk-format Bedrock subchunk and 3D biome encoder/decoder compatible with
 * vanilla Minecraft: Bedrock Edition LevelDB world saves.
 */
public final class MCDBChunkEncoding {

    public static final int SUBCHUNK_VERSION = 9;
    public static final int CURRENT_BLOCK_VERSION = 18168865;

    private MCDBChunkEncoding() {
    }

    public static byte @NotNull [] encodeSubChunk(@NotNull Section section, int sectionY) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream(512);
        baos.write(SUBCHUNK_VERSION);
        baos.write(1); // 1 block storage layer
        baos.write((byte) sectionY);

        List<Block> palette = new ArrayList<>();
        Map<Block, Integer> paletteIndex = new HashMap<>();
        int[] indices = new int[Section.VOLUME];

        for (int x = 0; x < Section.SIZE; x++) {
            for (int z = 0; z < Section.SIZE; z++) {
                for (int y = 0; y < Section.SIZE; y++) {
                    Block block = section.getBlock(x, y, z);
                    Integer idx = paletteIndex.get(block);
                    if (idx == null) {
                        idx = palette.size();
                        palette.add(block);
                        paletteIndex.put(block, idx);
                    }
                    indices[(x << 8) | (z << 4) | y] = idx;
                }
            }
        }

        if (palette.size() == 1) {
            baos.write(0); // bitsPerBlock = 0, network = 0
            writeBlockNbt(baos, palette.getFirst());
            return baos.toByteArray();
        }

        int bits = chooseBitsPerBlock(palette.size());
        baos.write(bits << 1); // network bit = 0

        int perWord = 32 / bits;
        int words = (Section.VOLUME + perWord - 1) / perWord;
        byte[] wordBytes = new byte[words * 4];
        for (int w = 0; w < words; w++) {
            int word = 0;
            for (int i = 0; i < perWord; i++) {
                int idx = w * perWord + i;
                if (idx >= Section.VOLUME) break;
                word |= (indices[idx] << (i * bits));
            }
            int off = w * 4;
            wordBytes[off] = (byte) word;
            wordBytes[off + 1] = (byte) (word >>> 8);
            wordBytes[off + 2] = (byte) (word >>> 16);
            wordBytes[off + 3] = (byte) (word >>> 24);
        }
        baos.write(wordBytes);

        writeIntLE(baos, palette.size());
        for (Block block : palette) {
            writeBlockNbt(baos, block);
        }
        return baos.toByteArray();
    }

    public static void decodeSubChunk(byte @NotNull [] data, @NotNull Section section) throws IOException {
        if (data.length == 0) return;
        ByteArrayInputStream bais = new ByteArrayInputStream(data);
        int ver = bais.read();
        if (ver < 0) return;

        int storageCount;
        switch (ver) {
            case 1 -> storageCount = 1;
            case 8 -> storageCount = bais.read();
            case 9 -> {
                storageCount = bais.read();
                bais.read(); // signed section Y index
            }
            default -> throw new IOException("Unsupported subchunk version: " + ver);
        }
        if (storageCount <= 0) {
            return;
        }

        // Layer 0 contains primary blocks
        Block[] decoded = decodeBlockStorage(bais);
        if (decoded != null) {
            for (int x = 0; x < Section.SIZE; x++) {
                for (int z = 0; z < Section.SIZE; z++) {
                    for (int y = 0; y < Section.SIZE; y++) {
                        section.setBlock(x, y, z, decoded[(x << 8) | (z << 4) | y]);
                    }
                }
            }
        }
    }

    private static Block @Nullable [] decodeBlockStorage(@NotNull ByteArrayInputStream in) throws IOException {
        int header = in.read();
        if (header < 0) {
            throw new EOFException("Unexpected EOF reading paletted storage header");
        }
        int bits = header >>> 1;
        if (bits == 0x7f) {
            return null;
        }
        Block[] result = new Block[Section.VOLUME];
        if (bits == 0) {
            Block single = readBlockNbt(in);
            Arrays.fill(result, single);
            return result;
        }
        int perWord = 32 / bits;
        int wordsCount = (Section.VOLUME + perWord - 1) / perWord;
        int[] words = new int[wordsCount];
        byte[] raw = in.readNBytes(wordsCount * 4);
        if (raw.length < wordsCount * 4) {
            throw new EOFException("Truncated paletted block storage words");
        }
        ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN).asIntBuffer().get(words);

        int paletteCount = readIntLE(in);
        if (paletteCount <= 0 || paletteCount > Section.VOLUME) {
            throw new IOException("Invalid disk block palette count: " + paletteCount);
        }
        Block[] palette = new Block[paletteCount];
        for (int i = 0; i < paletteCount; i++) {
            palette[i] = readBlockNbt(in);
        }

        int mask = (1 << bits) - 1;
        for (int i = 0; i < Section.VOLUME; i++) {
            int w = i / perWord;
            int bitOffset = (i % perWord) * bits;
            int idx = (words[w] >>> bitOffset) & mask;
            result[i] = idx < palette.length ? palette[idx] : Block.AIR;
        }
        return result;
    }

    public static byte @NotNull [] encode3DData(@NotNull Chunk chunk) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream(1024);
        // 512 bytes heightmap (256 LE int16s), discarded on decode as in Bedrock Edition
        baos.write(new byte[512]);

        Biome[] previous = null;
        for (int secY = chunk.getMinSection(); secY < chunk.getMaxSection(); secY++) {
            Section section = chunk.getSection(secY);
            Biome[] current = new Biome[Section.VOLUME];
            for (int x = 0; x < Section.SIZE; x++) {
                for (int z = 0; z < Section.SIZE; z++) {
                    for (int y = 0; y < Section.SIZE; y++) {
                        current[(x << 8) | (z << 4) | y] = section.getBiome(x, y, z);
                    }
                }
            }
            if (previous != null && Arrays.equals(previous, current)) {
                baos.write((0x7f << 1)); // copy previous biome storage
                continue;
            }
            previous = current;

            List<Biome> palette = new ArrayList<>();
            Map<Biome, Integer> paletteIndex = new HashMap<>();
            int[] indices = new int[Section.VOLUME];
            for (int i = 0; i < Section.VOLUME; i++) {
                Biome b = current[i];
                Integer idx = paletteIndex.get(b);
                if (idx == null) {
                    idx = palette.size();
                    palette.add(b);
                    paletteIndex.put(b, idx);
                }
                indices[i] = idx;
            }

            if (palette.size() == 1) {
                baos.write(0); // bits = 0, disk encoding
                writeIntLE(baos, palette.getFirst().id());
            } else {
                int bits = chooseBitsPerBlock(palette.size());
                baos.write(bits << 1);
                int perWord = 32 / bits;
                int words = (Section.VOLUME + perWord - 1) / perWord;
                for (int w = 0; w < words; w++) {
                    int word = 0;
                    for (int i = 0; i < perWord; i++) {
                        int idx = w * perWord + i;
                        if (idx >= Section.VOLUME) break;
                        word |= (indices[idx] << (i * bits));
                    }
                    writeIntLE(baos, word);
                }
                writeIntLE(baos, palette.size());
                for (Biome b : palette) {
                    writeIntLE(baos, b.id());
                }
            }
        }
        return baos.toByteArray();
    }

    public static void decode3DData(byte @NotNull [] data, @NotNull DynamicChunk chunk) throws IOException {
        if (data.length <= 512) return;
        ByteArrayInputStream bais = new ByteArrayInputStream(data, 512, data.length - 512);
        Biome[] last = null;
        for (int secY = chunk.getMinSection(); secY < chunk.getMaxSection(); secY++) {
            if (bais.available() <= 0) break;
            int header = bais.read();
            if (header < 0) break;
            int bits = header >>> 1;
            Biome[] biomes;
            if (bits == 0x7f) {
                if (last == null) {
                    throw new IOException("First biome storage cannot inherit previous storage");
                }
                biomes = last;
            } else if (bits == 0) {
                biomes = new Biome[Section.VOLUME];
                Biome b = Biome.fromId(readIntLE(bais));
                Arrays.fill(biomes, b);
                last = biomes;
            } else {
                int perWord = 32 / bits;
                int wordsCount = (Section.VOLUME + perWord - 1) / perWord;
                int[] words = new int[wordsCount];
                byte[] raw = bais.readNBytes(wordsCount * 4);
                if (raw.length < wordsCount * 4) {
                    throw new EOFException("Truncated biome storage words");
                }
                ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN).asIntBuffer().get(words);
                int paletteCount = readIntLE(bais);
                Biome[] palette = new Biome[paletteCount];
                for (int i = 0; i < paletteCount; i++) {
                    palette[i] = Biome.fromId(readIntLE(bais));
                }
                biomes = new Biome[Section.VOLUME];
                int mask = (1 << bits) - 1;
                for (int i = 0; i < Section.VOLUME; i++) {
                    int w = i / perWord;
                    int bitOffset = (i % perWord) * bits;
                    int idx = (words[w] >>> bitOffset) & mask;
                    biomes[i] = idx < palette.length ? palette[idx] : Biome.PLAINS;
                }
                last = biomes;
            }

            Section section = chunk.getSection(secY);
            for (int x = 0; x < Section.SIZE; x++) {
                for (int z = 0; z < Section.SIZE; z++) {
                    for (int y = 0; y < Section.SIZE; y++) {
                        section.setBiome(x, y, z, biomes[(x << 8) | (z << 4) | y]);
                    }
                }
            }
        }
    }

    public static @NotNull NbtMap encodeBlockStateNbt(@NotNull Block block) {
        TreeMap<String, Object> states = new TreeMap<>();
        for (Map.Entry<String, String> entry : block.properties().entrySet()) {
            states.put(entry.getKey(), parseStateValue(entry.getValue()));
        }
        return NbtMap.builder().putString("name", block.name()).putCompound("states", NbtMap.fromMap(states)).putInt("version", CURRENT_BLOCK_VERSION).build();
    }

    public static @NotNull Block decodeBlockStateNbt(@NotNull NbtMap tag) {
        String name = tag.getString("name", "minecraft:air");
        Map<String, String> props = new TreeMap<>();
        boolean needsDefaultFill = false;

        if (tag.containsKey("val")) {
            int meta = tag.getShort("val", (short) 0);
            var upgraded = net.fruitflymc.server.instance.block.LegacyBlockStateUpgrader.get().upgrade(name, meta);
            if (upgraded.isPresent()) {
                name = upgraded.get().name();
                props.putAll(upgraded.get().properties());
            }
            needsDefaultFill = true;
        } else {
            NbtMap states = tag.getCompound("states");
            int version = tag.getInt("version", 0);
            if (states != null && !states.isEmpty()) {
                for (Map.Entry<String, Object> e : states.entrySet()) {
                    Object v = e.getValue();
                    if (v instanceof Byte b) {
                        props.put(e.getKey(), b != 0 ? "true" : "false");
                    } else if (v != null) {
                        props.put(e.getKey(), v.toString());
                    }
                }
                if (version > 0 && version < CURRENT_BLOCK_VERSION) {
                    needsDefaultFill = true;
                }
            } else if (states == null || states.isEmpty()) {
                var upgraded = net.fruitflymc.server.instance.block.LegacyBlockStateUpgrader.get().upgrade(name, 0);
                if (upgraded.isPresent() && !upgraded.get().name().equalsIgnoreCase(name)) {
                    name = upgraded.get().name();
                    props.putAll(upgraded.get().properties());
                }
                needsDefaultFill = true;
            }
        }

        if (needsDefaultFill) {
            props = net.fruitflymc.server.instance.block.VanillaBlockRegistry.get().fillMissingProperties(name, props);
        }
        Block base = Block.fromNamespaceIdOrRegister(name);
        if (props.isEmpty() || base.properties().equals(props)) {
            return base;
        }
        return base.withProperties(props);
    }

    private static void writeBlockNbt(@NotNull OutputStream out, @NotNull Block block) throws IOException {
        NBTOutputStream nbtOut = NbtUtils.createWriterLE(new NonClosingOutputStream(out));
        nbtOut.writeTag(encodeBlockStateNbt(block));
    }

    private static @NotNull Block readBlockNbt(@NotNull InputStream in) throws IOException {
        NBTInputStream nbtIn = NbtUtils.createReaderLE(new NonClosingInputStream(in));
        Object tag = nbtIn.readTag();
        if (tag instanceof NbtMap map) {
            return decodeBlockStateNbt(map);
        }
        return Block.AIR;
    }

    private static void writeIntLE(@NotNull OutputStream out, int v) throws IOException {
        out.write(v);
        out.write(v >>> 8);
        out.write(v >>> 16);
        out.write(v >>> 24);
    }

    private static int readIntLE(@NotNull InputStream in) throws IOException {
        byte[] b = in.readNBytes(4);
        if (b.length < 4) throw new EOFException("Unexpected EOF reading LE int32");
        return (b[0] & 0xFF) | ((b[1] & 0xFF) << 8) | ((b[2] & 0xFF) << 16) | ((b[3] & 0xFF) << 24);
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

    private static Object parseStateValue(@NotNull String val) {
        if ("true".equalsIgnoreCase(val)) return (byte) 1;
        if ("false".equalsIgnoreCase(val)) return (byte) 0;
        try {
            return Integer.parseInt(val);
        } catch (NumberFormatException ignored) {
            return val;
        }
    }

    private static final class NonClosingOutputStream extends FilterOutputStream {
        NonClosingOutputStream(OutputStream out) {
            super(out);
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            out.write(b, off, len);
        }

        @Override
        public void close() {
        }
    }

    private static final class NonClosingInputStream extends FilterInputStream {
        NonClosingInputStream(InputStream in) {
            super(in);
        }

        @Override
        public void close() {
        }
    }
}
