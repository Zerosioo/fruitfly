package net.fruitflymc.server.instance.block;

import org.jetbrains.annotations.NotNull;

public enum DeepslateType {
    NORMAL(0, "deepslate", "Deepslate"),
    COBBLED(1, "cobbled_deepslate", "Cobbled Deepslate"),
    POLISHED(2, "polished_deepslate", "Polished Deepslate"),
    CHISELED(3, "chiseled_deepslate", "Chiseled Deepslate");

    private final int id;
    private final String bedrockName;
    private final String displayName;

    DeepslateType(int id, @NotNull String bedrockName, @NotNull String displayName) {
        this.id = id;
        this.bedrockName = bedrockName;
        this.displayName = displayName;
    }

    public int id() { return id; }
    public @NotNull String bedrockName() { return bedrockName; }
    public @NotNull String displayName() { return displayName; }
}
