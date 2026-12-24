package net.fruitflymc.server.instance.block;

import org.jetbrains.annotations.NotNull;

public enum FlowerType {
    DANDELION(0, "dandelion", "Dandelion"),
    POPPY(1, "poppy", "Poppy"),
    BLUE_ORCHID(2, "blue_orchid", "Blue Orchid"),
    ALLIUM(3, "allium", "Allium"),
    AZURE_BLUET(4, "azure_bluet", "Azure Bluet"),
    RED_TULIP(5, "red_tulip", "Red Tulip"),
    ORANGE_TULIP(6, "orange_tulip", "Orange Tulip"),
    WHITE_TULIP(7, "white_tulip", "White Tulip"),
    PINK_TULIP(8, "pink_tulip", "Pink Tulip"),
    OXEYE_DAISY(9, "oxeye_daisy", "Oxeye Daisy"),
    CORNFLOWER(10, "cornflower", "Cornflower"),
    LILY_OF_THE_VALLEY(11, "lily_of_the_valley", "Lily of the Valley"),
    WITHER_ROSE(12, "wither_rose", "Wither Rose");

    private final int id;
    private final String bedrockName;
    private final String displayName;

    FlowerType(int id, @NotNull String bedrockName, @NotNull String displayName) {
        this.id = id;
        this.bedrockName = bedrockName;
        this.displayName = displayName;
    }

    public int id() { return id; }
    public @NotNull String bedrockName() { return bedrockName; }
    public @NotNull String displayName() { return displayName; }
}
