package net.fruitflymc.server.instance.block;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public enum AnvilType {
    UNDAMAGED(0, "anvil", "Anvil"),
    SLIGHTLY_DAMAGED(1, "chipped_anvil", "Chipped Anvil"),
    VERY_DAMAGED(2, "damaged_anvil", "Damaged Anvil");

    private final int id;
    private final String bedrockName;
    private final String displayName;

    AnvilType(int id, @NotNull String bedrockName, @NotNull String displayName) {
        this.id = id;
        this.bedrockName = bedrockName;
        this.displayName = displayName;
    }

    public int id() { return id; }
    public @NotNull String bedrockName() { return bedrockName; }
    public @NotNull String displayName() { return displayName; }

    public @Nullable AnvilType damage() {
        return switch (this) {
            case UNDAMAGED -> SLIGHTLY_DAMAGED;
            case SLIGHTLY_DAMAGED -> VERY_DAMAGED;
            case VERY_DAMAGED -> null;
        };
    }
}
