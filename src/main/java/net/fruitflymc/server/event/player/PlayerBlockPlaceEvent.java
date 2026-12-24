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
 * Fired when a player places a block.
 */
public final class PlayerBlockPlaceEvent implements PlayerInstanceEvent, BlockEvent, CancellableEvent {

    private final Player player;
    private Block block;
    private final BlockFace blockFace;
    private final Point blockPosition;
    private boolean consumeBlock = true;
    private boolean cancelled;

    public PlayerBlockPlaceEvent(
            @NotNull Player player,
            @NotNull Block block,
            @NotNull BlockFace blockFace,
            @NotNull Point blockPosition
    ) {
        this.player = player;
        this.block = block;
        this.blockFace = blockFace;
        this.blockPosition = blockPosition;
    }

    @Override
    public @NotNull Player getPlayer() {
        return player;
    }

    @Override
    public @NotNull Block getBlock() {
        return block;
    }

    public void setBlock(@NotNull Block block) {
        this.block = block;
    }

    public @NotNull BlockFace getBlockFace() {
        return blockFace;
    }

    @Override
    public @NotNull Point getBlockPosition() {
        return blockPosition;
    }

    public boolean shouldConsumeBlock() {
        return consumeBlock;
    }

    public void consumeBlock(boolean consumeBlock) {
        this.consumeBlock = consumeBlock;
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
