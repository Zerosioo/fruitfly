package net.fruitflymc.server.instance.block;

import org.jetbrains.annotations.NotNull;

public enum FireType {
    NORMAL(0, "fire", "Fire", 15),
    SOUL(1, "soul_fire", "Soul Fire", 10);

    private final int id;
    private final String bedrockName;
    private final String displayName;
    private final int lightEmission;

    FireType(int id, @NotNull String bedrockName, @NotNull String displayName, int lightEmission) {
        this.id = id;
        this.bedrockName = bedrockName;
        this.displayName = displayName;
        this.lightEmission = lightEmission;
    }

    public int id() { return id; }
    public @NotNull String bedrockName() { return bedrockName; }
    public @NotNull String displayName() { return displayName; }
    public int lightEmission() { return lightEmission; }
}
