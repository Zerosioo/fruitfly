package net.fruitflymc.server.tag;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Thread-safe tag storage handler.
 */
public interface TagHandler extends TagWritable {

    @NotNull TagHandler newHandler();

    static @NotNull TagHandler newConcurrent() {
        return new SimpleTagHandler();
    }

    final class SimpleTagHandler implements TagHandler {
        private final Map<String, Object> values = new ConcurrentHashMap<>();

        @Override
        @SuppressWarnings("unchecked")
        public <T> @Nullable T getTag(@NotNull Tag<T> tag) {
            Object v = values.get(tag.getKey());
            if (v == null) {
                return tag.createDefault();
            }
            return tag.getType().isInstance(v) ? (T) v : tag.createDefault();
        }

        @Override
        public boolean hasTag(@NotNull Tag<?> tag) {
            return values.containsKey(tag.getKey());
        }

        @Override
        public <T> void setTag(@NotNull Tag<T> tag, @Nullable T value) {
            if (value == null) {
                values.remove(tag.getKey());
            } else {
                values.put(tag.getKey(), value);
            }
        }

        @Override
        public @NotNull TagHandler newHandler() {
            SimpleTagHandler copy = new SimpleTagHandler();
            copy.values.putAll(this.values);
            return copy;
        }
    }
}
