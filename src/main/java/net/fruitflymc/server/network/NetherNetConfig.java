package net.fruitflymc.server.network;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.net.InetSocketAddress;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

/**
 * Configuration for the NetherNet WebRTC + HTTP signaling transport, matching
 * CloudburstMC {@code NetherNetHTTPServerSignaling}.
 */
public record NetherNetConfig(
        @Nullable InetSocketAddress signalingAddress,
        @Nullable Path identityKeyFile,
        @NotNull String domain,
        int icePort,
        boolean iceOnLocalPort,
        @NotNull List<String> advertisedAddresses,
        @NotNull List<String> stunServers,
        boolean requiresTls,
        boolean serveHttp
) {

    public NetherNetConfig {
        domain = (domain == null || domain.isBlank()) ? "self" : domain;
        advertisedAddresses = advertisedAddresses == null ? List.of() : List.copyOf(advertisedAddresses);
        stunServers = stunServers == null ? List.of() : List.copyOf(stunServers);
    }

    public static @NotNull NetherNetConfig defaults() {
        return builder().build();
    }

    public static @NotNull Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private @Nullable InetSocketAddress signalingAddress;
        private @Nullable Path identityKeyFile;
        private String domain = "self";
        private int icePort = 0;
        private boolean iceOnLocalPort = true;
        private List<String> advertisedAddresses = List.of();
        private List<String> stunServers = List.of();
        private boolean requiresTls = false;
        private boolean serveHttp = true;

        public @NotNull Builder signalingAddress(@Nullable InetSocketAddress signalingAddress) {
            this.signalingAddress = signalingAddress;
            return this;
        }

        public @NotNull Builder signalingAddress(@NotNull String host, int port) {
            this.signalingAddress = new InetSocketAddress(Objects.requireNonNull(host), port);
            return this;
        }

        public @NotNull Builder identityKeyFile(@Nullable Path identityKeyFile) {
            this.identityKeyFile = identityKeyFile;
            return this;
        }

        public @NotNull Builder domain(@NotNull String domain) {
            this.domain = Objects.requireNonNull(domain);
            return this;
        }

        public @NotNull Builder icePort(int icePort) {
            this.icePort = Math.max(0, icePort);
            return this;
        }

        public @NotNull Builder iceOnLocalPort(boolean iceOnLocalPort) {
            this.iceOnLocalPort = iceOnLocalPort;
            return this;
        }

        public @NotNull Builder advertisedAddresses(@NotNull List<String> advertisedAddresses) {
            this.advertisedAddresses = List.copyOf(advertisedAddresses);
            return this;
        }

        public @NotNull Builder stunServers(@NotNull List<String> stunServers) {
            this.stunServers = List.copyOf(stunServers);
            return this;
        }

        public @NotNull Builder requiresTls(boolean requiresTls) {
            this.requiresTls = requiresTls;
            return this;
        }

        public @NotNull Builder serveHttp(boolean serveHttp) {
            this.serveHttp = serveHttp;
            return this;
        }

        public @NotNull NetherNetConfig build() {
            return new NetherNetConfig(
                    signalingAddress,
                    identityKeyFile,
                    domain,
                    icePort,
                    iceOnLocalPort,
                    advertisedAddresses,
                    stunServers,
                    requiresTls,
                    serveHttp
            );
        }
    }
}
