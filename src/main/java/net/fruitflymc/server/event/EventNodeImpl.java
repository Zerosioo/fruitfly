package net.fruitflymc.server.event;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BiPredicate;
import java.util.function.Consumer;

/**
 * Thread-safe hierarchical {@link EventNode} implementation.
 */
public class EventNodeImpl<E extends Event> implements EventNode<E> {

    private static final Logger LOGGER = LoggerFactory.getLogger(EventNodeImpl.class);

    private final String name;
    private final EventFilter<E, ?> filter;
    private final @Nullable BiPredicate<E, @Nullable Object> predicate;
    private final List<EventListener<? extends E>> listeners = new CopyOnWriteArrayList<>();
    private final List<EventNode<? extends E>> children = new CopyOnWriteArrayList<>();
    private volatile int priority = 0;

    @SuppressWarnings("unchecked")
    protected <H> EventNodeImpl(
            @NotNull String name,
            @NotNull EventFilter<E, H> filter,
            @Nullable BiPredicate<E, @Nullable H> predicate
    ) {
        this.name = Objects.requireNonNull(name, "name");
        this.filter = Objects.requireNonNull(filter, "filter");
        this.predicate = (BiPredicate<E, @Nullable Object>) predicate;
    }

    @Override
    public @NotNull String getName() {
        return name;
    }

    @Override
    public int getPriority() {
        return priority;
    }

    @Override
    public @NotNull EventNode<E> setPriority(int priority) {
        this.priority = priority;
        return this;
    }

    @Override
    public <T extends E> @NotNull EventNode<E> addListener(@NotNull Class<T> eventType, @NotNull Consumer<T> listener) {
        return addListener(EventListener.of(eventType, listener));
    }

    @Override
    public <T extends E> @NotNull EventNode<E> addListener(@NotNull EventListener<T> listener) {
        this.listeners.add(Objects.requireNonNull(listener));
        return this;
    }

    @Override
    public <T extends E> void register(@NotNull EventListener<T> listener) {
        addListener(listener);
    }

    @Override
    public @NotNull EventNode<E> removeListener(@NotNull EventListener<?> listener) {
        this.listeners.remove(listener);
        return this;
    }

    @Override
    public @NotNull EventNode<E> addChild(@NotNull EventNode<? extends E> child) {
        this.children.add(Objects.requireNonNull(child));
        this.children.sort(Comparator.comparingInt(EventNode::getPriority));
        return this;
    }

    @Override
    public @NotNull EventNode<E> removeChild(@NotNull EventNode<? extends E> child) {
        this.children.remove(child);
        return this;
    }

    @Override
    public @NotNull Collection<EventNode<? extends E>> getChildren() {
        return Collections.unmodifiableList(children);
    }

    @Override
    public @NotNull Collection<EventNode<? extends E>> findChildren(@NotNull String name) {
        List<EventNode<? extends E>> found = new ArrayList<>();
        for (EventNode<? extends E> child : children) {
            if (child.getName().equals(name)) {
                found.add(child);
            }
            found.addAll(findChildrenRecursive(child, name));
        }
        return found;
    }

    @SuppressWarnings("unchecked")
    private Collection<EventNode<? extends E>> findChildrenRecursive(EventNode<? extends E> parent, String name) {
        List<EventNode<? extends E>> found = new ArrayList<>();
        for (EventNode<?> child : parent.getChildren()) {
            if (child.getName().equals(name)) {
                found.add((EventNode<? extends E>) child);
            }
            found.addAll(findChildrenRecursive((EventNode<? extends E>) child, name));
        }
        return found;
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void call(@NotNull E event) {
        if (!filter.eventType().isInstance(event)) {
            return;
        }
        if (predicate != null) {
            Object handler = ((EventFilter) filter).getHandler(event);
            if (!predicate.test(event, handler)) {
                return;
            }
        }
        for (EventListener listener : listeners) {
            if (listener.eventType().isInstance(event)) {
                try {
                    EventListener.Result result = listener.run(event);
                    if (result == EventListener.Result.EXPIRED) {
                        listeners.remove(listener);
                    }
                } catch (Throwable t) {
                    LOGGER.error("Exception while dispatching event {} to listener in node {}",
                            event.getClass().getSimpleName(), name, t);
                }
            }
        }
        for (EventNode child : children) {
            child.call(event);
        }
    }
}
