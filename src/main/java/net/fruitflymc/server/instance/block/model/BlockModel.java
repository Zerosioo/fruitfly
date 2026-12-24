package net.fruitflymc.server.instance.block.model;

import net.fruitflymc.server.collision.BoundingBox;
import net.fruitflymc.server.coordinate.Point;
import net.fruitflymc.server.coordinate.Vec;
import net.fruitflymc.server.instance.block.Block;
import net.fruitflymc.server.instance.block.BlockFace;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Geometric collision and face-solidity model for a block.
 *.
 */
public interface BlockModel {

    Block.Getter EMPTY_SOURCE = (x, y, z) -> Block.AIR;

    /**
     * Returns the local [0..1] bounding boxes of this block at {@code pos}.
     */
    @NotNull List<BoundingBox> boundingBoxes(@NotNull Point pos, @NotNull Block.Getter source);

    /**
     * Returns true if {@code face} is completely solid / full-face opaque to neighbour attachments.
     */
    boolean isFaceSolid(@NotNull Point pos, @NotNull BlockFace face, @NotNull Block.Getter source);

    default @NotNull List<BoundingBox> boundingBoxes() {
        return boundingBoxes(Vec.ZERO, EMPTY_SOURCE);
    }

    default boolean isFaceSolid(@NotNull BlockFace face) {
        return isFaceSolid(Vec.ZERO, face, EMPTY_SOURCE);
    }
}
