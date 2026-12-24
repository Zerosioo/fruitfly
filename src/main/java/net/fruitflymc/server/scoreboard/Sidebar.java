package net.fruitflymc.server.scoreboard;

import net.fruitflymc.server.entity.Player;
import net.fruitflymc.server.text.Component;
import org.cloudburstmc.protocol.bedrock.data.ScoreInfo;
import org.cloudburstmc.protocol.bedrock.packet.RemoveObjectivePacket;
import org.cloudburstmc.protocol.bedrock.packet.SetDisplayObjectivePacket;
import org.cloudburstmc.protocol.bedrock.packet.SetScorePacket;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

/**
 * event-driven scoreboard {@code Sidebar} backed by Bedrock objective/score packets.
 */
public final class Sidebar {

    public record ScoreboardLine(@NotNull String id, @NotNull Component content, int line) {}

    private final String objectiveId;
    private Component title;
    private final Map<String, ScoreboardLine> lines = new ConcurrentHashMap<>();
    private final Set<Player> viewers = new CopyOnWriteArraySet<>();

    public Sidebar(@NotNull Component title) {
        this.objectiveId = "sb_" + UUID.randomUUID().toString().substring(0, 8);
        this.title = Objects.requireNonNull(title);
    }

    public @NotNull Component getTitle() {
        return title;
    }

    public void setTitle(@NotNull Component title) {
        this.title = Objects.requireNonNull(title);
        for (Player viewer : viewers) {
            sendDisplayObjective(viewer);
        }
    }

    public void createLine(@NotNull ScoreboardLine line) {
        lines.put(line.id(), line);
        broadcastScore(SetScorePacket.Action.SET, line);
    }

    public void updateLineContent(@NotNull String id, @NotNull Component content) {
        ScoreboardLine existing = lines.get(id);
        if (existing != null) {
            ScoreboardLine updated = new ScoreboardLine(id, content, existing.line());
            lines.put(id, updated);
            broadcastScore(SetScorePacket.Action.SET, updated);
        }
    }

    public void removeLine(@NotNull String id) {
        ScoreboardLine removed = lines.remove(id);
        if (removed != null) {
            broadcastScore(SetScorePacket.Action.REMOVE, removed);
        }
    }

    public void addViewer(@NotNull Player player) {
        if (viewers.add(player)) {
            sendDisplayObjective(player);
            if (!lines.isEmpty()) {
                SetScorePacket packet = new SetScorePacket();
                packet.setAction(SetScorePacket.Action.SET);
                packet.setInfos(buildScoreInfos(lines.values()));
                player.sendPacket(packet);
            }
        }
    }

    public void removeViewer(@NotNull Player player) {
        if (viewers.remove(player)) {
            RemoveObjectivePacket packet = new RemoveObjectivePacket();
            packet.setObjectiveId(objectiveId);
            player.sendPacket(packet);
        }
    }

    private void sendDisplayObjective(@NotNull Player player) {
        SetDisplayObjectivePacket packet = new SetDisplayObjectivePacket();
        packet.setDisplaySlot("sidebar");
        packet.setObjectiveId(objectiveId);
        packet.setDisplayName(title.toLegacyString());
        packet.setCriteria("dummy");
        packet.setSortOrder(1);
        player.sendPacket(packet);
    }

    private void broadcastScore(@NotNull SetScorePacket.Action action, @NotNull ScoreboardLine line) {
        if (viewers.isEmpty()) return;
        SetScorePacket packet = new SetScorePacket();
        packet.setAction(action);
        packet.setInfos(buildScoreInfos(List.of(line)));
        for (Player viewer : viewers) {
            viewer.sendPacket(packet);
        }
    }

    private List<ScoreInfo> buildScoreInfos(@NotNull Collection<ScoreboardLine> entries) {
        List<ScoreInfo> infos = new ArrayList<>(entries.size());
        long scoreId = 1;
        for (ScoreboardLine line : entries) {
            infos.add(new ScoreInfo(
                    Math.abs((long) line.id().hashCode()) + (scoreId++),
                    objectiveId,
                    line.line(),
                    line.content().toLegacyString()
            ));
        }
        return infos;
    }
}
