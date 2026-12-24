package net.fruitflymc.server;

import net.fruitflymc.server.coordinate.Pos;
import net.fruitflymc.server.coordinate.Vec;
import net.fruitflymc.server.entity.*;
import net.fruitflymc.server.entity.effect.EffectType;
import net.fruitflymc.server.instance.DimensionType;
import net.fruitflymc.server.instance.InstanceContainer;
import net.fruitflymc.server.instance.block.Block;
import net.fruitflymc.server.instance.block.BlockManager;
import net.fruitflymc.server.instance.block.Colour;
import net.fruitflymc.server.instance.block.customblock.CustomBlockDefinition;
import net.fruitflymc.server.instance.block.customblock.CustomBlockMaterial;
import net.fruitflymc.server.instance.block.customblock.CustomBlockProperties;
import net.fruitflymc.server.instance.block.customblock.CustomBlockRenderMethod;
import net.fruitflymc.server.item.*;
import net.fruitflymc.server.item.potion.PotionType;
import net.fruitflymc.server.item.recipe.Recipe;
import net.fruitflymc.server.item.recipe.RecipeManager;
import net.fruitflymc.server.item.recipe.VanillaRecipeLoader;
import net.fruitflymc.server.math.Xoroshiro128PlusPlus;
import net.fruitflymc.server.resource.PackBuilder;
import net.fruitflymc.server.resource.ResourcePack;
import net.fruitflymc.server.sound.MusicDisc;
import org.cloudburstmc.protocol.bedrock.packet.CraftingDataPacket;
import org.cloudburstmc.protocol.bedrock.packet.CreativeContentPacket;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.time.Duration;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import static org.junit.jupiter.api.Assertions.*;

class VanillaRegistriesItemsAndEntitiesTest {

    @Test
    void vanillaItemCreativeTagsAndRecipeRegistriesLoadCompleteCatalogs() {
        VanillaItemRegistry items = VanillaItemRegistry.get();
        assertTrue(items.size() > 1000, "Expected >1000 vanilla items, got " + items.size());
        assertTrue(items.isKnown("minecraft:diamond_sword"));
        assertNotEquals(0, Material.DIAMOND_SWORD.bedrockRuntimeId());
        assertFalse(items.toBedrockItemDefinitions().isEmpty());

        CreativeRegistry creative = CreativeRegistry.get();
        assertFalse(creative.groups().isEmpty());
        assertTrue(creative.items().size() > 500);
        CreativeContentPacket creativePacket = creative.buildCreativeContentPacket();
        assertFalse(creativePacket.getContents().isEmpty());
        assertFalse(creativePacket.getGroups().isEmpty());

        ItemTagRegistry tags = ItemTagRegistry.get();
        assertTrue(tags.tagCount() > 20);
        assertTrue(tags.contains("minecraft:planks", "minecraft:oak_planks"));

        List<Recipe> vanillaRecipes = VanillaRecipeLoader.loadVanillaRecipes();
        assertTrue(vanillaRecipes.size() > 1000, "Expected >1000 vanilla recipes");

        RecipeManager rm = new RecipeManager();
        rm.registerVanillaRecipes();
        assertEquals(vanillaRecipes.size(), rm.getRecipes().size());
        CraftingDataPacket packet = rm.buildCraftingDataPacket();
        assertFalse(packet.getCraftingData().isEmpty());
        assertFalse(packet.getPotionMixData().isEmpty());
    }

    @Test
    void itemTiersArmourFoodsBehavioursAndMaterialsWork() {
        Material diaSword = Materials.sword(ToolTier.DIAMOND);
        assertEquals("minecraft:diamond_sword", diaSword.name());
        assertEquals(7.0, ItemBehaviour.attackDamage(diaSword), 1e-6);
        assertEquals(1561, ItemBehaviour.maxDurability(diaSword));

        Material copperHelm = Materials.helmet(ArmourTier.COPPER);
        assertEquals(2.0, ItemBehaviour.defencePoints(copperHelm), 1e-6);
        assertTrue(ArmourTier.COPPER.canRepairWith(Materials.copperIngot()));

        Material nethChest = Materials.chestplate(ArmourTier.NETHERITE);
        assertEquals(8.0, ItemBehaviour.defencePoints(nethChest), 1e-6);
        assertEquals(0.1, ArmourTier.NETHERITE.knockbackResistance(), 1e-6);

        FoodInfo gApple = FoodInfo.forMaterial(Material.GOLDEN_APPLE);
        assertNotNull(gApple);
        assertTrue(gApple.alwaysEdible());
        assertEquals(4, gApple.foodPoints());

        SmeltingInfo rawIron = ItemBehaviour.smeltingInfo(Material.fromNamespaceIdOrRegister("minecraft:raw_iron"));
        assertNotNull(rawIron);
        assertEquals(Material.IRON_INGOT, rawIron.product().material());

        assertEquals("minecraft:cyan_dye", Materials.dye(Colour.CYAN).name());
        assertEquals("minecraft:music_disc_pigstep", Materials.musicDisc(MusicDisc.DISC_PIGSTEP).name());
    }

