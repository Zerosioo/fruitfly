package net.fruitflymc.server.world.portal;

import net.fruitflymc.server.coordinate.Point;
import net.fruitflymc.server.coordinate.Vec;
import net.fruitflymc.server.instance.DimensionType;
import net.fruitflymc.server.instance.Instance;
import net.fruitflymc.server.instance.block.Block;
import net.fruitflymc.server.instance.block.BlockFace;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

/**
 * Nether portal frame detection, activation, deactivation, safe creation, and 8:1 coordinate scaling,
 *.
 */
public final class NetherPortal {

    public static final int MIN_WIDTH = 2;
    public static final int MAX_WIDTH = 21;
    public static final int MIN_HEIGHT = 3;
    public static final int MAX_HEIGHT = 21;
    public static final int MIN_AREA = MIN_WIDTH * MIN_HEIGHT;

    private final Instance instance;
    private final String axis; // "x" or "z"
    private final List<Vec> positions;
    private final Vec spawnPos;
    private final int width;
    private final int height;
    private final boolean framed;

    private NetherPortal(
            @NotNull Instance instance,
            @NotNull String axis,
            @NotNull List<Vec> positions,
            @NotNull Vec spawnPos,
            int width,
            int height,
            boolean framed
    ) {
        this.instance = instance;
        this.axis = axis;
        this.positions = List.copyOf(positions);
        this.spawnPos = spawnPos;
        this.width = width;
        this.height = height;
        this.framed = framed;
    }

    public static @Nullable NetherPortal scan(@NotNull Instance instance, @NotNull Point insidePos) {
        Vec start = Vec.fromPoint(insidePos);
        ScanResult zRes = scanAxis(instance, start, "z", BlockFace.NORTH, BlockFace.SOUTH, false);
        ScanResult xRes = scanAxis(instance, start, "x", BlockFace.WEST, BlockFace.EAST, false);
        if (zRes != null && zRes.framed) {
            return new NetherPortal(instance, "z", zRes.positions, zRes.origin, zRes.width, zRes.height, true);
        }
        if (xRes != null && xRes.framed) {
            return new NetherPortal(instance, "x", xRes.positions, xRes.origin, xRes.width, xRes.height, true);
        }
        return null;
    }

    public static @Nullable NetherPortal scanActive(@NotNull Instance instance, @NotNull Point portalPos) {
        Vec start = Vec.fromPoint(portalPos);
        ScanResult zRes = scanAxis(instance, start, "z", BlockFace.NORTH, BlockFace.SOUTH, true);
        ScanResult xRes = scanAxis(instance, start, "x", BlockFace.WEST, BlockFace.EAST, true);
        if (zRes != null && zRes.framed) {
            return new NetherPortal(instance, "z", zRes.positions, zRes.origin, zRes.width, zRes.height, true);
        }
        if (xRes != null && xRes.framed) {
            return new NetherPortal(instance, "x", xRes.positions, xRes.origin, xRes.width, xRes.height, true);
        }
        return null;
    }

    public static boolean activate(@NotNull Instance instance, @NotNull Point insidePos) {
        NetherPortal portal = scan(instance, insidePos);
        if (portal == null || !portal.framed()) {
            return false;
        }
        portal.activate();
        return true;
    }

    public static void deactivateConnected(@NotNull Instance instance, @NotNull Point portalPos) {
        Vec start = Vec.fromPoint(portalPos);
        Block b = instance.getBlock(start);
        if (!b.compare(Block.NETHER_PORTAL)) {
            return;
        }
        String axis = b.getProperty("portal_axis");
        if (axis == null) axis = "z";
        List<BlockFace> neighborFaces = "x".equals(axis)
                ? List.of(BlockFace.BOTTOM, BlockFace.TOP, BlockFace.WEST, BlockFace.EAST)
                : List.of(BlockFace.BOTTOM, BlockFace.TOP, BlockFace.NORTH, BlockFace.SOUTH);
        Queue<Vec> queue = new ArrayDeque<>();
        Set<Vec> seen = new HashSet<>();
        queue.add(start);
        seen.add(start);
        while (!queue.isEmpty()) {
            Vec p = queue.poll();
            if (!instance.getBlock(p).compare(Block.NETHER_PORTAL)) {
                continue;
            }
            instance.setBlock(p, Block.AIR);
            for (BlockFace face : neighborFaces) {
                Vec next = new Vec(p.blockX() + face.modX(), p.blockY() + face.modY(), p.blockZ() + face.modZ());
                if (seen.add(next)) {
                    queue.add(next);
                }
            }
        }
    }

