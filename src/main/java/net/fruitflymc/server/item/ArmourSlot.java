package net.fruitflymc.server.item;

public enum ArmourSlot {
    HELMET(0, 11),
    CHESTPLATE(1, 16),
    LEGGINGS(2, 15),
    BOOTS(3, 13);

    private final int slotIndex;
    private final int durabilityMultiplier;

    ArmourSlot(int slotIndex, int durabilityMultiplier) {
        this.slotIndex = slotIndex;
        this.durabilityMultiplier = durabilityMultiplier;
    }

    public int slotIndex() { return slotIndex; }
    public int durabilityMultiplier() { return durabilityMultiplier; }
}
