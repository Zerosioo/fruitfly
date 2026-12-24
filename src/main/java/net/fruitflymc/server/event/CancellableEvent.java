package net.fruitflymc.server.event;

/**
 * An {@link Event} whose execution can be cancelled by listeners.
 */
public interface CancellableEvent extends Event {

    boolean isCancelled();

    void setCancelled(boolean cancel);
}
