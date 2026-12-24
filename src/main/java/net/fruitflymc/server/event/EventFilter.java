package net.fruitflymc.server.event;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.function.Function;

/**
 * Defines an event hierarchy filter for {@link EventNode}s.
 *
 * @param <E> base event type handled by the node
 * @param <H> target handler/object extracted from the event
 */
public final class EventFilter<E extends Event, H> {

    public static final EventFilter<Event, Void> ALL = new EventFilter<>(Event.class, null, event -> null);
    public static final EventFilter<net.fruitflymc.server.event.trait.EntityEvent, net.fruitflymc.server.entity.Entity> ENTITY =
            from(net.fruitflymc.server.event.trait.EntityEvent.class, net.fruitflymc.server.entity.Entity.class, net.fruitflymc.server.event.trait.EntityEvent::getEntity);
    public static final EventFilter<net.fruitflymc.server.event.trait.PlayerEvent, net.fruitflymc.server.entity.Player> PLAYER =
            from(net.fruitflymc.server.event.trait.PlayerEvent.class, net.fruitflymc.server.entity.Player.class, net.fruitflymc.server.event.trait.PlayerEvent::getPlayer);
    public static final EventFilter<net.fruitflymc.server.event.trait.InstanceEvent, net.fruitflymc.server.instance.Instance> INSTANCE =
            from(net.fruitflymc.server.event.trait.InstanceEvent.class, net.fruitflymc.server.instance.Instance.class, net.fruitflymc.server.event.trait.InstanceEvent::getInstance);
    public static final EventFilter<net.fruitflymc.server.event.trait.InventoryEvent, net.fruitflymc.server.inventory.AbstractInventory> INVENTORY =
            from(net.fruitflymc.server.event.trait.InventoryEvent.class, net.fruitflymc.server.inventory.AbstractInventory.class, net.fruitflymc.server.event.trait.InventoryEvent::getInventory);
    public static final EventFilter<net.fruitflymc.server.event.trait.ItemEvent, net.fruitflymc.server.item.ItemStack> ITEM =
            from(net.fruitflymc.server.event.trait.ItemEvent.class, net.fruitflymc.server.item.ItemStack.class, net.fruitflymc.server.event.trait.ItemEvent::getItemStack);

    private final Class<E> eventType;
    private final @Nullable Class<H> handlerType;
    private final Function<E, @Nullable H> handlerGetter;

    private EventFilter(
            @NotNull Class<E> eventType,
            @Nullable Class<H> handlerType,
            @NotNull Function<E, @Nullable H> handlerGetter
    ) {
        this.eventType = Objects.requireNonNull(eventType);
        this.handlerType = handlerType;
        this.handlerGetter = Objects.requireNonNull(handlerGetter);
    }

    public static <E extends Event, H> @NotNull EventFilter<E, H> from(
            @NotNull Class<E> eventType,
            @NotNull Class<H> handlerType,
            @NotNull Function<E, @Nullable H> handlerGetter
    ) {
        return new EventFilter<>(eventType, Objects.requireNonNull(handlerType), handlerGetter);
    }

    public @NotNull Class<E> eventType() {
        return eventType;
    }

    public @Nullable Class<H> handlerType() {
        return handlerType;
    }

    public @Nullable H getHandler(@NotNull E event) {
        return handlerGetter.apply(event);
    }
}
