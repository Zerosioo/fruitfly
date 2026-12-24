package net.fruitflymc.server.item.enchantment;

/**
 * Enchantment rarity tiers.
 */
public enum EnchantmentRarity {
    COMMON(10),
    UNCOMMON(5),
    RARE(2),
    VERY_RARE(1);

    private final int weight;

    EnchantmentRarity(int weight) {
        this.weight = weight;
    }

    public int weight() {
        return weight;
    }
}
