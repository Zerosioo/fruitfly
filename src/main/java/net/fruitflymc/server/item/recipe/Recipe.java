package net.fruitflymc.server.item.recipe;

import net.fruitflymc.server.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Base crafting/smelting/smithing/brewing recipe interface.
 */
public sealed interface Recipe permits ShapedRecipe, ShapelessRecipe, FurnaceRecipe, SmithingTransformRecipe, SmithingTrimRecipe, PotionRecipe, MultiRecipe {

    @NotNull String block();

    @NotNull List<ItemStack> outputs();

    default int priority() {
        return 0;
    }
}
