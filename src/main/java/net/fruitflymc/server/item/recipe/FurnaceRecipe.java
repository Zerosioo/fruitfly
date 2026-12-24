package net.fruitflymc.server.item.recipe;

import net.fruitflymc.server.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Furnace/smoker/blast furnace smelting recipe.
 */
public record FurnaceRecipe(
        @NotNull ItemStack input,
        @NotNull ItemStack output,
        @NotNull String block
) implements Recipe {

    public FurnaceRecipe(@NotNull ItemStack input, @NotNull ItemStack output) {
        this(input, output, "furnace");
    }

    @Override
    public @NotNull List<ItemStack> outputs() {
        return List.of(output);
    }
}
