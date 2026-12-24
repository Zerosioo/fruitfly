package net.fruitflymc.server.bossbar;

import net.fruitflymc.server.entity.Player;
import net.fruitflymc.server.text.Component;
import org.cloudburstmc.protocol.bedrock.packet.BossEventPacket;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

/**
 * Adventure/event-driven BossBar backed by Bedrock {@link BossEventPacket}.
 */
public final class BossBar {

    public enum Color {
        PINK(0),
        BLUE(1),
        RED(2),
        GREEN(3),
        YELLOW(4),
        PURPLE(5),
        WHITE(6);

        private final int bedrockId;

        Color(int bedrockId) {
            this.bedrockId = bedrockId;
        }

        public int bedrockId() {
            return bedrockId;
        }
    }

    public enum Overlay {
        PROGRESS(0),
        NOTCHED_6(1),
        NOTCHED_10(2),
        NOTCHED_12(3),
        NOTCHED_20(4);

        private final int bedrockId;

        Overlay(int bedrockId) {
            this.bedrockId = bedrockId;
        }

        public int bedrockId() {
            return bedrockId;
        }
    }

    private Component name;
    private float progress;
    private Color color;
    private Overlay overlay;
    private final Set<Player> viewers = new CopyOnWriteArraySet<>();

    private BossBar(@NotNull Component name, float progress, @NotNull Color color, @NotNull Overlay overlay) {
        this.name = Objects.requireNonNull(name);
        this.progress = Math.max(0f, Math.min(1f, progress));
        this.color = Objects.requireNonNull(color);
        this.overlay = Objects.requireNonNull(overlay);
    }

    public static @NotNull BossBar bossBar(@NotNull Component name, float progress, @NotNull Color color, @NotNull Overlay overlay) {
        return new BossBar(name, progress, color, overlay);
    }

    public static @NotNull BossBar bossBar(@NotNull Component name, float progress, @NotNull Color color) {
        return new BossBar(name, progress, color, Overlay.PROGRESS);
    }

    public @NotNull Component name() {
        return name;
    }

    public void name(@NotNull Component name) {
        this.name = Objects.requireNonNull(name);
        broadcastAction(BossEventPacket.Action.UPDATE_NAME);
    }

    public float progress() {
        return progress;
    }

    public void progress(float progress) {
        this.progress = Math.max(0f, Math.min(1f, progress));
        broadcastAction(BossEventPacket.Action.UPDATE_PERCENTAGE);
    }

    public @NotNull Color color() {
        return color;
    }

    public void color(@NotNull Color color) {
        this.color = Objects.requireNonNull(color);
        broadcastAction(BossEventPacket.Action.UPDATE_STYLE);
    }

    public @NotNull Overlay overlay() {
        return overlay;
    }

    public void overlay(@NotNull Overlay overlay) {
        this.overlay = Objects.requireNonNull(overlay);
        broadcastAction(BossEventPacket.Action.UPDATE_STYLE);
    }

    public @NotNull Set<Player> viewers() {
        return Collections.unmodifiableSet(viewers);
    }

    public void addViewer(@NotNull Player player) {
        if (viewers.add(player)) {
            sendPacket(player, BossEventPacket.Action.CREATE);
        }
    }

    public void removeViewer(@NotNull Player player) {
        if (viewers.remove(player)) {
            sendPacket(player, BossEventPacket.Action.REMOVE);
        }
    }

    private void broadcastAction(@NotNull BossEventPacket.Action action) {
        for (Player viewer : viewers) {
            sendPacket(viewer, action);
        }
    }

    private void sendPacket(@NotNull Player player, @NotNull BossEventPacket.Action action) {
        BossEventPacket packet = new BossEventPacket();
        packet.setBossUniqueEntityId(player.getEntityId());
        packet.setPlayerUniqueEntityId(player.getEntityId());
        packet.setAction(action);
        packet.setTitle(name.toLegacyString());
        packet.setFilteredTitle("");
        packet.setHealthPercentage(progress);
        packet.setColor(color.bedrockId());
        packet.setOverlay(overlay.bedrockId());
        player.sendPacket(packet);
    }
}
