package net.fruitflymc.server.instance.block;

import org.jetbrains.annotations.NotNull;

public enum BambooLeafSize {
    NO_LEAVES(0, "no_leaves", "No Leaves"),
    SMALL_LEAVES(1, "small_leaves", "Small Leaves"),
    LARGE_LEAVES(2, "large_leaves", "Large Leaves");

    private final int id;
    private final String bedrockName;
    private final String displayName;

    BambooLeafSize(int id, @NotNull String bedrockName, @NotNull String displayName) {
        this.id = id;
        this.bedrockName = bedrockName;
        this.displayName = displayName;
    }

    public int id() { return id; }
    public @NotNull String bedrockName() { return bedrockName; }
    public @NotNull String displayName() { return displayName; }
}
