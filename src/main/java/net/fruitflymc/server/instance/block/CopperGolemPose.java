package net.fruitflymc.server.instance.block;

import org.jetbrains.annotations.NotNull;

public enum CopperGolemPose {
    STANDING(0, "Standing"),
    SITTING(1, "Sitting"),
    RUNNING(2, "Running"),
    STAR(3, "Star");

    private final int id;
    private final String displayName;

    CopperGolemPose(int id, @NotNull String displayName) {
        this.id = id;
        this.displayName = displayName;
    }

    public int id() { return id; }
    public @NotNull String displayName() { return displayName; }

    public @NotNull CopperGolemPose next() {
        CopperGolemPose[] all = values();
        return all[(ordinal() + 1) % all.length];
    }
}
