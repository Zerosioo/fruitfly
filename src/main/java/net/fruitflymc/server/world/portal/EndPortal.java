package net.fruitflymc.server.world.portal;

import net.fruitflymc.server.coordinate.Point;
import net.fruitflymc.server.coordinate.Vec;
import net.fruitflymc.server.instance.Instance;
import net.fruitflymc.server.instance.block.Block;
import net.fruitflymc.server.instance.block.BlockFace;
import org.jetbrains.annotations.NotNull;

import java.util.*;

/**
 * End portal ring validation, activation, deactivation, and obsidian arrival platform generation,
 *.
 */
public final class EndPortal {

    public static final int END_SPAWN_X = 100;
    public static final int END_SPAWN_Y = 49;
    public static final int END_SPAWN_Z = 0;

    private EndPortal() {
    }

    public static @NotNull Vec endSpawnPosition(boolean player) {
        return new Vec(END_SPAWN_X + 0.5, player ? END_SPAWN_Y : END_SPAWN_Y + 1, END_SPAWN_Z + 0.5);
    }

    public static void generateEndSpawnPlatform(@NotNull Instance instance) {
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                instance.setBlock(END_SPAWN_X + dx, END_SPAWN_Y - 1, END_SPAWN_Z + dz, Block.OBSIDIAN);
                for (int dy = 0; dy < 3; dy++) {
                    instance.setBlock(END_SPAWN_X + dx, END_SPAWN_Y + dy, END_SPAWN_Z + dz, Block.AIR);
                }
            }
        }
    }

    public static boolean activate(@NotNull Instance instance, @NotNull Point framePos) {
        Block frame = instance.getBlock(framePos);
        if (!frame.compare(Block.END_PORTAL_FRAME)) {
            return false;
        }
        // Try all 3x3 ring centers near framePos (handles all 12 frame orientations & positions)
        Vec f = Vec.fromPoint(framePos);
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                Vec center = new Vec(f.blockX() + dx, f.blockY(), f.blockZ() + dz);
                List<Vec> interior = matchEndRing(instance, center);
                if (interior == null) {
                    continue;
                }
                boolean alreadyActive = true;
                for (Vec pos : interior) {
                    if (!instance.getBlock(pos).compare(Block.END_PORTAL)) {
                        alreadyActive = false;
                        break;
                    }
                }
                if (alreadyActive) {
                    return false;
                }
                for (Vec pos : interior) {
                    instance.setBlock(pos, Block.END_PORTAL);
                }
                return true;
            }
        }
        return false;
    }

    public static boolean isRingIntact(@NotNull Instance instance, @NotNull Point portalPos) {
        Vec p = Vec.fromPoint(portalPos);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (matchEndRing(instance, new Vec(p.blockX() + dx, p.blockY(), p.blockZ() + dz)) != null) {
                    return true;
                }
            }
        }
        return false;
    }

    public static void deactivate(@NotNull Instance instance, @NotNull Point portalPos) {
        Vec start = Vec.fromPoint(portalPos);
        if (!instance.getBlock(start).compare(Block.END_PORTAL)) {
            return;
        }
        List<BlockFace> horizontal = List.of(BlockFace.NORTH, BlockFace.SOUTH, BlockFace.WEST, BlockFace.EAST);
        Queue<Vec> queue = new ArrayDeque<>();
        Set<Vec> seen = new HashSet<>();
        queue.add(start);
        seen.add(start);
        while (!queue.isEmpty()) {
            Vec cur = queue.poll();
            if (!instance.getBlock(cur).compare(Block.END_PORTAL)) {
                continue;
            }
            instance.setBlock(cur, Block.AIR);
            for (BlockFace face : horizontal) {
                Vec next = new Vec(cur.blockX() + face.modX(), cur.blockY(), cur.blockZ() + face.modZ());
                if (seen.add(next)) {
                    queue.add(next);
                }
            }
        }
    }

    private static List<Vec> matchEndRing(Instance instance, Vec center) {
        int[][] sides = {
                {0, -2, 1, 0, 2}, // North side (center Z - 2), inward = SOUTH(0/+z)
                {0, 2, 1, 0, 0},  // South side (center Z + 2), inward = NORTH(0/-z)
                {-2, 0, 0, 1, 3}, // West side (center X - 2), inward = EAST(+x)
                {2, 0, 0, 1, 1}   // East side (center X + 2), inward = WEST(-x)
        };
        for (int[] side : sides) {
            int bx = center.blockX() + side[0];
            int bz = center.blockZ() + side[1];
            int tx = side[2];
            int tz = side[3];
            for (int offset = -1; offset <= 1; offset++) {
                Block b = instance.getBlock(bx + tx * offset, center.blockY(), bz + tz * offset);
                if (!b.compare(Block.END_PORTAL_FRAME)) {
                    return null;
                }
                String eye = b.getProperty("end_portal_eye_bit");
                if (!"true".equalsIgnoreCase(eye) && !"1".equals(eye)) {
                    return null;
                }
            }
        }
        List<Vec> interior = new ArrayList<>(9);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                interior.add(new Vec(center.blockX() + dx, center.blockY(), center.blockZ() + dz));
            }
        }
        return interior;
    }
}
