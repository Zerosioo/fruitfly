package net.fruitflymc.server.instance.block;

import org.jetbrains.annotations.NotNull;

public enum LeavesType {
    OAK(0, "oak_leaves", "Oak Leaves"),
    SPRUCE(1, "spruce_leaves", "Spruce Leaves"),
    BIRCH(2, "birch_leaves", "Birch Leaves"),
    JUNGLE(3, "jungle_leaves", "Jungle Leaves"),
    ACACIA(4, "acacia_leaves", "Acacia Leaves"),
    DARK_OAK(5, "dark_oak_leaves", "Dark Oak Leaves"),
    MANGROVE(6, "mangrove_leaves", "Mangrove Leaves"),
    CHERRY(7, "cherry_leaves", "Cherry Leaves"),
    PALE_OAK(8, "pale_oak_leaves", "Pale Oak Leaves"),
    AZALEA(9, "azalea_leaves", "Azalea Leaves"),
    FLOWERING_AZALEA(10, "azalea_leaves_flowered", "Flowering Azalea Leaves"),
    ORANGE_POPLAR(11, "orange_poplar_leaves", "Orange Poplar Leaves"),
    RED_POPLAR(12, "red_poplar_leaves", "Red Poplar Leaves"),
    YELLOW_POPLAR(13, "yellow_poplar_leaves", "Yellow Poplar Leaves");

    private final int id;
    private final String bedrockName;
    private final String displayName;

    LeavesType(int id, @NotNull String bedrockName, @NotNull String displayName) {
        this.id = id;
        this.bedrockName = bedrockName;
        this.displayName = displayName;
    }

    public int id() { return id; }
    public @NotNull String bedrockName() { return bedrockName; }
    public @NotNull String displayName() { return displayName; }
}
