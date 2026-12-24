package net.fruitflymc.server;

import net.fruitflymc.server.command.CommandManager;
import net.fruitflymc.server.command.CommandSender;
import net.fruitflymc.server.command.builder.Command;
import net.fruitflymc.server.command.builder.arguments.ArgumentType;
import net.fruitflymc.server.entity.GameMode;
import net.fruitflymc.server.text.Component;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CommandSystemTest {

    @Test
    void typedArgumentsSubcommandsAndAliases() {
        MinecraftServer.init();
        CommandManager cm = MinecraftServer.getCommandManager();

        List<String> output = new ArrayList<>();
        CommandSender sender = new CommandSender() {
            @Override
            public void sendMessage(@NotNull Component message) {
                output.add(message.toPlainText());
            }
        };

        Command cmd = new Command("give", "g");
        var itemArg = ArgumentType.Word("item");
        var amountArg = ArgumentType.Integer("amount");
        cmd.addSyntax((s, ctx) -> s.sendMessage(ctx.get(itemArg) + ":" + ctx.get(amountArg)), itemArg, amountArg);

        Command sub = new Command("mode");
        var gmArg = ArgumentType.Enum("gm", GameMode.class);
        sub.addSyntax((s, ctx) -> s.sendMessage("mode=" + ctx.get(gmArg).name()), gmArg);
        cmd.addSubcommand(sub);

        cm.register(cmd);

        assertTrue(cm.execute(sender, "/g diamond 16"));
        assertTrue(cm.execute(sender, "give mode creative"));
        assertFalse(cm.execute(sender, "/nonexistent"));

        assertEquals(List.of("diamond:16", "mode=CREATIVE", "Unknown command: /nonexistent"), output);
    }
}
