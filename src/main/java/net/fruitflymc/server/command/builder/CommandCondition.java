package net.fruitflymc.server.command.builder;

import net.fruitflymc.server.command.CommandSender;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Condition guarding whether a {@link CommandSender} can execute a command.
 */
@FunctionalInterface
public interface CommandCondition {

    boolean canUse(@NotNull CommandSender sender, @Nullable String commandString);
}
