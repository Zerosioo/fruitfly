package net.fruitflymc.server.network;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.buffer.ByteBuf;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioDatagramChannel;
import io.netty.handler.codec.MessageToMessageCodec;
import net.fruitflymc.server.MinecraftServer;
import net.fruitflymc.server.event.EventDispatcher;
import net.fruitflymc.server.event.server.ServerListPingEvent;
import org.cloudburstmc.netty.channel.nethernet.NetherNetChannelFactory;
import org.cloudburstmc.netty.channel.nethernet.config.NetherChannelOption;
import org.cloudburstmc.netty.channel.nethernet.signaling.NetherNetHTTPServerSignaling;
import org.cloudburstmc.netty.channel.nethernet.signaling.PongData;
import org.cloudburstmc.netty.channel.raknet.RakChannelFactory;
import org.cloudburstmc.netty.channel.raknet.config.RakChannelOption;
import org.cloudburstmc.netty.util.nethernet.OperatorIdentity;
import org.cloudburstmc.protocol.bedrock.BedrockPeer;
import org.cloudburstmc.protocol.bedrock.BedrockPong;
import org.cloudburstmc.protocol.bedrock.BedrockServerSession;
import org.cloudburstmc.protocol.bedrock.BedrockSessionFactory;
import org.cloudburstmc.protocol.bedrock.PacketDirection;
import org.cloudburstmc.protocol.bedrock.data.PacketCompressionAlgorithm;
import org.cloudburstmc.protocol.bedrock.netty.BedrockBatchWrapper;
import org.cloudburstmc.protocol.bedrock.netty.codec.compression.CompressionCodec;
import org.cloudburstmc.protocol.bedrock.netty.codec.packet.BedrockPacketCodec;
import org.cloudburstmc.protocol.bedrock.netty.codec.packet.BedrockPacketCodec_v3;
import org.cloudburstmc.protocol.bedrock.netty.initializer.BedrockChannelInitializer;
import org.cloudburstmc.protocol.bedrock.netty.initializer.BedrockServerInitializer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.SecretKey;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Multi-transport Bedrock Netty server network supporting {@link NetworkTransport#RAKNET},
 * {@link NetworkTransport#NETHERNET}, or both simultaneously.
 */
public final class BedrockServerNetwork {

    private static final Logger LOGGER = LoggerFactory.getLogger(BedrockServerNetwork.class);

    private final long serverId = ThreadLocalRandom.current().nextLong();
    private @Nullable EventLoopGroup eventLoopGroup;
    private @Nullable Channel rakNetChannel;
    private @Nullable Channel netherNetChannel;
    private @Nullable NetherNetHTTPServerSignaling netherNetSignaling;
    private @Nullable SocketAddress primaryAddress;
    private volatile Set<NetworkTransport> activeTransports = EnumSet.of(NetworkTransport.RAKNET);

    public void bind(@NotNull SocketAddress address) {
        bind(address, MinecraftServer.getTransports(), MinecraftServer.getNetherNetConfig());
    }

    public void bind(
            @NotNull SocketAddress address,
            @NotNull Set<NetworkTransport> transports,
            @NotNull NetherNetConfig netherNetConfig
    ) {
        Objects.requireNonNull(address, "address");
        Objects.requireNonNull(transports, "transports");
        Objects.requireNonNull(netherNetConfig, "netherNetConfig");

        Set<NetworkTransport> selected = transports.isEmpty()
                ? EnumSet.of(NetworkTransport.RAKNET)
                : EnumSet.copyOf(transports);
        this.activeTransports = Collections.unmodifiableSet(selected);
        this.primaryAddress = address;
        this.eventLoopGroup = new NioEventLoopGroup();

        if (selected.contains(NetworkTransport.RAKNET)) {
            bindRakNet(address);
        }
        if (selected.contains(NetworkTransport.NETHERNET)) {
            bindNetherNet(address, netherNetConfig);
        }
    }

    private void bindRakNet(@NotNull SocketAddress address) {
        BedrockPong pong = buildRakPong(address);
        this.rakNetChannel = new ServerBootstrap().channelFactory(RakChannelFactory.server(NioDatagramChannel.class)).option(RakChannelOption.RAK_ADVERTISEMENT, pong.toByteBuf()).group(eventLoopGroup).childHandler(new BedrockServerInitializer() {
                    @Override
                    protected void postInitChannel(Channel channel) throws Exception {
                        super.postInitChannel(channel);
                        channel.pipeline().addLast("fruitfly-exception-logger", new io.netty.channel.ChannelDuplexHandler() {
                            @Override
                            public void exceptionCaught(io.netty.channel.ChannelHandlerContext ctx, Throwable cause) {
                                LOGGER.warn("[Network] RakNet pipeline error from {}", ctx.channel().remoteAddress(), cause);
                            }
                        });
                    }

                    @Override
                    protected void initSession(BedrockServerSession session) {
                        LOGGER.info("[Network] Session opened via RakNet: {}", session.getSocketAddress());
                        BedrockPlayerConnection connection = new BedrockPlayerConnection(session);
                        session.setPacketHandler(connection);
                        refreshAdvertisement(address);
                    }
                }).bind(address).syncUninterruptibly().channel();

        LOGGER.info("[Network] RakNet listener active on {}", rakNetChannel.localAddress());
    }

    private void bindNetherNet(@NotNull SocketAddress address, @NotNull NetherNetConfig config) {
        SocketAddress signalingAddr = config.signalingAddress() != null ? config.signalingAddress() : address;
        NetherNetHTTPServerSignaling.Builder signalingBuilder = new NetherNetHTTPServerSignaling.Builder().setIceOnLocalPort(config.iceOnLocalPort()).setServeHttp(config.serveHttp()).setRequiresTls(config.requiresTls()).setMotd(buildNetherPong(signalingAddr)).setMotdProvider((networkId, remote, clientInfo) -> buildNetherPong(signalingAddr));

        if (config.identityKeyFile() != null) {
            signalingBuilder.setIdentityPem(config.identityKeyFile().toFile(), config.domain());
        } else {
            try {
                signalingBuilder.setIdentity(OperatorIdentity.generate(config.domain()));
            } catch (Exception e) {
                throw new IllegalStateException("Failed to generate NetherNet server identity", e);
            }
        }
        if (!config.advertisedAddresses().isEmpty()) {
            signalingBuilder.setAdvertisedAddresses(config.advertisedAddresses());
        }
        if (!config.stunServers().isEmpty()) {
            signalingBuilder.setStunServers(config.stunServers());
        }

        NetherNetHTTPServerSignaling signaling = signalingBuilder.build();
        this.netherNetSignaling = signaling;

        ServerBootstrap bootstrap = new ServerBootstrap().channelFactory(NetherNetChannelFactory.server(signaling)).group(eventLoopGroup).childHandler(new NetherNetServerInitializer(signalingAddr));

        if (config.icePort() > 0) {
            String host = signalingAddr instanceof InetSocketAddress inet
                    ? inet.getAddress().getHostAddress()
                    : "0.0.0.0";
            bootstrap.option(NetherChannelOption.NETHER_SERVER_ICE_ADDRESS, new InetSocketAddress(host, config.icePort()));
        }

        this.netherNetChannel = bootstrap.bind(signalingAddr).syncUninterruptibly().channel();

        LOGGER.info("[Network] NetherNet WebRTC listener active on {} (networkId={})",
                netherNetChannel.localAddress(), signaling.getLocalNetworkId());
    }

    public void refreshAdvertisement(@NotNull SocketAddress address) {
        Channel rak = this.rakNetChannel;
        if (rak != null && rak.isActive()) {
            rak.config().setOption(RakChannelOption.RAK_ADVERTISEMENT, buildRakPong(address).toByteBuf());
        }
        NetherNetHTTPServerSignaling sig = this.netherNetSignaling;
        if (sig != null && sig.isActive()) {
            sig.setAdvertisementData(buildNetherPong(address));
        }
    }

    private ServerListPingEvent firePingEvent(@NotNull SocketAddress address) {
        ServerListPingEvent pingEvent = new ServerListPingEvent(
                address,
                MinecraftServer.getMotd(),
                MinecraftServer.getBrandName(),
                MinecraftServer.getConnectionManager().getOnlinePlayerCount(),
                MinecraftServer.getMaxPlayers()
        );
        EventDispatcher.call(pingEvent);
        return pingEvent;
    }

    private BedrockPong buildRakPong(@NotNull SocketAddress address) {
        ServerListPingEvent pingEvent = firePingEvent(address);
        return new BedrockPong().edition("MCPE").motd(pingEvent.getMotd()).subMotd(pingEvent.getSubMotd()).playerCount(pingEvent.getPlayerCount()).maximumPlayerCount(pingEvent.getMaxPlayers()).gameType(pingEvent.getGameType()).protocolVersion(BedrockCodecRegistry.LATEST_CODEC.getProtocolVersion()).version(BedrockCodecRegistry.LATEST_CODEC.getMinecraftVersion()).serverId(serverId).ipv4Port(MinecraftServer.getPort()).ipv6Port(MinecraftServer.getPort());
    }

    private PongData buildNetherPong(@NotNull SocketAddress address) {
        ServerListPingEvent pingEvent = firePingEvent(address);
        return new PongData.Builder().setServerName(pingEvent.getMotd()).setLevelName(pingEvent.getSubMotd()).setProtocol(BedrockCodecRegistry.LATEST_CODEC.getProtocolVersion()).setVersion(BedrockCodecRegistry.LATEST_CODEC.getMinecraftVersion()).setPlayerCount(pingEvent.getPlayerCount()).setMaxPlayerCount(pingEvent.getMaxPlayers()).setGameType(1).setOnlineAuth(MinecraftServer.isOnlineMode()).setSelfSignedAuth(!MinecraftServer.isOnlineMode()).build();
    }

    public boolean isOpen() {
        return (rakNetChannel != null && rakNetChannel.isActive())
                || (netherNetChannel != null && netherNetChannel.isActive());
    }

    public @NotNull Set<NetworkTransport> getActiveTransports() {
        return activeTransports;
    }

    public @Nullable String getNetherNetNetworkId() {
        return netherNetSignaling != null ? netherNetSignaling.getLocalNetworkId() : null;
    }

    public @Nullable SocketAddress getRakNetLocalAddress() {
        return rakNetChannel != null ? rakNetChannel.localAddress() : null;
    }

    public @Nullable SocketAddress getNetherNetLocalAddress() {
        return netherNetChannel != null ? netherNetChannel.localAddress() : null;
    }

    public void shutdown() {
        if (rakNetChannel != null) {
            rakNetChannel.close().syncUninterruptibly();
            rakNetChannel = null;
        }
        if (netherNetChannel != null) {
            netherNetChannel.close().syncUninterruptibly();
            netherNetChannel = null;
        }
        if (netherNetSignaling != null) {
            netherNetSignaling.close();
            netherNetSignaling = null;
        }
        if (eventLoopGroup != null) {
            eventLoopGroup.shutdownGracefully().syncUninterruptibly();
            eventLoopGroup = null;
        }
    }

    @NotNull ChannelInitializer<Channel> createNetherNetInitializer(@NotNull SocketAddress signalingAddr) {
        return new NetherNetServerInitializer(signalingAddr);
    }

    private final class NetherNetServerInitializer extends BedrockServerInitializer {
        private final SocketAddress signalingAddr;

        private NetherNetServerInitializer(SocketAddress signalingAddr) {
            this.signalingAddr = signalingAddr;
        }

        @Override
        protected void preInitChannel(Channel channel) {
            channel.attr(PacketDirection.ATTRIBUTE).set(PacketDirection.CLIENT_BOUND);
            // NetherNet delivers each WebRTC data-channel message as a raw ByteBuf batch without RakNet's 0xFE byte,
            // starting with NOOP compression until RequestNetworkSettingsPacket negotiates ZLIB/SNAPPY.
            channel.pipeline().addLast(NetherNetFrameCodec.NAME, NetherNetFrameCodec.INSTANCE).addLast(
                            CompressionCodec.NAME,
                            new CompressionCodec(BedrockChannelInitializer.getCompression(PacketCompressionAlgorithm.NONE, 11, true), false)
                    );
        }

        @Override
        protected void initPacketCodec(Channel channel) {
            channel.pipeline().addLast(BedrockPacketCodec.NAME, new BedrockPacketCodec_v3());
        }

        @Override
        protected BedrockPeer createPeer(Channel channel) {
            return new NetherNetPeer(channel, this::createSession);
        }

        @Override
        protected void postInitChannel(Channel channel) throws Exception {
            super.postInitChannel(channel);
            if (channel.pipeline().get("fruitfly-exception-logger") == null) {
                channel.pipeline().addLast("fruitfly-exception-logger", new io.netty.channel.ChannelDuplexHandler() {
                    @Override
                    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
                        LOGGER.warn("[Network] NetherNet pipeline error from {}", ctx.channel().remoteAddress(), cause);
                    }
                });
            }
        }

        @Override
        protected void initSession(BedrockServerSession session) {
            LOGGER.info("[Network] Session opened via NetherNet: {}", session.getSocketAddress());
            BedrockPlayerConnection connection = new BedrockPlayerConnection(session);
            session.setPacketHandler(connection);
            refreshAdvertisement(primaryAddress != null ? primaryAddress : signalingAddr);
        }
    }

    /**
     * Bridges raw {@link ByteBuf} messages from a NetherNet WebRTC data channel into
     * {@link BedrockBatchWrapper} instances expected by {@link CompressionCodec} and
     * {@link org.cloudburstmc.protocol.bedrock.netty.codec.batch.BedrockBatchDecoder}
     * (analogous to {@link org.cloudburstmc.protocol.bedrock.netty.codec.FrameIdCodec} for RakNet, without 0xFE).
     */
    @ChannelHandler.Sharable
    static final class NetherNetFrameCodec extends MessageToMessageCodec<ByteBuf, BedrockBatchWrapper> {
        static final String NAME = "nethernet-frame-codec";
        static final NetherNetFrameCodec INSTANCE = new NetherNetFrameCodec();

        @Override
        protected void encode(ChannelHandlerContext ctx, BedrockBatchWrapper msg, List<Object> out) {
            if (msg.getCompressed() == null) {
                throw new IllegalStateException("Bedrock batch was not compressed");
            }
            out.add(msg.getCompressed().retainedSlice());
        }

        @Override
        protected void decode(ChannelHandlerContext ctx, ByteBuf msg, List<Object> out) {
            if (!msg.isReadable()) {
                return;
            }
            out.add(BedrockBatchWrapper.newInstance(msg.readRetainedSlice(msg.readableBytes()), null));
        }
    }

    /**
     * {@link BedrockPeer} specialization for NetherNet: reports RakNet-equivalent protocol 11 for
     * compression strategy selection and treats Bedrock encryption as a no-op because DTLS already
     * encrypts the underlying WebRTC data channels.
     */
    private static final class NetherNetPeer extends BedrockPeer {
        private static final int EQUIVALENT_RAK_VERSION = 11;

        private NetherNetPeer(Channel channel, BedrockSessionFactory sessionFactory) {
            super(channel, sessionFactory);
        }

        @Override
        public void enableEncryption(SecretKey secretKey) {
            // WebRTC DTLS already encrypts NetherNet traffic.
        }

        @Override
        public int getRakVersion() {
            return EQUIVALENT_RAK_VERSION;
        }
    }
}
