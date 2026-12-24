package net.fruitflymc.server.text;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

/**
 * Lightweight, immutable Adventure-style rich text component that renders to
 * Bedrock legacy section-sign strings and plain text.
 */
public final class Component {

    private static final Component EMPTY = new Component("", null, EnumSet.noneOf(TextDecoration.class), List.of());

    private final String content;
    private final @Nullable NamedTextColor color;
    private final Set<TextDecoration> decorations;
    private final List<Component> children;

    private Component(
            @NotNull String content,
            @Nullable NamedTextColor color,
            @NotNull Set<TextDecoration> decorations,
            @NotNull List<Component> children
    ) {
        this.content = Objects.requireNonNull(content, "content");
        this.color = color;
        this.decorations = Collections.unmodifiableSet(EnumSet.copyOf(decorations));
        this.children = List.copyOf(children);
    }

    public static @NotNull Component empty() {
        return EMPTY;
    }

    public static @NotNull Component text(@NotNull String content) {
        return new Component(content, null, EnumSet.noneOf(TextDecoration.class), List.of());
    }

    public static @NotNull Component text(@NotNull String content, @NotNull NamedTextColor color) {
        return new Component(content, color, EnumSet.noneOf(TextDecoration.class), List.of());
    }

    public static @NotNull Component text(@NotNull String content, @NotNull NamedTextColor color, TextDecoration... decorations) {
        EnumSet<TextDecoration> set = EnumSet.noneOf(TextDecoration.class);
        Collections.addAll(set, decorations);
        return new Component(content, color, set, List.of());
    }

    public static @NotNull Component newline() {
        return text("\n");
    }

    public static @NotNull Component space() {
        return text(" ");
    }

    public @NotNull String content() {
        return content;
    }

    public @Nullable NamedTextColor color() {
        return color;
    }

    public @NotNull Set<TextDecoration> decorations() {
        return decorations;
    }

    public @NotNull List<Component> children() {
        return children;
    }

    @Contract(pure = true)
    public @NotNull Component color(@Nullable NamedTextColor color) {
        return new Component(content, color, decorations.isEmpty() ? EnumSet.noneOf(TextDecoration.class) : EnumSet.copyOf(decorations), children);
    }

    @Contract(pure = true)
    public @NotNull Component decorate(@NotNull TextDecoration decoration) {
        EnumSet<TextDecoration> next = decorations.isEmpty() ? EnumSet.noneOf(TextDecoration.class) : EnumSet.copyOf(decorations);
        next.add(decoration);
        return new Component(content, color, next, children);
    }

    @Contract(pure = true)
    public @NotNull Component append(@NotNull Component child) {
        List<Component> next = new ArrayList<>(children.size() + 1);
        next.addAll(children);
        next.add(child);
        return new Component(content, color, decorations.isEmpty() ? EnumSet.noneOf(TextDecoration.class) : EnumSet.copyOf(decorations), next);
    }

    @Contract(pure = true)
    public @NotNull Component append(@NotNull String text) {
        return append(Component.text(text));
    }

    public @NotNull String toLegacyString() {
        StringBuilder sb = new StringBuilder();
        appendLegacy(sb);
        return sb.toString();
    }

    private void appendLegacy(@NotNull StringBuilder sb) {
        if (color != null) {
            sb.append(color.legacyCode());
        }
        for (TextDecoration dec : decorations) {
            sb.append(dec.legacyCode());
        }
        sb.append(content);
        for (Component child : children) {
            child.appendLegacy(sb);
        }
        if (color != null || !decorations.isEmpty()) {
            sb.append(TextDecoration.RESET.legacyCode());
        }
    }

    public @NotNull String toPlainText() {
        StringBuilder sb = new StringBuilder(content);
        for (Component child : children) {
            sb.append(child.toPlainText());
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        return toPlainText();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Component other)) return false;
        return content.equals(other.content)
                && color == other.color
                && decorations.equals(other.decorations)
                && children.equals(other.children);
    }

    @Override
    public int hashCode() {
        return Objects.hash(content, color, decorations, children);
    }
}
