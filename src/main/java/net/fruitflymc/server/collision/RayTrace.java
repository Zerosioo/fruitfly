package net.fruitflymc.server.collision;

import net.fruitflymc.server.coordinate.Point;
import net.fruitflymc.server.coordinate.Vec;
import net.fruitflymc.server.entity.Entity;
import net.fruitflymc.server.instance.Instance;
import net.fruitflymc.server.instance.block.Block;
import net.fruitflymc.server.instance.block.BlockFace;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Predicate;

/**
 * Ray-tracing and voxel traversal utilities.
 */
public final class RayTrace {

    private static final double EPS = 1e-9;

    private RayTrace() {
    }

    public sealed interface HitResult permits BoxHit, BlockHit, EntityHit {
        @NotNull BoundingBox boundingBox();

        @NotNull Vec position();

        @NotNull BlockFace face();
    }

    public record BoxHit(@NotNull BoundingBox boundingBox, @NotNull Vec position, @NotNull BlockFace face) implements HitResult {
    }

    public record BlockHit(@NotNull BoundingBox boundingBox, @NotNull Vec position, @NotNull BlockFace face,
                           @NotNull Vec blockPosition, @NotNull Block block) implements HitResult {
    }

    public record EntityHit(@NotNull BoundingBox boundingBox, @NotNull Vec position, @NotNull BlockFace face,
                            @NotNull Entity entity) implements HitResult {
    }

    /**
     * Traverses all block coordinates intersected by the ray from {@code start} to {@code end}.
     * Stops early if {@code visitor.test(blockPos)} returns {@code false}.
     */
    public static void traverseBlocks(@NotNull Point start, @NotNull Point end, @NotNull Predicate<Vec> visitor) {
        Vec s = Vec.fromPoint(start);
        Vec e = Vec.fromPoint(end);
        Vec dir = e.sub(s);
        if (dir.lengthSquared() <= 1e-12) {
            throw new IllegalArgumentException("start and end points must not be identical");
        }
        double range = dir.length();
        dir = dir.normalize();

        int bx = s.blockX();
        int by = s.blockY();
        int bz = s.blockZ();

        int stepX = dir.x() > 0 ? 1 : (dir.x() < 0 ? -1 : 0);
        int stepY = dir.y() > 0 ? 1 : (dir.y() < 0 ? -1 : 0);
        int stepZ = dir.z() > 0 ? 1 : (dir.z() < 0 ? -1 : 0);

        double maxX = boundary(s.x(), dir.x());
        double maxY = boundary(s.y(), dir.y());
        double maxZ = boundary(s.z(), dir.z());

        double deltaX = dir.x() == 0 ? 0 : stepX / dir.x();
        double deltaY = dir.y() == 0 ? 0 : stepY / dir.y();
        double deltaZ = dir.z() == 0 ? 0 : stepZ / dir.z();

        while (true) {
            if (!visitor.test(new Vec(bx, by, bz))) {
                return;
            }
            if (maxX < maxY && maxX < maxZ) {
                if (maxX > range) return;
                bx += stepX;
                maxX += deltaX;
            } else if (maxY < maxZ) {
                if (maxY > range) return;
                by += stepY;
                maxY += deltaY;
            } else {
                if (maxZ > range) return;
                bz += stepZ;
                maxZ += deltaZ;
            }
        }
    }

    /**
     * Computes the nearest intersection point of the segment {@code [start, end]} against {@code box}.
     */
    public static @Nullable BoxHit interceptBox(@NotNull BoundingBox box, @NotNull Point start, @NotNull Point end) {
        Vec s = Vec.fromPoint(start);
        Vec e = Vec.fromPoint(end);

        Vec[] candidates = {
                onX(s, e, box.minX()),
                onX(s, e, box.maxX()),
                onY(s, e, box.minY()),
                onY(s, e, box.maxY()),
                onZ(s, e, box.minZ()),
                onZ(s, e, box.maxZ())
        };
        BlockFace[] faces = {
                BlockFace.WEST,
                BlockFace.EAST,
                BlockFace.BOTTOM,
                BlockFace.TOP,
                BlockFace.NORTH,
                BlockFace.SOUTH
        };

        if (candidates[0] != null && !box.containsYZ(candidates[0])) candidates[0] = null;
        if (candidates[1] != null && !box.containsYZ(candidates[1])) candidates[1] = null;
        if (candidates[2] != null && !box.containsXZ(candidates[2])) candidates[2] = null;
        if (candidates[3] != null && !box.containsXZ(candidates[3])) candidates[3] = null;
        if (candidates[4] != null && !box.containsXY(candidates[4])) candidates[4] = null;
        if (candidates[5] != null && !box.containsXY(candidates[5])) candidates[5] = null;

        Vec closest = null;
        BlockFace closestFace = BlockFace.TOP;
        double bestDistSq = Double.MAX_VALUE;
        for (int i = 0; i < candidates.length; i++) {
            Vec v = candidates[i];
            if (v == null) continue;
            double d = s.distanceSquared(v);
            if (d < bestDistSq) {
                bestDistSq = d;
                closest = v;
                closestFace = faces[i];
            }
        }
        return closest == null ? null : new BoxHit(box, closest, closestFace);
    }

