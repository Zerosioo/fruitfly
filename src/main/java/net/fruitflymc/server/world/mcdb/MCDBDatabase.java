package net.fruitflymc.server.world.mcdb;

import net.fruitflymc.server.coordinate.Pos;
import net.fruitflymc.server.coordinate.Vec;
import net.fruitflymc.server.instance.Chunk;
import net.fruitflymc.server.instance.DimensionType;
import net.fruitflymc.server.instance.DynamicChunk;
import net.fruitflymc.server.instance.Instance;
import net.fruitflymc.server.instance.Section;
import net.fruitflymc.server.world.WorldSettings;
import org.cloudburstmc.nbt.NBTInputStream;
import org.cloudburstmc.nbt.NBTOutputStream;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtUtils;
import org.iq80.leveldb.*;
import org.iq80.leveldb.impl.Iq80DBFactory;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.*;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/**
 * Bedrock LevelDB + {@code level.dat} world database.
 */
public final class MCDBDatabase implements Closeable {

    static {
        // Eagerly initialize chunk serialization at startup so shutdown hooks never lazy-load it from disk.
        try {
            Class.forName(MCDBChunkEncoding.class.getName());
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private static final byte KEY_SUBCHUNK_DATA = '/';
    private static final byte KEY_VERSION = ',';
    private static final byte KEY_VERSION_OLD = 'v';
    private static final byte KEY_BLOCK_ENTITIES = '1';
    private static final byte KEY_FINALISATION = '6';
    private static final byte KEY_3D_DATA = '+';
    private static final byte KEY_LEGACY_STATES = '|';
    private static final byte CHUNK_VERSION = 42;
    private static final int FINALISATION_POPULATED = 2;

    private final Path directory;
    private final DB db;
    private final LevelData levelData;
    private final WorldSettings settings;

    private MCDBDatabase(@NotNull Path directory, @NotNull DB db, @NotNull LevelData levelData) {
        this.directory = directory;
        this.db = db;
        this.levelData = levelData;
        this.settings = levelData.toSettings();
    }

    public static @NotNull MCDBDatabase open(@NotNull Path directory) throws IOException {
        return open(directory, CompressionType.ZLIB_RAW);
    }

    public static @NotNull MCDBDatabase open(@NotNull Path directory, @NotNull CompressionType compression) throws IOException {
        Files.createDirectories(directory.resolve("db"));
        Path levelDatPath = directory.resolve("level.dat");
        LevelData levelData;
        if (Files.exists(levelDatPath)) {
            LevelDat ld = LevelDat.readFile(levelDatPath);
            levelData = ld.unmarshal();
        } else {
            levelData = new LevelData();
            levelData.fillDefault();
        }

        Options options = new Options().createIfMissing(true).blockSize(16 * 1024).compressionType(compression);
        DB db = Iq80DBFactory.factory.open(directory.resolve("db").toFile(), options);
        return new MCDBDatabase(directory, db, levelData);
    }

    public @NotNull Path getDirectory() {
        return directory;
    }

    public @NotNull LevelData getLevelData() {
        return levelData;
    }

    public @NotNull WorldSettings getSettings() {
        return settings;
    }

    public @NotNull DB getLevelDb() {
        return db;
    }

    public void saveSettings(@NotNull WorldSettings settings) {
        this.settings.copyFrom(settings);
        levelData.applySettings(this.settings);
    }

    public @Nullable DynamicChunk loadColumn(@NotNull Instance instance, int chunkX, int chunkZ) throws IOException {
        DimensionType dim = instance.getDimensionType();
        byte[] prefix = chunkPrefix(chunkX, chunkZ, dim.bedrockDimensionId());

        byte[] versionBytes = db.get(key(prefix, KEY_VERSION));
        if (versionBytes == null) {
            versionBytes = db.get(key(prefix, KEY_VERSION_OLD));
        }
        if (versionBytes == null) {
            return null;
        }

        DynamicChunk chunk = new DynamicChunk(instance, chunkX, chunkZ);

        byte[] biomes = db.get(key(prefix, KEY_3D_DATA));
        if (biomes != null && biomes.length > 512) {
            MCDBChunkEncoding.decode3DData(biomes, chunk);
        }

        int minSec = dim.minSection();
        int maxSec = dim.maxSection();
        for (int secY = minSec; secY < maxSec; secY++) {
            byte[] sub = db.get(key(prefix, KEY_SUBCHUNK_DATA, (byte) secY));
            if (sub != null && sub.length > 0) {
                MCDBChunkEncoding.decodeSubChunk(sub, chunk.getSection(secY));
            }
        }
        return chunk;
    }

    public void storeColumn(@NotNull Chunk chunk) throws IOException {
        DimensionType dim = chunk.getInstance().getDimensionType();
        byte[] prefix = chunkPrefix(chunk.getChunkX(), chunk.getChunkZ(), dim.bedrockDimensionId());

        try (WriteBatch batch = db.createWriteBatch()) {
            batch.put(key(prefix, KEY_VERSION), new byte[]{CHUNK_VERSION});
            batch.put(key(prefix, KEY_3D_DATA), MCDBChunkEncoding.encode3DData(chunk));

            for (int secY = chunk.getMinSection(); secY < chunk.getMaxSection(); secY++) {
                Section section = chunk.getSection(secY);
                if (section.isEmpty()) {
                    batch.delete(key(prefix, KEY_SUBCHUNK_DATA, (byte) secY));
                } else {
                    batch.put(key(prefix, KEY_SUBCHUNK_DATA, (byte) secY), MCDBChunkEncoding.encodeSubChunk(section, secY));
                }
            }

            byte[] fin = new byte[4];
            ByteBuffer.wrap(fin).order(ByteOrder.LITTLE_ENDIAN).putInt(FINALISATION_POPULATED);
            batch.put(key(prefix, KEY_FINALISATION), fin);
            batch.delete(key(prefix, KEY_LEGACY_STATES));

            db.write(batch);
        }
    }

    public @NotNull Set<Long> columnPositions(@NotNull DimensionType dimension) {
        Set<Long> positions = new LinkedHashSet<>();
        int expectedLen = dimension.bedrockDimensionId() == 0 ? 9 : 13;
        int dimId = dimension.bedrockDimensionId();
        try (DBIterator it = db.iterator()) {
            for (it.seekToFirst(); it.hasNext(); it.next()) {
                byte[] k = it.peekNext().getKey();
                if (k.length != expectedLen) continue;
                byte tag = k[expectedLen - 1];
                if (tag != KEY_VERSION && tag != KEY_VERSION_OLD) continue;
                ByteBuffer bb = ByteBuffer.wrap(k).order(ByteOrder.LITTLE_ENDIAN);
                int cx = bb.getInt();
                int cz = bb.getInt();
                if (dimId != 0 && bb.getInt() != dimId) continue;
                positions.add(Chunk.index(cx, cz));
            }
        }
        return positions;
    }

    public @Nullable Pos loadPlayerSpawnPosition(@NotNull UUID uuid) throws IOException {
        byte[] pointer = db.get(("player_" + uuid).getBytes(StandardCharsets.UTF_8));
        if (pointer == null) return null;
        NbtMap pointerTag;
        try (NBTInputStream in = NbtUtils.createReaderLE(new ByteArrayInputStream(pointer))) {
            pointerTag = (NbtMap) in.readTag();
        }
        String serverId = pointerTag.getString("ServerId", "");
        if (serverId.isEmpty()) return null;
        byte[] serverBytes = db.get(serverId.getBytes(StandardCharsets.UTF_8));
        if (serverBytes == null) return null;
        NbtMap serverTag;
        try (NBTInputStream in = NbtUtils.createReaderLE(new ByteArrayInputStream(serverBytes))) {
            serverTag = (NbtMap) in.readTag();
        }
        if (!serverTag.containsKey("SpawnX") || !serverTag.containsKey("SpawnY") || !serverTag.containsKey("SpawnZ")) {
            return null;
        }
        return new Pos(serverTag.getInt("SpawnX"), serverTag.getInt("SpawnY"), serverTag.getInt("SpawnZ"));
    }

    public void savePlayerSpawnPosition(@NotNull UUID uuid, @NotNull Vec pos) throws IOException {
        String playerKey = "player_" + uuid;
        String serverKey = "player_server_" + uuid;

        NbtMap pointerTag = NbtMap.builder().putString("MsaId", uuid.toString()).putString("ServerId", serverKey).build();
        ByteArrayOutputStream ptrOut = new ByteArrayOutputStream();
        try (NBTOutputStream nbtOut = NbtUtils.createWriterLE(ptrOut)) {
            nbtOut.writeTag(pointerTag);
        }
        db.put(playerKey.getBytes(StandardCharsets.UTF_8), ptrOut.toByteArray());

        NbtMap existingServer = NbtMap.EMPTY;
        byte[] prev = db.get(serverKey.getBytes(StandardCharsets.UTF_8));
        if (prev != null) {
            try (NBTInputStream in = NbtUtils.createReaderLE(new ByteArrayInputStream(prev))) {
                if (in.readTag() instanceof NbtMap m) {
                    existingServer = m;
                }
            }
        }
        NbtMap updated = existingServer.toBuilder().putInt("SpawnX", pos.blockX()).putInt("SpawnY", pos.blockY()).putInt("SpawnZ", pos.blockZ()).build();
        ByteArrayOutputStream srvOut = new ByteArrayOutputStream();
        try (NBTOutputStream nbtOut = NbtUtils.createWriterLE(srvOut)) {
            nbtOut.writeTag(updated);
        }
        db.put(serverKey.getBytes(StandardCharsets.UTF_8), srvOut.toByteArray());
    }

    public void flushLevelDat() throws IOException {
        levelData.applySettings(settings);
        LevelDat ld = new LevelDat();
        ld.marshal(levelData);
        ld.writeFile(directory.resolve("level.dat"));
        Files.writeString(directory.resolve("levelname.txt"), levelData.getLevelName(), StandardCharsets.UTF_8);
    }

    @Override
    public void close() throws IOException {
        try {
            flushLevelDat();
        } finally {
            db.close();
        }
    }

    static byte[] chunkPrefix(int chunkX, int chunkZ, int dimensionId) {
        ByteBuffer bb = ByteBuffer.allocate(dimensionId == 0 ? 8 : 12).order(ByteOrder.LITTLE_ENDIAN);
        bb.putInt(chunkX);
        bb.putInt(chunkZ);
        if (dimensionId != 0) {
            bb.putInt(dimensionId);
        }
        return bb.array();
    }

    static byte[] key(byte[] prefix, byte suffix) {
        byte[] res = Arrays.copyOf(prefix, prefix.length + 1);
        res[prefix.length] = suffix;
        return res;
    }

    static byte[] key(byte[] prefix, byte suffix, byte subIndex) {
        byte[] res = Arrays.copyOf(prefix, prefix.length + 2);
        res[prefix.length] = suffix;
        res[prefix.length + 1] = subIndex;
        return res;
    }
}
