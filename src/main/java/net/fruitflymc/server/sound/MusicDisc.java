package net.fruitflymc.server.sound;

import org.jetbrains.annotations.NotNull;

/**
 * Music disc types.
 */
public enum MusicDisc {
    DISC_13(0, "13", "13", "C418"),
    DISC_CAT(1, "cat", "cat", "C418"),
    DISC_BLOCKS(2, "blocks", "blocks", "C418"),
    DISC_CHIRP(3, "chirp", "chirp", "C418"),
    DISC_FAR(4, "far", "far", "C418"),
    DISC_MALL(5, "mall", "mall", "C418"),
    DISC_MELLOHI(6, "mellohi", "mellohi", "C418"),
    DISC_STAL(7, "stal", "stal", "C418"),
    DISC_STRAD(8, "strad", "strad", "C418"),
    DISC_WARD(9, "ward", "ward", "C418"),
    DISC_11(10, "11", "11", "C418"),
    DISC_WAIT(11, "wait", "wait", "C418"),
    DISC_OTHERSIDE(12, "otherside", "otherside", "Lena Raine"),
    DISC_PIGSTEP(13, "pigstep", "Pigstep", "Lena Raine"),
    DISC_5(14, "5", "5", "Samuel Aberg"),
    DISC_RELIC(15, "relic", "Relic", "Aaron Cherof"),
    DISC_CREATOR(16, "creator", "Creator", "Lena Raine"),
    DISC_CREATOR_MUSIC_BOX(17, "creator_music_box", "Creator (Music Box)", "Lena Raine"),
    DISC_PRECIPICE(18, "precipice", "Precipice", "Aaron Cherof"),
    DISC_TEARS(19, "tears", "Tears", "Amos Roddy"),
    DISC_LAVA_CHICKEN(20, "lava_chicken", "Lava Chicken", "Hyper Potions");

    private final int numericId;
    private final String id;
    private final String displayName;
    private final String author;

    MusicDisc(int numericId, @NotNull String id, @NotNull String displayName, @NotNull String author) {
        this.numericId = numericId;
        this.id = id;
        this.displayName = displayName;
        this.author = author;
    }

    public int numericId() {
        return numericId;
    }

    public @NotNull String id() {
        return id;
    }

    public @NotNull String displayName() {
        return displayName;
    }

    public @NotNull String author() {
        return author;
    }
}
