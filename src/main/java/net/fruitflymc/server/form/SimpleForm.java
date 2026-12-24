package net.fruitflymc.server.form;

import net.fruitflymc.server.entity.Player;
import net.fruitflymc.server.text.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Bedrock SimpleForm (title, body text, list of clickable buttons).
 */
public final class SimpleForm implements Form {

    public record Button(@NotNull String text, @Nullable String imageType, @Nullable String imageData) {}

    private final String title;
    private final String content;
    private final List<Button> buttons;
    private final @Nullable BiConsumer<Player, Integer> onSelect;
    private final @Nullable Consumer<Player> onClose;

    private SimpleForm(
            @NotNull String title,
            @NotNull String content,
            @NotNull List<Button> buttons,
            @Nullable BiConsumer<Player, Integer> onSelect,
            @Nullable Consumer<Player> onClose
    ) {
        this.title = title;
        this.content = content;
        this.buttons = List.copyOf(buttons);
        this.onSelect = onSelect;
        this.onClose = onClose;
    }

    public static @NotNull Builder builder() {
        return new Builder();
    }

    public @NotNull String title() {
        return title;
    }

    public @NotNull String content() {
        return content;
    }

    public @NotNull List<Button> buttons() {
        return buttons;
    }

    @Override
    public @NotNull String toJson() {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"type\":\"form\",\"title\":").append(Form.escapeJson(title)).append(",\"content\":").append(Form.escapeJson(content)).append(",\"buttons\":[");
        for (int i = 0; i < buttons.size(); i++) {
            if (i > 0) sb.append(',');
            Button b = buttons.get(i);
            sb.append("{\"text\":").append(Form.escapeJson(b.text()));
            if (b.imageType() != null && b.imageData() != null) {
                sb.append(",\"image\":{\"type\":").append(Form.escapeJson(b.imageType())).append(",\"data\":").append(Form.escapeJson(b.imageData())).append('}');
            }
            sb.append('}');
        }
        sb.append("]}");
        return sb.toString();
    }

    @Override
    public void handleResponse(@NotNull Player player, @Nullable String responseJson) {
        if (responseJson == null || responseJson.isBlank() || responseJson.trim().equals("null")) {
            if (onClose != null) {
                onClose.accept(player);
            }
            return;
        }
        try {
            int buttonIndex = Integer.parseInt(responseJson.trim());
            if (onSelect != null && buttonIndex >= 0 && buttonIndex < buttons.size()) {
                onSelect.accept(player, buttonIndex);
            }
        } catch (NumberFormatException ignored) {
            if (onClose != null) {
                onClose.accept(player);
            }
        }
    }

    public static final class Builder {
        private String title = "";
        private String content = "";
        private final List<Button> buttons = new ArrayList<>();
        private @Nullable BiConsumer<Player, Integer> onSelect;
        private @Nullable Consumer<Player> onClose;

        public @NotNull Builder title(@NotNull String title) {
            this.title = Objects.requireNonNull(title);
            return this;
        }

        public @NotNull Builder title(@NotNull Component title) {
            return title(title.toLegacyString());
        }

        public @NotNull Builder content(@NotNull String content) {
            this.content = Objects.requireNonNull(content);
            return this;
        }

        public @NotNull Builder content(@NotNull Component content) {
            return content(content.toLegacyString());
        }

        public @NotNull Builder button(@NotNull String text) {
            buttons.add(new Button(text, null, null));
            return this;
        }

        public @NotNull Builder button(@NotNull Component text) {
            return button(text.toLegacyString());
        }

        public @NotNull Builder buttonWithPath(@NotNull String text, @NotNull String texturePath) {
            buttons.add(new Button(text, "path", texturePath));
            return this;
        }

        public @NotNull Builder buttonWithUrl(@NotNull String text, @NotNull String url) {
            buttons.add(new Button(text, "url", url));
            return this;
        }

        public @NotNull Builder onSelect(@NotNull BiConsumer<Player, Integer> onSelect) {
            this.onSelect = Objects.requireNonNull(onSelect);
            return this;
        }

        public @NotNull Builder onClose(@NotNull Consumer<Player> onClose) {
            this.onClose = Objects.requireNonNull(onClose);
            return this;
        }

        public @NotNull SimpleForm build() {
            return new SimpleForm(title, content, buttons, onSelect, onClose);
        }
    }
}
