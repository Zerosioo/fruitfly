package net.fruitflymc.server.instance.block;

import org.jetbrains.annotations.NotNull;

public enum WallConnectionType {
    NONE("none"),
    SHORT("short"),
    TALL("tall");

    private final String bedrockName;

    WallConnectionType(@NotNull String bedrockName) {
        this.bedrockName = bedrockName;
    }

    public @NotNull String bedrockName() { return bedrockName; }
}
