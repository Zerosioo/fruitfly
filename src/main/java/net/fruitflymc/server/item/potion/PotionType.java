package net.fruitflymc.server.item.potion;

import net.fruitflymc.server.entity.effect.EffectType;
import net.fruitflymc.server.entity.effect.PotionEffect;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.List;

/**
 * Bedrock potion types (IDs 0-42).
 */
public enum PotionType {
    WATER(0, List.of()),
    MUNDANE(1, List.of()),
    LONG_MUNDANE(2, List.of()),
    THICK(3, List.of()),
    AWKWARD(4, List.of()),
    NIGHT_VISION(5, List.of(PotionEffect.of(EffectType.NIGHT_VISION, 1, Duration.ofMinutes(3)))),
    LONG_NIGHT_VISION(6, List.of(PotionEffect.of(EffectType.NIGHT_VISION, 1, Duration.ofMinutes(8)))),
    INVISIBILITY(7, List.of(PotionEffect.of(EffectType.INVISIBILITY, 1, Duration.ofMinutes(3)))),
    LONG_INVISIBILITY(8, List.of(PotionEffect.of(EffectType.INVISIBILITY, 1, Duration.ofMinutes(8)))),
    LEAPING(9, List.of(PotionEffect.of(EffectType.JUMP_BOOST, 1, Duration.ofMinutes(3)))),
    LONG_LEAPING(10, List.of(PotionEffect.of(EffectType.JUMP_BOOST, 1, Duration.ofMinutes(8)))),
    STRONG_LEAPING(11, List.of(PotionEffect.of(EffectType.JUMP_BOOST, 2, Duration.ofSeconds(90)))),
    FIRE_RESISTANCE(12, List.of(PotionEffect.of(EffectType.FIRE_RESISTANCE, 1, Duration.ofMinutes(3)))),
    LONG_FIRE_RESISTANCE(13, List.of(PotionEffect.of(EffectType.FIRE_RESISTANCE, 1, Duration.ofMinutes(8)))),
    SWIFTNESS(14, List.of(PotionEffect.of(EffectType.SPEED, 1, Duration.ofMinutes(3)))),
    LONG_SWIFTNESS(15, List.of(PotionEffect.of(EffectType.SPEED, 1, Duration.ofMinutes(8)))),
    STRONG_SWIFTNESS(16, List.of(PotionEffect.of(EffectType.SPEED, 2, Duration.ofSeconds(90)))),
    SLOWNESS(17, List.of(PotionEffect.of(EffectType.SLOWNESS, 1, Duration.ofSeconds(90)))),
    LONG_SLOWNESS(18, List.of(PotionEffect.of(EffectType.SLOWNESS, 1, Duration.ofMinutes(4)))),
    WATER_BREATHING(19, List.of(PotionEffect.of(EffectType.WATER_BREATHING, 1, Duration.ofMinutes(3)))),
    LONG_WATER_BREATHING(20, List.of(PotionEffect.of(EffectType.WATER_BREATHING, 1, Duration.ofMinutes(8)))),
    HEALING(21, List.of(PotionEffect.instant(EffectType.INSTANT_HEALTH, 1))),
    STRONG_HEALING(22, List.of(PotionEffect.instant(EffectType.INSTANT_HEALTH, 2))),
    HARMING(23, List.of(PotionEffect.instant(EffectType.INSTANT_DAMAGE, 1))),
    STRONG_HARMING(24, List.of(PotionEffect.instant(EffectType.INSTANT_DAMAGE, 2))),
    POISON(25, List.of(PotionEffect.of(EffectType.POISON, 1, Duration.ofSeconds(45)))),
    LONG_POISON(26, List.of(PotionEffect.of(EffectType.POISON, 1, Duration.ofMinutes(2)))),
    STRONG_POISON(27, List.of(PotionEffect.of(EffectType.POISON, 2, Duration.ofMillis(22500)))),
    REGENERATION(28, List.of(PotionEffect.of(EffectType.REGENERATION, 1, Duration.ofSeconds(45)))),
    LONG_REGENERATION(29, List.of(PotionEffect.of(EffectType.REGENERATION, 1, Duration.ofMinutes(2)))),
    STRONG_REGENERATION(30, List.of(PotionEffect.of(EffectType.REGENERATION, 2, Duration.ofMillis(22500)))),
    STRENGTH(31, List.of(PotionEffect.of(EffectType.STRENGTH, 1, Duration.ofMinutes(3)))),
    LONG_STRENGTH(32, List.of(PotionEffect.of(EffectType.STRENGTH, 1, Duration.ofMinutes(8)))),
    STRONG_STRENGTH(33, List.of(PotionEffect.of(EffectType.STRENGTH, 2, Duration.ofSeconds(90)))),
    WEAKNESS(34, List.of(PotionEffect.of(EffectType.WEAKNESS, 1, Duration.ofSeconds(90)))),
    LONG_WEAKNESS(35, List.of(PotionEffect.of(EffectType.WEAKNESS, 1, Duration.ofMinutes(4)))),
    WITHER(36, List.of(PotionEffect.of(EffectType.WITHER, 1, Duration.ofSeconds(40)))),
    TURTLE_MASTER(37, List.of(
            PotionEffect.of(EffectType.RESISTANCE, 3, Duration.ofSeconds(20)),
            PotionEffect.of(EffectType.SLOWNESS, 4, Duration.ofSeconds(20))
    )),
    LONG_TURTLE_MASTER(38, List.of(
            PotionEffect.of(EffectType.RESISTANCE, 3, Duration.ofSeconds(40)),
            PotionEffect.of(EffectType.SLOWNESS, 4, Duration.ofSeconds(40))
    )),
    STRONG_TURTLE_MASTER(39, List.of(
            PotionEffect.of(EffectType.RESISTANCE, 5, Duration.ofSeconds(20)),
            PotionEffect.of(EffectType.SLOWNESS, 6, Duration.ofSeconds(20))
    )),
    SLOW_FALLING(40, List.of(PotionEffect.of(EffectType.SLOW_FALLING, 1, Duration.ofSeconds(90)))),
    LONG_SLOW_FALLING(41, List.of(PotionEffect.of(EffectType.SLOW_FALLING, 1, Duration.ofMinutes(4)))),
    STRONG_SLOWNESS(42, List.of(PotionEffect.of(EffectType.SLOWNESS, 4, Duration.ofSeconds(20))));

    private final int id;
    private final List<PotionEffect> effects;

    PotionType(int id, @NotNull List<PotionEffect> effects) {
        this.id = id;
        this.effects = effects;
    }

    public int id() {
        return id;
    }

    public @NotNull List<PotionEffect> effects() {
        return effects;
    }

    public static @NotNull PotionType fromId(int id) {
        for (PotionType pt : values()) {
            if (pt.id == id) return pt;
        }
        return WATER;
    }
}
