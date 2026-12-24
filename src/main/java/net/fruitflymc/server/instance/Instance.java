package net.fruitflymc.server.instance;

import net.fruitflymc.server.coordinate.Point;
import net.fruitflymc.server.coordinate.Pos;
import net.fruitflymc.server.coordinate.Vec;
import net.fruitflymc.server.entity.Entity;
import net.fruitflymc.server.entity.FallingBlockEntity;
import net.fruitflymc.server.entity.GameMode;
import net.fruitflymc.server.entity.LightningEntity;
import net.fruitflymc.server.entity.Player;
import net.fruitflymc.server.event.EventDispatcher;
import net.fruitflymc.server.event.EventFilter;
import net.fruitflymc.server.event.EventNode;
import net.fruitflymc.server.event.instance.InstanceTickEvent;
import net.fruitflymc.server.event.trait.InstanceEvent;
import net.fruitflymc.server.instance.block.Block;
import net.fruitflymc.server.instance.generator.Generator;
import net.fruitflymc.server.network.BedrockBlockPalette;
import net.fruitflymc.server.particle.Particle;
import net.fruitflymc.server.sound.Sound;
import net.fruitflymc.server.tag.Tag;
import net.fruitflymc.server.tag.TagHandler;
import net.fruitflymc.server.timer.Schedulable;
import net.fruitflymc.server.timer.Scheduler;
import net.fruitflymc.server.world.Difficulty;
import net.fruitflymc.server.world.Explosion;
import net.fruitflymc.server.world.WorldSettings;
import net.fruitflymc.server.world.biome.Biome;
import net.fruitflymc.server.world.redstone.RedstoneEngine;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.protocol.bedrock.data.LevelEvent;
import org.cloudburstmc.protocol.bedrock.data.definitions.SimpleBlockDefinition;
import org.cloudburstmc.protocol.bedrock.packet.BedrockPacket;
import org.cloudburstmc.protocol.bedrock.packet.LevelEventPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetDifficultyPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetTimePacket;
import org.cloudburstmc.protocol.bedrock.packet.UpdateBlockPacket;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Base world instance class containing blocks, chunks, entities, players, weather, difficulty, and explosions,
 *.
 */
public abstract class Instance implements Block.Getter, Block.Setter, Schedulable, TagHandler {

    private static final EventFilter<InstanceEvent, Instance> INSTANCE_FILTER =
            EventFilter.from(InstanceEvent.class, Instance.class, InstanceEvent::getInstance);

    public static final long TIME_SLEEP = 12542;
    public static final long TIME_WAKE = 23459;
    public static final long TIME_SLEEP_RAIN = 12010;
    public static final long TIME_WAKE_RAIN = 23991;
    public static final long TIME_FULL_DAY = 24000;

    protected final UUID uniqueId;
    protected final DimensionType dimensionType;
    protected final WorldBorder worldBorder = new WorldBorder();
    protected final WorldSettings settings = new WorldSettings();
    protected final Scheduler scheduler = Scheduler.newScheduler();
    protected final TagHandler tagHandler = TagHandler.newConcurrent();
    protected final RedstoneEngine redstoneEngine = new RedstoneEngine(this);
    protected final EventNode<InstanceEvent> eventNode;

    protected final Set<Entity> entities = new CopyOnWriteArraySet<>();
    protected final Set<Player> players = new CopyOnWriteArraySet<>();

    protected volatile long time = 6000;
    protected volatile int timeRate = 1;
    protected volatile int timeUpdateInterval = 20;
    protected volatile long worldAge = 0;

    protected Instance(@NotNull UUID uniqueId, @NotNull DimensionType dimensionType) {
        this.uniqueId = Objects.requireNonNull(uniqueId, "uniqueId");
        this.dimensionType = Objects.requireNonNull(dimensionType, "dimensionType");
        this.eventNode = EventNode.value("instance-" + uniqueId, INSTANCE_FILTER, this);
        this.settings.setTime(this.time);
    }

    public @NotNull UUID getUniqueId() {
        return uniqueId;
    }

