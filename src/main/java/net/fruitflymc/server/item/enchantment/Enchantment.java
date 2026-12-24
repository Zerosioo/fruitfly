package net.fruitflymc.server.item.enchantment;

import org.jetbrains.annotations.NotNull;

import java.util.Objects;

/**
 * Enchantment instance holding an {@link EnchantmentType} and level.
 */
public record Enchantment(@NotNull EnchantmentType type, int level) {

    public Enchantment {
        Objects.requireNonNull(type, "type");
        if (level < 1) {
            throw new IllegalArgumentException("Enchantment level must be >= 1, got " + level);
        }
    }

    public static @NotNull Enchantment of(@NotNull EnchantmentType type, int level) {
        return new Enchantment(type, level);
    }
}
