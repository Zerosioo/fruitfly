package net.fruitflymc.server.inventory;

/**
 * Container types supported by Bedrock inventories.
 */
public enum InventoryType {
    CHEST_1_ROW(9),
    CHEST_3_ROW(27),
    CHEST_6_ROW(54),
    HOPPER(5),
    DISPENSER(9),
    CRAFTING(9),
    ANVIL(3),
    BEACON(1),
    PLAYER(36);

    private final int size;

    InventoryType(int size) {
        this.size = size;
    }

    public int getSize() {
        return size;
    }
}
