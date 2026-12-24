package net.fruitflymc.server.instance.block;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/**
 * 16 Minecraft dye colours with Bedrock string identifiers and RGBA values
 *.
 */
public enum Colour {
    WHITE(0, "white", "White", 0xf0, 0xf0, 0xf0),
    ORANGE(1, "orange", "Orange", 0xf9, 0x80, 0x1d),
    MAGENTA(2, "magenta", "Magenta", 0xc7, 0x4e, 0xbd),
    LIGHT_BLUE(3, "light_blue", "Light Blue", 0x3a, 0xb3, 0xda),
    YELLOW(4, "yellow", "Yellow", 0xfe, 0xd8, 0x3d),
    LIME(5, "lime", "Lime", 0x80, 0xc7, 0x1f),
    PINK(6, "pink", "Pink", 0xf3, 0x8b, 0xaa),
    GRAY(7, "gray", "Gray", 0x47, 0x4f, 0x52),
    LIGHT_GRAY(8, "light_gray", "Light Gray", 0x9d, 0x9d, 0x97),
    CYAN(9, "cyan", "Cyan", 0x16, 0x9c, 0x9c),
    PURPLE(10, "purple", "Purple", 0x89, 0x32, 0xb8),
    BLUE(11, "blue", "Blue", 0x3c, 0x44, 0xaa),
    BROWN(12, "brown", "Brown", 0x83, 0x54, 0x32),
    GREEN(13, "green", "Green", 0x5e, 0x7c, 0x16),
    RED(14, "red", "Red", 0xb0, 0x2e, 0x26),
    BLACK(15, "black", "Black", 0x1d, 0x1d, 0x21);

    private static final Colour[] BY_ID = values();

    private final int id;
    private final String bedrockName;
    private final String displayName;
    private final int red;
    private final int green;
    private final int blue;

    Colour(int id, @NotNull String bedrockName, @NotNull String displayName, int red, int green, int blue) {
        this.id = id;
        this.bedrockName = bedrockName;
        this.displayName = displayName;
        this.red = red;
        this.green = green;
        this.blue = blue;
    }

    public int id() {
        return id;
    }

    public @NotNull String bedrockName() {
        return bedrockName;
    }

    public @NotNull String silverName() {
        return this == LIGHT_GRAY ? "silver" : bedrockName;
    }

    public @NotNull String displayName() {
        return displayName;
    }

    public int red() {
        return red;
    }

    public int green() {
        return green;
    }

    public int blue() {
        return blue;
    }

    public int argb() {
        return (0xFF << 24) | (red << 16) | (green << 8) | blue;
    }

    public int signArgb() {
        return this == BLACK ? 0xFF000000 : argb();
    }

    public int invertedId() {
        return (~id) & 0xF;
    }

    public static @NotNull Colour fromId(int id) {
        return (id >= 0 && id < BY_ID.length) ? BY_ID[id] : WHITE;
    }

    public static @NotNull Colour fromInvertedId(int invertedId) {
        return fromId((~invertedId) & 0xF);
    }

    public static @Nullable Colour fromName(@Nullable String name) {
        if (name == null) return null;
        String lower = name.toLowerCase(Locale.ROOT);
        if ("grey".equals(lower)) return GRAY;
        if ("light_grey".equals(lower) || "silver".equals(lower)) return LIGHT_GRAY;
        for (Colour c : BY_ID) {
            if (c.bedrockName.equals(lower)) return c;
        }
        return null;
    }
}
