package net.fruitflymc.server;

import net.fruitflymc.server.command.CommandManager;
import net.fruitflymc.server.event.EventDispatcher;
import net.fruitflymc.server.event.GlobalEventHandler;
import net.fruitflymc.server.event.server.ServerTickMonitorEvent;
import net.fruitflymc.server.instance.InstanceManager;
import net.fruitflymc.server.instance.block.BlockManager;
import net.fruitflymc.server.item.recipe.RecipeManager;
import net.fruitflymc.server.network.BedrockCodecRegistry;
import net.fruitflymc.server.network.BedrockServerNetwork;
import net.fruitflymc.server.network.ConnectionManager;
import net.fruitflymc.server.network.NetherNetConfig;
import net.fruitflymc.server.network.NetworkTransport;
import net.fruitflymc.server.resource.PackBuilder;
import net.fruitflymc.server.resource.ResourcePack;
import net.fruitflymc.server.timer.SchedulerManager;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Primary library entry point for Fruitfly.
 * <p>
 * Typical usage:
 * <pre>{@code
 * MinecraftServer server = MinecraftServer.init();
 * InstanceContainer instance = MinecraftServer.getInstanceManager().createInstanceContainer();
 * GlobalEventHandler events = MinecraftServer.getGlobalEventHandler();
 * events.addListener(AsyncPlayerConfigurationEvent.class, event -> event.setSpawningInstance(instance));
 * server.start("0.0.0.0", 19132);
 * }</pre>
 */
public final class MinecraftServer {

    private static final Logger LOGGER = LoggerFactory.getLogger(MinecraftServer.class);

    public static final int TICK_MS = 50;
    public static final int TICKS_PER_SECOND = 20;
    public static final int DEFAULT_BEDROCK_PORT = 19132;

    private static volatile MinecraftServer instance;

    private static volatile String brandName = "Fruitfly";
    private static volatile String motd = "Fruitfly Bedrock Server";
    private static volatile int maxPlayers = 100;
    private static volatile int compressionThreshold = 256;
    private static volatile boolean onlineMode = false;
    private static volatile int boundPort = DEFAULT_BEDROCK_PORT;
    private static volatile Set<NetworkTransport> transports = EnumSet.of(NetworkTransport.RAKNET);
    private static volatile NetherNetConfig netherNetConfig = NetherNetConfig.defaults();

    private final GlobalEventHandler globalEventHandler;
    private final InstanceManager instanceManager;
    private final CommandManager commandManager;
    private final ConnectionManager connectionManager;
    private final SchedulerManager schedulerManager;
    private final BlockManager blockManager;
    private final RecipeManager recipeManager;
    private final BedrockServerNetwork serverNetwork;
    private final List<ResourcePack> resourcePacks = new CopyOnWriteArrayList<>();
    private volatile @Nullable ResourcePack generatedCustomBlockPack;

    private final AtomicBoolean started = new AtomicBoolean(false);
    private final AtomicBoolean stopping = new AtomicBoolean(false);
    private volatile @Nullable Thread tickThread;

    private MinecraftServer() {
        this.globalEventHandler = new GlobalEventHandler();
        this.instanceManager = new InstanceManager();
        this.commandManager = new CommandManager();
        this.connectionManager = new ConnectionManager();
        this.schedulerManager = new SchedulerManager();
        this.blockManager = new BlockManager();
        this.recipeManager = new RecipeManager();
        this.serverNetwork = new BedrockServerNetwork();
    }

    /**
     * Initializes the Fruitfly server runtime and all core managers.
     */
    public static synchronized @NotNull MinecraftServer init() {
        if (instance == null || instance.stopping.get()) {
            instance = new MinecraftServer();
            LOGGER.info("[Fruitfly] Runtime initialized :: Bedrock {} (protocol v{})",
                    BedrockCodecRegistry.LATEST_CODEC.getMinecraftVersion(),
                    BedrockCodecRegistry.LATEST_CODEC.getProtocolVersion());
        }
        return instance;
    }

