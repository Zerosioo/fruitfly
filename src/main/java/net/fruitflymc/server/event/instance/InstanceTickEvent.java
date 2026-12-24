package net.fruitflymc.server.event.instance;

import net.fruitflymc.server.event.trait.InstanceEvent;
import net.fruitflymc.server.instance.Instance;
import org.jetbrains.annotations.NotNull;

/**
 * Fired each server tick for an {@link Instance}.
 */
public record InstanceTickEvent(@NotNull Instance instance, long durationMillis) implements InstanceEvent {

    @Override
    public @NotNull Instance getInstance() {
        return instance;
    }
}
