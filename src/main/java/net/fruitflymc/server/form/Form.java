package net.fruitflymc.server.form;

import net.fruitflymc.server.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Base interface for Bedrock UI forms ({@link SimpleForm}, {@link ModalForm}, {@link CustomForm}).
 */
public sealed interface Form permits SimpleForm, ModalForm, CustomForm {

    @NotNull String toJson();

    void handleResponse(@NotNull Player player, @Nullable String responseJson);

    static @NotNull SimpleForm.Builder simple() {
        return SimpleForm.builder();
    }

    static @NotNull ModalForm.Builder modal() {
        return ModalForm.builder();
    }

    static @NotNull CustomForm.Builder custom() {
        return CustomForm.builder();
    }

    static @NotNull String escapeJson(@NotNull String value) {
        StringBuilder sb = new StringBuilder(value.length() + 4);
        sb.append('"');
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        sb.append('"');
        return sb.toString();
    }
}
