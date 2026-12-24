package net.fruitflymc.server.entity;

import net.fruitflymc.server.coordinate.Pos;
import net.fruitflymc.server.item.potion.PotionType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class LingeringPotionEntity extends ProjectileEntity {

    private final PotionType potionType;

    public LingeringPotionEntity(@Nullable Entity shooter, @NotNull PotionType potionType) {
        super(EntityType.LINGERING_POTION, shooter);
        this.potionType = potionType;
    }

    public @NotNull PotionType getPotionType() { return potionType; }

    private void spawnCloud() {
        if (instance != null) {
            AreaEffectCloud cloud = new AreaEffectCloud(potionType);
            cloud.setInstance(instance, position);
        }
        remove();
    }

    @Override
    protected void onBlockImpact(@NotNull Pos hitPos) {
        spawnCloud();
    }

    @Override
    protected void onEntityImpact(@NotNull LivingEntity target) {
        spawnCloud();
    }
}
