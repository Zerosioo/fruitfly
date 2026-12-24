package net.fruitflymc.server.item;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

/**
 * Resolves gameplay item behaviours (durability, enchantability, attack damage, armour defence/toughness,
 * smelting results, nutrition, repairability, bucket/consumable status).
 */
public final class ItemBehaviour {

    private static final Map<String, SmeltingInfo> SMELTING = Map.ofEntries(
            Map.entry("minecraft:raw_iron", new SmeltingInfo(Material.IRON_INGOT, 0.7)),
            Map.entry("minecraft:raw_gold", new SmeltingInfo(Material.GOLD_INGOT, 1.0)),
            Map.entry("minecraft:raw_copper", new SmeltingInfo(Material.fromNamespaceIdOrRegister("minecraft:copper_ingot"), 0.7)),
            Map.entry("minecraft:iron_ore", new SmeltingInfo(Material.IRON_INGOT, 0.7)),
            Map.entry("minecraft:deepslate_iron_ore", new SmeltingInfo(Material.IRON_INGOT, 0.7)),
            Map.entry("minecraft:gold_ore", new SmeltingInfo(Material.GOLD_INGOT, 1.0)),
            Map.entry("minecraft:deepslate_gold_ore", new SmeltingInfo(Material.GOLD_INGOT, 1.0)),
            Map.entry("minecraft:copper_ore", new SmeltingInfo(Material.fromNamespaceIdOrRegister("minecraft:copper_ingot"), 0.7)),
            Map.entry("minecraft:deepslate_copper_ore", new SmeltingInfo(Material.fromNamespaceIdOrRegister("minecraft:copper_ingot"), 0.7)),
            Map.entry("minecraft:ancient_debris", new SmeltingInfo(Material.fromNamespaceIdOrRegister("minecraft:netherite_scrap"), 2.0)),
            Map.entry("minecraft:cobblestone", new SmeltingInfo(Material.STONE, 0.1)),
            Map.entry("minecraft:cobbled_deepslate", new SmeltingInfo(Material.fromNamespaceIdOrRegister("minecraft:deepslate"), 0.1)),
            Map.entry("minecraft:sand", new SmeltingInfo(Material.GLASS, 0.1)),
            Map.entry("minecraft:red_sand", new SmeltingInfo(Material.GLASS, 0.1)),
            Map.entry("minecraft:clay_ball", new SmeltingInfo(Material.fromNamespaceIdOrRegister("minecraft:brick"), 0.3)),
            Map.entry("minecraft:netherrack", new SmeltingInfo(Material.fromNamespaceIdOrRegister("minecraft:netherbrick"), 0.1)),
            Map.entry("minecraft:beef", new SmeltingInfo(Material.COOKED_BEEF, 0.35)),
            Map.entry("minecraft:porkchop", new SmeltingInfo(Material.fromNamespaceIdOrRegister("minecraft:cooked_porkchop"), 0.35)),
            Map.entry("minecraft:chicken", new SmeltingInfo(Material.fromNamespaceIdOrRegister("minecraft:cooked_chicken"), 0.35)),
            Map.entry("minecraft:mutton", new SmeltingInfo(Material.fromNamespaceIdOrRegister("minecraft:cooked_mutton"), 0.35)),
            Map.entry("minecraft:rabbit", new SmeltingInfo(Material.fromNamespaceIdOrRegister("minecraft:cooked_rabbit"), 0.35)),
            Map.entry("minecraft:cod", new SmeltingInfo(Material.fromNamespaceIdOrRegister("minecraft:cooked_cod"), 0.35)),
            Map.entry("minecraft:salmon", new SmeltingInfo(Material.fromNamespaceIdOrRegister("minecraft:cooked_salmon"), 0.35)),
            Map.entry("minecraft:potato", new SmeltingInfo(Material.fromNamespaceIdOrRegister("minecraft:baked_potato"), 0.35)),
            Map.entry("minecraft:kelp", new SmeltingInfo(Material.fromNamespaceIdOrRegister("minecraft:dried_kelp"), 0.1)),
            Map.entry("minecraft:wet_sponge", new SmeltingInfo(Material.fromNamespaceIdOrRegister("minecraft:sponge"), 0.15)),
            Map.entry("minecraft:cactus", new SmeltingInfo(Material.fromNamespaceIdOrRegister("minecraft:green_dye"), 1.0))
    );

