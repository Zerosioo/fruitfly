package net.fruitflymc.server.instance.block.customblock;

import net.fruitflymc.server.collision.BoundingBox;
import net.fruitflymc.server.coordinate.Vec;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtMapBuilder;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Properties applied to a custom Bedrock block or permutation.
 */
public final class CustomBlockProperties {

    private final @Nullable BoundingBox collisionBox;
    private final @Nullable BoundingBox selectionBox;
    private final boolean cube;
    private final @Nullable String geometry;
    private final @Nullable String mapColour;
    private final Vec rotation;
    private final Vec scale;
    private final Vec translation;
    private final Map<String, CustomBlockMaterial> textures;

    private CustomBlockProperties(Builder builder) {
        this.collisionBox = builder.collisionBox;
        this.selectionBox = builder.selectionBox;
        this.cube = builder.cube;
        this.geometry = builder.geometry;
        this.mapColour = builder.mapColour;
        this.rotation = builder.rotation;
        this.scale = builder.scale;
        this.translation = builder.translation;
        this.textures = Map.copyOf(builder.textures);
    }

    public static @NotNull Builder builder() {
        return new Builder();
    }

    public @Nullable BoundingBox collisionBox() {
        return collisionBox;
    }

    public @Nullable BoundingBox selectionBox() {
        return selectionBox;
    }

    public boolean cube() {
        return cube;
    }

    public @Nullable String geometry() {
        return geometry;
    }

    public @Nullable String mapColour() {
        return mapColour;
    }

    public @NotNull Vec rotation() {
        return rotation;
    }

    public @NotNull Vec scale() {
        return scale;
    }

    public @NotNull Vec translation() {
        return translation;
    }

    public @NotNull Map<String, CustomBlockMaterial> textures() {
        return textures;
    }

    public @NotNull NbtMap toComponentsNbt() {
        NbtMapBuilder components = NbtMap.builder();
        if (collisionBox != null) {
            Vec origin = new Vec((collisionBox.minX() - 0.5) * 16, collisionBox.minY() * 16, (collisionBox.minZ() - 0.5) * 16);
            Vec size = new Vec(collisionBox.width() * 16, collisionBox.height() * 16, collisionBox.depth() * 16);
            components.putCompound("minecraft:collision_box", NbtMap.builder().putBoolean("enabled", true).putList("origin", org.cloudburstmc.nbt.NbtType.FLOAT, List.of((float) origin.x(), (float) origin.y(), (float) origin.z())).putList("size", org.cloudburstmc.nbt.NbtType.FLOAT, List.of((float) size.x(), (float) size.y(), (float) size.z())).build());
        }
        if (selectionBox != null) {
            Vec origin = new Vec((selectionBox.minX() - 0.5) * 16, selectionBox.minY() * 16, (selectionBox.minZ() - 0.5) * 16);
            Vec size = new Vec(selectionBox.width() * 16, selectionBox.height() * 16, selectionBox.depth() * 16);
            components.putCompound("minecraft:selection_box", NbtMap.builder().putBoolean("enabled", true).putList("origin", org.cloudburstmc.nbt.NbtType.FLOAT, List.of((float) origin.x(), (float) origin.y(), (float) origin.z())).putList("size", org.cloudburstmc.nbt.NbtType.FLOAT, List.of((float) size.x(), (float) size.y(), (float) size.z())).build());
        }
        if (geometry != null && !geometry.isEmpty()) {
            components.putCompound("minecraft:geometry", NbtMap.builder().putString("identifier", geometry).build());
        } else if (cube) {
            components.putCompound("minecraft:unit_cube", NbtMap.EMPTY);
        }
        if (mapColour != null && !mapColour.isEmpty()) {
            components.putCompound("minecraft:map_color", NbtMap.builder().putString("color", mapColour).build());
        }
        if (!textures.isEmpty()) {
            NbtMapBuilder matInstances = NbtMap.builder();
            for (Map.Entry<String, CustomBlockMaterial> e : textures.entrySet()) {
                matInstances.putCompound(e.getKey(), e.getValue().toNbt());
            }
            components.putCompound("minecraft:material_instances", NbtMap.builder().putCompound("mappings", NbtMap.EMPTY).putCompound("materials", matInstances.build()).build());
        }
        return components.build();
    }

    public static final class Builder {
        private @Nullable BoundingBox collisionBox = BoundingBox.FULL_BLOCK;
        private @Nullable BoundingBox selectionBox = BoundingBox.FULL_BLOCK;
        private boolean cube = true;
        private @Nullable String geometry;
        private @Nullable String mapColour;
        private Vec rotation = Vec.ZERO;
        private Vec scale = new Vec(1, 1, 1);
        private Vec translation = Vec.ZERO;
        private final Map<String, CustomBlockMaterial> textures = new HashMap<>();

        public @NotNull Builder collisionBox(@Nullable BoundingBox collisionBox) {
            this.collisionBox = collisionBox;
            return this;
        }

        public @NotNull Builder selectionBox(@Nullable BoundingBox selectionBox) {
            this.selectionBox = selectionBox;
            return this;
        }

        public @NotNull Builder cube(boolean cube) {
            this.cube = cube;
            return this;
        }

        public @NotNull Builder geometry(@Nullable String geometry) {
            this.geometry = geometry;
            return this;
        }

        public @NotNull Builder mapColour(@Nullable String mapColour) {
            this.mapColour = mapColour;
            return this;
        }

        public @NotNull Builder rotation(@NotNull Vec rotation) {
            this.rotation = rotation;
            return this;
        }

        public @NotNull Builder scale(@NotNull Vec scale) {
            this.scale = scale;
            return this;
        }

        public @NotNull Builder translation(@NotNull Vec translation) {
            this.translation = translation;
            return this;
        }

        public @NotNull Builder texture(@NotNull String face, @NotNull CustomBlockMaterial material) {
            this.textures.put(face, material);
            return this;
        }

        public @NotNull CustomBlockProperties build() {
            return new CustomBlockProperties(this);
        }
    }
}
