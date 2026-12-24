package net.fruitflymc.server.network;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.channel.embedded.EmbeddedChannel;
import net.fruitflymc.server.MinecraftServer;
import net.fruitflymc.server.coordinate.Pos;
import net.fruitflymc.server.entity.Player;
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
import net.fruitflymc.server.world.biome.Biome;
import org.cloudburstmc.protocol.bedrock.BedrockClientSession;
import org.cloudburstmc.protocol.bedrock.BedrockPeer;
import org.cloudburstmc.protocol.bedrock.PacketDirection;
import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.data.EncodingSettings;
import org.cloudburstmc.protocol.bedrock.data.PacketCompressionAlgorithm;
import org.cloudburstmc.protocol.bedrock.data.auth.AuthType;
import org.cloudburstmc.protocol.bedrock.data.auth.TokenPayload;
import org.cloudburstmc.protocol.bedrock.data.definitions.ItemDefinition;
import org.cloudburstmc.protocol.bedrock.netty.codec.compression.CompressionCodec;
import org.cloudburstmc.protocol.bedrock.netty.codec.packet.BedrockPacketCodec;
import org.cloudburstmc.protocol.bedrock.netty.codec.packet.BedrockPacketCodec_v3;
import org.cloudburstmc.protocol.bedrock.netty.initializer.BedrockChannelInitializer;
import org.cloudburstmc.protocol.bedrock.packet.*;
import org.cloudburstmc.protocol.common.PacketSignal;
import org.cloudburstmc.protocol.common.SimpleDefinitionRegistry;
import org.jose4j.jws.JsonWebSignature;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.spec.ECGenParameterSpec;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifies the exact NetherNet WebRTC DataChannel framing pipeline
 * (no 0xFE RakNet byte, length-prefixed BedrockBatchWrapper -> CompressionCodec -> BedrockBatchDecoder -> v3 codec).
 */
class NetherNetPipelineTest {

