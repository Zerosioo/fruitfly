package net.fruitflymc.server.instance.block;

import org.jetbrains.annotations.NotNull;

public enum NetherBricksType {
    NORMAL(0, "nether_brick", "Nether Bricks"),
    RED(1, "red_nether_brick", "Red Nether Bricks"),
    CRACKED(2, "cracked_nether_bricks", "Cracked Nether Bricks"),
    CHISELED(3, "chiseled_nether_bricks", "Chiseled Nether Bricks");

    private final int id;
    private final String bedrockName;
    private final String displayName;

    NetherBricksType(int id, @NotNull String bedrockName, @NotNull String displayName) {
        this.id = id;
        this.bedrockName = bedrockName;
        this.displayName = displayName;
    }

    public int id() { return id; }
    public @NotNull String bedrockName() { return bedrockName; }
    public @NotNull String displayName() { return displayName; }
}