    public static @NotNull NetherPortal createPortal(@NotNull Instance instance, @NotNull Point basePos, boolean xAxis) {
        String axis = xAxis ? "x" : "z";
        int coEff1 = xAxis ? 1 : 0;
        int coEff2 = xAxis ? 0 : 1;
        int baseY = Math.max(instance.getDimensionType().minY() + 1, Math.min(instance.getDimensionType().maxY() - 10, basePos.blockY()));
        int bx = basePos.blockX();
        int bz = basePos.blockZ();

        // Build safe 2x3 obsidian base platform and clear air inside
        for (int sba = -1; sba <= 1; sba++) {
            for (int sw = 0; sw < 2; sw++) {
                for (int h = -1; h < 3; h++) {
                    int x = bx + sw * coEff1 + sba * coEff2;
                    int y = baseY + h;
                    int z = bz + sw * coEff2 - sba * coEff1;
                    instance.setBlock(x, y, z, h < 0 ? Block.OBSIDIAN : Block.AIR);
                }
            }
        }

        Block portalBlock = Block.NETHER_PORTAL.withProperty("portal_axis", axis);
        List<Vec> positions = new ArrayList<>();
        for (int w = -1; w < 3; w++) {
            for (int h = -1; h < 4; h++) {
                int x = bx + w * coEff1;
                int y = baseY + h;
                int z = bz + w * coEff2;
                if (w == -1 || w == 2 || h == -1 || h == 3) {
                    instance.setBlock(x, y, z, Block.OBSIDIAN);
                } else {
                    instance.setBlock(x, y, z, portalBlock);
                    positions.add(new Vec(x, y, z));
                }
            }
        }
        return new NetherPortal(instance, axis, positions, new Vec(bx, baseY, bz), MIN_WIDTH, MIN_HEIGHT, true);
    }

    public static @NotNull Vec convertCoordinates(@NotNull DimensionType from, @NotNull DimensionType to, @NotNull Point pos) {
        if (from.bedrockDimensionId() == 0 && to.bedrockDimensionId() == 1) {
            return new Vec(Math.floor(pos.x() / 8.0), pos.y(), Math.floor(pos.z() / 8.0));
        }
        if (from.bedrockDimensionId() == 1 && to.bedrockDimensionId() == 0) {
            return new Vec(pos.x() * 8.0, pos.y(), pos.z() * 8.0);
        }
        return Vec.fromPoint(pos);
    }

    public void activate() {
        Block portalBlock = Block.NETHER_PORTAL.withProperty("portal_axis", axis);
        for (Vec pos : positions) {
            instance.setBlock(pos, portalBlock);
        }
    }

    public boolean framed() {
        return framed;
    }

    public @NotNull String axis() {
        return axis;
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public @NotNull Vec spawnPos() {
        return spawnPos;
    }

    public @NotNull List<Vec> positions() {
        return positions;
    }

    private static @Nullable ScanResult scanAxis(
            Instance instance,
            Vec start,
            String axis,
            BlockFace negative,
            BlockFace positive,
            boolean activeOnly
    ) {
        if (!matchesInterior(instance.getBlock(start), activeOnly)) {
            return null;
        }
        Vec origin = start;
        for (int down = 0; down < MAX_HEIGHT; down++) {
            Vec next = offset(origin, BlockFace.BOTTOM);
            if (!matchesInterior(instance.getBlock(next), activeOnly)) break;
            origin = next;
        }
        for (int left = 0; left < MAX_WIDTH; left++) {
            Vec next = offset(origin, negative);
            if (!matchesInterior(instance.getBlock(next), activeOnly)) break;
            origin = next;
        }

        int width = 0;
        for (Vec p = origin; matchesInterior(instance.getBlock(p), activeOnly); p = offset(p, positive)) {
            width++;
            if (width > MAX_WIDTH) return null;
        }
        int height = 0;
        for (Vec p = origin; matchesInterior(instance.getBlock(p), activeOnly); p = offset(p, BlockFace.TOP)) {
            height++;
            if (height > MAX_HEIGHT) return null;
        }
        if (width < MIN_WIDTH || height < MIN_HEIGHT) {
            return null;
        }

        List<Vec> positions = new ArrayList<>(width * height);
        int dx = positive.modX();
        int dz = positive.modZ();
        for (int y = 0; y < height; y++) {
            Vec row = new Vec(origin.blockX(), origin.blockY() + y, origin.blockZ());
            if (!isFrame(instance.getBlock(offset(row, negative)))
                    || !isFrame(instance.getBlock(row.blockX() + dx * width, row.blockY(), row.blockZ() + dz * width))) {
                return null;
            }
            for (int w = 0; w < width; w++) {
                Vec p = new Vec(row.blockX() + dx * w, row.blockY(), row.blockZ() + dz * w);
                if (!matchesInterior(instance.getBlock(p), activeOnly)) {
                    return null;
                }
                positions.add(p);
            }
        }
        for (int w = 0; w < width; w++) {
            int x = origin.blockX() + dx * w;
            int y = origin.blockY();
            int z = origin.blockZ() + dz * w;
            if (!isFrame(instance.getBlock(x, y - 1, z)) || !isFrame(instance.getBlock(x, y + height, z))) {
                return null;
            }
        }
        return new ScanResult(positions, origin, width, height, true);
    }

    private static boolean matchesInterior(Block b, boolean activeOnly) {
        if (activeOnly) {
            return b.compare(Block.NETHER_PORTAL);
        }
        return b.isAir() || b.compare(Block.FIRE) || b.compare(Block.NETHER_PORTAL);
    }

    private static boolean isFrame(Block b) {
        return b.compare(Block.OBSIDIAN);
    }

    private static Vec offset(Vec p, BlockFace face) {
        return new Vec(p.blockX() + face.modX(), p.blockY() + face.modY(), p.blockZ() + face.modZ());
    }

    private record ScanResult(List<Vec> positions, Vec origin, int width, int height, boolean framed) {
    }
}
