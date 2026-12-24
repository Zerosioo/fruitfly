package net.fruitflymc.server.item.recipe;

import net.fruitflymc.server.item.ItemStack;
import net.fruitflymc.server.item.Material;
import org.cloudburstmc.nbt.NBTInputStream;
import org.cloudburstmc.nbt.NbtList;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtType;
import org.cloudburstmc.nbt.NbtUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;

/**
 * Loads all vanilla Bedrock recipes from {@code fruitfly/crafting_data.nbt},
 * {@code fruitfly/smithing_data.nbt}, {@code fruitfly/smithing_trim_data.nbt},
 * and {@code fruitfly/potion_data.nbt}.
 */
public final class VanillaRecipeLoader {

    private static volatile @Nullable List<Recipe> CACHED_VANILLA_RECIPES;

    private VanillaRecipeLoader() {
    }

    public static @NotNull List<Recipe> loadVanillaRecipes() {
        List<Recipe> cached = CACHED_VANILLA_RECIPES;
        if (cached != null) {
            return cached;
        }
        synchronized (VanillaRecipeLoader.class) {
            cached = CACHED_VANILLA_RECIPES;
            if (cached != null) {
                return cached;
            }
            List<Recipe> loaded = parseAll();
            CACHED_VANILLA_RECIPES = loaded;
            return loaded;
        }
    }

    private static @NotNull List<Recipe> parseAll() {
        List<Recipe> out = new ArrayList<>(2048);
        int counter = 0;

        NbtMap craftingRoot = readCompound("fruitfly/crafting_data.nbt");
        if (craftingRoot != null) {
            List<String> multi = craftingRoot.getList("multi", NbtType.STRING);
            if (multi != null) {
                for (String id : multi) {
                    try {
                        out.add(new MultiRecipe(UUID.fromString(id)));
                    } catch (IllegalArgumentException ignored) {
                    }
                }
            }

            List<NbtMap> shapeless = craftingRoot.getList("shapeless", NbtType.COMPOUND);
            if (shapeless != null) {
                for (NbtMap s : shapeless) {
                    Recipe r = parseShapeless("vanilla_shapeless_" + (counter++), s);
                    if (r != null) out.add(r);
                }
            }

            List<NbtMap> shulker = craftingRoot.getList("shulker_box", NbtType.COMPOUND);
            if (shulker != null) {
                for (NbtMap s : shulker) {
                    Recipe r = parseShapeless("vanilla_shulker_" + (counter++), s);
                    if (r != null) out.add(r);
                }
            }

            List<NbtMap> shaped = craftingRoot.getList("shaped", NbtType.COMPOUND);
            if (shaped != null) {
                for (NbtMap s : shaped) {
                    Recipe r = parseShaped("vanilla_shaped_" + (counter++), s);
                    if (r != null) out.add(r);
                }
            }
        }

        List<NbtMap> smithing = readCompoundList("fruitfly/smithing_data.nbt");
        for (NbtMap s : smithing) {
            List<ItemStack> inputs = parseInputs(s.getList("input", NbtType.COMPOUND));
            List<ItemStack> outputs = parseOutputs(s.getList("output", NbtType.COMPOUND));
            if (inputs != null && inputs.size() >= 3 && outputs != null && !outputs.isEmpty()) {
                out.add(new SmithingTransformRecipe(
                        "vanilla_smithing_" + (counter++),
                        inputs.get(0),
                        inputs.get(1),
                        inputs.get(2),
                        outputs.getFirst()
                ));
            }
        }

        List<NbtMap> trims = readCompoundList("fruitfly/smithing_trim_data.nbt");
        for (NbtMap s : trims) {
            List<ItemStack> inputs = parseInputs(s.getList("input", NbtType.COMPOUND));
            if (inputs != null && inputs.size() >= 3) {
                out.add(new SmithingTrimRecipe(
                        "vanilla_trim_" + (counter++),
                        inputs.get(0),
                        inputs.get(1),
                        inputs.get(2)
                ));
            }
        }

        NbtMap potionRoot = readCompound("fruitfly/potion_data.nbt");
        if (potionRoot != null) {
            List<NbtMap> potions = potionRoot.getList("potions", NbtType.COMPOUND);
            if (potions != null) {
                for (NbtMap p : potions) {
                    ItemStack in = parseInput(p.getCompound("input"));
                    ItemStack reagent = parseInput(p.getCompound("reagent"));
                    ItemStack result = parseOutput(p.getCompound("output"));
                    if (in != null && reagent != null && result != null) {
                        out.add(new PotionRecipe(in, reagent, result));
                    }
                }
            }
        }

        return Collections.unmodifiableList(out);
    }

