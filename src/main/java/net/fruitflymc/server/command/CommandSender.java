package net.fruitflymc.server.command;

import net.fruitflymc.server.entity.Player;
import net.fruitflymc.server.text.Component;
import org.jetbrains.annotations.NotNull;

/**
 * Represents an entity or console able to execute commands and receive messages.
 */
public interface CommandSender {

    void sendMessage(@NotNull Component message);

    default void sendMessage(@NotNull String message) {
        sendMessage(Component.text(message));
    }

    default boolean hasPermission(@NotNull String permission) {
        return true;
    }

    default boolean isPlayer() {
        return this instanceof Player;
    }

    default @NotNull Player asPlayer() {
        if (this instanceof Player p) {
            return p;
        }
        throw new ClassCastException("CommandSender is not a Player: " + getClass().getName());
    }

    default boolean isConsole() {
        return this instanceof ConsoleSender;
    }
}
