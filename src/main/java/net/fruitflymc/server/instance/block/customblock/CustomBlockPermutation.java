package net.fruitflymc.server.instance.block.customblock;

import org.jetbrains.annotations.NotNull;

/**
 * Molang-conditioned permutation for a custom Bedrock block.
 */
public record CustomBlockPermutation(
        @NotNull String condition,
        @NotNull CustomBlockProperties properties
) {
}
