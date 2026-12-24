package net.fruitflymc.server.entity;

import net.fruitflymc.server.coordinate.Pos;
import net.fruitflymc.server.item.potion.PotionType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Arrow projectile with base damage, velocity scaling, critical flag, and tipped potion support
 *.
 */
public class ArrowEntity extends ProjectileEntity {

    private float damage = 2.0f;
    private boolean critical = false;
    private @Nullable PotionType potionType;
    private boolean stuckInBlock = false;
    private int despawnTicks = 1200;

    public ArrowEntity(@Nullable Entity shooter) {
        super(EntityType.ARROW, shooter);
    }

    public float getDamage() { return damage; }
    public void setDamage(float damage) { this.damage = damage; }
    public boolean isCritical() { return critical; }
    public void setCritical(boolean critical) { this.critical = critical; }
    public @Nullable PotionType getPotionType() { return potionType; }
    public void setPotionType(@Nullable PotionType potionType) { this.potionType = potionType; }
    public boolean isStuckInBlock() { return stuckInBlock; }

    @Override
    protected void onBlockImpact(@NotNull Pos hitPos) {
        this.stuckInBlock = true;
        this.velocity = net.fruitflymc.server.coordinate.Vec.ZERO;
    }

    @Override
    protected void onEntityImpact(@NotNull LivingEntity target) {
        double speed = velocity.length();
        float total = (float) Math.ceil(speed * damage) + (critical ? 1.5f : 0f);
        target.damage(DamageType.PROJECTILE, total);
        if (potionType != null && !potionType.effects().isEmpty()) {
            target.addEffect(potionType.effects().getFirst());
        }
        remove();
    }

    @Override
    public void tick(long time) {
        if (stuckInBlock) {
            aliveTicks++;
            if (aliveTicks >= despawnTicks) {
                remove();
            }
            return;
        }
        super.tick(time);
    }
}
