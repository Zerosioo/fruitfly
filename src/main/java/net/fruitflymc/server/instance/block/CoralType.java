package net.fruitflymc.server.instance.block;

import org.jetbrains.annotations.NotNull;

public enum CoralType {
    TUBE(0, "tube", "Tube Coral"),
    BRAIN(1, "brain", "Brain Coral"),
    BUBBLE(2, "bubble", "Bubble Coral"),
    FIRE(3, "fire", "Fire Coral"),
    HORN(4, "horn", "Horn Coral");

    private final int id;
    private final String bedrockName;
    private final String displayName;

    CoralType(int id, @NotNull String bedrockName, @NotNull String displayName) {
        this.id = id;
        this.bedrockName = bedrockName;
        this.displayName = displayName;
    }

    public int id() { return id; }
    public @NotNull String bedrockName() { return bedrockName; }
    public @NotNull String displayName() { return displayName; }
}
