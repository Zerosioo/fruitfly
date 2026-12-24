package net.fruitflymc.server.instance.block;

import org.jetbrains.annotations.NotNull;

/**
 * Copper variant types.
 */
public enum CopperType {
    NORMAL(0, "default", "Copper"),
    CUT(1, "cut", "Cut Copper"),
    CHISELED(2, "chiseled", "Chiseled Copper");

    private final int id;
    private final String bedrockName;
    private final String displayName;

    CopperType(int id, @NotNull String bedrockName, @NotNull String displayName) {
        this.id = id;
        this.bedrockName = bedrockName;
        this.displayName = displayName;
    }

    public int id() { return id; }
    public @NotNull String bedrockName() { return bedrockName; }
    public @NotNull String displayName() { return displayName; }
}
