package net.fruitflymc.server.particle;

import org.jetbrains.annotations.NotNull;

/**
 * Bedrock particle identifiers covering the particle types in Minecraft: Bedrock Edition.
 */
public enum Particle {
    EXPLODE("minecraft:huge_explosion_emitter"),
    HUGE_EXPLOSION("minecraft:huge_explosion_emitter"),
    FLAME("minecraft:basic_flame_particle"),
    ENTITY_FLAME("minecraft:mobflame_emitter"),
    SMOKE("minecraft:basic_smoke_particle"),
    DUST("minecraft:redstone_wire_dust_particle"),
    HEART("minecraft:heart_particle"),
    VILLAGER_HAPPY("minecraft:villager_happy"),
    CRITICAL("minecraft:critical_hit_emitter"),
    PORTAL("minecraft:portal_directional"),
    ENDERMAN_TELEPORT("minecraft:portal_reverse_particle"),
    DRAGON_EGG_TELEPORT("minecraft:dragon_breath_trail"),
    WATER_SPLASH("minecraft:water_splash_particle"),
    WATER_DRIP("minecraft:water_drip_particle"),
    EVAPORATE("minecraft:water_evaporation_bucket_emitter"),
    LAVA("minecraft:lava_particle"),
    LAVA_DRIP("minecraft:lava_drip_particle"),
    ENCHANT("minecraft:enchanting_table_particle"),
    NOTE("minecraft:note_particle"),
    BONE_MEAL("minecraft:crop_growth_emitter"),
    SNOWBALL_POOF("minecraft:snowball_poof_particle"),
    EGG_SMASH("minecraft:egg_destroy_emitter"),
    SPLASH_POTION("minecraft:splash_spell_emitter"),
    MOB_SPELL("minecraft:mobspell_emitter"),
    DUST_PLUME("minecraft:dust_plume"),
    BLOCK_FORCE_FIELD("minecraft:block_force_field");

    private final String identifier;

    Particle(@NotNull String identifier) {
        this.identifier = identifier;
    }

    public @NotNull String identifier() {
        return identifier;
    }
}
