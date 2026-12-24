package net.fruitflymc.server.item;

import org.cloudburstmc.nbt.NBTInputStream;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtType;
import org.cloudburstmc.nbt.NbtUtils;
import org.cloudburstmc.protocol.bedrock.data.inventory.CreativeItemData;
import org.cloudburstmc.protocol.bedrock.data.inventory.CreativeItemGroup;
import org.cloudburstmc.protocol.bedrock.packet.CreativeContentPacket;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;

/**
 * Creative inventory group and item catalog loaded from {@code fruitfly/creative_items.nbt}.
 *.
 */
public final class CreativeRegistry {

    public record CreativeGroup(
            @NotNull CreativeCategory category,
            @NotNull String name,
            @NotNull ItemStack icon
    ) {
    }

    public record CreativeItem(
            @NotNull ItemStack stack,
            @NotNull String groupName,
            int groupIndex
    ) {
    }

    private static volatile @Nullable CreativeRegistry INSTANCE;

    private final List<CreativeGroup> groups;
    private final List<CreativeItem> items;

    private CreativeRegistry(@NotNull List<CreativeGroup> groups, @NotNull List<CreativeItem> items) {
        this.groups = Collections.unmodifiableList(groups);
        this.items = Collections.unmodifiableList(items);
    }

    public static @NotNull CreativeRegistry get() {
        CreativeRegistry inst = INSTANCE;
        if (inst == null) {
            synchronized (CreativeRegistry.class) {
                inst = INSTANCE;
                if (inst == null) {
                    inst = load();
                    INSTANCE = inst;
                }
            }
        }
        return inst;
    }

    private static @NotNull CreativeRegistry load() {
        List<CreativeGroup> groupList = new ArrayList<>();
        List<CreativeItem> itemList = new ArrayList<>();

        try (InputStream raw = CreativeRegistry.class.getClassLoader().getResourceAsStream("fruitfly/creative_items.nbt")) {
            if (raw != null) {
                try (NBTInputStream in = NbtUtils.createNetworkReader(new BufferedInputStream(raw, 32768))) {
                    Object tag = in.readTag();
                    if (tag instanceof NbtMap root) {
                        List<NbtMap> groupsNbt = root.getList("groups", NbtType.COMPOUND);
                        if (groupsNbt != null) {
                            for (int i = 0; i < groupsNbt.size(); i++) {
                                NbtMap g = groupsNbt.get(i);
                                CreativeCategory cat = CreativeCategory.fromId(g.getInt("category", 0));
                                String name = g.getString("name", "");
                                if (name.isEmpty()) {
                                    name = "anon" + i;
                                }
                                ItemStack icon = parseEntry(g.getCompound("icon"));
                                groupList.add(new CreativeGroup(cat, name, icon));
                            }
                        }
                        List<NbtMap> itemsNbt = root.getList("items", NbtType.COMPOUND);
                        if (itemsNbt != null) {
                            for (NbtMap itemTag : itemsNbt) {
                                int groupIndex = itemTag.getInt("group_index", 0);
                                String groupName = (groupIndex >= 0 && groupIndex < groupList.size())
                                        ? groupList.get(groupIndex).name()
                                        : "";
                                ItemStack stack = parseEntry(itemTag);
                                if (!stack.isAir()) {
                                    itemList.add(new CreativeItem(stack, groupName, groupIndex));
                                }
                            }
                        }
                    }
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load fruitfly/creative_items.nbt", e);
        }

        return new CreativeRegistry(groupList, itemList);
    }

    private static @NotNull ItemStack parseEntry(@Nullable NbtMap entry) {
        if (entry == null || entry.isEmpty()) return ItemStack.AIR;
        String name = entry.getString("name", "");
        if (name.isEmpty()) return ItemStack.AIR;
        int meta = entry.getShort("meta", (short) 0) & 0xFFFF;
        Material mat = Material.fromNamespaceIdOrRegister(name);
        NbtMap nbt = entry.getCompound("nbt");
        if (nbt != null && !nbt.isEmpty()) {
            NbtMap reconstructed = NbtMap.builder().putString("Name", mat.name()).putByte("Count", (byte) 1).putShort("Damage", (short) meta).putCompound("tag", nbt).build();
            ItemStack parsed = ItemStack.fromNbt(reconstructed);
            if (!parsed.isAir()) {
                return parsed;
            }
        }
        return ItemStack.builder(mat).amount(1).damage(meta).build();
    }

    public @NotNull List<CreativeGroup> groups() {
        return groups;
    }

    public @NotNull List<CreativeItem> items() {
        return items;
    }

    private volatile @Nullable CreativeContentPacket cachedPacket;

    public @NotNull CreativeContentPacket buildCreativeContentPacket() {
        CreativeContentPacket cached = this.cachedPacket;
        if (cached != null) {
            return cached;
        }
        CreativeContentPacket packet = new CreativeContentPacket();
        for (CreativeGroup g : groups) {
            packet.getGroups().add(new CreativeItemGroup(
                    g.category().toBedrock(),
                    g.name(),
                    g.icon().toBedrockItemData()
            ));
        }
        int netId = 1;
        for (CreativeItem item : items) {
            packet.getContents().add(new CreativeItemData(
                    item.stack().toBedrockItemData(),
                    netId++,
                    item.groupIndex()
            ));
        }
        this.cachedPacket = packet;
        return packet;
    }
}
