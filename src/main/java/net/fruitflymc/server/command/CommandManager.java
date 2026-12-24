package net.fruitflymc.server.command;

import net.fruitflymc.server.command.builder.Command;
import net.fruitflymc.server.text.Component;
import net.fruitflymc.server.text.NamedTextColor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;

/**
 * Manages command registration and execution.
 */
public final class CommandManager {

    private final Map<String, Command> commands = new ConcurrentHashMap<>();
    private final ConsoleSender consoleSender = new ConsoleSender();
    private @Nullable BiConsumer<CommandSender, String> unknownCommandCallback =
            (sender, command) -> sender.sendMessage(Component.text("Unknown command: /" + command, NamedTextColor.RED));

    public void register(@NotNull Command command) {
        Objects.requireNonNull(command, "command");
        commands.put(command.getName(), command);
        for (String alias : command.getAliases()) {
            commands.put(alias, command);
        }
    }

    public void unregister(@NotNull Command command) {
        commands.remove(command.getName(), command);
        for (String alias : command.getAliases()) {
            commands.remove(alias, command);
        }
    }

    public @Nullable Command getCommand(@NotNull String name) {
        return commands.get(name.toLowerCase(Locale.ROOT));
    }

    public boolean commandExists(@NotNull String name) {
        return commands.containsKey(name.toLowerCase(Locale.ROOT));
    }

    public @NotNull Collection<Command> getCommands() {
        return Collections.unmodifiableCollection(new LinkedHashSet<>(commands.values()));
    }

    public @NotNull ConsoleSender getConsoleSender() {
        return consoleSender;
    }

    public void setUnknownCommandCallback(@Nullable BiConsumer<CommandSender, String> callback) {
        this.unknownCommandCallback = callback;
    }

    public boolean executeServerCommand(@NotNull String command) {
        return execute(consoleSender, command);
    }

    public boolean execute(@NotNull CommandSender sender, @NotNull String commandLine) {
        String trimmed = commandLine.trim();
        if (trimmed.startsWith("/")) {
            trimmed = trimmed.substring(1).trim();
        }
        if (trimmed.isEmpty()) {
            return false;
        }
        String[] parts = trimmed.split("\\s+");
        String label = parts[0].toLowerCase(Locale.ROOT);
        String[] args = parts.length > 1 ? Arrays.copyOfRange(parts, 1, parts.length) : new String[0];

        Command cmd = commands.get(label);
        if (cmd == null) {
            if (unknownCommandCallback != null) {
                unknownCommandCallback.accept(sender, label);
            }
            return false;
        }
        return cmd.execute(sender, trimmed, args);
    }
}
