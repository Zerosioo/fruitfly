package net.fruitflymc.server;

import net.fruitflymc.server.coordinate.Pos;
import net.fruitflymc.server.coordinate.Vec;
import net.fruitflymc.server.entity.EntityType;
import net.fruitflymc.server.entity.LivingEntity;
import net.fruitflymc.server.entity.Player;
import net.fruitflymc.server.entity.effect.EffectType;
import net.fruitflymc.server.entity.effect.PotionEffect;
import net.fruitflymc.server.instance.block.Block;
import net.fruitflymc.server.instance.block.customblock.CustomBlockDefinition;
import net.fruitflymc.server.instance.block.customblock.CustomBlockMaterial;
import net.fruitflymc.server.instance.block.customblock.CustomBlockProperties;
import net.fruitflymc.server.instance.block.customblock.CustomBlockRenderMethod;
import net.fruitflymc.server.item.ItemStack;
import net.fruitflymc.server.item.Material;
import net.fruitflymc.server.item.enchantment.EnchantmentType;
import net.fruitflymc.server.item.potion.PotionType;
import net.fruitflymc.server.item.recipe.*;
import net.fruitflymc.server.particle.Particle;
import net.fruitflymc.server.player.debug.DebugShape;
import net.fruitflymc.server.player.dialogue.Dialogue;
import net.fruitflymc.server.player.hud.HudElement;
import net.fruitflymc.server.sound.Sound;
import net.fruitflymc.server.text.Component;
import net.fruitflymc.server.world.biome.Biome;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.protocol.bedrock.data.NpcRequestType;
import org.cloudburstmc.protocol.bedrock.packet.*;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class GameplaySystemsAndUiTest {

    @Test
    void effectsEnchantmentsPotionsAndItemNbtWork() {
        LivingEntity mob = new LivingEntity(EntityType.ZOMBIE);
        mob.setHealth(10.0f);
        mob.addEffect(PotionEffect.instant(EffectType.INSTANT_HEALTH, 2));
        assertEquals(18.0f, mob.getHealth());

        mob.addEffect(PotionEffect.ofTicks(EffectType.SPEED, 1, 3));
        assertTrue(mob.hasEffect(EffectType.SPEED));
        mob.tick(1);
        mob.tick(2);
        mob.tick(3);
        assertFalse(mob.hasEffect(EffectType.SPEED));

        assertTrue(EnchantmentType.SHARPNESS.compatibleWith(EnchantmentType.FIRE_ASPECT));
        assertFalse(EnchantmentType.SILK_TOUCH.compatibleWith(EnchantmentType.FORTUNE));

        ItemStack stack = ItemStack.builder(Material.DIAMOND_SWORD).customName(Component.text("Test")).lore(Component.text("Line 1")).enchantment(EnchantmentType.SHARPNESS, 4).damage(7).build();
        NbtMap nbt = stack.toNbt();
        ItemStack roundTripped = ItemStack.fromNbt(nbt);
        assertEquals(stack, roundTripped);

        assertFalse(PotionType.STRONG_STRENGTH.effects().isEmpty());
        assertEquals(EffectType.STRENGTH, PotionType.STRONG_STRENGTH.effects().getFirst().type());
    }

    @Test
    void recipeManagerBuildsCraftingDataPacketForAllRecipeTypes() {
        MinecraftServer.init();
        RecipeManager rm = MinecraftServer.getRecipeManager();
        rm.clear();

        rm.addRecipe(ShapedRecipe.of("r1", 2, 1,
                List.of(ItemStack.of(Material.STICK), ItemStack.of(Material.DIAMOND)),
                ItemStack.of(Material.DIAMOND_SWORD)));
        rm.addRecipe(ShapelessRecipe.of("r2",
                List.of(ItemStack.of(Material.DIAMOND_BLOCK)),
                ItemStack.of(Material.DIAMOND, 9)));
        rm.addRecipe(new FurnaceRecipe(ItemStack.of(Material.COBBLESTONE), ItemStack.of(Material.STONE)));
        rm.addRecipe(new SmithingTransformRecipe("r3",
                ItemStack.of(Material.SMITHING_TEMPLATE),
                ItemStack.of(Material.DIAMOND_SWORD),
                ItemStack.of(Material.NETHERITE_INGOT),
                ItemStack.of(Material.NETHERITE_SWORD)));
        rm.addRecipe(new PotionRecipe(
                ItemStack.builder(Material.POTION).potionType(PotionType.AWKWARD).build(),
                ItemStack.of(Material.GLOWSTONE_DUST),
                ItemStack.builder(Material.POTION).potionType(PotionType.THICK).build()));

        CraftingDataPacket packet = rm.buildCraftingDataPacket();
        assertEquals(4, packet.getCraftingData().size());
        assertEquals(1, packet.getPotionMixData().size());
        rm.clear();
    }

    @Test
    void dialogueHudDebugShapesAndCustomBlocksDispatchPackets() {
        MinecraftServer.init();
        List<BedrockPacket> sent = new ArrayList<>();

        net.fruitflymc.server.network.PlayerConnection recorder = new net.fruitflymc.server.network.PlayerConnection() {
            @Override
            public void sendPacket(@NotNull BedrockPacket packet) {
                sent.add(packet);
            }

            @Override
            public void sendPacketImmediately(@NotNull BedrockPacket packet) {
                sent.add(packet);
            }

            @Override
            public void disconnect(@NotNull Component reason) {}

            @Override
            public boolean isOnline() { return true; }

            @Override
            public @NotNull SocketAddress getRemoteAddress() { return new InetSocketAddress("127.0.0.1", 19132); }
        };

        Player player = new Player(recorder, UUID.randomUUID(), "UiTester");
        AtomicInteger clicks = new AtomicInteger();
        AtomicInteger closes = new AtomicInteger();

        Dialogue dialogue = Dialogue.builder().title("Merchant").body("Pick one").button("Buy", (p, btn) -> clicks.incrementAndGet()).onClose(p -> closes.incrementAndGet()).build();
        player.sendDialogue(dialogue);
        assertEquals(dialogue, player.getActiveDialogue());
        assertTrue(sent.stream().anyMatch(p -> p instanceof NpcDialoguePacket));

        dialogue.submit(player, 0);
        dialogue.close(player);
        assertEquals(1, clicks.get());
        assertEquals(1, closes.get());

        player.hideHud(HudElement.PAPER_DOLL, HudElement.HEALTH);
        assertTrue(sent.stream().anyMatch(p -> p instanceof SetHudPacket));

        DebugShape box = DebugShape.Box.of(Pos.ZERO, new Vec(1, 1, 1), Color.GREEN);
        player.addDebugShape(box);
        assertEquals(1, player.getDebugShapes().size());
        player.removeDebugShape(box);
        assertTrue(player.getDebugShapes().isEmpty());
        assertEquals(2, sent.stream().filter(p -> p instanceof DebugDrawerPacket).count());

        CustomBlockDefinition customDef = CustomBlockDefinition.builder("custom:ruby_block").properties(CustomBlockProperties.builder().texture("*", CustomBlockMaterial.of("ruby_tex", CustomBlockRenderMethod.OPAQUE)).geometry("geometry.ruby_block").build()).build();
        Block customBlock = MinecraftServer.getBlockManager().registerCustomBlock(customDef);
        assertEquals("custom:ruby_block", customBlock.name());
        assertFalse(MinecraftServer.getBlockManager().getBedrockBlockProperties().isEmpty());
    }

    @Test
    void biomesSoundsAndParticlesRegistriesArePopulated() {
        assertTrue(Biome.values().size() >= 89);
        assertEquals(Biome.DEEP_DARK, Biome.fromName("deep_dark"));
        assertNotNull(Sound.EXPLODE);
        assertNotNull(Particle.EXPLODE);
        assertEquals("minecraft:huge_explosion_emitter", Particle.EXPLODE.identifier());
    }
}
