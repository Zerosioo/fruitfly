package net.fruitflymc.server.item;

import net.fruitflymc.server.entity.effect.EffectType;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;

/**
 * Suspicious stew flower variants and effects.
 */
public enum SuspiciousStewType {
    POPPY(0, EffectType.NIGHT_VISION, Duration.ofSeconds(5)),
    CORNFLOWER(1, EffectType.JUMP_BOOST, Duration.ofSeconds(5)),
    TULIP(2, EffectType.WEAKNESS, Duration.ofSeconds(8)),
    AZURE_BLUET(3, EffectType.BLINDNESS, Duration.ofSeconds(7)),
    LILY_OF_THE_VALLEY(4, EffectType.POISON, Duration.ofSeconds(11)),
    DANDELION(5, EffectType.SATURATION, Duration.ofMillis(350)),
    BLUE_ORCHID(6, EffectType.SATURATION, Duration.ofMillis(350)),
    ALLIUM(7, EffectType.FIRE_RESISTANCE, Duration.ofSeconds(3)),
    OXEYE_DAISY(8, EffectType.REGENERATION, Duration.ofSeconds(7)),
    WITHER_ROSE(9, EffectType.WITHER, Duration.ofSeconds(7));

    private final int id;
    private final EffectType effectType;
    private final Duration duration;

    SuspiciousStewType(int id, @NotNull EffectType effectType, @NotNull Duration duration) {
        this.id = id;
        this.effectType = effectType;
        this.duration = duration;
    }

    public int id() { return id; }
    public @NotNull EffectType effectType() { return effectType; }
    public @NotNull Duration duration() { return duration; }

    public static @NotNull SuspiciousStewType fromId(int id) {
        SuspiciousStewType[] all = values();
        return (id >= 0 && id < all.length) ? all[id] : POPPY;
    }
}
