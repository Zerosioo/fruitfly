package net.fruitflymc.server.timer;

import org.jetbrains.annotations.NotNull;

/**
 * Any component (server, instance, entity) that owns a {@link Scheduler}.
 */
public interface Schedulable {

    @NotNull Scheduler scheduler();
}
