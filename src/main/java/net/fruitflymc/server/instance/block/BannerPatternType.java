package net.fruitflymc.server.instance.block;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * 42 Bedrock banner pattern types.
 */
public enum BannerPatternType {
    BORDER("border", "bo"),
    BRICKS("bricks", "bri"),
    CIRCLE("circle", "mc"),
    CREEPER("creeper", "cre"),
    CROSS("cross", "cr"),
    CURLY_BORDER("curly_border", "cbo"),
    DIAGONAL_LEFT("diagonal_left", "ld"),
    DIAGONAL_RIGHT("diagonal_right", "rd"),
    DIAGONAL_UP_LEFT("diagonal_up_left", "lud"),
    DIAGONAL_UP_RIGHT("diagonal_up_right", "rud"),
    FLOWER("flower", "flo"),
    GRADIENT("gradient", "gra"),
    GRADIENT_UP("gradient_up", "gru"),
    HALF_HORIZONTAL("half_horizontal", "hh"),
    HALF_HORIZONTAL_BOTTOM("half_horizontal_bottom", "hhb"),
    HALF_VERTICAL("half_vertical", "vh"),
    HALF_VERTICAL_RIGHT("half_vertical_right", "vhr"),
    MOJANG("mojang", "moj"),
    RHOMBUS("rhombus", "mr"),
    SKULL("skull", "sku"),
    SMALL_STRIPES("small_stripes", "ss"),
    SQUARE_BOTTOM_LEFT("square_bottom_left", "bl"),
    SQUARE_BOTTOM_RIGHT("square_bottom_right", "br"),
    SQUARE_TOP_LEFT("square_top_left", "tl"),
    SQUARE_TOP_RIGHT("square_top_right", "tr"),
    STRAIGHT_CROSS("straight_cross", "sc"),
    STRIPE_BOTTOM("stripe_bottom", "bs"),
    STRIPE_CENTER("stripe_center", "cs"),
    STRIPE_DOWNLEFT("stripe_downleft", "dls"),
    STRIPE_DOWNRIGHT("stripe_downright", "drs"),
    STRIPE_LEFT("stripe_left", "ls"),
    STRIPE_MIDDLE("stripe_middle", "ms"),
    STRIPE_RIGHT("stripe_right", "rs"),
    STRIPE_TOP("stripe_top", "ts"),
    TRIANGLE_BOTTOM("triangle_bottom", "bt"),
    TRIANGLE_TOP("triangle_top", "tt"),
    TRIANGLES_BOTTOM("triangles_bottom", "bts"),
    TRIANGLES_TOP("triangles_top", "tts"),
    GLOBE("globe", "glb"),
    PIGLIN("piglin", "pig"),
    FLOW("flow", "flw"),
    GUSTER("guster", "gus");

    private final String bedrockName;
    private final String code;

    BannerPatternType(@NotNull String bedrockName, @NotNull String code) {
        this.bedrockName = bedrockName;
        this.code = code;
    }

    public @NotNull String bedrockName() { return bedrockName; }
    public @NotNull String code() { return code; }

    public static @Nullable BannerPatternType fromName(@Nullable String name) {
        if (name == null) return null;
        for (BannerPatternType p : values()) {
            if (p.bedrockName.equalsIgnoreCase(name) || p.code.equalsIgnoreCase(name)) {
                return p;
            }
        }
        return null;
    }
}
