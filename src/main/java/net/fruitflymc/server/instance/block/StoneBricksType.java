package net.fruitflymc.server.instance.block;

import org.jetbrains.annotations.NotNull;

public enum StoneBricksType {
    NORMAL(0, "stone_bricks", "Stone Bricks"),
    MOSSY(1, "mossy_stone_bricks", "Mossy Stone Bricks"),
    CRACKED(2, "cracked_stone_bricks", "Cracked Stone Bricks"),
    CHISELED(3, "chiseled_stone_bricks", "Chiseled Stone Bricks");

    private final int id;
    private final String bedrockName;
    private final String displayName;

    StoneBricksType(int id, @NotNull String bedrockName, @NotNull String displayName) {
        this.id = id;
        this.bedrockName = bedrockName;
        this.displayName = displayName;
    }

    public int id() { return id; }
    public @NotNull String bedrockName() { return bedrockName; }
    public @NotNull String displayName() { return displayName; }
}
