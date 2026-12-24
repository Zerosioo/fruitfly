package net.fruitflymc.server.event.trait;

import net.fruitflymc.server.entity.Entity;
import net.fruitflymc.server.event.Event;
import org.jetbrains.annotations.NotNull;

/**
 * Trait for events targeting an {@link Entity}.
 */
public interface EntityEvent extends Event {

    @NotNull Entity getEntity();
}
