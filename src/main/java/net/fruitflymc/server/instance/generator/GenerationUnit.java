package net.fruitflymc.server.instance.generator;

import net.fruitflymc.server.coordinate.Point;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

/**
 * Represents a region being procedurally generated.
 */
public interface GenerationUnit {

    @NotNull UnitModifier modifier();

    @NotNull Point absoluteStart();

    @NotNull Point absoluteEnd();

    @NotNull Point size();

    void fork(@NotNull Consumer<GenerationUnit> consumer);
}
