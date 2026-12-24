package net.fruitflymc.server.item.recipe;

import net.fruitflymc.server.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.UUID;

/**
 * Multi-recipe client hardcoded rule (map cloning, fireworks, book cloning, etc.),
 *.
 */
public record MultiRecipe(@NotNull UUID uuid) implements Recipe {

    @Override
    public @NotNull String block() {
        return "crafting_table";
    }

    @Override
    public @NotNull List<ItemStack> outputs() {
        return List.of();
    }
}
