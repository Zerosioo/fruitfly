package net.fruitflymc.server.sound;

import org.jetbrains.annotations.NotNull;

public record Sound(@NotNull String name, float volume, float pitch) {

    public static @NotNull Sound sound(@NotNull String name, float volume, float pitch) {
        return new Sound(name, volume, pitch);
    }

    public static @NotNull Sound sound(@NotNull String name) {
        return new Sound(name, 1.0f, 1.0f);
    }

    public static @NotNull Sound custom(@NotNull String name, float volume, float pitch) {
        return new Sound(name, volume, pitch);
    }

    public static final Sound LEVEL_UP = sound("random.levelup");
    public static final Sound EXPERIENCE = sound("random.orb");
    public static final Sound POP = sound("random.pop");
    public static final Sound EXPLODE = sound("random.explode");
    public static final Sound THUNDER = sound("ambient.weather.thunder");
    public static final Sound LIGHTNING_IMPACT = sound("ambient.weather.lightning.impact");
    public static final Sound CLICK = sound("random.click");
    public static final Sound FIZZ = sound("random.fizz");
    public static final Sound BURP = sound("random.burp");
    public static final Sound TOTEM = sound("random.totem");
    public static final Sound GLASS_BREAK = sound("random.glass");
    public static final Sound ANVIL_LAND = sound("random.anvil_land");
    public static final Sound ANVIL_USE = sound("random.anvil_use");
    public static final Sound ANVIL_BREAK = sound("random.anvil_break");
    public static final Sound CHEST_OPEN = sound("random.chestopen");
    public static final Sound CHEST_CLOSE = sound("random.chestclosed");
    public static final Sound ENDER_CHEST_OPEN = sound("random.enderchestopen");
    public static final Sound ENDER_CHEST_CLOSE = sound("random.enderchestclosed");
    public static final Sound BARREL_OPEN = sound("block.barrel.open");
    public static final Sound BARREL_CLOSE = sound("block.barrel.close");
    public static final Sound SHULKER_BOX_OPEN = sound("random.shulkerboxopen");
    public static final Sound SHULKER_BOX_CLOSE = sound("random.shulkerboxclosed");
    public static final Sound DOOR_OPEN = sound("random.door_open");
    public static final Sound DOOR_CLOSE = sound("random.door_close");
    public static final Sound IGNITE = sound("fire.ignite");
    public static final Sound TNT = sound("random.fuse");
    public static final Sound FIRE_EXTINGUISH = sound("random.fizz");
    public static final Sound POTION_BREWED = sound("random.potion.brewed");
    public static final Sound ENDER_EYE_PLACED = sound("block.end_portal_frame.fill");
    public static final Sound END_PORTAL_CREATED = sound("block.end_portal.spawn");
    public static final Sound BOW_SHOOT = sound("random.bow");
    public static final Sound ARROW_HIT = sound("random.bowhit");
    public static final Sound TELEPORT = sound("mob.endermen.portal");
    public static final Sound ITEM_BREAK = sound("random.break");
    public static final Sound FIREWORK_LAUNCH = sound("firework.launch");
    public static final Sound FIREWORK_BLAST = sound("firework.blast");
    public static final Sound FIREWORK_HUGE_BLAST = sound("firework.large_blast");
    public static final Sound FIREWORK_TWINKLE = sound("firework.twinkle");
    public static final Sound USE_SPYGLASS = sound("item.spyglass.use");
    public static final Sound STOP_USING_SPYGLASS = sound("item.spyglass.stop_using");
    public static final Sound BUCKET_FILL_WATER = sound("bucket.fill_water");
    public static final Sound BUCKET_EMPTY_WATER = sound("bucket.empty_water");
    public static final Sound BUCKET_FILL_LAVA = sound("bucket.fill_lava");
    public static final Sound BUCKET_EMPTY_LAVA = sound("bucket.empty_lava");
    public static final Sound EQUIP_DIAMOND = sound("armor.equip_diamond");

    public static @NotNull Sound note(@NotNull SoundInstrument instrument, int pitchStep) {
        float pitch = (float) Math.pow(2.0, (pitchStep - 12) / 12.0);
        return new Sound(instrument.soundIdentifier(), 1.0f, pitch);
    }

    public static @NotNull Sound musicDisc(@NotNull MusicDisc disc) {
        return new Sound("record." + disc.id(), 1.0f, 1.0f);
    }

    public static @NotNull Sound goatHorn(@NotNull GoatHornType horn) {
        return new Sound("horn.call." + horn.id(), 1.0f, 1.0f);
    }
}
