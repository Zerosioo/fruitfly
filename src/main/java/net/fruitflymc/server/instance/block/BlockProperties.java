package net.fruitflymc.server.instance.block;

import net.fruitflymc.server.item.ItemStack;
import net.fruitflymc.server.item.Material;
import net.fruitflymc.server.item.ToolType;
import org.jetbrains.annotations.NotNull;

/**
 * Vanilla Bedrock block physical properties (hardness, break info, light emission/filter,
 * friction, flammability, liquid/displace status).
 */
public final class BlockProperties {

    public record Flammability(int encouragement, int flameOdds) {
        public static final Flammability NONE = new Flammability(0, 0);
        public boolean isFlammable() {
            return encouragement > 0 || flameOdds > 0;
        }
    }

    private BlockProperties() {
    }

    public static int lightEmission(@NotNull Block block) {
        String n = block.name();
        return switch (n) {
            case "minecraft:beacon", "minecraft:conduit", "minecraft:end_gateway", "minecraft:end_portal",
                 "minecraft:fire", "minecraft:glowstone", "minecraft:jack_o_lantern", "minecraft:lantern",
                 "minecraft:lava", "minecraft:flowing_lava", "minecraft:sea_lantern", "minecraft:shroomlight",
                 "minecraft:ochre_froglight", "minecraft:pearlescent_froglight", "minecraft:verdant_froglight",
                 "minecraft:campfire" -> "minecraft:campfire".equals(n) && "true".equals(block.getProperty("extinguished")) ? 0 : 15;
            case "minecraft:end_rod", "minecraft:torch" -> 14;
            case "minecraft:furnace", "minecraft:lit_furnace", "minecraft:lit_smoker", "minecraft:lit_blast_furnace" ->
                    n.startsWith("minecraft:lit_") ? 13 : 0;
            case "minecraft:sea_pickle" -> 6;
            case "minecraft:crying_obsidian", "minecraft:soul_fire", "minecraft:soul_lantern", "minecraft:soul_torch",
                 "minecraft:soul_campfire" -> "minecraft:soul_campfire".equals(n) && "true".equals(block.getProperty("extinguished")) ? 0 : 10;
            case "minecraft:lit_redstone_ore", "minecraft:lit_deepslate_redstone_ore" -> 9;
            case "minecraft:ender_chest", "minecraft:redstone_torch", "minecraft:redstone_lamp",
                 "minecraft:lit_redstone_lamp" -> n.equals("minecraft:redstone_lamp") ? 0 : (n.equals("minecraft:redstone_torch") ? 7 : (n.equals("minecraft:lit_redstone_lamp") ? 15 : 7));
            case "minecraft:enchanting_table", "minecraft:amethyst_cluster" -> 5;
            case "minecraft:magma", "minecraft:sculk_catalyst" -> 6;
            case "minecraft:brewing_stand", "minecraft:brown_mushroom", "minecraft:dragon_egg" -> 1;
            case "minecraft:glow_lichen" -> 7;
            case "minecraft:copper_bulb", "minecraft:exposed_copper_bulb", "minecraft:weathered_copper_bulb",
                 "minecraft:oxidized_copper_bulb", "minecraft:waxed_copper_bulb", "minecraft:waxed_exposed_copper_bulb",
                 "minecraft:waxed_weathered_copper_bulb", "minecraft:waxed_oxidized_copper_bulb" -> {
                if (!"true".equals(block.getProperty("lit"))) yield 0;
                if (n.contains("exposed_")) yield 12;
                if (n.contains("weathered_")) yield 8;
                if (n.contains("oxidized_")) yield 4;
                yield 15;
            }
            case "minecraft:portal" -> 11;
            default -> {
                if (n.endsWith("candle")) {
                    if (!"true".equals(block.getProperty("lit"))) yield 0;
                    int candles = 1;
                    try {
                        candles = Integer.parseInt(block.getProperty("candles")) + 1;
                    } catch (Exception ignored) {
                    }
                    yield Math.min(12, candles * 3);
                }
                yield 0;
            }
        };
    }

