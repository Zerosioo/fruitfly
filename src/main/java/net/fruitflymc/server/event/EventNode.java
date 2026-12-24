package net.fruitflymc.server.event;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * Hierarchical node in the event tree.
 */
public interface EventNode<E extends Event> {

    static @NotNull EventNode<Event> all(@NotNull String name) {
        return new EventNodeImpl<>(name, EventFilter.ALL, null);
    }

    static <E extends Event, H> @NotNull EventNode<E> type(@NotNull String name, @NotNull EventFilter<E, H> filter) {
        return new EventNodeImpl<>(name, filter, null);
    }

    static <E extends Event, H> @NotNull EventNode<E> type(
            @NotNull String name,
            @NotNull EventFilter<E, H> filter,
            @NotNull BiPredicate<E, @Nullable H> predicate
    ) {
        return new EventNodeImpl<>(name, filter, predicate);
    }

    static <E extends Event> @NotNull EventNode<E> value(
            @NotNull String name,
            @NotNull EventFilter<E, ?> filter,
            @NotNull Object value
    ) {
        return new EventNodeImpl<>(name, filter, (event, handler) -> value.equals(handler));
    }

    @NotNull String getName();

    int getPriority();

    @Contract("_ -> this")
    @NotNull EventNode<E> setPriority(int priority);

    <T extends E> @NotNull EventNode<E> addListener(@NotNull Class<T> eventType, @NotNull Consumer<T> listener);

    <T extends E> @NotNull EventNode<E> addListener(@NotNull EventListener<T> listener);

    @NotNull EventNode<E> removeListener(@NotNull EventListener<?> listener);

    @Contract("_ -> this")
    @NotNull EventNode<E> addChild(@NotNull EventNode<? extends E> child);

    @Contract("_ -> this")
    @NotNull EventNode<E> removeChild(@NotNull EventNode<? extends E> child);

    @NotNull Collection<EventNode<? extends E>> getChildren();

    @NotNull Collection<EventNode<? extends E>> findChildren(@NotNull String name);

    <T extends E> void register(@NotNull EventListener<T> listener);

    void call(@NotNull E event);

    default void callCancellable(@NotNull E event, @NotNull Runnable successCallback) {
        call(event);
        if (!(event instanceof CancellableEvent c) || !c.isCancelled()) {
            successCallback.run();
        }
    }

    default @NotNull EventNode<E> filter(@NotNull Predicate<E> predicate) {
        return this;
    }
}
