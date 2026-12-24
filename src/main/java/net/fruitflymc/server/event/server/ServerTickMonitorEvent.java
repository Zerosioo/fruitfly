package net.fruitflymc.server.event.server;

import net.fruitflymc.server.event.Event;

/**
 * Fired at the end of each server tick with timing information.
 */
public record ServerTickMonitorEvent(long tickDurationNanos, double tps) implements Event {

    public double tickDurationMillis() {
        return tickDurationNanos / 1_000_000.0;
    }
}