    @Test
    void xoroshiro128PlusPlusProducesDeterministicStafford13Sequences() {
        Xoroshiro128PlusPlus a = Xoroshiro128PlusPlus.fromWorldSeed(123456789L);
        Xoroshiro128PlusPlus b = Xoroshiro128PlusPlus.fromWorldSeed(123456789L);
        for (int i = 0; i < 16; i++) {
            assertEquals(a.nextLong(), b.nextLong());
            assertEquals(a.nextInt(100), b.nextInt(100));
            assertEquals(a.nextDouble(), b.nextDouble());
        }
        assertNotEquals(0L, Xoroshiro128PlusPlus.mixStafford13(1L));
    }

    @Test
    void packBuilderPackagesCustomBlocksIntoResourcePackZip() throws Exception {
        BlockManager bm = new BlockManager();
        CustomBlockDefinition def = CustomBlockDefinition.builder("fruitfly:ruby_ore").properties(CustomBlockProperties.builder().texture("*", CustomBlockMaterial.of("ruby_ore_tex", CustomBlockRenderMethod.OPAQUE)).build()).build();
        bm.registerCustomBlock(def);

        byte[] fakePng = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47};
        ResourcePack pack = PackBuilder.build(bm, Map.of("ruby_ore_tex", fakePng));
        assertNotNull(pack);
        assertTrue(pack.size() > 100);
        assertEquals(1, pack.chunkCount(ResourcePack.DEFAULT_CHUNK_SIZE));
        assertEquals(pack.size(), pack.chunk(0, ResourcePack.DEFAULT_CHUNK_SIZE).length);

        Set<String> entries = new HashSet<>();
        try (ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(pack.bytes()))) {
            ZipEntry e;
            while ((e = zis.getNextEntry()) != null) {
                entries.add(e.getName());
            }
        }
        assertTrue(entries.contains("manifest.json"));
        assertTrue(entries.contains("blocks.json"));
        assertTrue(entries.contains("textures/terrain_texture.json"));
        assertTrue(entries.contains("texts/en_US.lang"));
        assertTrue(entries.contains("pack_icon.png"));
        assertTrue(entries.contains("textures/blocks/ruby_ore_tex.png"));
    }

    @Test
    void nonPlayerEntitiesTickPickupMergeLandSplashAndExplode() {
        MinecraftServer.init();
        InstanceContainer instance = MinecraftServer.getInstanceManager().createInstanceContainer(DimensionType.OVERWORLD);
        instance.loadChunk(0, 0).join();
        for (int x = -4; x <= 4; x++) {
            for (int z = -4; z <= 4; z++) {
                instance.setBlock(x, 63, z, Block.STONE);
            }
        }

        Player player = new Player(new EventSystemTest.StubConnection(), UUID.randomUUID(), "Tester");
        player.setInstance(instance, new Pos(0.5, 64, 0.5)).join();

        // ItemEntity merging & pickup
        ItemEntity itemA = new ItemEntity(ItemStack.of(Material.DIAMOND, 3), Duration.ZERO);
        ItemEntity itemB = new ItemEntity(ItemStack.of(Material.DIAMOND, 4), Duration.ZERO);
        itemA.setInstance(instance, new Pos(0.6, 64, 0.6)).join();
        itemB.setInstance(instance, new Pos(0.7, 64, 0.7)).join();
        instance.tick(System.currentTimeMillis());
        assertEquals(7, player.getInventory().getItemStack(0).amount());
        assertTrue(itemA.isRemoved());
        assertTrue(itemB.isRemoved());

        // ExperienceOrb pickup
        ExperienceOrb orb = new ExperienceOrb(15);
        orb.setInstance(instance, new Pos(0.5, 64, 0.5)).join();
        for (int i = 0; i < 12; i++) {
            instance.tick(System.currentTimeMillis());
        }
        assertTrue(player.getTotalExperience() >= 15);
        assertTrue(player.getLevel() >= 1);
        assertTrue(orb.isRemoved());

        // FallingBlockEntity lands on solid stone and converts to block
        FallingBlockEntity sand = new FallingBlockEntity(Block.SAND);
        sand.setInstance(instance, new Pos(3.5, 64.2, 3.5)).join();
        sand.tick(System.currentTimeMillis());
        sand.tick(System.currentTimeMillis());
        assertEquals(Block.SAND, instance.getBlock(3, 64, 3));
        assertTrue(sand.isRemoved());

        // SplashPotionEntity splashes living player nearby
        SplashPotionEntity splash = new SplashPotionEntity(null, PotionType.SWIFTNESS);
        splash.setInstance(instance, new Pos(0.5, 64.2, 0.5)).join();
        splash.setVelocity(new Vec(0, -1, 0));
        for (int i = 0; i < 5 && !splash.isRemoved(); i++) {
            splash.tick(System.currentTimeMillis());
        }
        assertTrue(player.hasEffect(EffectType.SPEED));

        // EndCrystal explodes when damaged
        instance.setBlock(-3, 64, -3, Block.STONE);
        EndCrystal crystal = new EndCrystal();
        crystal.setInstance(instance, new Pos(-3.5, 65, -3.5)).join();
        crystal.damage(DamageType.ENTITY_ATTACK, 2.0f);
        assertTrue(crystal.isDead());
        assertTrue(crystal.isRemoved());
    }
}
