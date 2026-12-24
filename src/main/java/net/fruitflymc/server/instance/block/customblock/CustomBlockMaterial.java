package net.fruitflymc.server.instance.block.customblock;

import org.cloudburstmc.nbt.NbtMap;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

/**
 * Material definition for a face/part of a custom Bedrock block.
 */
public record CustomBlockMaterial(
        @NotNull String texture,
        @NotNull CustomBlockRenderMethod renderMethod,
        boolean faceDimming,
        float ambientOcclusion
) {

    public CustomBlockMaterial {
        Objects.requireNonNull(texture, "texture");
        Objects.requireNonNull(renderMethod, "renderMethod");
    }

    public static @NotNull CustomBlockMaterial of(@NotNull String texture, @NotNull CustomBlockRenderMethod method) {
        return new CustomBlockMaterial(texture, method, true, method.defaultAmbientOcclusion() ? 1.0f : 0.0f);
    }

    public @NotNull CustomBlockMaterial withFaceDimming(boolean faceDimming) {
        return new CustomBlockMaterial(texture, renderMethod, faceDimming, ambientOcclusion);
    }

    public @NotNull CustomBlockMaterial withAmbientOcclusion(float ambientOcclusion) {
        return new CustomBlockMaterial(texture, renderMethod, faceDimming, ambientOcclusion);
    }

    public @NotNull NbtMap toNbt() {
        return NbtMap.builder().putString("texture", texture).putString("render_method", renderMethod.id()).putBoolean("face_dimming", faceDimming).putFloat("ambient_occlusion", ambientOcclusion).build();
    }
}
