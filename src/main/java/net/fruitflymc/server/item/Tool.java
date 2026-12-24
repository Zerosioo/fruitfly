package net.fruitflymc.server.item;

import net.fruitflymc.server.instance.block.Block;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Tool descriptor for mining speed, harvest level, and attack damage,
 *.
 */
public interface Tool {

    Tool NONE = new Tool() {
        @Override
        public @NotNull ToolType toolType() {
            return ToolType.NONE;
        }

        @Override
        public int harvestLevel() {
            return 0;
        }

        @Override
        public double baseMiningEfficiency(@NotNull Block block) {
            return 1.0;
        }
    };

    @NotNull ToolType toolType();

    int harvestLevel();

    double baseMiningEfficiency(@NotNull Block block);

    default double attackDamage() {
        return 1.0;
    }

    default int maxDurability() {
        return 0;
    }

    default int enchantmentValue() {
        return 0;
    }

    static @NotNull Tool tiered(@NotNull ToolType type, @NotNull ToolTier tier) {
        return new TieredTool(type, tier);
    }

    static @NotNull Tool shears() {
        return SHEARS_TOOL;
    }

    static @NotNull Tool fromStack(@NotNull ItemStack stack) {
        return fromMaterial(stack.material());
    }

    static @NotNull Tool fromMaterial(@NotNull Material material) {
        String name = material.name();
        if ("minecraft:shears".equals(name)) {
            return SHEARS_TOOL;
        }
        ToolTier tier = ToolTier.fromMaterialName(name);
        if (tier == null) {
            return NONE;
        }
        if (name.endsWith("_pickaxe")) return tiered(ToolType.PICKAXE, tier);
        if (name.endsWith("_axe")) return tiered(ToolType.AXE, tier);
        if (name.endsWith("_shovel")) return tiered(ToolType.SHOVEL, tier);
        if (name.endsWith("_hoe")) return tiered(ToolType.HOE, tier);
        if (name.endsWith("_sword")) return tiered(ToolType.SWORD, tier);
        return NONE;
    }

    Tool SHEARS_TOOL = new Tool() {
        @Override
        public @NotNull ToolType toolType() {
            return ToolType.SHEARS;
        }

        @Override
        public int harvestLevel() {
            return 1;
        }

        @Override
        public double baseMiningEfficiency(@NotNull Block block) {
            String n = block.name();
            if (n.equals("minecraft:web") || n.equals("minecraft:cobweb") || n.endsWith("_leaves")) {
                return 15.0;
            }
            if (n.endsWith("_wool") || n.equals("minecraft:vine") || n.equals("minecraft:glow_lichen")) {
                return 5.0;
            }
            return 2.0;
        }

        @Override
        public int maxDurability() {
            return 238;
        }
    };

    record TieredTool(@NotNull ToolType type, @NotNull ToolTier tier) implements Tool {
        @Override
        public @NotNull ToolType toolType() {
            return type;
        }

        @Override
        public int harvestLevel() {
            return tier.harvestLevel();
        }

        @Override
        public double baseMiningEfficiency(@NotNull Block block) {
            if (type == ToolType.SWORD) {
                String n = block.name();
                if (n.equals("minecraft:web") || n.equals("minecraft:cobweb")) return 15.0;
                if (n.equals("minecraft:bamboo")) return 30.0;
                return 1.5;
            }
            return tier.baseMiningEfficiency();
        }

        @Override
        public double attackDamage() {
            return switch (type) {
                case SWORD -> tier.baseAttackDamage() + 3.0;
                case AXE -> tier == ToolTier.WOOD || tier == ToolTier.GOLD ? 6.0 : tier.baseAttackDamage() + 4.0;
                case PICKAXE -> tier.baseAttackDamage() + 1.0;
                case SHOVEL -> tier.baseAttackDamage() + 0.5;
                case HOE -> 1.0;
                default -> 1.0;
            };
        }

        @Override
        public int maxDurability() {
            return tier.durability();
        }

        @Override
        public int enchantmentValue() {
            return tier.enchantmentValue();
        }

        public @Nullable ToolTier toolTier() {
            return tier;
        }
    }
}
