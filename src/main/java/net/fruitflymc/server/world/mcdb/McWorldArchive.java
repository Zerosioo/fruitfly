package net.fruitflymc.server.world.mcdb;

import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

/**
 * Utilities for importing and exporting Minecraft Bedrock {@code .mcworld} ZIP archives
 * (containing {@code level.dat}, optional {@code levelname.txt}, and the {@code db/} LevelDB folder).
 */
public final class McWorldArchive {

    private McWorldArchive() {
    }

    /**
     * Extracts a {@code .mcworld} archive into {@code targetDirectory} and returns {@code targetDirectory}.
     * Supports archives where {@code level.dat} sits at the ZIP root or inside a single top-level directory.
     */
    public static @NotNull Path extract(@NotNull Path mcworldFile, @NotNull Path targetDirectory) throws IOException {
        Objects.requireNonNull(mcworldFile, "mcworldFile");
        Objects.requireNonNull(targetDirectory, "targetDirectory");
        if (!Files.isRegularFile(mcworldFile)) {
            throw new NoSuchFileException("Missing.mcworld archive: " + mcworldFile);
        }
        Files.createDirectories(targetDirectory);

        try (ZipFile zip = new ZipFile(mcworldFile.toFile())) {
            String rootPrefix = detectRootPrefix(zip);
            Enumeration<? extends ZipEntry> entries = zip.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                String rawName = entry.getName().replace('\\', '/');
                if (!rootPrefix.isEmpty() && rawName.startsWith(rootPrefix)) {
                    rawName = rawName.substring(rootPrefix.length());
                }
                while (rawName.startsWith("/")) {
                    rawName = rawName.substring(1);
                }
                if (rawName.isEmpty()) continue;

                Path resolved = targetDirectory.resolve(rawName).normalize();
                if (!resolved.startsWith(targetDirectory.normalize())) {
                    throw new IOException("Blocked ZipSlip entry in.mcworld: " + entry.getName());
                }
                if (entry.isDirectory()) {
                    Files.createDirectories(resolved);
                } else {
                    if (resolved.getParent() != null) {
                        Files.createDirectories(resolved.getParent());
                    }
                    try (InputStream in = zip.getInputStream(entry)) {
                        Files.copy(in, resolved, StandardCopyOption.REPLACE_EXISTING);
                    }
                }
            }
        }
        return targetDirectory;
    }

    /**
     * Opens a {@code .mcworld} archive as a {@link MCDBChunkLoader} by extracting it to a temporary directory
     * that is cleaned up automatically when the loader is closed.
     */
    public static @NotNull MCDBChunkLoader openTemp(@NotNull Path mcworldFile) throws IOException {
        Path tempDir = Files.createTempDirectory("fruitfly-mcworld-");
        try {
            extract(mcworldFile, tempDir);
            return new MCDBChunkLoader(MCDBDatabase.open(tempDir), () -> deleteRecursively(tempDir));
        } catch (IOException | RuntimeException e) {
            deleteRecursively(tempDir);
            throw e;
        }
    }

    /**
     * Packages an extracted Bedrock world directory into a {@code .mcworld} ZIP archive.
     */
    public static @NotNull Path export(@NotNull Path worldDirectory, @NotNull Path mcworldFile) throws IOException {
        Objects.requireNonNull(worldDirectory, "worldDirectory");
        Objects.requireNonNull(mcworldFile, "mcworldFile");
        if (!Files.isDirectory(worldDirectory)) {
            throw new NoSuchFileException("World directory does not exist: " + worldDirectory);
        }
        if (mcworldFile.getParent() != null) {
            Files.createDirectories(mcworldFile.getParent());
        }

        Path root = worldDirectory.toAbsolutePath().normalize();
        try (ZipOutputStream zos = new ZipOutputStream(Files.newOutputStream(mcworldFile))) {
            Files.walkFileTree(root, new SimpleFileVisitor<>() {
                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                    String fileName = file.getFileName().toString();
                    // LevelDB LOCK files are runtime locks and should not break re-import
                    if ("LOCK".equals(fileName)) {
                        return FileVisitResult.CONTINUE;
                    }
                    String entryName = root.relativize(file).toString().replace('\\', '/');
                    zos.putNextEntry(new ZipEntry(entryName));
                    Files.copy(file, zos);
                    zos.closeEntry();
                    return FileVisitResult.CONTINUE;
                }
            });
        }
        return mcworldFile;
    }

    private static String detectRootPrefix(ZipFile zip) {
        boolean rootLevelDat = false;
        Set<String> topSegments = new HashSet<>();
        Enumeration<? extends ZipEntry> entries = zip.entries();
        while (entries.hasMoreElements()) {
            String name = entries.nextElement().getName().replace('\\', '/');
            while (name.startsWith("/")) {
                name = name.substring(1);
            }
            if (name.isEmpty()) continue;
            if ("level.dat".equals(name)) {
                rootLevelDat = true;
            }
            int slash = name.indexOf('/');
            if (slash > 0) {
                topSegments.add(name.substring(0, slash + 1));
            } else {
                topSegments.add("");
            }
        }
        if (rootLevelDat || topSegments.size() != 1) {
            return "";
        }
        String only = topSegments.iterator().next();
        if (!only.isEmpty() && zip.getEntry(only + "level.dat") != null) {
            return only;
        }
        return "";
    }

    private static void deleteRecursively(Path dir) {
        if (!Files.exists(dir)) return;
        try {
            Files.walkFileTree(dir, new SimpleFileVisitor<>() {
                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                    Files.deleteIfExists(file);
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult postVisitDirectory(Path d, IOException exc) throws IOException {
                    Files.deleteIfExists(d);
                    return FileVisitResult.CONTINUE;
                }
            });
        } catch (IOException ignored) {
        }
    }
}
