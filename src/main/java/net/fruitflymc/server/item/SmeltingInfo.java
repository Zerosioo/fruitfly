package net.fruitflymc.server.item;

import org.jetbrains.annotations.NotNull;

/**
 * Smelting result and XP reward for a smeltable item.
 */
public record SmeltingInfo(@NotNull ItemStack product, double experience) {

    public SmeltingInfo(@NotNull Material material, double experience) {
        this(ItemStack.of(material, 1), experience);
    }
}
