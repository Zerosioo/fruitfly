package net.fruitflymc.server;

import net.fruitflymc.server.entity.Player;
import net.fruitflymc.server.form.CustomForm;
import net.fruitflymc.server.form.ModalForm;
import net.fruitflymc.server.form.SimpleForm;
import net.fruitflymc.server.inventory.Inventory;
import net.fruitflymc.server.inventory.InventoryType;
import net.fruitflymc.server.item.ItemStack;
import net.fruitflymc.server.item.Material;
import net.fruitflymc.server.tag.Tag;
import net.fruitflymc.server.text.Component;
import net.fruitflymc.server.text.NamedTextColor;
import net.fruitflymc.server.timer.TaskSchedule;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class ItemInventoryFormAndLifecycleTest {

    @Test
    void itemStackInventoryAndTags() {
        Tag<Integer> powerTag = Tag.Integer("power").defaultValue(1);
        ItemStack sword = ItemStack.builder(Material.DIAMOND_SWORD).customName(Component.text("Excalibur", NamedTextColor.GOLD)).set(powerTag, 99).build();

        assertEquals(99, sword.getTag(powerTag));
        assertEquals("\u00A76Excalibur\u00A7r", sword.customName().toLegacyString());

        Inventory chest = new Inventory(InventoryType.CHEST_3_ROW, "Loot");
        assertTrue(chest.addItemStack(ItemStack.of(Material.DIAMOND, 40)));
        assertTrue(chest.addItemStack(ItemStack.of(Material.DIAMOND, 30)));
        assertEquals(64, chest.getItemStack(0).amount());
        assertEquals(6, chest.getItemStack(1).amount());
        assertTrue(chest.takeItemStack(ItemStack.of(Material.DIAMOND, 50)));
        assertEquals(20, chest.getItemStack(1).amount() + chest.getItemStack(0).amount());
    }

    @Test
    void bedrockFormsSerializeAndDispatchCallbacks() {
        Player player = new Player(new EventSystemTest.StubConnection(), UUID.randomUUID(), "Tester");

        AtomicInteger selected = new AtomicInteger(-1);
        SimpleForm simple = SimpleForm.builder().title("Menu").content("Pick").button("Play").onSelect((p, idx) -> selected.set(idx)).build();
        assertTrue(simple.toJson().contains("\"type\":\"form\""));
        simple.handleResponse(player, "0");
        assertEquals(0, selected.get());

        AtomicReference<Boolean> modalAns = new AtomicReference<>();
        ModalForm modal = ModalForm.builder().title("Confirm").onResponse((p, b) -> modalAns.set(b)).build();
        modal.handleResponse(player, "true");
        assertEquals(Boolean.TRUE, modalAns.get());

        AtomicReference<List<String>> customAns = new AtomicReference<>();
        CustomForm custom = CustomForm.builder().title("Settings").input("Name", "Steve", "").toggle("Enabled", true).onSubmit((p, vals) -> customAns.set(vals)).build();
        custom.handleResponse(player, "[\"Alex\",true]");
        assertEquals(List.of("Alex", "true"), customAns.get());
    }

    @Test
    void schedulerAndServerUdpBindShutdown() {
        MinecraftServer server = MinecraftServer.init();
        AtomicInteger ticks = new AtomicInteger();
        MinecraftServer.getSchedulerManager().buildTask(ticks::incrementAndGet).delay(TaskSchedule.nextTick()).repeat(TaskSchedule.tick(1)).schedule();

        server.tickOnce(System.currentTimeMillis());
        server.tickOnce(System.currentTimeMillis());
        assertEquals(2, ticks.get());

        server.start(new InetSocketAddress("127.0.0.1", 0));
        assertTrue(MinecraftServer.isStarted());
        MinecraftServer.stopCleanly();
        assertFalse(MinecraftServer.isStarted());
    }
}
