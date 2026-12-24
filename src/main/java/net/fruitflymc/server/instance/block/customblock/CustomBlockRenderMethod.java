package net.fruitflymc.server.instance.block.customblock;

import org.jetbrains.annotations.NotNull;

/**
 * Render method for custom Bedrock block materials.
 */
public enum CustomBlockRenderMethod {
    OPAQUE("opaque", true),
    ALPHA_TEST("alpha_test", false),
    BLEND("blend", false),
    DOUBLE_SIDED("double_sided", true);

    private final String id;
    private final boolean defaultAmbientOcclusion;

    CustomBlockRenderMethod(@NotNull String id, boolean defaultAmbientOcclusion) {
        this.id = id;
        this.defaultAmbientOcclusion = defaultAmbientOcclusion;
    }

    public @NotNull String id() {
        return id;
    }

    public boolean defaultAmbientOcclusion() {
        return defaultAmbientOcclusion;
    }
}
