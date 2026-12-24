package net.fruitflymc.server.world.mcdb;

import net.fruitflymc.server.coordinate.Pos;
import net.fruitflymc.server.entity.GameMode;
import net.fruitflymc.server.network.BedrockCodecRegistry;
import net.fruitflymc.server.world.Difficulty;
import net.fruitflymc.server.world.WorldSettings;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtMapBuilder;
import org.cloudburstmc.nbt.NbtType;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Strongly typed model of Bedrock {@code level.dat} NBT properties,
 *.
 */
public final class LevelData {

    public static final int CURRENT_STORAGE_VERSION = 10;
    private static final List<Integer> MINIMUM_COMPATIBLE_CLIENT_VERSION = List.of(1, 21, 60, 10, 0);

    private NbtMap raw = NbtMap.EMPTY;

    private String levelName = "World";
    private int spawnX = 0;
    private int spawnY = Short.MAX_VALUE;
    private int spawnZ = 0;
    private long time = 0;
    private long currentTick = 0;
    private long lastPlayed = System.currentTimeMillis() / 1000L;
    private long randomSeed = System.nanoTime();
    private int gameType = 0;
    private int difficulty = 2;
    private int generator = 2;
    private int serverChunkTickRange = 6;
    private int storageVersion = CURRENT_STORAGE_VERSION;
    private int worldVersion = 1;
    private int worldStartCount = 0;

    private boolean doDaylightCycle = true;
    private boolean doWeatherCycle = true;
    private int rainTime = 0;
    private float rainLevel = 0.0f;
    private int lightningTime = 0;
    private float lightningLevel = 0.0f;

    private boolean commandsEnabled = true;
    private boolean pvp = true;
    private boolean keepInventory = false;
    private boolean tntExplodes = true;
    private boolean showCoordinates = true;
    private boolean doFireTick = true;
    private boolean doMobSpawning = true;
    private boolean doMobLoot = true;
    private boolean doTileDrops = true;
    private boolean naturalRegeneration = true;
    private boolean fallDamage = true;
    private boolean fireDamage = true;
    private boolean drowningDamage = true;
    private boolean freezeDamage = true;
    private boolean mobGriefing = true;
    private boolean showDeathMessages = true;
    private int randomTickSpeed = 1;
    private int playersSleepingPercentage = 100;

    public LevelData() {
        fillDefault();
    }

    public void fillDefault() {
        this.levelName = "World";
        this.spawnX = 0;
        this.spawnY = Short.MAX_VALUE;
        this.spawnZ = 0;
        this.time = 0;
        this.currentTick = 0;
        this.lastPlayed = System.currentTimeMillis() / 1000L;
        this.randomSeed = System.currentTimeMillis();
        this.gameType = 0;
        this.difficulty = 2;
        this.generator = 2;
        this.serverChunkTickRange = 6;
        this.storageVersion = CURRENT_STORAGE_VERSION;
        this.worldVersion = 1;
        this.doDaylightCycle = true;
        this.doWeatherCycle = true;
        this.rainLevel = 0.0f;
        this.lightningLevel = 0.0f;
        this.commandsEnabled = true;
        this.pvp = true;
        this.tntExplodes = true;
        this.doFireTick = true;
        this.doMobSpawning = true;
        this.doMobLoot = true;
        this.doTileDrops = true;
        this.naturalRegeneration = true;
        this.fallDamage = true;
        this.fireDamage = true;
        this.drowningDamage = true;
        this.freezeDamage = true;
        this.mobGriefing = true;
        this.showDeathMessages = true;
        this.randomTickSpeed = 1;
        this.playersSleepingPercentage = 100;
    }

