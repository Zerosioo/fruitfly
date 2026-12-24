package net.fruitflymc.server.entity;

import org.jetbrains.annotations.NotNull;

/**
 * Represents a source/category of damage inflicted on a {@link LivingEntity}.
 */
public record DamageType(@NotNull String identifier) {

    public static final DamageType GENERIC = new DamageType("minecraft:generic");
    public static final DamageType FALL = new DamageType("minecraft:fall");
    public static final DamageType VOID = new DamageType("minecraft:out_of_world");
    public static final DamageType FIRE = new DamageType("minecraft:in_fire");
    public static final DamageType LAVA = new DamageType("minecraft:lava");
    public static final DamageType DROWNING = new DamageType("minecraft:drown");
    public static final DamageType ENTITY_ATTACK = new DamageType("minecraft:entity_attack");
    public static final DamageType PROJECTILE = new DamageType("minecraft:projectile");
    public static final DamageType EXPLOSION = new DamageType("minecraft:explosion");
    public static final DamageType ENTITY_EXPLOSION = new DamageType("minecraft:entity_explosion");
    public static final DamageType MAGIC = new DamageType("minecraft:magic");
    public static final DamageType ON_FIRE = new DamageType("minecraft:on_fire");
    public static final DamageType WITHER = new DamageType("minecraft:wither");
    public static final DamageType STARVATION = new DamageType("minecraft:starve");
    public static final DamageType LIGHTNING = new DamageType("minecraft:lightning");
    public static final DamageType SUFFOCATION = new DamageType("minecraft:in_wall");
    public static final DamageType FREEZE = new DamageType("minecraft:freezing");
}
