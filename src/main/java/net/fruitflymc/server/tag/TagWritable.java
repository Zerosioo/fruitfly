package net.fruitflymc.server.tag;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Mutable access to typed {@link Tag} metadata.
 */
public interface TagWritable extends TagReadable {

    <T> void setTag(@NotNull Tag<T> tag, @Nullable T value);

    default void removeTag(@NotNull Tag<?> tag) {
        setTag(tag, null);
    }
}
