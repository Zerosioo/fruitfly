package net.fruitflymc.server.item.recipe;

import net.fruitflymc.server.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Brewing stand potion mix recipe.
 */
public record PotionRecipe(
        @NotNull ItemStack input,
        @NotNull ItemStack reagent,
        @NotNull ItemStack output
) implements Recipe {

    @Override
    public @NotNull String block() {
        return "brewing_stand";
    }

    @Override
    public @NotNull List<ItemStack> outputs() {
        return List.of(output);
    }
}