    public @NotNull DimensionType getDimensionType() {
        return dimensionType;
    }

    public @NotNull RedstoneEngine getRedstoneEngine() {
        return redstoneEngine;
    }

    public @NotNull WorldBorder getWorldBorder() {
        return worldBorder;
    }

    public @NotNull WorldSettings getSettings() {
        return settings;
    }

    public void applySettings(@NotNull WorldSettings other) {
        Objects.requireNonNull(other, "other");
        settings.setName(other.getName());
        settings.setSpawn(other.getSpawn());
        settings.setTime(other.getTime());
        settings.setTimeCycle(other.isTimeCycle());
        settings.setRainTime(other.getRainTime());
        settings.setRaining(other.isRaining());
        settings.setThunderTime(other.getThunderTime());
        settings.setThundering(other.isThundering());
        settings.setWeatherCycle(other.isWeatherCycle());
        settings.setRequiredSleepTicks(other.getRequiredSleepTicks());
        settings.setCurrentTick(other.getCurrentTick());
        settings.setDefaultGameMode(other.getDefaultGameMode());
        settings.setDifficulty(other.getDifficulty());
        settings.setTickRange(other.getTickRange());
        for (Map.Entry<String, Object> entry : other.getGameRules().entrySet()) {
            switch (entry.getValue()) {
                case Boolean b -> settings.setGameRule(entry.getKey(), b);
                case Integer i -> settings.setGameRule(entry.getKey(), i);
                case Float f -> settings.setGameRule(entry.getKey(), f);
                default -> {}
            }
        }
        this.time = other.getTime();
        this.worldAge = other.getCurrentTick();
        this.timeRate = other.isTimeCycle() ? Math.max(1, this.timeRate) : 0;
    }

    public @NotNull EventNode<InstanceEvent> eventNode() {
        return eventNode;
    }

    @Override
    public @NotNull Scheduler scheduler() {
        return scheduler;
    }

    public abstract @Nullable Generator getGenerator();

    public abstract void setGenerator(@Nullable Generator generator);

    public abstract @NotNull CompletableFuture<Chunk> loadChunk(int chunkX, int chunkZ);

    public abstract @NotNull CompletableFuture<@Nullable Chunk> loadOptionalChunk(int chunkX, int chunkZ);

    public abstract @Nullable Chunk getChunk(int chunkX, int chunkZ);

    public @Nullable Chunk getChunkAt(@NotNull Point point) {
        return getChunk(point.chunkX(), point.chunkZ());
    }

    public abstract @NotNull Collection<Chunk> getChunks();

    public abstract void unloadChunk(@NotNull Chunk chunk);

    public abstract @NotNull CompletableFuture<Void> saveChunksToStorage();

    @Override
    public @NotNull Block getBlock(int x, int y, int z) {
        Chunk chunk = getChunk(Math.floorDiv(x, 16), Math.floorDiv(z, 16));
        if (chunk == null) return Block.AIR;
        return chunk.getBlock(x, y, z);
    }

    public @NotNull Biome getBiome(int x, int y, int z) {
        Chunk chunk = getChunk(Math.floorDiv(x, 16), Math.floorDiv(z, 16));
        if (chunk == null) return Biome.PLAINS;
        return chunk.getBiome(x, y, z);
    }

    public int getHighestBlockY(int x, int z) {
        Chunk chunk = getChunk(Math.floorDiv(x, 16), Math.floorDiv(z, 16));
        if (chunk == null) return dimensionType.minY();
        int maxY = dimensionType.maxY() - 1;
        int minY = dimensionType.minY();
        for (int y = maxY; y >= minY; y--) {
            if (!chunk.getBlock(x, y, z).isAir()) {
                return y;
            }
        }
        return minY - 1;
    }

