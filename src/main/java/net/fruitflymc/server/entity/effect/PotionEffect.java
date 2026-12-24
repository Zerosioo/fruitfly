package net.fruitflymc.server.entity.effect;

import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.Objects;

/**
 * Represents a status effect instance with level, duration, ambient, and particle flags,
 *.
 */
public record PotionEffect(
        @NotNull EffectType type,
        int level,
        int durationTicks,
        boolean ambient,
        boolean particlesHidden,
        boolean infinite
) {

    public PotionEffect {
        Objects.requireNonNull(type, "type");
        if (level < 1) {
            throw new IllegalArgumentException("Effect level must be >= 1, got " + level);
        }
        durationTicks = Math.max(0, durationTicks);
    }

    public static @NotNull PotionEffect of(@NotNull EffectType type, int level, @NotNull Duration duration) {
        int ticks = Math.max(1, (int) (duration.toMillis() / 50L));
        return new PotionEffect(type, level, ticks, false, false, false);
    }

    public static @NotNull PotionEffect ofTicks(@NotNull EffectType type, int level, int durationTicks) {
        return new PotionEffect(type, level, durationTicks, false, false, false);
    }

    public static @NotNull PotionEffect ambient(@NotNull EffectType type, int level, @NotNull Duration duration) {
        int ticks = Math.max(1, (int) (duration.toMillis() / 50L));
        return new PotionEffect(type, level, ticks, true, false, false);
    }

    public static @NotNull PotionEffect infinite(@NotNull EffectType type, int level) {
        return new PotionEffect(type, level, 0, false, false, true);
    }

    public static @NotNull PotionEffect instant(@NotNull EffectType type, int level) {
        return new PotionEffect(type, level, 1, false, false, false);
    }

    public @NotNull PotionEffect withoutParticles() {
        return new PotionEffect(type, level, durationTicks, ambient, true, infinite);
    }

    public @NotNull Duration duration() {
        return Duration.ofMillis(durationTicks * 50L);
    }

    public int amplifier() {
        return level - 1;
    }

    public @NotNull PotionEffect withDuration(int durationTicks) {
        if (infinite || type.instant()) {
            return this;
        }
        return new PotionEffect(type, level, Math.max(0, durationTicks), ambient, particlesHidden, false);
    }

    public @NotNull PotionEffect decrementDuration() {
        return withDuration(durationTicks - 1);
    }
}
