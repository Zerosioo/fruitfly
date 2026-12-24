package net.fruitflymc.server.instance.block;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Oxidation stages of copper blocks.
 */
public enum OxidationType {
    UNAFFECTED(0, "", ""),
    EXPOSED(1, "exposed", "Exposed"),
    WEATHERED(2, "weathered", "Weathered"),
    OXIDIZED(3, "oxidized", "Oxidized");

    private final int id;
    private final String bedrockPrefix;
    private final String displayName;

    OxidationType(int id, @NotNull String bedrockPrefix, @NotNull String displayName) {
        this.id = id;
        this.bedrockPrefix = bedrockPrefix;
        this.displayName = displayName;
    }

    public int id() { return id; }
    public @NotNull String bedrockPrefix() { return bedrockPrefix; }
    public @NotNull String displayName() { return displayName; }

    public @Nullable OxidationType next() {
        return switch (this) {
            case UNAFFECTED -> EXPOSED;
            case EXPOSED -> WEATHERED;
            case WEATHERED -> OXIDIZED;
            case OXIDIZED -> null;
        };
    }

    public @Nullable OxidationType previous() {
        return switch (this) {
            case UNAFFECTED -> null;
            case EXPOSED -> UNAFFECTED;
            case WEATHERED -> EXPOSED;
            case OXIDIZED -> WEATHERED;
        };
    }
}
