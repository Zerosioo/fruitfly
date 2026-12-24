package net.fruitflymc.server.item;

import net.fruitflymc.server.instance.block.Colour;
import net.fruitflymc.server.instance.block.WoodType;
import net.fruitflymc.server.sound.MusicDisc;
import org.jetbrains.annotations.NotNull;

/**
 * Typed item material factories.
 * All returned {@link Material} instances resolve against {@link VanillaItemRegistry}.
 */
public final class Materials {

    private Materials() {
    }

    public static @NotNull Material dye(@NotNull Colour colour) {
        return Material.fromNamespaceIdOrRegister("minecraft:" + colour.bedrockName() + "_dye");
    }

    public static @NotNull Material banner(@NotNull Colour colour) {
        return Material.fromNamespaceIdOrRegister("minecraft:banner");
    }

    public static @NotNull Material bed(@NotNull Colour colour) {
        return Material.fromNamespaceIdOrRegister("minecraft:bed");
    }

    public static @NotNull Material boat(@NotNull WoodType wood, boolean chest) {
        String id = switch (wood) {
            case BAMBOO -> chest ? "minecraft:bamboo_chest_raft" : "minecraft:bamboo_raft";
            default -> "minecraft:" + wood.bedrockName() + (chest ? "_chest_boat" : "_boat");
        };
        return Material.fromNamespaceIdOrRegister(id);
    }

    public static @NotNull Material sword(@NotNull ToolTier tier) {
        return Material.fromNamespaceIdOrRegister("minecraft:" + tier.bedrockName() + "_sword");
    }

    public static @NotNull Material pickaxe(@NotNull ToolTier tier) {
        return Material.fromNamespaceIdOrRegister("minecraft:" + tier.bedrockName() + "_pickaxe");
    }

    public static @NotNull Material axe(@NotNull ToolTier tier) {
        return Material.fromNamespaceIdOrRegister("minecraft:" + tier.bedrockName() + "_axe");
    }

    public static @NotNull Material shovel(@NotNull ToolTier tier) {
        return Material.fromNamespaceIdOrRegister("minecraft:" + tier.bedrockName() + "_shovel");
    }

    public static @NotNull Material hoe(@NotNull ToolTier tier) {
        return Material.fromNamespaceIdOrRegister("minecraft:" + tier.bedrockName() + "_hoe");
    }

    public static @NotNull Material helmet(@NotNull ArmourTier tier) {
        if (tier == ArmourTier.TURTLE) return Material.fromNamespaceIdOrRegister("minecraft:turtle_helmet");
        return Material.fromNamespaceIdOrRegister("minecraft:" + tier.bedrockName() + "_helmet");
    }

    public static @NotNull Material chestplate(@NotNull ArmourTier tier) {
        return Material.fromNamespaceIdOrRegister("minecraft:" + tier.bedrockName() + "_chestplate");
    }

    public static @NotNull Material leggings(@NotNull ArmourTier tier) {
        return Material.fromNamespaceIdOrRegister("minecraft:" + tier.bedrockName() + "_leggings");
    }

    public static @NotNull Material boots(@NotNull ArmourTier tier) {
        return Material.fromNamespaceIdOrRegister("minecraft:" + tier.bedrockName() + "_boots");
    }

    public static @NotNull Material smithingTemplate(@NotNull SmithingTemplateType type) {
        return Material.fromNamespaceIdOrRegister(type.itemNamespaceId());
    }

    public static @NotNull Material sherd(@NotNull SherdType type) {
        return Material.fromNamespaceIdOrRegister(type.itemNamespaceId());
    }

    public static @NotNull Material musicDisc(@NotNull MusicDisc disc) {
        return Material.fromNamespaceIdOrRegister("minecraft:music_disc_" + disc.id());
    }

    public static @NotNull Material fireworkRocket() {
        return Material.FIREWORK_ROCKET;
    }

    public static @NotNull Material fireworkStar() {
        return Material.fromNamespaceIdOrRegister("minecraft:firework_star");
    }

    public static @NotNull Material copperIngot() {
        return Material.fromNamespaceIdOrRegister("minecraft:copper_ingot");
    }

    public static @NotNull Material copperNugget() {
        return Material.fromNamespaceIdOrRegister("minecraft:copper_nugget");
    }

    public static @NotNull Material writtenBook() {
        return Material.fromNamespaceIdOrRegister("minecraft:written_book");
    }

    public static @NotNull Material writableBook() {
        return Material.fromNamespaceIdOrRegister("minecraft:writable_book");
    }

    public static @NotNull Material suspiciousStew() {
        return Material.fromNamespaceIdOrRegister("minecraft:suspicious_stew");
    }

    public static @NotNull Material netherStar() {
        return Material.NETHER_STAR;
    }
}