    public static int lightFilter(@NotNull Block block) {
        String n = block.name();
        if (block.isAir()) return 0;
        if ("minecraft:water".equals(n) || "minecraft:flowing_water".equals(n)) return 2;
        if ("minecraft:ice".equals(n) || n.endsWith("leaves") || n.equals("minecraft:azalea_leaves_flowered")
                || n.equals("minecraft:cobweb") || n.equals("minecraft:web") || n.equals("minecraft:slime")) {
            return 1;
        }
        if ("minecraft:glass".equals(n) || n.endsWith("_stained_glass") || n.endsWith("glass_pane")
                || "minecraft:tinted_glass".equals(n)) {
            return "minecraft:tinted_glass".equals(n) ? 15 : 0;
        }
        return block.isSolid() && block.model().isFaceSolid(BlockFace.TOP) ? 15 : 0;
    }

    public static float friction(@NotNull Block block) {
        return switch (block.name()) {
            case "minecraft:ice", "minecraft:packed_ice", "minecraft:frosted_ice" -> 0.98f;
            case "minecraft:blue_ice" -> 0.989f;
            case "minecraft:slime" -> 0.8f;
            default -> 0.6f;
        };
    }

    public static @NotNull Flammability flammability(@NotNull Block block) {
        String n = block.name();
        if (n.contains("crimson") || n.contains("warped")) {
            return Flammability.NONE;
        }
        if (n.endsWith("_planks") || n.endsWith("_slab") && isWoodName(n)
                || n.endsWith("_stairs") && isWoodName(n) || n.endsWith("_fence") && !n.contains("nether_brick")
                || n.endsWith("_fence_gate")) {
            return new Flammability(5, 20);
        }
        if (n.endsWith("_log") || n.endsWith("_wood")) {
            return new Flammability(5, 5);
        }
        if (n.endsWith("_leaves") || n.equals("minecraft:azalea_leaves_flowered")) {
            return new Flammability(30, 60);
        }
        if (n.endsWith("_wool")) {
            return new Flammability(30, 60);
        }
        if (n.endsWith("_carpet") || n.equals("minecraft:short_grass") || n.equals("minecraft:tallgrass")
                || n.equals("minecraft:vine")) {
            return new Flammability(60, 100);
        }
        if ("minecraft:tnt".equals(n) || "minecraft:bookshelf".equals(n)) {
            return new Flammability(15, 100);
        }
        if ("minecraft:dried_kelp_block".equals(n) || "minecraft:hay_block".equals(n)
                || "minecraft:coal_block".equals(n) || "minecraft:target".equals(n)) {
            return new Flammability(15, 20);
        }
        return Flammability.NONE;
    }

    private static boolean isWoodName(String n) {
        for (WoodType wt : WoodType.values()) {
            if (n.contains(wt.bedrockName())) return true;
        }
        return false;
    }

