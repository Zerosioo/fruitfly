package net.fruitflymc.server.world.mcdb;

import org.cloudburstmc.nbt.NBTInputStream;
import org.cloudburstmc.nbt.NBTOutputStream;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtUtils;
import org.jetbrains.annotations.NotNull;

import java.io.*;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Reads and writes Bedrock {@code level.dat} files (8-byte LE header: storageVersion + payloadLength,
 * followed by little-endian NBT compound).
 */
public final class LevelDat {

    private int storageVersion;
    private byte[] data;

    public LevelDat() {
        this.storageVersion = LevelData.CURRENT_STORAGE_VERSION;
        this.data = new byte[0];
    }

    public int getStorageVersion() {
        return storageVersion;
    }

    public byte @NotNull [] getRawData() {
        return data.clone();
    }

    public static @NotNull LevelDat readFile(@NotNull Path path) throws IOException {
        try (InputStream in = Files.newInputStream(path)) {
            return read(in);
        }
    }

    public static @NotNull LevelDat read(@NotNull InputStream in) throws IOException {
        byte[] hdr = in.readNBytes(8);
        if (hdr.length < 8) {
            throw new EOFException("level.dat: truncated header");
        }
        ByteBuffer bb = ByteBuffer.wrap(hdr).order(ByteOrder.LITTLE_ENDIAN);
        int ver = bb.getInt();
        int len = bb.getInt();
        if (len < 0 || len > 64 * 1024 * 1024) {
            throw new IOException("level.dat: invalid payload length " + len);
        }
        byte[] payload = in.readNBytes(len);
        if (payload.length < len) {
            throw new EOFException("level.dat: expected " + len + " bytes, got " + payload.length);
        }
        LevelDat ld = new LevelDat();
        ld.storageVersion = ver;
        ld.data = payload;
        return ld;
    }

    public @NotNull LevelData unmarshal() throws IOException {
        try (NBTInputStream nbtIn = NbtUtils.createReaderLE(new ByteArrayInputStream(data))) {
            Object tag = nbtIn.readTag();
            if (!(tag instanceof NbtMap map)) {
                throw new IOException("level.dat: root tag is not an NbtMap");
            }
            return LevelData.fromNbt(map);
        }
    }

    public void marshal(@NotNull LevelData levelData) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (NBTOutputStream nbtOut = NbtUtils.createWriterLE(baos)) {
            nbtOut.writeTag(levelData.toNbt());
        }
        this.data = baos.toByteArray();
        this.storageVersion = LevelData.CURRENT_STORAGE_VERSION;
    }

    public void write(@NotNull OutputStream out) throws IOException {
        ByteBuffer hdr = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN);
        hdr.putInt(storageVersion);
        hdr.putInt(data.length);
        out.write(hdr.array());
        out.write(data);
    }

    public void writeFile(@NotNull Path path) throws IOException {
        Path parent = path.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        try (OutputStream out = new BufferedOutputStream(Files.newOutputStream(path))) {
            write(out);
        }
    }
}
