package net.fruitflymc.server.network;

import io.netty.buffer.Unpooled;
import net.fruitflymc.server.MinecraftServer;
import net.fruitflymc.server.command.builder.Command;
import net.fruitflymc.server.coordinate.Pos;
import net.fruitflymc.server.coordinate.Vec;
import net.fruitflymc.server.entity.*;
import net.fruitflymc.server.event.EventDispatcher;
import net.fruitflymc.server.event.player.*;
import net.fruitflymc.server.form.Form;
import net.fruitflymc.server.instance.Instance;
import net.fruitflymc.server.instance.block.Block;
import net.fruitflymc.server.instance.block.BlockFace;
import net.fruitflymc.server.inventory.PlayerInventory;
import net.fruitflymc.server.item.CreativeRegistry;
import net.fruitflymc.server.item.ItemStack;
import net.fruitflymc.server.item.Material;
import net.fruitflymc.server.item.Tool;
import net.fruitflymc.server.item.VanillaItemRegistry;
import net.fruitflymc.server.item.WrittenBookGeneration;
import net.fruitflymc.server.item.enchantment.EnchantmentType;
import net.fruitflymc.server.player.dialogue.Dialogue;
import net.fruitflymc.server.resource.ResourcePack;
import net.fruitflymc.server.sound.Sound;
import net.fruitflymc.server.tag.Tag;
import net.fruitflymc.server.text.Component;
import net.fruitflymc.server.timer.TaskSchedule;
import net.fruitflymc.server.world.biome.Biome;
import org.cloudburstmc.math.vector.Vector2f;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.nbt.NbtList;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtType;
import org.cloudburstmc.netty.channel.raknet.config.RakChannelOption;
import org.cloudburstmc.protocol.bedrock.BedrockServerSession;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.BedrockPacketDefinition;
import org.cloudburstmc.protocol.bedrock.netty.initializer.BedrockChannelInitializer;
import org.cloudburstmc.protocol.bedrock.data.*;
import org.cloudburstmc.protocol.bedrock.data.auth.AuthPayload;
import org.cloudburstmc.protocol.bedrock.data.auth.CertificateChainPayload;
import org.cloudburstmc.protocol.bedrock.data.auth.TokenPayload;
import org.cloudburstmc.protocol.bedrock.data.biome.BiomeDefinitionData;
import org.cloudburstmc.protocol.bedrock.data.biome.BiomeDefinitions;
import org.cloudburstmc.protocol.bedrock.data.command.CommandData;
import org.cloudburstmc.protocol.bedrock.data.command.CommandEnumData;
import org.cloudburstmc.protocol.bedrock.data.command.CommandOverloadData;
import org.cloudburstmc.protocol.bedrock.data.command.CommandParam;
import org.cloudburstmc.protocol.bedrock.data.command.CommandParamData;
import org.cloudburstmc.protocol.bedrock.data.command.CommandPermission;
import org.cloudburstmc.protocol.bedrock.data.definitions.ItemDefinition;
import org.cloudburstmc.protocol.bedrock.data.editor.EditorLevelMigrationVersion;
import org.cloudburstmc.protocol.bedrock.data.editor.WorldType;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerSlotType;
import org.cloudburstmc.protocol.bedrock.data.inventory.ContainerType;
import org.cloudburstmc.protocol.bedrock.data.inventory.FullContainerName;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.ItemStackRequest;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.ItemStackRequestSlotData;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.*;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.response.ItemStackResponse;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.response.ItemStackResponseContainer;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.response.ItemStackResponseSlot;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.response.ItemStackResponseStatus;
import org.cloudburstmc.protocol.bedrock.data.inventory.transaction.InventoryTransactionType;
import org.cloudburstmc.protocol.bedrock.packet.*;
import org.cloudburstmc.protocol.bedrock.util.ChainValidationResult;
import org.cloudburstmc.protocol.bedrock.util.EncryptionUtils;
import org.cloudburstmc.protocol.common.PacketSignal;
import org.cloudburstmc.protocol.common.SimpleDefinitionRegistry;
import org.cloudburstmc.protocol.common.util.OptionalBoolean;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jose4j.jwt.consumer.JwtConsumer;
import org.jose4j.jwt.consumer.JwtConsumerBuilder;
import org.jose4j.jwt.consumer.JwtContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.Color;
import java.net.SocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * CloudburstMC {@link BedrockServerSession} implementation of {@link PlayerConnection},
 * bridging Bedrock protocol packets to Fruitfly's event-driven API and event tree.
 */
