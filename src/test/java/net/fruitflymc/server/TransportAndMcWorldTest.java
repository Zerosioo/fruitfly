package net.fruitflymc.server;

import net.fruitflymc.server.coordinate.Pos;
import net.fruitflymc.server.instance.Chunk;
import net.fruitflymc.server.instance.DimensionType;
import net.fruitflymc.server.instance.InstanceContainer;
import net.fruitflymc.server.instance.block.Block;
import net.fruitflymc.server.instance.block.Blocks;
import net.fruitflymc.server.instance.block.CopperType;
import net.fruitflymc.server.instance.block.OxidationType;
import net.fruitflymc.server.network.BedrockServerNetwork;
import net.fruitflymc.server.network.NetherNetConfig;
import net.fruitflymc.server.network.NetworkTransport;
import net.fruitflymc.server.world.Difficulty;
import net.fruitflymc.server.world.biome.Biome;
import net.fruitflymc.server.world.mcdb.MCDBChunkLoader;
import net.fruitflymc.server.world.mcdb.McWorldArchive;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumSet;
import java.util.Enumeration;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

import static org.junit.jupiter.api.Assertions.*;

class TransportAndMcWorldTest {

    @Test
    void transportSelectionAndNetherNetConfigWorkCleanly() {
        MinecraftServer.init();
        MinecraftServer.setTransport(NetworkTransport.RAKNET);
        assertEquals(Set.of(NetworkTransport.RAKNET), MinecraftServer.getTransports());

        MinecraftServer.setTransport(NetworkTransport.NETHERNET);
        assertEquals(Set.of(NetworkTransport.NETHERNET), MinecraftServer.getTransports());

        MinecraftServer.setTransport(NetworkTransport.RAKNET, NetworkTransport.NETHERNET);
        assertEquals(EnumSet.of(NetworkTransport.RAKNET, NetworkTransport.NETHERNET), MinecraftServer.getTransports());

        assertThrows(IllegalArgumentException.class, () -> MinecraftServer.setTransport());
        assertThrows(IllegalArgumentException.class, () -> MinecraftServer.setTransports(Set.of()));

        NetherNetConfig cfg = NetherNetConfig.builder().domain("play.fruitfly.local").icePort(7551).iceOnLocalPort(false).requiresTls(true).serveHttp(true).build();
        MinecraftServer.setNetherNetConfig(cfg);
        assertEquals("play.fruitfly.local", MinecraftServer.getNetherNetConfig().domain());
        assertEquals(7551, MinecraftServer.getNetherNetConfig().icePort());
        assertTrue(MinecraftServer.getNetherNetConfig().requiresTls());

        // Restore default RakNet transport for subsequent tests
        MinecraftServer.setTransport(NetworkTransport.RAKNET);
    }

    @Test
    void bedrockServerNetworkBindsRakNetOnEphemeralPort() {
        MinecraftServer.init();
        BedrockServerNetwork net = new BedrockServerNetwork();
        try {
            net.bind(new InetSocketAddress("127.0.0.1", 0), Set.of(NetworkTransport.RAKNET), NetherNetConfig.defaults());
            assertTrue(net.isOpen());
            assertEquals(Set.of(NetworkTransport.RAKNET), net.getActiveTransports());
            assertNotNull(net.getRakNetLocalAddress());
            assertNull(net.getNetherNetLocalAddress());
        } finally {
            net.shutdown();
        }
        assertFalse(net.isOpen());
    }

    @Test
    void bedrockServerNetworkCanBindNetherNetOrBoth() {
        MinecraftServer.init();
        BedrockServerNetwork net = new BedrockServerNetwork();
        try {
            NetherNetConfig cfg = NetherNetConfig.builder().signalingAddress("127.0.0.1", 0).iceOnLocalPort(true).serveHttp(false).build();
            net.bind(
                    new InetSocketAddress("127.0.0.1", 0),
                    EnumSet.of(NetworkTransport.RAKNET, NetworkTransport.NETHERNET),
                    cfg
            );
            assertTrue(net.isOpen());
            assertEquals(EnumSet.of(NetworkTransport.RAKNET, NetworkTransport.NETHERNET), net.getActiveTransports());
            assertNotNull(net.getRakNetLocalAddress());
            assertNotNull(net.getNetherNetLocalAddress());
            assertNotNull(net.getNetherNetNetworkId());
        } finally {
            net.shutdown();
        }
        assertFalse(net.isOpen());
    }

