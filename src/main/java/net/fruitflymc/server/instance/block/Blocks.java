package net.fruitflymc.server.instance.block;

import org.jetbrains.annotations.NotNull;

import java.util.Map;

/**
 * Typed vanilla block factory methods.
 * All returned blocks carry canonical vanilla Bedrock states from {@link VanillaBlockRegistry}.
 */
public final class Blocks {

    private Blocks() {
    }

    public static @NotNull Block wool(@NotNull Colour colour) {
        return Block.fromNamespaceIdOrRegister("minecraft:" + colour.bedrockName() + "_wool");
    }

    public static @NotNull Block concrete(@NotNull Colour colour) {
        return Block.fromNamespaceIdOrRegister("minecraft:" + colour.bedrockName() + "_concrete");
    }

    public static @NotNull Block concretePowder(@NotNull Colour colour) {
        return Block.fromNamespaceIdOrRegister("minecraft:" + colour.bedrockName() + "_concrete_powder");
    }

    public static @NotNull Block terracotta(@NotNull Colour colour) {
        return Block.fromNamespaceIdOrRegister("minecraft:" + colour.bedrockName() + "_terracotta");
    }

    public static @NotNull Block glazedTerracotta(@NotNull Colour colour, @NotNull BlockFace facing) {
        String prefix = colour == Colour.LIGHT_GRAY ? "silver" : colour.bedrockName();
        return Block.fromNamespaceIdOrRegister("minecraft:" + prefix + "_glazed_terracotta").withProperty("facing_direction", String.valueOf(facing.ordinal()));
    }

    public static @NotNull Block stainedGlass(@NotNull Colour colour) {
        return Block.fromNamespaceIdOrRegister("minecraft:" + colour.bedrockName() + "_stained_glass");
    }

    public static @NotNull Block stainedGlassPane(@NotNull Colour colour) {
        return Block.fromNamespaceIdOrRegister("minecraft:" + colour.bedrockName() + "_stained_glass_pane");
    }

    public static @NotNull Block carpet(@NotNull Colour colour) {
        return Block.fromNamespaceIdOrRegister("minecraft:" + colour.bedrockName() + "_carpet");
    }

    public static @NotNull Block shulkerBox(@NotNull Colour colour) {
        return Block.fromNamespaceIdOrRegister("minecraft:" + colour.bedrockName() + "_shulker_box");
    }

    public static @NotNull Block candle(@NotNull Colour colour, int count, boolean lit) {
        int clamped = Math.max(0, Math.min(3, count - 1));
        return Block.fromNamespaceIdOrRegister("minecraft:" + colour.bedrockName() + "_candle").withProperties(Map.of("candles", String.valueOf(clamped), "lit", String.valueOf(lit)));
    }

    public static @NotNull Block planks(@NotNull WoodType wood) {
        return Block.fromNamespaceIdOrRegister("minecraft:" + wood.bedrockName() + "_planks");
    }

    public static @NotNull Block log(@NotNull WoodType wood, boolean stripped, @NotNull BlockFace.Axis axis) {
        String id = switch (wood) {
            case CRIMSON, WARPED -> (stripped ? "minecraft:stripped_" : "minecraft:") + wood.bedrockName() + "_stem";
            case BAMBOO -> (stripped ? "minecraft:stripped_" : "minecraft:") + "bamboo_block";
            default -> (stripped ? "minecraft:stripped_" : "minecraft:") + wood.bedrockName() + "_log";
        };
        return Block.fromNamespaceIdOrRegister(id).withProperty("pillar_axis", axis.name().toLowerCase());
    }

    public static @NotNull Block wood(@NotNull WoodType wood, boolean stripped, @NotNull BlockFace.Axis axis) {
        String id = switch (wood) {
            case CRIMSON, WARPED -> (stripped ? "minecraft:stripped_" : "minecraft:") + wood.bedrockName() + "_hyphae";
            default -> (stripped ? "minecraft:stripped_" : "minecraft:") + wood.bedrockName() + "_wood";
        };
        return Block.fromNamespaceIdOrRegister(id).withProperty("pillar_axis", axis.name().toLowerCase());
    }

    public static @NotNull Block leaves(@NotNull LeavesType leaves, boolean persistent) {
        return Block.fromNamespaceIdOrRegister("minecraft:" + leaves.bedrockName()).withProperty("persistent_bit", String.valueOf(persistent));
    }

    public static @NotNull Block woodenSlab(@NotNull WoodType wood, @NotNull SlabType type) {
        String id = type == SlabType.DOUBLE
                ? "minecraft:" + wood.bedrockName() + "_double_slab"
                : "minecraft:" + wood.bedrockName() + "_slab";
        Block b = Block.fromNamespaceIdOrRegister(id);
        return type == SlabType.TOP ? b.withProperty("minecraft:vertical_half", "top") : b;
    }

    public static @NotNull Block woodenStairs(@NotNull WoodType wood, @NotNull BlockFace facing, boolean upsideDown) {
        return Block.fromNamespaceIdOrRegister("minecraft:" + wood.bedrockName() + "_stairs").withProperty("upside_down_bit", String.valueOf(upsideDown));
    }

