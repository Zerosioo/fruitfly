package net.fruitflymc.server.instance.block;

import org.jetbrains.annotations.NotNull;

public enum FroglightType {
    PEARLESCENT(0, "pearlescent", "Pearlescent Froglight"),
    VERDANT(1, "verdant", "Verdant Froglight"),
    OCHRE(2, "ochre", "Ochre Froglight");

    private final int id;
    private final String bedrockName;
    private final String displayName;

    FroglightType(int id, @NotNull String bedrockName, @NotNull String displayName) {
        this.id = id;
        this.bedrockName = bedrockName;
        this.displayName = displayName;
    }

    public int id() { return id; }
    public @NotNull String bedrockName() { return bedrockName; }
    public @NotNull String displayName() { return displayName; }
}
