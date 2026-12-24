package net.fruitflymc.server.item;

import org.cloudburstmc.protocol.bedrock.data.inventory.CreativeItemCategory;

/**
 * Bedrock creative inventory category tabs.
 */
public enum CreativeCategory {
    NONE(0, CreativeItemCategory.ALL),
    CONSTRUCTION(1, CreativeItemCategory.CONSTRUCTION),
    NATURE(2, CreativeItemCategory.NATURE),
    EQUIPMENT(3, CreativeItemCategory.EQUIPMENT),
    ITEMS(4, CreativeItemCategory.ITEMS);

    private final int id;
    private final CreativeItemCategory bedrockCategory;

    CreativeCategory(int id, CreativeItemCategory bedrockCategory) {
        this.id = id;
        this.bedrockCategory = bedrockCategory;
    }

    public int id() { return id; }

    public CreativeItemCategory toBedrock() {
        return bedrockCategory;
    }

    public static CreativeCategory fromId(int id) {
        return switch (id) {
            case 1 -> CONSTRUCTION;
            case 2 -> NATURE;
            case 3 -> EQUIPMENT;
            case 4 -> ITEMS;
            default -> NONE;
        };
    }
}
