package net.fruitflymc.server;

import io.netty.bootstrap.Bootstrap;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioDatagramChannel;
import net.fruitflymc.server.bossbar.BossBar;
import net.fruitflymc.server.command.builder.Command;
import net.fruitflymc.server.command.builder.arguments.ArgumentType;
import net.fruitflymc.server.coordinate.Pos;
import net.fruitflymc.server.entity.GameMode;
import net.fruitflymc.server.entity.Player;
import net.fruitflymc.server.entity.effect.EffectType;
import net.fruitflymc.server.entity.effect.PotionEffect;
import net.fruitflymc.server.event.EventNode;
import net.fruitflymc.server.event.player.AsyncPlayerConfigurationEvent;
import net.fruitflymc.server.event.player.PlayerChangeHeldSlotEvent;
import net.fruitflymc.server.event.player.PlayerSpawnEvent;
import net.fruitflymc.server.instance.DimensionType;
import net.fruitflymc.server.instance.InstanceContainer;
import net.fruitflymc.server.instance.block.Block;
import net.fruitflymc.server.instance.generator.FlatGenerator;
import net.fruitflymc.server.item.ItemStack;
import net.fruitflymc.server.item.Material;
import net.fruitflymc.server.network.BedrockBlockPalette;
import net.fruitflymc.server.network.BedrockCodecRegistry;
import net.fruitflymc.server.network.BedrockServerNetwork;
import net.fruitflymc.server.network.NetherNetConfig;
import net.fruitflymc.server.network.NetworkTransport;
import net.fruitflymc.server.scoreboard.Sidebar;
import net.fruitflymc.server.text.Component;
import net.fruitflymc.server.text.NamedTextColor;
import net.fruitflymc.server.text.Title;
import net.fruitflymc.server.world.biome.Biome;
import org.cloudburstmc.netty.channel.raknet.RakChannelFactory;
import org.cloudburstmc.netty.channel.raknet.config.RakChannelOption;
import org.cloudburstmc.protocol.bedrock.BedrockClientSession;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.v2225.Bedrock_v2225;
import org.cloudburstmc.protocol.bedrock.codec.v2259.Bedrock_v2259;
import org.cloudburstmc.protocol.bedrock.codec.v786.Bedrock_v786;
import org.cloudburstmc.protocol.bedrock.codec.v975.Bedrock_v975;
import org.cloudburstmc.protocol.bedrock.data.EncodingSettings;
import org.cloudburstmc.protocol.bedrock.data.auth.AuthPayload;
import org.cloudburstmc.protocol.bedrock.data.auth.AuthType;
import org.cloudburstmc.protocol.bedrock.data.auth.CertificateChainPayload;
import org.cloudburstmc.protocol.bedrock.data.auth.TokenPayload;
import org.cloudburstmc.protocol.bedrock.data.definitions.ItemDefinition;
import org.cloudburstmc.protocol.bedrock.netty.initializer.BedrockClientInitializer;
import org.cloudburstmc.protocol.bedrock.packet.*;
import org.cloudburstmc.protocol.common.PacketSignal;
import org.cloudburstmc.protocol.common.SimpleDefinitionRegistry;
import org.jose4j.jws.JsonWebSignature;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.spec.ECGenParameterSpec;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class BedrockJoinFlowTest {

    @Test
    void fullBedrockJoinFlowCompletesOnV2259AndV2225TokenPayload() throws Exception {
        runFullJoinTest(Bedrock_v2259.CODEC, true, "Modern2259");
        runFullJoinTest(Bedrock_v2225.CODEC, true, "ModernPlayer");
    }

    @Test
    void fullBedrockJoinFlowCompletesOnV975AndV786LegacyChain() throws Exception {
        runFullJoinTest(Bedrock_v975.CODEC, false, "Legacy975");
        runFullJoinTest(Bedrock_v786.CODEC, false, "Legacy786");
    }

    @Test
    void unsupportedProtocolVersionReceivesClientOldAndDisconnects() throws Exception {
        MinecraftServer.init();
        MinecraftServer.setOnlineMode(false);
        BedrockServerNetwork net = new BedrockServerNetwork();
        NioEventLoopGroup clientGroup = new NioEventLoopGroup(1);
        try {
            net.bind(new InetSocketAddress("127.0.0.1", 0), Set.of(NetworkTransport.RAKNET), NetherNetConfig.defaults());
            InetSocketAddress bound = (InetSocketAddress) net.getRakNetLocalAddress();
            assertNotNull(bound);

            CompletableFuture<PlayStatusPacket.Status> rejectedStatus = new CompletableFuture<>();
            CompletableFuture<String> disconnected = new CompletableFuture<>();

            new Bootstrap().channelFactory(RakChannelFactory.client(NioDatagramChannel.class)).group(clientGroup).option(RakChannelOption.RAK_PROTOCOL_VERSION, Bedrock_v2225.CODEC.getRaknetProtocolVersion()).handler(new BedrockClientInitializer() {
                        @Override
                        protected void initSession(BedrockClientSession session) {
                            session.setCodec(Bedrock_v2225.CODEC);
                            session.setPacketHandler(new BedrockPacketHandler() {
                                @Override
                                public PacketSignal handle(PlayStatusPacket packet) {
                                    rejectedStatus.complete(packet.getStatus());
                                    return PacketSignal.HANDLED;
                                }

                                @Override
                                public PacketSignal handle(DisconnectPacket packet) {
                                    disconnected.complete(packet.getKickMessage());
                                    return PacketSignal.HANDLED;
                                }

                                @Override
                                public void onDisconnect(CharSequence reason) {
                                    disconnected.complete(reason.toString());
                                }
                            });
                            RequestNetworkSettingsPacket req = new RequestNetworkSettingsPacket();
                            req.setProtocolVersion(100);
                            session.sendPacketImmediately(req);
                        }
                    }).connect(bound).syncUninterruptibly();

            assertEquals(PlayStatusPacket.Status.LOGIN_FAILED_CLIENT_OLD, rejectedStatus.get(10, TimeUnit.SECONDS));
            assertTrue(disconnected.get(15, TimeUnit.SECONDS).contains("Unsupported Bedrock protocol version: 100"));
        } finally {
            clientGroup.shutdownGracefully().syncUninterruptibly();
            net.shutdown();
            MinecraftServer.stopCleanly();
        }
    }

    private static void runFullJoinTest(BedrockCodec codec, boolean useTokenPayload, String expectedUsername) throws Exception {
        MinecraftServer.init();
        MinecraftServer.setOnlineMode(false);
        InstanceContainer instance = MinecraftServer.getInstanceManager().createInstanceContainer(DimensionType.OVERWORLD);
        FlatGenerator flat = new FlatGenerator(Biome.PLAINS, Block.GRASS_BLOCK, Block.DIRT, Block.BEDROCK);
        instance.setGenerator(flat);
        Pos spawnPos = flat.defaultSpawn(DimensionType.OVERWORLD);

        MinecraftServer.getRecipeManager().clear();
        MinecraftServer.getRecipeManager().registerVanillaRecipes();

        Command gm = new Command("gamemode", "gm");
        gm.addSyntax((sender, ctx) -> {}, ArgumentType.Enum("mode", GameMode.class));
        MinecraftServer.getCommandManager().register(gm);

        EventNode<net.fruitflymc.server.event.Event> testNode = EventNode.all("join-test-" + codec.getProtocolVersion());
        CompletableFuture<Player> spawnedPlayer = new CompletableFuture<>();
        CompletableFuture<Byte> slotChanged = new CompletableFuture<>();
        testNode.addListener(AsyncPlayerConfigurationEvent.class, e -> {
            e.setSpawningInstance(instance);
            e.getPlayer().setRespawnPoint(spawnPos);
        });
        testNode.addListener(PlayerSpawnEvent.class, e -> {
            Player p = e.getPlayer();
            p.setGameMode(GameMode.CREATIVE);
            p.addEffect(PotionEffect.of(EffectType.NIGHT_VISION, 1, Duration.ofMinutes(5)));
            p.sendTitle(Title.title(Component.text("Fruitfly"), Component.text("Welcome")));
            p.sendActionBar(Component.text("Action"));
            p.sendMessage(Component.text("Hello!", NamedTextColor.AQUA));
            p.showBossBar(BossBar.bossBar(Component.text("Bar"), 1.0f, BossBar.Color.BLUE));
            Sidebar sb = new Sidebar(Component.text("SB"));
            sb.createLine(new Sidebar.ScoreboardLine("l1", Component.text("Line 1"), 1));
            sb.addViewer(p);
            spawnedPlayer.complete(p);
        });
        testNode.addListener(PlayerChangeHeldSlotEvent.class, e -> slotChanged.complete(e.getSlot()));
        MinecraftServer.getGlobalEventHandler().addChild(testNode);

        BedrockServerNetwork net = new BedrockServerNetwork();
        NioEventLoopGroup clientGroup = new NioEventLoopGroup(1);
        try {
            net.bind(new InetSocketAddress("127.0.0.1", 0), Set.of(NetworkTransport.RAKNET), NetherNetConfig.defaults());
            InetSocketAddress bound = (InetSocketAddress) net.getRakNetLocalAddress();
            assertNotNull(bound);

            CompletableFuture<Void> clientSpawned = new CompletableFuture<>();
            List<BedrockPacket> packets = new CopyOnWriteArrayList<>();

            new Bootstrap().channelFactory(RakChannelFactory.client(NioDatagramChannel.class)).group(clientGroup).option(RakChannelOption.RAK_PROTOCOL_VERSION, codec.getRaknetProtocolVersion()).handler(new BedrockClientInitializer() {
                        @Override
                        protected void postInitChannel(io.netty.channel.Channel channel) throws Exception {
                            super.postInitChannel(channel);
                            channel.pipeline().addLast("test-error-catcher", new ChannelInboundHandlerAdapter() {
                                @Override
                                public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
                                    clientSpawned.completeExceptionally(cause);
                                }
                            });
                        }

                        @Override
                        protected void initSession(BedrockClientSession session) {
                            session.setCodec(codec);
                            session.getPeer().getCodecHelper().setEncodingSettings(EncodingSettings.CLIENT);
                            session.getPeer().getCodecHelper().setBlockDefinitions(BedrockBlockPalette.toBedrockBlockDefinitionRegistry());
                            session.setPacketHandler(new BedrockPacketHandler() {
                                @Override
                                public PacketSignal handlePacket(BedrockPacket packet) {
                                    packets.add(packet);
                                    return BedrockPacketHandler.super.handlePacket(packet);
                                }

                                @Override
                                public PacketSignal handle(NetworkSettingsPacket packet) {
                                    session.setCompression(packet.getCompressionAlgorithm());
                                    try {
                                        LoginPacket login = new LoginPacket();
                                        login.setProtocolVersion(codec.getProtocolVersion());
                                        KeyPair kp = createEcKeyPair();
                                        login.setAuthPayload(createAuthPayload(kp, useTokenPayload, expectedUsername));
                                        login.setClientJwt(createClientJwt(kp));
                                        session.sendPacket(login);
                                    } catch (Throwable t) {
                                        clientSpawned.completeExceptionally(t);
                                    }
                                    return PacketSignal.HANDLED;
                                }

                                @Override
                                public PacketSignal handle(ResourcePacksInfoPacket packet) {
                                    ResourcePackClientResponsePacket resp = new ResourcePackClientResponsePacket();
                                    resp.setStatus(ResourcePackClientResponsePacket.Status.HAVE_ALL_PACKS);
                                    session.sendPacket(resp);
                                    return PacketSignal.HANDLED;
                                }

                                @Override
                                public PacketSignal handle(ResourcePackStackPacket packet) {
                                    ResourcePackClientResponsePacket resp = new ResourcePackClientResponsePacket();
                                    resp.setStatus(ResourcePackClientResponsePacket.Status.COMPLETED);
                                    session.sendPacket(resp);
                                    return PacketSignal.HANDLED;
                                }

                                @Override
                                public PacketSignal handle(ItemComponentPacket packet) {
                                    SimpleDefinitionRegistry.Builder<ItemDefinition> builder = SimpleDefinitionRegistry.builder();
                                    Set<Integer> seen = new HashSet<>();
                                    for (ItemDefinition def : packet.getItems()) {
                                        if (seen.add(def.getRuntimeId())) {
                                            builder.add(def);
                                        }
                                    }
                                    session.getPeer().getCodecHelper().setItemDefinitions(builder.build());
                                    RequestChunkRadiusPacket radius = new RequestChunkRadiusPacket();
                                    radius.setRadius(8);
                                    radius.setMaxRadius(8);
                                    session.sendPacket(radius);
                                    return PacketSignal.HANDLED;
                                }

                                @Override
                                public PacketSignal handle(PlayStatusPacket packet) {
                                    if (packet.getStatus() == PlayStatusPacket.Status.PLAYER_SPAWN) {
                                        MobEquipmentPacket equip = new MobEquipmentPacket();
                                        equip.setRuntimeEntityId(1L);
                                        equip.setContainerId(0);
                                        equip.setInventorySlot(3);
                                        equip.setHotbarSlot(3);
                                        equip.setItem(ItemStack.of(Material.STONE).toBedrockItemData());
                                        session.sendPacket(equip);
                                        clientSpawned.complete(null);
                                    }
                                    return PacketSignal.HANDLED;
                                }

                                @Override
                                public void onDisconnect(CharSequence reason) {
                                    if (!clientSpawned.isDone()) {
                                        clientSpawned.completeExceptionally(new AssertionError("Unexpected disconnect: " + reason));
                                    }
                                }
                            });

                            RequestNetworkSettingsPacket req = new RequestNetworkSettingsPacket();
                            req.setProtocolVersion(codec.getProtocolVersion());
                            session.sendPacketImmediately(req);
                        }
                    }).connect(bound).syncUninterruptibly();

            clientSpawned.get(15, TimeUnit.SECONDS);
            Player player = spawnedPlayer.get(5, TimeUnit.SECONDS);
            assertEquals(expectedUsername, player.getUsername());
            assertEquals((byte) 3, slotChanged.get(5, TimeUnit.SECONDS));
            assertTrue(packets.stream().anyMatch(StartGamePacket.class::isInstance), "Expected StartGamePacket");
            assertTrue(packets.stream().anyMatch(p -> p instanceof ItemComponentPacket icp && !icp.getItems().isEmpty()),
                    "Expected non-empty ItemComponentPacket");
            assertTrue(packets.stream().anyMatch(BiomeDefinitionListPacket.class::isInstance),
                    "Expected BiomeDefinitionListPacket");
            assertTrue(packets.stream().anyMatch(AvailableEntityIdentifiersPacket.class::isInstance),
                    "Expected AvailableEntityIdentifiersPacket");
            assertTrue(packets.stream().anyMatch(CreativeContentPacket.class::isInstance),
                    "Expected CreativeContentPacket");
            assertTrue(packets.stream().anyMatch(CraftingDataPacket.class::isInstance),
                    "Expected CraftingDataPacket");
            assertTrue(packets.stream().anyMatch(TrimDataPacket.class::isInstance),
                    "Expected TrimDataPacket");
            assertTrue(packets.stream().anyMatch(LevelChunkPacket.class::isInstance),
                    "Expected LevelChunkPacket");
            assertTrue(packets.stream().anyMatch(AvailableCommandsPacket.class::isInstance),
                    "Expected AvailableCommandsPacket");
            assertTrue(packets.stream().anyMatch(SetTitlePacket.class::isInstance),
                    "Expected SetTitlePacket");
            assertTrue(packets.stream().anyMatch(BossEventPacket.class::isInstance),
                    "Expected BossEventPacket");
            assertTrue(packets.stream().anyMatch(SetDisplayObjectivePacket.class::isInstance),
                    "Expected SetDisplayObjectivePacket");
        } finally {
            MinecraftServer.getGlobalEventHandler().removeChild(testNode);
            clientGroup.shutdownGracefully().syncUninterruptibly();
            net.shutdown();
            MinecraftServer.stopCleanly();
        }
    }

    private static KeyPair createEcKeyPair() throws Exception {
        KeyPairGenerator gen = KeyPairGenerator.getInstance("EC");
        gen.initialize(new ECGenParameterSpec("secp384r1"));
        return gen.generateKeyPair();
    }

    private static AuthPayload createAuthPayload(KeyPair kp, boolean useTokenPayload, String username) throws Exception {
        String pubB64 = Base64.getEncoder().encodeToString(kp.getPublic().getEncoded());
        JsonWebSignature jws = new JsonWebSignature();
        jws.setAlgorithmHeaderValue("ES384");
        jws.setHeader("x5u", pubB64);
        jws.setKey(kp.getPrivate());
        if (useTokenPayload) {
            jws.setPayload("{\"xname\":\"" + username + "\",\"xid\":\"2535412345678901\"}");
            return new TokenPayload(jws.getCompactSerialization(), AuthType.FULL);
        }
        jws.setPayload("{\"certificateAuthority\":true,\"identityPublicKey\":\"" + pubB64
                + "\",\"extraData\":{\"displayName\":\"" + username + "\",\"identity\":\""
                + UUID.randomUUID() + "\",\"XUID\":\"2535412345678901\"}}");
        return new CertificateChainPayload(List.of(jws.getCompactSerialization()), AuthType.SELF_SIGNED);
    }

    private static String createClientJwt(KeyPair kp) throws Exception {
        String pubB64 = Base64.getEncoder().encodeToString(kp.getPublic().getEncoded());
        JsonWebSignature clientJws = new JsonWebSignature();
        clientJws.setAlgorithmHeaderValue("ES384");
        clientJws.setHeader("x5u", pubB64);
        clientJws.setPayload("{\"DeviceId\":\"dev1\",\"SelfSignedId\":\"" + UUID.randomUUID() + "\",\"SkinId\":\"s1\"}");
        clientJws.setKey(kp.getPrivate());
        return clientJws.getCompactSerialization();
    }
}
