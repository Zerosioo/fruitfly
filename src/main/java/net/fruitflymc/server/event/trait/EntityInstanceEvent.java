package net.fruitflymc.server.event.trait;

import net.fruitflymc.server.instance.Instance;
import org.jetbrains.annotations.NotNull;

/**
 * Trait for events involving both an {@link net.fruitflymc.server.entity.Entity} and its {@link Instance}.
 */
public interface EntityInstanceEvent extends EntityEvent, InstanceEvent {

    @Override
    default @NotNull Instance getInstance() {
        return getEntity().getInstance();
    }
}