    private static @NotNull MinecraftServer requireInit() {
        MinecraftServer srv = instance;
        if (srv == null) {
            throw new IllegalStateException("MinecraftServer.init() must be called first!");
        }
        return srv;
    }

    public static @NotNull GlobalEventHandler getGlobalEventHandler() {
        return requireInit().globalEventHandler;
    }

    public static @NotNull InstanceManager getInstanceManager() {
        return requireInit().instanceManager;
    }

    public static @NotNull CommandManager getCommandManager() {
        return requireInit().commandManager;
    }

    public static @NotNull ConnectionManager getConnectionManager() {
        return requireInit().connectionManager;
    }

    public static @NotNull SchedulerManager getSchedulerManager() {
        return requireInit().schedulerManager;
    }

    public static @NotNull BlockManager getBlockManager() {
        return requireInit().blockManager;
    }

    public static @NotNull RecipeManager getRecipeManager() {
        return requireInit().recipeManager;
    }

    public static void addResourcePack(@NotNull ResourcePack pack) {
        requireInit().resourcePacks.add(Objects.requireNonNull(pack, "pack"));
    }

    public static @NotNull List<ResourcePack> getResourcePacks() {
        MinecraftServer srv = requireInit();
        List<ResourcePack> all = new ArrayList<>(srv.resourcePacks);
        if (!srv.blockManager.getCustomBlocks().isEmpty()) {
            ResourcePack customPack = srv.generatedCustomBlockPack;
            if (customPack == null) {
                customPack = PackBuilder.build(srv.blockManager);
                srv.generatedCustomBlockPack = customPack;
            }
            if (customPack != null) {
                all.add(customPack);
            }
        }
        return Collections.unmodifiableList(all);
    }

    public static @Nullable ResourcePack getResourcePack(@NotNull UUID uuid) {
        for (ResourcePack pack : getResourcePacks()) {
            if (pack.uuid().equals(uuid)) {
                return pack;
            }
        }
        return null;
    }

    public static @NotNull String getBrandName() {
        return brandName;
    }

    public static void setBrandName(@NotNull String brandName) {
        MinecraftServer.brandName = Objects.requireNonNull(brandName);
    }

    public static @NotNull String getMotd() {
        return motd;
    }

    public static void setMotd(@NotNull String motd) {
        MinecraftServer.motd = Objects.requireNonNull(motd);
    }

    public static int getMaxPlayers() {
        return maxPlayers;
    }

    public static void setMaxPlayers(int maxPlayers) {
        MinecraftServer.maxPlayers = Math.max(1, maxPlayers);
    }

    public static int getCompressionThreshold() {
        return compressionThreshold;
    }

    public static void setCompressionThreshold(int compressionThreshold) {
        MinecraftServer.compressionThreshold = Math.max(0, compressionThreshold);
    }

    public static boolean isOnlineMode() {
        return onlineMode;
    }

    public static void setOnlineMode(boolean onlineMode) {
        MinecraftServer.onlineMode = onlineMode;
    }

    public static int getPort() {
        return boundPort;
    }

    public static @NotNull Set<NetworkTransport> getTransports() {
        return Collections.unmodifiableSet(transports);
    }

    public static void setTransport(@NotNull NetworkTransport... transports) {
        Objects.requireNonNull(transports, "transports");
        if (transports.length == 0) {
            throw new IllegalArgumentException("At least one transport must be selected");
        }
        EnumSet<NetworkTransport> set = EnumSet.noneOf(NetworkTransport.class);
        Collections.addAll(set, transports);
        MinecraftServer.transports = set;
    }

    public static void setTransports(@NotNull Set<NetworkTransport> transports) {
        Objects.requireNonNull(transports, "transports");
        if (transports.isEmpty()) {
            throw new IllegalArgumentException("At least one transport must be selected");
        }
        MinecraftServer.transports = EnumSet.copyOf(transports);
    }

