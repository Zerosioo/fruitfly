package net.fruitflymc.server.command.builder;

import net.fruitflymc.server.command.builder.arguments.Argument;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Holds parsed argument values for a single command invocation.
 */
public final class CommandContext {

    private final String input;
    private final String commandName;
    private final Map<String, Object> values = new HashMap<>();

    public CommandContext(@NotNull String input, @NotNull String commandName) {
        this.input = Objects.requireNonNull(input);
        this.commandName = Objects.requireNonNull(commandName);
    }

    public @NotNull String getInput() {
        return input;
    }

    public @NotNull String getCommandName() {
        return commandName;
    }

    public <T> void setArg(@NotNull Argument<T> argument, T value) {
        values.put(argument.getId(), value);
    }

    @SuppressWarnings("unchecked")
    public <T> T get(@NotNull Argument<T> argument) {
        return (T) values.get(argument.getId());
    }

    public <T> @Nullable T getOrDefault(@NotNull Argument<T> argument, @Nullable T defaultValue) {
        T val = get(argument);
        return val != null ? val : defaultValue;
    }

    public boolean has(@NotNull Argument<?> argument) {
        return values.containsKey(argument.getId());
    }
}
