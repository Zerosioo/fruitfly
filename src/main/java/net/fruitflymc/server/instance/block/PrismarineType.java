package net.fruitflymc.server.instance.block;

import org.jetbrains.annotations.NotNull;

public enum PrismarineType {
    NORMAL(0, "prismarine", "Prismarine"),
    DARK(1, "dark_prismarine", "Dark Prismarine"),
    BRICKS(2, "prismarine_bricks", "Prismarine Bricks");

    private final int id;
    private final String bedrockName;
    private final String displayName;

    PrismarineType(int id, @NotNull String bedrockName, @NotNull String displayName) {
        this.id = id;
        this.bedrockName = bedrockName;
        this.displayName = displayName;
    }

    public int id() { return id; }
    public @NotNull String bedrockName() { return bedrockName; }
    public @NotNull String displayName() { return displayName; }
}
