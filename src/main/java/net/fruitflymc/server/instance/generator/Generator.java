package net.fruitflymc.server.instance.generator;

import org.jetbrains.annotations.NotNull;

/**
 * Procedural terrain generator.
 */
@FunctionalInterface
public interface Generator {

    void generate(@NotNull GenerationUnit unit);
}
