package net.fruitflymc.server.event.trait;

import net.fruitflymc.server.event.Event;
import net.fruitflymc.server.inventory.AbstractInventory;
import org.jetbrains.annotations.NotNull;

/**
 * Trait for events targeting an inventory.
 */
public interface InventoryEvent extends Event {

    @NotNull AbstractInventory getInventory();
}
