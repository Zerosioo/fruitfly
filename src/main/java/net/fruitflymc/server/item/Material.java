package net.fruitflymc.server.item;

import net.fruitflymc.server.instance.block.Block;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Collections;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Flyweight Bedrock item/block material definition.
 */
public final class Material {

    private static final AtomicInteger NEXT_ID = new AtomicInteger(0);
    private static final Map<String, Material> BY_NAME = new ConcurrentHashMap<>();
    private static final Map<Integer, Material> BY_ID = new ConcurrentHashMap<>();

    public static final Material AIR = register("minecraft:air", 0, Block.AIR);
    public static final Material STONE = register("minecraft:stone", 64, Block.STONE);
    public static final Material GRASS_BLOCK = register("minecraft:grass_block", 64, Block.GRASS_BLOCK);
    public static final Material DIRT = register("minecraft:dirt", 64, Block.DIRT);
    public static final Material COBBLESTONE = register("minecraft:cobblestone", 64, Block.COBBLESTONE);
    public static final Material OAK_PLANKS = register("minecraft:oak_planks", 64, Block.OAK_PLANKS);
    public static final Material BEDROCK = register("minecraft:bedrock", 64, Block.BEDROCK);
    public static final Material SAND = register("minecraft:sand", 64, Block.SAND);
    public static final Material GRAVEL = register("minecraft:gravel", 64, Block.GRAVEL);
    public static final Material OAK_LOG = register("minecraft:oak_log", 64, Block.OAK_LOG);
    public static final Material GLASS = register("minecraft:glass", 64, Block.GLASS);
    public static final Material WHITE_WOOL = register("minecraft:white_wool", 64, Block.WHITE_WOOL);
    public static final Material GOLD_BLOCK = register("minecraft:gold_block", 64, Block.GOLD_BLOCK);
    public static final Material IRON_BLOCK = register("minecraft:iron_block", 64, Block.IRON_BLOCK);
    public static final Material DIAMOND_BLOCK = register("minecraft:diamond_block", 64, Block.DIAMOND_BLOCK);
    public static final Material EMERALD_BLOCK = register("minecraft:emerald_block", 64, Block.EMERALD_BLOCK);
    public static final Material REDSTONE_BLOCK = register("minecraft:redstone_block", 64, Block.REDSTONE_BLOCK);
    public static final Material OBSIDIAN = register("minecraft:obsidian", 64, Block.OBSIDIAN);
    public static final Material TORCH = register("minecraft:torch", 64, Block.TORCH);
    public static final Material CHEST = register("minecraft:chest", 64, Block.CHEST);
    public static final Material ENDER_CHEST = register("minecraft:ender_chest", 64, Block.ENDER_CHEST);
    public static final Material CRAFTING_TABLE = register("minecraft:crafting_table", 64, Block.CRAFTING_TABLE);
    public static final Material FURNACE = register("minecraft:furnace", 64, Block.FURNACE);
    public static final Material BREWING_STAND = register("minecraft:brewing_stand", 64, Block.BREWING_STAND);
    public static final Material ANVIL = register("minecraft:anvil", 64, Block.ANVIL);
    public static final Material ENCHANTING_TABLE = register("minecraft:enchanting_table", 64, Block.ENCHANTING_TABLE);
    public static final Material GLOWSTONE = register("minecraft:glowstone", 64, Block.GLOWSTONE);
    public static final Material NETHERRACK = register("minecraft:netherrack", 64, Block.NETHERRACK);
    public static final Material END_STONE = register("minecraft:end_stone", 64, Block.END_STONE);
    public static final Material TNT = register("minecraft:tnt", 64, Block.TNT);
    public static final Material BARRIER = register("minecraft:barrier", 64, Block.BARRIER);

