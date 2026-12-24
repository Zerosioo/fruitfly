package net.fruitflymc.server.text;

import org.jetbrains.annotations.NotNull;

/**
 * Text formatting decorations supported by Bedrock clients.
 */
public enum TextDecoration {
    OBFUSCATED('k'),
    BOLD('l'),
    ITALIC('o'),
    RESET('r');

    private final char code;

    TextDecoration(char code) {
        this.code = code;
    }

    public char code() {
        return code;
    }

    public @NotNull String legacyCode() {
        return "\u00A7" + code;
    }
}