    private static @Nullable Recipe parseShaped(@NotNull String id, @NotNull NbtMap tag) {
        int width = tag.getInt("width", 0);
        int height = tag.getInt("height", 0);
        if (width < 1 || width > 3 || height < 1 || height > 3) return null;
        List<ItemStack> inputs = parseInputs(tag.getList("input", NbtType.COMPOUND));
        List<ItemStack> outputs = parseOutputs(tag.getList("output", NbtType.COMPOUND));
        if (inputs == null || inputs.size() != width * height || outputs == null || outputs.isEmpty()) {
            return null;
        }
        String block = tag.getString("block", "crafting_table");
        int priority = tag.getInt("priority", 0);
        return new ShapedRecipe(
                id,
                UUID.nameUUIDFromBytes(id.getBytes()),
                width,
                height,
                inputs,
                outputs.getFirst(),
                block,
                priority
        );
    }

    private static @Nullable Recipe parseShapeless(@NotNull String id, @NotNull NbtMap tag) {
        List<ItemStack> inputs = parseInputs(tag.getList("input", NbtType.COMPOUND));
        List<ItemStack> outputs = parseOutputs(tag.getList("output", NbtType.COMPOUND));
        if (inputs == null || outputs == null || outputs.isEmpty()) {
            return null;
        }
        String block = tag.getString("block", "crafting_table");
        int priority = tag.getInt("priority", 0);
        return new ShapelessRecipe(
                id,
                UUID.nameUUIDFromBytes(id.getBytes()),
                inputs,
                outputs.getFirst(),
                block,
                priority
        );
    }

    private static @Nullable List<ItemStack> parseInputs(@Nullable List<NbtMap> list) {
        if (list == null) return null;
        List<ItemStack> result = new ArrayList<>(list.size());
        for (NbtMap item : list) {
            ItemStack st = parseInput(item);
            if (st == null) return null;
            result.add(st);
        }
        return result;
    }

    private static @Nullable ItemStack parseInput(@Nullable NbtMap tag) {
        if (tag == null || tag.isEmpty()) return ItemStack.AIR;
        int count = Math.max(0, tag.getInt("count", 0));
        if (count == 0) {
            return ItemStack.AIR;
        }
        String itemTag = tag.getString("tag", "");
        if (!itemTag.isEmpty()) {
            return ItemStack.builder(Material.STICK).amount(count).set(ItemStack.TAG_RECIPE_ITEM_TAG, itemTag).build();
        }
        String name = tag.getString("name", "");
        if (name.isEmpty()) {
            return ItemStack.AIR;
        }
        int meta = tag.getInt("meta", 0);
        Material mat = Material.fromNamespaceIdOrRegister(name);
        return ItemStack.builder(mat).amount(count).damage(meta == Short.MAX_VALUE ? Short.MAX_VALUE : Math.max(0, meta)).build();
    }

    private static @Nullable List<ItemStack> parseOutputs(@Nullable List<NbtMap> list) {
        if (list == null) return null;
        List<ItemStack> result = new ArrayList<>(list.size());
        for (NbtMap item : list) {
            ItemStack st = parseOutput(item);
            if (st == null) return null;
            result.add(st);
        }
        return result;
    }

    private static @Nullable ItemStack parseOutput(@Nullable NbtMap tag) {
        if (tag == null || tag.isEmpty()) return null;
        String name = tag.getString("name", "");
        if (name.isEmpty()) {
            NbtMap blockTag = tag.getCompound("block");
            if (blockTag != null) {
                name = blockTag.getString("name", "");
            }
        }
        if (name.isEmpty()) return null;
        int count = Math.max(1, tag.getShort("count", (short) 1) & 0xFFFF);
        int meta = Math.max(0, tag.getInt("meta", 0));
        Material mat = Material.fromNamespaceIdOrRegister(name);
        NbtMap data = tag.getCompound("data");
        if (data != null && !data.isEmpty()) {
            NbtMap reconstructed = NbtMap.builder().putString("Name", mat.name()).putByte("Count", (byte) Math.min(127, count)).putShort("Damage", (short) meta).putCompound("tag", data).build();
            ItemStack parsed = ItemStack.fromNbt(reconstructed);
            if (!parsed.isAir()) return parsed;
        }
        return ItemStack.builder(mat).amount(count).damage(meta).build();
    }

    private static @Nullable NbtMap readCompound(@NotNull String resource) {
        try (InputStream raw = VanillaRecipeLoader.class.getClassLoader().getResourceAsStream(resource)) {
            if (raw == null) return null;
            try (NBTInputStream in = NbtUtils.createNetworkReader(new BufferedInputStream(raw, 32768))) {
                Object obj = in.readTag();
                return obj instanceof NbtMap map ? map : null;
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load " + resource, e);
        }
    }

    private static @NotNull List<NbtMap> readCompoundList(@NotNull String resource) {
        try (InputStream raw = VanillaRecipeLoader.class.getClassLoader().getResourceAsStream(resource)) {
            if (raw == null) return List.of();
            try (NBTInputStream in = NbtUtils.createNetworkReader(new BufferedInputStream(raw, 16384))) {
                Object obj = in.readTag();
                if (obj instanceof NbtList<?> list) {
                    List<NbtMap> out = new ArrayList<>(list.size());
                    for (Object el : list) {
                        if (el instanceof NbtMap map) {
                            out.add(map);
                        }
                    }
                    return out;
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load " + resource, e);
        }
        return List.of();
    }
}
