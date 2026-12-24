package net.fruitflymc.server.instance.block;

import org.jetbrains.annotations.NotNull;

public enum DoubleTallGrassType {
    TALL_GRASS(0, "tall_grass", "Tall Grass"),
    LARGE_FERN(1, "large_fern", "Large Fern");

    private final int id;
    private final String bedrockName;
    private final String displayName;

    DoubleTallGrassType(int id, @NotNull String bedrockName, @NotNull String displayName) {
        this.id = id;
        this.bedrockName = bedrockName;
        this.displayName = displayName;
    }

    public int id() { return id; }
    public @NotNull String bedrockName() { return bedrockName; }
    public @NotNull String displayName() { return displayName; }
}
