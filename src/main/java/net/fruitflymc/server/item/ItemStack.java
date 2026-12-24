package net.fruitflymc.server.item;

import net.fruitflymc.server.item.enchantment.Enchantment;
import net.fruitflymc.server.item.enchantment.EnchantmentType;
import net.fruitflymc.server.item.potion.PotionType;
import net.fruitflymc.server.tag.Tag;
import net.fruitflymc.server.tag.TagHandler;
import net.fruitflymc.server.tag.TagReadable;
import net.fruitflymc.server.text.Component;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtMapBuilder;
import org.cloudburstmc.nbt.NbtType;
import org.cloudburstmc.protocol.bedrock.data.definitions.SimpleItemDefinition;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

/**
 * Immutable item stack representation
 * with Bedrock NBT serialization, enchantments, damage/durability, and potion support.
 */
public final class ItemStack implements TagReadable {

    public static final ItemStack AIR = new ItemStack(Material.AIR, 0, 0, null, List.of(), Map.of(), null, TagHandler.newConcurrent());

    private final Material material;
    private final int amount;
    private final int damage;
    private final @Nullable Component customName;
    private final List<Component> lore;
    private final Map<EnchantmentType, Integer> enchantments;
    private final @Nullable PotionType potionType;
    private final TagHandler tagHandler;

    private ItemStack(
            @NotNull Material material,
            int amount,
            int damage,
            @Nullable Component customName,
            @NotNull List<Component> lore,
            @NotNull Map<EnchantmentType, Integer> enchantments,
            @Nullable PotionType potionType,
            @NotNull TagHandler tagHandler
    ) {
        this.material = Objects.requireNonNull(material, "material");
        this.amount = material.isAir() ? 0 : Math.max(0, amount);
        this.damage = Math.max(0, damage);
        this.customName = customName;
        this.lore = List.copyOf(lore);
        this.enchantments = Map.copyOf(enchantments);
        this.potionType = potionType;
        this.tagHandler = tagHandler;
    }

    public static @NotNull ItemStack of(@NotNull Material material) {
        return of(material, 1);
    }

    public static @NotNull ItemStack of(@NotNull Material material, int amount) {
        if (material.isAir() || amount <= 0) {
            return AIR;
        }
        return new ItemStack(material, amount, 0, null, List.of(), Map.of(), null, TagHandler.newConcurrent());
    }

    public static @NotNull Builder builder(@NotNull Material material) {
        return new Builder(material);
    }

    public @NotNull Material material() {
        return material;
    }

    public int amount() {
        return amount;
    }

    public int damage() {
        return damage;
    }

    public boolean isAir() {
        return material.isAir() || amount <= 0;
    }

    public @Nullable Component customName() {
        return customName;
    }

    public @NotNull List<Component> lore() {
        return lore;
    }

    public @NotNull Map<EnchantmentType, Integer> enchantments() {
        return enchantments;
    }

    public int enchantmentLevel(@NotNull EnchantmentType type) {
        return enchantments.getOrDefault(type, 0);
    }

    public boolean hasEnchantment(@NotNull EnchantmentType type) {
        return enchantments.containsKey(type);
    }

    public @Nullable PotionType potionType() {
        return potionType;
    }

    @Contract(pure = true)
    public @NotNull ItemStack withAmount(int amount) {
        if (material.isAir() || amount <= 0) {
            return AIR;
        }
        return new ItemStack(material, amount, damage, customName, lore, enchantments, potionType, tagHandler.newHandler());
    }

    @Contract(pure = true)
    public @NotNull ItemStack withDamage(int damage) {
        if (isAir()) return AIR;
        return new ItemStack(material, amount, damage, customName, lore, enchantments, potionType, tagHandler.newHandler());
    }

    @Contract(pure = true)
    public @NotNull ItemStack withCustomName(@Nullable Component customName) {
        if (isAir()) return AIR;
        return new ItemStack(material, amount, damage, customName, lore, enchantments, potionType, tagHandler.newHandler());
    }

    @Contract(pure = true)
    public @NotNull ItemStack withLore(@NotNull List<Component> lore) {
        if (isAir()) return AIR;
        return new ItemStack(material, amount, damage, customName, lore, enchantments, potionType, tagHandler.newHandler());
    }

    @Contract(pure = true)
    public @NotNull ItemStack withEnchantment(@NotNull EnchantmentType type, int level) {
        if (isAir()) return AIR;
        Map<EnchantmentType, Integer> next = new HashMap<>(enchantments);
        if (level <= 0) {
            next.remove(type);
        } else {
            next.put(type, level);
        }
        return new ItemStack(material, amount, damage, customName, lore, next, potionType, tagHandler.newHandler());
    }

