package net.fruitflymc.server.entity;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SnowballEntity extends ProjectileEntity {

    public SnowballEntity(@Nullable Entity shooter) {
        super(EntityType.SNOWBALL, shooter);
    }

    @Override
    protected void onEntityImpact(@NotNull LivingEntity target) {
        target.damage(DamageType.PROJECTILE, 0.0f);
        remove();
    }
}
