package net.fruitflymc.server.item;

import org.jetbrains.annotations.NotNull;

public enum FireworkShape {
    SMALL_SPHERE(0, "small_sphere", "Small Sphere"),
    HUGE_SPHERE(1, "huge_sphere", "Huge Sphere"),
    STAR(2, "star", "Star"),
    CREEPER_HEAD(3, "creeper_head", "Creeper Head"),
    BURST(4, "burst", "Burst");

    private final int id;
    private final String bedrockName;
    private final String displayName;

    FireworkShape(int id, @NotNull String bedrockName, @NotNull String displayName) {
        this.id = id;
        this.bedrockName = bedrockName;
        this.displayName = displayName;
    }

    public int id() { return id; }
    public @NotNull String bedrockName() { return bedrockName; }
    public @NotNull String displayName() { return displayName; }

    public static @NotNull FireworkShape fromId(int id) {
        FireworkShape[] all = values();
        return (id >= 0 && id < all.length) ? all[id] : SMALL_SPHERE;
    }
}
