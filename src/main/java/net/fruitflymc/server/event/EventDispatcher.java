package net.fruitflymc.server.event;

import net.fruitflymc.server.MinecraftServer;
import org.jetbrains.annotations.NotNull;

/**
 * Utility for calling events onto the server's {@link GlobalEventHandler}.
 */
public final class EventDispatcher {

    private EventDispatcher() {
    }

    public static void call(@NotNull Event event) {
        MinecraftServer.getGlobalEventHandler().call(event);
    }

    public static <E extends CancellableEvent> void callCancellable(@NotNull E event, @NotNull Runnable successCallback) {
        MinecraftServer.getGlobalEventHandler().callCancellable(event, successCallback);
    }
}
