package net.fruitflymc.server.event.instance;

import net.fruitflymc.server.event.trait.InstanceEvent;
import net.fruitflymc.server.instance.Instance;
import org.jetbrains.annotations.NotNull;

/**
 * Fired when an {@link Instance} is registered in {@link net.fruitflymc.server.instance.InstanceManager}.
 */
public record InstanceRegisterEvent(@NotNull Instance instance) implements InstanceEvent {

    @Override
    public @NotNull Instance getInstance() {
        return instance;
    }
}
