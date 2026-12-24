package net.fruitflymc.server.event;

/**
 * Root {@link EventNode} for the server, retrieved via {@code MinecraftServer.getGlobalEventHandler()}.
 */
public final class GlobalEventHandler extends EventNodeImpl<Event> {

    public GlobalEventHandler() {
        super("global", EventFilter.ALL, null);
    }
}
