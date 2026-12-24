package net.fruitflymc.server.entity;

import org.cloudburstmc.protocol.bedrock.data.GameType;
import org.jetbrains.annotations.NotNull;

/**
 * Player game modes mapped to Bedrock {@link GameType}.
 */
public enum GameMode {
    SURVIVAL(0, GameType.SURVIVAL),
    CREATIVE(1, GameType.CREATIVE),
    ADVENTURE(2, GameType.ADVENTURE),
    SPECTATOR(6, GameType.SPECTATOR);

    private final int id;
    private final GameType bedrockGameType;

    GameMode(int id, @NotNull GameType bedrockGameType) {
        this.id = id;
        this.bedrockGameType = bedrockGameType;
    }

    public int id() {
        return id;
    }

    public @NotNull GameType bedrockGameType() {
        return bedrockGameType;
    }

    public static @NotNull GameMode fromId(int id) {
        for (GameMode mode : values()) {
            if (mode.id == id) return mode;
        }
        return SURVIVAL;
    }
}
