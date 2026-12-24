package net.fruitflymc.server.command;

import net.fruitflymc.server.text.Component;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Console {@link CommandSender} implementation.
 */
public final class ConsoleSender implements CommandSender {

    private static final Logger LOGGER = LoggerFactory.getLogger("Console");

    @Override
    public void sendMessage(@NotNull Component message) {
        LOGGER.info(message.toPlainText());
    }
}
