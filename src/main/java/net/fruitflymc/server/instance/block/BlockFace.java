package net.fruitflymc.server.instance.block;

import net.fruitflymc.server.coordinate.Vec;
import org.jetbrains.annotations.NotNull;

/**
 * Cardinal and vertical faces of a block, matching Bedrock face indices (0-5).
 */
public enum BlockFace {
    BOTTOM(0, -1, 0),
    TOP(0, 1, 0),
    NORTH(0, 0, -1),
    SOUTH(0, 0, 1),
    WEST(-1, 0, 0),
    EAST(1, 0, 0);

    private final int modX;
    private final int modY;
    private final int modZ;
    private final Vec normal;

    BlockFace(int modX, int modY, int modZ) {
        this.modX = modX;
        this.modY = modY;
        this.modZ = modZ;
        this.normal = new Vec(modX, modY, modZ);
    }

    public int modX() {
        return modX;
    }

    public int modY() {
        return modY;
    }

    public int modZ() {
        return modZ;
    }

    public @NotNull Vec toVec() {
        return normal;
    }

    public @NotNull BlockFace getOppositeFace() {
        return switch (this) {
            case BOTTOM -> TOP;
            case TOP -> BOTTOM;
            case NORTH -> SOUTH;
            case SOUTH -> NORTH;
            case WEST -> EAST;
            case EAST -> WEST;
        };
    }

    public enum Axis {
        X, Y, Z
    }

    public @NotNull Axis axis() {
        return switch (this) {
            case WEST, EAST -> Axis.X;
            case BOTTOM, TOP -> Axis.Y;
            case NORTH, SOUTH -> Axis.Z;
        };
    }

    public boolean isHorizontal() {
        return this == NORTH || this == SOUTH || this == WEST || this == EAST;
    }

    public @NotNull BlockFace rotateRight() {
        return switch (this) {
            case NORTH -> EAST;
            case EAST -> SOUTH;
            case SOUTH -> WEST;
            case WEST -> NORTH;
            default -> this;
        };
    }

    public @NotNull BlockFace rotateLeft() {
        return switch (this) {
            case NORTH -> WEST;
            case WEST -> SOUTH;
            case SOUTH -> EAST;
            case EAST -> NORTH;
            default -> this;
        };
    }

    public static @NotNull BlockFace fromBedrockFace(int face) {
        return switch (face) {
            case 0 -> BOTTOM;
            case 1 -> TOP;
            case 2 -> NORTH;
            case 3 -> SOUTH;
            case 4 -> WEST;
            case 5 -> EAST;
            default -> TOP;
        };
    }

    public static @NotNull BlockFace fromHorizontalDirection(int dir) {
        return switch (dir & 3) {
            case 0 -> SOUTH;
            case 1 -> WEST;
            case 2 -> NORTH;
            default -> EAST;
        };
    }
}
