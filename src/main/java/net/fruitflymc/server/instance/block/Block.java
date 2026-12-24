package net.fruitflymc.server.instance.block;

import net.fruitflymc.server.coordinate.Point;
import net.fruitflymc.server.instance.block.model.BlockModel;
import net.fruitflymc.server.instance.block.model.BlockModels;
import net.fruitflymc.server.tag.Tag;
import net.fruitflymc.server.tag.TagReadable;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Map;

/**
 * Immutable flyweight block state representation.
 * Built-in Bedrock blocks are exposed as constants (e.g. {@link #STONE}, {@link #GRASS_BLOCK}),
 * parameterized vanilla factories via {@link Blocks}, and all vanilla states are resolved lazily
 * from {@link VanillaBlockRegistry}.
 */
public sealed interface Block extends TagReadable permits BlockImpl {

    Block AIR = BlockImpl.register("minecraft:air", false, false, true);
    Block STONE = BlockImpl.register("minecraft:stone", true, false, false);
    Block SMOOTH_STONE = BlockImpl.register("minecraft:smooth_stone", true, false, false);
    Block GRANITE = BlockImpl.register("minecraft:granite", true, false, false);
    Block DIORITE = BlockImpl.register("minecraft:diorite", true, false, false);
    Block ANDESITE = BlockImpl.register("minecraft:andesite", true, false, false);
    Block GRASS_BLOCK = BlockImpl.register("minecraft:grass_block", true, false, false);
    Block DIRT = BlockImpl.register("minecraft:dirt", true, false, false);
    Block COBBLESTONE = BlockImpl.register("minecraft:cobblestone", true, false, false);
    Block MOSSY_COBBLESTONE = BlockImpl.register("minecraft:mossy_cobblestone", true, false, false);
    Block STONE_BRICKS = BlockImpl.register("minecraft:stonebrick", true, false, false);
    Block OAK_PLANKS = BlockImpl.register("minecraft:oak_planks", true, false, false);
    Block BEDROCK = BlockImpl.register("minecraft:bedrock", true, false, false);
    Block WATER = BlockImpl.register("minecraft:water", false, true, false);
    Block LAVA = BlockImpl.register("minecraft:lava", false, true, false);
    Block SAND = BlockImpl.register("minecraft:sand", true, false, false);
    Block RED_SAND = BlockImpl.register("minecraft:red_sand", true, false, false);
    Block GRAVEL = BlockImpl.register("minecraft:gravel", true, false, false);
    Block GOLD_ORE = BlockImpl.register("minecraft:gold_ore", true, false, false);
    Block IRON_ORE = BlockImpl.register("minecraft:iron_ore", true, false, false);
    Block COAL_ORE = BlockImpl.register("minecraft:coal_ore", true, false, false);
    Block DIAMOND_ORE = BlockImpl.register("minecraft:diamond_ore", true, false, false);
    Block DEEPSLATE = BlockImpl.register("minecraft:deepslate", true, false, false);
    Block DEEPSLATE_DIAMOND_ORE = BlockImpl.register("minecraft:deepslate_diamond_ore", true, false, false);
    Block OAK_LOG = BlockImpl.register("minecraft:oak_log", true, false, false);
    Block OAK_LEAVES = BlockImpl.register("minecraft:oak_leaves", true, false, false);
    Block GLASS = BlockImpl.register("minecraft:glass", true, false, false);
    Block WHITE_WOOL = BlockImpl.register("minecraft:white_wool", true, false, false);
    Block GOLD_BLOCK = BlockImpl.register("minecraft:gold_block", true, false, false);
    Block IRON_BLOCK = BlockImpl.register("minecraft:iron_block", true, false, false);
    Block DIAMOND_BLOCK = BlockImpl.register("minecraft:diamond_block", true, false, false);
    Block BRICKS = BlockImpl.register("minecraft:brick_block", true, false, false);
    Block OBSIDIAN = BlockImpl.register("minecraft:obsidian", true, false, false);
    Block CRYING_OBSIDIAN = BlockImpl.register("minecraft:crying_obsidian", true, false, false);
    Block TORCH = BlockImpl.register("minecraft:torch", false, false, false);
    Block FIRE = BlockImpl.register("minecraft:fire", false, false, false);
    Block CHEST = BlockImpl.register("minecraft:chest", true, false, false);
    Block ENDER_CHEST = BlockImpl.register("minecraft:ender_chest", true, false, false);
    Block CRAFTING_TABLE = BlockImpl.register("minecraft:crafting_table", true, false, false);
    Block FURNACE = BlockImpl.register("minecraft:furnace", true, false, false);
    Block BREWING_STAND = BlockImpl.register("minecraft:brewing_stand", true, false, false);
    Block ANVIL = BlockImpl.register("minecraft:anvil", true, false, false);
    Block ENCHANTING_TABLE = BlockImpl.register("minecraft:enchanting_table", true, false, false);
    Block GLOWSTONE = BlockImpl.register("minecraft:glowstone", true, false, false);
    Block NETHERRACK = BlockImpl.register("minecraft:netherrack", true, false, false);
    Block SOUL_SAND = BlockImpl.register("minecraft:soul_sand", true, false, false);
    Block BASALT = BlockImpl.register("minecraft:basalt", true, false, false);
    Block BLACKSTONE = BlockImpl.register("minecraft:blackstone", true, false, false);
    Block END_STONE = BlockImpl.register("minecraft:end_stone", true, false, false);
    Block NETHER_PORTAL = BlockImpl.register("minecraft:portal", false, false, false);
    Block END_PORTAL = BlockImpl.register("minecraft:end_portal", false, false, false);
    Block END_PORTAL_FRAME = BlockImpl.register("minecraft:end_portal_frame", true, false, false);
    Block QUARTZ_BLOCK = BlockImpl.register("minecraft:quartz_block", true, false, false);
    Block SEA_LANTERN = BlockImpl.register("minecraft:sea_lantern", true, false, false);
    Block BARRIER = BlockImpl.register("minecraft:barrier", true, false, false);
    Block SNOW = BlockImpl.register("minecraft:snow", true, false, false);
    Block ICE = BlockImpl.register("minecraft:ice", true, false, false);
    Block PACKED_ICE = BlockImpl.register("minecraft:packed_ice", true, false, false);
    Block BLUE_ICE = BlockImpl.register("minecraft:blue_ice", true, false, false);
    Block CLAY = BlockImpl.register("minecraft:clay", true, false, false);
    Block SANDSTONE = BlockImpl.register("minecraft:sandstone", true, false, false);
    Block TERRACOTTA = BlockImpl.register("minecraft:hardened_clay", true, false, false);
    Block EMERALD_BLOCK = BlockImpl.register("minecraft:emerald_block", true, false, false);
    Block REDSTONE_BLOCK = BlockImpl.register("minecraft:redstone_block", true, false, false);
    Block REDSTONE_WIRE = BlockImpl.register("minecraft:redstone_wire", false, false, false);
    Block REDSTONE_TORCH = BlockImpl.register("minecraft:redstone_torch", false, false, false);
    Block UNLIT_REDSTONE_TORCH = BlockImpl.register("minecraft:unlit_redstone_torch", false, false, false);
    Block REDSTONE_LAMP = BlockImpl.register("minecraft:redstone_lamp", true, false, false);
    Block LIT_REDSTONE_LAMP = BlockImpl.register("minecraft:lit_redstone_lamp", true, false, false);
    Block TNT = BlockImpl.register("minecraft:tnt", true, false, false);
    Block BED = BlockImpl.register("minecraft:bed", true, false, false);
    Block SHORT_GRASS = BlockImpl.register("minecraft:short_grass", false, false, false);
    Block TALL_GRASS = BlockImpl.register("minecraft:tallgrass", false, false, false);
    Block SLIME = BlockImpl.register("minecraft:slime", true, false, false);
    Block MAGMA = BlockImpl.register("minecraft:magma", true, false, false);
    Block LANTERN = BlockImpl.register("minecraft:lantern", false, false, false);
    Block CAMPFIRE = BlockImpl.register("minecraft:campfire", true, false, false);

