package net.fruitflymc.server.entity;

import net.fruitflymc.server.coordinate.Vec;
import net.fruitflymc.server.item.FireworkExplosion;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Launched firework rocket entity.
 */
public class FireworkEntity extends Entity {

    private final List<FireworkExplosion> explosions;
    private int fuseTicks;

    public FireworkEntity(@NotNull List<FireworkExplosion> explosions, int flightDuration) {
        super(EntityType.FIREWORKS_ROCKET);
        this.explosions = List.copyOf(explosions);
        this.fuseTicks = Math.max(10, (flightDuration + 1) * 10);
        this.noGravity = true;
        this.onGround = false;
        this.velocity = new Vec(0, 0.5, 0);
    }

    public @NotNull List<FireworkExplosion> getExplosions() {
        return explosions;
    }

    @Override
    public void tick(long time) {
        super.tick(time);
        if (removed) return;
        fuseTicks--;
        if (fuseTicks <= 0) {
            if (instance != null && !explosions.isEmpty()) {
                for (Entity entity : instance.getNearbyEntities(position, 5.0)) {
                    if (entity instanceof LivingEntity living && !living.isDead()) {
                        living.damage(DamageType.EXPLOSION, 5.0f + explosions.size() * 2.0f);
                    }
                }
            }
            remove();
        }
    }
}
