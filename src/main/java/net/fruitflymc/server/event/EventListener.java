package net.fruitflymc.server.event;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * Listener wrapper with optional filtering, expiration count, and priority,
 *.
 */
public interface EventListener<T extends Event> {

    @NotNull Class<T> eventType();

    @NotNull Result run(@NotNull T event);

    static <T extends Event> @NotNull EventListener<T> of(@NotNull Class<T> eventType, @NotNull Consumer<T> handler) {
        return builder(eventType).handler(handler).build();
    }

    static <T extends Event> @NotNull Builder<T> builder(@NotNull Class<T> eventType) {
        return new Builder<>(eventType);
    }

    enum Result {
        SUCCESS,
        CANCELLED,
        EXPIRED,
        INVALID
    }

    final class Builder<T extends Event> {
        private final Class<T> eventType;
        private final List<Predicate<T>> filters = new ArrayList<>();
        private boolean ignoreCancelled = true;
        private int expireCount = 0;
        private Predicate<T> expireWhen = null;
        private Consumer<T> handler;

        private Builder(@NotNull Class<T> eventType) {
            this.eventType = Objects.requireNonNull(eventType);
        }

        public @NotNull Builder<T> filter(@NotNull Predicate<T> filter) {
            this.filters.add(Objects.requireNonNull(filter));
            return this;
        }

        public @NotNull Builder<T> ignoreCancelled(boolean ignoreCancelled) {
            this.ignoreCancelled = ignoreCancelled;
            return this;
        }

        public @NotNull Builder<T> expireCount(int expireCount) {
            this.expireCount = expireCount;
            return this;
        }

        public @NotNull Builder<T> expireWhen(@NotNull Predicate<T> expireWhen) {
            this.expireWhen = Objects.requireNonNull(expireWhen);
            return this;
        }

        public @NotNull Builder<T> handler(@NotNull Consumer<T> handler) {
            this.handler = Objects.requireNonNull(handler);
            return this;
        }

        public @NotNull EventListener<T> build() {
            Objects.requireNonNull(handler, "EventListener handler must be set");
            List<Predicate<T>> frozenFilters = List.copyOf(filters);
            int maxCalls = expireCount;
            Predicate<T> expirePredicate = expireWhen;
            boolean ignoreCancel = ignoreCancelled;
            Consumer<T> action = handler;
            AtomicInteger calls = new AtomicInteger(0);

            return new EventListener<>() {
                @Override
                public @NotNull Class<T> eventType() {
                    return eventType;
                }

                @Override
                public @NotNull Result run(@NotNull T event) {
                    if (ignoreCancel && event instanceof CancellableEvent c && c.isCancelled()) {
                        return Result.CANCELLED;
                    }
                    if (expirePredicate != null && expirePredicate.test(event)) {
                        return Result.EXPIRED;
                    }
                    for (Predicate<T> filter : frozenFilters) {
                        if (!filter.test(event)) {
                            return Result.INVALID;
                        }
                    }
                    action.accept(event);
                    if (maxCalls > 0 && calls.incrementAndGet() >= maxCalls) {
                        return Result.EXPIRED;
                    }
                    return Result.SUCCESS;
                }
            };
        }
    }
}