    @Override
    public void setBlock(int x, int y, int z, @NotNull Block block) {
        int chunkX = Math.floorDiv(x, 16);
        int chunkZ = Math.floorDiv(z, 16);
        Chunk chunk = getChunk(chunkX, chunkZ);
        if (chunk == null) {
            chunk = loadChunk(chunkX, chunkZ).join();
        }
        Block previous = chunk.getBlock(x, y, z);
        if (previous.handler() != null) {
            previous.handler().onDestroy(new net.fruitflymc.server.instance.block.BlockHandler.Destroy(
                    previous, this, new Vec(x, y, z)));
        }
        chunk.setBlock(x, y, z, block);
        if (block.handler() != null) {
            block.handler().onPlace(new net.fruitflymc.server.instance.block.BlockHandler.Placement(
                    block, this, new Vec(x, y, z)));
        }
        redstoneEngine.onBlockChanged(x, y, z, previous, block);

        if (!chunk.getViewers().isEmpty()) {
            UpdateBlockPacket packet = new UpdateBlockPacket();
            packet.setBlockPosition(Vector3i.from(x, y, z));
            packet.setDefinition(new SimpleBlockDefinition(block.name(), BedrockBlockPalette.runtimeId(block), NbtMap.EMPTY));
            packet.setDataLayer(0);
            packet.getFlags().addAll(UpdateBlockPacket.FLAG_ALL_PRIORITY);
            for (Player viewer : chunk.getViewers()) {
                viewer.sendPacket(packet);
            }
        }

        if (!players.isEmpty()) {
            if (isGravityBlock(block)) {
                tryFallBlock(x, y, z, block);
            }
            if (y + 1 < dimensionType.maxY()) {
                Block above = getBlock(x, y + 1, z);
                if (isGravityBlock(above)) {
                    tryFallBlock(x, y + 1, z, above);
                }
            }
        }
    }

    private void tryFallBlock(int x, int y, int z, @NotNull Block block) {
        if (y <= dimensionType.minY()) return;
        Block below = getBlock(x, y - 1, z);
        if (below.isAir() || below.isLiquid()) {
            setBlock(x, y, z, Block.AIR);
            FallingBlockEntity falling = new FallingBlockEntity(block);
            falling.setInstance(this, new Pos(x + 0.5, y, z + 0.5));
        }
    }

    private static boolean isGravityBlock(@NotNull Block block) {
        String n = block.name();
        return "minecraft:sand".equals(n)
                || "minecraft:red_sand".equals(n)
                || "minecraft:gravel".equals(n)
                || "minecraft:anvil".equals(n)
                || "minecraft:chipped_anvil".equals(n)
                || "minecraft:damaged_anvil".equals(n)
                || n.endsWith("_concrete_powder");
    }

    public void addEntity(@NotNull Entity entity) {
        entities.add(entity);
        if (entity instanceof Player player) {
            players.add(player);
        }
    }

    public void removeEntity(@NotNull Entity entity) {
        entities.remove(entity);
        if (entity instanceof Player player) {
            players.remove(player);
        }
    }

    public @NotNull Set<Entity> getEntities() {
        return Collections.unmodifiableSet(entities);
    }

    public @NotNull Set<Player> getPlayers() {
        return Collections.unmodifiableSet(players);
    }

    public @NotNull Collection<Entity> getNearbyEntities(@NotNull Point point, double range) {
        double rangeSq = range * range;
        List<Entity> result = new ArrayList<>();
        for (Entity entity : entities) {
            if (entity.getPosition().distanceSquared(point) <= rangeSq) {
                result.add(entity);
            }
        }
        return result;
    }

    public long getTime() {
        return time;
    }

    public void setTime(long time) {
        this.time = time;
        this.settings.setTime(time);
        SetTimePacket packet = new SetTimePacket();
        packet.setTime((int) time);
        broadcastPacket(packet);
    }

    public int getTimeRate() {
        return timeRate;
    }

    public void setTimeRate(int timeRate) {
        this.timeRate = Math.max(0, timeRate);
        this.settings.setTimeCycle(this.timeRate > 0);
    }

    public long getWorldAge() {
        return worldAge;
    }

    public @NotNull Difficulty getDifficulty() {
        return settings.getDifficulty();
    }

