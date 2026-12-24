package net.fruitflymc.server.item;

import net.fruitflymc.server.instance.block.Colour;
import org.cloudburstmc.nbt.NbtMap;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Single firework explosion configuration with Bedrock NBT encoding/decoding
 *.
 */
public record FireworkExplosion(
        @NotNull FireworkShape shape,
        @NotNull Colour colour,
        @Nullable Colour fade,
        boolean twinkle,
        boolean trail
) {
    public @NotNull NbtMap toNbt() {
        byte[] col = new byte[]{(byte) colour.id()};
        byte[] fadeArr = fade != null ? new byte[]{(byte) fade.id()} : new byte[0];
        return NbtMap.builder().putByte("FireworkType", (byte) shape.id()).putByteArray("FireworkColor", col).putByteArray("FireworkFade", fadeArr).putByte("FireworkFlicker", (byte) (twinkle ? 1 : 0)).putByte("FireworkTrail", (byte) (trail ? 1 : 0)).build();
    }

    public static @NotNull FireworkExplosion fromNbt(@NotNull NbtMap tag) {
        FireworkShape shape = FireworkShape.fromId(tag.getByte("FireworkType", (byte) 0));
        byte[] cols = tag.getByteArray("FireworkColor");
        Colour colour = (cols != null && cols.length > 0) ? Colour.fromId(cols[0] & 0xFF) : Colour.WHITE;
        byte[] fades = tag.getByteArray("FireworkFade");
        Colour fade = (fades != null && fades.length > 0) ? Colour.fromId(fades[0] & 0xFF) : null;
        boolean flicker = tag.getByte("FireworkFlicker", (byte) 0) != 0;
        boolean trail = tag.getByte("FireworkTrail", (byte) 0) != 0;
        return new FireworkExplosion(shape, colour, fade, flicker, trail);
    }
}
