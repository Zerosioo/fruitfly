<div align="center">

# Fruitfly

**A high-performance, embeddable Minecraft: Bedrock Edition server library for Java 25.**

[![Java 25](https://img.shields.io/badge/Java-25-orange?style=for-the-badge&logo=openjdk)](https://openjdk.org/projects/jdk/25/)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue?style=for-the-badge)](LICENSE)
[![Bedrock Protocol](https://img.shields.io/badge/Bedrock-v786%20--%20v2259-brightgreen?style=for-the-badge)](#protocol-support)
[![Transport](https://img.shields.io/badge/Transport-RakNet%20%7C%20NetherNet-purple?style=for-the-badge)](#network-transports)

</div>

---

**Fruitfly** is a modular, zero-bloat `java-library` for building custom **Minecraft: Bedrock Edition** servers, minigame backends, lobbies, and proxy-connected game nodes in modern Java. Rather than shipping a rigid standalone server JAR with a plugin loader, Fruitfly gives you direct programmatic control over networking, world generation, entities, inventories, redstone, and events.

---

## Highlights

- **Dual-Stack Networking (`RakNet` & `NetherNet`)** — Built on Netty and CloudburstMC Protocol. Switch between classic RakNet UDP, WebRTC-based NetherNet, or run both simultaneously with a single API call.
- **Multi-Version Protocol Registry** — Supports Bedrock protocols from `v786` up to `v2259` out of the box with automatic client negotiation.
- **Bedrock LevelDB & `.mcworld` Persistence** — Pure-Java MCDB/LevelDB world loader (`MCDBChunkLoader`), `level.dat` serialization, legacy pre-1.13 block state upgrading, and direct `.mcworld` archive import/export (`McWorldArchive`).
- **Rich World & Block Engine** — Flyweight `Block` states backed by vanilla `block_states.nbt`, `voxel_shapes.nbt`, 41 block geometry/collision models, Fortune & Silk Touch break calculation, custom data-driven blocks (`CustomBlockDefinition`), automatic client resource pack generation (`PackBuilder`), gravity blocks, weather & thunderstorm lightning, and Nether/End portals.
- **Redstone Simulation** — Strong/weak power conduction, wire attenuation (`15..0`) with vertical step-up/down, redstone torches with 8-off burnout/recovery, repeaters with delay & locking, comparators (compare & subtract), observers, pistons, lamps, doors/trapdoors/fence gates, levers, buttons, and TNT priming.
- **Event-Driven Architecture** — Hierarchical `EventNode<E>` tree with typed `EventFilter`s, cancellable events, and a declarative `Command` builder with typed arguments and client command auto-completion.
- **Full Survival & Gameplay Systems** — Server-authoritative `ItemStackRequest` inventory handling, hunger/saturation/exhaustion, natural regeneration & starvation, drowning, fall/fire/lava/void damage, XP & levels, potion effects, projectiles, explosions, and bed sleeping.
- **Bedrock-Native UI & Tooling** — `SimpleForm`, `ModalForm`, `CustomForm`, `Dialogue` (NPC menus), `BossBar`, `Sidebar` scoreboards, `Title`, `HudElement` visibility control, and world-space `DebugShape` rendering.

---

## Quickstart

### Gradle (Kotlin DSL)

```kotlin
repositories {
    mavenCentral()
    maven("https://repo.opencollab.dev/maven-snapshots/")
    maven("https://repo.opencollab.dev/maven-releases/")
}

dependencies {
    implementation("net.fruitflymc:fruitfly:1.0.0")
}
```

### Minimal Server

```java
import net.fruitflymc.server.MinecraftServer;
import net.fruitflymc.server.coordinate.Pos;
import net.fruitflymc.server.entity.GameMode;
import net.fruitflymc.server.event.GlobalEventHandler;
import net.fruitflymc.server.event.player.AsyncPlayerConfigurationEvent;
import net.fruitflymc.server.event.player.PlayerSpawnEvent;
import net.fruitflymc.server.instance.DimensionType;
import net.fruitflymc.server.instance.InstanceContainer;
import net.fruitflymc.server.instance.InstanceManager;
import net.fruitflymc.server.instance.generator.FlatGenerator;
import net.fruitflymc.server.network.NetworkTransport;
import net.fruitflymc.server.text.Component;
import net.fruitflymc.server.text.NamedTextColor;

import java.nio.file.Path;

public final class ExampleServer {
    public static void main(String[] args) {
        // Choose RAKNET, NETHERNET, or both
        MinecraftServer.setTransport(NetworkTransport.RAKNET);

        MinecraftServer server = MinecraftServer.init();
        MinecraftServer.setMotd("Fruitfly Server");

        InstanceManager instances = MinecraftServer.getInstanceManager();
        InstanceContainer world = instances.createInstanceContainer(DimensionType.OVERWORLD, Path.of("world"));
        world.setGenerator(FlatGenerator.defaultOverworld());

        MinecraftServer.getRecipeManager().registerVanillaRecipes();

        GlobalEventHandler events = MinecraftServer.getGlobalEventHandler();
        events.addListener(AsyncPlayerConfigurationEvent.class, event -> {
            event.setSpawningInstance(world);
            event.getPlayer().setRespawnPoint(new Pos(0, -60, 0));
        });
        events.addListener(PlayerSpawnEvent.class, event -> {
            event.getPlayer().setGameMode(GameMode.CREATIVE);
            event.getPlayer().sendMessage(Component.text("Welcome to Fruitfly!", NamedTextColor.AQUA));
        });

        server.start("0.0.0.0", 19132);
    }
}
```

---

## Network Transports

Fruitfly supports switching or combining transports before calling `server.start(...)`:

```java
// Classic RakNet UDP (default)
MinecraftServer.setTransport(NetworkTransport.RAKNET);

// WebRTC-based NetherNet with built-in HTTP signaling
MinecraftServer.setTransport(NetworkTransport.NETHERNET);

// Run both simultaneously on the same server
MinecraftServer.setTransport(NetworkTransport.RAKNET, NetworkTransport.NETHERNET);
```

Custom NetherNet signaling, ICE port, STUN servers, and advertised addresses can be configured via `NetherNetConfig`:

```java
MinecraftServer.setNetherNetConfig(
    NetherNetConfig.builder()
        .icePort(7551)
        .stunServers(List.of("stun:stun.l.google.com:19302"))
        .build()
);
```

---

## Architecture Overview

| Package | Responsibility |
| :--- | :--- |
| `net.fruitflymc.server` | `MinecraftServer` lifecycle, tick loop, global manager accessors |
| `net.fruitflymc.server.network` | `BedrockServerNetwork`, `BedrockPlayerConnection`, `BedrockCodecRegistry`, `BedrockBlockPalette`, `NetherNetConfig` |
| `net.fruitflymc.server.instance` | `InstanceManager`, `InstanceContainer`, `SharedInstance`, `DynamicChunk`, `DimensionType`, `WorldBorder` |
| `net.fruitflymc.server.instance.block` | `Block`, `Blocks`, `BlockManager`, `BlockHandler`, `BreakInfo`, `VanillaBlockRegistry`, `CustomBlockDefinition`, `BlockModels` |
| `net.fruitflymc.server.world` | `WorldSettings`, `Difficulty`, `Explosion`, `VoxelShapeRegistry`, `Biome`, `RedstoneEngine`, `MCDBChunkLoader`, `McWorldArchive` |
| `net.fruitflymc.server.entity` | `Entity`, `LivingEntity`, `Player`, projectiles, `PrimedTnt`, `FallingBlockEntity`, `ItemEntity`, `EffectType` |
| `net.fruitflymc.server.item` | `Material`, `ItemStack`, `CreativeRegistry`, `VanillaItemRegistry`, `Tool`, `ArmourTier`, `FoodInfo`, `RecipeManager` |
| `net.fruitflymc.server.event` | `GlobalEventHandler`, `EventNode`, `EventFilter`, `EventListener`, player/entity/instance/inventory/server events |
| `net.fruitflymc.server.command` | `CommandManager`, `Command`, `ArgumentType`, typed `CommandContext`, Bedrock command tree sync |
| `net.fruitflymc.server.form` / `player` | Bedrock `SimpleForm`, `ModalForm`, `CustomForm`, `Dialogue`, `DebugShape`, `HudElement`, `BossBar`, `Sidebar` |
| `net.fruitflymc.server.resource` | `ResourcePack` and `PackBuilder` for automatic custom block client packs |
| `net.fruitflymc.server.timer` | `SchedulerManager`, `Scheduler`, `TaskSchedule` (tick-synchronized & virtual-thread async tasks) |

---

## Protocol Support

`BedrockCodecRegistry` registers Bedrock protocol codecs from `v786` through `v2259` (`Bedrock_v2259.CODEC` as `LATEST_CODEC`), covering `1.21.60` through `1.26.x`. Additional or custom codecs can be registered at startup via `BedrockCodecRegistry.register(BedrockCodec)`.

---

## Building & Running the Demo

Fruitfly requires **Java 25** or newer.

```bash
# Run the full test suite and verification checks
./gradlew check

# Build the library JAR, sources JAR, and Javadoc JAR
./gradlew build

# Build the runnable demo fat JAR (build/libs/fruitfly-demo-1.0.0-all.jar)
./gradlew demoJar

# Run the included demo server directly
./gradlew runDemo
```

Demo server flags:

```bash
java -jar build/libs/fruitfly-demo-1.0.0-all.jar                   # RakNet on 0.0.0.0:19132
java -jar build/libs/fruitfly-demo-1.0.0-all.jar --nethernet       # NetherNet transport
java -jar build/libs/fruitfly-demo-1.0.0-all.jar --dual-transport  # RakNet + NetherNet
java -jar build/libs/fruitfly-demo-1.0.0-all.jar --mcworld map.mcworld
```

---

## Contributing

Contributions are welcome! Please read [CONTRIBUTING.md](.github/CONTRIBUTING.md) before opening a pull request.

## License

Fruitfly is licensed under the [MIT License](LICENSE).
