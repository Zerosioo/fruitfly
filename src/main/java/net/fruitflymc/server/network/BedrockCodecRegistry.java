package net.fruitflymc.server.network;

import org.cloudburstmc.protocol.bedrock.codec.BedrockCodec;
import org.cloudburstmc.protocol.bedrock.codec.v786.Bedrock_v786;
import org.cloudburstmc.protocol.bedrock.codec.v800.Bedrock_v800;
import org.cloudburstmc.protocol.bedrock.codec.v818.Bedrock_v818;
import org.cloudburstmc.protocol.bedrock.codec.v819.Bedrock_v819;
import org.cloudburstmc.protocol.bedrock.codec.v827.Bedrock_v827;
import org.cloudburstmc.protocol.bedrock.codec.v844.Bedrock_v844;
import org.cloudburstmc.protocol.bedrock.codec.v859.Bedrock_v859;
import org.cloudburstmc.protocol.bedrock.codec.v860.Bedrock_v860;
import org.cloudburstmc.protocol.bedrock.codec.v898.Bedrock_v898;
import org.cloudburstmc.protocol.bedrock.codec.v924.Bedrock_v924;
import org.cloudburstmc.protocol.bedrock.codec.v944.Bedrock_v944;
import org.cloudburstmc.protocol.bedrock.codec.v975.Bedrock_v975;
import org.cloudburstmc.protocol.bedrock.codec.v1001.Bedrock_v1001;
import org.cloudburstmc.protocol.bedrock.codec.v2168.Bedrock_v2168;
import org.cloudburstmc.protocol.bedrock.codec.v2169.Bedrock_v2169;
import org.cloudburstmc.protocol.bedrock.codec.v2193.Bedrock_v2193;
import org.cloudburstmc.protocol.bedrock.codec.v2225.Bedrock_v2225;
import org.cloudburstmc.protocol.bedrock.codec.v2259.Bedrock_v2259;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Registry of supported Minecraft: Bedrock Edition protocol codecs.
 */
public final class BedrockCodecRegistry {

    public static final BedrockCodec LATEST_CODEC = Bedrock_v2259.CODEC;

    private static final Map<Integer, BedrockCodec> CODECS = new ConcurrentHashMap<>();

    static {
        register(Bedrock_v786.CODEC);
        register(Bedrock_v800.CODEC);
        register(Bedrock_v818.CODEC);
        register(Bedrock_v819.CODEC);
        register(Bedrock_v827.CODEC);
        register(Bedrock_v844.CODEC);
        register(Bedrock_v859.CODEC);
        register(Bedrock_v860.CODEC);
        register(Bedrock_v898.CODEC);
        register(Bedrock_v924.CODEC);
        register(Bedrock_v944.CODEC);
        register(Bedrock_v975.CODEC);
        register(Bedrock_v1001.CODEC);
        register(Bedrock_v2168.CODEC);
        register(Bedrock_v2169.CODEC);
        register(Bedrock_v2193.CODEC);
        register(Bedrock_v2225.CODEC);
        register(Bedrock_v2259.CODEC);
    }

    private BedrockCodecRegistry() {
    }

    public static void register(@NotNull BedrockCodec codec) {
        CODECS.put(codec.getProtocolVersion(), codec);
    }

    public static @Nullable BedrockCodec getCodec(int protocolVersion) {
        return CODECS.get(protocolVersion);
    }
}
