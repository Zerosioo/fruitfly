package net.fruitflymc.server.event.trait;

import net.fruitflymc.server.event.Event;
import net.fruitflymc.server.instance.Instance;
import org.jetbrains.annotations.NotNull;

/**
 * Trait for events targeting an {@link Instance}.
 */
public interface InstanceEvent extends Event {

    @NotNull Instance getInstance();
}
