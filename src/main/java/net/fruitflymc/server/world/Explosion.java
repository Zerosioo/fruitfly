package net.fruitflymc.server.world;

import net.fruitflymc.server.collision.BoundingBox;
import net.fruitflymc.server.coordinate.Point;
import net.fruitflymc.server.coordinate.Vec;
import net.fruitflymc.server.entity.DamageType;
import net.fruitflymc.server.entity.Entity;
import net.fruitflymc.server.entity.LivingEntity;
import net.fruitflymc.server.instance.Instance;
import net.fruitflymc.server.instance.block.Block;
import net.fruitflymc.server.instance.block.BlockHandler;
import net.fruitflymc.server.particle.Particle;
import net.fruitflymc.server.sound.Sound;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.bedrock.data.LevelEvent;
import org.cloudburstmc.protocol.bedrock.packet.LevelEventPacket;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Simulates vanilla Bedrock ray-marched block/entity explosions,
 * World explosion simulation, block destruction, and entity blast damage/knockback.
 */
public final class Explosion {

    private static final int GRID_SIZE = 16;
    private static final double STEP_LEN = 0.3;

    private final Instance instance;
    private final Vec center;
    private final float power;
    private final boolean fire;
    private final boolean breakBlocks;

    public Explosion(@NotNull Instance instance, @NotNull Point center, float power, boolean fire, boolean breakBlocks) {
        this.instance = Objects.requireNonNull(instance, "instance");
        this.center = Vec.fromPoint(center);
        this.power = Math.max(0f, power);
        this.fire = fire;
        this.breakBlocks = breakBlocks;
    }

    public Explosion(@NotNull Instance instance, @NotNull Point center, float power) {
        this(instance, center, power, false, true);
    }

    public @NotNull Vec getCenter() {
        return center;
    }

    public float getPower() {
        return power;
    }

    public @NotNull Set<Vec> explode() {
        if (power <= 0f) {
            return Set.of();
        }
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        Set<Vec> affectedBlocks = new LinkedHashSet<>();

        if (breakBlocks) {
            int minY = instance.getDimensionType().minY();
            int maxY = instance.getDimensionType().maxY();
            for (int gx = 0; gx < GRID_SIZE; gx++) {
                for (int gy = 0; gy < GRID_SIZE; gy++) {
                    for (int gz = 0; gz < GRID_SIZE; gz++) {
                        if (gx != 0 && gx != GRID_SIZE - 1 && gy != 0 && gy != GRID_SIZE - 1 && gz != 0 && gz != GRID_SIZE - 1) {
                            continue;
                        }
                        double dx = (gx / (double) (GRID_SIZE - 1)) * 2.0 - 1.0;
                        double dy = (gy / (double) (GRID_SIZE - 1)) * 2.0 - 1.0;
                        double dz = (gz / (double) (GRID_SIZE - 1)) * 2.0 - 1.0;
                        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
                        if (len == 0) continue;
                        dx = (dx / len) * STEP_LEN;
                        dy = (dy / len) * STEP_LEN;
                        dz = (dz / len) * STEP_LEN;

                        double intensity = power * (0.7 + rng.nextDouble() * 0.6);
                        double rx = center.x();
                        double ry = center.y();
                        double rz = center.z();

                        while (intensity > 0.0) {
                            int bx = (int) Math.floor(rx);
                            int by = (int) Math.floor(ry);
                            int bz = (int) Math.floor(rz);
                            if (by >= minY && by < maxY) {
                                Block block = instance.getBlock(bx, by, bz);
                                if (!block.isAir()) {
                                    double resistance = block.blastResistance();
                                    intensity -= (resistance / 5.0 + 0.3) * STEP_LEN;
                                    if (intensity > 0.0 && resistance < 3_600_000.0) {
                                        affectedBlocks.add(new Vec(bx, by, bz));
                                    }
                                }
                            }
                            rx += dx;
                            ry += dy;
                            rz += dz;
                            intensity -= 0.225; // 0.3 * 0.75
                        }
                    }
                }
            }
        }

        double diameter = power * 2.0;
        for (Entity entity : instance.getNearbyEntities(center, diameter)) {
            double dist = entity.getPosition().distance(center);
            if (dist > diameter || dist == 0.0 && !(entity instanceof LivingEntity)) {
                continue;
            }
            double exposure = 1.0;
            BoundingBox bb = new BoundingBox(
                    entity.getPosition().x() - 0.3, entity.getPosition().y(), entity.getPosition().z() - 0.3,
                    entity.getPosition().x() + 0.3, entity.getPosition().y() + 1.8, entity.getPosition().z() + 0.3
            );
            Vec dir = Vec.fromPoint(entity.getPosition()).sub(center);
            doubleimpact:
            {
                double impact = (1.0 - dist / diameter) * exposure;
                float damage = (float) ((impact * impact + impact) * 7.0 * power + 1.0);
                if (entity instanceof LivingEntity living) {
                    living.damage(DamageType.ENTITY_EXPLOSION, damage);
                }
                Vec kbDir = dir.lengthSquared() > 1e-6 ? dir.normalize() : new Vec(0, 1, 0);
                entity.setVelocity(entity.getVelocity().add(kbDir.mul(impact)));
                if (bb.width() < 0) break doubleimpact;
            }
        }

        for (Vec pos : affectedBlocks) {
            Block old = instance.getBlock(pos);
            BlockHandler handler = old.handler();
            if (handler != null) {
                handler.onDestroy(new BlockHandler.Destroy(old, instance, pos));
            }
            instance.setBlock(pos, Block.AIR);
            if (fire && rng.nextInt(3) == 0 && !instance.getBlock(pos.blockX(), pos.blockY() - 1, pos.blockZ()).isAir()) {
                instance.setBlock(pos, Block.FIRE);
            }
        }

        LevelEventPacket eventPacket = new LevelEventPacket();
        eventPacket.setType(LevelEvent.PARTICLE_EXPLOSION);
        eventPacket.setPosition(Vector3f.from((float) center.x(), (float) center.y(), (float) center.z()));
        eventPacket.setData(Math.round(power * 100.0f));
        instance.broadcastPacket(eventPacket);
        instance.playSound(Sound.EXPLODE, center);
        instance.spawnParticle(Particle.EXPLODE, center);
        return Collections.unmodifiableSet(affectedBlocks);
    }
}
