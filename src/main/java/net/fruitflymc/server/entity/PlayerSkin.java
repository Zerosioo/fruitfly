package net.fruitflymc.server.entity;

import org.jetbrains.annotations.NotNull;

/**
 * Represents a Bedrock player's skin image and geometry data.
 */
public record PlayerSkin(
        @NotNull String skinId,
        int width,
        int height,
        byte @NotNull [] skinData,
        @NotNull String geometryName,
        @NotNull String geometryData,
        boolean slim
) {
    public static final PlayerSkin EMPTY = new PlayerSkin("Standard_Steve", 64, 64, new byte[64 * 64 * 4], "", "", false);

    public PlayerSkin {
        skinData = skinData.clone();
    }

    @Override
    public byte @NotNull [] skinData() {
        return skinData.clone();
    }
}
