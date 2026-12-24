package net.fruitflymc.server.event.trait;

import net.fruitflymc.server.event.Event;
import net.fruitflymc.server.item.ItemStack;
import org.jetbrains.annotations.NotNull;

/**
 * Trait for events involving an {@link ItemStack}.
 */
public interface ItemEvent extends Event {

    @NotNull ItemStack getItemStack();
}