    public @NotNull WorldSettings toSettings() {
        worldStartCount++;
        WorldSettings settings = new WorldSettings();
        settings.setName(levelName);
        settings.setSpawn(new Pos(spawnX, spawnY, spawnZ));
        settings.setTime(time);
        settings.setTimeCycle(doDaylightCycle);
        settings.setRainTime(rainTime);
        settings.setRaining(rainLevel > 0f);
        settings.setThunderTime(lightningTime);
        settings.setThundering(lightningLevel > 0f);
        settings.setWeatherCycle(doWeatherCycle);
        settings.setCurrentTick(currentTick);
        settings.setDefaultGameMode(GameMode.fromId(gameType));
        settings.setDifficulty(Difficulty.fromId(difficulty));
        settings.setTickRange(serverChunkTickRange);

        settings.setGameRule("keepInventory", keepInventory);
        settings.setGameRule("pvp", pvp);
        settings.setGameRule("tntExplodes", tntExplodes);
        settings.setGameRule("showCoordinates", showCoordinates);
        settings.setGameRule("doFireTick", doFireTick);
        settings.setGameRule("doMobSpawning", doMobSpawning);
        settings.setGameRule("doMobLoot", doMobLoot);
        settings.setGameRule("doTileDrops", doTileDrops);
        settings.setGameRule("naturalRegeneration", naturalRegeneration);
        settings.setGameRule("fallDamage", fallDamage);
        settings.setGameRule("fireDamage", fireDamage);
        settings.setGameRule("drowningDamage", drowningDamage);
        settings.setGameRule("freezeDamage", freezeDamage);
        settings.setGameRule("mobGriefing", mobGriefing);
        settings.setGameRule("showDeathMessages", showDeathMessages);
        settings.setGameRule("randomTickSpeed", randomTickSpeed);
        settings.setGameRule("playersSleepingPercentage", playersSleepingPercentage);
        return settings;
    }

    public void applySettings(@NotNull WorldSettings s) {
        this.levelName = s.getName();
        this.spawnX = s.getSpawn().blockX();
        this.spawnY = s.getSpawn().blockY();
        this.spawnZ = s.getSpawn().blockZ();
        this.time = s.getTime();
        this.doDaylightCycle = s.isTimeCycle();
        this.doWeatherCycle = s.isWeatherCycle();
        this.rainTime = (int) s.getRainTime();
        this.rainLevel = s.isRaining() ? 1.0f : 0.0f;
        this.lightningTime = (int) s.getThunderTime();
        this.lightningLevel = s.isThundering() ? 1.0f : 0.0f;
        this.currentTick = s.getCurrentTick();
        this.serverChunkTickRange = s.getTickRange();
        this.gameType = s.getDefaultGameMode().id();
        this.difficulty = s.getDifficulty().id();

        this.keepInventory = s.getBooleanGameRule("keepInventory", keepInventory);
        this.pvp = s.getBooleanGameRule("pvp", pvp);
        this.tntExplodes = s.getBooleanGameRule("tntExplodes", tntExplodes);
        this.showCoordinates = s.getBooleanGameRule("showCoordinates", showCoordinates);
        this.doFireTick = s.getBooleanGameRule("doFireTick", doFireTick);
        this.doMobSpawning = s.getBooleanGameRule("doMobSpawning", doMobSpawning);
        this.doMobLoot = s.getBooleanGameRule("doMobLoot", doMobLoot);
        this.doTileDrops = s.getBooleanGameRule("doTileDrops", doTileDrops);
        this.naturalRegeneration = s.getBooleanGameRule("naturalRegeneration", naturalRegeneration);
        this.fallDamage = s.getBooleanGameRule("fallDamage", fallDamage);
        this.fireDamage = s.getBooleanGameRule("fireDamage", fireDamage);
        this.drowningDamage = s.getBooleanGameRule("drowningDamage", drowningDamage);
        this.freezeDamage = s.getBooleanGameRule("freezeDamage", freezeDamage);
        this.mobGriefing = s.getBooleanGameRule("mobGriefing", mobGriefing);
        this.showDeathMessages = s.getBooleanGameRule("showDeathMessages", showDeathMessages);
        this.randomTickSpeed = s.getIntGameRule("randomTickSpeed", randomTickSpeed);
        this.playersSleepingPercentage = s.getIntGameRule("playersSleepingPercentage", playersSleepingPercentage);
    }

