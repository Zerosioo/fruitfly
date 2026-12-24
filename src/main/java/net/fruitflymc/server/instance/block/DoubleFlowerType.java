package net.fruitflymc.server.instance.block;

import org.jetbrains.annotations.NotNull;

public enum DoubleFlowerType {
    SUNFLOWER(0, "sunflower", "Sunflower"),
    LILAC(1, "lilac", "Lilac"),
    ROSE_BUSH(2, "rose_bush", "Rose Bush"),
    PEONY(3, "peony", "Peony");

    private final int id;
    private final String bedrockName;
    private final String displayName;

    DoubleFlowerType(int id, @NotNull String bedrockName, @NotNull String displayName) {
        this.id = id;
        this.bedrockName = bedrockName;
        this.displayName = displayName;
    }

    public int id() { return id; }
    public @NotNull String bedrockName() { return bedrockName; }
    public @NotNull String displayName() { return displayName; }
}
