package net.fruitflymc.server.entity;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class EggEntity extends ProjectileEntity {

    public EggEntity(@Nullable Entity shooter) {
        super(EntityType.EGG, shooter);
    }

    @Override
    protected void onEntityImpact(@NotNull LivingEntity target) {
        target.damage(DamageType.PROJECTILE, 0.0f);
        remove();
    }
}
