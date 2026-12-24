package net.fruitflymc.server.network;

/**
 * Bedrock transport layer backends supported by Fruitfly.
 */
public enum NetworkTransport {
    /**
     * Traditional RakNet over UDP (port 19132 by default).
     */
    RAKNET("raknet"),
    /**
     * NetherNet WebRTC/ICE over UDP with HTTP/HTTPS signaling over TCP.
     */
    NETHERNET("nethernet");

    private final String id;

    NetworkTransport(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public static NetworkTransport fromName(String name) {
        if (name == null) {
            throw new IllegalArgumentException("Transport name must not be null");
        }
        return switch (name.trim().toLowerCase()) {
            case "raknet" -> RAKNET;
            case "nethernet" -> NETHERNET;
            default -> throw new IllegalArgumentException("Unknown network transport: " + name);
        };
    }
}
