package net.fruitflymc.server.item;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Loads vanilla Bedrock item tags from {@code fruitfly/item_tags.json}
 *.
 */
public final class ItemTagRegistry {

    private static volatile @Nullable ItemTagRegistry INSTANCE;

    private final Map<String, Set<String>> tags;

    private ItemTagRegistry(@NotNull Map<String, Set<String>> tags) {
        this.tags = Collections.unmodifiableMap(tags);
    }

    public static @NotNull ItemTagRegistry get() {
        ItemTagRegistry inst = INSTANCE;
        if (inst == null) {
            synchronized (ItemTagRegistry.class) {
                inst = INSTANCE;
                if (inst == null) {
                    inst = load();
                    INSTANCE = inst;
                }
            }
        }
        return inst;
    }

    private static @NotNull ItemTagRegistry load() {
        Map<String, Set<String>> map = new LinkedHashMap<>();
        try (InputStream in = ItemTagRegistry.class.getClassLoader().getResourceAsStream("fruitfly/item_tags.json")) {
            if (in != null) {
                String json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                parseTagMap(json, map);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load fruitfly/item_tags.json", e);
        }
        return new ItemTagRegistry(map);
    }

    public boolean contains(@NotNull String tag, @NotNull String itemName) {
        Set<String> set = tags.get(tag);
        return set != null && set.contains(itemName);
    }

    public boolean contains(@NotNull String tag, @NotNull Material material) {
        return contains(tag, material.name());
    }

    public @NotNull Set<String> getItems(@NotNull String tag) {
        return tags.getOrDefault(tag, Set.of());
    }

    public @NotNull Set<String> getAllTags() {
        return tags.keySet();
    }

    public int tagCount() {
        return tags.size();
    }

    private static void parseTagMap(@NotNull String json, @NotNull Map<String, Set<String>> out) {
        int i = 0;
        int len = json.length();
        while (i < len) {
            i = skipWs(json, i);
            if (i >= len || json.charAt(i) == '}') break;
            if (json.charAt(i) == '{' || json.charAt(i) == ',') {
                i++;
                continue;
            }
            if (json.charAt(i) != '"') {
                i++;
                continue;
            }
            int[] keyEnd = new int[1];
            String key = readString(json, i, keyEnd);
            i = skipWs(json, keyEnd[0]);
            if (i < len && json.charAt(i) == ':') i++;
            i = skipWs(json, i);
            Set<String> values = new LinkedHashSet<>();
            if (i < len && json.charAt(i) == '[') {
                i++;
                while (i < len) {
                    i = skipWs(json, i);
                    if (i >= len || json.charAt(i) == ']') {
                        i++;
                        break;
                    }
                    if (json.charAt(i) == ',') {
                        i++;
                        continue;
                    }
                    if (json.charAt(i) == '"') {
                        int[] valEnd = new int[1];
                        values.add(readString(json, i, valEnd));
                        i = valEnd[0];
                    } else {
                        i++;
                    }
                }
            }
            out.put(key, Collections.unmodifiableSet(values));
        }
    }

    private static int skipWs(String s, int i) {
        while (i < s.length() && Character.isWhitespace(s.charAt(i))) i++;
        return i;
    }

    private static String readString(String s, int startQuote, int[] nextIdx) {
        StringBuilder sb = new StringBuilder();
        int i = startQuote + 1;
        while (i < s.length()) {
            char c = s.charAt(i++);
            if (c == '\\' && i < s.length()) {
                sb.append(s.charAt(i++));
            } else if (c == '"') {
                break;
            } else {
                sb.append(c);
            }
        }
        nextIdx[0] = i;
        return sb.toString();
    }
}