    @Contract(pure = true)
    public @NotNull ItemStack withEnchantment(@NotNull Enchantment enchantment) {
        return withEnchantment(enchantment.type(), enchantment.level());
    }

    @Contract(pure = true)
    public @NotNull ItemStack withoutEnchantment(@NotNull EnchantmentType type) {
        if (isAir() || !enchantments.containsKey(type)) return this;
        Map<EnchantmentType, Integer> next = new HashMap<>(enchantments);
        next.remove(type);
        return new ItemStack(material, amount, damage, customName, lore, next, potionType, tagHandler.newHandler());
    }

    @Contract(pure = true)
    public @NotNull ItemStack withPotionType(@Nullable PotionType potionType) {
        if (isAir()) return AIR;
        return new ItemStack(material, amount, damage, customName, lore, enchantments, potionType, tagHandler.newHandler());
    }

    @Contract(pure = true)
    public <T> @NotNull ItemStack withTag(@NotNull Tag<T> tag, @Nullable T value) {
        if (isAir()) return AIR;
        TagHandler next = tagHandler.newHandler();
        next.setTag(tag, value);
        return new ItemStack(material, amount, damage, customName, lore, enchantments, potionType, next);
    }

    @Override
    public <T> @Nullable T getTag(@NotNull Tag<T> tag) {
        return tagHandler.getTag(tag);
    }

    @Override
    public boolean hasTag(@NotNull Tag<?> tag) {
        return tagHandler.hasTag(tag);
    }

    public boolean isSimilar(@NotNull ItemStack other) {
        return material == other.material
                && damage == other.damage
                && Objects.equals(customName, other.customName)
                && lore.equals(other.lore)
                && enchantments.equals(other.enchantments)
                && potionType == other.potionType;
    }

    public @NotNull Builder toBuilder() {
        return new Builder(this);
    }

    /**
     * Serializes this stack to standard Bedrock NBT format.
     */
    public @NotNull NbtMap toNbt() {
        if (isAir()) {
            return NbtMap.EMPTY;
        }
        NbtMapBuilder root = NbtMap.builder().putString("Name", material.name()).putByte("Count", (byte) Math.min(127, amount)).putShort("Damage", (short) (potionType != null ? potionType.id() : damage));

        NbtMapBuilder tag = NbtMap.builder();
        boolean hasTag = false;

        if (customName != null || !lore.isEmpty()) {
            NbtMapBuilder display = NbtMap.builder();
            if (customName != null) {
                display.putString("Name", customName.toLegacyString());
            }
            if (!lore.isEmpty()) {
                display.putList("Lore", NbtType.STRING, lore.stream().map(Component::toLegacyString).toList());
            }
            tag.putCompound("display", display.build());
            hasTag = true;
        }

        if (!enchantments.isEmpty()) {
            List<NbtMap> enchList = new ArrayList<>(enchantments.size());
            for (Map.Entry<EnchantmentType, Integer> e : enchantments.entrySet()) {
                enchList.add(NbtMap.builder().putShort("id", (short) e.getKey().id()).putShort("lvl", e.getValue().shortValue()).build());
            }
            tag.putList("ench", NbtType.COMPOUND, enchList);
            hasTag = true;
        }

        if (hasTag) {
            root.putCompound("tag", tag.build());
        }
        return root.build();
    }

    /**
     * Deserializes a stack from standard Bedrock NBT format.
     */
    public static @NotNull ItemStack fromNbt(@Nullable NbtMap nbt) {
        if (nbt == null || nbt.isEmpty()) {
            return AIR;
        }
        String name = nbt.getString("Name", "");
        int count = nbt.getByte("Count", (byte) 0) & 0xFF;
        if (name.isEmpty() || count <= 0) {
            return AIR;
        }
        Material mat = Material.fromNamespaceIdOrRegister(name);
        int dmg = nbt.getShort("Damage", (short) 0) & 0xFFFF;
        Builder builder = builder(mat).amount(count);

        if (mat == Material.POTION || mat == Material.SPLASH_POTION || mat == Material.LINGERING_POTION) {
            builder.potionType(PotionType.fromId(dmg));
        } else {
            builder.damage(dmg);
        }

        NbtMap tag = nbt.getCompound("tag");
        if (tag != null && !tag.isEmpty()) {
            NbtMap display = tag.getCompound("display");
            if (display != null && !display.isEmpty()) {
                if (display.containsKey("Name")) {
                    builder.customName(Component.text(display.getString("Name")));
                }
                List<String> loreStrings = display.getList("Lore", NbtType.STRING);
                if (loreStrings != null && !loreStrings.isEmpty()) {
                    builder.lore(loreStrings.stream().map(Component::text).toList());
                }
            }
            List<NbtMap> enchList = tag.getList("ench", NbtType.COMPOUND);
            if (enchList != null) {
                for (NbtMap ench : enchList) {
                    int id = ench.getShort("id", (short) -1);
                    int lvl = ench.getShort("lvl", (short) 1);
                    EnchantmentType type = EnchantmentType.fromId(id);
                    if (type != null && lvl > 0) {
                        builder.enchantment(type, lvl);
                    }
                }
            }
        }
        return builder.build();
    }