public final class BedrockPlayerConnection extends PlayerConnection implements BedrockPacketHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(BedrockPlayerConnection.class);

    private static final JwtConsumer UNVERIFIED_JWT_CONSUMER = new JwtConsumerBuilder().setSkipSignatureVerification().setSkipAllValidators().setDisableRequireSignature().build();

    private static final List<String> TRIM_PATTERNS = List.of(
            "sentry", "vex", "wild", "coast", "dune", "wayfinder", "raiser", "shaper",
            "host", "ward", "silence", "tide", "snout", "rib", "eye", "spire", "flow", "bolt"
    );

    private static final List<TrimMaterial> TRIM_MATERIALS = List.of(
            new TrimMaterial("amethyst", "\u00a7u", "minecraft:amethyst_shard"),
            new TrimMaterial("copper", "\u00a7n", "minecraft:copper_ingot"),
            new TrimMaterial("diamond", "\u00a7s", "minecraft:diamond"),
            new TrimMaterial("emerald", "\u00a7q", "minecraft:emerald"),
            new TrimMaterial("gold", "\u00a7p", "minecraft:gold_ingot"),
            new TrimMaterial("iron", "\u00a7i", "minecraft:iron_ingot"),
            new TrimMaterial("lapis", "\u00a7t", "minecraft:lapis_lazuli"),
            new TrimMaterial("netherite", "\u00a7j", "minecraft:netherite_ingot"),
            new TrimMaterial("quartz", "\u00a7h", "minecraft:quartz"),
            new TrimMaterial("redstone", "\u00a7m", "minecraft:redstone"),
            new TrimMaterial("resin", "\u00a7v", "minecraft:resin_brick")
    );

    private static volatile @Nullable SimpleDefinitionRegistry<ItemDefinition> CACHED_ITEM_REGISTRY;
    private static volatile @Nullable ItemComponentPacket CACHED_ITEM_COMPONENT_PACKET;
    private static volatile @Nullable AvailableEntityIdentifiersPacket CACHED_ENTITY_IDENTIFIERS_PACKET;
    private static volatile @Nullable TrimDataPacket CACHED_TRIM_DATA_PACKET;
    private static volatile @Nullable BiomeDefinitionListPacket CACHED_BIOMES_LEGACY_PACKET;
    private static volatile @Nullable BiomeDefinitionListPacket CACHED_BIOMES_MODERN_PACKET;

    private final BedrockServerSession session;
    private volatile boolean configured = false;
    private volatile boolean spawnStarted = false;
    private volatile @Nullable Instance pendingSpawningInstance;
    private volatile boolean cacheStatusReceived = false;
    private volatile boolean chunkRadiusRequested = false;
    private volatile String loadingScreenState = "none";
    private volatile boolean initialized = false;
    private volatile String lastInboundPacket = "none";

    public BedrockPlayerConnection(@NotNull BedrockServerSession session) {
        this.session = session;
    }

    public @NotNull BedrockServerSession getSession() {
        return session;
    }

    @Override
    public void sendPacket(@NotNull BedrockPacket packet) {
        if (session.isConnected() && isOutboundPacketSupported(packet)) {
            session.sendPacket(packet);
        }
    }

    @Override
    public void sendPacketImmediately(@NotNull BedrockPacket packet) {
        if (session.isConnected() && isOutboundPacketSupported(packet)) {
            session.sendPacketImmediately(packet);
        }
    }

    private boolean isOutboundPacketSupported(@NotNull BedrockPacket packet) {
        BedrockCodec codec = session.getCodec();
        if (codec == null) {
            return false;
        }
        BedrockPacketDefinition<?> definition = codec.getPacketDefinition(packet.getClass());
        if (definition == null) {
            LOGGER.warn("[Network] Skipping unregistered outbound packet {} for Bedrock v{}",
                    packet.getClass().getSimpleName(), codec.getProtocolVersion());
            return false;
        }
        if (definition.getRecipient() == PacketRecipient.SERVER) {
            LOGGER.warn("[Network] Skipping serverbound-only outbound packet {} for Bedrock v{}",
                    packet.getClass().getSimpleName(), codec.getProtocolVersion());
            return false;
        }
        return true;
    }

    @Override
    public void disconnect(@NotNull Component reason) {
        if (session.isConnected()) {
            session.disconnect(reason.toLegacyString());
        }
    }

    @Override
    public boolean isOnline() {
        return session.isConnected();
    }

    @Override
    public @NotNull SocketAddress getRemoteAddress() {
        return session.getSocketAddress();
    }

    @Override
    public PacketSignal handle(RequestNetworkSettingsPacket packet) {
        int protocolVersion = packet.getProtocolVersion();
        BedrockCodec codec = BedrockCodecRegistry.getCodec(protocolVersion);
        if (codec == null) {
            LOGGER.warn("[Auth] Denied {} -> unsupported Bedrock protocol v{} (latest supported: {} / v{})",
                    getRemoteAddress(),
                    protocolVersion,
                    BedrockCodecRegistry.LATEST_CODEC.getMinecraftVersion(),
                    BedrockCodecRegistry.LATEST_CODEC.getProtocolVersion());
            PlayStatusPacket status = new PlayStatusPacket();
            status.setStatus(protocolVersion > BedrockCodecRegistry.LATEST_CODEC.getProtocolVersion()
                    ? PlayStatusPacket.Status.LOGIN_FAILED_SERVER_OLD
                    : PlayStatusPacket.Status.LOGIN_FAILED_CLIENT_OLD);
            sendPacketImmediately(status);
            session.disconnect("Unsupported Bedrock protocol version: " + protocolVersion);
            return PacketSignal.HANDLED;
        }

        session.setCodec(codec);
        session.getPeer().getCodecHelper().setItemDefinitions(getItemDefinitionRegistry());
        session.getPeer().getCodecHelper().setBlockDefinitions(BedrockBlockPalette.toBedrockBlockDefinitionRegistry());
        LOGGER.debug("[Network] Negotiated Bedrock {} (v{}) for {}",
                codec.getMinecraftVersion(), codec.getProtocolVersion(), getRemoteAddress());

        PacketCompressionAlgorithm algorithm = PacketCompressionAlgorithm.ZLIB;
        NetworkSettingsPacket settings = new NetworkSettingsPacket();
        settings.setCompressionAlgorithm(algorithm);
        settings.setCompressionThreshold(MinecraftServer.getCompressionThreshold());
        settings.setSctpRecoveryProfile(NetworkSettingsPacket.SctpRecoveryProfile.FAST);
        sendPacketImmediately(settings);
        if (session.getPeer().getChannel().config().getOption(RakChannelOption.RAK_PROTOCOL_VERSION) != null) {
            session.setCompression(algorithm);
        } else {
            session.getPeer().setCompression(BedrockChannelInitializer.getCompression(algorithm, 11, false));
        }
        return PacketSignal.HANDLED;
    }

    @Override
    public PacketSignal handle(LoginPacket packet) {
        try {
            AuthPayload authPayload = packet.getAuthPayload();
            ChainValidationResult result;
            if (!MinecraftServer.isOnlineMode()) {
                result = extractUnverifiedClaims(authPayload);
            } else {
                result = EncryptionUtils.validatePayload(authPayload);
            }
            if (MinecraftServer.isOnlineMode() && !result.signed()) {
                LOGGER.warn("[Auth] Denied {} -> unauthenticated client while onlineMode=true", getRemoteAddress());
                disconnect(Component.text("Xbox Live authentication is required."));
                return PacketSignal.HANDLED;
            }

            ResolvedIdentity identity = resolveIdentity(result);
            LOGGER.info("[Auth] + {} connected from {} [uuid={}, xuid={}, bedrock={} (v{})]",
                    identity.username(),
                    getRemoteAddress(),
                    identity.uuid(),
                    identity.xuid().isEmpty() ? "offline" : identity.xuid(),
                    session.getCodec().getMinecraftVersion(),
                    session.getCodec().getProtocolVersion());

            Player player = new Player(this, identity.uuid(), identity.username(), identity.xuid(), PlayerSkin.EMPTY);
            PlayerSkinInitEvent skinInitEvent = new PlayerSkinInitEvent(player, player.getSkin());
            EventDispatcher.call(skinInitEvent);
            player.setSkin(skinInitEvent.getSkin());

            MinecraftServer.getConnectionManager().registerPlayer(player);

            PlayStatusPacket loginSuccess = new PlayStatusPacket();
            loginSuccess.setStatus(PlayStatusPacket.Status.LOGIN_SUCCESS);
            sendPacket(loginSuccess);

            ResourcePacksInfoPacket packsInfo = new ResourcePacksInfoPacket();
            packsInfo.setForcedToAccept(false);
            packsInfo.setScriptingEnabled(false);
            packsInfo.setWorldTemplateId(new UUID(0, 0));
            packsInfo.setWorldTemplateVersion("");
            for (ResourcePack pack : MinecraftServer.getResourcePacks()) {
                packsInfo.getResourcePackInfos().add(new ResourcePacksInfoPacket.Entry(
                        pack.uuid(), pack.version(), pack.size(), "", "", "", false, false, false, ""));
            }
            sendPacket(packsInfo);
            return PacketSignal.HANDLED;
        } catch (Throwable t) {
            LOGGER.warn("[Auth] Invalid login payload from {}", getRemoteAddress(), t);
            disconnect(Component.text("Invalid login payload."));
            return PacketSignal.HANDLED;
        }
    }

    @Override
    public PacketSignal handle(ClientCacheStatusPacket packet) {
        this.cacheStatusReceived = true;
        return PacketSignal.HANDLED;
    }

    @Override
    public PacketSignal handle(ResourcePackClientResponsePacket packet) {
        switch (packet.getStatus()) {
            case SEND_PACKS -> {
                for (String rawPackId : packet.getPackIds()) {
                    UUID packUuid = parsePackUuid(rawPackId);
                    ResourcePack pack = packUuid != null ? MinecraftServer.getResourcePack(packUuid) : null;
                    if (pack != null) {
                        ResourcePackDataInfoPacket info = new ResourcePackDataInfoPacket();
                        info.setPackId(pack.uuid());
                        info.setPackVersion(pack.version());
                        info.setMaxChunkSize(ResourcePack.DEFAULT_CHUNK_SIZE);
                        info.setChunkCount(pack.chunkCount(ResourcePack.DEFAULT_CHUNK_SIZE));
                        info.setCompressedPackSize(pack.size());
                        info.setHash(pack.sha256());
                        info.setPremium(false);
                        info.setType(ResourcePackType.RESOURCES);
                        sendPacket(info);
                    }
                }
            }
            case HAVE_ALL_PACKS -> {
                ResourcePackStackPacket stack = new ResourcePackStackPacket();
                stack.setForcedToAccept(false);
                stack.setGameVersion(session.getCodec().getMinecraftVersion());
                for (ResourcePack pack : MinecraftServer.getResourcePacks()) {
                    stack.getResourcePacks().add(new ResourcePackStackPacket.Entry(
                            pack.uuid().toString(), pack.version(), ""));
                }
                sendPacket(stack);
            }
            case COMPLETED -> completeConfiguration();
            case REFUSED -> {
                LOGGER.info("[Network] Client {} declined required resource packs; closing session", getRemoteAddress());
                disconnect(Component.text("Resource packs are required."));
            }
            default -> {}
        }
        return PacketSignal.HANDLED;
    }

    @Override
    public PacketSignal handle(ResourcePackChunkRequestPacket packet) {
        ResourcePack pack = MinecraftServer.getResourcePack(packet.getPackId());
        if (pack != null) {
            byte[] chunkBytes = pack.chunk(packet.getChunkIndex(), ResourcePack.DEFAULT_CHUNK_SIZE);
            ResourcePackChunkDataPacket data = new ResourcePackChunkDataPacket();
            data.setPackId(pack.uuid());
            data.setPackVersion(pack.version());
            data.setChunkIndex(packet.getChunkIndex());
            data.setProgress((long) packet.getChunkIndex() * ResourcePack.DEFAULT_CHUNK_SIZE);
            data.setData(Unpooled.wrappedBuffer(chunkBytes));
            sendPacket(data);
        }
        return PacketSignal.HANDLED;
    }

    private static UUID parsePackUuid(String rawPackId) {
        if (rawPackId == null || rawPackId.isEmpty()) return null;
        int sep = rawPackId.indexOf('_');
        String idPart = sep >= 0 ? rawPackId.substring(0, sep) : rawPackId;
        try {
            return UUID.fromString(idPart);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private void completeConfiguration() {
        Player player = getPlayer();
        if (player == null || configured) return;
        configured = true;

        AsyncPlayerConfigurationEvent configEvent = new AsyncPlayerConfigurationEvent(player, true);
        EventDispatcher.call(configEvent);

        Instance spawningInstance = configEvent.getSpawningInstance();
        if (spawningInstance == null) {
            LOGGER.warn("[World] Disconnecting {} -> no spawning instance assigned", player.getUsername());
            disconnect(Component.text("No spawning instance configured!"));
            return;
        }

        this.pendingSpawningInstance = spawningInstance;
        Pos respawn = player.getRespawnPoint();
        int protocolVersion = session.getCodec().getProtocolVersion();
        if (protocolVersion >= 712) {
            sendPacket(buildJigsawStructureDataPacket());
        }
        if (protocolVersion >= 924) {
            sendPacket(buildVoxelShapesPacket());
        }
        sendStartGame(player, spawningInstance, respawn);
        // Bedrock 1.21.60+ (protocol >= 776) sends item definitions via ItemComponentPacket instead of StartGamePacket.
        // Client answers ItemComponentPacket with RequestChunkRadiusPacket, which triggers finishSpawn().
        sendPacket(buildItemComponentPacket());
    }

    private void finishSpawn(@NotNull Player player, @NotNull Instance spawningInstance) {
        Pos respawn = player.getRespawnPoint();
        sendPacket(buildBiomeDefinitionListPacket(session.getCodec().getProtocolVersion()));
        sendPacket(buildAvailableEntityIdentifiersPacket());
        sendPacket(CreativeRegistry.get().buildCreativeContentPacket());
        sendPacket(MinecraftServer.getRecipeManager().buildCraftingDataPacket());
        sendPacket(buildTrimDataPacket());

        player.setInstance(spawningInstance, respawn)
                .thenCompose(unused -> player.awaitPendingChunks())
                .thenRun(() -> {
                    org.cloudburstmc.protocol.bedrock.packet.SetTimePacket timePacket =
                            new org.cloudburstmc.protocol.bedrock.packet.SetTimePacket();
                    timePacket.setTime((int) spawningInstance.getTime());
                    sendPacket(timePacket);
                    player.sendEntityData();
                    player.sendAttributes();
                    player.sendAbilities();
                    sendAllInventories(player);
                    sendAvailableCommands(player);

                    PlayStatusPacket spawnStatus = new PlayStatusPacket();
                    spawnStatus.setStatus(PlayStatusPacket.Status.PLAYER_SPAWN);
                    sendPacket(spawnStatus);
                    LOGGER.info("[World] -> {} spawned in {} at ({}, {}, {}) [chunks={}]",
                            player.getUsername(),
                            spawningInstance.getDimensionType().name(),
                            String.format(Locale.ROOT, "%.1f", respawn.x()),
                            String.format(Locale.ROOT, "%.1f", respawn.y()),
                            String.format(Locale.ROOT, "%.1f", respawn.z()),
                            player.getLoadedChunkCount());
                }).exceptionally(t -> {
            LOGGER.error("[World] Failed to spawn {} into instance", player.getUsername(), t);
            disconnect(Component.text("Failed to spawn into world."));
            return null;
        });
    }

    private void sendStartGame(@NotNull Player player, @NotNull Instance instance, @NotNull Pos spawn) {
        StartGamePacket startGame = new StartGamePacket();
        startGame.setUniqueEntityId(player.getEntityId());
        startGame.setRuntimeEntityId(player.getEntityId());
        startGame.setPlayerGameType(player.getGameMode().bedrockGameType());
        startGame.setPlayerPosition(Vector3f.from((float) spawn.x(), (float) (spawn.y() + 1.62), (float) spawn.z()));
        startGame.setRotation(Vector2f.from(spawn.pitch(), spawn.yaw()));
        startGame.setSeed(0L);
        startGame.setSpawnBiomeType(SpawnBiomeType.DEFAULT);
        startGame.setCustomBiomeName("plains");
        startGame.setDimensionId(instance.getDimensionType().bedrockDimensionId());
        startGame.setGeneratorId(1);
        startGame.setLevelGameType(instance.getSettings().getDefaultGameMode().bedrockGameType());
        startGame.setDifficulty(instance.getDifficulty().id());
        startGame.setDefaultSpawn(Vector3i.from(spawn.blockX(), spawn.blockY(), spawn.blockZ()));
        startGame.setAchievementsDisabled(true);
        startGame.setDayCycleStopTime(-1);
        startGame.setEduEditionOffers(0);
        startGame.setEduFeaturesEnabled(false);
        startGame.setEducationProductionId("");
        startGame.setRainLevel(instance.isRaining() ? 1.0f : 0.0f);
        startGame.setLightningLevel(instance.isThundering() ? 1.0f : 0.0f);
        startGame.setMultiplayerGame(true);
        startGame.setBroadcastingToLan(true);
        startGame.setXblBroadcastMode(GamePublishSetting.PUBLIC);
        startGame.setPlatformBroadcastMode(GamePublishSetting.PUBLIC);
        startGame.setCommandsEnabled(true);
        startGame.setTexturePacksRequired(false);
        startGame.setDefaultPlayerPermission(PlayerPermission.MEMBER);
        startGame.setServerChunkTickRange(instance.getSettings().getTickRange());
        startGame.setVanillaVersion(session.getCodec().getMinecraftVersion());
        startGame.setLevelId("fruitfly");
        startGame.setLevelName(instance.getSettings().getName());
        startGame.setPremiumWorldTemplateId("00000000-0000-0000-0000-000000000000");
        startGame.setWorldTemplateId(new UUID(0, 0));
        startGame.setAuthoritativeMovementMode(AuthoritativeMovementMode.SERVER);
        startGame.setRewindHistorySize(0);
        startGame.setServerAuthoritativeBlockBreaking(true);
        startGame.setCurrentTick(instance.getWorldAge());
        startGame.setEnchantmentSeed(0);
        startGame.setBlockPalette(new NbtList<>(NbtType.COMPOUND));
        startGame.setItemDefinitions(VanillaItemRegistry.get().toBedrockItemDefinitions());
        startGame.getBlockProperties().addAll(MinecraftServer.getBlockManager().getBedrockBlockProperties());
        startGame.getGamerules().addAll(instance.getSettings().toBedrockGameRules());
        startGame.setMultiplayerCorrelationId(UUID.randomUUID().toString());
        startGame.setInventoriesServerAuthoritative(true);
        startGame.setServerEngine("Fruitfly");
        startGame.setPlayerPropertyData(NbtMap.EMPTY);
        startGame.setEditorWorldType(WorldType.NON_EDITOR);
        startGame.setBlockNetworkIdsHashed(true);
        startGame.setNetworkPermissions(NetworkPermissions.DEFAULT);
        startGame.setChatRestrictionLevel(ChatRestrictionLevel.NONE);
        startGame.setEduSharedUriResource(EduSharedUriResource.EMPTY);
        startGame.setForceExperimentalGameplay(OptionalBoolean.empty());
        startGame.setServerId("");
        startGame.setWorldId("");
        startGame.setScenarioId("");
        startGame.setOwnerId("");
        startGame.setEditorLevelMigrationVersion(EditorLevelMigrationVersion.LEGACY);
        sendPacket(startGame);
    }

    private static @NotNull SimpleDefinitionRegistry<ItemDefinition> getItemDefinitionRegistry() {
        SimpleDefinitionRegistry<ItemDefinition> cached = CACHED_ITEM_REGISTRY;
        if (cached != null) {
            return cached;
        }
        synchronized (BedrockPlayerConnection.class) {
            cached = CACHED_ITEM_REGISTRY;
            if (cached == null) {
                SimpleDefinitionRegistry.Builder<ItemDefinition> builder = SimpleDefinitionRegistry.builder();
                Set<Integer> seenIds = new HashSet<>(2048);
                for (ItemDefinition def : VanillaItemRegistry.get().toBedrockItemDefinitions()) {
                    if (seenIds.add(def.getRuntimeId())) {
                        builder.add(def);
                    }
                }
                cached = builder.build();
                CACHED_ITEM_REGISTRY = cached;
            }
            return cached;
        }
    }

    private static @NotNull org.cloudburstmc.protocol.bedrock.packet.JigsawStructureDataPacket buildJigsawStructureDataPacket() {
        return JigsawStructureCache.PACKET;
    }

    private static final class JigsawStructureCache {
        private static final org.cloudburstmc.protocol.bedrock.packet.JigsawStructureDataPacket PACKET = create();

        private static org.cloudburstmc.protocol.bedrock.packet.JigsawStructureDataPacket create() {
            NbtMap tag = NbtMap.builder()
                    .putList("processors", NbtType.COMPOUND, List.of())
                    .putList("template_pools", NbtType.COMPOUND, List.of())
                    .putList("jigsaws", NbtType.COMPOUND, List.of())
                    .putList("structure_sets", NbtType.COMPOUND, List.of())
                    .build();
            org.cloudburstmc.protocol.bedrock.packet.JigsawStructureDataPacket packet =
                    new org.cloudburstmc.protocol.bedrock.packet.JigsawStructureDataPacket();
            packet.setJigsawStructureDataTag(tag);
            return packet;
        }
    }

    private static @NotNull org.cloudburstmc.protocol.bedrock.packet.VoxelShapesPacket buildVoxelShapesPacket() {
        return VoxelShapesCache.PACKET;
    }

    private static final class VoxelShapesCache {
        private static final org.cloudburstmc.protocol.bedrock.packet.VoxelShapesPacket PACKET = create();

        private static org.cloudburstmc.protocol.bedrock.packet.VoxelShapesPacket create() {
            net.fruitflymc.server.world.VoxelShapeRegistry registry = net.fruitflymc.server.world.VoxelShapeRegistry.get();
            List<org.cloudburstmc.protocol.bedrock.data.SerializableVoxelShape> shapes = new ArrayList<>(registry.shapes().size());
            for (net.fruitflymc.server.world.VoxelShapeRegistry.VoxelShape shape : registry.shapes()) {
                net.fruitflymc.server.world.VoxelShapeRegistry.VoxelCells cells = shape.cells();
                byte[] rawStorage = cells.storage();
                List<Short> storage = new ArrayList<>(rawStorage.length);
                for (byte b : rawStorage) {
                    storage.add((short) (b & 0xFF));
                }
                List<Float> xCoords = toFloatList(shape.xCoordinates());
                List<Float> yCoords = toFloatList(shape.yCoordinates());
                List<Float> zCoords = toFloatList(shape.zCoordinates());
                shapes.add(new org.cloudburstmc.protocol.bedrock.data.SerializableVoxelShape(
                        new org.cloudburstmc.protocol.bedrock.data.SerializableVoxelShape.SerializableCells(
                                (short) (cells.xSize() & 0xFF),
                                (short) (cells.ySize() & 0xFF),
                                (short) (cells.zSize() & 0xFF),
                                storage
                        ),
                        xCoords,
                        yCoords,
                        zCoords
                ));
            }
            org.cloudburstmc.protocol.bedrock.packet.VoxelShapesPacket packet = new org.cloudburstmc.protocol.bedrock.packet.VoxelShapesPacket();
            packet.setShapes(shapes);
            packet.setNameMap(new LinkedHashMap<>(registry.nameMap()));
            packet.setCustomShapeCount(registry.customShapeCount());
            return packet;
        }

        private static List<Float> toFloatList(float[] arr) {
            List<Float> list = new ArrayList<>(arr.length);
            for (float v : arr) {
                list.add(v);
            }
            return list;
        }
    }

    private void sendAllInventories(@NotNull Player player) {
        net.fruitflymc.server.inventory.PlayerInventory inv = player.getInventory();

        List<org.cloudburstmc.protocol.bedrock.data.inventory.ItemData> mainItems = new ArrayList<>(inv.getSize());
        for (int i = 0; i < inv.getSize(); i++) {
            mainItems.add(inv.getItemStack(i).toBedrockItemData());
        }
        sendContainerContent(
                org.cloudburstmc.protocol.bedrock.data.inventory.ContainerId.INVENTORY,
                org.cloudburstmc.protocol.bedrock.data.inventory.ContainerSlotType.INVENTORY,
                mainItems
        );
        sendContainerContent(
                org.cloudburstmc.protocol.bedrock.data.inventory.ContainerId.OFFHAND,
                org.cloudburstmc.protocol.bedrock.data.inventory.ContainerSlotType.OFFHAND,
                List.of(inv.getItemInOffHand().toBedrockItemData())
        );
        sendContainerContent(
                org.cloudburstmc.protocol.bedrock.data.inventory.ContainerId.ARMOR,
                org.cloudburstmc.protocol.bedrock.data.inventory.ContainerSlotType.ARMOR,
                List.of(
                        inv.getHelmet().toBedrockItemData(),
                        inv.getChestplate().toBedrockItemData(),
                        inv.getLeggings().toBedrockItemData(),
                        inv.getBoots().toBedrockItemData()
                )
        );
        sendContainerContent(
                org.cloudburstmc.protocol.bedrock.data.inventory.ContainerId.UI,
                org.cloudburstmc.protocol.bedrock.data.inventory.ContainerSlotType.CURSOR,
                List.of(inv.getCursorItem().toBedrockItemData())
        );
    }

    private void sendContainerContent(
            int containerId,
            @NotNull org.cloudburstmc.protocol.bedrock.data.inventory.ContainerSlotType slotType,
            @NotNull List<org.cloudburstmc.protocol.bedrock.data.inventory.ItemData> contents
    ) {
        org.cloudburstmc.protocol.bedrock.packet.InventoryContentPacket packet = new org.cloudburstmc.protocol.bedrock.packet.InventoryContentPacket();
        packet.setContainerId(containerId);
        packet.setContents(contents);
        packet.setContainerNameData(new org.cloudburstmc.protocol.bedrock.data.inventory.FullContainerName(slotType, null));
        packet.setStorageItem(org.cloudburstmc.protocol.bedrock.data.inventory.ItemData.AIR);
        sendPacket(packet);
    }

    private static @NotNull ItemComponentPacket buildItemComponentPacket() {
        ItemComponentPacket cached = CACHED_ITEM_COMPONENT_PACKET;
        if (cached != null) return cached;
        ItemComponentPacket packet = new ItemComponentPacket();
        packet.getItems().addAll(VanillaItemRegistry.get().toBedrockItemDefinitions());
        CACHED_ITEM_COMPONENT_PACKET = packet;
        return packet;
    }

    private static @NotNull BiomeDefinitionListPacket buildBiomeDefinitionListPacket(int protocolVersion) {
        if (protocolVersion < 800) {
            BiomeDefinitionListPacket cached = CACHED_BIOMES_LEGACY_PACKET;
            if (cached != null) return cached;
            BiomeDefinitionListPacket packet = new BiomeDefinitionListPacket();
            var rootBuilder = NbtMap.builder();
            for (Biome biome : Biome.values()) {
                String key = stripMinecraftNamespace(biome.name());
                rootBuilder.putCompound(key, NbtMap.builder().putFloat("temperature", biome.temperature()).putFloat("downfall", biome.downfall()).putFloat("depth", 0.125f).putFloat("scale", 0.05f).putBoolean("rain", biome.canRain()).build());
            }
            packet.setDefinitions(rootBuilder.build());
            CACHED_BIOMES_LEGACY_PACKET = packet;
            return packet;
        }

        BiomeDefinitionListPacket cached = CACHED_BIOMES_MODERN_PACKET;
        if (cached != null) return cached;
        BiomeDefinitionListPacket packet = new BiomeDefinitionListPacket();
        Map<String, BiomeDefinitionData> definitions = new LinkedHashMap<>();
        List<Biome> sortedBiomes = new ArrayList<>(Biome.values());
        sortedBiomes.sort(Comparator.comparingInt(Biome::id));
        for (Biome biome : sortedBiomes) {
            String key = stripMinecraftNamespace(biome.name());
            definitions.put(key, new BiomeDefinitionData(
                    null,
                    biome.temperature(),
                    biome.downfall(),
                    0.0f,
                    0.0f,
                    0.0f,
                    0.0f,
                    0.0f,
                    0.125f,
                    0.05f,
                    new Color(0x44, 0xAF, 0xF5, 0xA5),
                    biome.canRain(),
                    List.of(),
                    null
            ));
        }
        packet.setBiomes(new BiomeDefinitions(definitions));
        CACHED_BIOMES_MODERN_PACKET = packet;
        return packet;
    }

    private static @NotNull AvailableEntityIdentifiersPacket buildAvailableEntityIdentifiersPacket() {
        AvailableEntityIdentifiersPacket cached = CACHED_ENTITY_IDENTIFIERS_PACKET;
        if (cached != null) return cached;
        List<NbtMap> idList = new ArrayList<>();
        for (EntityType type : EntityType.values()) {
            idList.add(NbtMap.builder().putString("id", type.name()).putString("bid", "").putBoolean("hasspawnegg", false).putBoolean("summonable", type != EntityType.PLAYER).putBoolean("experimental", false).build());
        }
        AvailableEntityIdentifiersPacket packet = new AvailableEntityIdentifiersPacket();
        packet.setIdentifiers(NbtMap.builder().putList("idlist", NbtType.COMPOUND, idList).build());
        CACHED_ENTITY_IDENTIFIERS_PACKET = packet;
        return packet;
    }

    private static @NotNull TrimDataPacket buildTrimDataPacket() {
        TrimDataPacket cached = CACHED_TRIM_DATA_PACKET;
        if (cached != null) return cached;
        TrimDataPacket packet = new TrimDataPacket();
        for (String pattern : TRIM_PATTERNS) {
            packet.getPatterns().add(new TrimPattern(
                    "minecraft:" + pattern + "_armor_trim_smithing_template",
                    pattern
            ));
        }
        packet.getMaterials().addAll(TRIM_MATERIALS);
        CACHED_TRIM_DATA_PACKET = packet;
        return packet;
    }

    private static @NotNull String stripMinecraftNamespace(@NotNull String name) {
        return name.startsWith("minecraft:") ? name.substring("minecraft:".length()) : name;
    }

    private record ResolvedIdentity(@NotNull String username, @NotNull UUID uuid, @NotNull String xuid) {
    }

    private static @NotNull ChainValidationResult extractUnverifiedClaims(@Nullable AuthPayload payload) throws Exception {
        if (payload instanceof TokenPayload tp) {
            JwtContext ctx = UNVERIFIED_JWT_CONSUMER.process(tp.getToken());
            return new ChainValidationResult(false, ctx);
        }
        if (payload instanceof CertificateChainPayload cp) {
            List<String> chain = cp.getChain();
            if (chain == null || chain.isEmpty()) {
                throw new IllegalStateException("Certificate chain is empty");
            }
            Map<String, Object> chosen = null;
            for (int i = chain.size() - 1; i >= 0; i--) {
                JwtContext ctx = UNVERIFIED_JWT_CONSUMER.process(chain.get(i));
                Map<String, Object> map = ctx.getJwtClaims().getClaimsMap();
                chosen = map;
                if (map.containsKey("extraData")) {
                    break;
                }
            }
            return new ChainValidationResult(false, chosen != null ? chosen : Map.of());
        }
        throw new IllegalArgumentException("Unsupported AuthPayload: " + (payload != null ? payload.getClass().getName() : "null"));
    }

    private static @NotNull ResolvedIdentity resolveIdentity(@NotNull ChainValidationResult result) {
        String username = null;
        UUID uuid = null;
        String xuid = null;

        try {
            ChainValidationResult.IdentityClaims claims = result.identityClaims();
            if (claims != null && claims.extraData != null) {
                username = claims.extraData.displayName;
                uuid = claims.extraData.identity;
                xuid = claims.extraData.xuid;
            }
        } catch (IllegalStateException ignored) {
            // Fall through to raw map extraction when modern/partial JWT fields differ.
        }

        Map<String, Object> raw = result.rawIdentityClaims();
        if (raw != null) {
            if (username == null || username.isBlank()) {
                Object xname = raw.get("xname");
                if (xname instanceof String s && !s.isBlank()) {
                    username = s;
                }
            }
            if (xuid == null || xuid.isBlank()) {
                Object xid = raw.get("xid");
                if (xid instanceof String s && !s.isBlank()) {
                    xuid = s;
                }
            }
            if (username == null || username.isBlank() || uuid == null || xuid == null) {
                Object extra = raw.get("extraData");
                if (extra instanceof Map<?, ?> extraMap) {
                    if ((username == null || username.isBlank()) && extraMap.get("displayName") instanceof String s) {
                        username = s;
                    }
                    if (xuid == null && extraMap.get("XUID") instanceof String s) {
                        xuid = s;
                    } else if (xuid == null && extraMap.get("xuid") instanceof String s) {
                        xuid = s;
                    }
                    if (uuid == null && extraMap.get("identity") instanceof String s) {
                        try {
                            uuid = UUID.fromString(s);
                        } catch (IllegalArgumentException ignored) {
                        }
                    }
                }
            }
        }

        if (username == null || username.isBlank()) {
            username = "Player";
        }
        if (xuid == null) {
            xuid = "";
        }
        if (uuid == null) {
            String seed = !xuid.isEmpty() ? ("pocket-auth-1-xuid:" + xuid) : username;
            uuid = UUID.nameUUIDFromBytes(seed.getBytes(StandardCharsets.UTF_8));
        }
        return new ResolvedIdentity(username, uuid, xuid);
    }

    private void sendAvailableCommands(@NotNull Player player) {
        AvailableCommandsPacket packet = new AvailableCommandsPacket();
        for (Command cmd : MinecraftServer.getCommandManager().getCommands()) {
            List<CommandOverloadData> overloads = new ArrayList<>();
            for (Command.Syntax syntax : cmd.getSyntaxes()) {
                CommandParamData[] params = new CommandParamData[syntax.arguments().size()];
                for (int i = 0; i < syntax.arguments().size(); i++) {
                    CommandParamData p = new CommandParamData();
                    p.setName(syntax.arguments().get(i).getId());
                    p.setOptional(false);
                    p.setType(CommandParam.STRING);
                    params[i] = p;
                }
                overloads.add(new CommandOverloadData(false, params));
            }
            if (overloads.isEmpty()) {
                overloads.add(new CommandOverloadData(false, new CommandParamData[0]));
            }
            CommandEnumData aliasEnum = null;
            if (cmd.getAliases().length > 0) {
                Map<String, Set<org.cloudburstmc.protocol.bedrock.data.command.CommandEnumConstraint>> aliasMap = new LinkedHashMap<>();
                aliasMap.put(cmd.getName(), Set.of());
                for (String alias : cmd.getAliases()) {
                    aliasMap.put(alias, Set.of());
                }
                aliasEnum = new CommandEnumData(cmd.getName() + "Aliases", aliasMap, false);
            }
            packet.getCommands().add(new CommandData(
                    cmd.getName(),
                    cmd.getDescription(),
                    Set.of(),
                    CommandPermission.ANY,
                    aliasEnum,
                    List.of(),
                    overloads.toArray(CommandOverloadData[]::new)
            ));
        }
        sendPacket(packet);
    }

    @Override
    public PacketSignal handle(PlayerAuthInputPacket packet) {
        Player player = getPlayer();
        if (player == null) return PacketSignal.HANDLED;

        Vector3f pos = packet.getPosition();
        Vector3f rot = packet.getRotation();
        Pos previous = player.getPosition();
        Pos newPos = new Pos(pos.getX(), pos.getY() - 1.62, pos.getZ(), rot.getY(), rot.getX());
        if (!newPos.equals(previous)) {
            PlayerMoveEvent moveEvent = new PlayerMoveEvent(player, newPos, true);
            EventDispatcher.call(moveEvent);
            if (!moveEvent.isCancelled()) {
                Pos accepted = moveEvent.getNewPosition();
                player.refreshPosition(accepted);
                boolean ground = packet.getInputData().contains(PlayerAuthInputData.VERTICAL_COLLISION)
                        || packet.getDelta().getY() == 0.0f;
                player.applyMovementPhysics(previous, accepted, ground);
                Instance inst = player.getInstance();
                if (inst != null) {
                    player.refreshVisibleChunks(inst);
                }
            }
        }
        return PacketSignal.HANDLED;
    }

    @Override
    public PacketSignal handle(TextPacket packet) {
        Player player = getPlayer();
        if (player == null || packet.getType() != TextPacket.Type.CHAT) return PacketSignal.HANDLED;
        dispatchChatMessage(player, packet.getMessage());
        return PacketSignal.HANDLED;
    }

    @Override
    public PacketSignal handle(ChatPacket packet) {
        Player player = getPlayer();
        if (player == null || packet.getSignedChat() == null) return PacketSignal.HANDLED;
        ChatPacket.SignedChat signed = packet.getSignedChat();
        String message = signed.getRedactedText() != null && !signed.getRedactedText().isEmpty()
                ? signed.getRedactedText()
                : signed.getScanText();
        if (message != null && !message.isEmpty()) {
            dispatchChatMessage(player, message);
        }
        return PacketSignal.HANDLED;
    }

    private void dispatchChatMessage(@NotNull Player player, @NotNull String rawMessage) {
        PlayerChatEvent chatEvent = new PlayerChatEvent(
                player,
                MinecraftServer.getConnectionManager().getOnlinePlayers(),
                rawMessage
        );
        EventDispatcher.call(chatEvent);
        if (!chatEvent.isCancelled()) {
            Component formatted = chatEvent.getFormattedMessage().apply(chatEvent);
            for (Player recipient : chatEvent.getRecipients()) {
                recipient.sendMessage(formatted);
            }
        }
    }

    @Override
    public PacketSignal handle(CommandRequestPacket packet) {
        Player player = getPlayer();
        if (player == null) return PacketSignal.HANDLED;

        PlayerCommandEvent event = new PlayerCommandEvent(player, packet.getCommand());
        EventDispatcher.call(event);
        if (!event.isCancelled()) {
            MinecraftServer.getCommandManager().execute(player, event.getCommand());
        }
        return PacketSignal.HANDLED;
    }

    @Override
    public PacketSignal handle(PlayerActionPacket packet) {
        Player player = getPlayer();
        if (player == null) return PacketSignal.HANDLED;

        switch (packet.getAction()) {
            case START_SNEAK -> {
                player.setSneaking(true);
                EventDispatcher.call(new PlayerStartSneakingEvent(player));
            }
            case STOP_SNEAK -> {
                player.setSneaking(false);
                EventDispatcher.call(new PlayerStopSneakingEvent(player));
            }
            case START_SPRINT -> {
                player.setSprinting(true);
                EventDispatcher.call(new PlayerStartSprintingEvent(player));
            }
            case STOP_SPRINT -> {
                player.setSprinting(false);
                EventDispatcher.call(new PlayerStopSprintingEvent(player));
            }
            case STOP_BREAK, DIMENSION_CHANGE_REQUEST_OR_CREATIVE_DESTROY_BLOCK -> {
                Instance inst = player.getInstance();
                if (inst != null) {
                    Vector3i bp = packet.getBlockPosition();
                    Vec blockPos = new Vec(bp.getX(), bp.getY(), bp.getZ());
                    Block current = inst.getBlock(blockPos);
                    PlayerBlockBreakEvent breakEvent = new PlayerBlockBreakEvent(player, current, blockPos);
                    EventDispatcher.call(breakEvent);
                    if (!breakEvent.isCancelled()) {
                        inst.setBlock(blockPos, breakEvent.getResultBlock());
                    }
                }
            }
            default -> {}
        }
        return PacketSignal.HANDLED;
    }

    @Override
    public PacketSignal handle(InventoryTransactionPacket packet) {
        Player player = getPlayer();
        Instance inst = player != null ? player.getInstance() : null;
        if (player == null || inst == null) return PacketSignal.HANDLED;

        if (packet.getTransactionType() == InventoryTransactionType.ITEM_USE) {
            Vector3i bp = packet.getBlockPosition();
            if (packet.getActionType() == 0 && bp != null) {
                BlockFace face = BlockFace.fromBedrockFace(packet.getBlockFace());
                Vec clicked = new Vec(bp.getX(), bp.getY(), bp.getZ());
                Block targetBlock = inst.getBlock(clicked);

                PlayerBlockInteractEvent interactEvent = new PlayerBlockInteractEvent(player, targetBlock, clicked, face);
                EventDispatcher.call(interactEvent);
                if (!interactEvent.isCancelled()) {
                    if (!handleInteractiveBlock(player, inst, targetBlock, clicked)) {
                        ItemStack inHand = player.getItemInMainHand();
                        if (!handleBlockItemUse(player, inst, inHand, clicked, face)) {
                            if (inHand.material().isBlock() && inHand.material().block() != null) {
                                Vec placePos = clicked.add(face.toVec());
                                PlayerBlockPlaceEvent placeEvent = new PlayerBlockPlaceEvent(
                                        player,
                                        inHand.material().block(),
                                        face,
                                        placePos
                                );
                                EventDispatcher.call(placeEvent);
                                if (!placeEvent.isCancelled()) {
                                    inst.setBlock(placePos, placeEvent.getBlock());
                                }
                            }
                        }
                    }
                }
            } else if (packet.getActionType() == 1) {
                ItemStack inHand = player.getItemInMainHand();
                PlayerUseItemEvent useEvent = new PlayerUseItemEvent(player, inHand);
                EventDispatcher.call(useEvent);
                if (!useEvent.isCancelled()) {
                    handleAirItemUse(player, inst, inHand);
                }
            }
        } else if (packet.getTransactionType() == InventoryTransactionType.ITEM_USE_ON_ENTITY
                && packet.getActionType() == 1) {
            long targetId = packet.getRuntimeEntityId();
            for (Entity entity : inst.getEntities()) {
                if (entity.getEntityId() == targetId && entity instanceof LivingEntity target && target != player) {
                    ItemStack weapon = player.getItemInMainHand();
                    double dmg = Tool.fromStack(weapon).attackDamage();
                    int sharpness = weapon.enchantmentLevel(EnchantmentType.SHARPNESS);
                    if (sharpness > 0) {
                        dmg += 1.25 * sharpness;
                    }
                    target.damage(DamageType.ENTITY_ATTACK, (float) dmg);
                    break;
                }
            }
        }
        return PacketSignal.HANDLED;
    }

    @Override
    public PacketSignal handle(RequestChunkRadiusPacket packet) {
        Player player = getPlayer();
        if (player == null) return PacketSignal.HANDLED;
        this.chunkRadiusRequested = true;
        int radius = Math.max(2, Math.min(8, packet.getRadius()));
        player.setViewDistance(radius);
        ChunkRadiusUpdatedPacket updated = new ChunkRadiusUpdatedPacket();
        updated.setRadius(radius);
        sendPacket(updated);

        Instance spawning = this.pendingSpawningInstance;
        if (!this.spawnStarted && spawning != null) {
            this.spawnStarted = true;
            finishSpawn(player, spawning);
            return PacketSignal.HANDLED;
        }

        Instance inst = player.getInstance();
        if (inst != null) {
            player.refreshVisibleChunks(inst);
        }
        return PacketSignal.HANDLED;
    }

    @Override
    public PacketSignal handle(RequestAbilityPacket packet) {
        Player player = getPlayer();
        if (player == null) return PacketSignal.HANDLED;
        if (packet.getAbility() == Ability.FLYING) {
            player.setFlying(packet.isBoolValue());
        }
        return PacketSignal.HANDLED;
    }

    @Override
    public PacketSignal handle(EmotePacket packet) {
        Player player = getPlayer();
        Instance inst = player != null ? player.getInstance() : null;
        if (player == null || inst == null) return PacketSignal.HANDLED;

        EmotePacket broadcast = new EmotePacket();
        broadcast.setRuntimeEntityId(player.getEntityId());
        broadcast.setEmoteId(packet.getEmoteId());
        broadcast.setXuid(player.getXuid());
        broadcast.setPlatformId(packet.getPlatformId() != null ? packet.getPlatformId() : "");
        broadcast.setEmoteDuration(packet.getEmoteDuration());
        broadcast.getFlags().addAll(packet.getFlags());
        for (Player other : inst.getPlayers()) {
            if (other != player) {
                other.sendPacket(broadcast);
            }
        }
        return PacketSignal.HANDLED;
    }

    @Override
    public PacketSignal handle(AnimatePacket packet) {
        Player player = getPlayer();
        Instance inst = player != null ? player.getInstance() : null;
        if (player == null || inst == null) return PacketSignal.HANDLED;

        AnimatePacket broadcast = new AnimatePacket();
        broadcast.setRuntimeEntityId(player.getEntityId());
        broadcast.setAction(packet.getAction());
        broadcast.setRowingTime(packet.getRowingTime());
        broadcast.setData(packet.getData());
        broadcast.setSwingSource(packet.getSwingSource());
        broadcast.setHand(packet.getHand());
        for (Player other : inst.getPlayers()) {
            if (other != player) {
                other.sendPacket(broadcast);
            }
        }
        return PacketSignal.HANDLED;
    }

    @Override
    public PacketSignal handle(SetLocalPlayerAsInitializedPacket packet) {
        Player player = getPlayer();
        if (player == null) return PacketSignal.HANDLED;
        if (!this.initialized) {
            this.initialized = true;
            LOGGER.info("[World] <- {} client initialized (chunkRadius={})",
                    player.getUsername(), player.getViewDistance());
        }
        player.sendAbilities();
        Instance inst = player.getInstance();
        if (inst != null) {
            player.refreshVisibleChunks(inst);
        }
        return PacketSignal.HANDLED;
    }

    @Override
    public PacketSignal handlePacket(BedrockPacket packet) {
        this.lastInboundPacket = packet.getClass().getSimpleName();
        PacketSignal signal = BedrockPacketHandler.super.handlePacket(packet);
        if (signal == PacketSignal.UNHANDLED) {
            Player player = getPlayer();
            String actor = player != null ? player.getUsername() : String.valueOf(session.getSocketAddress());
            LOGGER.warn("[Network] Unhandled client packet {} from {}", packet.getPacketType(), actor);
        }
        return signal;
    }

    @Override
    public PacketSignal handle(org.cloudburstmc.protocol.bedrock.packet.DisconnectPacket packet) {
        Player player = getPlayer();
        String actor = player != null ? player.getUsername() : String.valueOf(getRemoteAddress());
        LOGGER.warn("[Network] Client DisconnectPacket from {} [skipped={}, reason={}]",
                actor, packet.isMessageSkipped(), packet.getKickMessage(String.class));
        return PacketSignal.HANDLED;
    }

    @Override
    public PacketSignal handle(org.cloudburstmc.protocol.bedrock.packet.PacketViolationWarningPacket packet) {
        Player player = getPlayer();
        String actor = player != null ? player.getUsername() : String.valueOf(session.getSocketAddress());
        org.cloudburstmc.protocol.bedrock.codec.BedrockPacketDefinition<?> def =
                session.getCodec().getPacketDefinition(packet.getPacketCauseId());
        String packetName = def != null ? def.getFactory().get().getClass().getSimpleName() : "unknown";
        LOGGER.error("[Network] Client packet violation from {} [type={}, severity={}, causeId={} ({})]: {}",
                actor, packet.getType(), packet.getSeverity(), packet.getPacketCauseId(), packetName, packet.getContext());
        return PacketSignal.HANDLED;
    }

    @Override
    public PacketSignal handle(ServerboundDiagnosticsPacket packet) {
        return PacketSignal.HANDLED;
    }

    @Override
    public PacketSignal handle(EmoteListPacket packet) {
        return PacketSignal.HANDLED;
    }

    @Override
    public PacketSignal handle(ServerboundCursorItemDragPacket packet) {
        return PacketSignal.HANDLED;
    }

    @Override
    public PacketSignal handle(PlayerToggleArmorVisibilityRequestPacket packet) {
        return PacketSignal.HANDLED;
    }

    @Override
    public PacketSignal handle(ServerboundDataDrivenScreenClosedPacket packet) {
        return PacketSignal.HANDLED;
    }

    @Override
    public PacketSignal handle(ServerboundPackSettingChangePacket packet) {
        return PacketSignal.HANDLED;
    }

    @Override
    public PacketSignal handle(ServerboundDataStorePacket packet) {
        return PacketSignal.HANDLED;
    }

    @Override
    public PacketSignal handle(SetPlayerInventoryOptionsPacket packet) {
        return PacketSignal.HANDLED;
    }

    @Override
    public PacketSignal handle(NetworkStackLatencyPacket packet) {
        return PacketSignal.HANDLED;
    }

    @Override
    public PacketSignal handle(MovePlayerPacket packet) {
        return PacketSignal.HANDLED;
    }

    @Override
    public PacketSignal handle(ServerSettingsRequestPacket packet) {
        return PacketSignal.HANDLED;
    }

    @Override
    public PacketSignal handle(BlockPickRequestPacket packet) {
        Player player = getPlayer();
        Instance inst = player != null ? player.getInstance() : null;
        if (player == null || inst == null || player.getGameMode() != GameMode.CREATIVE) {
            return PacketSignal.HANDLED;
        }
        Vector3i bp = packet.getBlockPosition();
        if (bp == null) return PacketSignal.HANDLED;
        Block block = inst.getBlock(bp.getX(), bp.getY(), bp.getZ());
        if (block.isAir()) return PacketSignal.HANDLED;

        int slot = Math.max(0, Math.min(8, packet.getHotbarSlot()));
        Material mat = Material.fromNamespaceIdOrRegister(block.name());
        if (!mat.isAir()) {
            player.getInventory().setItemStack(slot, ItemStack.of(mat));
        }
        return PacketSignal.HANDLED;
    }

    @Override
    public PacketSignal handle(BookEditPacket packet) {
        Player player = getPlayer();
        if (player == null) return PacketSignal.HANDLED;
        int slot = packet.getInventorySlot();
        if (slot < 0 || slot >= player.getInventory().getSize()) {
            return PacketSignal.HANDLED;
        }
        ItemStack stack = player.getInventory().getItemStack(slot);
        if (stack.isAir() || !"minecraft:writable_book".equals(stack.material().name())) {
            return PacketSignal.HANDLED;
        }

        String[] existing = stack.getTag(ItemStack.TAG_BOOK_PAGES);
        List<String> pages = existing != null ? new ArrayList<>(Arrays.asList(existing)) : new ArrayList<>();
        int page = packet.getPageNumber();
        switch (packet.getAction()) {
            case REPLACE_PAGE -> {
                if (page >= 0 && page < 100) {
                    while (pages.size() <= page) pages.add("");
                    pages.set(page, packet.getText() != null ? packet.getText() : "");
                    player.getInventory().setItemStack(slot, stack.withTag(ItemStack.TAG_BOOK_PAGES, pages.toArray(String[]::new)));
                }
            }
            case ADD_PAGE -> {
                if (page >= 0 && pages.size() < 100) {
                    int idx = Math.min(page, pages.size());
                    pages.add(idx, packet.getText() != null ? packet.getText() : "");
                    player.getInventory().setItemStack(slot, stack.withTag(ItemStack.TAG_BOOK_PAGES, pages.toArray(String[]::new)));
                }
            }
            case DELETE_PAGE -> {
                if (page >= 0 && page < pages.size()) {
                    pages.remove(page);
                    player.getInventory().setItemStack(slot, stack.withTag(ItemStack.TAG_BOOK_PAGES, pages.toArray(String[]::new)));
                }
            }
            case SWAP_PAGES -> {
                int secondary = packet.getSecondaryPageNumber();
                if (page >= 0 && page < pages.size() && secondary >= 0 && secondary < pages.size()) {
                    Collections.swap(pages, page, secondary);
                    player.getInventory().setItemStack(slot, stack.withTag(ItemStack.TAG_BOOK_PAGES, pages.toArray(String[]::new)));
                }
            }
            case SIGN_BOOK -> {
                String title = packet.getTitle() != null ? packet.getTitle() : "";
                String author = packet.getAuthor() != null && !packet.getAuthor().isEmpty()
                        ? packet.getAuthor()
                        : player.getUsername();
                ItemStack signed = ItemStack.builder(Material.fromNamespaceIdOrRegister("minecraft:written_book")).amount(stack.amount()).set(ItemStack.TAG_BOOK_TITLE, title).set(ItemStack.TAG_BOOK_AUTHOR, author).set(ItemStack.TAG_BOOK_GENERATION, WrittenBookGeneration.ORIGINAL.id()).set(ItemStack.TAG_BOOK_PAGES, pages.toArray(String[]::new)).build();
                player.getInventory().setItemStack(slot, signed);
            }
        }
        return PacketSignal.HANDLED;
    }

    @Override
    public PacketSignal handle(MobEquipmentPacket packet) {
        Player player = getPlayer();
        if (player == null) return PacketSignal.HANDLED;
        byte slot = (byte) Math.max(0, Math.min(8, packet.getHotbarSlot()));
        PlayerChangeHeldSlotEvent event = new PlayerChangeHeldSlotEvent(player, slot);
        EventDispatcher.call(event);
        if (!event.isCancelled()) {
            player.setHeldSlot(event.getSlot());
        }
        return PacketSignal.HANDLED;
    }

    @Override
    public PacketSignal handle(ModalFormResponsePacket packet) {
        Player player = getPlayer();
        if (player == null) return PacketSignal.HANDLED;
        int formId = packet.getFormId();
        Form form = player.takePendingForm(formId);
        String raw = packet.getFormData();
        EventDispatcher.call(new PlayerFormResponseEvent(player, formId, form, raw));
        if (form != null) {
            form.handleResponse(player, raw);
        }
        return PacketSignal.HANDLED;
    }

    @Override
    public PacketSignal handle(NpcRequestPacket packet) {
        Player player = getPlayer();
        if (player == null) return PacketSignal.HANDLED;
        Dialogue dialogue = player.getActiveDialogue();
        if (dialogue != null) {
            switch (packet.getRequestType()) {
                case EXECUTE_COMMAND_ACTION, SET_ACTION -> dialogue.submit(player, packet.getActionType());
                case EXECUTE_CLOSING_COMMANDS -> {
                    dialogue.close(player);
                    player.clearActiveDialogueState();
                }
                default -> {}
            }
        }
        return PacketSignal.HANDLED;
    }

    @Override
    public PacketSignal handle(ContainerClosePacket packet) {
        Player player = getPlayer();
        if (player == null) return PacketSignal.HANDLED;
        player.closeInventory();
        ContainerClosePacket ack = new ContainerClosePacket();
        ack.setId(packet.getId());
        ack.setServerInitiated(false);
        ack.setType(packet.getType());
        sendPacket(ack);
        return PacketSignal.HANDLED;
    }

    @Override
    public PacketSignal handle(RespawnPacket packet) {
        Player player = getPlayer();
        if (player == null) return PacketSignal.HANDLED;
        if (packet.getState() == RespawnPacket.State.CLIENT_READY) {
            Pos spawn = player.getRespawnPoint();
            RespawnPacket ready = new RespawnPacket();
            ready.setRuntimeEntityId(player.getEntityId());
            ready.setPosition(Vector3f.from((float) spawn.x(), (float) (spawn.y() + 1.62), (float) spawn.z()));
            ready.setState(RespawnPacket.State.SERVER_READY);
            sendPacket(ready);
            player.respawn();
        }
        return PacketSignal.HANDLED;
    }

    @Override
    public PacketSignal handle(InteractPacket packet) {
        Player player = getPlayer();
        if (player == null) return PacketSignal.HANDLED;
        if (packet.getAction() == InteractPacket.Action.OPEN_INVENTORY) {
            ContainerOpenPacket open = new ContainerOpenPacket();
            open.setId((byte) 0);
            open.setType(ContainerType.INVENTORY);
            open.setBlockPosition(Vector3i.from(
                    player.getPosition().blockX(),
                    player.getPosition().blockY(),
                    player.getPosition().blockZ()
            ));
            open.setUniqueEntityId(player.getEntityId());
            sendPacket(open);
        }
        return PacketSignal.HANDLED;
    }

    @Override
    public PacketSignal handle(PlayerSkinPacket packet) {
        Player player = getPlayer();
        if (player == null || packet.getSkin() == null) return PacketSignal.HANDLED;
        var s = packet.getSkin();
        byte[] data = s.getSkinData() != null ? s.getSkinData().getImage() : new byte[0];
        int w = s.getSkinData() != null ? s.getSkinData().getWidth() : 64;
        int h = s.getSkinData() != null ? s.getSkinData().getHeight() : 64;
        boolean slim = s.getGeometryData() != null && s.getGeometryData().contains("geometry.humanoid.customSlim");
        player.setSkin(new PlayerSkin(
                s.getSkinId() != null ? s.getSkinId() : "Custom",
                w,
                h,
                data,
                s.getGeometryName() != null ? s.getGeometryName() : "",
                s.getGeometryData() != null ? s.getGeometryData() : "",
                slim
        ));
        for (Player viewer : player.getViewers()) {
            viewer.sendPacket(packet);
        }
        return PacketSignal.HANDLED;
    }

    @Override
    public PacketSignal handle(BlockEntityDataPacket packet) {
        Player player = getPlayer();
        Instance inst = player != null ? player.getInstance() : null;
        if (player == null || inst == null || packet.getBlockPosition() == null || packet.getData() == null) {
            return PacketSignal.HANDLED;
        }
        Vector3i bp = packet.getBlockPosition();
        Block current = inst.getBlock(bp.getX(), bp.getY(), bp.getZ());
        if (current.name().endsWith("_sign")) {
            BlockEntityDataPacket update = new BlockEntityDataPacket();
            update.setBlockPosition(bp);
            update.setData(packet.getData());
            inst.broadcastPacket(update);
        }
        return PacketSignal.HANDLED;
    }

    @Override
    public PacketSignal handle(ServerboundLoadingScreenPacket packet) {
        this.loadingScreenState = packet.getType() + ":" + packet.getLoadingScreenId();
        return PacketSignal.HANDLED;
    }

    @Override
    public PacketSignal handle(ClientCacheBlobStatusPacket packet) {
        return PacketSignal.HANDLED;
    }

    @Override
    public PacketSignal handle(ItemStackRequestPacket packet) {
        Player player = getPlayer();
        if (player == null) return PacketSignal.HANDLED;

        ItemStackResponsePacket responsePacket = new ItemStackResponsePacket();
        PlayerInventory inv = player.getInventory();
        ItemStack creativeOutput = ItemStack.AIR;

        for (ItemStackRequest req : packet.getRequests()) {
            List<ItemStackResponseContainer> containers = new ArrayList<>();
            boolean ok = true;

            for (ItemStackRequestAction action : req.getActions()) {
                switch (action) {
                    case CraftCreativeAction creative -> {
                        if (player.getGameMode() != GameMode.CREATIVE) {
                            ok = false;
                            break;
                        }
                        int idx = creative.getCreativeItemNetworkId() - 1;
                        List<CreativeRegistry.CreativeItem> items = CreativeRegistry.get().items();
                        if (idx < 0 || idx >= items.size()) {
                            ok = false;
                            break;
                        }
                        ItemStack proto = items.get(idx).stack();
                        int crafts = Math.max(1, creative.getNumberOfRequestedCrafts());
                        int count = Math.min(proto.material().maxStackSize(), proto.amount() * crafts);
                        creativeOutput = proto.withAmount(count);
                    }
                    case TakeAction take -> {
                        creativeOutput = executeTransfer(inv, creativeOutput, take.getSource(), take.getDestination(), take.getCount(), containers);
                        if (creativeOutput == null) {
                            creativeOutput = ItemStack.AIR;
                            ok = false;
                        }
                    }
                    case PlaceAction place -> {
                        creativeOutput = executeTransfer(inv, creativeOutput, place.getSource(), place.getDestination(), place.getCount(), containers);
                        if (creativeOutput == null) {
                            creativeOutput = ItemStack.AIR;
                            ok = false;
                        }
                    }
                    case SwapAction swap -> {
                        ItemStack src = readSlot(inv, creativeOutput, swap.getSource());
                        ItemStack dst = readSlot(inv, creativeOutput, swap.getDestination());
                        writeSlot(inv, swap.getSource(), dst);
                        writeSlot(inv, swap.getDestination(), src);
                        addSlotResponse(containers, swap.getSource(), dst);
                        addSlotResponse(containers, swap.getDestination(), src);
                    }
                    case DropAction drop -> {
                        ItemStack src = readSlot(inv, creativeOutput, drop.getSource());
                        int count = Math.min(drop.getCount(), src.amount());
                        if (count <= 0) {
                            ok = false;
                            break;
                        }
                        ItemStack dropped = src.withAmount(count);
                        ItemStack remaining = src.amount() > count ? src.withAmount(src.amount() - count) : ItemStack.AIR;
                        writeSlot(inv, drop.getSource(), remaining);
                        addSlotResponse(containers, drop.getSource(), remaining);
                        Instance inst = player.getInstance();
                        if (inst != null) {
                            ItemEntity itemEntity = new ItemEntity(dropped);
                            Pos p = player.getPosition();
                            itemEntity.setInstance(inst, new Pos(p.x(), p.y() + 1.3, p.z()));
                        }
                    }
                    case DestroyAction destroy -> {
                        ItemStack src = readSlot(inv, creativeOutput, destroy.getSource());
                        int count = Math.min(destroy.getCount(), src.amount());
                        ItemStack remaining = src.amount() > count ? src.withAmount(src.amount() - count) : ItemStack.AIR;
                        writeSlot(inv, destroy.getSource(), remaining);
                        addSlotResponse(containers, destroy.getSource(), remaining);
                    }
                    case ConsumeAction consume -> {
                        ItemStack src = readSlot(inv, creativeOutput, consume.getSource());
                        int count = Math.min(consume.getCount(), src.amount());
                        ItemStack remaining = src.amount() > count ? src.withAmount(src.amount() - count) : ItemStack.AIR;
                        writeSlot(inv, consume.getSource(), remaining);
                        addSlotResponse(containers, consume.getSource(), remaining);
                    }
                    default -> {
                        // Unsupported action types fall back cleanly
                    }
                }
                if (!ok) break;
            }

            responsePacket.getEntries().add(new ItemStackResponse(
                    ok ? ItemStackResponseStatus.OK : ItemStackResponseStatus.ERROR,
                    req.getRequestId(),
                    ok ? containers : List.of()
            ));
        }

        sendPacket(responsePacket);
        return PacketSignal.HANDLED;
    }

    private static @Nullable ItemStack executeTransfer(
            @NotNull PlayerInventory inv,
            @NotNull ItemStack creativeOutput,
            @NotNull ItemStackRequestSlotData srcSlot,
            @NotNull ItemStackRequestSlotData dstSlot,
            int requestedCount,
            @NotNull List<ItemStackResponseContainer> containers
    ) {
        ItemStack src = readSlot(inv, creativeOutput, srcSlot);
        if (src.isAir() || requestedCount <= 0) return null;
        int move = Math.min(requestedCount, src.amount());
        ItemStack dst = readSlot(inv, creativeOutput, dstSlot);
        ItemStack moved = src.withAmount(move);
        ItemStack newDst;
        if (dst.isAir()) {
            newDst = moved;
        } else if (dst.isSimilar(moved)) {
            int max = dst.material().maxStackSize();
            int space = Math.max(0, max - dst.amount());
            move = Math.min(move, space);
            if (move <= 0) return null;
            newDst = dst.withAmount(dst.amount() + move);
        } else {
            return null;
        }
        ItemStack newSrc = src.amount() > move ? src.withAmount(src.amount() - move) : ItemStack.AIR;
        ItemStack nextCreative = creativeOutput;
        if (srcSlot.getContainer() == ContainerSlotType.CREATED_OUTPUT) {
            nextCreative = newSrc;
        } else {
            writeSlot(inv, srcSlot, newSrc);
            addSlotResponse(containers, srcSlot, newSrc);
        }
        if (dstSlot.getContainer() != ContainerSlotType.CREATED_OUTPUT) {
            writeSlot(inv, dstSlot, newDst);
            addSlotResponse(containers, dstSlot, newDst);
        }
        return nextCreative;
    }

    private static @NotNull ItemStack readSlot(
            @NotNull PlayerInventory inv,
            @NotNull ItemStack creativeOutput,
            @NotNull ItemStackRequestSlotData slotData
    ) {
        int slot = slotData.getSlot();
        return switch (slotData.getContainer()) {
            case HOTBAR, INVENTORY, HOTBAR_AND_INVENTORY ->
                    (slot >= 0 && slot < inv.getSize()) ? inv.getItemStack(slot) : ItemStack.AIR;
            case ARMOR -> switch (slot) {
                case 0 -> inv.getHelmet();
                case 1 -> inv.getChestplate();
                case 2 -> inv.getLeggings();
                case 3 -> inv.getBoots();
                default -> ItemStack.AIR;
            };
            case OFFHAND -> inv.getItemInOffHand();
            case CURSOR -> inv.getCursorItem();
            case CREATED_OUTPUT -> creativeOutput;
            default -> ItemStack.AIR;
        };
    }

    private static void writeSlot(
            @NotNull PlayerInventory inv,
            @NotNull ItemStackRequestSlotData slotData,
            @NotNull ItemStack item
    ) {
        int slot = slotData.getSlot();
        switch (slotData.getContainer()) {
            case HOTBAR, INVENTORY, HOTBAR_AND_INVENTORY -> {
                if (slot >= 0 && slot < inv.getSize()) {
                    inv.setItemStack(slot, item);
                }
            }
            case ARMOR -> {
                switch (slot) {
                    case 0 -> inv.setHelmet(item);
                    case 1 -> inv.setChestplate(item);
                    case 2 -> inv.setLeggings(item);
                    case 3 -> inv.setBoots(item);
                }
            }
            case OFFHAND -> inv.setItemInOffHand(item);
            case CURSOR -> inv.setCursorItem(item);
            default -> {}
        }
    }

    private static void addSlotResponse(
            @NotNull List<ItemStackResponseContainer> containers,
            @NotNull ItemStackRequestSlotData slotData,
            @NotNull ItemStack item
    ) {
        FullContainerName containerName = slotData.getContainerName() != null
                ? slotData.getContainerName()
                : new FullContainerName(slotData.getContainer(), null);
        ItemStackResponseSlot respSlot = new ItemStackResponseSlot(
                slotData.getSlot(),
                slotData.getSlot(),
                item.isAir() ? 0 : item.amount(),
                item.isAir() ? 0 : Math.max(1, slotData.getStackNetworkId()),
                item.customName() != null ? item.customName().toLegacyString() : "",
                0,
                ""
        );
        containers.add(new ItemStackResponseContainer(slotData.getContainer(), List.of(respSlot), containerName));
    }

    private boolean handleInteractiveBlock(
            @NotNull Player player,
            @NotNull Instance inst,
            @NotNull Block target,
            @NotNull Vec pos
    ) {
        String name = target.name();
        if ("minecraft:lever".equals(name)) {
            boolean open = !"true".equals(target.getProperty("open_bit"));
            inst.setBlock(pos, target.withProperty("open_bit", open ? "true" : "false"));
            inst.playSound(Sound.CLICK, pos);
            return true;
        }
        if (name.endsWith("_button")) {
            if (!"true".equals(target.getProperty("button_pressed_bit"))) {
                inst.setBlock(pos, target.withProperty("button_pressed_bit", "true"));
                inst.playSound(Sound.CLICK, pos);
                inst.scheduler().buildTask(() -> {
                    Block current = inst.getBlock(pos);
                    if (current.name().equals(name) && "true".equals(current.getProperty("button_pressed_bit"))) {
                        inst.setBlock(pos, current.withProperty("button_pressed_bit", "false"));
                        inst.playSound(Sound.CLICK, pos);
                    }
                }).delay(TaskSchedule.tick(name.contains("stone") ? 20 : 30)).schedule();
            }
            return true;
        }
        if (name.endsWith("_door") || name.endsWith("_trapdoor") || name.endsWith("_fence_gate")) {
            if (!name.startsWith("minecraft:iron_")) {
                boolean open = !"true".equals(target.getProperty("open_bit"));
                inst.setBlock(pos, target.withProperty("open_bit", open ? "true" : "false"));
                inst.playSound(open ? Sound.DOOR_OPEN : Sound.DOOR_CLOSE, pos);
                return true;
            }
        }
        if ("minecraft:bed".equals(name)) {
            player.sleep(pos);
            inst.tryAdvanceDay();
            return true;
        }
        return false;
    }

    private boolean handleBlockItemUse(
            @NotNull Player player,
            @NotNull Instance inst,
            @NotNull ItemStack inHand,
            @NotNull Vec clicked,
            @NotNull BlockFace face
    ) {
        String matName = inHand.material().name();
        Vec placePos = clicked.add(face.toVec());
        if ("minecraft:flint_and_steel".equals(matName)) {
            if (inst.getBlock(placePos).isAir()) {
                inst.setBlock(placePos, Block.FIRE);
                inst.playSound(Sound.IGNITE, placePos);
            }
            return true;
        }
        if ("minecraft:water_bucket".equals(matName)) {
            inst.setBlock(placePos, Block.WATER);
            inst.playSound(Sound.BUCKET_EMPTY_WATER, placePos);
            return true;
        }
        if ("minecraft:lava_bucket".equals(matName)) {
            inst.setBlock(placePos, Block.LAVA);
            inst.playSound(Sound.BUCKET_EMPTY_LAVA, placePos);
            return true;
        }
        if ("minecraft:bucket".equals(matName)) {
            Block target = inst.getBlock(clicked);
            if ("minecraft:water".equals(target.name()) || "minecraft:flowing_water".equals(target.name())) {
                inst.setBlock(clicked, Block.AIR);
                inst.playSound(Sound.BUCKET_FILL_WATER, clicked);
                return true;
            }
            if ("minecraft:lava".equals(target.name()) || "minecraft:flowing_lava".equals(target.name())) {
                inst.setBlock(clicked, Block.AIR);
                inst.playSound(Sound.BUCKET_FILL_LAVA, clicked);
                return true;
            }
        }
        return false;
    }

    private void handleAirItemUse(@NotNull Player player, @NotNull Instance inst, @NotNull ItemStack inHand) {
        if (inHand.isAir()) return;
        String matName = inHand.material().name();
        if (player.consumeFood(inHand)) {
            if (player.getGameMode() != GameMode.CREATIVE) {
                player.getInventory().setItemInMainHand(
                        inHand.amount() > 1 ? inHand.withAmount(inHand.amount() - 1) : ItemStack.AIR
                );
            }
            return;
        }
        Pos eye = player.getPosition().add(0, 1.62, 0);
        Vec dir = eye.direction().mul(1.5);
        ProjectileEntity projectile = switch (matName) {
            case "minecraft:snowball" -> new SnowballEntity(player);
            case "minecraft:egg" -> new EggEntity(player);
            case "minecraft:ender_pearl" -> new EnderPearlEntity(player);
            case "minecraft:experience_bottle" -> new BottleOfEnchantingEntity(player);
            case "minecraft:splash_potion" -> new SplashPotionEntity(player, inHand.potionType());
            case "minecraft:lingering_potion" -> new LingeringPotionEntity(player, inHand.potionType());
            default -> null;
        };
        if (projectile != null) {
            projectile.setVelocity(dir);
            projectile.setInstance(inst, eye);
            if (player.getGameMode() != GameMode.CREATIVE) {
                player.getInventory().setItemInMainHand(
                        inHand.amount() > 1 ? inHand.withAmount(inHand.amount() - 1) : ItemStack.AIR
                );
            }
        }
    }

    @Override
    public void onDisconnect(CharSequence reason) {
        Player player = getPlayer();
        if (player != null) {
            if (configured && !initialized) {
                LOGGER.warn("[Network] {} disconnected before client init [reason={}, lastPacket={}, cacheStatus={}, chunkRadius={}, loadingScreen={}, chunks={}]",
                        player.getUsername(), reason, lastInboundPacket, cacheStatusReceived, chunkRadiusRequested, loadingScreenState, player.getLoadedChunkCount());
            }
            LOGGER.info("[Auth] - {} disconnected from {} ({})", player.getUsername(), getRemoteAddress(), reason);
            MinecraftServer.getConnectionManager().removePlayer(player);
        } else {
            LOGGER.info("[Network] Session {} closed before authentication ({})", getRemoteAddress(), reason);
        }
    }
}
