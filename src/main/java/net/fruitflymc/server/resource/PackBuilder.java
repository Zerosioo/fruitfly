package net.fruitflymc.server.resource;

import net.fruitflymc.server.instance.block.BlockManager;
import net.fruitflymc.server.instance.block.customblock.CustomBlockDefinition;
import net.fruitflymc.server.instance.block.customblock.CustomBlockMaterial;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Auto-generates a Bedrock {@link ResourcePack} zip bundle from registered {@link CustomBlockDefinition}s,
 * generating {@code manifest.json}, {@code blocks.json}, {@code textures/terrain_texture.json},
 * and {@code texts/en_US.lang}.
 */
public final class PackBuilder {

    private PackBuilder() {
    }

    public static @Nullable ResourcePack build(@NotNull BlockManager blockManager) {
        return build(blockManager, Map.of());
    }

    public static @Nullable ResourcePack build(@NotNull BlockManager blockManager, @NotNull Map<String, byte[]> texturePngs) {
        Collection<CustomBlockDefinition> customBlocks = blockManager.getCustomBlocks();
        if (customBlocks.isEmpty()) {
            return null;
        }

        Map<String, byte[]> files = new TreeMap<>();
        StringBuilder lang = new StringBuilder();
        StringBuilder blocksJson = new StringBuilder("{\n  \"format_version\": [1, 1, 0]");
        StringBuilder terrainJson = new StringBuilder("{\n  \"resource_pack_name\": \"fruitfly\",\n  \"texture_name\": \"atlas.terrain\",\n  \"padding\": 8,\n  \"num_mip_levels\": 4,\n  \"texture_data\": {\n");

        boolean firstTexture = true;
        for (CustomBlockDefinition def : customBlocks) {
            String id = def.identifier();
            String displayName = formatDisplayName(id);
            lang.append("tile.").append(id).append(".name=").append(displayName).append('\n');

            CustomBlockMaterial mat = def.properties().textures().values().stream().findFirst().orElse(null);
            String texName = mat != null ? mat.texture() : "df_" + id.replace(':', '_');
            blocksJson.append(",\n  \"").append(id).append("\": {\"textures\": \"").append(texName).append("\"}");

            if (!firstTexture) terrainJson.append(",\n");
            firstTexture = false;
            terrainJson.append("    \"").append(texName).append("\": {\"textures\": \"textures/blocks/").append(texName).append("\"}");

            byte[] png = texturePngs.getOrDefault(texName, texturePngs.get(id));
            if (png != null && png.length > 0) {
                files.put("textures/blocks/" + texName + ".png", png);
            }
        }
        blocksJson.append("\n}\n");
        terrainJson.append("\n  }\n}\n");

        files.put("blocks.json", blocksJson.toString().getBytes(StandardCharsets.UTF_8));
        files.put("textures/terrain_texture.json", terrainJson.toString().getBytes(StandardCharsets.UTF_8));
        files.put("texts/en_US.lang", lang.toString().getBytes(StandardCharsets.UTF_8));
        files.put("texts/languages.json", "[\"en_US\"]".getBytes(StandardCharsets.UTF_8));

        try (InputStream icon = PackBuilder.class.getClassLoader().getResourceAsStream("fruitfly/pack_icon.png")) {
            if (icon != null) {
                files.put("pack_icon.png", icon.readAllBytes());
            }
        } catch (IOException ignored) {
        }

        byte[] contentDigest = hashFiles(files);
        UUID headerUuid = uuidFromSlice(contentDigest, 0);
        UUID moduleUuid = uuidFromSlice(contentDigest, 16);

        String manifest = """
                {
                  "format_version": 2,
                  "header": {
                    "name": "fruitfly auto-generated resource pack",
                    "description": "This resource pack contains auto-generated content from fruitfly",
                    "uuid": "%s",
                    "version": [0, 0, 1],
                    "min_engine_version": [1, 21, 0]
                  },
                  "modules": [
                    {
                      "description": "This resource pack contains auto-generated content from fruitfly",
                      "type": "resources",
                      "uuid": "%s",
                      "version": [0, 0, 1]
                    }
                  ]
                }
                """.formatted(headerUuid, moduleUuid);
        files.put("manifest.json", manifest.getBytes(StandardCharsets.UTF_8));

        ByteArrayOutputStream baos = new ByteArrayOutputStream(4096);
        try (ZipOutputStream zos = new ZipOutputStream(baos)) {
            for (Map.Entry<String, byte[]> entry : files.entrySet()) {
                ZipEntry ze = new ZipEntry(entry.getKey());
                ze.setTime(0L);
                zos.putNextEntry(ze);
                zos.write(entry.getValue());
                zos.closeEntry();
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to package generated resource pack", e);
        }

        return new ResourcePack(headerUuid, "0.0.1", baos.toByteArray());
    }

    private static byte[] hashFiles(Map<String, byte[]> files) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            for (Map.Entry<String, byte[]> e : files.entrySet()) {
                md.update(e.getKey().getBytes(StandardCharsets.UTF_8));
                md.update(e.getValue());
            }
            return md.digest();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static UUID uuidFromSlice(byte[] bytes, int offset) {
        ByteBuffer buf = ByteBuffer.wrap(bytes, offset, 16);
        return new UUID(buf.getLong(), buf.getLong());
    }

    private static String formatDisplayName(String identifier) {
        int colon = identifier.indexOf(':');
        String raw = colon >= 0 ? identifier.substring(colon + 1) : identifier;
        String[] parts = raw.split("_");
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            if (p.isEmpty()) continue;
            if (!sb.isEmpty()) sb.append(' ');
            sb.append(Character.toUpperCase(p.charAt(0))).append(p.substring(1));
        }
        return sb.isEmpty() ? identifier : sb.toString();
    }
}
