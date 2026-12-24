package net.fruitflymc.server.event.player;

import net.fruitflymc.server.entity.Player;
import net.fruitflymc.server.event.trait.PlayerEvent;
import net.fruitflymc.server.form.Form;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Fired when a player responds to or closes a Bedrock {@link Form}.
 */
public record PlayerFormResponseEvent(
        @NotNull Player player,
        int formId,
        @Nullable Form form,
        @Nullable String rawResponse
) implements PlayerEvent {

    @Override
    public @NotNull Player getPlayer() {
        return player;
    }
}