    public static @NotNull Block woodenFence(@NotNull WoodType wood) {
        return Block.fromNamespaceIdOrRegister("minecraft:" + wood.bedrockName() + "_fence");
    }

    public static @NotNull Block woodenFenceGate(@NotNull WoodType wood, @NotNull BlockFace facing, boolean open) {
        String prefix = wood == WoodType.OAK ? "minecraft:fence_gate" : "minecraft:" + wood.bedrockName() + "_fence_gate";
        return Block.fromNamespaceIdOrRegister(prefix).withProperty("open_bit", String.valueOf(open));
    }

    public static @NotNull Block woodenDoor(@NotNull WoodType wood, boolean open, boolean upperHalf) {
        String id = wood == WoodType.OAK ? "minecraft:wooden_door" : "minecraft:" + wood.bedrockName() + "_door";
        return Block.fromNamespaceIdOrRegister(id).withProperties(Map.of(
                "open_bit", String.valueOf(open),
                "upper_block_bit", String.valueOf(upperHalf)
        ));
    }

    public static @NotNull Block woodenTrapdoor(@NotNull WoodType wood, boolean open, boolean upsideDown) {
        String id = wood == WoodType.OAK ? "minecraft:trapdoor" : "minecraft:" + wood.bedrockName() + "_trapdoor";
        return Block.fromNamespaceIdOrRegister(id).withProperties(Map.of(
                "open_bit", String.valueOf(open),
                "upside_down_bit", String.valueOf(upsideDown)
        ));
    }

    public static @NotNull Block woodenButton(@NotNull WoodType wood, boolean pressed) {
        String id = wood == WoodType.OAK ? "minecraft:wooden_button" : "minecraft:" + wood.bedrockName() + "_button";
        return Block.fromNamespaceIdOrRegister(id).withProperty("button_pressed_bit", String.valueOf(pressed));
    }

    public static @NotNull Block woodenPressurePlate(@NotNull WoodType wood, int signal) {
        String id = wood == WoodType.OAK ? "minecraft:wooden_pressure_plate" : "minecraft:" + wood.bedrockName() + "_pressure_plate";
        return Block.fromNamespaceIdOrRegister(id).withProperty("redstone_signal", String.valueOf(Math.max(0, Math.min(15, signal))));
    }

    public static @NotNull Block sign(@NotNull WoodType wood, @NotNull Attachment attachment) {
        String w = wood == WoodType.OAK ? "" : wood.bedrockName() + "_";
        String id = attachment.isStanding()
                ? (wood == WoodType.OAK ? "minecraft:standing_sign" : "minecraft:" + w + "standing_sign")
                : (wood == WoodType.OAK ? "minecraft:wall_sign" : "minecraft:" + w + "wall_sign");
        Block b = Block.fromNamespaceIdOrRegister(id);
        return switch (attachment) {
            case Attachment.Standing s -> b.withProperty("ground_sign_direction", String.valueOf(s.orientation()));
            case Attachment.Wall wall -> b.withProperty("facing_direction", String.valueOf(wall.facing().ordinal()));
        };
    }

    public static @NotNull Block copper(@NotNull CopperType type, @NotNull OxidationType oxidation, boolean waxed) {
        StringBuilder sb = new StringBuilder("minecraft:");
        if (waxed) sb.append("waxed_");
        if (!oxidation.bedrockPrefix().isEmpty()) sb.append(oxidation.bedrockPrefix()).append('_');
        sb.append(switch (type) {
            case NORMAL -> oxidation == OxidationType.UNAFFECTED && !waxed ? "copper_block" : "copper";
            case CUT -> "cut_copper";
            case CHISELED -> "chiseled_copper";
        });
        return Block.fromNamespaceIdOrRegister(sb.toString());
    }

    public static @NotNull Block copperBulb(@NotNull OxidationType oxidation, boolean waxed, boolean lit, boolean powered) {
        StringBuilder sb = new StringBuilder("minecraft:");
        if (waxed) sb.append("waxed_");
        if (!oxidation.bedrockPrefix().isEmpty()) sb.append(oxidation.bedrockPrefix()).append('_');
        sb.append("copper_bulb");
        return Block.fromNamespaceIdOrRegister(sb.toString()).withProperties(Map.of(
                "lit", String.valueOf(lit),
                "powered_bit", String.valueOf(powered)
        ));
    }

    public static @NotNull Block coalOre(@NotNull OreType type) {
        return Block.fromNamespaceIdOrRegister("minecraft:" + type.prefix() + "coal_ore");
    }

    public static @NotNull Block ironOre(@NotNull OreType type) {
        return Block.fromNamespaceIdOrRegister("minecraft:" + type.prefix() + "iron_ore");
    }

    public static @NotNull Block copperOre(@NotNull OreType type) {
        return Block.fromNamespaceIdOrRegister("minecraft:" + type.prefix() + "copper_ore");
    }

