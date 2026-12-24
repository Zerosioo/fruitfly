package net.fruitflymc.server.item;

import org.jetbrains.annotations.NotNull;

public enum WrittenBookGeneration {
    ORIGINAL(0, "original"),
    COPY_OF_ORIGINAL(1, "copy of original"),
    COPY_OF_COPY(2, "copy of copy"),
    TATTERED(3, "tattered");

    private final int id;
    private final String label;

    WrittenBookGeneration(int id, @NotNull String label) {
        this.id = id;
        this.label = label;
    }

    public int id() { return id; }
    public @NotNull String label() { return label; }

    public static @NotNull WrittenBookGeneration fromId(int id) {
        WrittenBookGeneration[] all = values();
        return (id >= 0 && id < all.length) ? all[id] : ORIGINAL;
    }
}
