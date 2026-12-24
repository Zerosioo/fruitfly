package net.fruitflymc.server.instance.block;

import org.jetbrains.annotations.NotNull;

public enum SaplingType {
    OAK(0, "oak_sapling", "Oak Sapling"),
    SPRUCE(1, "spruce_sapling", "Spruce Sapling"),
    BIRCH(2, "birch_sapling", "Birch Sapling"),
    JUNGLE(3, "jungle_sapling", "Jungle Sapling"),
    ACACIA(4, "acacia_sapling", "Acacia Sapling"),
    DARK_OAK(5, "dark_oak_sapling", "Dark Oak Sapling"),
    CHERRY(6, "cherry_sapling", "Cherry Sapling"),
    PALE_OAK(7, "pale_oak_sapling", "Pale Oak Sapling"),
    POPLAR(8, "poplar_sapling", "Poplar Sapling");

    private final int id;
    private final String bedrockName;
    private final String displayName;

    SaplingType(int id, @NotNull String bedrockName, @NotNull String displayName) {
        this.id = id;
        this.bedrockName = bedrockName;
        this.displayName = displayName;
    }

    public int id() { return id; }
    public @NotNull String bedrockName() { return bedrockName; }
    public @NotNull String displayName() { return displayName; }
}
