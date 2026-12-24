package net.fruitflymc.server.timer;

import org.jetbrains.annotations.NotNull;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Global server scheduler manager.
 */
public final class SchedulerManager extends Scheduler {

    private final ExecutorService asyncExecutor = Executors.newVirtualThreadPerTaskExecutor();

    public @NotNull Task submitAsync(@NotNull Runnable runnable) {
        return buildTask(() -> asyncExecutor.execute(runnable)).schedule();
    }

    public void executeAsync(@NotNull Runnable runnable) {
        asyncExecutor.execute(runnable);
    }

    @Override
    public void shutdown() {
        super.shutdown();
        asyncExecutor.shutdownNow();
    }
}
