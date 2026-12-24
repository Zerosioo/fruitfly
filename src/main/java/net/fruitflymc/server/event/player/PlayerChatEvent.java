package net.fruitflymc.server.event.player;

import net.fruitflymc.server.entity.Player;
import net.fruitflymc.server.event.CancellableEvent;
import net.fruitflymc.server.event.trait.PlayerInstanceEvent;
import net.fruitflymc.server.text.Component;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.function.Function;

/**
 * Fired when a player sends a chat message.
 */
public final class PlayerChatEvent implements PlayerInstanceEvent, CancellableEvent {

    private final Player player;
    private final Collection<Player> recipients;
    private String rawMessage;
    private Function<PlayerChatEvent, Component> formattedMessage;
    private boolean cancelled;

    public PlayerChatEvent(
            @NotNull Player player,
            @NotNull Collection<Player> recipients,
            @NotNull String rawMessage
    ) {
        this.player = player;
        this.recipients = recipients;
        this.rawMessage = rawMessage;
        this.formattedMessage = e -> Component.text("<" + e.getPlayer().getUsername() + "> " + e.getRawMessage());
    }

    @Override
    public @NotNull Player getPlayer() {
        return player;
    }

    public @NotNull Collection<Player> getRecipients() {
        return recipients;
    }

    public @NotNull String getRawMessage() {
        return rawMessage;
    }

    public void setRawMessage(@NotNull String rawMessage) {
        this.rawMessage = rawMessage;
    }

    public @NotNull Function<PlayerChatEvent, Component> getFormattedMessage() {
        return formattedMessage;
    }

    public void setFormattedMessage(@NotNull Function<PlayerChatEvent, Component> formattedMessage) {
        this.formattedMessage = formattedMessage;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
    }
}
