package net.fruitflymc.server;

import net.fruitflymc.server.collision.BoundingBox;
import net.fruitflymc.server.entity.PrimedTnt;
import net.fruitflymc.server.instance.DimensionType;
import net.fruitflymc.server.instance.InstanceContainer;
import net.fruitflymc.server.instance.block.*;
import net.fruitflymc.server.instance.block.model.BlockModel;
import net.fruitflymc.server.instance.block.model.BlockModels;
import net.fruitflymc.server.item.ItemStack;
import net.fruitflymc.server.item.Material;
import net.fruitflymc.server.item.ToolTier;
import net.fruitflymc.server.item.enchantment.EnchantmentType;
import net.fruitflymc.server.network.BedrockBlockPalette;
import net.fruitflymc.server.world.redstone.RedstoneEngine;
import org.cloudburstmc.nbt.NBTOutputStream;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtUtils;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.time.Duration;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class BlockModelsRedstoneAndBreakTest {

    @Test
    void vanillaBlockRegistryAndLegacyUpgraderLoadCanonicalStates() throws Exception {
        VanillaBlockRegistry blocks = VanillaBlockRegistry.get();
        assertTrue(blocks.allStates().size() > 15_000, "Expected full vanilla state palette, got " + blocks.allStates().size());
        assertFalse(blocks.dataDrivenBlocks().isEmpty(), "Expected data_driven_blocks.nbt entries");

        Block oakPlanks = Blocks.planks(WoodType.OAK);
        assertEquals("minecraft:oak_planks", oakPlanks.name());
        assertNotEquals(0, BedrockBlockPalette.runtimeId(oakPlanks));

        Block topSlab = Blocks.woodenSlab(WoodType.SPRUCE, SlabType.TOP);
        assertEquals("top", topSlab.getProperty("minecraft:vertical_half"));

        Block candle = Blocks.candle(Colour.CYAN, 3, true);
        assertEquals("2", candle.getProperty("candles"));
        assertEquals("true", candle.getProperty("lit"));

        LegacyBlockStateUpgrader upgrader = LegacyBlockStateUpgrader.get();
        assertTrue(upgrader.size() > 500, "Expected legacy states mapping");
        Optional<LegacyBlockStateUpgrader.UpgradedState> upgraded = upgrader.upgrade("minecraft:wool", 14);
        assertTrue(upgraded.isPresent());
        assertEquals("minecraft:red_wool", upgraded.get().name());

        // Verify legacy NBT chunk conversion with "val" tag
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (NBTOutputStream out = NbtUtils.createWriterLE(baos)) {
            out.writeTag(NbtMap.builder().putString("name", "minecraft:wool").putShort("val", (short) 14).build());
        }
        // Decode through MCDBChunkEncoding subchunk path (storage count=1, bits=0 single-value palette)
        ByteArrayOutputStream sub = new ByteArrayOutputStream();
        sub.write(8); // version 8
        sub.write(1); // 1 storage layer
        sub.write(0); // bits=0 -> single value
        sub.write(baos.toByteArray());
        net.fruitflymc.server.instance.Section section = new net.fruitflymc.server.instance.Section();
        net.fruitflymc.server.world.mcdb.MCDBChunkEncoding.decodeSubChunk(sub.toByteArray(), section);
        assertEquals("minecraft:red_wool", section.getBlock(0, 0, 0).name());
    }

    @Test
    void blockModelsProvideAccurateCollisionAndSolidFaceShapes() {
        BlockModel stoneModel = Block.STONE.model();
        assertTrue(stoneModel.isFaceSolid(BlockFace.TOP));
        assertEquals(List.of(BoundingBox.FULL_BLOCK), stoneModel.boundingBoxes());

        BlockModel airModel = Block.AIR.model();
        assertFalse(airModel.isFaceSolid(BlockFace.TOP));
        assertTrue(airModel.boundingBoxes().isEmpty());

        BlockModel bottomSlab = Blocks.woodenSlab(WoodType.OAK, SlabType.BOTTOM).model();
        assertTrue(bottomSlab.isFaceSolid(BlockFace.BOTTOM));
        assertFalse(bottomSlab.isFaceSolid(BlockFace.TOP));
        assertEquals(0.5, bottomSlab.boundingBoxes().getFirst().maxY(), 1e-6);

        BlockModel topSlab = Blocks.woodenSlab(WoodType.OAK, SlabType.TOP).model();
        assertTrue(topSlab.isFaceSolid(BlockFace.TOP));
        assertFalse(topSlab.isFaceSolid(BlockFace.BOTTOM));
        assertEquals(0.5, topSlab.boundingBoxes().getFirst().minY(), 1e-6);

        BlockModel stairs = Block.fromNamespaceIdOrRegister("minecraft:oak_stairs").model();
        assertTrue(stairs.isFaceSolid(BlockFace.BOTTOM));
        assertFalse(stairs.isFaceSolid(BlockFace.TOP));
        assertEquals(2, stairs.boundingBoxes().size());

        BlockModel carpet = Blocks.carpet(Colour.WHITE).model();
        assertFalse(carpet.isFaceSolid(BlockFace.BOTTOM));
        assertEquals(0.0625, carpet.boundingBoxes().getFirst().maxY(), 1e-6);

        assertFalse(BlockModels.BREWING_STAND.isFaceSolid(BlockFace.TOP));
        assertEquals(2, BlockModels.BREWING_STAND.boundingBoxes().size());
    }

    @Test
    void breakInfoCalculatesBedrockBreakDurationAndDrops() {
        BreakInfo bedrockBreak = Block.BEDROCK.breakInfo();
        assertFalse(bedrockBreak.isBreakable());
        assertEquals(BreakInfo.UNBREAKABLE_DURATION, bedrockBreak.breakDuration(Block.BEDROCK, ItemStack.AIR, BreakContext.DEFAULT));

        BreakInfo stoneBreak = Block.STONE.breakInfo();
        ItemStack hand = ItemStack.AIR;
        ItemStack diaPickEff5 = ItemStack.builder(Material.fromNamespaceIdOrRegister("minecraft:diamond_pickaxe")).enchantment(EnchantmentType.EFFICIENCY, 5).build();

        Duration handDur = stoneBreak.breakDuration(Block.STONE, hand, BreakContext.DEFAULT);
        Duration pickDur = stoneBreak.breakDuration(Block.STONE, diaPickEff5, BreakContext.DEFAULT);
        Duration underwaterDur = stoneBreak.breakDuration(Block.STONE, diaPickEff5, new BreakContext(0, 0, 0, true, false, false, false));
        assertTrue(handDur.toMillis() > 5000);
        assertTrue(pickDur.toMillis() < 500);
        assertTrue(underwaterDur.compareTo(pickDur) > 0);
        assertTrue(stoneBreak.computeDrops(hand).isEmpty());
        assertEquals(Material.COBBLESTONE, stoneBreak.computeDrops(diaPickEff5).getFirst().material());

        ItemStack silkPick = ItemStack.builder(Material.fromNamespaceIdOrRegister("minecraft:diamond_pickaxe")).enchantment(EnchantmentType.SILK_TOUCH, 1).build();
        assertEquals(Material.fromNamespaceIdOrRegister("minecraft:stone"), stoneBreak.computeDrops(silkPick).getFirst().material());

        // Fortune ore drops
        BreakInfo coalBreak = Block.COAL_ORE.breakInfo();
        ItemStack fortunePick = ItemStack.builder(Material.fromNamespaceIdOrRegister("minecraft:diamond_pickaxe")).enchantment(EnchantmentType.FORTUNE, 3).build();
        List<ItemStack> coalDrops = coalBreak.computeDrops(fortunePick);
        assertFalse(coalDrops.isEmpty());
        assertEquals(Material.COAL, coalDrops.getFirst().material());
        assertTrue(coalDrops.getFirst().amount() >= 1 && coalDrops.getFirst().amount() <= 4);

        assertEquals(ToolTier.NETHERITE.harvestLevel(), 4);
    }

    @Test
    void redstoneEnginePropagatesWireLightsLampsInvertsAndBurnsOutTorchesAndPrimesTnt() {
        MinecraftServer.init();
        InstanceContainer instance = MinecraftServer.getInstanceManager().createInstanceContainer(DimensionType.OVERWORLD);
        instance.loadChunk(0, 0).join();

        // Build solid floor
        for (int x = -5; x <= 10; x++) {
            for (int z = -5; z <= 5; z++) {
                instance.setBlock(x, 63, z, Block.STONE);
            }
        }

        // 1) Wire signal attenuation + Redstone Lamp
        instance.setBlock(0, 64, 0, Block.REDSTONE_BLOCK);
        instance.setBlock(1, 64, 0, Blocks.redstoneWire(0));
        instance.setBlock(2, 64, 0, Blocks.redstoneWire(0));
        instance.setBlock(3, 64, 0, Block.REDSTONE_LAMP);
        instance.tick(System.currentTimeMillis());

        assertEquals("15", instance.getBlock(1, 64, 0).getProperty("redstone_signal"));
        assertEquals("14", instance.getBlock(2, 64, 0).getProperty("redstone_signal"));
        assertEquals("minecraft:lit_redstone_lamp", instance.getBlock(3, 64, 0).name());

        // Remove power source -> lamp turns off
        instance.setBlock(0, 64, 0, Block.AIR);
        instance.tick(System.currentTimeMillis());
        assertEquals("0", instance.getBlock(1, 64, 0).getProperty("redstone_signal"));
        assertEquals("minecraft:redstone_lamp", instance.getBlock(3, 64, 0).name());

        // 2) Torch inversion + 8-toggle burnout & recovery
        instance.setBlock(0, 64, 3, Block.STONE);
        instance.setBlock(0, 65, 3, Block.REDSTONE_TORCH);
        instance.tick(System.currentTimeMillis());
        assertEquals("minecraft:redstone_torch", instance.getBlock(0, 65, 3).name());

        RedstoneEngine engine = instance.getRedstoneEngine();
        for (int i = 0; i < 8; i++) {
            instance.setBlock(1, 64, 3, Block.REDSTONE_BLOCK);
            instance.tick(System.currentTimeMillis());
            assertEquals("minecraft:unlit_redstone_torch", instance.getBlock(0, 65, 3).name());

            if (i < 7) {
                instance.setBlock(1, 64, 3, Block.AIR);
                instance.tick(System.currentTimeMillis());
                assertEquals("minecraft:redstone_torch", instance.getBlock(0, 65, 3).name());
            }
        }
        assertTrue(engine.isBurnedOut(0, 65, 3), "Torch should burn out on 8th off transition within window");

        // Even if power removed during burnout window, torch stays unlit until cooldown elapses
        instance.setBlock(1, 64, 3, Block.AIR);
        instance.tick(System.currentTimeMillis());
        assertEquals("minecraft:unlit_redstone_torch", instance.getBlock(0, 65, 3).name());

        for (int t = 0; t < 65; t++) {
            instance.tick(System.currentTimeMillis());
        }
        assertFalse(engine.isBurnedOut(0, 65, 3));
        assertEquals("minecraft:redstone_torch", instance.getBlock(0, 65, 3).name());

        // 3) TNT priming
        instance.setBlock(6, 64, 0, Block.TNT);
        instance.setBlock(7, 64, 0, Block.REDSTONE_BLOCK);
        instance.tick(System.currentTimeMillis());
        assertTrue(instance.getBlock(6, 64, 0).isAir(), "TNT should turn to air when primed");
        assertTrue(instance.getEntities().stream().anyMatch(e -> e instanceof PrimedTnt));
    }
}