    public @NotNull NbtMap toNbt() {
        NbtMapBuilder b = raw.toBuilder();
        NbtMap abilities = NbtMap.builder().putBoolean("attackmobs", true).putBoolean("attackplayers", true).putBoolean("build", true).putBoolean("doorsandswitches", true).putFloat("flySpeed", 0.05f).putBoolean("flying", false).putBoolean("instabuild", false).putBoolean("invulnerable", false).putBoolean("lightning", false).putBoolean("mayfly", false).putBoolean("mine", true).putBoolean("op", false).putBoolean("opencontainers", true).putInt("permissionsLevel", 0).putInt("playerPermissionsLevel", 1).putBoolean("teleport", false).putFloat("verticalFlySpeed", 1.0f).putFloat("walkSpeed", 0.1f).build();

        b.putCompound("abilities", raw.containsKey("abilities") ? raw.getCompound("abilities") : abilities);
        b.putString("baseGameVersion", "*");
        b.putString("InventoryVersion", BedrockCodecRegistry.LATEST_CODEC.getMinecraftVersion());
        b.putInt("NetworkVersion", BedrockCodecRegistry.LATEST_CODEC.getProtocolVersion());
        b.putList("lastOpenedWithVersion", NbtType.INT, MINIMUM_COMPATIBLE_CLIENT_VERSION);
        b.putList("MinimumCompatibleClientVersion", NbtType.INT, MINIMUM_COMPATIBLE_CLIENT_VERSION);
        b.putString("LevelName", levelName);
        b.putInt("SpawnX", spawnX);
        b.putInt("SpawnY", spawnY);
        b.putInt("SpawnZ", spawnZ);
        b.putInt("LimitedWorldOriginX", spawnX);
        b.putInt("LimitedWorldOriginY", spawnY);
        b.putInt("LimitedWorldOriginZ", spawnZ);
        b.putLong("Time", time);
        b.putLong("currentTick", currentTick);
        b.putLong("LastPlayed", System.currentTimeMillis() / 1000L);
        b.putLong("RandomSeed", randomSeed);
        b.putInt("GameType", gameType);
        b.putInt("Difficulty", difficulty);
        b.putInt("Generator", generator);
        b.putInt("serverChunkTickRange", serverChunkTickRange);
        b.putInt("StorageVersion", storageVersion);
        b.putInt("WorldVersion", worldVersion);
        b.putLong("worldStartCount", worldStartCount);
        b.putBoolean("commandsEnabled", commandsEnabled);
        b.putBoolean("MultiplayerGame", true);
        b.putBoolean("MultiplayerGameIntent", true);
        b.putBoolean("LANBroadcast", true);
        b.putBoolean("LANBroadcastIntent", true);
        b.putInt("NetherScale", 8);

        b.putBoolean("dodaylightcycle", doDaylightCycle);
        b.putBoolean("doweathercycle", doWeatherCycle);
        b.putInt("rainTime", rainTime);
        b.putFloat("rainLevel", rainLevel);
        b.putInt("lightningTime", lightningTime);
        b.putFloat("lightningLevel", lightningLevel);

        b.putBoolean("pvp", pvp);
        b.putBoolean("keepinventory", keepInventory);
        b.putBoolean("tntexplodes", tntExplodes);
        b.putBoolean("showcoordinates", showCoordinates);
        b.putBoolean("dofiretick", doFireTick);
        b.putBoolean("domobspawning", doMobSpawning);
        b.putBoolean("domobloot", doMobLoot);
        b.putBoolean("dotiledrops", doTileDrops);
        b.putBoolean("naturalregeneration", naturalRegeneration);
        b.putBoolean("falldamage", fallDamage);
        b.putBoolean("firedamage", fireDamage);
        b.putBoolean("drowningdamage", drowningDamage);
        b.putBoolean("freezedamage", freezeDamage);
        b.putBoolean("mobgriefing", mobGriefing);
        b.putBoolean("showdeathmessages", showDeathMessages);
        b.putInt("randomtickspeed", randomTickSpeed);
        b.putInt("playerssleepingpercentage", playersSleepingPercentage);
        return b.build();
    }

