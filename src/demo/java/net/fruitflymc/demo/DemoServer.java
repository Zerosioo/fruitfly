package net.fruitflymc.demo;

import net.fruitflymc.server.MinecraftServer;
import net.fruitflymc.server.bossbar.BossBar;
import net.fruitflymc.server.command.CommandManager;
import net.fruitflymc.server.command.builder.Command;
import net.fruitflymc.server.command.builder.arguments.ArgumentType;
import net.fruitflymc.server.coordinate.Pos;
import net.fruitflymc.server.entity.GameMode;
import net.fruitflymc.server.entity.Player;
import net.fruitflymc.server.entity.effect.EffectType;
import net.fruitflymc.server.entity.effect.PotionEffect;
import net.fruitflymc.server.event.GlobalEventHandler;
import net.fruitflymc.server.event.player.AsyncPlayerConfigurationEvent;
import net.fruitflymc.server.event.player.PlayerSpawnEvent;
import net.fruitflymc.server.event.server.ServerListPingEvent;
import net.fruitflymc.server.form.SimpleForm;
import net.fruitflymc.server.instance.DimensionType;
import net.fruitflymc.server.instance.InstanceContainer;
import net.fruitflymc.server.instance.InstanceManager;
import net.fruitflymc.server.instance.block.Block;
import net.fruitflymc.server.instance.block.Blocks;
import net.fruitflymc.server.instance.block.CopperType;
import net.fruitflymc.server.instance.block.OxidationType;
import net.fruitflymc.server.instance.generator.FlatGenerator;
import net.fruitflymc.server.item.ItemStack;
import net.fruitflymc.server.item.Material;
import net.fruitflymc.server.item.enchantment.EnchantmentType;
import net.fruitflymc.server.item.recipe.ShapelessRecipe;
import net.fruitflymc.server.network.NetworkTransport;
import net.fruitflymc.server.player.debug.DebugShape;
import net.fruitflymc.server.player.dialogue.Dialogue;
import net.fruitflymc.server.player.hud.HudElement;
import net.fruitflymc.server.scoreboard.Sidebar;
import net.fruitflymc.server.text.Component;
import net.fruitflymc.server.text.NamedTextColor;
import net.fruitflymc.server.text.TextDecoration;
import net.fruitflymc.server.text.Title;
import net.fruitflymc.server.world.Difficulty;
import net.fruitflymc.server.world.biome.Biome;
import net.fruitflymc.server.world.mcdb.MCDBChunkLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.Color;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;

/**
 * Sample server written against the Fruitfly Java API, demonstrating event-driven
 * initialization, switchable RakNet/NetherNet transport, MCDB/LevelDB & {@code.mcworld}
 * persistence, flat world generation, events, commands, vanilla + custom recipes,
 * redstone, potion effects, dialogue, HUD, debug shapes, bossbars, sidebars, and Bedrock forms.
 */
public final class DemoServer {

    private static final Logger LOGGER = LoggerFactory.getLogger(DemoServer.class);

