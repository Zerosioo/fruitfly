package net.fruitflymc.server.coordinate;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

/**
 * Represents an immutable 3D position with yaw and pitch rotation.
 *.
 */
public record Pos(double x, double y, double z, float yaw, float pitch) implements Point {

    public static final Pos ZERO = new Pos(0, 0, 0, 0f, 0f);

    public Pos(double x, double y, double z) {
        this(x, y, z, 0f, 0f);
    }

    public Pos(@NotNull Point point) {
        this(point.x(), point.y(), point.z(),
                point instanceof Pos p ? p.yaw() : 0f,
                point instanceof Pos p ? p.pitch() : 0f);
    }

    @Override
    @Contract(pure = true)
    public @NotNull Pos withX(double x) {
        return new Pos(x, y, z, yaw, pitch);
    }

    @Override
    @Contract(pure = true)
    public @NotNull Pos withY(double y) {
        return new Pos(x, y, z, yaw, pitch);
    }

    @Override
    @Contract(pure = true)
    public @NotNull Pos withZ(double z) {
        return new Pos(x, y, z, yaw, pitch);
    }

    @Contract(pure = true)
    public @NotNull Pos withYaw(float yaw) {
        return new Pos(x, y, z, yaw, pitch);
    }

    @Contract(pure = true)
    public @NotNull Pos withPitch(float pitch) {
        return new Pos(x, y, z, yaw, pitch);
    }

    @Contract(pure = true)
    public @NotNull Pos withView(float yaw, float pitch) {
        return new Pos(x, y, z, yaw, pitch);
    }

    @Contract(pure = true)
    public @NotNull Pos withCoord(double x, double y, double z) {
        return new Pos(x, y, z, yaw, pitch);
    }

    @Contract(pure = true)
    public @NotNull Pos withCoord(@NotNull Point point) {
        return new Pos(point.x(), point.y(), point.z(), yaw, pitch);
    }

    @Override
    @Contract(pure = true)
    public @NotNull Pos add(double x, double y, double z) {
        return new Pos(this.x + x, this.y + y, this.z + z, yaw, pitch);
    }

    @Override
    @Contract(pure = true)
    public @NotNull Pos add(@NotNull Point point) {
        return add(point.x(), point.y(), point.z());
    }

    @Override
    @Contract(pure = true)
    public @NotNull Pos add(double value) {
        return add(value, value, value);
    }

    @Override
    @Contract(pure = true)
    public @NotNull Pos sub(double x, double y, double z) {
        return new Pos(this.x - x, this.y - y, this.z - z, yaw, pitch);
    }

    @Override
    @Contract(pure = true)
    public @NotNull Pos sub(@NotNull Point point) {
        return sub(point.x(), point.y(), point.z());
    }

    @Override
    @Contract(pure = true)
    public @NotNull Pos sub(double value) {
        return sub(value, value, value);
    }

    @Override
    @Contract(pure = true)
    public @NotNull Pos mul(double x, double y, double z) {
        return new Pos(this.x * x, this.y * y, this.z * z, yaw, pitch);
    }

    @Override
    @Contract(pure = true)
    public @NotNull Pos mul(double factor) {
        return mul(factor, factor, factor);
    }

    @Override
    @Contract(pure = true)
    public @NotNull Pos div(double x, double y, double z) {
        return new Pos(this.x / x, this.y / y, this.z / z, yaw, pitch);
    }

    @Override
    @Contract(pure = true)
    public @NotNull Pos div(double divisor) {
        return div(divisor, divisor, divisor);
    }

    /**
     * Returns the normalized look direction vector from this position's yaw and pitch.
     */
    public @NotNull Vec direction() {
        double rotX = Math.toRadians(yaw);
        double rotY = Math.toRadians(pitch);
        double xz = Math.cos(rotY);
        return new Vec(
                -xz * Math.sin(rotX),
                -Math.sin(rotY),
                xz * Math.cos(rotX)
        );
    }

    public boolean sameView(@NotNull Pos other) {
        return Float.compare(yaw, other.yaw) == 0 && Float.compare(pitch, other.pitch) == 0;
    }

    public boolean samePoint(@NotNull Point other) {
        return Double.compare(x, other.x()) == 0
                && Double.compare(y, other.y()) == 0
                && Double.compare(z, other.z()) == 0;
    }
}
