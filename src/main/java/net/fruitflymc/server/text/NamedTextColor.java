package net.fruitflymc.server.text;

import org.jetbrains.annotations.NotNull;

/**
 * Bedrock/Minecraft legacy formatting colors mapped to Adventure-style constants.
 */
public enum NamedTextColor {
    BLACK('0', 0x000000),
    DARK_BLUE('1', 0x0000AA),
    DARK_GREEN('2', 0x00AA00),
    DARK_AQUA('3', 0x00AAAA),
    DARK_RED('4', 0xAA0000),
    DARK_PURPLE('5', 0xAA00AA),
    GOLD('6', 0xFFAA00),
    GRAY('7', 0xAAAAAA),
    DARK_GRAY('8', 0x555555),
    BLUE('9', 0x5555FF),
    GREEN('a', 0x55FF55),
    AQUA('b', 0x55FFFF),
    RED('c', 0xFF5555),
    LIGHT_PURPLE('d', 0xFF55FF),
    YELLOW('e', 0xFFFF55),
    WHITE('f', 0xFFFFFF),
    // Bedrock-specific colors
    MINECOIN_GOLD('g', 0xDDD605),
    MATERIAL_QUARTZ('h', 0xE3D4D1),
    MATERIAL_IRON('i', 0xCECACA),
    MATERIAL_NETHERITE('j', 0x443A3B),
    MATERIAL_REDSTONE('m', 0x971607),
    MATERIAL_COPPER('n', 0xB4684D),
    MATERIAL_GOLD('p', 0xDEB12D),
    MATERIAL_EMERALD('q', 0x47A036),
    MATERIAL_DIAMOND('s', 0x2CBAA8),
    MATERIAL_LAPIS('t', 0x21497B),
    MATERIAL_AMETHYST('u', 0x9A5CC6);

    private final char code;
    private final int rgb;

    NamedTextColor(char code, int rgb) {
        this.code = code;
        this.rgb = rgb;
    }

    public char code() {
        return code;
    }

    public int rgb() {
        return rgb;
    }

    public @NotNull String legacyCode() {
        return "\u00A7" + code;
    }
}
