package net.fruitflymc.server.world;

import net.fruitflymc.server.coordinate.Pos;
import net.fruitflymc.server.entity.GameMode;
import org.cloudburstmc.protocol.bedrock.data.GameRuleData;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Mutable world settings synchronized with {@code level.dat} and world gameplay/weather/gamerule state,
 *.
 */
public final class WorldSettings {

    private volatile String name = "World";
    private volatile Pos spawn = new Pos(0, 64, 0);
    private volatile long time = 0;
    private volatile boolean timeCycle = true;
    private volatile long rainTime = (ThreadLocalRandom.current().nextInt(8400) + 600L) * 20L;
    private volatile boolean raining = false;
    private volatile long thunderTime = (ThreadLocalRandom.current().nextInt(8400) + 600L) * 20L;
    private volatile boolean thundering = false;
    private volatile boolean weatherCycle = true;
    private volatile long requiredSleepTicks = 100;
    private volatile long currentTick = 0;
    private volatile GameMode defaultGameMode = GameMode.SURVIVAL;
    private volatile Difficulty difficulty = Difficulty.NORMAL;
    private volatile int tickRange = 6;
    private final Map<String, Object> gameRules = new ConcurrentHashMap<>();

    public WorldSettings() {
        gameRules.put("doDaylightCycle", true);
        gameRules.put("doWeatherCycle", true);
        gameRules.put("keepInventory", false);
        gameRules.put("pvp", true);
        gameRules.put("randomTickSpeed", 1);
        gameRules.put("tntExplodes", true);
        gameRules.put("showCoordinates", true);
        gameRules.put("doFireTick", true);
        gameRules.put("doMobSpawning", true);
        gameRules.put("doMobLoot", true);
        gameRules.put("doTileDrops", true);
        gameRules.put("naturalRegeneration", true);
        gameRules.put("fallDamage", true);
        gameRules.put("fireDamage", true);
        gameRules.put("drowningDamage", true);
        gameRules.put("freezeDamage", true);
        gameRules.put("mobGriefing", true);
        gameRules.put("showDeathMessages", true);
        gameRules.put("playersSleepingPercentage", 100);
    }

    public @NotNull String getName() {
        return name;
    }

    public void setName(@NotNull String name) {
        this.name = Objects.requireNonNull(name, "name");
    }

    public @NotNull Pos getSpawn() {
        return spawn;
    }

    public void setSpawn(@NotNull Pos spawn) {
        this.spawn = Objects.requireNonNull(spawn, "spawn");
    }

    public long getTime() {
        return time;
    }

    public void setTime(long time) {
        this.time = time;
    }

    public boolean isTimeCycle() {
        return timeCycle;
    }

    public void setTimeCycle(boolean timeCycle) {
        this.timeCycle = timeCycle;
        gameRules.put("doDaylightCycle", timeCycle);
    }

    public long getRainTime() {
        return rainTime;
    }

    public void setRainTime(long rainTime) {
        this.rainTime = rainTime;
    }

    public boolean isRaining() {
        return raining;
    }

    public void setRaining(boolean raining) {
        this.raining = raining;
    }

    public long getThunderTime() {
        return thunderTime;
    }

    public void setThunderTime(long thunderTime) {
        this.thunderTime = thunderTime;
    }

    public boolean isThundering() {
        return thundering;
    }

    public void setThundering(boolean thundering) {
        this.thundering = thundering;
    }

    public boolean isWeatherCycle() {
        return weatherCycle;
    }

    public void setWeatherCycle(boolean weatherCycle) {
        this.weatherCycle = weatherCycle;
        gameRules.put("doWeatherCycle", weatherCycle);
    }

    public long getRequiredSleepTicks() {
        return requiredSleepTicks;
    }

    public void setRequiredSleepTicks(long requiredSleepTicks) {
        this.requiredSleepTicks = Math.max(0, requiredSleepTicks);
    }

    public long getCurrentTick() {
        return currentTick;
    }

    public void setCurrentTick(long currentTick) {
        this.currentTick = Math.max(0, currentTick);
    }

    public @NotNull GameMode getDefaultGameMode() {
        return defaultGameMode;
    }

    public void setDefaultGameMode(@NotNull GameMode defaultGameMode) {
        this.defaultGameMode = Objects.requireNonNull(defaultGameMode, "defaultGameMode");
    }

    public @NotNull Difficulty getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(@NotNull Difficulty difficulty) {
        this.difficulty = Objects.requireNonNull(difficulty, "difficulty");
    }

    public int getTickRange() {
        return tickRange;
    }

    public void setTickRange(int tickRange) {
        this.tickRange = Math.max(0, tickRange);
    }

    public void setGameRule(@NotNull String name, boolean value) {
        gameRules.put(name, value);
        if ("doDaylightCycle".equalsIgnoreCase(name)) {
            this.timeCycle = value;
        } else if ("doWeatherCycle".equalsIgnoreCase(name)) {
            this.weatherCycle = value;
        }
    }

    public void setGameRule(@NotNull String name, int value) {
        gameRules.put(name, value);
    }

    public void setGameRule(@NotNull String name, float value) {
        gameRules.put(name, value);
    }

    public boolean getBooleanGameRule(@NotNull String name, boolean defaultValue) {
        Object val = gameRules.get(name);
        return val instanceof Boolean b ? b : defaultValue;
    }

    public int getIntGameRule(@NotNull String name, int defaultValue) {
        Object val = gameRules.get(name);
        return val instanceof Number n ? n.intValue() : defaultValue;
    }

    public @NotNull Map<String, Object> getGameRules() {
        return Collections.unmodifiableMap(gameRules);
    }

    public void copyFrom(@NotNull WorldSettings other) {
        Objects.requireNonNull(other, "other");
        if (other == this) return;
        this.name = other.name;
        this.spawn = other.spawn;
        this.time = other.time;
        this.timeCycle = other.timeCycle;
        this.rainTime = other.rainTime;
        this.raining = other.raining;
        this.thunderTime = other.thunderTime;
        this.thundering = other.thundering;
        this.weatherCycle = other.weatherCycle;
        this.requiredSleepTicks = other.requiredSleepTicks;
        this.currentTick = other.currentTick;
        this.defaultGameMode = other.defaultGameMode;
        this.difficulty = other.difficulty;
        this.tickRange = other.tickRange;
        this.gameRules.clear();
        this.gameRules.putAll(other.gameRules);
    }

    public @NotNull List<GameRuleData<?>> toBedrockGameRules() {
        List<GameRuleData<?>> list = new ArrayList<>(gameRules.size());
        for (Map.Entry<String, Object> entry : gameRules.entrySet()) {
            list.add(new GameRuleData<>(entry.getKey().toLowerCase(Locale.ROOT), entry.getValue()));
        }
        return list;
    }
}
