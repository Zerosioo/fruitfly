package net.fruitflymc.server.instance.generator;

import net.fruitflymc.server.coordinate.Point;
import net.fruitflymc.server.instance.block.Block;
import net.fruitflymc.server.world.biome.Biome;
import org.jetbrains.annotations.NotNull;

/**
 * Mutable block and biome writer passed by {@link GenerationUnit#modifier()}.
 */
public interface UnitModifier {

    void setBlock(int x, int y, int z, @NotNull Block block);

    default void setBlock(@NotNull Point point, @NotNull Block block) {
        setBlock(point.blockX(), point.blockY(), point.blockZ(), block);
    }

    void fillHeight(int minHeight, int maxHeight, @NotNull Block block);

    void fill(@NotNull Block block);

    void fill(@NotNull Point start, @NotNull Point end, @NotNull Block block);

    void setBiome(int x, int y, int z, @NotNull Biome biome);

    void fillBiome(@NotNull Biome biome);
}
