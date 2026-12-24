package net.fruitflymc.server.sound;

import org.jetbrains.annotations.NotNull;

/**
 * Note block instruments.
 */
public enum SoundInstrument {
    PIANO(0, "note.harp"),
    BASS_DRUM(1, "note.bd"),
    SNARE(2, "note.snare"),
    CLICKS_AND_STICKS(3, "note.hat"),
    BASS(4, "note.bass"),
    FLUTE(5, "note.flute"),
    BELL(6, "note.bell"),
    GUITAR(7, "note.guitar"),
    CHIMES(8, "note.chime"),
    XYLOPHONE(9, "note.xylophone"),
    IRON_XYLOPHONE(10, "note.iron_xylophone"),
    COW_BELL(11, "note.cow_bell"),
    DIDGERIDOO(12, "note.didgeridoo"),
    BIT(13, "note.bit"),
    BANJO(14, "note.banjo"),
    PLING(15, "note.pling");

    private final int id;
    private final String soundIdentifier;

    SoundInstrument(int id, @NotNull String soundIdentifier) {
        this.id = id;
        this.soundIdentifier = soundIdentifier;
    }

    public int id() {
        return id;
    }

    public @NotNull String soundIdentifier() {
        return soundIdentifier;
    }
}
