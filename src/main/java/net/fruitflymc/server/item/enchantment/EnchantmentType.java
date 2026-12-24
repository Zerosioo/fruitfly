package net.fruitflymc.server.item.enchantment;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Registry of Bedrock enchantments.
 */
public record EnchantmentType(
        int id,
        @NotNull String name,
        int maxLevel,
        @NotNull EnchantmentRarity rarity
) {

    private static final Map<Integer, EnchantmentType> BY_ID = new ConcurrentHashMap<>();
    private static final Map<String, EnchantmentType> BY_NAME = new ConcurrentHashMap<>();

    public static final EnchantmentType PROTECTION = register(0, "Protection", 4, EnchantmentRarity.COMMON);
    public static final EnchantmentType FIRE_PROTECTION = register(1, "Fire Protection", 4, EnchantmentRarity.UNCOMMON);
    public static final EnchantmentType FEATHER_FALLING = register(2, "Feather Falling", 4, EnchantmentRarity.UNCOMMON);
    public static final EnchantmentType BLAST_PROTECTION = register(3, "Blast Protection", 4, EnchantmentRarity.RARE);
    public static final EnchantmentType PROJECTILE_PROTECTION = register(4, "Projectile Protection", 4, EnchantmentRarity.UNCOMMON);
    public static final EnchantmentType THORNS = register(5, "Thorns", 3, EnchantmentRarity.VERY_RARE);
    public static final EnchantmentType RESPIRATION = register(6, "Respiration", 3, EnchantmentRarity.RARE);
    public static final EnchantmentType DEPTH_STRIDER = register(7, "Depth Strider", 3, EnchantmentRarity.RARE);
    public static final EnchantmentType AQUA_AFFINITY = register(8, "Aqua Affinity", 1, EnchantmentRarity.RARE);
    public static final EnchantmentType SHARPNESS = register(9, "Sharpness", 5, EnchantmentRarity.COMMON);
    public static final EnchantmentType KNOCKBACK = register(12, "Knockback", 2, EnchantmentRarity.UNCOMMON);
    public static final EnchantmentType FIRE_ASPECT = register(13, "Fire Aspect", 2, EnchantmentRarity.RARE);
    public static final EnchantmentType EFFICIENCY = register(15, "Efficiency", 5, EnchantmentRarity.COMMON);
    public static final EnchantmentType SILK_TOUCH = register(16, "Silk Touch", 1, EnchantmentRarity.VERY_RARE);
    public static final EnchantmentType UNBREAKING = register(17, "Unbreaking", 3, EnchantmentRarity.UNCOMMON);
    public static final EnchantmentType FORTUNE = register(18, "Fortune", 3, EnchantmentRarity.RARE);
    public static final EnchantmentType POWER = register(19, "Power", 5, EnchantmentRarity.COMMON);
    public static final EnchantmentType PUNCH = register(20, "Punch", 2, EnchantmentRarity.RARE);
    public static final EnchantmentType FLAME = register(21, "Flame", 1, EnchantmentRarity.RARE);
    public static final EnchantmentType INFINITY = register(22, "Infinity", 1, EnchantmentRarity.VERY_RARE);
    public static final EnchantmentType MENDING = register(26, "Mending", 1, EnchantmentRarity.RARE);
    public static final EnchantmentType CURSE_OF_VANISHING = register(28, "Curse of Vanishing", 1, EnchantmentRarity.VERY_RARE);
    public static final EnchantmentType MULTISHOT = register(33, "Multishot", 1, EnchantmentRarity.RARE);
    public static final EnchantmentType PIERCING = register(34, "Piercing", 4, EnchantmentRarity.COMMON);
    public static final EnchantmentType QUICK_CHARGE = register(35, "Quick Charge", 3, EnchantmentRarity.UNCOMMON);
    public static final EnchantmentType SOUL_SPEED = register(36, "Soul Speed", 3, EnchantmentRarity.VERY_RARE);
    public static final EnchantmentType SWIFT_SNEAK = register(37, "Swift Sneak", 3, EnchantmentRarity.VERY_RARE);

    public static @NotNull EnchantmentType register(
            int id,
            @NotNull String name,
            int maxLevel,
            @NotNull EnchantmentRarity rarity
    ) {
        EnchantmentType type = new EnchantmentType(id, name, maxLevel, rarity);
        BY_ID.put(id, type);
        BY_NAME.put(name.toLowerCase().replace(' ', '_'), type);
        return type;
    }

    public static @Nullable EnchantmentType fromId(int id) {
        return BY_ID.get(id);
    }

    public static @Nullable EnchantmentType fromName(@NotNull String name) {
        return BY_NAME.get(name.toLowerCase().replace(' ', '_'));
    }

    public static @NotNull Collection<EnchantmentType> values() {
        return Collections.unmodifiableCollection(BY_ID.values());
    }

    public boolean compatibleWith(@NotNull EnchantmentType other) {
        if (this.equals(other)) return false;
        if ((this == SILK_TOUCH && other == FORTUNE) || (this == FORTUNE && other == SILK_TOUCH)) return false;
        if ((this == INFINITY && other == MENDING) || (this == MENDING && other == INFINITY)) return false;
        if ((this == MULTISHOT && other == PIERCING) || (this == PIERCING && other == MULTISHOT)) return false;
        boolean protectionGroup = this == PROTECTION || this == FIRE_PROTECTION || this == BLAST_PROTECTION || this == PROJECTILE_PROTECTION;
        boolean otherProt = other == PROTECTION || other == FIRE_PROTECTION || other == BLAST_PROTECTION || other == PROJECTILE_PROTECTION;
        return !(protectionGroup && otherProt);
    }
}
