package net.fruitflymc.server.event.inventory;

import net.fruitflymc.server.entity.Player;
import net.fruitflymc.server.event.CancellableEvent;
import net.fruitflymc.server.event.trait.InventoryEvent;
import net.fruitflymc.server.event.trait.PlayerEvent;
import net.fruitflymc.server.inventory.AbstractInventory;
import org.jetbrains.annotations.NotNull;

/**
 * Fired when a player opens an inventory.
 */
public final class InventoryOpenEvent implements InventoryEvent, PlayerEvent, CancellableEvent {

    private final AbstractInventory inventory;
    private final Player player;
    private boolean cancelled;

    public InventoryOpenEvent(@NotNull AbstractInventory inventory, @NotNull Player player) {
        this.inventory = inventory;
        this.player = player;
    }

    @Override
    public @NotNull AbstractInventory getInventory() {
        return inventory;
    }

    @Override
    public @NotNull Player getPlayer() {
        return player;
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