    @NotNull String name();

    default @NotNull String namespace() {
        String n = name();
        int idx = n.indexOf(':');
        return idx >= 0 ? n.substring(0, idx) : "minecraft";
    }

    int id();

    int stateId();

    boolean isSolid();

    boolean isLiquid();

    boolean isAir();

    @NotNull Block defaultState();

    @NotNull Map<String, String> properties();

    @Nullable String getProperty(@NotNull String key);

    @Contract(pure = true)
    @NotNull Block withProperty(@NotNull String key, @NotNull String value);

    @Contract(pure = true)
    @NotNull Block withProperties(@NotNull Map<String, String> properties);

    @Contract(pure = true)
    <T> @NotNull Block withTag(@NotNull Tag<T> tag, @Nullable T value);

    @Contract(pure = true)
    @NotNull Block withHandler(@Nullable BlockHandler handler);

    @Nullable BlockHandler handler();

    default boolean compare(@NotNull Block other) {
        return id() == other.id();
    }

    default @NotNull BlockModel model() {
        return BlockModels.forBlock(this);
    }

    default @NotNull BreakInfo breakInfo() {
        return BlockProperties.breakInfo(this);
    }

    default int lightEmission() {
        return BlockProperties.lightEmission(this);
    }

    default int lightFilter() {
        return BlockProperties.lightFilter(this);
    }

