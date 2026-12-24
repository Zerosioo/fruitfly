package net.fruitflymc.server.command.builder;

import net.fruitflymc.server.command.CommandSender;
import org.jetbrains.annotations.NotNull;

/**
 * Functional callback executed when a command syntax matches.
 */
@FunctionalInterface
public interface CommandExecutor {

    void apply(@NotNull CommandSender sender, @NotNull CommandContext context);
}
