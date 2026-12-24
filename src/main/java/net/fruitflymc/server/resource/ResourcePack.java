package net.fruitflymc.server.resource;

import org.jetbrains.annotations.NotNull;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.UUID;

/**
 * In-memory Bedrock resource pack archive (.zip/.mcpack) with SHA-256 content hash
 * and chunked transfer access for {@code ResourcePackDataInfoPacket} /
 * {@code ResourcePackChunkDataPacket}.
 */
public final class ResourcePack {

    public static final int DEFAULT_CHUNK_SIZE = 1024 * 128;

    private final UUID uuid;
    private final String version;
    private final byte[] bytes;
    private final byte[] sha256;

    public ResourcePack(@NotNull UUID uuid, @NotNull String version, byte @NotNull [] bytes) {
        this.uuid = uuid;
        this.version = version;
        this.bytes = bytes.clone();
        try {
            this.sha256 = MessageDigest.getInstance("SHA-256").digest(this.bytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

    public @NotNull UUID uuid() {
        return uuid;
    }

    public @NotNull String version() {
        return version;
    }

    public long size() {
        return bytes.length;
    }

    public byte @NotNull [] bytes() {
        return bytes.clone();
    }

    public byte @NotNull [] sha256() {
        return sha256.clone();
    }

    public int chunkCount(int chunkSize) {
        int effective = Math.max(1, chunkSize);
        return (bytes.length + effective - 1) / effective;
    }

    public byte @NotNull [] chunk(int index, int chunkSize) {
        int effective = Math.max(1, chunkSize);
        int start = index * effective;
        if (start < 0 || start >= bytes.length) {
            return new byte[0];
        }
        int end = Math.min(bytes.length, start + effective);
        return Arrays.copyOfRange(bytes, start, end);
    }
}
