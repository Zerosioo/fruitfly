package net.fruitflymc.server.event.player;

import net.fruitflymc.server.entity.Player;
import net.fruitflymc.server.entity.PlayerSkin;
import net.fruitflymc.server.event.trait.PlayerEvent;
import org.jetbrains.annotations.NotNull;

/**
 * Fired when a player's Bedrock skin is initialized.
 */
public final class PlayerSkinInitEvent implements PlayerEvent {

    private final Player player;
    private PlayerSkin skin;

    public PlayerSkinInitEvent(@NotNull Player player, @NotNull PlayerSkin skin) {
        this.player = player;
        this.skin = skin;
    }

    @Override
    public @NotNull Player getPlayer() {
        return player;
    }

    public @NotNull PlayerSkin getSkin() {
        return skin;
    }

    public void setSkin(@NotNull PlayerSkin skin) {
        this.skin = skin;
    }
}
