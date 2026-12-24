package net.fruitflymc.server.item;

import org.cloudburstmc.nbt.NbtMap;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Armour trim material and template pattern applied to armour pieces via smithing tables.
 * matching Bedrock NBT ({@code Trim: {Material, Pattern}}).
 */
public record ArmourTrim(@NotNull String material, @NotNull String pattern) {

    public @NotNull NbtMap toNbt() {
        return NbtMap.builder().putString("Material", material).putString("Pattern", pattern).build();
    }

    public static @Nullable ArmourTrim fromNbt(@Nullable NbtMap tag) {
        if (tag == null || tag.isEmpty()) return null;
        String mat = tag.getString("Material", "");
        String pat = tag.getString("Pattern", "");
        if (mat.isEmpty() || pat.isEmpty()) return null;
        return new ArmourTrim(mat, pat);
    }
}
