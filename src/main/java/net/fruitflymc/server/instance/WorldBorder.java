package net.fruitflymc.server.instance;

import net.fruitflymc.server.coordinate.Point;
import net.fruitflymc.server.coordinate.Vec;
import org.jetbrains.annotations.NotNull;

/**
 * Defines a square world border around a center coordinate.
 */
public final class WorldBorder {

    private double centerX;
    private double centerZ;
    private double diameter;

    public WorldBorder(double centerX, double centerZ, double diameter) {
        this.centerX = centerX;
        this.centerZ = centerZ;
        this.diameter = diameter;
    }

    public WorldBorder() {
        this(0, 0, 60_000_000);
    }

    public @NotNull Point center() {
        return new Vec(centerX, 0, centerZ);
    }

    public void setCenter(double x, double z) {
        this.centerX = x;
        this.centerZ = z;
    }

    public double diameter() {
        return diameter;
    }

    public void setDiameter(double diameter) {
        this.diameter = Math.max(1.0, diameter);
    }

    public boolean isInside(@NotNull Point point) {
        double half = diameter / 2.0;
        return Math.abs(point.x() - centerX) <= half && Math.abs(point.z() - centerZ) <= half;
    }
}
