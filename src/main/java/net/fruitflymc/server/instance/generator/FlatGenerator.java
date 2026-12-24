package net.fruitflymc.server.instance.generator;

import net.fruitflymc.server.coordinate.Pos;
import net.fruitflymc.server.instance.DimensionType;
import net.fruitflymc.server.instance.block.Block;
import net.fruitflymc.server.world.biome.Biome;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Objects;

/**
 * Superflat terrain generator filling chunks with stacked block layers and a uniform {@link Biome},
 *.
 * <p>
 * Layers are ordered from top to bottom (the last layer in the list sits at the bottom-most Y level).
 */
public final class FlatGenerator implements Generator {

    private final Biome biome;
    private final List<Block> layers;

    public FlatGenerator(@NotNull Biome biome, @NotNull List<Block> layers) {
        this.biome = Objects.requireNonNull(biome, "biome");
        this.layers = List.copyOf(Objects.requireNonNull(layers, "layers"));
    }

    public FlatGenerator(@NotNull Biome biome, @NotNull Block... layers) {
        this(biome, List.of(layers));
    }

    public static @NotNull FlatGenerator defaultOverworld() {
        return new FlatGenerator(Biome.PLAINS, Block.GRASS_BLOCK, Block.DIRT, Block.DIRT, Block.BEDROCK);
    }

    public @NotNull Biome getBiome() {
        return biome;
    }

    public @NotNull List<Block> getLayers() {
        return layers;
    }

    @Override
    public void generate(@NotNull GenerationUnit unit) {
        UnitModifier modifier = unit.modifier();
        modifier.fillBiome(biome);

        int minY = unit.absoluteStart().blockY();
        int maxY = unit.absoluteEnd().blockY();
        int n = layers.size();
        for (int i = 0; i < n; i++) {
            int y = minY + i;
            if (y >= maxY) {
                break;
            }
            Block layerBlock = layers.get(n - 1 - i);
            if (!layerBlock.isAir()) {
                modifier.fillHeight(y, y + 1, layerBlock);
            }
        }
    }

    public @NotNull Pos defaultSpawn(@NotNull DimensionType dimension) {
        return new Pos(0, dimension.minY() + layers.size() + 1, 0);
    }
}