    @Test
    void fullBedrockJoinFlowOverNetherNetPipelineIncludingCapturedHexRequest() throws Exception {
        MinecraftServer.init();
        MinecraftServer.setOnlineMode(false);
        InstanceContainer instance = MinecraftServer.getInstanceManager().createInstanceContainer(DimensionType.OVERWORLD);
        FlatGenerator flat = new FlatGenerator(Biome.PLAINS, Block.GRASS_BLOCK, Block.DIRT, Block.BEDROCK);
        instance.setGenerator(flat);
        Pos spawnPos = flat.defaultSpawn(DimensionType.OVERWORLD);

        MinecraftServer.getRecipeManager().clear();
        MinecraftServer.getRecipeManager().registerVanillaRecipes();

        EventNode<net.fruitflymc.server.event.Event> testNode = EventNode.all("nethernet-join-test");
        CompletableFuture<Player> spawnedPlayer = new CompletableFuture<>();
        CompletableFuture<Byte> slotChanged = new CompletableFuture<>();
        testNode.addListener(AsyncPlayerConfigurationEvent.class, e -> {
            e.setSpawningInstance(instance);
            e.getPlayer().setRespawnPoint(spawnPos);
        });
        testNode.addListener(PlayerSpawnEvent.class, e -> {
            Player player = e.getPlayer();
            player.setGameMode(net.fruitflymc.server.entity.GameMode.CREATIVE);
            player.getInventory().addItemStack(ItemStack.builder(Material.DIAMOND_SWORD)
                    .enchantment(net.fruitflymc.server.item.enchantment.EnchantmentType.SHARPNESS, 5).build());
            player.getInventory().addItemStack(ItemStack.of(Material.GRASS_BLOCK, 64));
            player.addEffect(net.fruitflymc.server.entity.effect.PotionEffect.of(
                    net.fruitflymc.server.entity.effect.EffectType.NIGHT_VISION, 1, java.time.Duration.ofMinutes(5)));
            player.sendTitle(net.fruitflymc.server.text.Title.title(
                    net.fruitflymc.server.text.Component.text("Fruitfly"),
                    net.fruitflymc.server.text.Component.text("Bedrock Java API")
            ));
            player.showBossBar(net.fruitflymc.server.bossbar.BossBar.bossBar(
                    net.fruitflymc.server.text.Component.text("Welcome"), 1.0f,
                    net.fruitflymc.server.bossbar.BossBar.Color.BLUE));
            net.fruitflymc.server.scoreboard.Sidebar sidebar = new net.fruitflymc.server.scoreboard.Sidebar(
                    net.fruitflymc.server.text.Component.text("FRUITFLY"));
            sidebar.createLine(new net.fruitflymc.server.scoreboard.Sidebar.ScoreboardLine(
                    "line1", net.fruitflymc.server.text.Component.text("Line 1"), 1));
            sidebar.addViewer(player);
            spawnedPlayer.complete(player);
        });
        testNode.addListener(PlayerChangeHeldSlotEvent.class, e -> slotChanged.complete(e.getSlot()));
        MinecraftServer.getGlobalEventHandler().addChild(testNode);

        BedrockServerNetwork net = new BedrockServerNetwork();
        BedrockCodec codec = BedrockCodecRegistry.LATEST_CODEC;

        CompletableFuture<Void> clientSpawned = new CompletableFuture<>();
        List<BedrockPacket> packets = new CopyOnWriteArrayList<>();

        EmbeddedChannel serverChannel = new EmbeddedChannel(
                net.createNetherNetInitializer(new InetSocketAddress("127.0.0.1", 19132))
        );
        EmbeddedChannel clientChannel = new EmbeddedChannel(new BedrockChannelInitializer<BedrockClientSession>() {
            @Override
            protected void preInitChannel(Channel channel) {
                channel.attr(PacketDirection.ATTRIBUTE).set(PacketDirection.SERVER_BOUND);
                channel.pipeline().addLast(BedrockServerNetwork.NetherNetFrameCodec.NAME, BedrockServerNetwork.NetherNetFrameCodec.INSTANCE).addLast(CompressionCodec.NAME, new CompressionCodec(
                                BedrockChannelInitializer.getCompression(PacketCompressionAlgorithm.NONE, 11, true), false));
            }

            @Override
            protected void initPacketCodec(Channel channel) {
                channel.pipeline().addLast(BedrockPacketCodec.NAME, new BedrockPacketCodec_v3());
            }

            @Override
            protected BedrockPeer createPeer(Channel channel) {
                return new BedrockPeer(channel, this::createSession) {
                    @Override
                    public int getRakVersion() {
                        return 11;
                    }
                };
            }

            @Override
            public BedrockClientSession createSession0(BedrockPeer peer, int subClientId) {
                return new BedrockClientSession(peer, subClientId);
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
                            KeyPairGenerator kpg = KeyPairGenerator.getInstance("EC");
                            kpg.initialize(new ECGenParameterSpec("secp384r1"));
                            KeyPair kp = kpg.generateKeyPair();
                            String pubB64 = Base64.getEncoder().encodeToString(kp.getPublic().getEncoded());

                            JsonWebSignature authJws = new JsonWebSignature();
                            authJws.setAlgorithmHeaderValue("ES384");
                            authJws.setHeader("x5u", pubB64);
                            authJws.setKey(kp.getPrivate());
                            authJws.setPayload("{\"xname\":\"Zerosio\",\"xid\":\"2535451977055722\"}");
                            login.setAuthPayload(new TokenPayload(authJws.getCompactSerialization(), AuthType.FULL));

                            JsonWebSignature clientJws = new JsonWebSignature();
                            clientJws.setAlgorithmHeaderValue("ES384");
                            clientJws.setHeader("x5u", pubB64);
                            clientJws.setKey(kp.getPrivate());
                            clientJws.setPayload("{\"DeviceId\":\"dev1\",\"SelfSignedId\":\"" + UUID.randomUUID() + "\",\"SkinId\":\"s1\"}");
                            login.setClientJwt(clientJws.getCompactSerialization());

                            session.sendPacketImmediately(login);
                        } catch (Throwable t) {
                            clientSpawned.completeExceptionally(t);
                        }
                        return PacketSignal.HANDLED;
                    }

                    @Override
                    public PacketSignal handle(ResourcePacksInfoPacket packet) {
                        ResourcePackClientResponsePacket resp = new ResourcePackClientResponsePacket();
                        resp.setStatus(ResourcePackClientResponsePacket.Status.HAVE_ALL_PACKS);
                        session.sendPacketImmediately(resp);
                        return PacketSignal.HANDLED;
                    }

                    @Override
                    public PacketSignal handle(ResourcePackStackPacket packet) {
                        ResourcePackClientResponsePacket resp = new ResourcePackClientResponsePacket();
                        resp.setStatus(ResourcePackClientResponsePacket.Status.COMPLETED);
                        session.sendPacketImmediately(resp);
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
                        session.sendPacketImmediately(radius);
                        return PacketSignal.HANDLED;
                    }

                    @Override
                    public PacketSignal handle(PlayStatusPacket packet) {
                        if (packet.getStatus() == PlayStatusPacket.Status.PLAYER_SPAWN) {
                            MobEquipmentPacket equip = new MobEquipmentPacket();
                            equip.setRuntimeEntityId(1L);
                            equip.setContainerId(0);
                            equip.setInventorySlot(5);
                            equip.setHotbarSlot(5);
                            equip.setItem(ItemStack.of(Material.GRASS_BLOCK).toBedrockItemData());
                            session.sendPacketImmediately(equip);
                            clientSpawned.complete(null);
                        }
                        return PacketSignal.HANDLED;
                    }
                });
            }
        });

        try {
            // RequestNetworkSettingsPacket(193) framed over NetherNet ReliableDataChannel for latest protocol (2259 = 1.26.70)
            ByteBuf capturedRequest = Unpooled.buffer();
            org.cloudburstmc.protocol.common.util.VarInts.writeUnsignedInt(capturedRequest, 193);
            capturedRequest.writeInt(codec.getProtocolVersion());
            ByteBuf framed = Unpooled.buffer();
            org.cloudburstmc.protocol.common.util.VarInts.writeUnsignedInt(framed, capturedRequest.readableBytes());
            framed.writeBytes(capturedRequest);
            capturedRequest.release();
            serverChannel.writeInbound(framed);

            // Pump frames between embedded server and client channels until player spawns and sends MobEquipmentPacket
            for (int step = 0; step < 100 && (!clientSpawned.isDone() || !slotChanged.isDone()); step++) {
                boolean moved = false;
                Object out;
                while ((out = serverChannel.readOutbound()) != null) {
                    moved = true;
                    clientChannel.writeInbound(out);
                }
                while ((out = clientChannel.readOutbound()) != null) {
                    moved = true;
                    serverChannel.writeInbound(out);
                }
                clientChannel.runPendingTasks();
                serverChannel.runPendingTasks();
                if (!moved) {
                    Thread.sleep(20);
                }
            }

            clientSpawned.get(5, TimeUnit.SECONDS);
            Player player = spawnedPlayer.get(5, TimeUnit.SECONDS);
            assertEquals("Zerosio", player.getUsername());
            assertEquals((byte) 5, slotChanged.get(5, TimeUnit.SECONDS));
            assertTrue(packets.stream().anyMatch(NetworkSettingsPacket.class::isInstance), "Expected NetworkSettingsPacket");
            assertTrue(packets.stream().anyMatch(JigsawStructureDataPacket.class::isInstance), "Expected JigsawStructureDataPacket");
            assertTrue(packets.stream().anyMatch(VoxelShapesPacket.class::isInstance), "Expected VoxelShapesPacket");
            assertTrue(packets.stream().anyMatch(StartGamePacket.class::isInstance), "Expected StartGamePacket");
            assertTrue(packets.stream().anyMatch(CreativeContentPacket.class::isInstance), "Expected CreativeContentPacket");
            assertTrue(packets.stream().anyMatch(CraftingDataPacket.class::isInstance), "Expected CraftingDataPacket");
            assertTrue(packets.stream().anyMatch(InventoryContentPacket.class::isInstance), "Expected InventoryContentPacket");
            assertTrue(packets.stream().anyMatch(SetEntityDataPacket.class::isInstance), "Expected SetEntityDataPacket");
            assertTrue(packets.stream().anyMatch(SetTimePacket.class::isInstance), "Expected SetTimePacket");
            assertTrue(packets.stream().anyMatch(BossEventPacket.class::isInstance), "Expected BossEventPacket");
            assertTrue(packets.stream().anyMatch(SetScorePacket.class::isInstance), "Expected SetScorePacket");
            assertTrue(packets.stream().anyMatch(LevelChunkPacket.class::isInstance), "Expected LevelChunkPacket");

            StartGamePacket startGame = packets.stream()
                    .filter(StartGamePacket.class::isInstance)
                    .map(StartGamePacket.class::cast)
                    .findFirst().orElseThrow();
            assertFalse(startGame.getBlockProperties().isEmpty(), "Expected vanilla data-driven blocks in StartGamePacket");
            assertEquals(
                    BedrockBlockPalette.computeHash("minecraft:bedrock", Map.of("infiniburn_bit", "false")),
                    BedrockBlockPalette.runtimeId(Block.BEDROCK),
                    "Block.BEDROCK must carry canonical default states"
            );

            int jigsawIdx = -1;
            int voxelIdx = -1;
            int startGameIdx = -1;
            for (int i = 0; i < packets.size(); i++) {
                if (packets.get(i) instanceof JigsawStructureDataPacket && jigsawIdx < 0) jigsawIdx = i;
                if (packets.get(i) instanceof VoxelShapesPacket && voxelIdx < 0) voxelIdx = i;
                if (packets.get(i) instanceof StartGamePacket && startGameIdx < 0) startGameIdx = i;
            }
            assertTrue(jigsawIdx >= 0 && voxelIdx > jigsawIdx && startGameIdx > voxelIdx,
                    "Expected JigsawStructureData -> VoxelShapes -> StartGame order (jigsaw=" + jigsawIdx + ", voxel=" + voxelIdx + ", startGame=" + startGameIdx + ")");
        } finally {
            MinecraftServer.getGlobalEventHandler().removeChild(testNode);
            clientChannel.finishAndReleaseAll();
            serverChannel.finishAndReleaseAll();
            MinecraftServer.stopCleanly();
        }
    }
}
