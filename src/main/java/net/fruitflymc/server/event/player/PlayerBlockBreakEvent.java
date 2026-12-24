package net.fruitflymc.server.event.player;

import net.fruitflymc.server.coordinate.Point;
import net.fruitflymc.server.entity.Player;
import net.fruitflymc.server.event.CancellableEvent;
import net.fruitflymc.server.event.trait.BlockEvent;
import net.fruitflymc.server.event.trait.PlayerInstanceEvent;
import net.fruitflymc.server.instance.block.Block;
import org.jetbrains.annotations.NotNull;

/**
 * Fired when a player breaks a block.
 */
public final class PlayerBlockBreakEvent implements PlayerInstanceEvent, BlockEvent, CancellableEvent {

    private final Player player;
    private final Block block;
    private final Point blockPosition;
    private Block resultBlock = Block.AIR;
    private boolean cancelled;

    public PlayerBlockBreakEvent(@NotNull Player player, @NotNull Block block, @NotNull Point blockPosition) {
        this.player = player;
        this.block = block;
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

    @Override
    public @NotNull Point getBlockPosition() {
        return blockPosition;
    }

    public @NotNull Block getResultBlock() {
        return resultBlock;
    }

    public void setResultBlock(@NotNull Block resultBlock) {
        this.resultBlock = resultBlock;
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
