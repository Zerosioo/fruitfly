package net.fruitflymc.server.instance.block;

import org.jetbrains.annotations.NotNull;

/**
 * Ore host rock type.
 */
public enum OreType {
    STONE(0, "stone", "", "Stone"),
    DEEPSLATE(1, "deepslate", "deepslate_", "Deepslate");

    private final int id;
    private final String bedrockName;
    private final String prefix;
    private final String displayName;

    OreType(int id, @NotNull String bedrockName, @NotNull String prefix, @NotNull String displayName) {
        this.id = id;
        this.bedrockName = bedrockName;
        this.prefix = prefix;
        this.displayName = displayName;
    }

    public int id() { return id; }
    public @NotNull String bedrockName() { return bedrockName; }
    public @NotNull String prefix() { return prefix; }
    public @NotNull String displayName() { return displayName; }
}
