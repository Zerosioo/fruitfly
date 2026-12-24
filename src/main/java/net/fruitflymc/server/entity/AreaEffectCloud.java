package net.fruitflymc.server.entity;

import net.fruitflymc.server.entity.effect.PotionEffect;
import net.fruitflymc.server.item.potion.PotionType;
import org.jetbrains.annotations.NotNull;

/**
 * Lingering potion area effect cloud.
 */
public class AreaEffectCloud extends Entity {

    private final PotionType potionType;
    private float radius = 3.0f;
    private int durationTicks = 600;

    public AreaEffectCloud(@NotNull PotionType potionType) {
        super(EntityType.AREA_EFFECT_CLOUD);
        this.potionType = potionType;
        this.noGravity = true;
    }

    public float getRadius() { return radius; }
    public void setRadius(float radius) { this.radius = Math.max(0.5f, radius); }
    public int getDurationTicks() { return durationTicks; }
    public void setDurationTicks(int durationTicks) { this.durationTicks = Math.max(1, durationTicks); }

    @Override
    public void tick(long time) {
        super.tick(time);
        if (removed || instance == null) return;
        if (aliveTicks >= durationTicks || radius <= 0.1f) {
            remove();
            return;
        }
        if (aliveTicks % 5 == 0) {
            radius = Math.max(0f, radius - 0.01f);
            for (Entity entity : instance.getNearbyEntities(position, radius)) {
                if (entity instanceof LivingEntity living && !living.isDead()) {
                    for (PotionEffect effect : potionType.effects()) {
                        living.addEffect(effect);
                    }
                    radius = Math.max(0f, radius - 0.5f);
                }
            }
        }
    }
}
