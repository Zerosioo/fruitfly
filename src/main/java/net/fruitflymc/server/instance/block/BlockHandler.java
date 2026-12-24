package net.fruitflymc.server.instance.block;

import net.fruitflymc.server.coordinate.Point;
import net.fruitflymc.server.entity.Player;
import net.fruitflymc.server.instance.Instance;
import net.fruitflymc.server.item.ItemStack;
import org.jetbrains.annotations.NotNull;

/**
 * Custom behavior handler attached to a {@link Block}.
 */
public interface BlockHandler {

    @NotNull String getNamespaceId();

    default void onPlace(@NotNull Placement placement) {
    }

    default void onDestroy(@NotNull Destroy destroy) {
    }

    default boolean onInteract(@NotNull Interaction interaction) {
        return true;
    }

    default void tick(@NotNull Tick tick) {
    }

    default boolean isTickable() {
        return false;
    }

    record Placement(@NotNull Block block, @NotNull Instance instance, @NotNull Point blockPosition) {}

    record Destroy(@NotNull Block block, @NotNull Instance instance, @NotNull Point blockPosition) {}

    record Interaction(
            @NotNull Block block,
            @NotNull Instance instance,
            @NotNull Point blockPosition,
            @NotNull Player player,
            @NotNull BlockFace blockFace,
            @NotNull ItemStack itemInHand
    ) {}

    record Tick(@NotNull Block block, @NotNull Instance instance, @NotNull Point blockPosition) {}
}
