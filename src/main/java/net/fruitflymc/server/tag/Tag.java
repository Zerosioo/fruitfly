package net.fruitflymc.server.tag;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * Typed metadata key for attaching custom data to entities, players, blocks, items, and instances.
 *.
 */
public final class Tag<T> {

    private final String key;
    private final Class<T> type;
    private final @Nullable Supplier<T> defaultValue;

    private Tag(@NotNull String key, @NotNull Class<T> type, @Nullable Supplier<T> defaultValue) {
        this.key = Objects.requireNonNull(key, "key");
        this.type = Objects.requireNonNull(type, "type");
        this.defaultValue = defaultValue;
    }

    public static @NotNull Tag<String> String(@NotNull String key) {
        return new Tag<>(key, String.class, null);
    }

    public static @NotNull Tag<Integer> Integer(@NotNull String key) {
        return new Tag<>(key, Integer.class, null);
    }

    public static @NotNull Tag<Long> Long(@NotNull String key) {
        return new Tag<>(key, Long.class, null);
    }

    public static @NotNull Tag<Float> Float(@NotNull String key) {
        return new Tag<>(key, Float.class, null);
    }

    public static @NotNull Tag<Double> Double(@NotNull String key) {
        return new Tag<>(key, Double.class, null);
    }

    public static @NotNull Tag<Boolean> Boolean(@NotNull String key) {
        return new Tag<>(key, Boolean.class, null);
    }

    public static @NotNull Tag<byte[]> ByteArray(@NotNull String key) {
        return new Tag<>(key, byte[].class, null);
    }

    public static @NotNull Tag<UUID> UUID(@NotNull String key) {
        return new Tag<>(key, UUID.class, null);
    }

    public static <T> @NotNull Tag<T> Custom(@NotNull String key, @NotNull Class<T> type) {
        return new Tag<>(key, type, null);
    }

    public @NotNull String getKey() {
        return key;
    }

    public @NotNull Class<T> getType() {
        return type;
    }

    @Contract(pure = true)
    public @NotNull Tag<T> defaultValue(@NotNull Supplier<T> defaultValue) {
        return new Tag<>(key, type, Objects.requireNonNull(defaultValue));
    }

    @Contract(pure = true)
    public @NotNull Tag<T> defaultValue(@NotNull T value) {
        return new Tag<>(key, type, () -> value);
    }

    public @Nullable T createDefault() {
        return defaultValue != null ? defaultValue.get() : null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Tag<?> tag)) return false;
        return key.equals(tag.key) && type.equals(tag.type);
    }

    @Override
    public int hashCode() {
        return Objects.hash(key, type);
    }
}