    public void setDifficulty(@NotNull Difficulty difficulty) {
        settings.setDifficulty(difficulty);
        SetDifficultyPacket packet = new SetDifficultyPacket();
        packet.setDifficulty(difficulty.id());
        broadcastPacket(packet);
    }

    public boolean isRaining() {
        return dimensionType.hasSkylight() && settings.isRaining();
    }

    public boolean isThundering() {
        return dimensionType.hasSkylight() && settings.isThundering() && settings.isRaining();
    }

    public boolean isRainingAt(@NotNull Point pos) {
        if (!isRaining()) return false;
        Biome biome = getBiome(pos.blockX(), pos.blockY(), pos.blockZ());
        return biome.canRain() && !biome.canSnow() && getHighestBlockY(pos.blockX(), pos.blockZ()) < pos.blockY();
    }

    public boolean isSnowingAt(@NotNull Point pos) {
        if (!isRaining()) return false;
        Biome biome = getBiome(pos.blockX(), pos.blockY(), pos.blockZ());
        return biome.canSnow() && getHighestBlockY(pos.blockX(), pos.blockZ()) < pos.blockY();
    }

    public boolean isThunderingAt(@NotNull Point pos) {
        return isThundering() && isRainingAt(pos);
    }

    public void startRaining(@NotNull Duration duration) {
        long ticks = Math.max(20L, duration.toMillis() / 50L);
        boolean wasRaining = settings.isRaining();
        settings.setRaining(true);
        settings.setRainTime(ticks);
        if (!wasRaining) {
            sendWeatherEvent(LevelEvent.START_RAINING, 65535);
        }
    }

    public void stopRaining() {
        boolean wasRaining = settings.isRaining();
        boolean wasThundering = settings.isThundering();
        settings.setRaining(false);
        settings.setRainTime((ThreadLocalRandom.current().nextInt(8400) + 600L) * 20L);
        if (wasRaining) {
            sendWeatherEvent(LevelEvent.STOP_RAINING, 0);
        }
        if (wasThundering) {
            settings.setThundering(false);
            settings.setThunderTime((ThreadLocalRandom.current().nextInt(8400) + 600L) * 20L);
            sendWeatherEvent(LevelEvent.STOP_THUNDERSTORM, 0);
        }
    }

    public void startThundering(@NotNull Duration duration) {
        long ticks = Math.max(20L, duration.toMillis() / 50L);
        boolean wasThundering = settings.isThundering();
        startRaining(duration);
        settings.setThundering(true);
        settings.setThunderTime(ticks);
        if (!wasThundering) {
            sendWeatherEvent(LevelEvent.START_THUNDERSTORM, 65535);
        }
    }

    public void stopThundering() {
        boolean wasThundering = settings.isThundering();
        settings.setThundering(false);
        settings.setThunderTime((ThreadLocalRandom.current().nextInt(8400) + 600L) * 20L);
        if (wasThundering) {
            sendWeatherEvent(LevelEvent.STOP_THUNDERSTORM, 0);
        }
    }

    private void sendWeatherEvent(@NotNull LevelEvent event, int data) {
        LevelEventPacket packet = new LevelEventPacket();
        packet.setType(event);
        packet.setPosition(Vector3f.ZERO);
        packet.setData(data);
        broadcastPacket(packet);
    }