    public static @NotNull LevelData fromNbt(@NotNull NbtMap tag) {
        LevelData d = new LevelData();
        d.raw = tag;
        d.levelName = tag.getString("LevelName", d.levelName);
        d.spawnX = tag.getInt("SpawnX", d.spawnX);
        d.spawnY = tag.getInt("SpawnY", d.spawnY);
        d.spawnZ = tag.getInt("SpawnZ", d.spawnZ);
        d.time = tag.getLong("Time", d.time);
        d.currentTick = tag.getLong("currentTick", d.currentTick);
        d.lastPlayed = tag.getLong("LastPlayed", d.lastPlayed);
        d.randomSeed = tag.getLong("RandomSeed", d.randomSeed);
        d.gameType = tag.getInt("GameType", d.gameType);
        d.difficulty = tag.getInt("Difficulty", d.difficulty);
        d.generator = tag.getInt("Generator", d.generator);
        d.serverChunkTickRange = tag.getInt("serverChunkTickRange", d.serverChunkTickRange);
        d.storageVersion = tag.getInt("StorageVersion", d.storageVersion);
        d.worldVersion = tag.getInt("WorldVersion", d.worldVersion);
        d.worldStartCount = (int) tag.getLong("worldStartCount", d.worldStartCount);
        d.commandsEnabled = tag.getBoolean("commandsEnabled", d.commandsEnabled);

        d.doDaylightCycle = tag.getBoolean("dodaylightcycle", d.doDaylightCycle);
        d.doWeatherCycle = tag.getBoolean("doweathercycle", d.doWeatherCycle);
        d.rainTime = tag.getInt("rainTime", d.rainTime);
        d.rainLevel = tag.getFloat("rainLevel", d.rainLevel);
        d.lightningTime = tag.getInt("lightningTime", d.lightningTime);
        d.lightningLevel = tag.getFloat("lightningLevel", d.lightningLevel);

        d.pvp = tag.getBoolean("pvp", d.pvp);
        d.keepInventory = tag.getBoolean("keepinventory", d.keepInventory);
        d.tntExplodes = tag.getBoolean("tntexplodes", d.tntExplodes);
        d.showCoordinates = tag.getBoolean("showcoordinates", d.showCoordinates);
        d.doFireTick = tag.getBoolean("dofiretick", d.doFireTick);
        d.doMobSpawning = tag.getBoolean("domobspawning", d.doMobSpawning);
        d.doMobLoot = tag.getBoolean("domobloot", d.doMobLoot);
        d.doTileDrops = tag.getBoolean("dotiledrops", d.doTileDrops);
        d.naturalRegeneration = tag.getBoolean("naturalregeneration", d.naturalRegeneration);
        d.fallDamage = tag.getBoolean("falldamage", d.fallDamage);
        d.fireDamage = tag.getBoolean("firedamage", d.fireDamage);
        d.drowningDamage = tag.getBoolean("drowningdamage", d.drowningDamage);
        d.freezeDamage = tag.getBoolean("freezedamage", d.freezeDamage);
        d.mobGriefing = tag.getBoolean("mobgriefing", d.mobGriefing);
        d.showDeathMessages = tag.getBoolean("showdeathmessages", d.showDeathMessages);
        d.randomTickSpeed = tag.getInt("randomtickspeed", d.randomTickSpeed);
        d.playersSleepingPercentage = tag.getInt("playerssleepingpercentage", d.playersSleepingPercentage);
        return d;
    }

    public @NotNull String getLevelName() {
        return levelName;
    }

    public void setLevelName(@NotNull String levelName) {
        this.levelName = levelName;
    }

    public long getRandomSeed() {
        return randomSeed;
    }

    public void setRandomSeed(long randomSeed) {
        this.randomSeed = randomSeed;
    }
}