    private ItemBehaviour() {
    }

    public static int maxDurability(@NotNull Material material) {
        Tool tool = Tool.fromMaterial(material);
        if (tool.maxDurability() > 0) {
            return tool.maxDurability();
        }
        ArmourSlot slot = armourSlot(material);
        ArmourTier tier = ArmourTier.fromMaterialName(material.name());
        if (slot != null && tier != null) {
            return tier.maxDurability(slot);
        }
        return switch (material.name()) {
            case "minecraft:flint_and_steel" -> 64;
            case "minecraft:fishing_rod" -> 384;
            case "minecraft:bow" -> 384;
            case "minecraft:crossbow" -> 464;
            case "minecraft:trident" -> 250;
            case "minecraft:shield" -> 336;
            case "minecraft:elytra" -> 432;
            case "minecraft:mace" -> 500;
            case "minecraft:brush" -> 64;
            default -> 0;
        };
    }

    public static int enchantmentValue(@NotNull Material material) {
        Tool tool = Tool.fromMaterial(material);
        if (tool.enchantmentValue() > 0) return tool.enchantmentValue();
        ArmourTier armourTier = ArmourTier.fromMaterialName(material.name());
        if (armourTier != null) return armourTier.enchantmentValue();
        return switch (material.name()) {
            case "minecraft:book", "minecraft:bow", "minecraft:crossbow", "minecraft:fishing_rod",
                 "minecraft:trident", "minecraft:mace" -> 1;
            default -> 0;
        };
    }

    public static double attackDamage(@NotNull Material material) {
        if ("minecraft:trident".equals(material.name())) return 8.0;
        if ("minecraft:mace".equals(material.name())) return 5.0;
        return Tool.fromMaterial(material).attackDamage();
    }

    public static @Nullable ArmourSlot armourSlot(@NotNull Material material) {
        String n = material.name();
        if (n.endsWith("_helmet")) return ArmourSlot.HELMET;
        if (n.endsWith("_chestplate")) return ArmourSlot.CHESTPLATE;
        if (n.endsWith("_leggings")) return ArmourSlot.LEGGINGS;
        if (n.endsWith("_boots")) return ArmourSlot.BOOTS;
        return null;
    }

    public static double defencePoints(@NotNull Material material) {
        ArmourSlot slot = armourSlot(material);
        ArmourTier tier = ArmourTier.fromMaterialName(material.name());
        if (slot != null && tier != null) {
            return tier.defencePoints(slot);
        }
        return 0.0;
    }

    public static double toughness(@NotNull Material material) {
        ArmourTier tier = ArmourTier.fromMaterialName(material.name());
        return tier != null ? tier.toughness() : 0.0;
    }

    public static double knockbackResistance(@NotNull Material material) {
        ArmourTier tier = ArmourTier.fromMaterialName(material.name());
        return tier != null ? tier.knockbackResistance() : 0.0;
    }

    public static @Nullable FoodInfo foodInfo(@NotNull Material material) {
        return FoodInfo.forMaterial(material);
    }

    public static @Nullable SmeltingInfo smeltingInfo(@NotNull Material material) {
        return SMELTING.get(material.name());
    }

    public static boolean isConsumable(@NotNull Material material) {
        String n = material.name();
        return FoodInfo.forMaterial(material) != null
                || "minecraft:potion".equals(n)
                || "minecraft:milk_bucket".equals(n);
    }

    public static boolean isBucket(@NotNull Material material) {
        String n = material.name();
        return "minecraft:bucket".equals(n) || n.endsWith("_bucket");
    }

    public static boolean canRepair(@NotNull Material item, @NotNull Material repairMaterial) {
        if ("minecraft:elytra".equals(item.name())) {
            return "minecraft:phantom_membrane".equals(repairMaterial.name());
        }
        if ("minecraft:mace".equals(item.name())) {
            return "minecraft:breeze_rod".equals(repairMaterial.name());
        }
        ToolTier toolTier = ToolTier.fromMaterialName(item.name());
        if (toolTier != null) return toolTier.canRepairWith(repairMaterial);
        ArmourTier armourTier = ArmourTier.fromMaterialName(item.name());
        return armourTier != null && armourTier.canRepairWith(repairMaterial);
    }
}
