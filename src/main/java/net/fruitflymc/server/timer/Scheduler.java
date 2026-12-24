package net.fruitflymc.server.timer;

import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

/**
 * Tick-driven task scheduler.
 */
public class Scheduler {

    private static final Logger LOGGER = LoggerFactory.getLogger(Scheduler.class);
    private static final AtomicInteger TASK_IDS = new AtomicInteger(1);

    private final Queue<ScheduledTask> tasks = new ConcurrentLinkedQueue<>();

    public static @NotNull Scheduler newScheduler() {
        return new Scheduler();
    }

    public @NotNull Task.Builder buildTask(@NotNull Runnable task) {
        Objects.requireNonNull(task, "task");
        return new BuilderImpl(() -> {
            task.run();
            return null;
        });
    }

    public @NotNull Task submitTask(@NotNull Supplier<TaskSchedule> task) {
        return submitTask(task, ExecutionType.TICK_START);
    }

    public @NotNull Task submitTask(@NotNull Supplier<TaskSchedule> task, @NotNull ExecutionType executionType) {
        Objects.requireNonNull(task, "task");
        Objects.requireNonNull(executionType, "executionType");
        ScheduledTask scheduled = new ScheduledTask(TASK_IDS.getAndIncrement(), task, TaskSchedule.immediate(), null, executionType);
        tasks.add(scheduled);
        return scheduled;
    }

    public @NotNull Task scheduleTask(@NotNull Runnable task, @NotNull TaskSchedule delay, @NotNull TaskSchedule repeat) {
        return buildTask(task).delay(delay).repeat(repeat).schedule();
    }

    public @NotNull Task scheduleNextTick(@NotNull Runnable task) {
        return buildTask(task).delay(TaskSchedule.nextTick()).schedule();
    }

    public @NotNull Task scheduleNextProcess(@NotNull Runnable task) {
        return buildTask(task).schedule();
    }

    public void process() {
        processTick(ExecutionType.TICK_START);
        processTick(ExecutionType.TICK_END);
    }

    public void processTick(@NotNull ExecutionType executionType) {
        long nowNanos = System.nanoTime();
        int count = tasks.size();
        for (int i = 0; i < count; i++) {
            ScheduledTask task = tasks.poll();
            if (task == null) {
                break;
            }
            if (task.status() != TaskStatus.SCHEDULED) {
                continue;
            }
            if (task.executionType() != executionType || !task.shouldRun(nowNanos)) {
                tasks.add(task);
                continue;
            }
            boolean keep = task.execute(nowNanos);
            if (keep && task.status() == TaskStatus.SCHEDULED) {
                tasks.add(task);
            }
        }
    }

    public void shutdown() {
        for (ScheduledTask task : tasks) {
            task.cancel();
        }
        tasks.clear();
    }

    private final class BuilderImpl implements Task.Builder {
        private final Supplier<TaskSchedule> supplier;
        private TaskSchedule delay = TaskSchedule.immediate();
        private TaskSchedule repeat = TaskSchedule.stop();
        private ExecutionType executionType = ExecutionType.TICK_START;

        private BuilderImpl(@NotNull Supplier<TaskSchedule> supplier) {
            this.supplier = supplier;
        }

        @Override
        public @NotNull Task.Builder delay(@NotNull TaskSchedule schedule) {
            this.delay = Objects.requireNonNull(schedule);
            return this;
        }

        @Override
        public @NotNull Task.Builder repeat(@NotNull TaskSchedule schedule) {
            this.repeat = Objects.requireNonNull(schedule);
            return this;
        }

        @Override
        public @NotNull Task.Builder executionType(@NotNull ExecutionType executionType) {
            this.executionType = Objects.requireNonNull(executionType);
            return this;
        }

        @Override
        public @NotNull Task schedule() {
            ScheduledTask task = new ScheduledTask(
                    TASK_IDS.getAndIncrement(),
                    supplier,
                    delay,
                    repeat,
                    executionType
            );
            tasks.add(task);
            return task;
        }
    }

    private static final class ScheduledTask implements Task {
        private final int id;
        private final Supplier<TaskSchedule> supplier;
        private final TaskSchedule repeatSchedule;
        private final ExecutionType executionType;

        private volatile TaskStatus status = TaskStatus.SCHEDULED;
        private volatile boolean parked;
        private int remainingTicks;
        private long targetNanos;

        private ScheduledTask(
                int id,
                @NotNull Supplier<TaskSchedule> supplier,
                @NotNull TaskSchedule initialDelay,
                TaskSchedule repeatSchedule,
                @NotNull ExecutionType executionType
        ) {
            this.id = id;
            this.supplier = supplier;
            this.repeatSchedule = repeatSchedule;
            this.executionType = executionType;
            applySchedule(initialDelay, System.nanoTime());
        }

        private void applySchedule(@NotNull TaskSchedule schedule, long nowNanos) {
            this.parked = false;
            this.remainingTicks = 0;
            this.targetNanos = 0;
            switch (schedule) {
                case TaskSchedule.Immediate ignored -> {}
                case TaskSchedule.TickSchedule(int ticks) -> this.remainingTicks = ticks;
                case TaskSchedule.DurationSchedule(var duration) -> this.targetNanos = nowNanos + duration.toNanos();
                case TaskSchedule.Stop ignored -> this.status = TaskStatus.FINISHED;
                case TaskSchedule.Park ignored -> this.parked = true;
                case TaskSchedule.FutureSchedule(var future) -> {
                    this.parked = true;
                    future.whenComplete((r, e) -> unpark());
                }
            }
        }

        private boolean shouldRun(long nowNanos) {
            if (parked) {
                return false;
            }
            if (remainingTicks > 0) {
                remainingTicks--;
                return remainingTicks == 0;
            }
            return targetNanos == 0 || nowNanos >= targetNanos;
        }

        private boolean execute(long nowNanos) {
            try {
                TaskSchedule dynamicNext = supplier.get();
                if (status != TaskStatus.SCHEDULED) {
                    return false;
                }
                TaskSchedule next = dynamicNext != null ? dynamicNext : repeatSchedule;
                if (next == null || next instanceof TaskSchedule.Stop) {
                    status = TaskStatus.FINISHED;
                    return false;
                }
                applySchedule(next, nowNanos);
                return status == TaskStatus.SCHEDULED;
            } catch (Throwable t) {
                LOGGER.error("Error executing scheduled task {}", id, t);
                status = TaskStatus.FINISHED;
                return false;
            }
        }

        @Override
        public int id() {
            return id;
        }

        @Override
        public @NotNull TaskStatus status() {
            return status;
        }

        @Override
        public @NotNull ExecutionType executionType() {
            return executionType;
        }

        @Override
        public void cancel() {
            this.status = TaskStatus.CANCELLED;
        }

        @Override
        public void unpark() {
            this.parked = false;
        }
    }
}
