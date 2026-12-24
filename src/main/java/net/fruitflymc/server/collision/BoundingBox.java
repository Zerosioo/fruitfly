package net.fruitflymc.server.collision;

import net.fruitflymc.server.coordinate.Point;
import net.fruitflymc.server.coordinate.Vec;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Axis-aligned bounding box (AABB).
 */
public record BoundingBox(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {

    public static final BoundingBox FULL_BLOCK = new BoundingBox(0, 0, 0, 1, 1, 1);

    public BoundingBox {
        if (minX > maxX) {
            double t = minX; minX = maxX; maxX = t;
        }
        if (minY > maxY) {
            double t = minY; minY = maxY; maxY = t;
        }
        if (minZ > maxZ) {
            double t = minZ; minZ = maxZ; maxZ = t;
        }
    }

    public static @NotNull BoundingBox of(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        return new BoundingBox(minX, minY, minZ, maxX, maxY, maxZ);
    }

    public static @NotNull BoundingBox ofSize(double width, double height, double depth) {
        double hw = width / 2.0;
        double hd = depth / 2.0;
        return new BoundingBox(-hw, 0, -hd, hw, height, hd);
    }

    public @NotNull Vec min() {
        return new Vec(minX, minY, minZ);
    }

    public @NotNull Vec max() {
        return new Vec(maxX, maxY, maxZ);
    }

    public double width() {
        return maxX - minX;
    }

    public double height() {
        return maxY - minY;
    }

    public double depth() {
        return maxZ - minZ;
    }

    public double volume() {
        return width() * height() * depth();
    }

    public @NotNull BoundingBox translate(double x, double y, double z) {
        return new BoundingBox(minX + x, minY + y, minZ + z, maxX + x, maxY + y, maxZ + z);
    }

    public @NotNull BoundingBox translate(@NotNull Point offset) {
        return translate(offset.x(), offset.y(), offset.z());
    }

    public @NotNull BoundingBox grow(double amount) {
        return grow(amount, amount, amount);
    }

    public @NotNull BoundingBox grow(double x, double y, double z) {
        return new BoundingBox(minX - x, minY - y, minZ - z, maxX + x, maxY + y, maxZ + z);
    }

    public @NotNull BoundingBox extend(@NotNull Point delta) {
        return new BoundingBox(
                delta.x() < 0 ? minX + delta.x() : minX,
                delta.y() < 0 ? minY + delta.y() : minY,
                delta.z() < 0 ? minZ + delta.z() : minZ,
                delta.x() > 0 ? maxX + delta.x() : maxX,
                delta.y() > 0 ? maxY + delta.y() : maxY,
                delta.z() > 0 ? maxZ + delta.z() : maxZ
        );
    }

    public boolean contains(@NotNull Point point) {
        return point.x() >= minX && point.x() <= maxX
                && point.y() >= minY && point.y() <= maxY
                && point.z() >= minZ && point.z() <= maxZ;
    }

    public boolean containsYZ(@NotNull Point point) {
        return point.y() >= minY && point.y() <= maxY && point.z() >= minZ && point.z() <= maxZ;
    }

    public boolean containsXZ(@NotNull Point point) {
        return point.x() >= minX && point.x() <= maxX && point.z() >= minZ && point.z() <= maxZ;
    }

    public boolean containsXY(@NotNull Point point) {
        return point.x() >= minX && point.x() <= maxX && point.y() >= minY && point.y() <= maxY;
    }

    public boolean intersects(@NotNull BoundingBox other) {
        return maxX > other.minX && minX < other.maxX
                && maxY > other.minY && minY < other.maxY
                && maxZ > other.minZ && minZ < other.maxZ;
    }

    public double xOffset(@NotNull BoundingBox nearby, double deltaX) {
        if (maxY <= nearby.minY || minY >= nearby.maxY || maxZ <= nearby.minZ || minZ >= nearby.maxZ) {
            return deltaX;
        }
        if (deltaX > 0 && maxX <= nearby.minX) {
            return Math.min(deltaX, nearby.minX - maxX);
        }
        if (deltaX < 0 && minX >= nearby.maxX) {
            return Math.max(deltaX, nearby.maxX - minX);
        }
        return deltaX;
    }

    public double yOffset(@NotNull BoundingBox nearby, double deltaY) {
        if (maxX <= nearby.minX || minX >= nearby.maxX || maxZ <= nearby.minZ || minZ >= nearby.maxZ) {
            return deltaY;
        }
        if (deltaY > 0 && maxY <= nearby.minY) {
            return Math.min(deltaY, nearby.minY - maxY);
        }
        if (deltaY < 0 && minY >= nearby.maxY) {
            return Math.max(deltaY, nearby.maxY - minY);
        }
        return deltaY;
    }

    public double zOffset(@NotNull BoundingBox nearby, double deltaZ) {
        if (maxX <= nearby.minX || minX >= nearby.maxX || maxY <= nearby.minY || minY >= nearby.maxY) {
            return deltaZ;
        }
        if (deltaZ > 0 && maxZ <= nearby.minZ) {
            return Math.min(deltaZ, nearby.minZ - maxZ);
        }
        if (deltaZ < 0 && minZ >= nearby.maxZ) {
            return Math.max(deltaZ, nearby.maxZ - minZ);
        }
        return deltaZ;
    }

    public @NotNull List<Vec> corners() {
        return List.of(
                new Vec(minX, minY, minZ),
                new Vec(maxX, maxY, maxZ),
                new Vec(minX, minY, maxZ),
                new Vec(minX, maxY, minZ),
                new Vec(minX, maxY, maxZ),
                new Vec(maxX, maxY, minZ),
                new Vec(maxX, minY, maxZ),
                new Vec(maxX, minY, minZ)
        );
    }
}
