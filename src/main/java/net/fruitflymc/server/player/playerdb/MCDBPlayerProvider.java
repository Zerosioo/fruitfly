package net.fruitflymc.server.player.playerdb;

import net.fruitflymc.server.entity.Player;
import org.iq80.leveldb.CompressionType;
import org.iq80.leveldb.DB;
import org.iq80.leveldb.Options;
import org.iq80.leveldb.impl.Iq80DBFactory;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

/**
 * LevelDB-backed {@link PlayerDataProvider} storing player JSON snapshots keyed by 16-byte UUID,
 * LevelDB provider.
 */
public final class MCDBPlayerProvider implements PlayerDataProvider {

    private final DB db;

    public MCDBPlayerProvider(@NotNull Path directory) throws IOException {
        this(directory, CompressionType.SNAPPY);
    }

    public MCDBPlayerProvider(@NotNull Path directory, @NotNull CompressionType compression) throws IOException {
        Files.createDirectories(directory);
        Options opts = new Options().createIfMissing(true).compressionType(compression);
        this.db = Iq80DBFactory.factory.open(directory.toFile(), opts);
    }

    @Override
    public void save(@NotNull Player player) throws IOException {
        save(PlayerData.fromPlayer(player));
    }

    @Override
    public void save(@NotNull PlayerData data) throws IOException {
        db.put(uuidKey(data.uuid()), data.toJson().getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public @Nullable PlayerData load(@NotNull UUID uuid) throws IOException {
        byte[] raw = db.get(uuidKey(uuid));
        if (raw == null) {
            return null;
        }
        return PlayerData.fromJson(new String(raw, StandardCharsets.UTF_8));
    }

    @Override
    public void close() throws IOException {
        db.close();
    }

    private static byte[] uuidKey(@NotNull UUID uuid) {
        ByteBuffer bb = ByteBuffer.allocate(16);
        bb.putLong(uuid.getMostSignificantBits());
        bb.putLong(uuid.getLeastSignificantBits());
        return bb.array();
    }
}
