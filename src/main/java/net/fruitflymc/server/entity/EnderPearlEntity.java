package net.fruitflymc.server.entity;

import net.fruitflymc.server.coordinate.Pos;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class EnderPearlEntity extends ProjectileEntity {

    public EnderPearlEntity(@Nullable Entity shooter) {
        super(EntityType.ENDER_PEARL, shooter);
    }

    private void teleportOwner(@NotNull Pos dst) {
        if (shooter instanceof LivingEntity living && !living.isDead()) {
            living.teleport(dst);
            living.damage(DamageType.FALL, 5.0f);
        }
        remove();
    }

    @Override
    protected void onBlockImpact(@NotNull Pos hitPos) {
        teleportOwner(hitPos);
    }

    @Override
    protected void onEntityImpact(@NotNull LivingEntity target) {
        target.damage(DamageType.PROJECTILE, 0.0f);
        teleportOwner(position);
    }
}
