package net.fruitflymc.server.player.playerdb;

import net.fruitflymc.server.coordinate.Pos;
import net.fruitflymc.server.coordinate.Vec;
import net.fruitflymc.server.entity.GameMode;
import net.fruitflymc.server.entity.Player;
import net.fruitflymc.server.entity.effect.EffectType;
import net.fruitflymc.server.entity.effect.PotionEffect;
import net.fruitflymc.server.item.ItemStack;
import org.cloudburstmc.nbt.NBTInputStream;
import org.cloudburstmc.nbt.NBTOutputStream;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtUtils;
import org.jetbrains.annotations.NotNull;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.*;

/**
 * Serializable snapshot of a {@link Player}'s persistent state,
 *.
 */
public record PlayerData(
        @NotNull UUID uuid,
        @NotNull String xuid,
        @NotNull String username,
        @NotNull Pos position,
        @NotNull Vec velocity,
        float health,
        float maxHealth,
        int food,
        int foodTick,
        float exhaustionLevel,
        float saturationLevel,
        int experience,
        int airSupply,
        int maxAirSupply,
        @NotNull GameMode gameMode,
        @NotNull List<ItemStack> inventoryItems,
        @NotNull ItemStack helmet,
        @NotNull ItemStack chestplate,
        @NotNull ItemStack leggings,
        @NotNull ItemStack boots,
        @NotNull ItemStack offHand,
        int mainHandSlot,
        @NotNull List<ItemStack> enderChestItems,
        @NotNull List<PotionEffect> effects,
        int fireTicks,
        double fallDistance,
        int dimensionId
) {

    public static @NotNull PlayerData fromPlayer(@NotNull Player player) {
        List<ItemStack> inv = new ArrayList<>(36);
        for (int i = 0; i < 36; i++) {
            inv.add(player.getInventory().getItemStack(i));
        }
        List<ItemStack> ec = new ArrayList<>(27);
        for (int i = 0; i < 27; i++) {
            ec.add(player.getEnderChest().getItemStack(i));
        }
        int dim = player.getInstance() != null ? player.getInstance().getDimensionType().bedrockDimensionId() : 0;
        return new PlayerData(
                player.getUuid(),
                player.getXuid(),
                player.getUsername(),
                player.getPosition(),
                player.getVelocity(),
                player.getHealth(),
                player.getMaxHealth(),
                player.getFood(),
                player.getFoodTick(),
                player.getFoodExhaustion(),
                player.getFoodSaturation(),
                player.getTotalExperience(),
                player.getAirSupply(),
                player.getMaxAirSupply(),
                player.getGameMode(),
                List.copyOf(inv),
                player.getInventory().getHelmet(),
                player.getInventory().getChestplate(),
                player.getInventory().getLeggings(),
                player.getInventory().getBoots(),
                player.getInventory().getItemInOffHand(),
                player.getHeldSlot(),
                List.copyOf(ec),
                List.copyOf(player.getEffects()),
                player.getFireTicks(),
                player.getFallDistance(),
                dim
        );
    }

    public void applyTo(@NotNull Player player) {
        player.setMaxHealth(maxHealth);
        player.setHealth(health > 0 ? health : maxHealth);
        player.setFood(food);
        player.setFoodTick(foodTick);
        player.setFoodExhaustion(exhaustionLevel);
        player.setFoodSaturation(saturationLevel);
        player.setTotalExperience(experience);
        player.setMaxAirSupply(maxAirSupply);
        player.setAirSupply(airSupply);
        player.setGameMode(gameMode);
        player.refreshPosition(position);
        player.setVelocity(velocity);
        player.setHeldSlot((byte) Math.max(0, Math.min(8, mainHandSlot)));
        player.setFireTicks(fireTicks);
        player.setFallDistance(fallDistance);

        player.getInventory().clear();
        for (int i = 0; i < Math.min(36, inventoryItems.size()); i++) {
            player.getInventory().setItemStack(i, inventoryItems.get(i));
        }
        player.getInventory().setHelmet(helmet);
        player.getInventory().setChestplate(chestplate);
        player.getInventory().setLeggings(leggings);
        player.getInventory().setBoots(boots);
        player.getInventory().setItemInOffHand(offHand);

        player.getEnderChest().clear();
        for (int i = 0; i < Math.min(27, enderChestItems.size()); i++) {
            player.getEnderChest().setItemStack(i, enderChestItems.get(i));
        }

        player.clearEffects();
        for (PotionEffect effect : effects) {
            player.addEffect(effect);
        }
    }

    public @NotNull String toJson() {
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("UUID", uuid.toString());
        root.put("XUID", xuid);
        root.put("Username", username);
        root.put("Position", List.of(position.x(), position.y(), position.z()));
        root.put("Velocity", List.of(velocity.x(), velocity.y(), velocity.z()));
        root.put("Yaw", (double) position.yaw());
        root.put("Pitch", (double) position.pitch());
        root.put("Health", (double) health);
        root.put("MaxHealth", (double) maxHealth);
        root.put("Hunger", food);
        root.put("FoodTick", foodTick);
        root.put("ExhaustionLevel", (double) exhaustionLevel);
        root.put("SaturationLevel", (double) saturationLevel);
        root.put("Experience", experience);
        root.put("AirSupply", airSupply);
        root.put("MaxAirSupply", maxAirSupply);
        root.put("GameMode", gameMode.id());

        Map<String, Object> invMap = new LinkedHashMap<>();
        invMap.put("Items", encodeSlots(inventoryItems));
        invMap.put("Boots", encodeItemBase64(boots));
        invMap.put("Leggings", encodeItemBase64(leggings));
        invMap.put("Chestplate", encodeItemBase64(chestplate));
        invMap.put("Helmet", encodeItemBase64(helmet));
        invMap.put("OffHand", encodeItemBase64(offHand));
        invMap.put("MainHandSlot", mainHandSlot);
        root.put("Inventory", invMap);

        root.put("EnderChestInventory", encodeSlots(enderChestItems));

        List<Map<String, Object>> effList = new ArrayList<>();
        for (PotionEffect eff : effects) {
            Map<String, Object> em = new LinkedHashMap<>();
            em.put("ID", eff.type().id());
            em.put("Level", eff.level());
            em.put("Duration", (long) eff.durationTicks() * 50_000_000L);
            em.put("Ambient", eff.ambient());
            em.put("ParticlesHidden", eff.particlesHidden());
            em.put("Infinite", eff.infinite());
            effList.add(em);
        }
        root.put("Effects", effList);
        root.put("FireTicks", (long) fireTicks);
        root.put("FallDistance", fallDistance);
        root.put("Dimension", dimensionId);
        return MiniJson.stringify(root);
    }

    @SuppressWarnings("unchecked")
    public static @NotNull PlayerData fromJson(@NotNull String json) {
        Map<String, Object> root = (Map<String, Object>) MiniJson.parse(json);
        UUID uuid = UUID.fromString(asString(root.get("UUID"), UUID.randomUUID().toString()));
        String xuid = asString(root.get("XUID"), "");
        String username = asString(root.get("Username"), "Player");

        List<Object> posArr = (List<Object>) root.getOrDefault("Position", List.of(0.0, 64.0, 0.0));
        float yaw = asFloat(root.get("Yaw"), 0f);
        float pitch = asFloat(root.get("Pitch"), 0f);
        Pos pos = new Pos(asDouble(posArr, 0), asDouble(posArr, 1), asDouble(posArr, 2), yaw, pitch);

        List<Object> velArr = (List<Object>) root.getOrDefault("Velocity", List.of(0.0, 0.0, 0.0));
        Vec vel = new Vec(asDouble(velArr, 0), asDouble(velArr, 1), asDouble(velArr, 2));

        float health = asFloat(root.get("Health"), 20f);
        float maxHealth = asFloat(root.get("MaxHealth"), 20f);
        int hunger = asInt(root.get("Hunger"), 20);
        int foodTick = asInt(root.get("FoodTick"), 0);
        float exhaustion = asFloat(root.get("ExhaustionLevel"), 0f);
        float saturation = asFloat(root.get("SaturationLevel"), 5f);
        int exp = asInt(root.get("Experience"), 0);
        int airSupply = asInt(root.get("AirSupply"), 300);
        int maxAirSupply = asInt(root.get("MaxAirSupply"), 300);
        GameMode mode = GameMode.fromId(asInt(root.get("GameMode"), 0));

        List<ItemStack> invItems = new ArrayList<>(Collections.nCopies(36, ItemStack.AIR));
        ItemStack boots = ItemStack.AIR, leggings = ItemStack.AIR, chestplate = ItemStack.AIR, helmet = ItemStack.AIR, offHand = ItemStack.AIR;
        int mainHandSlot = 0;
        if (root.get("Inventory") instanceof Map<?, ?> invMap) {
            decodeSlots((List<Object>) invMap.get("Items"), invItems);
            boots = decodeItemBase64((String) invMap.get("Boots"));
            leggings = decodeItemBase64((String) invMap.get("Leggings"));
            chestplate = decodeItemBase64((String) invMap.get("Chestplate"));
            helmet = decodeItemBase64((String) invMap.get("Helmet"));
            offHand = decodeItemBase64((String) invMap.get("OffHand"));
            mainHandSlot = asInt(invMap.get("MainHandSlot"), 0);
        }

        List<ItemStack> enderChest = new ArrayList<>(Collections.nCopies(27, ItemStack.AIR));
        decodeSlots((List<Object>) root.get("EnderChestInventory"), enderChest);

        List<PotionEffect> effects = new ArrayList<>();
        if (root.get("Effects") instanceof List<?> rawEffects) {
            for (Object o : rawEffects) {
                if (o instanceof Map<?, ?> em) {
                    EffectType type = EffectType.fromId(asInt(em.get("ID"), -1));
                    if (type == null) continue;
                    int lvl = asInt(em.get("Level"), 1);
                    long nanos = asLong(em.get("Duration"), 0L);
                    int ticks = (int) Math.max(0L, nanos / 50_000_000L);
                    boolean ambient = asBool(em.get("Ambient"), false);
                    boolean hidden = asBool(em.get("ParticlesHidden"), false);
                    boolean infinite = asBool(em.get("Infinite"), false);
                    effects.add(new PotionEffect(type, lvl, ticks, ambient, hidden, infinite));
                }
            }
        }

        int fireTicks = asInt(root.get("FireTicks"), 0);
        double fallDistance = asDouble(root.get("FallDistance"), 0.0);
        int dimId = asInt(root.get("Dimension"), 0);

        return new PlayerData(
                uuid, xuid, username, pos, vel, health, maxHealth, hunger, foodTick,
                exhaustion, saturation, exp, airSupply, maxAirSupply, mode,
                invItems, helmet, chestplate, leggings, boots, offHand, mainHandSlot,
                enderChest, effects, fireTicks, fallDistance, dimId
        );
    }

    private static List<Map<String, Object>> encodeSlots(List<ItemStack> items) {
        List<Map<String, Object>> slots = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            ItemStack item = items.get(i);
            if (!item.isAir()) {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("Slot", i);
                m.put("Item", encodeItemBase64(item));
                slots.add(m);
            }
        }
        return slots;
    }

    @SuppressWarnings("unchecked")
    private static void decodeSlots(List<Object> raw, List<ItemStack> out) {
        if (raw == null) return;
        for (Object o : raw) {
            if (o instanceof Map<?, ?> m) {
                int slot = asInt(m.get("Slot"), -1);
                if (slot >= 0 && slot < out.size()) {
                    out.set(slot, decodeItemBase64((String) m.get("Item")));
                }
            }
        }
    }

    private static String encodeItemBase64(ItemStack stack) {
        if (stack == null || stack.isAir()) return null;
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             NBTOutputStream out = NbtUtils.createWriterLE(baos)) {
            out.writeTag(stack.toNbt());
            return Base64.getEncoder().encodeToString(baos.toByteArray());
        } catch (IOException e) {
            return null;
        }
    }

    private static ItemStack decodeItemBase64(String b64) {
        if (b64 == null || b64.isEmpty()) return ItemStack.AIR;
        byte[] bytes = Base64.getDecoder().decode(b64);
        try (NBTInputStream in = NbtUtils.createReaderLE(new ByteArrayInputStream(bytes))) {
            Object tag = in.readTag();
            return tag instanceof NbtMap map ? ItemStack.fromNbt(map) : ItemStack.AIR;
        } catch (IOException e) {
            return ItemStack.AIR;
        }
    }

    private static String asString(Object o, String def) {
        return o instanceof String s ? s : def;
    }

    private static int asInt(Object o, int def) {
        return o instanceof Number n ? n.intValue() : def;
    }

    private static long asLong(Object o, long def) {
        return o instanceof Number n ? n.longValue() : def;
    }

    private static float asFloat(Object o, float def) {
        return o instanceof Number n ? n.floatValue() : def;
    }

    private static double asDouble(Object o, double def) {
        return o instanceof Number n ? n.doubleValue() : def;
    }

    private static double asDouble(List<Object> list, int idx) {
        return idx < list.size() ? asDouble(list.get(idx), 0.0) : 0.0;
    }

    private static boolean asBool(Object o, boolean def) {
        return o instanceof Boolean b ? b : def;
    }
}
