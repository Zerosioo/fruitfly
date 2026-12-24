package net.fruitflymc.server.world;

import org.cloudburstmc.nbt.NBTInputStream;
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
 * Lazy-loaded registry of vanilla Bedrock voxel collision shapes and name mappings
 * loaded from {@code voxel_shapes.nbt}.
 */
public final class VoxelShapeRegistry {

    public record VoxelCells(int xSize, int ySize, int zSize, byte @NotNull [] storage) {
        public boolean isOccupied(int x, int y, int z) {
            if (x < 0 || y < 0 || z < 0 || x >= xSize || y >= ySize || z >= zSize) {
                return false;
            }
            int idx = (x * ySize + y) * zSize + z;
            return idx < storage.length && storage[idx] != 0;
        }
    }

    public record VoxelShape(
            @NotNull VoxelCells cells,
            float @NotNull [] xCoordinates,
            float @NotNull [] yCoordinates,
            float @NotNull [] zCoordinates
    ) {
    }

    private static volatile @Nullable VoxelShapeRegistry INSTANCE;

    private final List<VoxelShape> shapes;
    private final Map<String, Integer> nameToId;
    private final int customShapeCount;

    private VoxelShapeRegistry(
            @NotNull List<VoxelShape> shapes,
            @NotNull Map<String, Integer> nameToId,
            int customShapeCount
    ) {
        this.shapes = Collections.unmodifiableList(shapes);
        this.nameToId = Collections.unmodifiableMap(nameToId);
        this.customShapeCount = customShapeCount;
    }

    public static @NotNull VoxelShapeRegistry get() {
        VoxelShapeRegistry inst = INSTANCE;
        if (inst == null) {
            synchronized (VoxelShapeRegistry.class) {
                inst = INSTANCE;
                if (inst == null) {
                    inst = load();
                    INSTANCE = inst;
                }
            }
        }
        return inst;
    }

    private static @NotNull VoxelShapeRegistry load() {
        List<VoxelShape> shapes = new ArrayList<>();
        Map<String, Integer> nameMap = new LinkedHashMap<>();
        int customCount = 0;

        try (InputStream raw = VoxelShapeRegistry.class.getClassLoader().getResourceAsStream("fruitfly/voxel_shapes.nbt")) {
            if (raw != null) {
                try (NBTInputStream in = NbtUtils.createNetworkReader(new BufferedInputStream(raw, 32768))) {
                    Object tag = in.readTag();
                    if (tag instanceof NbtMap root) {
                        customCount = root.getShort("custom_shape_count", (short) 0) & 0xFFFF;
                        List<NbtMap> rawShapes = root.getList("shapes", NbtType.COMPOUND);
                        if (rawShapes != null) {
                            for (NbtMap s : rawShapes) {
                                NbtMap cellsMap = s.getCompound("cells");
                                int xs = cellsMap.getByte("x_size", (byte) 0) & 0xFF;
                                int ys = cellsMap.getByte("y_size", (byte) 0) & 0xFF;
                                int zs = cellsMap.getByte("z_size", (byte) 0) & 0xFF;
                                byte[] storage = cellsMap.getByteArray("storage");
                                if (storage == null) storage = new byte[0];
                                float[] xc = toFloatArray(s.getList("x_coordinates", NbtType.FLOAT));
                                float[] yc = toFloatArray(s.getList("y_coordinates", NbtType.FLOAT));
                                float[] zc = toFloatArray(s.getList("z_coordinates", NbtType.FLOAT));
                                shapes.add(new VoxelShape(new VoxelCells(xs, ys, zs, storage), xc, yc, zc));
                            }
                        }
                        List<NbtMap> rawNames = root.getList("name_map", NbtType.COMPOUND);
                        if (rawNames != null) {
                            for (NbtMap n : rawNames) {
                                String name = n.getString("name", "");
                                int id = n.getShort("id", (short) -1) & 0xFFFF;
                                if (!name.isEmpty()) {
                                    nameMap.put(name, id);
                                }
                            }
                        }
                    }
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load voxel_shapes.nbt", e);
        }

        return new VoxelShapeRegistry(shapes, nameMap, customCount);
    }

    private static float[] toFloatArray(@Nullable List<Float> list) {
        if (list == null || list.isEmpty()) return new float[0];
        float[] arr = new float[list.size()];
        for (int i = 0; i < list.size(); i++) {
            arr[i] = list.get(i);
        }
        return arr;
    }

    public @NotNull List<VoxelShape> shapes() {
        return shapes;
    }

    public @NotNull Map<String, Integer> nameMap() {
        return nameToId;
    }

    public int customShapeCount() {
        return customShapeCount;
    }

    public @Nullable VoxelShape shapeByName(@NotNull String name) {
        Integer id = nameToId.get(name);
        if (id == null || id < 0 || id >= shapes.size()) return null;
        return shapes.get(id);
    }
}
