package net.fruitflymc.server.form;

import net.fruitflymc.server.entity.Player;
import net.fruitflymc.server.text.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Bedrock ModalForm (two-button confirmation dialog).
 */
public final class ModalForm implements Form {

    private final String title;
    private final String content;
    private final String button1;
    private final String button2;
    private final @Nullable BiConsumer<Player, Boolean> onResponse;
    private final @Nullable Consumer<Player> onClose;

    private ModalForm(
            @NotNull String title,
            @NotNull String content,
            @NotNull String button1,
            @NotNull String button2,
            @Nullable BiConsumer<Player, Boolean> onResponse,
            @Nullable Consumer<Player> onClose
    ) {
        this.title = title;
        this.content = content;
        this.button1 = button1;
        this.button2 = button2;
        this.onResponse = onResponse;
        this.onClose = onClose;
    }

    public static @NotNull Builder builder() {
        return new Builder();
    }

    @Override
    public @NotNull String toJson() {
        return "{\"type\":\"modal\",\"title\":" + Form.escapeJson(title)
                + ",\"content\":" + Form.escapeJson(content)
                + ",\"button1\":" + Form.escapeJson(button1)
                + ",\"button2\":" + Form.escapeJson(button2) + "}";
    }

    @Override
    public void handleResponse(@NotNull Player player, @Nullable String responseJson) {
        if (responseJson == null || responseJson.isBlank() || responseJson.trim().equals("null")) {
            if (onClose != null) {
                onClose.accept(player);
            }
            return;
        }
        String trimmed = responseJson.trim();
        if (onResponse != null && ("true".equals(trimmed) || "false".equals(trimmed))) {
            onResponse.accept(player, Boolean.parseBoolean(trimmed));
        }
    }

    public static final class Builder {
        private String title = "";
        private String content = "";
        private String button1 = "Confirm";
        private String button2 = "Cancel";
        private @Nullable BiConsumer<Player, Boolean> onResponse;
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

        public @NotNull Builder button1(@NotNull String button1) {
            this.button1 = Objects.requireNonNull(button1);
            return this;
        }

        public @NotNull Builder button2(@NotNull String button2) {
            this.button2 = Objects.requireNonNull(button2);
            return this;
        }

        public @NotNull Builder onResponse(@NotNull BiConsumer<Player, Boolean> onResponse) {
            this.onResponse = Objects.requireNonNull(onResponse);
            return this;
        }

        public @NotNull Builder onClose(@NotNull Consumer<Player> onClose) {
            this.onClose = Objects.requireNonNull(onClose);
            return this;
        }

        public @NotNull ModalForm build() {
            return new ModalForm(title, content, button1, button2, onResponse, onClose);
        }
    }
}
