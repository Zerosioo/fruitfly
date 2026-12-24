package net.fruitflymc.server.command.builder.arguments;

import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.Locale;
import java.util.Objects;

/**
 * Factory methods for built-in command argument types.
 */
public final class ArgumentType {

    private ArgumentType() {
    }

    public static @NotNull Argument<String> String(@NotNull String id) {
        return new Argument<>(id) {
            @Override
            public @NotNull ParseResult<String> parse(@NotNull String[] tokens, int index) {
                if (index >= tokens.length) return ParseResult.fail();
                String token = tokens[index];
                if (token.startsWith("\"")) {
                    StringBuilder sb = new StringBuilder(token.substring(1));
                    int i = index;
                    if (token.endsWith("\"") && token.length() > 1) {
                        return ParseResult.ok(token.substring(1, token.length() - 1), 1);
                    }
                    while (++i < tokens.length) {
                        String next = tokens[i];
                        sb.append(' ');
                        if (next.endsWith("\"")) {
                            sb.append(next, 0, next.length() - 1);
                            return ParseResult.ok(sb.toString(), (i - index) + 1);
                        }
                        sb.append(next);
                    }
                    return ParseResult.fail();
                }
                return ParseResult.ok(token, 1);
            }
        };
    }

    public static @NotNull Argument<String> Word(@NotNull String id) {
        return new Argument<>(id) {
            @Override
            public @NotNull ParseResult<String> parse(@NotNull String[] tokens, int index) {
                if (index >= tokens.length) return ParseResult.fail();
                return ParseResult.ok(tokens[index], 1);
            }
        };
    }

    public static @NotNull Argument<String[]> StringArray(@NotNull String id) {
        return new Argument<>(id) {
            @Override
            public @NotNull ParseResult<String[]> parse(@NotNull String[] tokens, int index) {
                if (index >= tokens.length) return ParseResult.fail();
                return ParseResult.ok(Arrays.copyOfRange(tokens, index, tokens.length), tokens.length - index);
            }
        };
    }

    public static @NotNull Argument<Integer> Integer(@NotNull String id) {
        return new Argument<>(id) {
            @Override
            public @NotNull ParseResult<Integer> parse(@NotNull String[] tokens, int index) {
                if (index >= tokens.length) return ParseResult.fail();
                try {
                    return ParseResult.ok(java.lang.Integer.parseInt(tokens[index]), 1);
                } catch (NumberFormatException e) {
                    return ParseResult.fail();
                }
            }
        };
    }

    public static @NotNull Argument<Long> Long(@NotNull String id) {
        return new Argument<>(id) {
            @Override
            public @NotNull ParseResult<Long> parse(@NotNull String[] tokens, int index) {
                if (index >= tokens.length) return ParseResult.fail();
                try {
                    return ParseResult.ok(java.lang.Long.parseLong(tokens[index]), 1);
                } catch (NumberFormatException e) {
                    return ParseResult.fail();
                }
            }
        };
    }

    public static @NotNull Argument<Double> Double(@NotNull String id) {
        return new Argument<>(id) {
            @Override
            public @NotNull ParseResult<Double> parse(@NotNull String[] tokens, int index) {
                if (index >= tokens.length) return ParseResult.fail();
                try {
                    return ParseResult.ok(java.lang.Double.parseDouble(tokens[index]), 1);
                } catch (NumberFormatException e) {
                    return ParseResult.fail();
                }
            }
        };
    }

    public static @NotNull Argument<Float> Float(@NotNull String id) {
        return new Argument<>(id) {
            @Override
            public @NotNull ParseResult<Float> parse(@NotNull String[] tokens, int index) {
                if (index >= tokens.length) return ParseResult.fail();
                try {
                    return ParseResult.ok(java.lang.Float.parseFloat(tokens[index]), 1);
                } catch (NumberFormatException e) {
                    return ParseResult.fail();
                }
            }
        };
    }

    public static @NotNull Argument<Boolean> Boolean(@NotNull String id) {
        return new Argument<>(id) {
            @Override
            public @NotNull ParseResult<Boolean> parse(@NotNull String[] tokens, int index) {
                if (index >= tokens.length) return ParseResult.fail();
                String t = tokens[index].toLowerCase(Locale.ROOT);
                if ("true".equals(t) || "1".equals(t)) return ParseResult.ok(true, 1);
                if ("false".equals(t) || "0".equals(t)) return ParseResult.ok(false, 1);
                return ParseResult.fail();
            }
        };
    }

    public static @NotNull Argument<String> Literal(@NotNull String literal) {
        Objects.requireNonNull(literal, "literal");
        return new Argument<>(literal) {
            @Override
            public @NotNull ParseResult<String> parse(@NotNull String[] tokens, int index) {
                if (index >= tokens.length) return ParseResult.fail();
                if (tokens[index].equalsIgnoreCase(literal)) {
                    return ParseResult.ok(literal, 1);
                }
                return ParseResult.fail();
            }
        };
    }

    public static <E extends Enum<E>> @NotNull Argument<E> Enum(@NotNull String id, @NotNull Class<E> enumClass) {
        Objects.requireNonNull(enumClass, "enumClass");
        return new Argument<>(id) {
            @Override
            public @NotNull ParseResult<E> parse(@NotNull String[] tokens, int index) {
                if (index >= tokens.length) return ParseResult.fail();
                String input = tokens[index];
                for (E constant : enumClass.getEnumConstants()) {
                    if (constant.name().equalsIgnoreCase(input)) {
                        return ParseResult.ok(constant, 1);
                    }
                }
                return ParseResult.fail();
            }
        };
    }
}
