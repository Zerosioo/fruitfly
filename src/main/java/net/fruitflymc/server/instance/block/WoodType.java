package net.fruitflymc.server.instance.block;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/**
 * Wood material variants.
 */
public enum WoodType {
    OAK(0, "oak", "Oak Wood", true, LeavesType.OAK),
    SPRUCE(1, "spruce", "Spruce Wood", true, LeavesType.SPRUCE),
    BIRCH(2, "birch", "Birch Wood", true, LeavesType.BIRCH),
    JUNGLE(3, "jungle", "Jungle Wood", true, LeavesType.JUNGLE),
    ACACIA(4, "acacia", "Acacia Wood", true, LeavesType.ACACIA),
    DARK_OAK(5, "dark_oak", "Dark Oak Wood", true, LeavesType.DARK_OAK),
    CRIMSON(6, "crimson", "Crimson Wood", false, null),
    WARPED(7, "warped", "Warped Wood", false, null),
    MANGROVE(8, "mangrove", "Mangrove Wood", true, LeavesType.MANGROVE),
    CHERRY(9, "cherry", "Cherry Wood", true, LeavesType.CHERRY),
    PALE_OAK(10, "pale_oak", "Pale Oak Wood", true, LeavesType.PALE_OAK),
    BAMBOO(11, "bamboo", "Bamboo Wood", true, null),
    POPLAR(12, "poplar", "Poplar Wood", true, null);

    private final int id;
    private final String bedrockName;
    private final String displayName;
    private final boolean flammable;
    private final @Nullable LeavesType leavesType;

    WoodType(int id, @NotNull String bedrockName, @NotNull String displayName, boolean flammable, @Nullable LeavesType leavesType) {
        this.id = id;
        this.bedrockName = bedrockName;
        this.displayName = displayName;
        this.flammable = flammable;
        this.leavesType = leavesType;
    }

    public int id() { return id; }
    public @NotNull String bedrockName() { return bedrockName; }
    public @NotNull String displayName() { return displayName; }
    public boolean isFlammable() { return flammable; }
    public @Nullable LeavesType leavesType() { return leavesType; }

    public static @Nullable WoodType fromName(@Nullable String name) {
        if (name == null) return null;
        String lower = name.toLowerCase(Locale.ROOT);
        for (WoodType w : values()) {
            if (w.bedrockName.equals(lower)) return w;
        }
        return null;
    }
}