    public static @NotNull Block goldOre(@NotNull OreType type) {
        return Block.fromNamespaceIdOrRegister("minecraft:" + type.prefix() + "gold_ore");
    }

    public static @NotNull Block diamondOre(@NotNull OreType type) {
        return Block.fromNamespaceIdOrRegister("minecraft:" + type.prefix() + "diamond_ore");
    }

    public static @NotNull Block emeraldOre(@NotNull OreType type) {
        return Block.fromNamespaceIdOrRegister("minecraft:" + type.prefix() + "emerald_ore");
    }

    public static @NotNull Block lapisOre(@NotNull OreType type) {
        return Block.fromNamespaceIdOrRegister("minecraft:" + type.prefix() + "lapis_ore");
    }

    public static @NotNull Block redstoneOre(@NotNull OreType type, boolean lit) {
        String name = lit ? "lit_" + type.prefix() + "redstone_ore" : type.prefix() + "redstone_ore";
        return Block.fromNamespaceIdOrRegister("minecraft:" + name);
    }

    public static @NotNull Block stoneBricks(@NotNull StoneBricksType type) {
        return Block.fromNamespaceIdOrRegister("minecraft:" + type.bedrockName());
    }

    public static @NotNull Block sandstone(@NotNull SandstoneType type, boolean red) {
        String base = red ? "red_sandstone" : "sandstone";
        if (type == SandstoneType.NORMAL) return Block.fromNamespaceIdOrRegister("minecraft:" + base);
        return Block.fromNamespaceIdOrRegister("minecraft:" + type.bedrockName() + "_" + base);
    }

    public static @NotNull Block deepslate(@NotNull DeepslateType type) {
        return Block.fromNamespaceIdOrRegister("minecraft:" + type.bedrockName());
    }

    public static @NotNull Block blackstone(@NotNull BlackstoneType type) {
        return Block.fromNamespaceIdOrRegister("minecraft:" + type.bedrockName());
    }

    public static @NotNull Block prismarine(@NotNull PrismarineType type) {
        return Block.fromNamespaceIdOrRegister("minecraft:" + type.bedrockName());
    }

    public static @NotNull Block netherBricks(@NotNull NetherBricksType type) {
        return Block.fromNamespaceIdOrRegister("minecraft:" + type.bedrockName());
    }

    public static @NotNull Block froglight(@NotNull FroglightType type, @NotNull BlockFace.Axis axis) {
        return Block.fromNamespaceIdOrRegister("minecraft:" + type.bedrockName() + "_froglight").withProperty("pillar_axis", axis.name().toLowerCase());
    }

    public static @NotNull Block coral(@NotNull CoralType type, boolean dead, boolean fan) {
        StringBuilder sb = new StringBuilder("minecraft:");
        if (dead) sb.append("dead_");
        sb.append(type.bedrockName()).append("_coral");
        if (fan) sb.append("_fan");
        return Block.fromNamespaceIdOrRegister(sb.toString());
    }

    public static @NotNull Block skull(@NotNull SkullType type) {
        return Block.fromNamespaceIdOrRegister("minecraft:" + type.bedrockName());
    }

    public static @NotNull Block anvil(@NotNull AnvilType type) {
        return Block.fromNamespaceIdOrRegister("minecraft:" + type.bedrockName());
    }

    public static @NotNull Block flower(@NotNull FlowerType type) {
        return Block.fromNamespaceIdOrRegister("minecraft:" + type.bedrockName());
    }

    public static @NotNull Block doubleFlower(@NotNull DoubleFlowerType type) {
        return Block.fromNamespaceIdOrRegister("minecraft:" + type.bedrockName());
    }

    public static @NotNull Block sapling(@NotNull SaplingType type) {
        return Block.fromNamespaceIdOrRegister("minecraft:" + type.bedrockName());
    }

    public static @NotNull Block fire(@NotNull FireType type) {
        return Block.fromNamespaceIdOrRegister("minecraft:" + type.bedrockName());
    }

    public static @NotNull Block wall(@NotNull WallType type) {
        if (type == WallType.COBBLESTONE) {
            return Block.fromNamespaceIdOrRegister("minecraft:cobblestone_wall");
        }
        return Block.fromNamespaceIdOrRegister("minecraft:" + type.bedrockName() + "_wall");
    }

    public static @NotNull Block redstoneWire(int power) {
        return Block.REDSTONE_WIRE.withProperty("redstone_signal", String.valueOf(Math.max(0, Math.min(15, power))));
    }

    public static @NotNull Block redstoneTorch(boolean lit, @NotNull BlockFace facing) {
        Block base = lit ? Block.REDSTONE_TORCH : Block.UNLIT_REDSTONE_TORCH;
        String torchDir = switch (facing) {
            case NORTH -> "north";
            case SOUTH -> "south";
            case WEST -> "west";
            case EAST -> "east";
            default -> "top";
        };
        return base.withProperty("torch_facing_direction", torchDir);
    }

    public static @NotNull Block redstoneLamp(boolean lit) {
        return lit ? Block.LIT_REDSTONE_LAMP : Block.REDSTONE_LAMP;
    }
}
