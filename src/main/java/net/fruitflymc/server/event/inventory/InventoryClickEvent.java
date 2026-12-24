package net.fruitflymc.server.event.inventory;

import net.fruitflymc.server.entity.Player;
import net.fruitflymc.server.event.CancellableEvent;
import net.fruitflymc.server.event.trait.InventoryEvent;
import net.fruitflymc.server.event.trait.PlayerEvent;
import net.fruitflymc.server.inventory.AbstractInventory;
import net.fruitflymc.server.item.ItemStack;
import org.jetbrains.annotations.NotNull;

/**
 * Fired when a player clicks a slot inside an inventory.
 */
public final class InventoryClickEvent implements InventoryEvent, PlayerEvent, CancellableEvent {

    private final AbstractInventory inventory;
    private final Player player;
    private final int slot;
    private final ItemStack clickedItem;
    private boolean cancelled;

    public InventoryClickEvent(
            @NotNull AbstractInventory inventory,
            @NotNull Player player,
            int slot,
            @NotNull ItemStack clickedItem
    ) {
        this.inventory = inventory;
        this.player = player;
        this.slot = slot;
        this.clickedItem = clickedItem;
    }

    @Override
    public @NotNull AbstractInventory getInventory() {
        return inventory;
    }

    @Override
    public @NotNull Player getPlayer() {
        return player;
    }

    public int getSlot() {
        return slot;
    }

    public @NotNull ItemStack getClickedItem() {
        return clickedItem;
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