    public static void main(String[] args) {
        List<String> argList = Arrays.asList(args);
        if (argList.contains("--nethernet")) {
            MinecraftServer.setTransport(NetworkTransport.NETHERNET);
        } else if (argList.contains("--dual-transport")) {
            MinecraftServer.setTransport(NetworkTransport.RAKNET, NetworkTransport.NETHERNET);
        } else {
            MinecraftServer.setTransport(NetworkTransport.RAKNET);
        }

        MinecraftServer minecraftServer = MinecraftServer.init();
        MinecraftServer.setMotd("Fruitfly Java");
        MinecraftServer.setBrandName("Fruitfly Bedrock API");

        // Create an InstanceContainer backed by a .mcworld archive (if provided) or MCDB/LevelDB + FlatGenerator
        InstanceManager instanceManager = MinecraftServer.getInstanceManager();
        Path mcworldPath = findArgValue(argList, "--mcworld");
        InstanceContainer instanceContainer;
        if (mcworldPath != null && Files.isRegularFile(mcworldPath)) {
            instanceContainer = instanceManager.loadMcWorld(DimensionType.OVERWORLD, mcworldPath);
            LOGGER.info("[Demo] Loaded .mcworld archive: {}", mcworldPath);
        } else {
            MCDBChunkLoader loader = MCDBChunkLoader.open(Path.of("world"));
            instanceContainer = instanceManager.createInstanceContainer(DimensionType.OVERWORLD, loader);
        }

        FlatGenerator flat = new FlatGenerator(
                Biome.PLAINS,
                Block.GRASS_BLOCK, Block.DIRT, Block.DIRT, Block.STONE, Block.BEDROCK
        );
        instanceContainer.setGenerator(flat);
        instanceContainer.setDifficulty(Difficulty.NORMAL);
        Pos spawnPos = flat.defaultSpawn(DimensionType.OVERWORLD);

        // Build a small redstone & oxidized copper showcase near spawn
        int sy = spawnPos.blockY();
        instanceContainer.setBlock(2, sy, 2, Blocks.copper(CopperType.CHISELED, OxidationType.WEATHERED, true));
        instanceContainer.setBlock(4, sy, 2, Block.REDSTONE_BLOCK);
        instanceContainer.setBlock(5, sy, 2, Blocks.redstoneWire(0));
        instanceContainer.setBlock(6, sy, 2, Block.REDSTONE_LAMP);

        // Register vanilla Bedrock recipes + a custom shapeless recipe
        MinecraftServer.getRecipeManager().registerVanillaRecipes();
        MinecraftServer.getRecipeManager().addRecipe(ShapelessRecipe.of(
                "fruitfly:diamonds_from_block",
                List.of(ItemStack.of(Material.DIAMOND_BLOCK)),
                ItemStack.of(Material.DIAMOND, 9)
        ));

        // Shared UI elements
        BossBar welcomeBar = BossBar.bossBar(
                Component.text("Welcome to Fruitfly!", NamedTextColor.AQUA, TextDecoration.BOLD),
                1.0f,
                BossBar.Color.BLUE
        );
        Sidebar sidebar = new Sidebar(Component.text("FRUITFLY", NamedTextColor.GOLD, TextDecoration.BOLD));
        sidebar.createLine(new Sidebar.ScoreboardLine("line1", Component.text("Bedrock Java API", NamedTextColor.GRAY), 2));
        sidebar.createLine(new Sidebar.ScoreboardLine("line2", Component.text("Use /menu or /boom", NamedTextColor.GREEN), 1));

        // Register event-driven event listeners
        GlobalEventHandler globalEventHandler = MinecraftServer.getGlobalEventHandler();
        globalEventHandler.addListener(ServerListPingEvent.class, event ->
                event.setSubMotd("Powered by Fruitfly Java")
        );
        globalEventHandler.addListener(AsyncPlayerConfigurationEvent.class, event -> {
            Player player = event.getPlayer();
            event.setSpawningInstance(instanceContainer);
            player.setRespawnPoint(spawnPos);
        });
        globalEventHandler.addListener(PlayerSpawnEvent.class, event -> {
            Player player = event.getPlayer();
            player.setGameMode(GameMode.CREATIVE);
            player.getInventory().addItemStack(ItemStack.builder(Material.DIAMOND_SWORD).enchantment(EnchantmentType.SHARPNESS, 5).build());
            player.getInventory().addItemStack(ItemStack.of(Material.GRASS_BLOCK, 64));
            player.addEffect(PotionEffect.of(EffectType.NIGHT_VISION, 1, Duration.ofMinutes(5)));
            player.sendTitle(Title.title(
                    Component.text("Fruitfly", NamedTextColor.AQUA, TextDecoration.BOLD),
                    Component.text("Fruitfly Bedrock API", NamedTextColor.GRAY)
            ));
            player.showBossBar(welcomeBar);
            sidebar.addViewer(player);
        });

        // Register event-driven commands
        CommandManager commandManager = MinecraftServer.getCommandManager();
        Command gmCommand = new Command("gamemode", "gm");
        var modeArg = ArgumentType.Enum("mode", GameMode.class);
        gmCommand.addSyntax((sender, context) -> {
            if (!sender.isPlayer()) {
                sender.sendMessage("Players only!");
                return;
            }
            GameMode mode = context.get(modeArg);
            sender.asPlayer().setGameMode(mode);
            sender.sendMessage(Component.text("GameMode set to " + mode.name(), NamedTextColor.GREEN));
        }, modeArg);
        commandManager.register(gmCommand);

        Command menuCommand = new Command("menu");
        menuCommand.setDefaultExecutor((sender, context) -> {
            if (!sender.isPlayer()) return;
            Player player = sender.asPlayer();
            player.sendForm(SimpleForm.builder().title("Fruitfly Menu").content("Choose an action:").button("Switch to Survival").button("Switch to Creative").button("NPC Dialogue Demo").button("Toggle Debug Box").button("Teleport to Spawn").onSelect((p, idx) -> {
                        switch (idx) {
                            case 0 -> p.setGameMode(GameMode.SURVIVAL);
                            case 1 -> p.setGameMode(GameMode.CREATIVE);
                            case 2 -> p.sendDialogue(Dialogue.builder().title("Fruitfly Guide").body("Welcome to the Java Bedrock API!").button("Hide Paper Doll", (pl, btn) -> pl.hideHud(HudElement.PAPER_DOLL)).button("Reset HUD", (pl, btn) -> pl.resetHud()).build());
                            case 3 -> p.addDebugShape(DebugShape.Box.of(p.getPosition(), new Pos(1, 2, 1), Color.CYAN));
                            case 4 -> p.teleport(spawnPos);
                        }
                    }).build());
        });
        commandManager.register(menuCommand);

        Command boomCommand = new Command("boom");
        boomCommand.setDefaultExecutor((sender, context) -> {
            if (!sender.isPlayer()) return;
            Player player = sender.asPlayer();
            if (player.getInstance() != null) {
                player.getInstance().explode(player.getPosition(), 4.0f);
            }
        });
        commandManager.register(boomCommand);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            instanceContainer.saveChunksToStorage().join();
            MinecraftServer.stopCleanly();
        }, "Fruitfly-Shutdown"));

        minecraftServer.start("0.0.0.0", 19132);
        LOGGER.info("[Demo] Listening on 0.0.0.0:19132 (transports={})", MinecraftServer.getTransports());
    }

    private static Path findArgValue(List<String> args, String flag) {
        int idx = args.indexOf(flag);
        return (idx >= 0 && idx + 1 < args.size()) ? Path.of(args.get(idx + 1)) : null;
    }
}
