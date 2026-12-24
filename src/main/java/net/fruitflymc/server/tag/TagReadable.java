package net.fruitflymc.server.tag;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Read-only access to typed {@link Tag} metadata.
 */
public interface TagReadable {

    <T> @Nullable T getTag(@NotNull Tag<T> tag);

    default boolean hasTag(@NotNull Tag<?> tag) {
        return getTag(tag) != null;
    }
}
