package net.fruitflymc.server;

import net.fruitflymc.server.coordinate.Pos;
import net.fruitflymc.server.entity.Player;
import net.fruitflymc.server.event.*;
import net.fruitflymc.server.event.player.PlayerChatEvent;
import net.fruitflymc.server.event.player.PlayerMoveEvent;
import net.fruitflymc.server.event.trait.PlayerEvent;
import net.fruitflymc.server.network.PlayerConnection;
import net.fruitflymc.server.text.Component;
import org.cloudburstmc.protocol.bedrock.packet.BedrockPacket;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class EventSystemTest {

    @Test
    void hierarchicalEventNodeFilteringCancellationAndExpiry() {
        MinecraftServer.init();
        GlobalEventHandler global = MinecraftServer.getGlobalEventHandler();

        Player alice = new Player(new StubConnection(), UUID.randomUUID(), "Alice");
        Player bob = new Player(new StubConnection(), UUID.randomUUID(), "Bob");

        EventNode<PlayerEvent> aliceNode = EventNode.value("alice-only", EventFilter.PLAYER, alice);
        AtomicInteger aliceCount = new AtomicInteger();
        aliceNode.addListener(PlayerChatEvent.class, e -> {
            aliceCount.incrementAndGet();
            if (e.getRawMessage().equals("block")) {
                e.setCancelled(true);
            }
        });
        global.addChild(aliceNode);

        AtomicInteger oneShot = new AtomicInteger();
        global.addListener(EventListener.builder(PlayerMoveEvent.class).expireCount(1).handler(e -> oneShot.incrementAndGet()).build());

        PlayerChatEvent aliceChat = new PlayerChatEvent(alice, List.of(alice, bob), "block");
        global.call(aliceChat);
        assertTrue(aliceChat.isCancelled());
        assertEquals(1, aliceCount.get());

        PlayerChatEvent bobChat = new PlayerChatEvent(bob, List.of(alice, bob), "hello");
        global.call(bobChat);
        assertFalse(bobChat.isCancelled());
        assertEquals(1, aliceCount.get());

        global.call(new PlayerMoveEvent(alice, new Pos(1, 64, 1), true));
        global.call(new PlayerMoveEvent(alice, new Pos(2, 64, 2), true));
        assertEquals(1, oneShot.get());

        global.removeChild(aliceNode);
    }

    static final class StubConnection extends PlayerConnection {
        @Override
        public void sendPacket(@NotNull BedrockPacket packet) {}

        @Override
        public void sendPacketImmediately(@NotNull BedrockPacket packet) {}

        @Override
        public void disconnect(@NotNull Component reason) {}

        @Override
        public boolean isOnline() {
            return true;
        }

        @Override
        public @NotNull SocketAddress getRemoteAddress() {
            return new InetSocketAddress("127.0.0.1", 19132);
        }
    }
}