    public static @NotNull BreakInfo breakInfo(@NotNull Block block) {
        String n = block.name();
        if (block.isAir() || block.isLiquid()) {
            return BreakInfo.UNBREAKABLE;
        }
        Material selfMat = Material.fromNamespaceIdOrRegister(n);
        switch (n) {
            case "minecraft:bedrock", "minecraft:barrier", "minecraft:end_portal",
                 "minecraft:end_portal_frame", "minecraft:command_block",
                 "minecraft:chain_command_block", "minecraft:repeating_command_block",
                 "minecraft:structure_block", "minecraft:jigsaw" -> {
                return BreakInfo.UNBREAKABLE;
            }
            case "minecraft:stone" -> {
                Material cobble = Material.fromNamespaceIdOrRegister("minecraft:cobblestone");
                return new BreakInfo(1.5, BreakInfo.pickaxeHarvestable(1), BreakInfo.pickaxeEffective(),
                        BreakInfo.silkTouchOneOf(cobble, selfMat));
            }
            case "minecraft:deepslate" -> {
                Material cobbled = Material.fromNamespaceIdOrRegister("minecraft:cobbled_deepslate");
                return new BreakInfo(3.0, BreakInfo.pickaxeHarvestable(1), BreakInfo.pickaxeEffective(),
                        BreakInfo.silkTouchOneOf(cobbled, selfMat));
            }
            case "minecraft:grass_block" -> {
                return new BreakInfo(0.6, BreakInfo.alwaysHarvestable(), BreakInfo.shovelEffective(),
                        BreakInfo.silkTouchOneOf(Material.DIRT, selfMat));
            }
            case "minecraft:dirt", "minecraft:coarse_dirt", "minecraft:rooted_dirt", "minecraft:mud" -> {
                return new BreakInfo(0.5, BreakInfo.alwaysHarvestable(), BreakInfo.shovelEffective(),
                        BreakInfo.oneOf(selfMat));
            }
            case "minecraft:sand", "minecraft:red_sand" -> {
                return new BreakInfo(0.5, BreakInfo.alwaysHarvestable(), BreakInfo.shovelEffective(),
                        BreakInfo.oneOf(selfMat));
            }
            case "minecraft:gravel" -> {
                return new BreakInfo(0.6, BreakInfo.alwaysHarvestable(), BreakInfo.shovelEffective(), (t, e) -> {
                    if (BreakInfo.hasSilkTouch(e)) return java.util.List.of(ItemStack.of(selfMat, 1));
                    int fortune = BreakInfo.fortuneLevel(e);
                    int denom = fortune >= 3 ? 1 : (fortune == 2 ? 4 : (fortune == 1 ? 7 : 10));
                    boolean dropFlint = java.util.concurrent.ThreadLocalRandom.current().nextInt(denom) == 0;
                    return java.util.List.of(ItemStack.of(dropFlint ? Material.FLINT : selfMat, 1));
                });
            }
            case "minecraft:clay" -> {
                return new BreakInfo(0.6, BreakInfo.alwaysHarvestable(), BreakInfo.shovelEffective(),
                        BreakInfo.silkTouchDrop(ItemStack.of(Material.fromNamespaceIdOrRegister("minecraft:clay_ball"), 4), ItemStack.of(selfMat, 1)));
            }
            case "minecraft:coal_ore", "minecraft:deepslate_coal_ore" -> {
                double h = n.startsWith("minecraft:deepslate_") ? 4.5 : 3.0;
                return new BreakInfo(h, BreakInfo.pickaxeHarvestable(1), BreakInfo.pickaxeEffective(),
                        BreakInfo.oreDrops(Material.COAL, selfMat));
            }
            case "minecraft:iron_ore", "minecraft:deepslate_iron_ore" -> {
                double h = n.startsWith("minecraft:deepslate_") ? 4.5 : 3.0;
                return new BreakInfo(h, BreakInfo.pickaxeHarvestable(2), BreakInfo.pickaxeEffective(),
                        BreakInfo.oreDrops(Material.fromNamespaceIdOrRegister("minecraft:raw_iron"), selfMat));
            }
            case "minecraft:copper_ore", "minecraft:deepslate_copper_ore" -> {
                double h = n.startsWith("minecraft:deepslate_") ? 4.5 : 3.0;
                return new BreakInfo(h, BreakInfo.pickaxeHarvestable(2), BreakInfo.pickaxeEffective(),
                        BreakInfo.multiOreDrops(Material.fromNamespaceIdOrRegister("minecraft:raw_copper"), selfMat, 2, 5));
            }
            case "minecraft:gold_ore", "minecraft:deepslate_gold_ore" -> {
                double h = n.startsWith("minecraft:deepslate_") ? 4.5 : 3.0;
                return new BreakInfo(h, BreakInfo.pickaxeHarvestable(3), BreakInfo.pickaxeEffective(),
                        BreakInfo.oreDrops(Material.fromNamespaceIdOrRegister("minecraft:raw_gold"), selfMat));
            }
            case "minecraft:diamond_ore", "minecraft:deepslate_diamond_ore",
                 "minecraft:emerald_ore", "minecraft:deepslate_emerald_ore" -> {
                double h = n.startsWith("minecraft:deepslate_") ? 4.5 : 3.0;
                Material drop = n.contains("emerald") ? Material.EMERALD : Material.DIAMOND;
                return new BreakInfo(h, BreakInfo.pickaxeHarvestable(3), BreakInfo.pickaxeEffective(),
                        BreakInfo.oreDrops(drop, selfMat));
            }
            case "minecraft:lapis_ore", "minecraft:deepslate_lapis_ore" -> {
                double h = n.startsWith("minecraft:deepslate_") ? 4.5 : 3.0;
                return new BreakInfo(h, BreakInfo.pickaxeHarvestable(2), BreakInfo.pickaxeEffective(),
                        BreakInfo.multiOreDrops(Material.LAPIS_LAZULI, selfMat, 4, 9));
            }
            case "minecraft:redstone_ore", "minecraft:deepslate_redstone_ore",
                 "minecraft:lit_redstone_ore", "minecraft:lit_deepslate_redstone_ore" -> {
                double h = n.contains("deepslate_") ? 4.5 : 3.0;
                return new BreakInfo(h, BreakInfo.pickaxeHarvestable(3), BreakInfo.pickaxeEffective(),
                        BreakInfo.discreteDrops(Material.REDSTONE, selfMat, 4, 5, Integer.MAX_VALUE));
            }
            case "minecraft:quartz_ore" -> {
                return new BreakInfo(3.0, BreakInfo.pickaxeHarvestable(1), BreakInfo.pickaxeEffective(),
                        BreakInfo.oreDrops(Material.QUARTZ, selfMat));
            }
            case "minecraft:obsidian", "minecraft:crying_obsidian", "minecraft:respawn_anchor" -> {
                return new BreakInfo(50.0, BreakInfo.pickaxeHarvestable(4), BreakInfo.pickaxeEffective(),
                        BreakInfo.oneOf(selfMat));
            }
            case "minecraft:iron_block", "minecraft:gold_block", "minecraft:diamond_block",
                 "minecraft:emerald_block", "minecraft:copper_block", "minecraft:lapis_block",
                 "minecraft:redstone_block", "minecraft:netherite_block" -> {
                int minLevel = switch (n) {
                    case "minecraft:diamond_block", "minecraft:emerald_block", "minecraft:gold_block" -> 3;
                    case "minecraft:netherite_block" -> 4;
                    case "minecraft:redstone_block" -> 1;
                    default -> 2;
                };
                double hardness = n.equals("minecraft:netherite_block") ? 50.0 : (n.equals("minecraft:gold_block") || n.equals("minecraft:lapis_block") ? 3.0 : 5.0);
                return new BreakInfo(hardness, BreakInfo.pickaxeHarvestable(minLevel), BreakInfo.pickaxeEffective(),
                        BreakInfo.oneOf(selfMat));
            }
            case "minecraft:glowstone" -> {
                return new BreakInfo(0.3, BreakInfo.alwaysHarvestable(), BreakInfo.nothingEffective(),
                        BreakInfo.discreteDrops(Material.GLOWSTONE_DUST, selfMat, 2, 4, 4));
            }
            case "minecraft:sea_lantern" -> {
                Material crystals = Material.fromNamespaceIdOrRegister("minecraft:prismarine_crystals");
                return new BreakInfo(0.3, BreakInfo.alwaysHarvestable(), BreakInfo.nothingEffective(),
                        BreakInfo.discreteDrops(crystals, selfMat, 2, 3, 5));
            }
            case "minecraft:glass", "minecraft:tinted_glass" -> {
                return new BreakInfo(0.3, BreakInfo.alwaysHarvestable(), BreakInfo.nothingEffective(),
                        n.equals("minecraft:tinted_glass") ? BreakInfo.oneOf(selfMat) : BreakInfo.silkTouchOnlyDrop(selfMat));
            }
            case "minecraft:ice" -> {
                return new BreakInfo(0.5, BreakInfo.alwaysHarvestable(), BreakInfo.pickaxeEffective(),
                        BreakInfo.silkTouchOnlyDrop(selfMat));
            }
            case "minecraft:packed_ice", "minecraft:blue_ice" -> {
                double h = n.equals("minecraft:blue_ice") ? 2.8 : 0.5;
                return new BreakInfo(h, BreakInfo.alwaysHarvestable(), BreakInfo.pickaxeEffective(),
                        BreakInfo.silkTouchOnlyDrop(selfMat));
            }
            case "minecraft:short_grass", "minecraft:tallgrass", "minecraft:fern" -> {
                return new BreakInfo(0.0, BreakInfo.alwaysHarvestable(), BreakInfo.shearsEffective(),
                        BreakInfo.grassDrops(selfMat));
            }
            case "minecraft:torch", "minecraft:soul_torch", "minecraft:redstone_torch",
                 "minecraft:redstone_wire", "minecraft:tnt", "minecraft:fire", "minecraft:soul_fire",
                 "minecraft:flower_pot" -> {
                return new BreakInfo(0.0, BreakInfo.alwaysHarvestable(), BreakInfo.nothingEffective(),
                        BreakInfo.oneOf(selfMat));
            }
            case "minecraft:netherrack" -> {
                return new BreakInfo(0.4, BreakInfo.pickaxeHarvestable(1), BreakInfo.pickaxeEffective(),
                        BreakInfo.oneOf(selfMat));
            }
            case "minecraft:end_stone" -> {
                return new BreakInfo(3.0, BreakInfo.pickaxeHarvestable(1), BreakInfo.pickaxeEffective(),
                        BreakInfo.oneOf(selfMat));
            }
            case "minecraft:cobweb", "minecraft:web" -> {
                return new BreakInfo(4.0, t -> t.toolType() == ToolType.SHEARS || t.toolType() == ToolType.SWORD,
                        t -> t.toolType() == ToolType.SHEARS || t.toolType() == ToolType.SWORD,
                        BreakInfo.silkTouchOneOf(Material.fromNamespaceIdOrRegister("minecraft:string"), selfMat));
            }
            default -> {
                if (n.endsWith("_wool")) {
                    return new BreakInfo(0.8, BreakInfo.alwaysHarvestable(), BreakInfo.shearsEffective(),
                            BreakInfo.oneOf(selfMat));
                }
                if (n.endsWith("_leaves") || n.equals("minecraft:azalea_leaves_flowered")) {
                    return new BreakInfo(0.2, BreakInfo.alwaysHarvestable(),
                            t -> t.toolType() == ToolType.SHEARS || t.toolType() == ToolType.HOE,
                            (t, e) -> (t.toolType() == ToolType.SHEARS || BreakInfo.hasSilkTouch(e))
                                    ? java.util.List.of(ItemStack.of(selfMat, 1))
                                    : java.util.List.of());
                }
                if (n.endsWith("_log") || n.endsWith("_wood") || n.endsWith("_planks")
                        || (n.endsWith("_fence") && !n.contains("nether_brick")) || n.endsWith("_fence_gate")
                        || n.equals("minecraft:chest") || n.equals("minecraft:crafting_table")) {
                    return new BreakInfo(2.0, BreakInfo.alwaysHarvestable(), BreakInfo.axeEffective(),
                            BreakInfo.oneOf(selfMat));
                }
                if (n.endsWith("_concrete")) {
                    return new BreakInfo(1.8, BreakInfo.pickaxeHarvestable(1), BreakInfo.pickaxeEffective(),
                            BreakInfo.oneOf(selfMat));
                }
                if (n.endsWith("_terracotta") || n.equals("minecraft:hardened_clay")) {
                    return new BreakInfo(1.25, BreakInfo.pickaxeHarvestable(1), BreakInfo.pickaxeEffective(),
                            BreakInfo.oneOf(selfMat));
                }
                if (n.endsWith("_stained_glass") || n.endsWith("glass_pane")) {
                    return new BreakInfo(0.3, BreakInfo.alwaysHarvestable(), BreakInfo.nothingEffective(),
                            BreakInfo.silkTouchOnlyDrop(selfMat));
                }
                if (block.isSolid()) {
                    return new BreakInfo(1.5, BreakInfo.alwaysHarvestable(), BreakInfo.pickaxeEffective(),
                            BreakInfo.oneOf(selfMat));
                }
                return new BreakInfo(0.0, BreakInfo.alwaysHarvestable(), BreakInfo.nothingEffective(),
                        BreakInfo.oneOf(selfMat));
            }
        }
    }
}
