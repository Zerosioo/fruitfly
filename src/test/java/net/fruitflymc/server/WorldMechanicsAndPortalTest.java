package net.fruitflymc.server;

import net.fruitflymc.server.collision.BoundingBox;
import net.fruitflymc.server.collision.RayTrace;
import net.fruitflymc.server.coordinate.Pos;
import net.fruitflymc.server.coordinate.Vec;
import net.fruitflymc.server.entity.Entity;
import net.fruitflymc.server.entity.EntityType;
import net.fruitflymc.server.entity.LivingEntity;
import net.fruitflymc.server.entity.Player;
import net.fruitflymc.server.instance.DimensionType;
import net.fruitflymc.server.instance.InstanceContainer;
import net.fruitflymc.server.instance.block.Block;
import net.fruitflymc.server.instance.generator.FlatGenerator;
import net.fruitflymc.server.world.Difficulty;
import net.fruitflymc.server.world.biome.Biome;
import net.fruitflymc.server.world.portal.EndPortal;
import net.fruitflymc.server.world.portal.NetherPortal;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class WorldMechanicsAndPortalTest {

    @Test
    void flatGeneratorWeatherDifficultyAndSleep() {
        MinecraftServer.init();
        InstanceContainer inst = MinecraftServer.getInstanceManager().createInstanceContainer(DimensionType.OVERWORLD);
        FlatGenerator flat = new FlatGenerator(Biome.PLAINS, Block.GRASS_BLOCK, Block.DIRT, Block.BEDROCK);
        inst.setGenerator(flat);
        inst.loadChunk(0, 0).join();

        assertEquals(Block.BEDROCK, inst.getBlock(0, -64, 0));
        assertEquals(Block.DIRT, inst.getBlock(5, -63, 5));
        assertEquals(Block.GRASS_BLOCK, inst.getBlock(15, -62, 15));
        assertEquals(new Pos(0, -60, 0), flat.defaultSpawn(DimensionType.OVERWORLD));

        inst.setDifficulty(Difficulty.HARD);
        assertEquals(-1.0, inst.getDifficulty().starvationHealthLimit());
        assertEquals(21, inst.getDifficulty().fireSpreadIncrease());

        inst.startThundering(Duration.ofSeconds(60));
        assertTrue(inst.isRaining());
        assertTrue(inst.isThundering());
        assertTrue(inst.isRainingAt(new Vec(0, -50, 0)));
        assertTrue(inst.isThunderingAt(new Vec(0, -50, 0)));

        // Snow biome test
        inst.getChunk(0, 0).setBiome(2, 64, 2, Biome.SNOWY_PLAINS);
        assertTrue(inst.isSnowingAt(new Vec(2, 64, 2)));
        assertFalse(inst.isRainingAt(new Vec(2, 64, 2)));

        // Sleep advances night time to morning and clears rain
        Player sleeper = new Player(new EventSystemTest.StubConnection(), UUID.randomUUID(), "Sleeper");
        sleeper.setInstance(inst, new Pos(0, -60, 0)).join();
        inst.setTime(14000);
        sleeper.sleep(new Vec(0, -61, 0));
        assertTrue(inst.tryAdvanceDay());
        assertFalse(sleeper.isSleeping());
        assertFalse(inst.isRaining());
        assertEquals(24000, inst.getTime());
    }

    @Test
    void explosionBreaksSoftBlocksAndSparesObsidianAndDamagesEntities() {
        MinecraftServer.init();
        InstanceContainer inst = MinecraftServer.getInstanceManager().createInstanceContainer(DimensionType.OVERWORLD);
        inst.loadChunk(0, 0).join();
        for (int x = 0; x <= 6; x++) {
            for (int z = 0; z <= 6; z++) {
                inst.setBlock(x, 10, z, Block.STONE);
            }
        }
        inst.setBlock(4, 10, 4, Block.OBSIDIAN);
        inst.setBlock(3, 10, 3, Block.DIRT);

        LivingEntity victim = new LivingEntity(EntityType.ZOMBIE);
        victim.setInstance(inst, new Pos(3.5, 11, 3.5)).join();

        Set<Vec> broken = inst.explode(new Vec(3.5, 11.0, 3.5), 4.0f);
        assertFalse(broken.isEmpty());
        assertTrue(inst.getBlock(3, 10, 3).isAir());
        assertEquals(Block.OBSIDIAN, inst.getBlock(4, 10, 4));
        assertTrue(victim.getHealth() < 20.0f);
    }

    @Test
    void netherAndEndPortalsValidateActivateAndDeactivate() {
        MinecraftServer.init();
        InstanceContainer overworld = MinecraftServer.getInstanceManager().createInstanceContainer(DimensionType.OVERWORLD);
        overworld.loadChunk(0, 0).join();

        // Build a 2x3 obsidian Nether portal frame at x=0..3, y=10..14, z=0 (X-axis)
        for (int x = 0; x <= 3; x++) {
            for (int y = 10; y <= 14; y++) {
                boolean border = x == 0 || x == 3 || y == 10 || y == 14;
                overworld.setBlock(x, y, 0, border ? Block.OBSIDIAN : Block.AIR);
            }
        }
        assertTrue(NetherPortal.activate(overworld, new Vec(1, 11, 0)));
        assertEquals("minecraft:portal", overworld.getBlock(1, 11, 0).name());
        assertEquals("minecraft:portal", overworld.getBlock(2, 13, 0).name());

        NetherPortal.deactivateConnected(overworld, new Vec(1, 11, 0));
        assertTrue(overworld.getBlock(2, 13, 0).isAir());

        Vec netherCoords = NetherPortal.convertCoordinates(DimensionType.OVERWORLD, DimensionType.NETHER, new Vec(800, 64, -160));
        assertEquals(100.0, netherCoords.x());
        assertEquals(-20.0, netherCoords.z());

        // End portal ring centered at (10, 20, 10)
        Block eyeFrame = Block.END_PORTAL_FRAME.withProperty("end_portal_eye_bit", "true");
        for (int i = -1; i <= 1; i++) {
            overworld.setBlock(10 + i, 20, 8, eyeFrame);
            overworld.setBlock(10 + i, 20, 12, eyeFrame);
            overworld.setBlock(8, 20, 10 + i, eyeFrame);
            overworld.setBlock(12, 20, 10 + i, eyeFrame);
        }
        assertTrue(EndPortal.activate(overworld, new Vec(10, 20, 8)));
        assertTrue(EndPortal.isRingIntact(overworld, new Vec(10, 20, 10)));
        assertEquals(Block.END_PORTAL, overworld.getBlock(10, 20, 10));

        EndPortal.deactivate(overworld, new Vec(10, 20, 10));
        assertTrue(overworld.getBlock(11, 20, 11).isAir());

        // End spawn platform at (100, 48, 0)
        InstanceContainer end = MinecraftServer.getInstanceManager().createInstanceContainer(DimensionType.END);
        end.loadChunk(6, 0).join();
        EndPortal.generateEndSpawnPlatform(end);
        assertEquals(Block.OBSIDIAN, end.getBlock(100, 48, 0));
        assertTrue(end.getBlock(100, 49, 0).isAir());
    }

    @Test
    void boundingBoxAndRayTraceDetectBlocksAndEntities() {
        MinecraftServer.init();
        InstanceContainer inst = MinecraftServer.getInstanceManager().createInstanceContainer(DimensionType.OVERWORLD);
        inst.loadChunk(0, 0).join();
        inst.setBlock(5, 10, 0, Block.STONE);

        List<Vec> traversed = new ArrayList<>();
        RayTrace.traverseBlocks(new Vec(0.5, 10.5, 0.5), new Vec(6.5, 10.5, 0.5), pos -> {
            traversed.add(pos);
            return true;
        });
        assertTrue(traversed.contains(new Vec(5, 10, 0)));

        RayTrace.BlockHit blockHit = RayTrace.rayTraceBlock(inst, new Vec(0.5, 10.5, 0.5), new Vec(8.5, 10.5, 0.5));
        assertNotNull(blockHit);
        assertEquals(new Vec(5, 10, 0), blockHit.blockPosition());

        BoundingBox box = new BoundingBox(2, 9, -1, 3, 12, 1);
        assertNotNull(RayTrace.interceptBox(box, new Vec(0.5, 10.5, 0.5), new Vec(8.5, 10.5, 0.5)));

        Entity entity = new Entity(EntityType.COW);
        entity.setInstance(inst, new Pos(2.5, 10.0, 0.5)).join();
        RayTrace.HitResult entityHit = RayTrace.perform(
                new Vec(0.5, 10.5, 0.5),
                new Vec(8.5, 10.5, 0.5),
                inst,
                BoundingBox.FULL_BLOCK,
                null
        );
        assertInstanceOf(RayTrace.EntityHit.class, entityHit);
        assertEquals(entity, ((RayTrace.EntityHit) entityHit).entity());
    }
}
