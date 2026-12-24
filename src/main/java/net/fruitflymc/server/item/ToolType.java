package net.fruitflymc.server.item;

/**
 * Classification of tools deciding block effectiveness and mining efficiency,
 *.
 */
public enum ToolType {
    NONE(-1),
    PICKAXE(0),
    AXE(1),
    HOE(2),
    SHOVEL(3),
    SHEARS(4),
    SWORD(5);

    private final int id;

    ToolType(int id) {
        this.id = id;
    }

    public int id() {
        return id;
    }
}
