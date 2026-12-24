package net.fruitflymc.server.instance.block.customblock;

import net.fruitflymc.server.instance.block.Block;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtMapBuilder;
import org.cloudburstmc.nbt.NbtType;
import org.cloudburstmc.protocol.bedrock.data.BlockPropertyData;
import org.jetbrains.annotations.NotNull;

import java.util.*;

/**
 * Data-driven custom block definition sent in {@code StartGamePacket} block properties,
 *.
 */
public final class CustomBlockDefinition {

    private final Block block;
    private final CustomBlockProperties properties;
    private final List<CustomBlockPermutation> permutations;
    private final Map<String, List<Object>> states;

    private CustomBlockDefinition(Builder builder) {
        this.block = Block.registerCustom(builder.identifier, builder.solid, builder.liquid);
        this.properties = builder.properties;
        this.permutations = List.copyOf(builder.permutations);
        this.states = Map.copyOf(builder.states);
    }

    public static @NotNull Builder builder(@NotNull String identifier) {
        return new Builder(identifier);
    }

    public @NotNull Block block() {
        return block;
    }

    public @NotNull String identifier() {
        return block.name();
    }

    public @NotNull CustomBlockProperties properties() {
        return properties;
    }

    public @NotNull List<CustomBlockPermutation> permutations() {
        return permutations;
    }

    public @NotNull BlockPropertyData toBedrockPropertyData() {
        NbtMapBuilder root = NbtMap.builder().putCompound("components", properties.toComponentsNbt()).putCompound("vanilla_block_data", NbtMap.builder().putInt("block_id", block.id()).putString("material", "dirt").build());

        if (!states.isEmpty()) {
            List<NbtMap> propList = new ArrayList<>();
            for (Map.Entry<String, List<Object>> entry : states.entrySet()) {
                propList.add(NbtMap.builder().putString("name", entry.getKey()).putList("enum", NbtType.STRING, entry.getValue().stream().map(Object::toString).toList()).build());
            }
            root.putList("properties", NbtType.COMPOUND, propList);
        }

        if (!permutations.isEmpty()) {
            List<NbtMap> permList = new ArrayList<>();
            for (CustomBlockPermutation perm : permutations) {
                permList.add(NbtMap.builder().putString("condition", perm.condition()).putCompound("components", perm.properties().toComponentsNbt()).build());
            }
            root.putList("permutations", NbtType.COMPOUND, permList);
        }

        return new BlockPropertyData(block.name(), root.build());
    }

    public static final class Builder {
        private final String identifier;
        private boolean solid = true;
        private boolean liquid = false;
        private CustomBlockProperties properties = CustomBlockProperties.builder().build();
        private final List<CustomBlockPermutation> permutations = new ArrayList<>();
        private final Map<String, List<Object>> states = new LinkedHashMap<>();

        private Builder(@NotNull String identifier) {
            this.identifier = Objects.requireNonNull(identifier, "identifier");
        }

        public @NotNull Builder solid(boolean solid) {
            this.solid = solid;
            return this;
        }

        public @NotNull Builder liquid(boolean liquid) {
            this.liquid = liquid;
            return this;
        }

        public @NotNull Builder properties(@NotNull CustomBlockProperties properties) {
            this.properties = Objects.requireNonNull(properties);
            return this;
        }

        public @NotNull Builder addPermutation(@NotNull String condition, @NotNull CustomBlockProperties props) {
            this.permutations.add(new CustomBlockPermutation(condition, props));
            return this;
        }

        public @NotNull Builder addState(@NotNull String name, @NotNull List<Object> values) {
            this.states.put(name, List.copyOf(values));
            return this;
        }

        public @NotNull CustomBlockDefinition build() {
            return new CustomBlockDefinition(this);
        }
    }
}