    // Common Bedrock items, tools, armor, consumables, potions
    public static final Material APPLE = register("minecraft:apple", 64, null);
    public static final Material GOLDEN_APPLE = register("minecraft:golden_apple", 64, null);
    public static final Material ENCHANTED_GOLDEN_APPLE = register("minecraft:enchanted_golden_apple", 64, null);
    public static final Material BREAD = register("minecraft:bread", 64, null);
    public static final Material COOKED_BEEF = register("minecraft:cooked_beef", 64, null);
    public static final Material GOLDEN_CARROT = register("minecraft:golden_carrot", 64, null);
    public static final Material STICK = register("minecraft:stick", 64, null);
    public static final Material COAL = register("minecraft:coal", 64, null);
    public static final Material CHARCOAL = register("minecraft:charcoal", 64, null);
    public static final Material IRON_INGOT = register("minecraft:iron_ingot", 64, null);
    public static final Material GOLD_INGOT = register("minecraft:gold_ingot", 64, null);
    public static final Material DIAMOND = register("minecraft:diamond", 64, null);
    public static final Material EMERALD = register("minecraft:emerald", 64, null);
    public static final Material NETHERITE_INGOT = register("minecraft:netherite_ingot", 64, null);
    public static final Material REDSTONE = register("minecraft:redstone", 64, null);
    public static final Material LAPIS_LAZULI = register("minecraft:lapis_lazuli", 64, null);
    public static final Material QUARTZ = register("minecraft:quartz", 64, null);
    public static final Material GUNPOWDER = register("minecraft:gunpowder", 64, null);
    public static final Material GLOWSTONE_DUST = register("minecraft:glowstone_dust", 64, null);
    public static final Material BLAZE_ROD = register("minecraft:blaze_rod", 64, null);
    public static final Material BLAZE_POWDER = register("minecraft:blaze_powder", 64, null);
    public static final Material NETHER_STAR = register("minecraft:nether_star", 64, null);
    public static final Material ENDER_PEARL = register("minecraft:ender_pearl", 16, null);
    public static final Material ENDER_EYE = register("minecraft:ender_eye", 64, null);
    public static final Material FEATHER = register("minecraft:feather", 64, null);
    public static final Material FLINT = register("minecraft:flint", 64, null);
    public static final Material FLINT_AND_STEEL = register("minecraft:flint_and_steel", 1, null);
    public static final Material SHEARS = register("minecraft:shears", 1, null);
    public static final Material WOODEN_SWORD = register("minecraft:wooden_sword", 1, null);
    public static final Material STONE_SWORD = register("minecraft:stone_sword", 1, null);
    public static final Material IRON_SWORD = register("minecraft:iron_sword", 1, null);
    public static final Material GOLDEN_SWORD = register("minecraft:golden_sword", 1, null);
    public static final Material DIAMOND_SWORD = register("minecraft:diamond_sword", 1, null);
    public static final Material NETHERITE_SWORD = register("minecraft:netherite_sword", 1, null);
    public static final Material WOODEN_PICKAXE = register("minecraft:wooden_pickaxe", 1, null);
    public static final Material STONE_PICKAXE = register("minecraft:stone_pickaxe", 1, null);
    public static final Material IRON_PICKAXE = register("minecraft:iron_pickaxe", 1, null);
    public static final Material GOLDEN_PICKAXE = register("minecraft:golden_pickaxe", 1, null);
    public static final Material DIAMOND_PICKAXE = register("minecraft:diamond_pickaxe", 1, null);
    public static final Material NETHERITE_PICKAXE = register("minecraft:netherite_pickaxe", 1, null);
    public static final Material DIAMOND_AXE = register("minecraft:diamond_axe", 1, null);
    public static final Material DIAMOND_SHOVEL = register("minecraft:diamond_shovel", 1, null);
    public static final Material DIAMOND_HOE = register("minecraft:diamond_hoe", 1, null);
    public static final Material BOW = register("minecraft:bow", 1, null);
    public static final Material CROSSBOW = register("minecraft:crossbow", 1, null);
    public static final Material ARROW = register("minecraft:arrow", 64, null);
    public static final Material SHIELD = register("minecraft:shield", 1, null);
    public static final Material TRIDENT = register("minecraft:trident", 1, null);
    public static final Material LEATHER_HELMET = register("minecraft:leather_helmet", 1, null);
    public static final Material LEATHER_CHESTPLATE = register("minecraft:leather_chestplate", 1, null);
    public static final Material LEATHER_LEGGINGS = register("minecraft:leather_leggings", 1, null);
    public static final Material LEATHER_BOOTS = register("minecraft:leather_boots", 1, null);
    public static final Material IRON_HELMET = register("minecraft:iron_helmet", 1, null);
    public static final Material IRON_CHESTPLATE = register("minecraft:iron_chestplate", 1, null);
    public static final Material IRON_LEGGINGS = register("minecraft:iron_leggings", 1, null);
    public static final Material IRON_BOOTS = register("minecraft:iron_boots", 1, null);
    public static final Material DIAMOND_HELMET = register("minecraft:diamond_helmet", 1, null);
    public static final Material DIAMOND_CHESTPLATE = register("minecraft:diamond_chestplate", 1, null);
    public static final Material DIAMOND_LEGGINGS = register("minecraft:diamond_leggings", 1, null);
    public static final Material DIAMOND_BOOTS = register("minecraft:diamond_boots", 1, null);
    public static final Material NETHERITE_HELMET = register("minecraft:netherite_helmet", 1, null);
    public static final Material NETHERITE_CHESTPLATE = register("minecraft:netherite_chestplate", 1, null);
    public static final Material NETHERITE_LEGGINGS = register("minecraft:netherite_leggings", 1, null);
    public static final Material NETHERITE_BOOTS = register("minecraft:netherite_boots", 1, null);
    public static final Material ELYTRA = register("minecraft:elytra", 1, null);
    public static final Material COMPASS = register("minecraft:compass", 1, null);
    public static final Material CLOCK = register("minecraft:clock", 64, null);
    public static final Material SPYGLASS = register("minecraft:spyglass", 1, null);
    public static final Material PAPER = register("minecraft:paper", 64, null);
    public static final Material BOOK = register("minecraft:book", 64, null);
    public static final Material ENCHANTED_BOOK = register("minecraft:enchanted_book", 1, null);
    public static final Material GLASS_BOTTLE = register("minecraft:glass_bottle", 64, null);
    public static final Material POTION = register("minecraft:potion", 1, null);
    public static final Material SPLASH_POTION = register("minecraft:splash_potion", 1, null);
    public static final Material LINGERING_POTION = register("minecraft:lingering_potion", 1, null);
    public static final Material EXPERIENCE_BOTTLE = register("minecraft:experience_bottle", 64, null);
    public static final Material TOTEM_OF_UNDYING = register("minecraft:totem_of_undying", 1, null);
    public static final Material BUCKET = register("minecraft:bucket", 16, null);
    public static final Material WATER_BUCKET = register("minecraft:water_bucket", 1, null);
    public static final Material LAVA_BUCKET = register("minecraft:lava_bucket", 1, null);
    public static final Material GOAT_HORN = register("minecraft:goat_horn", 1, null);
    public static final Material FIREWORK_ROCKET = register("minecraft:firework_rocket", 64, null);
    public static final Material END_CRYSTAL = register("minecraft:end_crystal", 64, null);
    public static final Material SMITHING_TEMPLATE = register("minecraft:netherite_upgrade_smithing_template", 64, null);

