package net.fruitflymc.server.entity;

import net.fruitflymc.server.coordinate.Pos;
import net.fruitflymc.server.entity.effect.PotionEffect;
import net.fruitflymc.server.item.potion.PotionType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SplashPotionEntity extends ProjectileEntity {

    private @NotNull PotionType potionType;

    public SplashPotionEntity(@Nullable Entity shooter, @NotNull PotionType potionType) {
        super(EntityType.SPLASH_POTION, shooter);
        this.potionType = potionType;
    }

    public @NotNull PotionType getPotionType() { return potionType; }

    private void splash() {
        if (instance == null) {
            remove();
            return;
        }
        for (Entity entity : instance.getNearbyEntities(position, 4.0)) {
            if (entity instanceof LivingEntity living && !living.isDead()) {
                for (PotionEffect effect : potionType.effects()) {
                    living.addEffect(effect);
                }
            }
        }
        remove();
    }

    @Override
    protected void onBlockImpact(@NotNull Pos hitPos) {
        splash();
    }

    @Override
    protected void onEntityImpact(@NotNull LivingEntity target) {
        splash();
    }
}
