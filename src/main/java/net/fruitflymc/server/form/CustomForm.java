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
 * Bedrock CustomForm supporting labels, inputs, toggles, sliders, and dropdowns.
 */
public final class CustomForm implements Form {

    private final String title;
    private final List<String> elementJson;
    private final @Nullable BiConsumer<Player, List<String>> onSubmit;
    private final @Nullable Consumer<Player> onClose;

    private CustomForm(
            @NotNull String title,
            @NotNull List<String> elementJson,
            @Nullable BiConsumer<Player, List<String>> onSubmit,
            @Nullable Consumer<Player> onClose
    ) {
        this.title = title;
        this.elementJson = List.copyOf(elementJson);
        this.onSubmit = onSubmit;
        this.onClose = onClose;
    }

    public static @NotNull Builder builder() {
        return new Builder();
    }

    @Override
    public @NotNull String toJson() {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"type\":\"custom_form\",\"title\":").append(Form.escapeJson(title)).append(",\"content\":[");
        for (int i = 0; i < elementJson.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(elementJson.get(i));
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
        if (onSubmit != null) {
            onSubmit.accept(player, parseJsonArray(responseJson));
        }
    }

    static List<String> parseJsonArray(@NotNull String json) {
        String trimmed = json.trim();
        if (!trimmed.startsWith("[") || !trimmed.endsWith("]")) {
            return List.of();
        }
        String body = trimmed.substring(1, trimmed.length() - 1).trim();
        if (body.isEmpty()) {
            return List.of();
        }
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        boolean escaped = false;
        for (int i = 0; i < body.length(); i++) {
            char c = body.charAt(i);
            if (escaped) {
                current.append(c);
                escaped = false;
                continue;
            }
            if (c == '\\' && inQuotes) {
                escaped = true;
                continue;
            }
            if (c == '"') {
                inQuotes = !inQuotes;
                continue;
            }
            if (c == ',' && !inQuotes) {
                result.add(current.toString().trim());
                current.setLength(0);
                continue;
            }
            current.append(c);
        }
        result.add(current.toString().trim());
        return result;
    }

    public static final class Builder {
        private String title = "";
        private final List<String> elements = new ArrayList<>();
        private @Nullable BiConsumer<Player, List<String>> onSubmit;
        private @Nullable Consumer<Player> onClose;

        public @NotNull Builder title(@NotNull String title) {
            this.title = Objects.requireNonNull(title);
            return this;
        }

        public @NotNull Builder title(@NotNull Component title) {
            return title(title.toLegacyString());
        }

        public @NotNull Builder label(@NotNull String text) {
            elements.add("{\"type\":\"label\",\"text\":" + Form.escapeJson(text) + "}");
            return this;
        }

        public @NotNull Builder input(@NotNull String text, @NotNull String placeholder, @NotNull String defaultText) {
            elements.add("{\"type\":\"input\",\"text\":" + Form.escapeJson(text)
                    + ",\"placeholder\":" + Form.escapeJson(placeholder)
                    + ",\"default\":" + Form.escapeJson(defaultText) + "}");
            return this;
        }

        public @NotNull Builder toggle(@NotNull String text, boolean defaultValue) {
            elements.add("{\"type\":\"toggle\",\"text\":" + Form.escapeJson(text)
                    + ",\"default\":" + defaultValue + "}");
            return this;
        }

        public @NotNull Builder slider(@NotNull String text, double min, double max, double step, double defaultValue) {
            elements.add("{\"type\":\"slider\",\"text\":" + Form.escapeJson(text)
                    + ",\"min\":" + min
                    + ",\"max\":" + max
                    + ",\"step\":" + step
                    + ",\"default\":" + defaultValue + "}");
            return this;
        }

        public @NotNull Builder dropdown(@NotNull String text, @NotNull List<String> options, int defaultIndex) {
            StringBuilder opts = new StringBuilder("[");
            for (int i = 0; i < options.size(); i++) {
                if (i > 0) opts.append(',');
                opts.append(Form.escapeJson(options.get(i)));
            }
            opts.append(']');
            elements.add("{\"type\":\"dropdown\",\"text\":" + Form.escapeJson(text)
                    + ",\"options\":" + opts
                    + ",\"default\":" + defaultIndex + "}");
            return this;
        }

        public @NotNull Builder onSubmit(@NotNull BiConsumer<Player, List<String>> onSubmit) {
            this.onSubmit = Objects.requireNonNull(onSubmit);
            return this;
        }

        public @NotNull Builder onClose(@NotNull Consumer<Player> onClose) {
            this.onClose = Objects.requireNonNull(onClose);
            return this;
        }

        public @NotNull CustomForm build() {
            return new CustomForm(title, elements, onSubmit, onClose);
        }
    }
}
