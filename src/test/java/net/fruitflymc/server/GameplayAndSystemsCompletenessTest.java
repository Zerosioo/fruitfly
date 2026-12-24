package net.fruitflymc.server;

import net.fruitflymc.server.coordinate.Pos;
import net.fruitflymc.server.entity.GameMode;
import net.fruitflymc.server.entity.Player;
import net.fruitflymc.server.entity.PlayerSkin;
import net.fruitflymc.server.instance.DimensionType;
import net.fruitflymc.server.instance.InstanceContainer;
import net.fruitflymc.server.instance.block.Block;
import net.fruitflymc.server.instance.generator.FlatGenerator;
import net.fruitflymc.server.item.ItemStack;
import net.fruitflymc.server.item.Material;
import net.fruitflymc.server.network.BedrockCodecRegistry;
import net.fruitflymc.server.network.PlayerConnection;
import net.fruitflymc.server.text.Component;
import net.fruitflymc.server.world.VoxelShapeRegistry;
import net.fruitflymc.server.world.biome.Biome;
import net.fruitflymc.server.world.redstone.RedstoneEngine;
import org.cloudburstmc.protocol.bedrock.codec.v2259.Bedrock_v2259;
import org.cloudburstmc.protocol.bedrock.packet.BedrockPacket;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class GameplayAndSystemsCompletenessTest {

    @Test
    void latestCodecIsV2259() {
        assertEquals(Bedrock_v2259.CODEC.getProtocolVersion(), BedrockCodecRegistry.LATEST_CODEC.getProtocolVersion());
        assertNotNull(BedrockCodecRegistry.getCodec(Bedrock_v2259.CODEC.getProtocolVersion()));
    }

    @Test
    void voxelShapeRegistryLoadsVanillaShapes() {
        VoxelShapeRegistry registry = VoxelShapeRegistry.get();
        assertFalse(registry.shapes().isEmpty(), "Expected vanilla voxel shapes from voxel_shapes.nbt");
        assertFalse(registry.nameMap().isEmpty(), "Expected voxel shape name mappings");
    }

    @Test
    void redstoneEngineSupportsRepeatersComparatorsAndDoors() {
        MinecraftServer.init();
        try {
            InstanceContainer inst = MinecraftServer.getInstanceManager().createInstanceContainer(DimensionType.OVERWORLD);
            inst.setGenerator(new FlatGenerator(Biome.PLAINS, Block.STONE));
            inst.loadChunk(0, 0).join();

            RedstoneEngine engine = inst.getRedstoneEngine();
            // Lever -> Repeater (delay=0 => 2 ticks) -> Redstone Lamp
            Block leverOn = Block.fromNamespaceIdOrRegister("minecraft:lever").withProperty("open_bit", "true");
            Block repeater = Block.fromNamespaceIdOrRegister("minecraft:unpowered_repeater").withProperty("minecraft:cardinal_direction", "east").withProperty("repeater_delay", "0");
            inst.setBlock(0, 10, 0, leverOn);
            inst.setBlock(1, 10, 0, repeater);
            inst.setBlock(2, 10, 0, Block.REDSTONE_LAMP);

            for (long t = 1; t <= 10; t++) {
                engine.tick(t);
            }
            assertEquals("minecraft:powered_repeater", inst.getBlock(1, 10, 0).name());
            assertEquals("minecraft:lit_redstone_lamp", inst.getBlock(2, 10, 0).name());

            // Comparator subtract mode: back=15, side=10 => out=5
            inst.setBlock(5, 10, 0, Block.REDSTONE_BLOCK);
            Block comparator = Block.fromNamespaceIdOrRegister("minecraft:unpowered_comparator").withProperty("minecraft:cardinal_direction", "east").withProperty("output_subtract_bit", "true");
            inst.setBlock(6, 10, 0, comparator);
            for (long t = 11; t <= 15; t++) {
                engine.tick(t);
            }
            assertEquals("minecraft:powered_comparator", inst.getBlock(6, 10, 0).name());

            // Redstone-controlled door
            Block door = Block.fromNamespaceIdOrRegister("minecraft:oak_door").withProperty("open_bit", "false");
            inst.setBlock(5, 10, 5, Block.REDSTONE_BLOCK);
            inst.setBlock(6, 10, 5, door);
            for (long t = 16; t <= 20; t++) {
                engine.tick(t);
            }
            assertEquals("true", inst.getBlock(6, 10, 5).getProperty("open_bit"));
        } finally {
            MinecraftServer.stopCleanly();
        }
    }

    @Test
    void playerHungerSaturationAndFoodConsumptionWork() {
        MinecraftServer.init();
        try {
            InstanceContainer inst = MinecraftServer.getInstanceManager().createInstanceContainer(DimensionType.OVERWORLD);
            inst.setGenerator(new FlatGenerator(Biome.PLAINS, Block.STONE));

            PlayerConnection dummyConn = new PlayerConnection() {
                @Override
                public void sendPacket(@NotNull BedrockPacket packet) {
                }

                @Override
                public void sendPacketImmediately(@NotNull BedrockPacket packet) {
                }

                @Override
                public void disconnect(@NotNull Component reason) {
                }

                @Override
                public boolean isOnline() {
                    return true;
                }

                @Override
                public @NotNull SocketAddress getRemoteAddress() {
                    return new InetSocketAddress("127.0.0.1", 19132);
                }
            };
            Player player = new Player(dummyConn, UUID.randomUUID(), "Tester", "", PlayerSkin.EMPTY);
            player.setInstance(inst, new Pos(0, 10, 0)).join();
            player.setGameMode(GameMode.SURVIVAL);

            player.setFood(10);
            player.setFoodSaturation(0f);
            assertTrue(player.consumeFood(ItemStack.of(Material.COOKED_BEEF)));
            assertEquals(18, player.getFood());
            assertTrue(player.getFoodSaturation() > 0f);

            player.exhaust(20.0f);
            assertTrue(player.getFoodSaturation() < 12.8f);
        } finally {
            MinecraftServer.stopCleanly();
        }
    }
}
