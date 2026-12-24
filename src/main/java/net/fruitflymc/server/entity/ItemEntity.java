package net.fruitflymc.server.entity;

import net.fruitflymc.server.item.ItemStack;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.bedrock.packet.AddItemEntityPacket;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;

/**
 * Dropped item entity with pickup delay, stack merging, and lifetime despawn
 *.
 */
public class ItemEntity extends Entity {

    private ItemStack itemStack;
    private int pickupDelayTicks;
    private int maxAgeTicks = 6000;

    public ItemEntity(@NotNull ItemStack itemStack) {
        this(itemStack, Duration.ofMillis(500));
    }

    public ItemEntity(@NotNull ItemStack itemStack, @NotNull Duration pickupDelay) {
        super(EntityType.ITEM);
        this.itemStack = itemStack;
        this.pickupDelayTicks = (int) Math.max(0, pickupDelay.toMillis() / 50L);
        this.onGround = false;
    }

    public @NotNull ItemStack getItemStack() {
        return itemStack;
    }

    public void setItemStack(@NotNull ItemStack itemStack) {
        this.itemStack = itemStack;
    }

    public int getPickupDelayTicks() {
        return pickupDelayTicks;
    }

    public void setPickupDelayTicks(int pickupDelayTicks) {
        this.pickupDelayTicks = Math.max(0, pickupDelayTicks);
    }

    public boolean canPickup() {
        return pickupDelayTicks <= 0 && !removed && !itemStack.isAir();
    }

    public void setMaxAgeTicks(int maxAgeTicks) {
        this.maxAgeTicks = Math.max(1, maxAgeTicks);
    }

    @Override
    public void tick(long time) {
        super.tick(time);
        if (removed) return;
        if (pickupDelayTicks > 0) {
            pickupDelayTicks--;
        }
        if (aliveTicks >= maxAgeTicks || itemStack.isAir()) {
            remove();
            return;
        }
        if (instance == null) return;

        // Try picking up by nearby alive player
        if (canPickup()) {
            for (Player player : instance.getPlayers()) {
                if (player.isDead() || player.getGameMode() == GameMode.SPECTATOR) continue;
                if (player.getPosition().distanceSquared(position) <= 2.25) {
                    ItemStack remainder = player.getInventory().addItemStackRemainder(itemStack);
                    if (remainder.isAir()) {
                        remove();
                        return;
                    } else if (remainder.amount() != itemStack.amount()) {
                        this.itemStack = remainder;
                    }
                }
            }
        }

        // Merge with nearby compatible ItemEntity
        if (aliveTicks % 5 == 0) {
            int maxStack = itemStack.material().maxStackSize();
            if (itemStack.amount() < maxStack) {
                for (Entity other : instance.getNearbyEntities(position, 1.5)) {
                    if (other != this && !other.isRemoved() && other instanceof ItemEntity ie) {
                        if (ie.itemStack.isSimilar(this.itemStack)
                                && this.itemStack.amount() + ie.itemStack.amount() <= maxStack) {
                            this.itemStack = this.itemStack.withAmount(this.itemStack.amount() + ie.itemStack.amount());
                            ie.remove();
                            break;
                        }
                    }
                }
            }
        }
    }

    @Override
    protected void updateNewViewer(@NotNull Player player) {
        AddItemEntityPacket packet = new AddItemEntityPacket();
        packet.setUniqueEntityId(entityId);
        packet.setRuntimeEntityId(entityId);
        packet.setItemInHand(itemStack.toBedrockItemData());
        packet.setPosition(Vector3f.from((float) position.x(), (float) position.y(), (float) position.z()));
        packet.setMotion(Vector3f.from((float) velocity.x(), (float) velocity.y(), (float) velocity.z()));
        packet.setFromFishing(false);
        player.sendPacket(packet);
    }
}
