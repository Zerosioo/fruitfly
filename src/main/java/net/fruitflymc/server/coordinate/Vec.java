package net.fruitflymc.server.coordinate;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

/**
 * An immutable 3D vector/coordinate without rotation.
 */
public record Vec(double x, double y, double z) implements Point {

    public static final Vec ZERO = new Vec(0, 0, 0);
    public static final Vec ONE = new Vec(1, 1, 1);

    public Vec(double value) {
        this(value, value, value);
    }

    public static @NotNull Vec fromPoint(@NotNull Point point) {
        if (point instanceof Vec v) {
            return v;
        }
        return new Vec(point.x(), point.y(), point.z());
    }

    @Override
    @Contract(pure = true)
    public @NotNull Vec withX(double x) {
        return new Vec(x, y, z);
    }

    @Override
    @Contract(pure = true)
    public @NotNull Vec withY(double y) {
        return new Vec(x, y, z);
    }

    @Override
    @Contract(pure = true)
    public @NotNull Vec withZ(double z) {
        return new Vec(x, y, z);
    }

    @Override
    @Contract(pure = true)
    public @NotNull Vec add(double x, double y, double z) {
        return new Vec(this.x + x, this.y + y, this.z + z);
    }

    @Override
    @Contract(pure = true)
    public @NotNull Vec add(@NotNull Point point) {
        return add(point.x(), point.y(), point.z());
    }

    @Override
    @Contract(pure = true)
    public @NotNull Vec add(double value) {
        return add(value, value, value);
    }

    @Override
    @Contract(pure = true)
    public @NotNull Vec sub(double x, double y, double z) {
        return new Vec(this.x - x, this.y - y, this.z - z);
    }

    @Override
    @Contract(pure = true)
    public @NotNull Vec sub(@NotNull Point point) {
        return sub(point.x(), point.y(), point.z());
    }

    @Override
    @Contract(pure = true)
    public @NotNull Vec sub(double value) {
        return sub(value, value, value);
    }

    @Override
    @Contract(pure = true)
    public @NotNull Vec mul(double x, double y, double z) {
        return new Vec(this.x * x, this.y * y, this.z * z);
    }

    @Override
    @Contract(pure = true)
    public @NotNull Vec mul(double factor) {
        return mul(factor, factor, factor);
    }

    @Override
    @Contract(pure = true)
    public @NotNull Vec div(double x, double y, double z) {
        return new Vec(this.x / x, this.y / y, this.z / z);
    }

    @Override
    @Contract(pure = true)
    public @NotNull Vec div(double divisor) {
        return div(divisor, divisor, divisor);
    }

    public double lengthSquared() {
        return x * x + y * y + z * z;
    }

    public double length() {
        return Math.sqrt(lengthSquared());
    }

    @Contract(pure = true)
    public @NotNull Vec normalize() {
        double len = length();
        return len == 0 ? ZERO : div(len);
    }

    public double dot(@NotNull Point other) {
        return x * other.x() + y * other.y() + z * other.z();
    }

    @Contract(pure = true)
    public @NotNull Vec cross(@NotNull Point other) {
        return new Vec(
                y * other.z() - z * other.y(),
                z * other.x() - x * other.z(),
                x * other.y() - y * other.x()
        );
    }

    @Contract(pure = true)
    public @NotNull Vec neg() {
        return new Vec(-x, -y, -z);
    }
}
