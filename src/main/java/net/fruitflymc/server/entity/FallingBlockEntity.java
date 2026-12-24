package net.fruitflymc.server.entity;

import net.fruitflymc.server.coordinate.Vec;
import net.fruitflymc.server.instance.block.Block;
import net.fruitflymc.server.item.ItemStack;
import net.fruitflymc.server.item.Material;
import org.jetbrains.annotations.NotNull;

/**
 * Falling block entity (sand, gravel, concrete powder, anvil)
 *.
 */
public class FallingBlockEntity extends Entity {

    private final Block block;

    public FallingBlockEntity(@NotNull Block block) {
        super(EntityType.FALLING_BLOCK);
        this.block = block;
        this.onGround = false;
    }

    public @NotNull Block getBlock() {
        return block;
    }

    @Override
    public void tick(long time) {
        super.tick(time);
        if (removed || instance == null) return;
        if (onGround) {
            int bx = position.blockX();
            int by = position.blockY();
            int bz = position.blockZ();
            Block existing = instance.getBlock(bx, by, bz);
            if (existing.isAir() || existing.isLiquid()) {
                instance.setBlock(bx, by, bz, block);
            } else {
                ItemEntity drop = new ItemEntity(ItemStack.of(Material.fromNamespaceIdOrRegister(block.name()), 1));
                drop.setInstance(instance, position);
            }
            remove();
        } else if (position.y() < instance.getDimensionType().minY() - 16) {
            remove();
        } else {
            // Check below
            Block below = instance.getBlock(position.blockX(), position.blockY() - 1, position.blockZ());
            if (below.isSolid() && velocity.y() <= 0) {
                velocity = Vec.ZERO;
                onGround = true;
            }
        }
    }
}
