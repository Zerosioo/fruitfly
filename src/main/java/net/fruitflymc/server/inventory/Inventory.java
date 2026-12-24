package net.fruitflymc.server.inventory;

import net.fruitflymc.server.tag.Tag;
import net.fruitflymc.server.tag.TagHandler;
import net.fruitflymc.server.text.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/**
 * Named chest/container inventory.
 */
public class Inventory extends AbstractInventory implements TagHandler {

    private final InventoryType inventoryType;
    private Component title;
    private final TagHandler tagHandler = TagHandler.newConcurrent();

    public Inventory(@NotNull InventoryType inventoryType, @NotNull Component title) {
        super(Objects.requireNonNull(inventoryType).getSize());
        this.inventoryType = inventoryType;
        this.title = Objects.requireNonNull(title);
    }

    public Inventory(@NotNull InventoryType inventoryType, @NotNull String title) {
        this(inventoryType, Component.text(title));
    }

    public @NotNull InventoryType getInventoryType() {
        return inventoryType;
    }

    public @NotNull Component getTitle() {
        return title;
    }

    public void setTitle(@NotNull Component title) {
        this.title = Objects.requireNonNull(title);
    }

    @Override
    public <T> @Nullable T getTag(@NotNull Tag<T> tag) {
        return tagHandler.getTag(tag);
    }

    @Override
    public <T> void setTag(@NotNull Tag<T> tag, @Nullable T value) {
        tagHandler.setTag(tag, value);
    }

    @Override
    public @NotNull TagHandler newHandler() {
        return tagHandler.newHandler();
    }
}
