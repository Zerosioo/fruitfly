package net.fruitflymc.server.instance.block;

import net.fruitflymc.server.item.ItemStack;
import net.fruitflymc.server.item.Material;
import net.fruitflymc.server.item.Tool;
import net.fruitflymc.server.item.ToolType;
import net.fruitflymc.server.item.enchantment.EnchantmentType;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Predicate;

/**
 * Block hardness, tool harvest/effectiveness predicates, exact Bedrock break duration calculation,
 * and Silk Touch / Fortune drop helpers.
 */
public final class BreakInfo {

    public static final Duration UNBREAKABLE_DURATION = Duration.ofMillis(Long.MAX_VALUE);

    public static final BreakInfo UNBREAKABLE = new BreakInfo(-1, t -> false, t -> false, simpleDrops());

    @FunctionalInterface
    public interface DropFunction {
        @NotNull List<ItemStack> drops(@NotNull Tool tool, @NotNull Map<EnchantmentType, Integer> enchantments);
    }

    private final double hardness;
    private final Predicate<Tool> harvestable;
    private final Predicate<Tool> effective;
    private final DropFunction drops;

    public BreakInfo(
            double hardness,
            @NotNull Predicate<Tool> harvestable,
            @NotNull Predicate<Tool> effective,
            @NotNull DropFunction drops
    ) {
        this.hardness = hardness;
        this.harvestable = harvestable;
        this.effective = effective;
        this.drops = drops;
    }

    public double hardness() {
        return hardness;
    }

    public boolean isBreakable() {
        return hardness >= 0;
    }

    public boolean isHarvestable(@NotNull Tool tool) {
        return harvestable.test(tool);
    }

    public boolean isEffective(@NotNull Tool tool) {
        return effective.test(tool);
    }

    public @NotNull List<ItemStack> computeDrops(@NotNull ItemStack toolStack) {
        return computeDrops(Tool.fromStack(toolStack), toolStack.enchantments());
    }

    public @NotNull List<ItemStack> computeDrops(@NotNull Tool tool, @NotNull Map<EnchantmentType, Integer> enchantments) {
        if (!harvestable.test(tool)) {
            return List.of();
        }
        return drops.drops(tool, enchantments);
    }

    public @NotNull Duration breakDuration(@NotNull Block block, @NotNull ItemStack toolStack, @NotNull BreakContext ctx) {
        if (hardness < 0) {
            return UNBREAKABLE_DURATION;
        }
        if (hardness == 0) {
            return Duration.ZERO;
        }
        Tool tool = Tool.fromStack(toolStack);
        boolean canHarvest = harvestable.test(tool);
        double speed = 1.0;
        if (effective.test(tool)) {
            speed = tool.baseMiningEfficiency(block);
            if (!canHarvest) {
                speed = 1.0;
            } else {
                int eff = toolStack.enchantmentLevel(EnchantmentType.EFFICIENCY);
                if (eff > 0) {
                    speed += eff * eff + 1;
                }
            }
        }

        int positive = Math.max(ctx.hasteLevel(), ctx.conduitPowerLevel());
        if (positive > 0) {
            speed *= 0.2 * positive + 1.0;
        }
        if (ctx.miningFatigueLevel() > 0) {
            speed *= Math.pow(0.3, ctx.miningFatigueLevel());
        }
        if (ctx.underwater() && !ctx.aquaAffinity()) {
            speed /= 5.0;
        }
        if (ctx.airborne() && !ctx.flying()) {
            speed /= 5.0;
        }

        double damage = speed / hardness;
        damage /= canHarvest ? 30.0 : 100.0;

        if (positive > 0) {
            damage *= Math.pow(1.2, positive);
        }
        if (ctx.miningFatigueLevel() > 0) {
            damage *= Math.pow(0.7, ctx.miningFatigueLevel());
        }
        if (damage >= 1.0) {
            return Duration.ZERO;
        }
        long ticks = (long) Math.ceil(1.0 / damage);
        return Duration.ofMillis(ticks * 50L);
    }

    // --- Tool predicates ---

    public static Predicate<Tool> alwaysHarvestable() {
        return t -> true;
    }

    public static Predicate<Tool> nothingEffective() {
        return t -> false;
    }

    public static Predicate<Tool> pickaxeEffective() {
        return t -> t.toolType() == ToolType.PICKAXE;
    }

    public static Predicate<Tool> pickaxeHarvestable(int minLevel) {
        return t -> t.toolType() == ToolType.PICKAXE && t.harvestLevel() >= minLevel;
    }

    public static Predicate<Tool> axeEffective() {
        return t -> t.toolType() == ToolType.AXE;
    }

    public static Predicate<Tool> shovelEffective() {
        return t -> t.toolType() == ToolType.SHOVEL;
    }

    public static Predicate<Tool> hoeEffective() {
        return t -> t.toolType() == ToolType.HOE;
    }

    public static Predicate<Tool> shearsEffective() {
        return t -> t.toolType() == ToolType.SHEARS;
    }

