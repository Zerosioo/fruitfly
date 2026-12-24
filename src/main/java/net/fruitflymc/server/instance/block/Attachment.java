package net.fruitflymc.server.instance.block;

import org.jetbrains.annotations.NotNull;

/**
 * Attachment state for signs/banners (standing with 0..15 orientation or wall with a facing direction).
 */
public sealed interface Attachment permits Attachment.Standing, Attachment.Wall {

    boolean isStanding();

    static @NotNull Standing standing(int orientation) {
        return new Standing(Math.floorMod(orientation, 16));
    }

    static @NotNull Wall wall(@NotNull BlockFace facing) {
        return new Wall(facing);
    }

    record Standing(int orientation) implements Attachment {
        @Override
        public boolean isStanding() {
            return true;
        }
    }

    record Wall(@NotNull BlockFace facing) implements Attachment {
        @Override
        public boolean isStanding() {
            return false;
        }
    }
}
