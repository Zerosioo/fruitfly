package net.fruitflymc.server.instance.block;

import org.jetbrains.annotations.NotNull;

public enum SandstoneType {
    NORMAL(0, "default", "Sandstone"),
    CUT(1, "cut", "Cut Sandstone"),
    CHISELED(2, "chiseled", "Chiseled Sandstone"),
    SMOOTH(3, "smooth", "Smooth Sandstone");

    private final int id;
    private final String bedrockName;
    private final String displayName;

    SandstoneType(int id, @NotNull String bedrockName, @NotNull String displayName) {
        this.id = id;
        this.bedrockName = bedrockName;
        this.displayName = displayName;
    }

    public int id() { return id; }
    public @NotNull String bedrockName() { return bedrockName; }
    public @NotNull String displayName() { return displayName; }
}
