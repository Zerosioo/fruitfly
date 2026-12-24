package net.fruitflymc.server.entity;

/**
 * Lightning bolt entity.
 */
public class LightningEntity extends Entity {

    private int lifetimeTicks = 2;
    private boolean damagedNearby = false;

    public LightningEntity() {
        super(EntityType.LIGHTNING_BOLT);
        this.noGravity = true;
    }

    @Override
    public void tick(long time) {
        super.tick(time);
        if (removed || instance == null) return;
        if (!damagedNearby) {
            damagedNearby = true;
            for (Entity entity : instance.getNearbyEntities(position, 6.0)) {
                if (entity instanceof LivingEntity living && !living.isDead()) {
                    living.damage(DamageType.LIGHTNING, 5.0f);
                }
            }
        }
        if (aliveTicks >= lifetimeTicks) {
            remove();
        }
    }
}
