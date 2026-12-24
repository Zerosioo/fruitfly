package net.fruitflymc.server.world;

import org.jetbrains.annotations.NotNull;

/**
 * World difficulty levels affecting hunger, starvation, mob damage, and fire spread,
 *.
 */
public enum Difficulty {
    PEACEFUL(0, true, 20.0, 0),
    EASY(1, false, 10.0, 7),
    NORMAL(2, false, 2.0, 14),
    HARD(3, false, -1.0, 21);

    private final int id;
    private final boolean foodRegenerates;
    private final double starvationHealthLimit;
    private final int fireSpreadIncrease;

    Difficulty(int id, boolean foodRegenerates, double starvationHealthLimit, int fireSpreadIncrease) {
        this.id = id;
        this.foodRegenerates = foodRegenerates;
        this.starvationHealthLimit = starvationHealthLimit;
        this.fireSpreadIncrease = fireSpreadIncrease;
    }

    public int id() {
        return id;
    }

    public boolean foodRegenerates() {
        return foodRegenerates;
    }

    public double starvationHealthLimit() {
        return starvationHealthLimit;
    }

    public int fireSpreadIncrease() {
        return fireSpreadIncrease;
    }

    public static @NotNull Difficulty fromId(int id) {
        for (Difficulty d : values()) {
            if (d.id == id) {
                return d;
            }
        }
        return NORMAL;
    }
}
