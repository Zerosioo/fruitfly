package net.fruitflymc.server.item.recipe;

import net.fruitflymc.server.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.UUID;

/**
 * Shapeless crafting recipe.
 */
public record ShapelessRecipe(
        @NotNull String id,
        @NotNull UUID uuid,
        @NotNull List<ItemStack> inputs,
        @NotNull ItemStack output,
        @NotNull String block,
        int priority
) implements Recipe {

    public ShapelessRecipe {
        inputs = List.copyOf(inputs);
    }

    public static @NotNull ShapelessRecipe of(
            @NotNull String id,
            @NotNull List<ItemStack> inputs,
            @NotNull ItemStack output
    ) {
        return new ShapelessRecipe(id, UUID.nameUUIDFromBytes(id.getBytes()), inputs, output, "crafting_table", 0);
    }

    @Override
    public @NotNull List<ItemStack> outputs() {
        return List.of(output);
    }
}
