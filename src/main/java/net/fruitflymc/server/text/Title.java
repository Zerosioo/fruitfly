package net.fruitflymc.server.text;

import org.jetbrains.annotations.NotNull;

import java.time.Duration;

/**
 * Represents a title/subtitle screen overlay with fade-in, stay, and fade-out durations (in ticks).
 */
public record Title(
        @NotNull Component title,
        @NotNull Component subtitle,
        int fadeInTicks,
        int stayTicks,
        int fadeOutTicks
) {
    public static final int DEFAULT_FADE_IN = 10;
    public static final int DEFAULT_STAY = 70;
    public static final int DEFAULT_FADE_OUT = 20;

    public static @NotNull Title title(@NotNull Component title, @NotNull Component subtitle) {
        return new Title(title, subtitle, DEFAULT_FADE_IN, DEFAULT_STAY, DEFAULT_FADE_OUT);
    }

    public static @NotNull Title title(
            @NotNull Component title,
            @NotNull Component subtitle,
            @NotNull Duration fadeIn,
            @NotNull Duration stay,
            @NotNull Duration fadeOut
    ) {
        return new Title(
                title,
                subtitle,
                (int) (fadeIn.toMillis() / 50L),
                (int) (stay.toMillis() / 50L),
                (int) (fadeOut.toMillis() / 50L)
        );
    }
}