    default float friction() {
        return BlockProperties.friction(this);
    }

    default @NotNull BlockProperties.Flammability flammability() {
        return BlockProperties.flammability(this);
    }

    default boolean isFlammable() {
        return flammability().isFlammable();
    }

    default double hardness() {
        return breakInfo().hardness();
    }

    default double blastResistance() {
        return switch (name()) {
            case "minecraft:air" -> 0.0;
            case "minecraft:bedrock", "minecraft:barrier", "minecraft:end_portal", "minecraft:end_portal_frame", "minecraft:portal" -> 3_600_000.0;
            case "minecraft:obsidian", "minecraft:crying_obsidian", "minecraft:respawn_anchor", "minecraft:enchanting_table", "minecraft:anvil" -> 1200.0;
            case "minecraft:water", "minecraft:lava" -> 100.0;
            case "minecraft:ender_chest" -> 600.0;
            case "minecraft:stone", "minecraft:cobblestone", "minecraft:stonebrick", "minecraft:deepslate",
                 "minecraft:iron_block", "minecraft:gold_block", "minecraft:diamond_block", "minecraft:emerald_block",
                 "minecraft:brick_block", "minecraft:redstone_block" -> 6.0;
            case "minecraft:sand", "minecraft:dirt", "minecraft:grass_block", "minecraft:gravel" -> 0.5;
            case "minecraft:tnt", "minecraft:glass", "minecraft:short_grass", "minecraft:tallgrass", "minecraft:fire" -> 0.0;
            default -> isSolid() ? 3.0 : 0.0;
        };
    }

    static @Nullable Block fromNamespaceId(@NotNull String namespaceId) {
        return BlockImpl.fromNamespaceId(namespaceId);
    }

    static @NotNull Block fromNamespaceIdOrRegister(@NotNull String namespaceId) {
        return BlockImpl.fromNamespaceIdOrRegister(namespaceId);
    }

    static @NotNull Block registerCustom(@NotNull String namespaceId, boolean solid, boolean liquid) {
        return BlockImpl.register(namespaceId, solid, liquid, false);
    }

    static @NotNull Block fromStateId(int stateId) {
        return BlockImpl.fromStateId(stateId);
    }

    static @NotNull Collection<Block> values() {
        return BlockImpl.values();
    }

    interface Getter {
        @NotNull Block getBlock(int x, int y, int z);

        default @NotNull Block getBlock(@NotNull Point point) {
            return getBlock(point.blockX(), point.blockY(), point.blockZ());
        }
    }

    interface Setter {
        void setBlock(int x, int y, int z, @NotNull Block block);

        default void setBlock(@NotNull Point point, @NotNull Block block) {
            setBlock(point.blockX(), point.blockY(), point.blockZ(), block);
        }
    }
}
