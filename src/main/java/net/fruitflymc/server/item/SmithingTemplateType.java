package net.fruitflymc.server.item;

import org.jetbrains.annotations.NotNull;

/**
 * All 19 Bedrock smithing template types.
 */
public enum SmithingTemplateType {
    NETHERITE_UPGRADE("netherite_upgrade"),
    SENTRY("sentry"),
    VEX("vex"),
    WILD("wild"),
    COAST("coast"),
    DUNE("dune"),
    WAYFINDER("wayfinder"),
    RAISER("raiser"),
    SHAPER("shaper"),
    HOST("host"),
    WARD("ward"),
    SILENCE("silence"),
    TIDE("tide"),
    SNOUT("snout"),
    RIB("rib"),
    EYE("eye"),
    SPIRE("spire"),
    FLOW("flow"),
    BOLT("bolt");

    private final String bedrockName;

    SmithingTemplateType(@NotNull String bedrockName) {
        this.bedrockName = bedrockName;
    }

    public @NotNull String bedrockName() { return bedrockName; }

    public @NotNull String itemNamespaceId() {
        return "minecraft:" + bedrockName + (this == NETHERITE_UPGRADE ? "_smithing_template" : "_armor_trim_smithing_template");
    }
}
