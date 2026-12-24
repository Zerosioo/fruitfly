package net.fruitflymc.server.instance;

import org.jetbrains.annotations.NotNull;

/**
 * Defines world vertical bounds and Bedrock dimension IDs,
 *.
 */
public record DimensionType(
        @NotNull String name,
        int bedrockDimensionId,
        int minY,
        int height,
        boolean hasSkylight,
        boolean ceiling
) {

    public static final DimensionType OVERWORLD = new DimensionType("minecraft:overworld", 0, -64, 384, true, false);
    public static final DimensionType NETHER = new DimensionType("minecraft:the_nether", 1, 0, 128, false, true);
    public static final DimensionType END = new DimensionType("minecraft:the_end", 2, 0, 256, false, false);

    public int maxY() {
        return minY + height;
    }

    public int minSection() {
        return Math.floorDiv(minY, 16);
    }

    public int maxSection() {
        return Math.floorDiv(maxY(), 16);
    }

    public int sectionCount() {
        return maxSection() - minSection();
    }

    public static @NotNull Builder builder(@NotNull String name) {
        return new Builder(name);
    }

    public static final class Builder {
        private final String name;
        private int bedrockDimensionId = 0;
        private int minY = -64;
        private int height = 384;
        private boolean hasSkylight = true;
        private boolean ceiling = false;

        private Builder(@NotNull String name) {
            this.name = name;
        }

        public @NotNull Builder bedrockDimensionId(int bedrockDimensionId) {
            this.bedrockDimensionId = bedrockDimensionId;
            return this;
        }

        public @NotNull Builder minY(int minY) {
            this.minY = minY;
            return this;
        }

        public @NotNull Builder height(int height) {
            this.height = height;
            return this;
        }

        public @NotNull Builder skylight(boolean hasSkylight) {
            this.hasSkylight = hasSkylight;
            return this;
        }

        public @NotNull Builder ceiling(boolean ceiling) {
            this.ceiling = ceiling;
            return this;
        }

        public @NotNull DimensionType build() {
            return new DimensionType(name, bedrockDimensionId, minY, height, hasSkylight, ceiling);
        }
    }
}