    public static @NotNull NetherNetConfig getNetherNetConfig() {
        return netherNetConfig;
    }

    public static void setNetherNetConfig(@NotNull NetherNetConfig netherNetConfig) {
        MinecraftServer.netherNetConfig = Objects.requireNonNull(netherNetConfig, "netherNetConfig");
    }

    public @NotNull BedrockServerNetwork getServerNetwork() {
        return serverNetwork;
    }

    public static boolean isStarted() {
        MinecraftServer srv = instance;
        return srv != null && srv.started.get() && !srv.stopping.get();
    }

    /**
     * Starts the server on the default Bedrock UDP port (19132).
     */
    public void start() {
        start("0.0.0.0", DEFAULT_BEDROCK_PORT);
    }

    /**
     * Starts the server on the given host address and UDP port.
     */
    public void start(@NotNull String address, int port) {
        start(new InetSocketAddress(address, port));
    }

    /**
     * Starts the server bound to the provided {@link SocketAddress} and starts the 20 TPS tick loop.
     */
    public void start(@NotNull SocketAddress address) {
        long startNanos = System.nanoTime();
        if (!started.compareAndSet(false, true)) {
            throw new IllegalStateException("MinecraftServer is already started");
        }
        if (address instanceof InetSocketAddress inet) {
            boundPort = inet.getPort();
        }
        serverNetwork.bind(address);
        if (serverNetwork.isOpen() && address instanceof InetSocketAddress inet && inet.getPort() == 0) {
            LOGGER.debug("[Fruitfly] Bound ephemeral port on {}", serverNetwork.getRakNetLocalAddress());
        }
        startTickLoop();
        long elapsedMs = Math.max(1L, (System.nanoTime() - startNanos) / 1_000_000L);
        LOGGER.info("[Fruitfly] Server online (20 TPS, onlineMode={}) :: Ready in {} ms", onlineMode, elapsedMs);
    }

    /**
     * Starts only the tick loop without binding a UDP socket (useful for embedded/headless tests).
     */
    public void startTickLoopOnly() {
        if (!started.compareAndSet(false, true)) {
            return;
        }
        startTickLoop();
    }

    private void startTickLoop() {
        Thread thread = Thread.ofPlatform().name("Fruitfly-Tick").daemon(false).start(() -> {
            while (!stopping.get()) {
                long tickStart = System.nanoTime();
                try {
                    tickOnce(System.currentTimeMillis());
                } catch (Throwable t) {
                    LOGGER.error("Uncaught exception in server tick loop", t);
                }
                long elapsedNanos = System.nanoTime() - tickStart;
                double tps = elapsedNanos > 0 ? Math.min(20.0, 1_000_000_000.0 / elapsedNanos) : 20.0;
                EventDispatcher.call(new ServerTickMonitorEvent(elapsedNanos, tps));

                long sleepMillis = TICK_MS - (elapsedNanos / 1_000_000L);
                if (sleepMillis > 0) {
                    try {
                        Thread.sleep(sleepMillis);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        });
        this.tickThread = thread;
    }

    public void tickOnce(long timeMillis) {
        schedulerManager.processTick(net.fruitflymc.server.timer.ExecutionType.TICK_START);
        instanceManager.tick(timeMillis);
        schedulerManager.processTick(net.fruitflymc.server.timer.ExecutionType.TICK_END);
    }

    public static void stopCleanly() {
        MinecraftServer srv = instance;
        if (srv != null) {
            srv.stop();
        }
    }

    public void stop() {
        if (!stopping.compareAndSet(false, true)) {
            return;
        }
        LOGGER.info("[Fruitfly] Stopping server runtime...");
        connectionManager.shutdown();
        serverNetwork.shutdown();
        schedulerManager.shutdown();
        Thread t = this.tickThread;
        if (t != null && t != Thread.currentThread()) {
            t.interrupt();
            try {
                t.join(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        LOGGER.info("[Fruitfly] Server stopped cleanly.");
    }
}
