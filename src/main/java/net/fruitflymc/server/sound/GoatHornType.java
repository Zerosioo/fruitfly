package net.fruitflymc.server.sound;

import org.jetbrains.annotations.NotNull;

/**
 * Goat horn variants.
 */
public enum GoatHornType {
    PONDER(0, "Ponder"),
    SING(1, "Sing"),
    SEEK(2, "Seek"),
    FEEL(3, "Feel"),
    ADMIRE(4, "Admire"),
    CALL(5, "Call"),
    YEARN(6, "Yearn"),
    DREAM(7, "Dream");

    private final int id;
    private final String displayName;

    GoatHornType(int id, @NotNull String displayName) {
        this.id = id;
        this.displayName = displayName;
    }

    public int id() {
        return id;
    }

    public @NotNull String displayName() {
        return displayName;
    }
}
