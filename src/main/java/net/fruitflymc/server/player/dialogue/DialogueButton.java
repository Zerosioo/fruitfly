package net.fruitflymc.server.player.dialogue;

import net.fruitflymc.server.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.BiConsumer;

/**
 * Represents a button in a Bedrock NPC {@link Dialogue} (max 6 buttons per dialogue).
 */
public record DialogueButton(
        @NotNull String text,
        @Nullable BiConsumer<Player, DialogueButton> action
) {
    public DialogueButton(@NotNull String text) {
        this(text, null);
    }

    public @NotNull String toActionJson() {
        String escaped = text.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r");
        return "{\"button_name\":\"" + escaped + "\",\"text\":\"\",\"mode\":0,\"type\":1}";
    }
}
