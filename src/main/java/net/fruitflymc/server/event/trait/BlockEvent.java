package net.fruitflymc.server.event.trait;

import net.fruitflymc.server.coordinate.Point;
import net.fruitflymc.server.event.Event;
import net.fruitflymc.server.instance.block.Block;
import org.jetbrains.annotations.NotNull;

/**
 * Trait for events targeting a {@link Block} in a world.
 */
public interface BlockEvent extends Event {

    @NotNull Block getBlock();

    @NotNull Point getBlockPosition();
}
