package net.fruitflymc.server.item.recipe;

import net.fruitflymc.server.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.UUID;

/**
 * Shaped crafting recipe (1x1..3x3).
 */
public record ShapedRecipe(
        @NotNull String id,
        @NotNull UUID uuid,
        int width,
        int height,
        @NotNull List<ItemStack> inputs,
        @NotNull ItemStack output,
        @NotNull String block,
        int priority
) implements Recipe {

    public ShapedRecipe {
        if (width < 1 || width > 3 || height < 1 || height > 3) {
            throw new IllegalArgumentException("Shape must be 1..3 x 1..3, got " + width + "x" + height);
        }
        if (inputs.size() != width * height) {
            throw new IllegalArgumentException("Inputs size " + inputs.size() + " does not match " + width + "x" + height);
        }
        inputs = List.copyOf(inputs);
    }

    public static @NotNull ShapedRecipe of(
            @NotNull String id,
            int width,
            int height,
            @NotNull List<ItemStack> inputs,
            @NotNull ItemStack output
    ) {
        return new ShapedRecipe(id, UUID.nameUUIDFromBytes(id.getBytes()), width, height, inputs, output, "crafting_table", 0);
    }

    @Override
    public @NotNull List<ItemStack> outputs() {
        return List.of(output);
    }
}
