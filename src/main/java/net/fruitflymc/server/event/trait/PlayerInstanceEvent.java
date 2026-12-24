package net.fruitflymc.server.event.trait;

/**
 * Trait for events involving both a {@link net.fruitflymc.server.entity.Player} and an {@link net.fruitflymc.server.instance.Instance}.
 */
public interface PlayerInstanceEvent extends PlayerEvent, EntityInstanceEvent {
}