    public void advanceWeather() {
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        settings.setRainTime(settings.getRainTime() - 1);
        settings.setThunderTime(settings.getThunderTime() - 1);

        if (settings.getRainTime() <= 0) {
            if (settings.isRaining()) {
                stopRaining();
            } else {
                startRaining(Duration.ofSeconds(rng.nextInt(600) + 600));
            }
        }
        if (settings.getThunderTime() <= 0) {
            if (settings.isThundering()) {
                stopThundering();
            } else {
                long ticks = (rng.nextInt(620) + 180L) * 20L;
                settings.setThunderTime(ticks);
                settings.setThundering(true);
                if (settings.isRaining()) {
                    sendWeatherEvent(LevelEvent.START_THUNDERSTORM, 65535);
                }
            }
        }

        if (isThundering() && !players.isEmpty() && rng.nextInt(100_000) == 0) {
            Collection<Chunk> loaded = getChunks();
            if (!loaded.isEmpty()) {
                int skip = rng.nextInt(loaded.size());
                Chunk target = loaded.stream().skip(skip).findFirst().orElse(null);
                if (target != null) {
                    int lx = (target.getChunkX() << 4) + rng.nextInt(16);
                    int lz = (target.getChunkZ() << 4) + rng.nextInt(16);
                    int ly = getHighestBlockY(lx, lz) + 1;
                    LightningEntity bolt = new LightningEntity();
                    bolt.setInstance(this, new Pos(lx + 0.5, ly, lz + 0.5));
                }
            }
        }
    }

    public boolean tryAdvanceDay() {
        if (players.isEmpty()) return false;
        long timeOfDay = Math.floorMod(this.time, TIME_FULL_DAY);
        boolean anySleeping = false;
        for (Player player : players) {
            if (!isThundering()) {
                if (!isRaining() && (timeOfDay <= TIME_SLEEP || timeOfDay >= TIME_WAKE)) {
                    return false;
                }
                if (isRaining() && (timeOfDay <= TIME_SLEEP_RAIN || timeOfDay >= TIME_WAKE_RAIN)) {
                    return false;
                }
            }
            if (player.isSleeping()) {
                anySleeping = true;
            } else if (player.getGameMode() != GameMode.SPECTATOR) {
                return false;
            }
        }
        if (!anySleeping) return false;

        for (Player player : players) {
            player.wake();
        }
        if (settings.isTimeCycle()) {
            setTime(this.time + TIME_FULL_DAY - timeOfDay);
        }
        stopRaining();
        return true;
    }

    public @NotNull Set<Vec> explode(@NotNull Point center, float power) {
        return explode(center, power, false, settings.getBooleanGameRule("tntExplodes", true));
    }

    public @NotNull Set<Vec> explode(@NotNull Point center, float power, boolean fire, boolean breakBlocks) {
        return new Explosion(this, center, power, fire, breakBlocks).explode();
    }

    public void broadcastPacket(@NotNull BedrockPacket packet) {
        for (Player player : players) {
            player.sendPacket(packet);
        }
    }

    public void playSound(@NotNull Sound sound, @NotNull Point position) {
        for (Player player : players) {
            player.playSound(sound, position);
        }
    }

    public void spawnParticle(@NotNull Particle particle, @NotNull Point position) {
        for (Player player : players) {
            player.spawnParticle(particle, position);
        }
    }

    public void tick(long timeMillis) {
        long startNanos = System.nanoTime();
        worldAge++;
        settings.setCurrentTick(worldAge);
        if (timeRate > 0 && settings.isTimeCycle()) {
            this.time += timeRate;
            this.settings.setTime(this.time);
            if (worldAge % timeUpdateInterval == 0 && !players.isEmpty()) {
                SetTimePacket packet = new SetTimePacket();
                packet.setTime((int) this.time);
                broadcastPacket(packet);
            }
        }
        if (settings.isWeatherCycle() && dimensionType.hasSkylight()) {
            advanceWeather();
        }
        tryAdvanceDay();

        scheduler.process();
        redstoneEngine.tick(worldAge);
        for (Entity entity : entities) {
            entity.tick(timeMillis);
        }
        long durationMillis = (System.nanoTime() - startNanos) / 1_000_000L;
        EventDispatcher.call(new InstanceTickEvent(this, durationMillis));
    }

    @Override
    public <T> @Nullable T getTag(@NotNull Tag<T> tag) {
        return tagHandler.getTag(tag);
    }

    @Override
    public <T> void setTag(@NotNull Tag<T> tag, @Nullable T value) {
        tagHandler.setTag(tag, value);
    }

    @Override
    public @NotNull TagHandler newHandler() {
        return tagHandler.newHandler();
    }
}
