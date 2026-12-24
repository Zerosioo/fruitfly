package net.fruitflymc.server;

import io.netty.bootstrap.Bootstrap;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioDatagramChannel;
import net.fruitflymc.server.bossbar.BossBar;
import net.fruitflymc.server.command.builder.Command;
import net.fruitflymc.server.coordinate.Pos;
import net.fruitflymc.server.coordinate.Vec;
import net.fruitflymc.server.entity.GameMode;
import net.fruitflymc.server.entity.Player;
import net.fruitflymc.server.entity.effect.EffectType;
import net.fruitflymc.server.entity.effect.PotionEffect;
import net.fruitflymc.server.event.EventNode;
import net.fruitflymc.server.event.player.AsyncPlayerConfigurationEvent;
import net.fruitflymc.server.event.player.PlayerChatEvent;
import net.fruitflymc.server.form.SimpleForm;
import net.fruitflymc.server.instance.DimensionType;
import net.fruitflymc.server.instance.InstanceContainer;
import net.fruitflymc.server.instance.block.Block;
import net.fruitflymc.server.instance.generator.FlatGenerator;
import net.fruitflymc.server.item.ItemStack;
import net.fruitflymc.server.item.Material;
import net.fruitflymc.server.network.BedrockBlockPalette;
import net.fruitflymc.server.network.BedrockCodecRegistry;
import net.fruitflymc.server.network.BedrockPlayerConnection;
import net.fruitflymc.server.network.BedrockServerNetwork;
import net.fruitflymc.server.network.NetherNetConfig;
import net.fruitflymc.server.network.NetworkTransport;
import net.fruitflymc.server.network.PlayerConnection;
import net.fruitflymc.server.particle.Particle;
import net.fruitflymc.server.player.debug.DebugShape;
import net.fruitflymc.server.player.dialogue.Dialogue;
import net.fruitflymc.server.player.hud.HudElement;
import net.fruitflymc.server.scoreboard.Sidebar;
import net.fruitflymc.server.sound.Sound;
import net.fruitflymc.server.text.Component;
import net.fruitflymc.server.text.NamedTextColor;
import net.fruitflymc.server.text.Title;
import net.fruitflymc.server.world.biome.Biome;
import org.cloudburstmc.netty.channel.raknet.RakChannelFactory;
import org.cloudburstmc.netty.channel.raknet.config.RakChannelOption;
import org.cloudburstmc.protocol.bedrock.BedrockClientSession;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodecHelper;
import org.cloudburstmc.protocol.bedrock.codec.BedrockPacketDefinition;
import org.cloudburstmc.protocol.bedrock.codec.v2259.Bedrock_v2259;
import org.cloudburstmc.protocol.bedrock.data.EncodingSettings;
import org.cloudburstmc.protocol.bedrock.data.LevelEvent;
import org.cloudburstmc.protocol.bedrock.data.PacketRecipient;
import org.cloudburstmc.protocol.bedrock.data.auth.AuthPayload;
import org.cloudburstmc.protocol.bedrock.data.auth.AuthType;
import org.cloudburstmc.protocol.bedrock.data.auth.TokenPayload;
import org.cloudburstmc.protocol.bedrock.data.definitions.ItemDefinition;
import org.cloudburstmc.protocol.bedrock.netty.initializer.BedrockClientInitializer;
import org.cloudburstmc.protocol.bedrock.packet.*;
import org.cloudburstmc.protocol.common.PacketSignal;
import org.cloudburstmc.protocol.common.SimpleDefinitionRegistry;
import org.jetbrains.annotations.NotNull;
import org.jose4j.jws.JsonWebSignature;
import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.spec.ECGenParameterSpec;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class BedrockV2259ProtocolTest {

    @Test
    void allServerEmittedPacketsAreRegisteredAndSerializableOnV2259() {
        MinecraftServer.init();
        BedrockCodec codec = Bedrock_v2259.CODEC;
        BedrockCodecHelper helper = codec.createHelper();
        List<BedrockPacket> emitted = new CopyOnWriteArrayList<>();

        PlayerConnection recorder = new PlayerConnection() {
            @Override
            public void sendPacket(@NotNull BedrockPacket packet) {
                emitted.add(packet);
            }

            @Override
            public void sendPacketImmediately(@NotNull BedrockPacket packet) {
                emitted.add(packet);
            }

            @Override
            public void disconnect(@NotNull Component reason) {}

            @Override
            public boolean isOnline() { return true; }

            @Override
            public @NotNull SocketAddress getRemoteAddress() { return new InetSocketAddress("127.0.0.1", 19132); }
        };

        InstanceContainer inst = MinecraftServer.getInstanceManager()
                .createInstanceContainer(DimensionType.OVERWORLD);
        inst.setGenerator(new FlatGenerator(Biome.PLAINS, List.of(Block.BEDROCK, Block.DIRT, Block.GRASS_BLOCK)));

        Player player = new Player(recorder, UUID.randomUUID(), "SerializerTest");
        try {
            player.setInstance(inst, new Pos(0, 4, 0)).join();
            player.sendMessage(Component.text("Hello v2259", NamedTextColor.AQUA));
            player.sendActionBar(Component.text("Action"));
            player.sendTitle(Title.title(Component.text("Main"), Component.text("Sub")));
            player.playSound(Sound.EXPLODE);
            player.spawnParticle(Particle.EXPLODE, player.getPosition());
            player.sendForm(SimpleForm.builder().title("Menu").content("Pick").button("Ok").build());
            player.sendDialogue(Dialogue.builder().title("NPC").body("Hi").build());
            player.hideHud(HudElement.PAPER_DOLL);
            player.resetHud();
            DebugShape box = DebugShape.Box.of(Pos.ZERO, new Vec(1, 2, 1), Color.CYAN);
            player.addDebugShape(box);
            player.removeDebugShape(box);
            player.sendAbilities();
            player.sendEntityData();
            player.sendAttributes();
            player.addEffect(PotionEffect.of(EffectType.SPEED, 1, Duration.ofSeconds(10)));

            BossBar bar = BossBar.bossBar(Component.text("Boss"), 0.5f, BossBar.Color.BLUE, BossBar.Overlay.PROGRESS);
            player.showBossBar(bar);
            player.hideBossBar(bar);

            Sidebar sb = new Sidebar(Component.text("Score"));
            sb.addViewer(player);
            sb.createLine(new Sidebar.ScoreboardLine("l1", Component.text("Line 1"), 1));
            sb.removeViewer(player);

            inst.setBlock(1, 4, 1, Block.STONE);
            inst.explode(new Pos(1, 4, 1), 3.0f);

            assertFalse(emitted.isEmpty());
            assertTrue(emitted.stream().noneMatch(p -> p instanceof ExplodePacket),
                    "ExplodePacket was deregistered in Bedrock_v388 and must never be emitted");
            assertTrue(emitted.stream().anyMatch(p -> p instanceof LevelEventPacket lep && lep.getType() == LevelEvent.PARTICLE_EXPLOSION),
                    "Explosions should emit LevelEvent.PARTICLE_EXPLOSION");

            for (BedrockPacket packet : emitted) {
                BedrockPacketDefinition<?> def = codec.getPacketDefinition(packet.getClass());
                assertNotNull(def, "Packet not registered on Bedrock_v2259: " + packet.getClass().getSimpleName());
                assertNotEquals(PacketRecipient.SERVER, def.getRecipient(),
                        "Serverbound-only packet emitted to client: " + packet.getClass().getSimpleName());

                // Verify packets without complex dynamic registries serialize without exceptions on v2259
                if (packet instanceof TextPacket
                        || packet instanceof SetTitlePacket
                        || packet instanceof PlaySoundPacket
                        || packet instanceof SpawnParticleEffectPacket
                        || packet instanceof ModalFormRequestPacket
                        || packet instanceof NpcDialoguePacket
                        || packet instanceof SetHudPacket
                        || packet instanceof DebugDrawerPacket
                        || packet instanceof UpdateAbilitiesPacket
                        || packet instanceof SetEntityDataPacket
                        || packet instanceof UpdateAttributesPacket
                        || packet instanceof MobEffectPacket
                        || packet instanceof BossEventPacket
                        || packet instanceof SetDisplayObjectivePacket
                        || packet instanceof SetScorePacket
                        || packet instanceof RemoveObjectivePacket
                        || packet instanceof LevelEventPacket
                        || packet instanceof SetTimePacket) {
                    ByteBuf buf = Unpooled.buffer();
                    try {
                        codec.tryEncode(helper, buf, packet);
                        assertTrue(buf.isReadable(), "Encoded empty buffer for " + packet.getClass().getSimpleName());
                    } finally {
                        buf.release();
                    }
                }
            }
        } finally {
            MinecraftServer.stopCleanly();
        }
    }

    @Test
    void v2259GameplayPacketsExplosionAndOutboundGuardWorkOverLivePipeline() throws Exception {
        MinecraftServer.init();
        MinecraftServer.setOnlineMode(false);
        InstanceContainer inst = MinecraftServer.getInstanceManager()
                .createInstanceContainer(DimensionType.OVERWORLD);
        inst.setGenerator(new FlatGenerator(Biome.PLAINS, List.of(Block.BEDROCK, Block.DIRT, Block.GRASS_BLOCK)));

        EventNode<net.fruitflymc.server.event.Event> testNode = EventNode.all("v2259-protocol-test");
        CompletableFuture<Player> spawnedPlayer = new CompletableFuture<>();
        CompletableFuture<String> chatReceivedByServer = new CompletableFuture<>();

        testNode.addListener(AsyncPlayerConfigurationEvent.class, e -> e.setSpawningInstance(inst));
        testNode.addListener(PlayerChatEvent.class, e -> chatReceivedByServer.complete(e.getRawMessage()));
        MinecraftServer.getGlobalEventHandler().addChild(testNode);

        Command boomCmd = new Command("boom");
        boomCmd.setDefaultExecutor((sender, ctx) -> {
            if (sender.isPlayer()) {
                sender.asPlayer().getInstance().explode(sender.asPlayer().getPosition(), 4.0f);
            }
        });
        MinecraftServer.getCommandManager().register(boomCmd);

        BedrockServerNetwork net = new BedrockServerNetwork();
        NioEventLoopGroup clientGroup = new NioEventLoopGroup(1);
        List<BedrockPacket> inboundOnClient = new CopyOnWriteArrayList<>();
        CompletableFuture<Void> clientSpawned = new CompletableFuture<>();
        CompletableFuture<BedrockClientSession> clientSessionFuture = new CompletableFuture<>();
        CompletableFuture<Void> explosionObserved = new CompletableFuture<>();
        CompletableFuture<String> formattedChatObserved = new CompletableFuture<>();

        try {
            net.bind(new InetSocketAddress("127.0.0.1", 0), Set.of(NetworkTransport.RAKNET), NetherNetConfig.defaults());
            InetSocketAddress bound = (InetSocketAddress) net.getRakNetLocalAddress();
            assertNotNull(bound);

            KeyPair kp = createEcKeyPair();
            AuthPayload authPayload = createTokenAuthPayload(kp, "V2259Gamer");
            String clientJwt = createClientJwt(kp);

            new Bootstrap().channelFactory(RakChannelFactory.client(NioDatagramChannel.class))
                    .group(clientGroup)
                    .option(RakChannelOption.RAK_PROTOCOL_VERSION, Bedrock_v2259.CODEC.getRaknetProtocolVersion())
                    .handler(new BedrockClientInitializer() {
                        @Override
                        protected void initSession(BedrockClientSession session) {
                            session.setCodec(Bedrock_v2259.CODEC);
                            session.getPeer().getCodecHelper().setEncodingSettings(EncodingSettings.CLIENT);
                            session.getPeer().getCodecHelper().setBlockDefinitions(
                                    BedrockBlockPalette.toBedrockBlockDefinitionRegistry());
                            session.setPacketHandler(new BedrockPacketHandler() {
                                @Override
                                public PacketSignal handlePacket(BedrockPacket packet) {
                                    inboundOnClient.add(packet);
                                    return BedrockPacketHandler.super.handlePacket(packet);
                                }

                                @Override
                                public PacketSignal handle(NetworkSettingsPacket packet) {
                                    if (packet.getCompressionThreshold() > 0) {
                                        session.setCompression(packet.getCompressionAlgorithm());
                                    }
                                    LoginPacket login = new LoginPacket();
                                    login.setProtocolVersion(Bedrock_v2259.CODEC.getProtocolVersion());
                                    login.setAuthPayload(authPayload);
                                    login.setClientJwt(clientJwt);
                                    session.sendPacketImmediately(login);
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
                                    radius.setRadius(4);
                                    radius.setMaxRadius(8);
                                    session.sendPacket(radius);
                                    return PacketSignal.HANDLED;
                                }

                                @Override
                                public PacketSignal handle(PlayStatusPacket packet) {
                                    if (packet.getStatus() == PlayStatusPacket.Status.PLAYER_SPAWN) {
                                        SetLocalPlayerAsInitializedPacket init = new SetLocalPlayerAsInitializedPacket();
                                        init.setRuntimeEntityId(1L);
                                        session.sendPacket(init);
                                        clientSessionFuture.complete(session);
                                        clientSpawned.complete(null);
                                    }
                                    return PacketSignal.HANDLED;
                                }

                                @Override
                                public PacketSignal handle(LevelEventPacket packet) {
                                    if (packet.getType() == LevelEvent.PARTICLE_EXPLOSION) {
                                        explosionObserved.complete(null);
                                    }
                                    return PacketSignal.HANDLED;
                                }

                                @Override
                                public PacketSignal handle(TextPacket packet) {
                                    if (packet.getMessage() != null && packet.getMessage().contains("hello from v2259 chat")) {
                                        formattedChatObserved.complete(packet.getMessage());
                                    }
                                    return PacketSignal.HANDLED;
                                }

                                @Override
                                public void onDisconnect(CharSequence reason) {
                                    if (!explosionObserved.isDone()) {
                                        explosionObserved.completeExceptionally(
                                                new AssertionError("Unexpected disconnect: " + reason));
                                    }
                                }
                            });

                            RequestNetworkSettingsPacket req = new RequestNetworkSettingsPacket();
                            req.setProtocolVersion(Bedrock_v2259.CODEC.getProtocolVersion());
                            session.sendPacketImmediately(req);
                        }
                    }).connect(bound).syncUninterruptibly();

            clientSpawned.get(15, TimeUnit.SECONDS);
            BedrockClientSession clientSession = clientSessionFuture.get(5, TimeUnit.SECONDS);
            Player serverPlayer = MinecraftServer.getConnectionManager().getOnlinePlayers().stream()
                    .findFirst().orElseThrow();
            spawnedPlayer.complete(serverPlayer);

            // Simulate sending an unsupported packet through BedrockPlayerConnection; must be guarded instead of crashing Netty
            BedrockPlayerConnection serverConn = (BedrockPlayerConnection) serverPlayer.getPlayerConnection();
            assertDoesNotThrow(() -> serverPlayer.sendPacket(new ExplodePacket()));
            assertDoesNotThrow(() -> serverConn.sendPacketImmediately(new ExplodePacket()));

            // Send modern v2225/v2259 packets over the real wire
            EmoteListPacket emoteList = new EmoteListPacket();
            emoteList.setRuntimeEntityId(serverPlayer.getEntityId());
            clientSession.sendPacket(emoteList);

            ServerboundCursorItemDragPacket drag = new ServerboundCursorItemDragPacket();
            drag.setState(ServerboundCursorItemDragPacket.State.START);
            clientSession.sendPacket(drag);

            PlayerToggleArmorVisibilityRequestPacket toggle = new PlayerToggleArmorVisibilityRequestPacket();
            toggle.setHideArmor(true);
            clientSession.sendPacket(toggle);

            ChatPacket chat = new ChatPacket();
            chat.setSignedChat(new ChatPacket.SignedChat("k", "s", "m", "hello from v2259 chat", "hello from v2259 chat", "V2259Gamer", "sig"));
            clientSession.sendPacket(chat);

            // Exercise additional v944+ serverbound packets against connection handler directly
            assertEquals(PacketSignal.HANDLED, serverConn.handlePacket(new ServerboundDataDrivenScreenClosedPacket()));
            assertEquals(PacketSignal.HANDLED, serverConn.handlePacket(new ServerboundPackSettingChangePacket()));

            // Trigger explosion via command -> must NOT crash pipeline and must deliver LevelEvent.PARTICLE_EXPLOSION
            MinecraftServer.getCommandManager().execute(serverPlayer, "/boom");

            assertEquals("hello from v2259 chat", chatReceivedByServer.get(5, TimeUnit.SECONDS));
            assertTrue(formattedChatObserved.get(5, TimeUnit.SECONDS).contains("hello from v2259 chat"));
            explosionObserved.get(5, TimeUnit.SECONDS);
            assertTrue(serverPlayer.isOnline(), "Player must remain connected after explosion and guarded packet");
            assertEquals(2259, BedrockCodecRegistry.LATEST_CODEC.getProtocolVersion());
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

    private static AuthPayload createTokenAuthPayload(KeyPair kp, String username) throws Exception {
        String pubB64 = Base64.getEncoder().encodeToString(kp.getPublic().getEncoded());
        JsonWebSignature jws = new JsonWebSignature();
        jws.setAlgorithmHeaderValue("ES384");
        jws.setHeader("x5u", pubB64);
        jws.setKey(kp.getPrivate());
        jws.setPayload("{\"xname\":\"" + username + "\",\"xid\":\"2535412345678902\"}");
        return new TokenPayload(jws.getCompactSerialization(), AuthType.FULL);
    }

    private static String createClientJwt(KeyPair kp) throws Exception {
        String pubB64 = Base64.getEncoder().encodeToString(kp.getPublic().getEncoded());
        JsonWebSignature clientJws = new JsonWebSignature();
        clientJws.setAlgorithmHeaderValue("ES384");
        clientJws.setHeader("x5u", pubB64);
        clientJws.setPayload("{\"DeviceId\":\"dev2\",\"SelfSignedId\":\"" + UUID.randomUUID() + "\",\"SkinId\":\"s1\"}");
        clientJws.setKey(kp.getPrivate());
        return clientJws.getCompactSerialization();
    }
}
