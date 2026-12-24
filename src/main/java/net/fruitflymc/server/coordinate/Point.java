package net.fruitflymc.server.coordinate;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

/**
 * Represents a 3D coordinate point in a world or instance.
 * API.
 */
public sealed interface Point permits Pos, Vec {

    double x();

    double y();

    double z();

    default int blockX() {
        return (int) Math.floor(x());
    }

    default int blockY() {
        return (int) Math.floor(y());
    }

    default int blockZ() {
        return (int) Math.floor(z());
    }

    default int chunkX() {
        return blockX() >> 4;
    }

    default int chunkZ() {
        return blockZ() >> 4;
    }

    default int sectionY() {
        return blockY() >> 4;
    }

    @Contract(pure = true)
    @NotNull Point withX(double x);

    @Contract(pure = true)
    @NotNull Point withY(double y);

    @Contract(pure = true)
    @NotNull Point withZ(double z);

    @Contract(pure = true)
    @NotNull Point add(double x, double y, double z);

    @Contract(pure = true)
    default @NotNull Point add(@NotNull Point point) {
        return add(point.x(), point.y(), point.z());
    }

    @Contract(pure = true)
    default @NotNull Point add(double value) {
        return add(value, value, value);
    }

    @Contract(pure = true)
    @NotNull Point sub(double x, double y, double z);

    @Contract(pure = true)
    default @NotNull Point sub(@NotNull Point point) {
        return sub(point.x(), point.y(), point.z());
    }

    @Contract(pure = true)
    default @NotNull Point sub(double value) {
        return sub(value, value, value);
    }

    @Contract(pure = true)
    @NotNull Point mul(double x, double y, double z);

    @Contract(pure = true)
    default @NotNull Point mul(double factor) {
        return mul(factor, factor, factor);
    }

    @Contract(pure = true)
    @NotNull Point div(double x, double y, double z);

    @Contract(pure = true)
    default @NotNull Point div(double divisor) {
        return div(divisor, divisor, divisor);
    }

    default double distanceSquared(@NotNull Point other) {
        double dx = x() - other.x();
        double dy = y() - other.y();
        double dz = z() - other.z();
        return dx * dx + dy * dy + dz * dz;
    }

    default double distance(@NotNull Point other) {
        return Math.sqrt(distanceSquared(other));
    }

    default boolean sameBlock(@NotNull Point other) {
        return blockX() == other.blockX()
                && blockY() == other.blockY()
                && blockZ() == other.blockZ();
    }

    default boolean sameChunk(@NotNull Point other) {
        return chunkX() == other.chunkX() && chunkZ() == other.chunkZ();
    }

    default boolean isZero() {
        return x() == 0 && y() == 0 && z() == 0;
    }

    default @NotNull Vec asVec() {
        return this instanceof Vec vec ? vec : new Vec(x(), y(), z());
    }

    default @NotNull Pos asPos() {
        return this instanceof Pos pos ? pos : new Pos(x(), y(), z());
    }
}
