package net.fruitflymc.server;

import io.netty.buffer.ByteBuf;
import net.fruitflymc.server.coordinate.Pos;
import net.fruitflymc.server.coordinate.Vec;
import net.fruitflymc.server.instance.Chunk;
import net.fruitflymc.server.instance.DimensionType;
import net.fruitflymc.server.instance.DynamicChunk;
import net.fruitflymc.server.instance.InstanceContainer;
import net.fruitflymc.server.instance.SharedInstance;
import net.fruitflymc.server.instance.block.Block;
import net.fruitflymc.server.network.BedrockBlockPalette;
import net.fruitflymc.server.world.biome.Biome;
import org.cloudburstmc.protocol.bedrock.packet.LevelChunkPacket;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InstanceAndChunkTest {

    @Test
    void generatorAndSharedInstanceShareBlocks() {
        MinecraftServer.init();
        InstanceContainer container = MinecraftServer.getInstanceManager().createInstanceContainer(DimensionType.OVERWORLD);
        container.setGenerator(unit -> {
            unit.modifier().fillHeight(0, 1, Block.BEDROCK);
            unit.modifier().fillHeight(1, 5, Block.STONE);
            unit.modifier().fillHeight(5, 6, Block.GRASS_BLOCK);
            unit.modifier().fillBiome(Biome.FOREST);
        });

        Chunk chunk = container.loadChunk(0, 0).join();
        assertNotNull(chunk);
        assertEquals(Block.BEDROCK, container.getBlock(0, 0, 0));
        assertEquals(Block.STONE, container.getBlock(3, 3, 7));
        assertEquals(Block.GRASS_BLOCK, container.getBlock(15, 5, 15));
        assertEquals(Block.AIR, container.getBlock(0, 6, 0));
        assertEquals(Biome.FOREST, chunk.getBiome(4, 5, 4));

        SharedInstance shared = MinecraftServer.getInstanceManager().createSharedInstance(container);
        assertEquals(Block.GRASS_BLOCK, shared.getBlock(1, 5, 1));
        shared.setBlock(new Vec(1, 6, 1), Block.DIAMOND_BLOCK);
        assertEquals(Block.DIAMOND_BLOCK, container.getBlock(1, 6, 1));
    }

    @Test
    void bedrockChunkSerializationAndHashedPaletteWork() {
        MinecraftServer.init();
        InstanceContainer container = MinecraftServer.getInstanceManager().createInstanceContainer();
        container.setGenerator(unit -> unit.modifier().fillHeight(-64, -60, Block.STONE));

        DynamicChunk chunk = (DynamicChunk) container.loadChunk(0, 0).join();
        LevelChunkPacket packet = chunk.createBedrockPacket();
        ByteBuf data = packet.getData();
        try {
            assertTrue(data.readableBytes() > 0);
            assertTrue(packet.getSubChunksLength() >= 1);
            assertNotEquals(0, BedrockBlockPalette.runtimeId(Block.STONE));
            assertNotEquals(
                    BedrockBlockPalette.runtimeId(Block.STONE),
                    BedrockBlockPalette.runtimeId(Block.AIR)
            );
        } finally {
            packet.release();
        }
    }

    @Test
    void coordinateMathMatchesBedrockConventions() {
        Pos pos = new Pos(17.5, 64.0, -1.2, 90f, 0f);
        assertEquals(1, pos.chunkX());
        assertEquals(-1, pos.chunkZ());
        assertEquals(17, pos.blockX());
        assertEquals(-2, pos.blockZ());
        assertTrue(pos.sameBlock(new Vec(17.9, 64.9, -1.9)));
        assertFalse(pos.sameChunk(new Vec(0, 64, 0)));
    }
}
