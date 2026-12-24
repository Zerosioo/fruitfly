package net.fruitflymc.server.entity;

import net.fruitflymc.server.coordinate.Pos;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Base projectile entity with shooter tracking and block/entity impact hooks.
 */
public abstract class ProjectileEntity extends Entity {

    protected volatile @Nullable Entity shooter;

    protected ProjectileEntity(@NotNull EntityType type, @Nullable Entity shooter) {
        super(type);
        this.shooter = shooter;
        this.onGround = false;
    }

    public @Nullable Entity getShooter() {
        return shooter;
    }

    public void setShooter(@Nullable Entity shooter) {
        this.shooter = shooter;
    }

    @Override
    public void tick(long time) {
        boolean wasOnGround = this.onGround;
        super.tick(time);
        if (removed || instance == null) return;

        if (!wasOnGround && this.onGround) {
            onBlockImpact(position);
            return;
        }
        for (Entity other : instance.getNearbyEntities(position, 0.8)) {
            if (other != this && other != shooter && other instanceof LivingEntity living && !living.isDead()) {
                onEntityImpact(living);
                return;
            }
        }
    }

    protected void onBlockImpact(@NotNull Pos hitPos) {
        remove();
    }

    protected void onEntityImpact(@NotNull LivingEntity target) {
        remove();
    }
}
