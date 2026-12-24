package net.fruitflymc.server.item;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Tier of a tool (wood, gold, stone, copper, iron, diamond, netherite) with exact Bedrock values,
 *.
 */
public enum ToolTier {
    WOOD(1, 59, 2.0, 1.0, 15, "wooden"),
    GOLD(1, 32, 12.0, 1.0, 22, "golden"),
    STONE(2, 131, 4.0, 2.0, 5, "stone"),
    COPPER(2, 190, 5.0, 2.0, 13, "copper"),
    IRON(3, 250, 6.0, 3.0, 14, "iron"),
    DIAMOND(4, 1561, 8.0, 4.0, 10, "diamond"),
    NETHERITE(4, 2031, 9.0, 5.0, 15, "netherite");

    private final int harvestLevel;
    private final int durability;
    private final double baseMiningEfficiency;
    private final double baseAttackDamage;
    private final int enchantmentValue;
    private final String bedrockName;

    ToolTier(
            int harvestLevel,
            int durability,
            double baseMiningEfficiency,
            double baseAttackDamage,
            int enchantmentValue,
            @NotNull String bedrockName
    ) {
        this.harvestLevel = harvestLevel;
        this.durability = durability;
        this.baseMiningEfficiency = baseMiningEfficiency;
        this.baseAttackDamage = baseAttackDamage;
        this.enchantmentValue = enchantmentValue;
        this.bedrockName = bedrockName;
    }

    public int harvestLevel() { return harvestLevel; }
    public int durability() { return durability; }
    public double baseMiningEfficiency() { return baseMiningEfficiency; }
    public double baseAttackDamage() { return baseAttackDamage; }
    public int enchantmentValue() { return enchantmentValue; }
    public @NotNull String bedrockName() { return bedrockName; }

    public boolean canRepairWith(@NotNull Material repairMaterial) {
        String n = repairMaterial.name();
        return switch (this) {
            case WOOD -> n.endsWith("_planks");
            case STONE -> n.equals("minecraft:cobblestone") || n.equals("minecraft:cobbled_deepslate") || n.equals("minecraft:blackstone");
            case GOLD -> n.equals("minecraft:gold_ingot");
            case COPPER -> n.equals("minecraft:copper_ingot");
            case IRON -> n.equals("minecraft:iron_ingot");
            case DIAMOND -> n.equals("minecraft:diamond");
            case NETHERITE -> n.equals("minecraft:netherite_ingot");
        };
    }

    public static @Nullable ToolTier fromMaterialName(@NotNull String name) {
        if (name.contains("wooden_")) return WOOD;
        if (name.contains("golden_")) return GOLD;
        if (name.contains("stone_")) return STONE;
        if (name.contains("copper_")) return COPPER;
        if (name.contains("iron_")) return IRON;
        if (name.contains("diamond_")) return DIAMOND;
        if (name.contains("netherite_")) return NETHERITE;
        return null;
    }
}
