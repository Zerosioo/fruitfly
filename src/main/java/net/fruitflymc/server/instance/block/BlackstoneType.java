package net.fruitflymc.server.instance.block;

import org.jetbrains.annotations.NotNull;

public enum BlackstoneType {
    NORMAL(0, "blackstone", "Blackstone"),
    GILDED(1, "gilded_blackstone", "Gilded Blackstone"),
    POLISHED(2, "polished_blackstone", "Polished Blackstone"),
    CHISELED_POLISHED(3, "chiseled_polished_blackstone", "Chiseled Polished Blackstone");

    private final int id;
    private final String bedrockName;
    private final String displayName;

    BlackstoneType(int id, @NotNull String bedrockName, @NotNull String displayName) {
        this.id = id;
        this.bedrockName = bedrockName;
        this.displayName = displayName;
    }

    public int id() { return id; }
    public @NotNull String bedrockName() { return bedrockName; }
    public @NotNull String displayName() { return displayName; }
}
