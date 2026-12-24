package net.fruitflymc.server.instance.block;

import org.jetbrains.annotations.NotNull;

public enum WallType {
    ANDESITE("andesite"),
    BLACKSTONE("blackstone"),
    POLISHED_BLACKSTONE("polished_blackstone"),
    BRICK("brick"),
    MOSSY_COBBLESTONE("mossy_cobblestone"),
    COBBLESTONE("cobblestone"),
    COBBLED_DEEPSLATE("cobbled_deepslate"),
    POLISHED_DEEPSLATE("polished_deepslate"),
    DEEPSLATE_BRICK("deepslate_brick"),
    DEEPSLATE_TILE("deepslate_tile"),
    DIORITE("diorite"),
    END_STONE_BRICK("end_stone_brick"),
    GRANITE("granite"),
    MUD_BRICK("mud_brick"),
    NETHER_BRICK("nether_brick"),
    RED_NETHER_BRICK("red_nether_brick"),
    POLISHED_BLACKSTONE_BRICK("polished_blackstone_brick"),
    POLISHED_TUFF("polished_tuff"),
    PRISMARINE("prismarine"),
    RESIN_BRICK("resin_brick"),
    RED_SANDSTONE("red_sandstone"),
    SANDSTONE("sandstone"),
    STONE_BRICK("stone_brick"),
    MOSSY_STONE_BRICK("mossy_stone_brick"),
    TUFF("tuff"),
    TUFF_BRICK("tuff_brick");

    private final String bedrockName;

    WallType(@NotNull String bedrockName) {
        this.bedrockName = bedrockName;
    }

    public @NotNull String bedrockName() { return bedrockName; }
}
