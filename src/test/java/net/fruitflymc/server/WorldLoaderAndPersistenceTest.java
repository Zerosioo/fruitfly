package net.fruitflymc.server;

import net.fruitflymc.server.coordinate.Pos;
import net.fruitflymc.server.coordinate.Vec;
import net.fruitflymc.server.entity.GameMode;
import net.fruitflymc.server.entity.Player;
import net.fruitflymc.server.entity.PlayerSkin;
import net.fruitflymc.server.entity.effect.EffectType;
import net.fruitflymc.server.entity.effect.PotionEffect;
import net.fruitflymc.server.instance.Chunk;
import net.fruitflymc.server.instance.DimensionType;
import net.fruitflymc.server.instance.InstanceContainer;
import net.fruitflymc.server.instance.block.Block;
import net.fruitflymc.server.item.ItemStack;
import net.fruitflymc.server.item.Material;
import net.fruitflymc.server.item.enchantment.EnchantmentType;
import net.fruitflymc.server.item.potion.PotionType;
import net.fruitflymc.server.player.playerdb.JsonPlayerProvider;
import net.fruitflymc.server.player.playerdb.MCDBPlayerProvider;
import net.fruitflymc.server.player.playerdb.PlayerData;
import net.fruitflymc.server.text.Component;
import net.fruitflymc.server.world.Difficulty;
import net.fruitflymc.server.world.WorldSettings;
import net.fruitflymc.server.world.biome.Biome;
import net.fruitflymc.server.world.mcdb.LevelDat;
import net.fruitflymc.server.world.mcdb.LevelData;
import net.fruitflymc.server.world.mcdb.MCDBChunkLoader;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class WorldLoaderAndPersistenceTest {

    @Test
    void levelDatBinaryRoundTripPreservesSettings(@TempDir Path tempDir) throws Exception {
        LevelData original = new LevelData();
        WorldSettings settings = new WorldSettings();
        settings.setName("My Bedrock World");
        settings.setSpawn(new Pos(12, 70, -34));
        settings.setTime(14000);
        settings.setDifficulty(Difficulty.HARD);
        settings.setDefaultGameMode(GameMode.ADVENTURE);
        settings.setRaining(true);
        settings.setRainTime(6000);
        settings.setGameRule("keepInventory", true);
        settings.setGameRule("randomTickSpeed", 3);
        original.applySettings(settings);

        Path levelDatFile = tempDir.resolve("level.dat");
        LevelDat writer = new LevelDat();
        writer.marshal(original);
        writer.writeFile(levelDatFile);
        assertTrue(Files.exists(levelDatFile));

        LevelDat reader = LevelDat.readFile(levelDatFile);
        assertEquals(LevelData.CURRENT_STORAGE_VERSION, reader.getStorageVersion());
        WorldSettings loaded = reader.unmarshal().toSettings();

        assertEquals("My Bedrock World", loaded.getName());
        assertEquals(new Pos(12, 70, -34), loaded.getSpawn());
        assertEquals(14000, loaded.getTime());
        assertEquals(Difficulty.HARD, loaded.getDifficulty());
        assertEquals(GameMode.ADVENTURE, loaded.getDefaultGameMode());
        assertTrue(loaded.isRaining());
        assertTrue(loaded.getBooleanGameRule("keepInventory", false));
        assertEquals(3, loaded.getIntGameRule("randomTickSpeed", 1));
    }

    @Test
    void mcdbChunkLoaderRoundTripsChunksBiomesPropertiesAndPlayerSpawn(@TempDir Path worldDir) throws Exception {
        MinecraftServer.init();
        UUID playerUuid = UUID.randomUUID();

        try (MCDBChunkLoader loader = new MCDBChunkLoader(worldDir)) {
            InstanceContainer instance = MinecraftServer.getInstanceManager().createInstanceContainer(DimensionType.OVERWORLD, loader);
            instance.setDifficulty(Difficulty.EASY);
            instance.getSettings().setName("MCDB Test");

            Chunk chunk = instance.loadChunk(1, -2).join();
            chunk.setBlock(17, -64, -30, Block.BEDROCK);
            chunk.setBlock(18, 0, -29, Block.STONE);
            chunk.setBlock(19, 64, -28, Block.NETHER_PORTAL.withProperty("portal_axis", "x"));
            chunk.setBlock(20, 120, -27, Block.DIAMOND_BLOCK);
            chunk.setBiome(18, 64, -28, Biome.CHERRY_GROVE);

            loader.saveInstance(instance).join();
            loader.savePlayerSpawnPosition(playerUuid, new Vec(10, 80, -5));
        }

        assertTrue(Files.exists(worldDir.resolve("level.dat")));
        assertTrue(Files.exists(worldDir.resolve("levelname.txt")));

        try (MCDBChunkLoader reopened = new MCDBChunkLoader(worldDir)) {
            InstanceContainer reloaded = MinecraftServer.getInstanceManager().createInstanceContainer(DimensionType.OVERWORLD, reopened);
            assertEquals(Difficulty.EASY, reloaded.getDifficulty());
            assertEquals("MCDB Test", reloaded.getSettings().getName());

            Set<Long> cols = reopened.getColumnPositions(DimensionType.OVERWORLD);
            assertTrue(cols.contains(Chunk.index(1, -2)));

            Chunk chunk = reloaded.loadChunk(1, -2).join();
            assertEquals(Block.BEDROCK, chunk.getBlock(17, -64, -30));
            assertEquals(Block.STONE, chunk.getBlock(18, 0, -29));
            Block portal = chunk.getBlock(19, 64, -28);
            assertEquals("minecraft:portal", portal.name());
            assertEquals("x", portal.getProperty("portal_axis"));
            assertEquals(Block.DIAMOND_BLOCK, chunk.getBlock(20, 120, -27));
            assertEquals(Biome.CHERRY_GROVE, chunk.getBiome(18, 64, -28));

            Pos spawn = reopened.loadPlayerSpawnPosition(playerUuid);
            assertEquals(new Pos(10, 80, -5), spawn);
        }
    }

    @Test
    void jsonAndMcdbPlayerProvidersRoundTripFullPlayerState(@TempDir Path tempDir) throws Exception {
        UUID id = UUID.randomUUID();
        Player original = new Player(new EventSystemTest.StubConnection(), id, "Steve", "123456789", PlayerSkin.EMPTY);
        original.setGameMode(GameMode.SURVIVAL);
        original.setMaxHealth(24.0f);
        original.setHealth(18.5f);
        original.setFood(15);
        original.setFoodSaturation(4.25f);
        original.setTotalExperience(250);
        original.setAirSupply(200);
        original.setFireTicks(40);
        original.setHeldSlot((byte) 3);
        original.refreshPosition(new Pos(42.5, 70.0, -19.25, 90f, 15f));

        ItemStack sword = ItemStack.builder(Material.DIAMOND_SWORD).customName(Component.text("Blade")).enchantment(EnchantmentType.SHARPNESS, 5).damage(12).build();
        ItemStack potion = ItemStack.builder(Material.POTION).potionType(PotionType.STRONG_HEALING).build();
        original.getInventory().setItemStack(0, sword);
        original.getInventory().setHelmet(ItemStack.of(Material.DIAMOND_HELMET));
        original.getInventory().setItemInOffHand(potion);
        original.getEnderChest().setItemStack(4, ItemStack.of(Material.ENDER_PEARL, 16));
        original.addEffect(PotionEffect.of(EffectType.SPEED, 2, Duration.ofSeconds(30)));

        // JSON provider round-trip
        JsonPlayerProvider jsonProvider = new JsonPlayerProvider(tempDir.resolve("players_json"));
        jsonProvider.save(original);
        PlayerData loadedJson = jsonProvider.load(id);
        assertNotNull(loadedJson);

        Player restoredFromJson = new Player(new EventSystemTest.StubConnection(), id, "Steve");
        loadedJson.applyTo(restoredFromJson);
        assertEquals(18.5f, restoredFromJson.getHealth(), 0.01f);
        assertEquals(15, restoredFromJson.getFood());
        assertEquals((byte) 3, restoredFromJson.getHeldSlot());
        assertEquals(sword, restoredFromJson.getInventory().getItemStack(0));
        assertEquals(Material.DIAMOND_HELMET, restoredFromJson.getInventory().getHelmet().material());
        assertEquals(PotionType.STRONG_HEALING, restoredFromJson.getInventory().getItemInOffHand().potionType());
        assertEquals(16, restoredFromJson.getEnderChest().getItemStack(4).amount());
        assertTrue(restoredFromJson.hasEffect(EffectType.SPEED));
        assertEquals(2, restoredFromJson.getEffect(EffectType.SPEED).level());

        // LevelDB provider round-trip
        try (MCDBPlayerProvider mcdbProvider = new MCDBPlayerProvider(tempDir.resolve("players_ldb"))) {
            mcdbProvider.save(original);
            PlayerData loadedLdb = mcdbProvider.load(id);
            assertNotNull(loadedLdb);
            assertEquals("Steve", loadedLdb.username());
            assertEquals(250, loadedLdb.experience());
            assertEquals(sword, loadedLdb.inventoryItems().get(0));
        }
    }
}
