package net.fruitflymc.server.command.builder;

import net.fruitflymc.server.command.CommandSender;
import net.fruitflymc.server.command.builder.arguments.Argument;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

/**
 * Base class for defining commands with typed syntaxes and subcommands,
 *.
 */
public class Command {

    public record Syntax(@NotNull List<Argument<?>> arguments, @NotNull CommandExecutor executor) {}

    private final String name;
    private final String[] aliases;
    private final List<Syntax> syntaxes = new ArrayList<>();
    private final Map<String, Command> subcommands = new HashMap<>();
    private @Nullable CommandExecutor defaultExecutor;
    private @Nullable CommandCondition condition;
    private String description = "";

    public Command(@NotNull String name, String... aliases) {
        this.name = Objects.requireNonNull(name, "name").toLowerCase(Locale.ROOT);
        this.aliases = Arrays.stream(aliases).map(a -> a.toLowerCase(Locale.ROOT)).toArray(String[]::new);
    }

    public @NotNull String getName() {
        return name;
    }

    public @NotNull String[] getAliases() {
        return aliases.clone();
    }

    public @NotNull String getDescription() {
        return description;
    }

    public void setDescription(@NotNull String description) {
        this.description = Objects.requireNonNull(description);
    }

    public void setDefaultExecutor(@Nullable CommandExecutor executor) {
        this.defaultExecutor = executor;
    }

    public @Nullable CommandExecutor getDefaultExecutor() {
        return defaultExecutor;
    }

    public void setCondition(@Nullable CommandCondition condition) {
        this.condition = condition;
    }

    public @Nullable CommandCondition getCondition() {
        return condition;
    }

    public void addSyntax(@NotNull CommandExecutor executor, Argument<?>... args) {
        syntaxes.add(new Syntax(List.of(args), Objects.requireNonNull(executor)));
    }

    public @NotNull List<Syntax> getSyntaxes() {
        return Collections.unmodifiableList(syntaxes);
    }

    public void addSubcommand(@NotNull Command subcommand) {
        subcommands.put(subcommand.getName(), subcommand);
        for (String alias : subcommand.getAliases()) {
            subcommands.put(alias, subcommand);
        }
    }

    public @NotNull Collection<Command> getSubcommands() {
        return Collections.unmodifiableCollection(new LinkedHashSet<>(subcommands.values()));
    }

    public boolean execute(@NotNull CommandSender sender, @NotNull String rawInput, @NotNull String[] args) {
        if (condition != null && !condition.canUse(sender, rawInput)) {
            return false;
        }

        if (args.length > 0) {
            Command sub = subcommands.get(args[0].toLowerCase(Locale.ROOT));
            if (sub != null) {
                return sub.execute(sender, rawInput, Arrays.copyOfRange(args, 1, args.length));
            }
        }

        // Try matching syntaxes (prefer longest matching syntax)
        List<Syntax> ordered = new ArrayList<>(syntaxes);
        ordered.sort((a, b) -> Integer.compare(b.arguments().size(), a.arguments().size()));
        for (Syntax syntax : ordered) {
            CommandContext context = new CommandContext(rawInput, name);
            int tokenIndex = 0;
            boolean matched = true;
            for (Argument<?> arg : syntax.arguments()) {
                Argument.ParseResult<?> result = arg.parse(args, tokenIndex);
                if (!result.success()) {
                    matched = false;
                    break;
                }
                @SuppressWarnings("unchecked")
                Argument<Object> typedArg = (Argument<Object>) arg;
                context.setArg(typedArg, result.value());
                tokenIndex += result.consumedTokens();
            }
            if (matched && tokenIndex == args.length) {
                syntax.executor().apply(sender, context);
                return true;
            }
        }

        if (defaultExecutor != null) {
            defaultExecutor.apply(sender, new CommandContext(rawInput, name));
            return true;
        }
        return false;
    }
}