    public static final Tag<Integer> TAG_REPAIR_COST = Tag.Integer("RepairCost");
    public static final Tag<String> TAG_RECIPE_ITEM_TAG = Tag.String("recipe_item_tag");
    public static final Tag<String> TAG_BOOK_TITLE = Tag.String("title");
    public static final Tag<String> TAG_BOOK_AUTHOR = Tag.String("author");
    public static final Tag<Integer> TAG_BOOK_GENERATION = Tag.Integer("generation");
    public static final Tag<String[]> TAG_BOOK_PAGES = Tag.Custom("pages", String[].class);

    public @NotNull ItemData toBedrockItemData() {
        if (isAir()) {
            return ItemData.AIR;
        }
        NbtMap nbt = toNbt();
        NbtMap tag = nbt.getCompound("tag");
        return ItemData.builder().definition(new SimpleItemDefinition(material.name(), material.bedrockRuntimeId(), material.isComponentBased())).damage(potionType != null ? potionType.id() : damage).count(amount).tag(tag != null && !tag.isEmpty() ? tag : null).build();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ItemStack other)) return false;
        return amount == other.amount && isSimilar(other);
    }

    @Override
    public int hashCode() {
        return Objects.hash(material, amount, damage, customName, lore, enchantments, potionType);
    }

    @Override
    public String toString() {
        return isAir() ? "ItemStack[AIR]" : "ItemStack[" + material.name() + " x" + amount + "]";
    }

    public static final class Builder {
        private final Material material;
        private int amount = 1;
        private int damage = 0;
        private @Nullable Component customName;
        private List<Component> lore = new ArrayList<>();
        private final Map<EnchantmentType, Integer> enchantments = new HashMap<>();
        private @Nullable PotionType potionType;
        private final TagHandler tagHandler;

        private Builder(@NotNull Material material) {
            this.material = Objects.requireNonNull(material);
            this.tagHandler = TagHandler.newConcurrent();
        }

        private Builder(@NotNull ItemStack existing) {
            this.material = existing.material;
            this.amount = existing.amount;
            this.damage = existing.damage;
            this.customName = existing.customName;
            this.lore = new ArrayList<>(existing.lore);
            this.enchantments.putAll(existing.enchantments);
            this.potionType = existing.potionType;
            this.tagHandler = existing.tagHandler.newHandler();
        }

        public @NotNull Builder amount(int amount) {
            this.amount = amount;
            return this;
        }

        public @NotNull Builder damage(int damage) {
            this.damage = Math.max(0, damage);
            return this;
        }

        public @NotNull Builder customName(@Nullable Component customName) {
            this.customName = customName;
            return this;
        }

        public @NotNull Builder lore(@NotNull List<Component> lore) {
            this.lore = new ArrayList<>(lore);
            return this;
        }

        public @NotNull Builder lore(Component... lore) {
            this.lore = new ArrayList<>(List.of(lore));
            return this;
        }

        public @NotNull Builder enchantment(@NotNull EnchantmentType type, int level) {
            if (level > 0) {
                this.enchantments.put(type, level);
            }
            return this;
        }

        public @NotNull Builder potionType(@Nullable PotionType potionType) {
            this.potionType = potionType;
            return this;
        }

        public <T> @NotNull Builder set(@NotNull Tag<T> tag, @Nullable T value) {
            this.tagHandler.setTag(tag, value);
            return this;
        }

        public @NotNull ItemStack build() {
            if (material.isAir() || amount <= 0) {
                return AIR;
            }
            return new ItemStack(material, amount, damage, customName, lore, enchantments, potionType, tagHandler.newHandler());
        }
    }
}
