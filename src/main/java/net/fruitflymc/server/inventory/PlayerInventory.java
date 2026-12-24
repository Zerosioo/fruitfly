package net.fruitflymc.server.inventory;

import net.fruitflymc.server.entity.Player;
import net.fruitflymc.server.item.ItemStack;
import org.jetbrains.annotations.NotNull;

/**
 * Player inventory with 36 main slots, 4 armor slots, offhand slot, and cursor item.
 */
public class PlayerInventory extends AbstractInventory {

    private final Player owner;
    private ItemStack helmet = ItemStack.AIR;
    private ItemStack chestplate = ItemStack.AIR;
    private ItemStack leggings = ItemStack.AIR;
    private ItemStack boots = ItemStack.AIR;
    private ItemStack offHand = ItemStack.AIR;
    private ItemStack cursorItem = ItemStack.AIR;

    public PlayerInventory(@NotNull Player owner) {
        super(36);
        this.owner = owner;
    }

    public @NotNull Player getOwner() {
        return owner;
    }

    public @NotNull ItemStack getItemInMainHand() {
        return getItemStack(owner.getHeldSlot());
    }

    public void setItemInMainHand(@NotNull ItemStack itemStack) {
        setItemStack(owner.getHeldSlot(), itemStack);
    }

    public @NotNull ItemStack getItemInOffHand() {
        return offHand;
    }

    public void setItemInOffHand(@NotNull ItemStack offHand) {
        this.offHand = offHand == null ? ItemStack.AIR : offHand;
    }

    public @NotNull ItemStack getHelmet() {
        return helmet;
    }

    public void setHelmet(@NotNull ItemStack helmet) {
        this.helmet = helmet == null ? ItemStack.AIR : helmet;
    }

    public @NotNull ItemStack getChestplate() {
        return chestplate;
    }

    public void setChestplate(@NotNull ItemStack chestplate) {
        this.chestplate = chestplate == null ? ItemStack.AIR : chestplate;
    }

    public @NotNull ItemStack getLeggings() {
        return leggings;
    }

    public void setLeggings(@NotNull ItemStack leggings) {
        this.leggings = leggings == null ? ItemStack.AIR : leggings;
    }

    public @NotNull ItemStack getBoots() {
        return boots;
    }

    public void setBoots(@NotNull ItemStack boots) {
        this.boots = boots == null ? ItemStack.AIR : boots;
    }

    public @NotNull ItemStack getCursorItem() {
        return cursorItem;
    }

    public void setCursorItem(@NotNull ItemStack cursorItem) {
        this.cursorItem = cursorItem == null ? ItemStack.AIR : cursorItem;
    }

    @Override
    public void clear() {
        super.clear();
        helmet = ItemStack.AIR;
        chestplate = ItemStack.AIR;
        leggings = ItemStack.AIR;
        boots = ItemStack.AIR;
        offHand = ItemStack.AIR;
        cursorItem = ItemStack.AIR;
    }
}
