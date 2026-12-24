package net.fruitflymc.server.event.player;

import net.fruitflymc.server.coordinate.Point;
import net.fruitflymc.server.entity.Player;
import net.fruitflymc.server.event.CancellableEvent;
import net.fruitflymc.server.event.trait.BlockEvent;
import net.fruitflymc.server.event.trait.PlayerInstanceEvent;
import net.fruitflymc.server.instance.block.Block;
import net.fruitflymc.server.instance.block.BlockFace;
import org.jetbrains.annotations.NotNull;

/**
 * Fired when a player right-clicks/interacts with a block.
 */
public final class PlayerBlockInteractEvent implements PlayerInstanceEvent, BlockEvent, CancellableEvent {

    private final Player player;
    private final Block block;
    private final Point blockPosition;
    private final BlockFace blockFace;
    private boolean cancelled;

    public PlayerBlockInteractEvent(
            @NotNull Player player,
            @NotNull Block block,
            @NotNull Point blockPosition,
            @NotNull BlockFace blockFace
    ) {
        this.player = player;
        this.block = block;
        this.blockPosition = blockPosition;
        this.blockFace = blockFace;
    }

    @Override
    public @NotNull Player getPlayer() {
        return player;
    }

    @Override
    public @NotNull Block getBlock() {
        return block;
    }

    @Override
    public @NotNull Point getBlockPosition() {
        return blockPosition;
    }

    public @NotNull BlockFace getBlockFace() {
        return blockFace;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
    }
}