    private final int id;
    private final String name;
    private final int maxStackSize;
    private final @Nullable Block block;

    private Material(int id, @NotNull String name, int maxStackSize, @Nullable Block block) {
        this.id = id;
        this.name = name;
        this.maxStackSize = maxStackSize;
        this.block = block;
    }

    public static @NotNull Material register(@NotNull String name, int maxStackSize, @Nullable Block block) {
        String normalized = name.contains(":") ? name.toLowerCase(Locale.ROOT) : "minecraft:" + name.toLowerCase(Locale.ROOT);
        return BY_NAME.computeIfAbsent(normalized, n -> {
            int id = NEXT_ID.getAndIncrement();
            Material mat = new Material(id, n, maxStackSize, block);
            BY_ID.put(id, mat);
            return mat;
        });
    }

    public static @Nullable Material fromNamespaceId(@NotNull String namespaceId) {
        String normalized = namespaceId.contains(":") ? namespaceId : "minecraft:" + namespaceId;
        String lower = normalized.toLowerCase(Locale.ROOT);
        Material existing = BY_NAME.get(lower);
        if (existing != null) {
            return existing;
        }
        VanillaItemRegistry.ItemEntry entry = VanillaItemRegistry.get().get(lower);
        if (entry != null) {
            int maxStack = inferMaxStackSize(lower);
            return register(lower, maxStack, Block.fromNamespaceId(lower));
        }
        return null;
    }