    public static Predicate<Tool> swordEffective() {
        return t -> t.toolType() == ToolType.SWORD;
    }

    // --- Drop helpers ---

    public static DropFunction simpleDrops(ItemStack... items) {
        List<ItemStack> copy = List.of(items);
        return (t, e) -> copy;
    }

    public static DropFunction oneOf(Material... materials) {
        return (t, e) -> {
            List<ItemStack> list = new ArrayList<>(materials.length);
            for (Material m : materials) {
                if (m != null && !m.isAir()) {
                    list.add(ItemStack.of(m, 1));
                }
            }
            return list;
        };
    }

    public static boolean hasSilkTouch(@NotNull Map<EnchantmentType, Integer> enchantments) {
        return enchantments.getOrDefault(EnchantmentType.SILK_TOUCH, 0) > 0;
    }

    public static int fortuneLevel(@NotNull Map<EnchantmentType, Integer> enchantments) {
        return enchantments.getOrDefault(EnchantmentType.FORTUNE, 0);
    }

    public static DropFunction silkTouchOneOf(@NotNull Material normal, @NotNull Material silkTouch) {
        return (t, e) -> List.of(ItemStack.of(hasSilkTouch(e) ? silkTouch : normal, 1));
    }

    public static DropFunction silkTouchDrop(@NotNull ItemStack normal, @NotNull ItemStack silkTouch) {
        return (t, e) -> List.of(hasSilkTouch(e) ? silkTouch : normal);
    }

    public static DropFunction silkTouchOnlyDrop(@NotNull Material blockMaterial) {
        return (t, e) -> hasSilkTouch(e) ? List.of(ItemStack.of(blockMaterial, 1)) : List.of();
    }

    public static int fortuneOreCount(int base, @NotNull Map<EnchantmentType, Integer> enchantments) {
        int fortune = fortuneLevel(enchantments);
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        if (fortune == 0 || rng.nextInt(fortune + 2) < 2) {
            return base;
        }
        int multiplier = rng.nextInt(fortune) + 2;
        return base * multiplier;
    }

    public static int fortuneDiscreteCount(int minCount, int maxCount, int capCount, @NotNull Map<EnchantmentType, Integer> enchantments) {
        int fortune = fortuneLevel(enchantments);
        int maxWithFortune = maxCount + fortune;
        int roll = ThreadLocalRandom.current().nextInt(maxWithFortune - minCount + 1) + minCount;
        return Math.min(capCount, roll);
    }

    public static int fortuneBinomial(int attempts) {
        int count = 0;
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        for (int i = 0; i < attempts; i++) {
            if (rng.nextInt(15) < 8) {
                count++;
            }
        }
        return count;
    }

    public static DropFunction oreDrops(@NotNull Material drop, @NotNull Material block) {
        return (t, e) -> {
            if (hasSilkTouch(e)) {
                return List.of(ItemStack.of(block, 1));
            }
            return List.of(ItemStack.of(drop, fortuneOreCount(1, e)));
        };
    }

    public static DropFunction multiOreDrops(@NotNull Material drop, @NotNull Material block, int minCount, int maxCount) {
        return (t, e) -> {
            if (hasSilkTouch(e)) {
                return List.of(ItemStack.of(block, 1));
            }
            int base = ThreadLocalRandom.current().nextInt(maxCount - minCount + 1) + minCount;
            return List.of(ItemStack.of(drop, fortuneOreCount(base, e)));
        };
    }

    public static DropFunction discreteDrops(@NotNull Material drop, @NotNull Material block, int minCount, int maxCount, int capCount) {
        return (t, e) -> {
            if (hasSilkTouch(e)) {
                return List.of(ItemStack.of(block, 1));
            }
            return List.of(ItemStack.of(drop, fortuneDiscreteCount(minCount, maxCount, capCount, e)));
        };
    }

    public static DropFunction grassDrops(@NotNull Material grass) {
        return (t, e) -> {
            if (t.toolType() == ToolType.SHEARS || hasSilkTouch(e)) {
                return List.of(ItemStack.of(grass, 1));
            }
            ThreadLocalRandom rng = ThreadLocalRandom.current();
            if (rng.nextFloat() < 0.125f) {
                int count = 1;
                int fortune = fortuneLevel(e);
                if (fortune > 0) {
                    count += rng.nextInt(fortune * 2 + 1);
                }
                Material seeds = Material.fromNamespaceIdOrRegister("minecraft:wheat_seeds");
                return List.of(ItemStack.of(seeds, count));
            }
            return List.of();
        };
    }

    public static DropFunction cropSeedDrops(@NotNull Material seed, @NotNull Material crop, int growth) {
        return (t, e) -> {
            if (growth < 7) {
                return List.of(ItemStack.of(seed, 1));
            }
            int seedCount = fortuneBinomial(3 + fortuneLevel(e));
            if (seedCount == 0) {
                return List.of(ItemStack.of(crop, 1));
            }
            return List.of(ItemStack.of(crop, 1), ItemStack.of(seed, seedCount));
        };
    }
}
