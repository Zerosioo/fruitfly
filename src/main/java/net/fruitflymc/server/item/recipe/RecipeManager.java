package net.fruitflymc.server.item.recipe;

import net.fruitflymc.server.item.ItemStack;
import org.cloudburstmc.protocol.bedrock.data.definitions.SimpleItemDefinition;
import org.cloudburstmc.protocol.bedrock.data.inventory.crafting.PotionMixData;
import org.cloudburstmc.protocol.bedrock.data.inventory.crafting.RecipeUnlockingRequirement;
import org.cloudburstmc.protocol.bedrock.data.inventory.crafting.recipe.FurnaceRecipeData;
import org.cloudburstmc.protocol.bedrock.data.inventory.crafting.recipe.MultiRecipeData;
import org.cloudburstmc.protocol.bedrock.data.inventory.crafting.recipe.ShapedRecipeData;
import org.cloudburstmc.protocol.bedrock.data.inventory.crafting.recipe.ShapelessRecipeData;
import org.cloudburstmc.protocol.bedrock.data.inventory.crafting.recipe.SmithingTransformRecipeData;
import org.cloudburstmc.protocol.bedrock.data.inventory.crafting.recipe.SmithingTrimRecipeData;
import org.cloudburstmc.protocol.bedrock.data.inventory.descriptor.DefaultDescriptor;
import org.cloudburstmc.protocol.bedrock.data.inventory.descriptor.ItemDescriptorWithCount;
import org.cloudburstmc.protocol.bedrock.data.inventory.descriptor.ItemTagDescriptor;
import org.cloudburstmc.protocol.bedrock.packet.CraftingDataPacket;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Central recipe registry and Bedrock {@link CraftingDataPacket} encoder,
 *.
 */
public final class RecipeManager {

    private final List<Recipe> recipes = new CopyOnWriteArrayList<>();

    public void addRecipe(@NotNull Recipe recipe) {
        recipes.add(Objects.requireNonNull(recipe, "recipe"));
    }

    public boolean removeRecipe(@NotNull Recipe recipe) {
        return recipes.remove(recipe);
    }

    public @NotNull List<Recipe> getRecipes() {
        return Collections.unmodifiableList(recipes);
    }

    public void clear() {
        recipes.clear();
    }

    public void registerVanillaRecipes() {
        recipes.addAll(VanillaRecipeLoader.loadVanillaRecipes());
    }

    public @NotNull CraftingDataPacket buildCraftingDataPacket() {
        CraftingDataPacket packet = new CraftingDataPacket();
        packet.setCleanRecipes(true);
        AtomicInteger netId = new AtomicInteger(1);

        for (Recipe recipe : recipes) {
            switch (recipe) {
                case ShapedRecipe s -> packet.getCraftingData().add(ShapedRecipeData.shaped(
                        s.id(),
                        s.width(),
                        s.height(),
                        s.inputs().stream().map(RecipeManager::toDescriptor).toList(),
                        List.of(s.output().toBedrockItemData()),
                        s.uuid(),
                        s.block(),
                        s.priority(),
                        netId.getAndIncrement(),
                        true,
                        RecipeUnlockingRequirement.INVALID
                ));
                case ShapelessRecipe sl -> packet.getCraftingData().add(ShapelessRecipeData.shapeless(
                        sl.id(),
                        sl.inputs().stream().map(RecipeManager::toDescriptor).toList(),
                        List.of(sl.output().toBedrockItemData()),
                        sl.uuid(),
                        sl.block(),
                        sl.priority(),
                        netId.getAndIncrement(),
                        RecipeUnlockingRequirement.INVALID
                ));
                case FurnaceRecipe f -> packet.getCraftingData().add(FurnaceRecipeData.of(
                        f.input().material().bedrockRuntimeId(),
                        f.input().damage(),
                        f.output().toBedrockItemData(),
                        f.block()
                ));
                case SmithingTransformRecipe st -> packet.getCraftingData().add(SmithingTransformRecipeData.of(
                        st.id(),
                        toDescriptor(st.template()),
                        toDescriptor(st.base()),
                        toDescriptor(st.addition()),
                        st.output().toBedrockItemData(),
                        st.block(),
                        netId.getAndIncrement()
                ));
                case SmithingTrimRecipe str -> packet.getCraftingData().add(SmithingTrimRecipeData.of(
                        str.id(),
                        toDescriptor(str.template()),
                        toDescriptor(str.base()),
                        toDescriptor(str.addition()),
                        str.block(),
                        netId.getAndIncrement()
                ));
                case PotionRecipe p -> {
                    int inDmg = p.input().potionType() != null ? p.input().potionType().id() : p.input().damage();
                    int outDmg = p.output().potionType() != null ? p.output().potionType().id() : p.output().damage();
                    packet.getPotionMixData().add(new PotionMixData(
                            p.input().material().bedrockRuntimeId(),
                            inDmg,
                            p.reagent().material().bedrockRuntimeId(),
                            p.reagent().damage(),
                            p.output().material().bedrockRuntimeId(),
                            outDmg
                    ));
                }
                case MultiRecipe m -> packet.getCraftingData().add(MultiRecipeData.of(m.uuid(), netId.getAndIncrement()));
            }
        }
        return packet;
    }

    private static ItemDescriptorWithCount toDescriptor(@NotNull ItemStack stack) {
        if (stack.isAir()) {
            return ItemDescriptorWithCount.EMPTY;
        }
        String itemTag = stack.getTag(ItemStack.TAG_RECIPE_ITEM_TAG);
        if (itemTag != null && !itemTag.isEmpty()) {
            return new ItemDescriptorWithCount(new ItemTagDescriptor(itemTag), stack.amount());
        }
        return new ItemDescriptorWithCount(
                new DefaultDescriptor(
                        new SimpleItemDefinition(
                                stack.material().name(),
                                stack.material().bedrockRuntimeId(),
                                stack.material().isComponentBased()
                        ),
                        stack.damage(),
                        stack.material().name()
                ),
                stack.amount()
        );
    }
}
