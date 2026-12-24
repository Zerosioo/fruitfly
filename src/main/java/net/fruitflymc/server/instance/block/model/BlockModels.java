package net.fruitflymc.server.instance.block.model;

import net.fruitflymc.server.collision.BoundingBox;
import net.fruitflymc.server.coordinate.Point;
import net.fruitflymc.server.instance.block.Block;
import net.fruitflymc.server.instance.block.BlockFace;
import net.fruitflymc.server.instance.block.StairsCorner;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * All 41 block geometry/collision models,
 * plus {@link #forBlock(Block)} resolution for vanilla Bedrock blocks.
 */
public final class BlockModels {

    private static final BoundingBox FULL = BoundingBox.FULL_BLOCK;

    public static final BlockModel SOLID = new Solid();
    public static final BlockModel EMPTY = new Empty();
    public static final BlockModel CHEST = new Chest();
    public static final BlockModel BED = new Bed();
    public static final BlockModel CARPET = new Carpet();
    public static final BlockModel LEAVES = new Leaves();
    public static final BlockModel BREWING_STAND = new BrewingStand();
    public static final BlockModel CAMPFIRE = new Campfire();
    public static final BlockModel COMPOSTER = new Composter();
    public static final BlockModel DECORATED_POT = new DecoratedPot();
    public static final BlockModel ENCHANTING_TABLE = new EnchantingTable();
    public static final BlockModel LECTERN = new Lectern();
    public static final BlockModel LILY_PAD = new LilyPad();
    public static final BlockModel TILLED_GRASS = new TilledGrass();
    public static final BlockModel STONECUTTER = new Stonecutter();
    public static final BlockModel CACTUS = new Cactus();

    private BlockModels() {
    }

    public static @NotNull BlockModel forBlock(@NotNull Block block) {
        String name = block.name();
        if (block.isAir() || block.isLiquid()) return EMPTY;
        if (name.endsWith("_slab") || name.equals("minecraft:stone_slab")) {
            boolean doubleSlab = name.contains("double_");
            boolean top = "top".equals(block.getProperty("minecraft:vertical_half"));
            return new Slab(doubleSlab, top);
        }
        if (name.endsWith("_stairs")) {
            boolean upsideDown = "true".equals(block.getProperty("upside_down_bit"));
            BlockFace facing = parseCardinalOrWeirdo(block);
            return new Stair(facing, upsideDown, StairsCorner.NONE);
        }
        if (name.endsWith("_door")) {
            BlockFace facing = parseCardinalOrDirection(block);
            boolean open = "true".equals(block.getProperty("open_bit"));
            boolean right = "true".equals(block.getProperty("door_hinge_bit"));
            return new Door(facing, open, right);
        }
        if (name.endsWith("_trapdoor") || name.equals("minecraft:trapdoor") || name.equals("minecraft:iron_trapdoor")) {
            BlockFace facing = parseCardinalOrDirection(block);
            boolean open = "true".equals(block.getProperty("open_bit"));
            boolean top = "true".equals(block.getProperty("upside_down_bit"));
            return new Trapdoor(facing, open, top);
        }
        if (name.endsWith("_fence") || name.equals("minecraft:nether_brick_fence")) {
            return new Fence(name.contains("nether_brick"));
        }
        if (name.endsWith("_fence_gate") || name.equals("minecraft:fence_gate")) {
            BlockFace facing = parseCardinalOrDirection(block);
            boolean open = "true".equals(block.getProperty("open_bit"));
            return new FenceGate(facing, open);
        }
        if (name.endsWith("_wall") || name.equals("minecraft:cobblestone_wall")) {
            return new Wall(block);
        }
        if (name.endsWith("_chest")) return CHEST;
        if (name.equals("minecraft:bed")) return BED;
        if (name.equals("minecraft:ladder")) return new Ladder(parseFacing(block));
        if (name.equals("minecraft:lantern") || name.equals("minecraft:soul_lantern")) {
            return new Lantern("true".equals(block.getProperty("hanging")));
        }
        if (name.endsWith("_carpet") || name.equals("minecraft:moss_carpet") || name.equals("minecraft:pale_moss_carpet")) {
            return CARPET;
        }
        if (name.endsWith("_leaves") || name.equals("minecraft:azalea_leaves_flowered")) return LEAVES;
        if (name.endsWith("_pane") || name.equals("minecraft:glass_pane") || name.equals("minecraft:iron_bars")) {
            return new Thin();
        }
        if (name.equals("minecraft:cake")) {
            return new Cake(parseInt(block.getProperty("bite_counter"), 0));
        }
        if (name.endsWith("anvil")) return new Anvil(parseCardinalOrDirection(block));
        if (name.equals("minecraft:brewing_stand")) return BREWING_STAND;
        if (name.endsWith("campfire")) return CAMPFIRE;
        if (name.endsWith("candle")) {
            return new Candle(parseInt(block.getProperty("candles"), 0) + 1);
        }
        if (name.equals("minecraft:chain") || name.equals("minecraft:iron_chain")) {
            return new Chain(parseAxis(block.getProperty("pillar_axis")));
        }
        if (name.equals("minecraft:cocoa")) {
            return new CocoaBean(parseCardinalOrDirection(block), parseInt(block.getProperty("age"), 0));
        }
        if (name.equals("minecraft:composter")) return COMPOSTER;
        if (name.equals("minecraft:decorated_pot")) return DECORATED_POT;
        if (name.equals("minecraft:enchanting_table")) return ENCHANTING_TABLE;
        if (name.equals("minecraft:end_portal_frame")) {
            return new EndPortalFrame("true".equals(block.getProperty("end_portal_eye_bit")));
        }
        if (name.equals("minecraft:end_rod")) return new EndRod(parseFacing(block).axis());
        if (name.equals("minecraft:grindstone")) return new Grindstone(parseCardinalOrDirection(block).axis());
        if (name.equals("minecraft:hopper")) return new Hopper(parseFacing(block));
        if (name.equals("minecraft:lectern")) return LECTERN;
        if (name.equals("minecraft:waterlily")) return LILY_PAD;
        if (name.equals("minecraft:farmland") || name.equals("minecraft:dirt_path") || name.equals("minecraft:grass_path")) {
            return TILLED_GRASS;
        }
        if (name.equals("minecraft:portal")) return new Portal(parseAxis(block.getProperty("portal_axis")));
        if (name.endsWith("shulker_box")) return new Shulker(BlockFace.TOP, false);
        if (name.endsWith("skull") || name.endsWith("_head")) return new Skull(parseFacing(block), true);
        if (name.contains("stonecutter")) return STONECUTTER;
        if (name.equals("minecraft:bamboo")) return new Bamboo(parseInt(block.getProperty("bamboo_stalk_thickness"), 0));
        if (name.equals("minecraft:cactus")) return CACTUS;
        if (name.equals("minecraft:torch") || name.equals("minecraft:soul_torch")
                || name.equals("minecraft:redstone_torch") || name.equals("minecraft:redstone_wire")
                || name.equals("minecraft:fire") || name.equals("minecraft:soul_fire")
                || name.equals("minecraft:short_grass") || name.equals("minecraft:tallgrass")
                || name.equals("minecraft:wheat") || name.equals("minecraft:carrots")
                || name.equals("minecraft:potatoes") || name.equals("minecraft:beetroot")
                || name.endsWith("_sapling") || name.equals("minecraft:redstone_wall_torch")
                || name.endsWith("_button") || name.equals("minecraft:lever")
                || name.endsWith("_pressure_plate") || name.equals("minecraft:rail")
                || name.equals("minecraft:powered_rail") || name.equals("minecraft:detector_rail")) {
            return EMPTY;
        }
        return block.isSolid() ? SOLID : EMPTY;
    }

    private static BoundingBox extendTowards(BoundingBox b, BlockFace face, double amount) {
        return switch (face) {
            case BOTTOM -> new BoundingBox(b.minX(), b.minY() - amount, b.minZ(), b.maxX(), b.maxY(), b.maxZ());
            case TOP -> new BoundingBox(b.minX(), b.minY(), b.minZ(), b.maxX(), b.maxY() + amount, b.maxZ());
            case NORTH -> new BoundingBox(b.minX(), b.minY(), b.minZ() - amount, b.maxX(), b.maxY(), b.maxZ());
            case SOUTH -> new BoundingBox(b.minX(), b.minY(), b.minZ(), b.maxX(), b.maxY(), b.maxZ() + amount);
            case WEST -> new BoundingBox(b.minX() - amount, b.minY(), b.minZ(), b.maxX(), b.maxY(), b.maxZ());
            case EAST -> new BoundingBox(b.minX(), b.minY(), b.minZ(), b.maxX() + amount, b.maxY(), b.maxZ());
        };
    }

    private static BoundingBox stretch(BoundingBox b, BlockFace.Axis axis, double amount) {
        return switch (axis) {
            case X -> new BoundingBox(b.minX() - amount, b.minY(), b.minZ(), b.maxX() + amount, b.maxY(), b.maxZ());
            case Y -> new BoundingBox(b.minX(), b.minY() - amount, b.minZ(), b.maxX(), b.maxY() + amount, b.maxZ());
            case Z -> new BoundingBox(b.minX(), b.minY(), b.minZ() - amount, b.maxX(), b.maxY(), b.maxZ() + amount);
        };
    }

    private static int parseInt(String val, int fallback) {
        if (val == null) return fallback;
        try {
            return Integer.parseInt(val);
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static BlockFace.Axis parseAxis(String axis) {
        if ("x".equalsIgnoreCase(axis)) return BlockFace.Axis.X;
        if ("z".equalsIgnoreCase(axis)) return BlockFace.Axis.Z;
        return BlockFace.Axis.Y;
    }

    private static BlockFace parseCardinalOrWeirdo(Block b) {
        String c = b.getProperty("minecraft:cardinal_direction");
        if (c != null) return parseFaceName(c);
        int w = parseInt(b.getProperty("weirdo_direction"), 0);
        return switch (w & 3) {
            case 0 -> BlockFace.EAST;
            case 1 -> BlockFace.WEST;
            case 2 -> BlockFace.SOUTH;
            default -> BlockFace.NORTH;
        };
    }

    private static BlockFace parseCardinalOrDirection(Block b) {
        String c = b.getProperty("minecraft:cardinal_direction");
        if (c != null) return parseFaceName(c);
        String f = b.getProperty("facing_direction");
        if (f != null) return BlockFace.fromBedrockFace(parseInt(f, 2));
        return BlockFace.fromHorizontalDirection(parseInt(b.getProperty("direction"), 0));
    }

    private static BlockFace parseFacing(Block b) {
        String f = b.getProperty("facing_direction");
        if (f != null) return BlockFace.fromBedrockFace(parseInt(f, 2));
        String c = b.getProperty("minecraft:cardinal_direction");
        if (c != null) return parseFaceName(c);
        return BlockFace.NORTH;
    }

    private static BlockFace parseFaceName(String name) {
        return switch (name.toLowerCase()) {
            case "south" -> BlockFace.SOUTH;
            case "west" -> BlockFace.WEST;
            case "east" -> BlockFace.EAST;
            case "up", "top" -> BlockFace.TOP;
            case "down", "bottom" -> BlockFace.BOTTOM;
            default -> BlockFace.NORTH;
        };
    }

    // --- 41 Bedrock block model implementations ---

    public record Solid() implements BlockModel {
        @Override
        public @NotNull List<BoundingBox> boundingBoxes(@NotNull Point pos, @NotNull Block.Getter source) {
            return List.of(FULL);
        }

        @Override
        public boolean isFaceSolid(@NotNull Point pos, @NotNull BlockFace face, @NotNull Block.Getter source) {
            return true;
        }
    }

    public record Empty() implements BlockModel {
        @Override
        public @NotNull List<BoundingBox> boundingBoxes(@NotNull Point pos, @NotNull Block.Getter source) {
            return List.of();
        }

        @Override
        public boolean isFaceSolid(@NotNull Point pos, @NotNull BlockFace face, @NotNull Block.Getter source) {
            return false;
        }
    }

    public record Slab(boolean doubleSlab, boolean top) implements BlockModel {
        @Override
        public @NotNull List<BoundingBox> boundingBoxes(@NotNull Point pos, @NotNull Block.Getter source) {
            if (doubleSlab) return List.of(FULL);
            return List.of(top ? new BoundingBox(0, 0.5, 0, 1, 1, 1) : new BoundingBox(0, 0, 0, 1, 0.5, 1));
        }

        @Override
        public boolean isFaceSolid(@NotNull Point pos, @NotNull BlockFace face, @NotNull Block.Getter source) {
            return doubleSlab || (top ? face == BlockFace.TOP : face == BlockFace.BOTTOM);
        }
    }

    public record Stair(@NotNull BlockFace facing, boolean upsideDown, @NotNull StairsCorner corner) implements BlockModel {
        @Override
        public @NotNull List<BoundingBox> boundingBoxes(@NotNull Point pos, @NotNull Block.Getter source) {
            List<BoundingBox> list = new ArrayList<>(3);
            list.add(upsideDown ? new BoundingBox(0, 0.5, 0, 1, 1, 1) : new BoundingBox(0, 0, 0, 1, 0.5, 1));
            BoundingBox upper = switch (facing) {
                case NORTH -> new BoundingBox(0, upsideDown ? 0 : 0.5, 0, 1, upsideDown ? 0.5 : 1, 0.5);
                case SOUTH -> new BoundingBox(0, upsideDown ? 0 : 0.5, 0.5, 1, upsideDown ? 0.5 : 1, 1);
                case WEST -> new BoundingBox(0, upsideDown ? 0 : 0.5, 0, 0.5, upsideDown ? 0.5 : 1, 1);
                case EAST -> new BoundingBox(0.5, upsideDown ? 0 : 0.5, 0, 1, upsideDown ? 0.5 : 1, 1);
                default -> new BoundingBox(0, 0.5, 0, 1, 1, 0.5);
            };
            list.add(upper);
            return list;
        }

        @Override
        public boolean isFaceSolid(@NotNull Point pos, @NotNull BlockFace face, @NotNull Block.Getter source) {
            if (upsideDown && face == BlockFace.TOP) return true;
            if (!upsideDown && face == BlockFace.BOTTOM) return true;
            return corner == StairsCorner.NONE && face == facing;
        }
    }

    public record Door(@NotNull BlockFace facing, boolean open, boolean right) implements BlockModel {
        @Override
        public @NotNull List<BoundingBox> boundingBoxes(@NotNull Point pos, @NotNull Block.Getter source) {
            BlockFace side = open ? (right ? facing.rotateLeft() : facing.rotateRight()) : facing;
            return List.of(extendTowards(FULL, side, -0.8125));
        }

        @Override
        public boolean isFaceSolid(@NotNull Point pos, @NotNull BlockFace face, @NotNull Block.Getter source) {
            return false;
        }
    }

    public record Trapdoor(@NotNull BlockFace facing, boolean open, boolean top) implements BlockModel {
        @Override
        public @NotNull List<BoundingBox> boundingBoxes(@NotNull Point pos, @NotNull Block.Getter source) {
            if (open) return List.of(extendTowards(FULL, facing, -0.8125));
            return List.of(top ? new BoundingBox(0, 0.8125, 0, 1, 1, 1) : new BoundingBox(0, 0, 0, 1, 0.1875, 1));
        }

        @Override
        public boolean isFaceSolid(@NotNull Point pos, @NotNull BlockFace face, @NotNull Block.Getter source) {
            if (open) return face == facing.getOppositeFace();
            return top ? face == BlockFace.TOP : face == BlockFace.BOTTOM;
        }
    }

    public record Fence(boolean woodOrBrick) implements BlockModel {
        @Override
        public @NotNull List<BoundingBox> boundingBoxes(@NotNull Point pos, @NotNull Block.Getter source) {
            List<BoundingBox> boxes = new ArrayList<>(5);
            BoundingBox base = new BoundingBox(0.375, 0, 0.375, 0.625, 1.5, 0.625);
            boxes.add(base);
            for (BlockFace f : List.of(BlockFace.NORTH, BlockFace.SOUTH, BlockFace.WEST, BlockFace.EAST)) {
                Block side = source.getBlock(pos.blockX() + f.modX(), pos.blockY(), pos.blockZ() + f.modZ());
                if (side.name().endsWith("_fence") || side.name().endsWith("_fence_gate")
                        || side.model().isFaceSolid(pos.add(f.toVec()), f.getOppositeFace(), source)) {
                    boxes.add(extendTowards(new BoundingBox(0.375, 0, 0.375, 0.625, 1.5, 0.625), f, 0.375));
                }
            }
            return boxes;
        }

        @Override
        public boolean isFaceSolid(@NotNull Point pos, @NotNull BlockFace face, @NotNull Block.Getter source) {
            return face == BlockFace.BOTTOM || face == BlockFace.TOP;
        }
    }

    public record FenceGate(@NotNull BlockFace facing, boolean open) implements BlockModel {
        @Override
        public @NotNull List<BoundingBox> boundingBoxes(@NotNull Point pos, @NotNull Block.Getter source) {
            if (open) return List.of();
            return List.of(stretch(new BoundingBox(0, 0, 0, 1, 1.5, 1), facing.axis(), -0.375));
        }

        @Override
        public boolean isFaceSolid(@NotNull Point pos, @NotNull BlockFace face, @NotNull Block.Getter source) {
            return false;
        }
    }

    public record Wall(@NotNull Block block) implements BlockModel {
        @Override
        public @NotNull List<BoundingBox> boundingBoxes(@NotNull Point pos, @NotNull Block.Getter source) {
            return List.of(new BoundingBox(0.25, 0, 0.25, 0.75, 1.5, 0.75));
        }

        @Override
        public boolean isFaceSolid(@NotNull Point pos, @NotNull BlockFace face, @NotNull Block.Getter source) {
            return face == BlockFace.TOP || face == BlockFace.BOTTOM;
        }
    }

    public record Chest() implements BlockModel {
        private static final BoundingBox BOX = new BoundingBox(0.025, 0, 0.025, 0.975, 0.95, 0.975);
        @Override public @NotNull List<BoundingBox> boundingBoxes(@NotNull Point pos, @NotNull Block.Getter source) { return List.of(BOX); }
        @Override public boolean isFaceSolid(@NotNull Point pos, @NotNull BlockFace face, @NotNull Block.Getter source) { return false; }
    }

    public record Bed() implements BlockModel {
        private static final BoundingBox BOX = new BoundingBox(0, 0, 0, 1, 0.5625, 1);
        @Override public @NotNull List<BoundingBox> boundingBoxes(@NotNull Point pos, @NotNull Block.Getter source) { return List.of(BOX); }
        @Override public boolean isFaceSolid(@NotNull Point pos, @NotNull BlockFace face, @NotNull Block.Getter source) { return false; }
    }

    public record Ladder(@NotNull BlockFace facing) implements BlockModel {
        @Override
        public @NotNull List<BoundingBox> boundingBoxes(@NotNull Point pos, @NotNull Block.Getter source) {
            return List.of(extendTowards(FULL, facing, -0.8125));
        }
        @Override public boolean isFaceSolid(@NotNull Point pos, @NotNull BlockFace face, @NotNull Block.Getter source) { return false; }
    }

    public record Lantern(boolean hanging) implements BlockModel {
        private static final BoundingBox HANGING_BOX = new BoundingBox(0.3125, 0.125, 0.3125, 0.6875, 0.625, 0.6875);
        private static final BoundingBox STANDING_BOX = new BoundingBox(0.3125, 0, 0.3125, 0.6875, 0.5, 0.6875);
        @Override public @NotNull List<BoundingBox> boundingBoxes(@NotNull Point pos, @NotNull Block.Getter source) {
            return List.of(hanging ? HANGING_BOX : STANDING_BOX);
        }
        @Override public boolean isFaceSolid(@NotNull Point pos, @NotNull BlockFace face, @NotNull Block.Getter source) { return false; }
    }

    public record Carpet() implements BlockModel {
        private static final BoundingBox BOX = new BoundingBox(0, 0, 0, 1, 0.0625, 1);
        @Override public @NotNull List<BoundingBox> boundingBoxes(@NotNull Point pos, @NotNull Block.Getter source) { return List.of(BOX); }
        @Override public boolean isFaceSolid(@NotNull Point pos, @NotNull BlockFace face, @NotNull Block.Getter source) { return false; }
    }

    public record Leaves() implements BlockModel {
        @Override public @NotNull List<BoundingBox> boundingBoxes(@NotNull Point pos, @NotNull Block.Getter source) { return List.of(FULL); }
        @Override public boolean isFaceSolid(@NotNull Point pos, @NotNull BlockFace face, @NotNull Block.Getter source) { return false; }
    }

    public record Thin() implements BlockModel {
        @Override
        public @NotNull List<BoundingBox> boundingBoxes(@NotNull Point pos, @NotNull Block.Getter source) {
            List<BoundingBox> boxes = new ArrayList<>(5);
            BoundingBox base = new BoundingBox(0.4375, 0, 0.4375, 0.5625, 1, 0.5625);
            boxes.add(base);
            for (BlockFace f : List.of(BlockFace.NORTH, BlockFace.SOUTH, BlockFace.WEST, BlockFace.EAST)) {
                Block side = source.getBlock(pos.blockX() + f.modX(), pos.blockY(), pos.blockZ() + f.modZ());
                if (side.name().endsWith("_pane") || side.name().equals("minecraft:iron_bars")
                        || side.model().isFaceSolid(pos.add(f.toVec()), f.getOppositeFace(), source)) {
                    boxes.add(extendTowards(new BoundingBox(0.4375, 0, 0.4375, 0.5625, 1, 0.5625), f, 0.4375));
                }
            }
            return boxes;
        }

        @Override
        public boolean isFaceSolid(@NotNull Point pos, @NotNull BlockFace face, @NotNull Block.Getter source) {
            return face == BlockFace.BOTTOM;
        }
    }

    public record Cake(int bites) implements BlockModel {
        @Override
        public @NotNull List<BoundingBox> boundingBoxes(@NotNull Point pos, @NotNull Block.Getter source) {
            double minX = 0.0625 + (bites * 0.125);
            return List.of(new BoundingBox(Math.min(0.9375, minX), 0, 0.0625, 0.9375, 0.5, 0.9375));
        }
        @Override public boolean isFaceSolid(@NotNull Point pos, @NotNull BlockFace face, @NotNull Block.Getter source) { return false; }
    }

    public record Anvil(@NotNull BlockFace facing) implements BlockModel {
        @Override
        public @NotNull List<BoundingBox> boundingBoxes(@NotNull Point pos, @NotNull Block.Getter source) {
            return List.of(stretch(FULL, facing.rotateLeft().axis(), -0.125));
        }
        @Override public boolean isFaceSolid(@NotNull Point pos, @NotNull BlockFace face, @NotNull Block.Getter source) { return false; }
    }

    public record BrewingStand() implements BlockModel {
        private static final BoundingBox BASE = new BoundingBox(0.0625, 0, 0.0625, 0.9375, 0.125, 0.9375);
        private static final BoundingBox ROD = new BoundingBox(0.4375, 0, 0.4375, 0.5625, 0.875, 0.5625);
        @Override public @NotNull List<BoundingBox> boundingBoxes(@NotNull Point pos, @NotNull Block.Getter source) { return List.of(BASE, ROD); }
        @Override public boolean isFaceSolid(@NotNull Point pos, @NotNull BlockFace face, @NotNull Block.Getter source) { return false; }
    }

    public record Campfire() implements BlockModel {
        private static final BoundingBox BOX = new BoundingBox(0, 0, 0, 1, 0.4375, 1);
        @Override public @NotNull List<BoundingBox> boundingBoxes(@NotNull Point pos, @NotNull Block.Getter source) { return List.of(BOX); }
        @Override public boolean isFaceSolid(@NotNull Point pos, @NotNull BlockFace face, @NotNull Block.Getter source) { return face == BlockFace.BOTTOM; }
    }

    public record Candle(int count) implements BlockModel {
        private static final BoundingBox C1 = new BoundingBox(0.4375, 0, 0.4375, 0.5625, 0.375, 0.5625);
        private static final BoundingBox C2 = new BoundingBox(0.3125, 0, 0.4375, 0.6875, 0.375, 0.625);
        private static final BoundingBox C3 = new BoundingBox(0.3125, 0, 0.375, 0.625, 0.375, 0.6875);
        private static final BoundingBox C4 = new BoundingBox(0.3125, 0, 0.3125, 0.6875, 0.375, 0.625);
        @Override
        public @NotNull List<BoundingBox> boundingBoxes(@NotNull Point pos, @NotNull Block.Getter source) {
            return List.of(switch (Math.max(1, Math.min(4, count))) {
                case 2 -> C2;
                case 3 -> C3;
                case 4 -> C4;
                default -> C1;
            });
        }
        @Override public boolean isFaceSolid(@NotNull Point pos, @NotNull BlockFace face, @NotNull Block.Getter source) { return false; }
    }

    public record Chain(@NotNull BlockFace.Axis axis) implements BlockModel {
        @Override
        public @NotNull List<BoundingBox> boundingBoxes(@NotNull Point pos, @NotNull Block.Getter source) {
            return List.of(stretch(new BoundingBox(0.40625, 0.40625, 0.40625, 0.59375, 0.59375, 0.59375), axis, 0.40625));
        }
        @Override public boolean isFaceSolid(@NotNull Point pos, @NotNull BlockFace face, @NotNull Block.Getter source) { return false; }
    }

    public record CocoaBean(@NotNull BlockFace facing, int age) implements BlockModel {
        @Override
        public @NotNull List<BoundingBox> boundingBoxes(@NotNull Point pos, @NotNull Block.Getter source) {
            double size = 0.25 + age * 0.125;
            return List.of(extendTowards(new BoundingBox(0.5 - size / 2, 0.25, 0.5 - size / 2, 0.5 + size / 2, 0.75, 0.5 + size / 2), facing, 0.2));
        }
        @Override public boolean isFaceSolid(@NotNull Point pos, @NotNull BlockFace face, @NotNull Block.Getter source) { return false; }
    }

    public record Composter() implements BlockModel {
        private static final BoundingBox BASE = new BoundingBox(0, 0, 0, 1, 0.125, 1);
        @Override public @NotNull List<BoundingBox> boundingBoxes(@NotNull Point pos, @NotNull Block.Getter source) { return List.of(BASE); }
        @Override public boolean isFaceSolid(@NotNull Point pos, @NotNull BlockFace face, @NotNull Block.Getter source) { return face != BlockFace.TOP; }
    }

    public record DecoratedPot() implements BlockModel {
        private static final BoundingBox BOX = new BoundingBox(0.025, 0, 0.025, 0.975, 1, 0.975);
        @Override public @NotNull List<BoundingBox> boundingBoxes(@NotNull Point pos, @NotNull Block.Getter source) { return List.of(BOX); }
        @Override public boolean isFaceSolid(@NotNull Point pos, @NotNull BlockFace face, @NotNull Block.Getter source) {
            return face == BlockFace.TOP || face == BlockFace.BOTTOM;
        }
    }

    public record EnchantingTable() implements BlockModel {
        private static final BoundingBox BOX = new BoundingBox(0, 0, 0, 1, 0.75, 1);
        @Override public @NotNull List<BoundingBox> boundingBoxes(@NotNull Point pos, @NotNull Block.Getter source) { return List.of(BOX); }
        @Override public boolean isFaceSolid(@NotNull Point pos, @NotNull BlockFace face, @NotNull Block.Getter source) { return face == BlockFace.BOTTOM; }
    }

    public record EndPortalFrame(boolean filled) implements BlockModel {
        private static final BoundingBox BASE = new BoundingBox(0, 0, 0, 1, 0.8125, 1);
        private static final BoundingBox EYE = new BoundingBox(0.25, 0.8125, 0.25, 0.75, 1, 0.75);
        @Override public @NotNull List<BoundingBox> boundingBoxes(@NotNull Point pos, @NotNull Block.Getter source) {
            return filled ? List.of(BASE, EYE) : List.of(BASE);
        }
        @Override public boolean isFaceSolid(@NotNull Point pos, @NotNull BlockFace face, @NotNull Block.Getter source) { return face == BlockFace.BOTTOM; }
    }

    public record EndRod(@NotNull BlockFace.Axis axis) implements BlockModel {
        @Override
        public @NotNull List<BoundingBox> boundingBoxes(@NotNull Point pos, @NotNull Block.Getter source) {
            return List.of(stretch(new BoundingBox(0.375, 0.375, 0.375, 0.625, 0.625, 0.625), axis, 0.375));
        }
        @Override public boolean isFaceSolid(@NotNull Point pos, @NotNull BlockFace face, @NotNull Block.Getter source) { return false; }
    }

    public record Grindstone(@NotNull BlockFace.Axis axis) implements BlockModel {
        @Override
        public @NotNull List<BoundingBox> boundingBoxes(@NotNull Point pos, @NotNull Block.Getter source) {
            return List.of(stretch(new BoundingBox(0.125, 0.125, 0.125, 0.825, 0.825, 0.825), axis, 0.125));
        }
        @Override public boolean isFaceSolid(@NotNull Point pos, @NotNull BlockFace face, @NotNull Block.Getter source) { return false; }
    }

    public record Hopper(@NotNull BlockFace facing) implements BlockModel {
        private static final BoundingBox TOP_BOX = new BoundingBox(0, 0.375, 0, 1, 1, 1);
        @Override
        public @NotNull List<BoundingBox> boundingBoxes(@NotNull Point pos, @NotNull Block.Getter source) {
            return List.of(TOP_BOX, new BoundingBox(0.375, 0.25, 0.375, 0.625, 0.625, 0.625));
        }
        @Override public boolean isFaceSolid(@NotNull Point pos, @NotNull BlockFace face, @NotNull Block.Getter source) { return face == BlockFace.TOP; }
    }

    public record Lectern() implements BlockModel {
        private static final BoundingBox BOX = new BoundingBox(0, 0, 0, 1, 0.9, 1);
        @Override public @NotNull List<BoundingBox> boundingBoxes(@NotNull Point pos, @NotNull Block.Getter source) { return List.of(BOX); }
        @Override public boolean isFaceSolid(@NotNull Point pos, @NotNull BlockFace face, @NotNull Block.Getter source) { return false; }
    }

    public record LilyPad() implements BlockModel {
        private static final BoundingBox BOX = new BoundingBox(0.0625, 0, 0.0625, 0.9375, 0.015625, 0.9375);
        @Override public @NotNull List<BoundingBox> boundingBoxes(@NotNull Point pos, @NotNull Block.Getter source) { return List.of(BOX); }
        @Override public boolean isFaceSolid(@NotNull Point pos, @NotNull BlockFace face, @NotNull Block.Getter source) { return false; }
    }

    public record TilledGrass() implements BlockModel {
        private static final BoundingBox BOX = new BoundingBox(0, 0, 0, 1, 0.9375, 1);
        @Override public @NotNull List<BoundingBox> boundingBoxes(@NotNull Point pos, @NotNull Block.Getter source) { return List.of(BOX); }
        @Override public boolean isFaceSolid(@NotNull Point pos, @NotNull BlockFace face, @NotNull Block.Getter source) { return true; }
    }

    public record Portal(@NotNull BlockFace.Axis axis) implements BlockModel {
        @Override
        public @NotNull List<BoundingBox> boundingBoxes(@NotNull Point pos, @NotNull Block.Getter source) {
            return List.of();
        }
        @Override public boolean isFaceSolid(@NotNull Point pos, @NotNull BlockFace face, @NotNull Block.Getter source) { return false; }
    }

    public record Shulker(@NotNull BlockFace facing, boolean open) implements BlockModel {
        @Override
        public @NotNull List<BoundingBox> boundingBoxes(@NotNull Point pos, @NotNull Block.Getter source) {
            return List.of(open ? extendTowards(FULL, facing, 0.5) : FULL);
        }
        @Override public boolean isFaceSolid(@NotNull Point pos, @NotNull BlockFace face, @NotNull Block.Getter source) { return !open; }
    }

    public record Skull(@NotNull BlockFace facing, boolean floor) implements BlockModel {
        private static final BoundingBox BASE = new BoundingBox(0.25, 0, 0.25, 0.75, 0.5, 0.75);
        @Override
        public @NotNull List<BoundingBox> boundingBoxes(@NotNull Point pos, @NotNull Block.Getter source) {
            if (floor || !facing.isHorizontal()) return List.of(BASE);
            BlockFace opp = facing.getOppositeFace();
            return List.of(BASE.translate(opp.modX() * 0.25, 0.25, opp.modZ() * 0.25));
        }
        @Override public boolean isFaceSolid(@NotNull Point pos, @NotNull BlockFace face, @NotNull Block.Getter source) { return false; }
    }

    public record Stonecutter() implements BlockModel {
        private static final BoundingBox BOX = new BoundingBox(0, 0, 0, 1, 0.5625, 1);
        @Override public @NotNull List<BoundingBox> boundingBoxes(@NotNull Point pos, @NotNull Block.Getter source) { return List.of(BOX); }
        @Override public boolean isFaceSolid(@NotNull Point pos, @NotNull BlockFace face, @NotNull Block.Getter source) { return false; }
    }

    public record ShelfMushroom(@NotNull BlockFace facing) implements BlockModel {
        @Override
        public @NotNull List<BoundingBox> boundingBoxes(@NotNull Point pos, @NotNull Block.Getter source) {
            return List.of(extendTowards(FULL, facing, -0.75));
        }
        @Override public boolean isFaceSolid(@NotNull Point pos, @NotNull BlockFace face, @NotNull Block.Getter source) { return false; }
    }

    public record Bamboo(int leafSize) implements BlockModel {
        private static final BoundingBox THIN = new BoundingBox(0.4375, 0, 0.4375, 0.5625, 1, 0.5625);
        private static final BoundingBox THICK = new BoundingBox(0.375, 0, 0.375, 0.625, 1, 0.625);
        @Override public @NotNull List<BoundingBox> boundingBoxes(@NotNull Point pos, @NotNull Block.Getter source) {
            return List.of(leafSize > 0 ? THICK : THIN);
        }
        @Override public boolean isFaceSolid(@NotNull Point pos, @NotNull BlockFace face, @NotNull Block.Getter source) { return false; }
    }

    public record Cactus() implements BlockModel {
        private static final BoundingBox BOX = new BoundingBox(0.0625, 0, 0.0625, 0.9375, 1, 0.9375);
        @Override public @NotNull List<BoundingBox> boundingBoxes(@NotNull Point pos, @NotNull Block.Getter source) { return List.of(BOX); }
        @Override public boolean isFaceSolid(@NotNull Point pos, @NotNull BlockFace face, @NotNull Block.Getter source) { return false; }
    }

    public record Offset(@NotNull BlockModel inner, double dx, double dy, double dz) implements BlockModel {
        public Offset {
            Objects.requireNonNull(inner, "inner");
        }

        @Override
        public @NotNull List<BoundingBox> boundingBoxes(@NotNull Point pos, @NotNull Block.Getter source) {
            List<BoundingBox> list = inner.boundingBoxes(pos, source);
            if (list.isEmpty()) return list;
            List<BoundingBox> out = new ArrayList<>(list.size());
            for (BoundingBox b : list) {
                out.add(b.translate(dx, dy, dz));
            }
            return out;
        }

        @Override
        public boolean isFaceSolid(@NotNull Point pos, @NotNull BlockFace face, @NotNull Block.Getter source) {
            return inner.isFaceSolid(pos, face, source);
        }
    }
}
