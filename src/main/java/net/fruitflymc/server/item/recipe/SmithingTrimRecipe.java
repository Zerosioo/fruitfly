package net.fruitflymc.server.item.recipe;

import net.fruitflymc.server.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Smithing table armor trim recipe.
 */
public record SmithingTrimRecipe(
        @NotNull String id,
        @NotNull ItemStack template,
        @NotNull ItemStack base,
        @NotNull ItemStack addition
) implements Recipe {

    @Override
    public @NotNull String block() {
        return "smithing_table";
    }

    @Override
    public @NotNull List<ItemStack> outputs() {
        return List.of();
    }
}
