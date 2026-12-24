package net.fruitflymc.server.entity.effect;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.awt.Color;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Registry of Bedrock status effects.
 */
public record EffectType(
        int id,
        @NotNull String name,
        boolean instant,
        int colorRgb
) {

    private static final Map<Integer, EffectType> BY_ID = new ConcurrentHashMap<>();
    private static final Map<String, EffectType> BY_NAME = new ConcurrentHashMap<>();

    public static final EffectType SPEED = register(1, "speed", false, 0x33EBFF);
    public static final EffectType SLOWNESS = register(2, "slowness", false, 0x8BAFE0);
    public static final EffectType HASTE = register(3, "haste", false, 0xD9C043);
    public static final EffectType MINING_FATIGUE = register(4, "mining_fatigue", false, 0x4A4217);
    public static final EffectType STRENGTH = register(5, "strength", false, 0xFFC700);
    public static final EffectType INSTANT_HEALTH = register(6, "instant_health", true, 0xF82423);
    public static final EffectType INSTANT_DAMAGE = register(7, "instant_damage", true, 0xA9656A);
    public static final EffectType JUMP_BOOST = register(8, "jump_boost", false, 0xFDFF84);
    public static final EffectType NAUSEA = register(9, "nausea", false, 0x551D4A);
    public static final EffectType REGENERATION = register(10, "regeneration", false, 0xCD5CAB);
    public static final EffectType RESISTANCE = register(11, "resistance", false, 0x9146F0);
    public static final EffectType FIRE_RESISTANCE = register(12, "fire_resistance", false, 0xFF9900);
    public static final EffectType WATER_BREATHING = register(13, "water_breathing", false, 0x98DAC0);
    public static final EffectType INVISIBILITY = register(14, "invisibility", false, 0xF6F6F6);
    public static final EffectType BLINDNESS = register(15, "blindness", false, 0x1F1F23);
    public static final EffectType NIGHT_VISION = register(16, "night_vision", false, 0xC2FF66);
    public static final EffectType HUNGER = register(17, "hunger", false, 0x587653);
    public static final EffectType WEAKNESS = register(18, "weakness", false, 0x484D48);
    public static final EffectType POISON = register(19, "poison", false, 0x87A363);
    public static final EffectType WITHER = register(20, "wither", false, 0x736156);
    public static final EffectType HEALTH_BOOST = register(21, "health_boost", false, 0xF87D23);
    public static final EffectType ABSORPTION = register(22, "absorption", false, 0x2552A5);
    public static final EffectType SATURATION = register(23, "saturation", true, 0xF82423);
    public static final EffectType LEVITATION = register(24, "levitation", false, 0xCEFFFF);
    public static final EffectType FATAL_POISON = register(25, "fatal_poison", false, 0x4E9331);
    public static final EffectType CONDUIT_POWER = register(26, "conduit_power", false, 0x1DC2D1);
    public static final EffectType SLOW_FALLING = register(27, "slow_falling", false, 0xF3CFB9);
    public static final EffectType DARKNESS = register(30, "darkness", false, 0x292721);

    public static @NotNull EffectType register(int id, @NotNull String name, boolean instant, int colorRgb) {
        EffectType type = new EffectType(id, name, instant, colorRgb);
        BY_ID.put(id, type);
        BY_NAME.put(name.toLowerCase(), type);
        return type;
    }

    public static @Nullable EffectType fromId(int id) {
        return BY_ID.get(id);
    }

    public static @Nullable EffectType fromName(@NotNull String name) {
        return BY_NAME.get(name.toLowerCase());
    }

    public static @NotNull Collection<EffectType> values() {
        return Collections.unmodifiableCollection(BY_ID.values());
    }

    public @NotNull Color color() {
        return new Color(colorRgb);
    }
}
