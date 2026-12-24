package net.fruitflymc.server.player.dialogue;

import net.fruitflymc.server.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Bedrock NPC dialogue menu.
 */
public final class Dialogue {

    private final String sceneName;
    private final String title;
    private final String body;
    private final DisplaySettings displaySettings;
    private final List<DialogueButton> buttons;
    private final @Nullable Consumer<Player> onClose;

    private Dialogue(Builder builder) {
        this.sceneName = builder.sceneName;
        this.title = builder.title;
        this.body = builder.body;
        this.displaySettings = builder.displaySettings;
        this.buttons = List.copyOf(builder.buttons);
        this.onClose = builder.onClose;
    }

    public static @NotNull Builder builder() {
        return new Builder();
    }

    public @NotNull String sceneName() {
        return sceneName;
    }

    public @NotNull String title() {
        return title;
    }

    public @NotNull String body() {
        return body;
    }

    public @NotNull DisplaySettings displaySettings() {
        return displaySettings;
    }

    public @NotNull List<DialogueButton> buttons() {
        return buttons;
    }

    public @NotNull String actionJson() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < buttons.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(buttons.get(i).toActionJson());
        }
        sb.append(']');
        return sb.toString();
    }

    public void submit(@NotNull Player player, int buttonIndex) {
        if (buttonIndex >= 0 && buttonIndex < buttons.size()) {
            DialogueButton btn = buttons.get(buttonIndex);
            if (btn.action() != null) {
                btn.action().accept(player, btn);
            }
        }
    }

    public void close(@NotNull Player player) {
        if (onClose != null) {
            onClose.accept(player);
        }
    }

    public static final class Builder {
        private String sceneName = "scene_" + UUID.randomUUID().toString().substring(0, 8);
        private String title = "";
        private String body = "";
        private DisplaySettings displaySettings = DisplaySettings.DEFAULT;
        private final List<DialogueButton> buttons = new ArrayList<>();
        private @Nullable Consumer<Player> onClose;

        public @NotNull Builder sceneName(@NotNull String sceneName) {
            this.sceneName = Objects.requireNonNull(sceneName);
            return this;
        }

        public @NotNull Builder title(@NotNull String title) {
            this.title = Objects.requireNonNull(title);
            return this;
        }

        public @NotNull Builder body(@NotNull String body) {
            this.body = Objects.requireNonNull(body);
            return this;
        }

        public @NotNull Builder displaySettings(@NotNull DisplaySettings displaySettings) {
            this.displaySettings = Objects.requireNonNull(displaySettings);
            return this;
        }

        public @NotNull Builder button(@NotNull String text, @Nullable BiConsumer<Player, DialogueButton> action) {
            if (buttons.size() >= 6) {
                throw new IllegalStateException("Bedrock NPC dialogue supports at most 6 buttons");
            }
            this.buttons.add(new DialogueButton(text, action));
            return this;
        }

        public @NotNull Builder button(@NotNull DialogueButton button) {
            if (buttons.size() >= 6) {
                throw new IllegalStateException("Bedrock NPC dialogue supports at most 6 buttons");
            }
            this.buttons.add(Objects.requireNonNull(button));
            return this;
        }

        public @NotNull Builder onClose(@Nullable Consumer<Player> onClose) {
            this.onClose = onClose;
            return this;
        }

        public @NotNull Dialogue build() {
            return new Dialogue(this);
        }
    }
}