    public static boolean intersectsBox(@NotNull BoundingBox box, @NotNull Point start, @NotNull Point end) {
        double dx = end.x() - start.x();
        double dy = end.y() - start.y();
        double dz = end.z() - start.z();
        double tMin = 0.0;
        double tMax = 1.0;

        double[] starts = {start.x(), start.y(), start.z()};
        double[] dirs = {dx, dy, dz};
        double[] mins = {box.minX(), box.minY(), box.minZ()};
        double[] maxs = {box.maxX(), box.maxY(), box.maxZ()};

        for (int axis = 0; axis < 3; axis++) {
            if (Math.abs(dirs[axis]) < EPS) {
                if (starts[axis] < mins[axis] || starts[axis] > maxs[axis]) {
                    return false;
                }
                continue;
            }
            double inv = 1.0 / dirs[axis];
            double t1 = (mins[axis] - starts[axis]) * inv;
            double t2 = (maxs[axis] - starts[axis]) * inv;
            if (t1 > t2) {
                double tmp = t1; t1 = t2; t2 = tmp;
            }
            tMin = Math.max(tMin, t1);
            tMax = Math.min(tMax, t2);
            if (tMin > tMax) {
                return false;
            }
        }
        return true;
    }

    /**
     * Performs a ray trace through blocks and entities in {@code instance}.
     */
    public static @Nullable HitResult perform(
            @NotNull Point start,
            @NotNull Point end,
            @NotNull Instance instance,
            @NotNull BoundingBox searchBox,
            @Nullable Predicate<Entity> entityFilter
    ) {
        final HitResult[] best = new HitResult[1];
        final Vec[] clippedEnd = {Vec.fromPoint(end)};

        traverseBlocks(start, end, blockPos -> {
            Block b = instance.getBlock(blockPos);
            if (b.isAir() || b.isLiquid()) {
                return true;
            }
            BoundingBox blockBox = BoundingBox.FULL_BLOCK.translate(blockPos);
            BoxHit boxHit = interceptBox(blockBox, start, clippedEnd[0]);
            if (boxHit != null) {
                best[0] = new BlockHit(boxHit.boundingBox(), boxHit.position(), boxHit.face(), blockPos, b);
                clippedEnd[0] = boxHit.position();
                return false;
            }
            return true;
        });

        Vec startVec = Vec.fromPoint(start);
        Vec endVec = clippedEnd[0];
        BoundingBox sweep = searchBox.translate(start).extend(endVec.sub(startVec)).grow(8.0);
        double bestDistSq = Double.MAX_VALUE;
        for (Entity entity : instance.getEntities()) {
            if (entityFilter != null && !entityFilter.test(entity)) {
                continue;
            }
            BoundingBox entityBox = BoundingBox.ofSize(0.6, 1.8, 0.6).translate(entity.getPosition()).grow(0.3);
            if (!entityBox.intersects(sweep)) {
                continue;
            }
            BoxHit hit = interceptBox(entityBox, start, endVec);
            if (hit != null) {
                double distSq = startVec.distanceSquared(hit.position());
                if (distSq < bestDistSq) {
                    bestDistSq = distSq;
                    best[0] = new EntityHit(entityBox, hit.position(), hit.face(), entity);
                }
            }
        }
        return best[0];
    }

    public static @Nullable BlockHit rayTraceBlock(@NotNull Instance instance, @NotNull Point start, @NotNull Point end) {
        HitResult hit = perform(start, end, instance, BoundingBox.FULL_BLOCK, e -> false);
        return hit instanceof BlockHit bh ? bh : null;
    }

    private static double boundary(double start, double dir) {
        if (dir == 0.0) {
            return Double.POSITIVE_INFINITY;
        }
        if (dir < 0.0) {
            start = -start;
            dir = -dir;
            if (Math.floor(start) == start) {
                return 0.0;
            }
        }
        return (1.0 - (start - Math.floor(start))) / dir;
    }

    private static @Nullable Vec onX(Vec a, Vec b, double x) {
        if (Math.abs(b.x() - a.x()) < EPS) return null;
        double f = (x - a.x()) / (b.x() - a.x());
        if (f < 0.0 || f > 1.0) return null;
        return new Vec(x, a.y() + (b.y() - a.y()) * f, a.z() + (b.z() - a.z()) * f);
    }

    private static @Nullable Vec onY(Vec a, Vec b, double y) {
        if (Math.abs(b.y() - a.y()) < EPS) return null;
        double f = (y - a.y()) / (b.y() - a.y());
        if (f < 0.0 || f > 1.0) return null;
        return new Vec(a.x() + (b.x() - a.x()) * f, y, a.z() + (b.z() - a.z()) * f);
    }

    private static @Nullable Vec onZ(Vec a, Vec b, double z) {
        if (Math.abs(b.z() - a.z()) < EPS) return null;
        double f = (z - a.z()) / (b.z() - a.z());
        if (f < 0.0 || f > 1.0) return null;
        return new Vec(a.x() + (b.x() - a.x()) * f, a.y() + (b.y() - a.y()) * f, z);
    }
}