    public static @NotNull Material fromNamespaceIdOrRegister(@NotNull String namespaceId) {
        Material existing = fromNamespaceId(namespaceId);
        if (existing != null) {
            return existing;
        }
        return register(namespaceId, inferMaxStackSize(namespaceId.toLowerCase(Locale.ROOT)), Block.fromNamespaceId(namespaceId));
    }

    public static @NotNull Material fromId(int id) {
        return BY_ID.getOrDefault(id, AIR);
    }

    public static @NotNull Collection<Material> values() {
        return Collections.unmodifiableCollection(BY_NAME.values());
    }

    public int id() {
        return id;
    }

    public int bedrockRuntimeId() {
        return VanillaItemRegistry.get().runtimeId(name, id);
    }

    public boolean isComponentBased() {
        VanillaItemRegistry.ItemEntry entry = VanillaItemRegistry.get().get(name);
        return entry != null && entry.componentBased();
    }

    public @NotNull String name() {
        return name;
    }

    public int maxStackSize() {
        return maxStackSize;
    }

    public boolean isBlock() {
        return block != null;
    }

    public @Nullable Block block() {
        return block;
    }

    public boolean isAir() {
        return this == AIR;
    }

    @Override
    public String toString() {
        return name;
    }

    private static int inferMaxStackSize(@NotNull String name) {
        if (name.endsWith("_sword") || name.endsWith("_pickaxe") || name.endsWith("_axe")
                || name.endsWith("_shovel") || name.endsWith("_hoe")
                || name.endsWith("_helmet") || name.endsWith("_chestplate")
                || name.endsWith("_leggings") || name.endsWith("_boots")
                || name.endsWith("_bucket") || name.endsWith("_boat") || name.endsWith("_raft")
                || name.endsWith("_shulker_box") || name.contains("music_disc_")
                || name.equals("minecraft:bow") || name.equals("minecraft:crossbow")
                || name.equals("minecraft:trident") || name.equals("minecraft:shield")
                || name.equals("minecraft:shears") || name.equals("minecraft:flint_and_steel")
                || name.equals("minecraft:fishing_rod") || name.equals("minecraft:elytra")
                || name.equals("minecraft:mace") || name.equals("minecraft:totem_of_undying")
                || name.equals("minecraft:potion") || name.equals("minecraft:splash_potion")
                || name.equals("minecraft:lingering_potion") || name.equals("minecraft:spyglass")
                || name.equals("minecraft:goat_horn") || name.equals("minecraft:enchanted_book")
                || name.equals("minecraft:written_book") || name.equals("minecraft:writable_book")
                || name.equals("minecraft:bundle") || name.equals("minecraft:brush")) {
            return 1;
        }
        if (name.equals("minecraft:ender_pearl") || name.equals("minecraft:snowball")
                || name.equals("minecraft:egg") || name.equals("minecraft:bucket")
                || name.endsWith("_sign") || name.endsWith("_hanging_sign")
                || name.equals("minecraft:honey_bottle") || name.equals("minecraft:banner")
                || name.equals("minecraft:armor_stand")) {
            return 16;
        }
        return 64;
    }
}
