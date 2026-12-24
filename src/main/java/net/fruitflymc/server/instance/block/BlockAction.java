package net.fruitflymc.server.instance.block;

import org.jetbrains.annotations.NotNull;

/**
 * Block animation / action packets sent via Bedrock {@code BlockEventPacket},
 *.
 */
public sealed interface BlockAction permits
        BlockAction.Open,
        BlockAction.Close,
        BlockAction.StartCrack,
        BlockAction.StopCrack,
        BlockAction.ContinueCrack,
        BlockAction.Note {

    record Open() implements BlockAction {}
    record Close() implements BlockAction {}
    record StartCrack(double breakTimeSeconds) implements BlockAction {}
    record StopCrack() implements BlockAction {}
    record ContinueCrack(double breakTimeSeconds) implements BlockAction {}
    record Note(@NotNull net.fruitflymc.server.sound.SoundInstrument instrument, int pitch) implements BlockAction {}
}
