package net.fruitflymc.server.player.hud;

import org.jetbrains.annotations.NotNull;

/**
 * Client HUD elements that can be hidden or shown via {@code SetHudPacket},
 *.
 */
public enum HudElement {
    PAPER_DOLL(org.cloudburstmc.protocol.bedrock.data.HudElement.PAPER_DOLL),
    ARMOUR(org.cloudburstmc.protocol.bedrock.data.HudElement.ARMOR),
    TOOL_TIPS(org.cloudburstmc.protocol.bedrock.data.HudElement.TOOL_TIPS),
    TOUCH_CONTROLS(org.cloudburstmc.protocol.bedrock.data.HudElement.TOUCH_CONTROLS),
    CROSSHAIR(org.cloudburstmc.protocol.bedrock.data.HudElement.CROSSHAIR),
    HOT_BAR(org.cloudburstmc.protocol.bedrock.data.HudElement.HOTBAR),
    HEALTH(org.cloudburstmc.protocol.bedrock.data.HudElement.HEALTH),
    PROGRESS_BAR(org.cloudburstmc.protocol.bedrock.data.HudElement.PROGRESS_BAR),
    HUNGER(org.cloudburstmc.protocol.bedrock.data.HudElement.FOOD_BAR),
    AIR_BUBBLES(org.cloudburstmc.protocol.bedrock.data.HudElement.AIR_BUBBLES_BAR),
    HORSE_HEALTH(org.cloudburstmc.protocol.bedrock.data.HudElement.VEHICLE_HEALTH),
    STATUS_EFFECTS(org.cloudburstmc.protocol.bedrock.data.HudElement.EFFECTS_BAR),
    ITEM_TEXT(org.cloudburstmc.protocol.bedrock.data.HudElement.ITEM_TEXT_POPUP);

    private final org.cloudburstmc.protocol.bedrock.data.HudElement bedrockElement;

    HudElement(@NotNull org.cloudburstmc.protocol.bedrock.data.HudElement bedrockElement) {
        this.bedrockElement = bedrockElement;
    }

    public @NotNull org.cloudburstmc.protocol.bedrock.data.HudElement toBedrock() {
        return bedrockElement;
    }
}