    @Test
    void mcWorldArchiveRoundTripAndNestedRootExtraction(@TempDir Path tempDir) throws Exception {
        MinecraftServer.init();
        Path sourceDir = tempDir.resolve("source_world");
        Path exportedMcWorld = tempDir.resolve("test_world.mcworld");

        try (MCDBChunkLoader loader = new MCDBChunkLoader(sourceDir)) {
            InstanceContainer instance = MinecraftServer.getInstanceManager().createInstanceContainer(DimensionType.OVERWORLD, loader);
            instance.setDifficulty(Difficulty.HARD);
            instance.getSettings().setName("Archive World");
            instance.getSettings().setSpawn(new Pos(5, 72, -8));

            Chunk chunk = instance.loadChunk(0, 0).join();
            chunk.setBlock(3, 64, 4, Blocks.copper(CopperType.CHISELED, OxidationType.OXIDIZED, true));
            chunk.setBlock(3, 65, 4, Block.DIAMOND_BLOCK);
            chunk.setBiome(3, 64, 4, Biome.DEEP_DARK);

            loader.saveInstance(instance).join();
            loader.exportMcWorld(exportedMcWorld);
        }

        assertTrue(Files.isRegularFile(exportedMcWorld));

        // Open exported.mcworld directly via InstanceManager.loadMcWorld (uses temp dir)
        InstanceContainer loaded = MinecraftServer.getInstanceManager().loadMcWorld(DimensionType.OVERWORLD, exportedMcWorld);
        try {
            assertEquals("Archive World", loaded.getSettings().getName());
            assertEquals(Difficulty.HARD, loaded.getDifficulty());
            Chunk reloadedChunk = loaded.loadChunk(0, 0).join();
            assertEquals("minecraft:waxed_oxidized_chiseled_copper", reloadedChunk.getBlock(3, 64, 4).name());
            assertEquals(Block.DIAMOND_BLOCK, reloadedChunk.getBlock(3, 65, 4));
            assertEquals(Biome.DEEP_DARK, reloadedChunk.getBiome(3, 64, 4));
        } finally {
            if (loaded.getChunkLoader() instanceof AutoCloseable closeable) {
                closeable.close();
            }
        }

        // Also test a.mcworld archive where everything sits under a single top-level folder prefix
        Path wrappedMcWorld = tempDir.resolve("wrapped.mcworld");
        wrapWithPrefix(exportedMcWorld, wrappedMcWorld, "MyTemplateFolder/");
        Path explicitExtract = tempDir.resolve("extracted_wrapped");
        try (MCDBChunkLoader wrappedLoader = MCDBChunkLoader.openMcWorld(wrappedMcWorld, explicitExtract)) {
            InstanceContainer wrapped = MinecraftServer.getInstanceManager().createInstanceContainer(DimensionType.OVERWORLD, wrappedLoader);
            assertEquals("Archive World", wrapped.getSettings().getName());
            assertEquals(Block.DIAMOND_BLOCK, wrapped.loadChunk(0, 0).join().getBlock(3, 65, 4));
        }
    }

    private static void wrapWithPrefix(Path srcZip, Path dstZip, String prefix) throws IOException {
        try (ZipFile in = new ZipFile(srcZip.toFile());
             ZipOutputStream out = new ZipOutputStream(Files.newOutputStream(dstZip))) {
            Enumeration<? extends ZipEntry> entries = in.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                if (entry.isDirectory()) continue;
                out.putNextEntry(new ZipEntry(prefix + entry.getName()));
                in.getInputStream(entry).transferTo(out);
                out.closeEntry();
            }
        }
    }
}
