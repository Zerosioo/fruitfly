package net.fruitflymc.server.player.dialogue;

import net.fruitflymc.server.coordinate.Vec;
import org.jetbrains.annotations.NotNull;

/**
 * Display transform for the NPC entity shown inside a {@link Dialogue}.
 */
public record DisplaySettings(
        @NotNull Vec entityScale,
        @NotNull Vec entityOffset,
        @NotNull Vec entityRotation
) {

    public static final DisplaySettings DEFAULT = new DisplaySettings(new Vec(1, 1, 1), Vec.ZERO, Vec.ZERO);

    public @NotNull String toSceneJson() {
        Vec translate = entityOffset.mul(-32.0);
        double rotX = entityRotation.y();
        double rotY = entityRotation.x() - 32.0;
        double rotZ = entityRotation.z();
        Vec scale = (entityScale.x() == 0 && entityScale.y() == 0 && entityScale.z() == 0)
                ? new Vec(1, 1, 1)
                : entityScale;
        return "{\"translate\":[" + translate.x() + "," + translate.y() + "," + translate.z() + "],"
                + "\"rotate\":[" + rotX + "," + rotY + "," + rotZ + "],"
                + "\"scale\":[" + scale.x() + "," + scale.y() + "," + scale.z() + "]}";
    }
}
