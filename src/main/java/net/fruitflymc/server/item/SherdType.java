package net.fruitflymc.server.item;

import org.jetbrains.annotations.NotNull;

/**
 * All 23 Bedrock pottery sherd types.
 */
public enum SherdType {
    ANGLER("angler"),
    ARCHER("archer"),
    ARMS_UP("arms_up"),
    BLADE("blade"),
    BREWER("brewer"),
    BURN("burn"),
    DANGER("danger"),
    EXPLORER("explorer"),
    FRIEND("friend"),
    HEART("heart"),
    HEARTBREAK("heartbreak"),
    HOWL("howl"),
    MINER("miner"),
    MOURNER("mourner"),
    PLENTY("plenty"),
    PRIZE("prize"),
    SHEAF("sheaf"),
    SHELTER("shelter"),
    SKULL("skull"),
    SNORT("snort"),
    FLOW("flow"),
    GUSTER("guster"),
    SCRAPE("scrape");

    private final String bedrockName;

    SherdType(@NotNull String bedrockName) {
        this.bedrockName = bedrockName;
    }

    public @NotNull String bedrockName() { return bedrockName; }

    public @NotNull String itemNamespaceId() {
        return "minecraft:" + bedrockName + "_pottery_sherd";
    }
}
