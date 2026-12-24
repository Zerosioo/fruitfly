package net.fruitflymc.server.instance.block;

import org.jetbrains.annotations.NotNull;

public enum SkullType {
    SKELETON(0, "skeleton_skull", "Skeleton Skull"),
    WITHER_SKELETON(1, "wither_skeleton_skull", "Wither Skeleton Skull"),
    ZOMBIE(2, "zombie_head", "Zombie Head"),
    PLAYER(3, "player_head", "Player Head"),
    CREEPER(4, "creeper_head", "Creeper Head"),
    DRAGON(5, "dragon_head", "Dragon Head"),
    PIGLIN(6, "piglin_head", "Piglin Head");

    private final int id;
    private final String bedrockName;
    private final String displayName;

    SkullType(int id, @NotNull String bedrockName, @NotNull String displayName) {
        this.id = id;
        this.bedrockName = bedrockName;
        this.displayName = displayName;
    }

    public int id() { return id; }
    public @NotNull String bedrockName() { return bedrockName; }
    public @NotNull String displayName() { return displayName; }

    public static @NotNull SkullType fromId(int id) {
        SkullType[] v = values();
        return (id >= 0 && id < v.length) ? v[id] : SKELETON;
    }
}
