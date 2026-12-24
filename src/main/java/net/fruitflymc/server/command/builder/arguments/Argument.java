package net.fruitflymc.server.command.builder.arguments;

import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.function.Function;

/**
 * Base typed command argument.
 */
public abstract class Argument<T> {

    private final String id;
    private Function<String, T> parser;

    protected Argument(@NotNull String id) {
        this.id = Objects.requireNonNull(id, "id");
    }

    public @NotNull String getId() {
        return id;
    }

    public abstract @NotNull ParseResult<T> parse(@NotNull String[] tokens, int index);

    public record ParseResult<T>(boolean success, T value, int consumedTokens) {
        public static <T> @NotNull ParseResult<T> ok(T value, int consumedTokens) {
            return new ParseResult<>(true, value, consumedTokens);
        }

        public static <T> @NotNull ParseResult<T> fail() {
            return new ParseResult<>(false, null, 0);
        }
    }

    public @NotNull <R> Argument<R> map(@NotNull Function<T, R> mapper) {
        Argument<T> self = this;
        return new Argument<>(id) {
            @Override
            public @NotNull ParseResult<R> parse(@NotNull String[] tokens, int index) {
                ParseResult<T> res = self.parse(tokens, index);
                if (!res.success()) return ParseResult.fail();
                return ParseResult.ok(mapper.apply(res.value()), res.consumedTokens());
            }
        };
    }
}
