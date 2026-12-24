package net.fruitflymc.server.timer;

import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

/**
 * Represents a scheduled task created by a {@link Scheduler}.
 */
public interface Task {

    int id();

    @NotNull TaskStatus status();

    @NotNull ExecutionType executionType();

    default boolean isAlive() {
        return status() == TaskStatus.SCHEDULED;
    }

    void cancel();

    void unpark();

    interface Builder {
        @NotNull Builder delay(@NotNull TaskSchedule schedule);

        @NotNull Builder repeat(@NotNull TaskSchedule schedule);

        @NotNull Builder executionType(@NotNull ExecutionType executionType);

        @NotNull Task schedule();
    }

    static @NotNull Supplier<TaskSchedule> runnable(@NotNull Runnable runnable) {
        return () -> {
            runnable.run();
            return TaskSchedule.stop();
        };
    }
}
