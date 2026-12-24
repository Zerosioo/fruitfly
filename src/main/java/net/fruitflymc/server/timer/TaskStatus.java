package net.fruitflymc.server.timer;

/**
 * Lifecycle state of a scheduled {@link Task}.
 */
public enum TaskStatus {
    SCHEDULED,
    CANCELLED,
    FINISHED
}
