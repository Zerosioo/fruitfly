package net.fruitflymc.server.event.trait;

import net.fruitflymc.server.entity.Player;
import org.jetbrains.annotations.NotNull;

/**
 * Trait for events targeting a {@link Player}.
 */
public interface PlayerEvent extends EntityEvent {

    @NotNull Player getPlayer();

    @Override
    default @NotNull Player getEntity() {
        return getPlayer();
    }
}
