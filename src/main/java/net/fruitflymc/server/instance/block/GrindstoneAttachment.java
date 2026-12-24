package net.fruitflymc.server.instance.block;

import org.jetbrains.annotations.NotNull;

public enum GrindstoneAttachment {
    STANDING(0, "standing", "Standing"),
    HANGING(1, "hanging", "Hanging"),
    WALL(2, "side", "Wall");

    private final int id;
    private final String bedrockName;
    private final String displayName;

    GrindstoneAttachment(int id, @NotNull String bedrockName, @NotNull String displayName) {
        this.id = id;
        this.bedrockName = bedrockName;
        this.displayName = displayName;
    }

    public int id() { return id; }
    public @NotNull String bedrockName() { return bedrockName; }
    public @NotNull String displayName() { return displayName; }
}
