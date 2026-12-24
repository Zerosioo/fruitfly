package net.fruitflymc.server.item;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Armour material tiers.
 */
public enum ArmourTier {
    LEATHER(55, 0, 0, 15, "leather", new int[]{1, 3, 2, 1}),
    COPPER(121, 0, 0, 8, "copper", new int[]{2, 4, 3, 1}),
    GOLD(77, 0, 0, 25, "golden", new int[]{2, 5, 3, 1}),
    CHAIN(165, 0, 0, 12, "chainmail", new int[]{2, 5, 4, 1}),
    IRON(165, 0, 0, 9, "iron", new int[]{2, 6, 5, 2}),
    DIAMOND(363, 2, 0, 10, "diamond", new int[]{3, 8, 6, 3}),
    NETHERITE(407, 3, 0.1, 15, "netherite", new int[]{3, 8, 6, 3}),
    TURTLE(275, 0, 0, 9, "turtle", new int[]{2, 0, 0, 0});

    private final double baseDurability;
    private final double toughness;
    private final double knockbackResistance;
    private final int enchantmentValue;
    private final String bedrockName;
    private final int[] defencePoints;

    ArmourTier(
            double baseDurability,
            double toughness,
            double knockbackResistance,
            int enchantmentValue,
            @NotNull String bedrockName,
            int[] defencePoints
    ) {
        this.baseDurability = baseDurability;
        this.toughness = toughness;
        this.knockbackResistance = knockbackResistance;
        this.enchantmentValue = enchantmentValue;
        this.bedrockName = bedrockName;
        this.defencePoints = defencePoints;
    }

    public double baseDurability() { return baseDurability; }
    public double toughness() { return toughness; }
    public double knockbackResistance() { return knockbackResistance; }
    public int enchantmentValue() { return enchantmentValue; }
    public @NotNull String bedrockName() { return bedrockName; }

    public int defencePoints(@NotNull ArmourSlot slot) {
        return defencePoints[slot.slotIndex()];
    }

    public int maxDurability(@NotNull ArmourSlot slot) {
        int baseUnit = (int) Math.round(baseDurability / 11.0);
        return baseUnit * slot.durabilityMultiplier();
    }

    public boolean canRepairWith(@NotNull Material material) {
        String n = material.name();
        return switch (this) {
            case LEATHER -> n.equals("minecraft:leather");
            case COPPER -> n.equals("minecraft:copper_ingot");
            case GOLD -> n.equals("minecraft:gold_ingot");
            case CHAIN, IRON -> n.equals("minecraft:iron_ingot");
            case DIAMOND -> n.equals("minecraft:diamond");
            case NETHERITE -> n.equals("minecraft:netherite_ingot");
            case TURTLE -> n.equals("minecraft:turtle_scute") || n.equals("minecraft:scute");
        };
    }

    public static @Nullable ArmourTier fromMaterialName(@NotNull String name) {
        if (name.contains("leather_")) return LEATHER;
        if (name.contains("copper_")) return COPPER;
        if (name.contains("golden_")) return GOLD;
        if (name.contains("chainmail_")) return CHAIN;
        if (name.contains("iron_")) return IRON;
        if (name.contains("diamond_")) return DIAMOND;
        if (name.contains("netherite_")) return NETHERITE;
        if (name.equals("minecraft:turtle_helmet")) return TURTLE;
        return null;
    }
}
