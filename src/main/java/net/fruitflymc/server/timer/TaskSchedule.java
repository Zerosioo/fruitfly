package net.fruitflymc.server.timer;

import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;

/**
 * Defines scheduling delays and repeat intervals.
 */
public sealed interface TaskSchedule permits
        TaskSchedule.TickSchedule,
        TaskSchedule.DurationSchedule,
        TaskSchedule.Immediate,
        TaskSchedule.Stop,
        TaskSchedule.Park,
        TaskSchedule.FutureSchedule {

    static @NotNull TaskSchedule immediate() {
        return Immediate.INSTANCE;
    }

    static @NotNull TaskSchedule nextTick() {
        return tick(1);
    }

    static @NotNull TaskSchedule tick(int ticks) {
        if (ticks <= 0) return immediate();
        return new TickSchedule(ticks);
    }

    static @NotNull TaskSchedule duration(@NotNull Duration duration) {
        if (duration.isZero() || duration.isNegative()) return immediate();
        return new DurationSchedule(duration);
    }

    static @NotNull TaskSchedule millis(long millis) {
        return duration(Duration.ofMillis(millis));
    }

    static @NotNull TaskSchedule seconds(long seconds) {
        return duration(Duration.ofSeconds(seconds));
    }

    static @NotNull TaskSchedule minutes(long minutes) {
        return duration(Duration.ofMinutes(minutes));
    }

    static @NotNull TaskSchedule stop() {
        return Stop.INSTANCE;
    }

    static @NotNull TaskSchedule park() {
        return Park.INSTANCE;
    }

    static @NotNull TaskSchedule future(@NotNull CompletableFuture<?> future) {
        return new FutureSchedule(future);
    }

    record TickSchedule(int ticks) implements TaskSchedule {}
    record DurationSchedule(@NotNull Duration duration) implements TaskSchedule {}
    enum Immediate implements TaskSchedule { INSTANCE }
    enum Stop implements TaskSchedule { INSTANCE }
    enum Park implements TaskSchedule { INSTANCE }
    record FutureSchedule(@NotNull CompletableFuture<?> future) implements TaskSchedule {}
}
