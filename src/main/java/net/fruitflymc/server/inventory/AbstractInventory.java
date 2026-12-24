package net.fruitflymc.server.inventory;

import net.fruitflymc.server.entity.Player;
import net.fruitflymc.server.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.Collections;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

/**
 * Base container implementation managing item slots and viewers.
 */
public abstract class AbstractInventory {

    protected final ItemStack[] itemStacks;
    private final Set<Player> viewers = new CopyOnWriteArraySet<>();

    protected AbstractInventory(int size) {
        this.itemStacks = new ItemStack[size];
        Arrays.fill(this.itemStacks, ItemStack.AIR);
    }

    public int getSize() {
        return itemStacks.length;
    }

    public synchronized @NotNull ItemStack getItemStack(int slot) {
        checkSlot(slot);
        return itemStacks[slot];
    }

    public synchronized void setItemStack(int slot, @NotNull ItemStack itemStack) {
        checkSlot(slot);
        itemStacks[slot] = itemStack == null ? ItemStack.AIR : itemStack;
        onSlotChanged(slot);
    }

    public synchronized boolean addItemStack(@NotNull ItemStack itemStack) {
        return addItemStackRemainder(itemStack).isAir();
    }

    public synchronized @NotNull ItemStack addItemStackRemainder(@NotNull ItemStack itemStack) {
        if (itemStack.isAir()) return ItemStack.AIR;
        int remaining = itemStack.amount();
        int maxStack = itemStack.material().maxStackSize();

        // First pass: merge into existing similar stacks
        for (int i = 0; i < itemStacks.length && remaining > 0; i++) {
            ItemStack existing = itemStacks[i];
            if (!existing.isAir() && existing.isSimilar(itemStack) && existing.amount() < maxStack) {
                int add = Math.min(remaining, maxStack - existing.amount());
                itemStacks[i] = existing.withAmount(existing.amount() + add);
                onSlotChanged(i);
                remaining -= add;
            }
        }

        // Second pass: place into empty slots
        for (int i = 0; i < itemStacks.length && remaining > 0; i++) {
            if (itemStacks[i].isAir()) {
                int add = Math.min(remaining, maxStack);
                itemStacks[i] = itemStack.withAmount(add);
                onSlotChanged(i);
                remaining -= add;
            }
        }
        return remaining <= 0 ? ItemStack.AIR : itemStack.withAmount(remaining);
    }

    public synchronized boolean takeItemStack(@NotNull ItemStack itemStack) {
        if (itemStack.isAir()) return true;
        int remaining = itemStack.amount();
        for (int i = 0; i < itemStacks.length && remaining > 0; i++) {
            ItemStack existing = itemStacks[i];
            if (!existing.isAir() && existing.isSimilar(itemStack)) {
                int take = Math.min(remaining, existing.amount());
                int left = existing.amount() - take;
                itemStacks[i] = left <= 0 ? ItemStack.AIR : existing.withAmount(left);
                onSlotChanged(i);
                remaining -= take;
            }
        }
        return remaining == 0;
    }

    public synchronized void clear() {
        for (int i = 0; i < itemStacks.length; i++) {
            if (!itemStacks[i].isAir()) {
                itemStacks[i] = ItemStack.AIR;
                onSlotChanged(i);
            }
        }
    }

    public @NotNull Set<Player> getViewers() {
        return Collections.unmodifiableSet(viewers);
    }

    public boolean addViewer(@NotNull Player player) {
        return viewers.add(player);
    }

    public boolean removeViewer(@NotNull Player player) {
        return viewers.remove(player);
    }

    protected void onSlotChanged(int slot) {
    }

    private void checkSlot(int slot) {
        if (slot < 0 || slot >= itemStacks.length) {
            throw new IndexOutOfBoundsException("Slot " + slot + " out of bounds for size " + itemStacks.length);
        }
    }
}
