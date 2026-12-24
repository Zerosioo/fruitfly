package net.fruitflymc.server.event.inventory;

import net.fruitflymc.server.entity.Player;
import net.fruitflymc.server.event.trait.InventoryEvent;
import net.fruitflymc.server.event.trait.PlayerEvent;
import net.fruitflymc.server.inventory.AbstractInventory;
import org.jetbrains.annotations.NotNull;

/**
 * Fired when a player closes an inventory.
 */
public record InventoryCloseEvent(@NotNull AbstractInventory inventory, @NotNull Player player)
        implements InventoryEvent, PlayerEvent {

    @Override
    public @NotNull AbstractInventory getInventory() {
        return inventory;
    }

    @Override
    public @NotNull Player getPlayer() {
        return player;
    }
}
