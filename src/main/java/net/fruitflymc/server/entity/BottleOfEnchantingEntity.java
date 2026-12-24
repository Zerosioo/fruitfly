package net.fruitflymc.server.entity;

import net.fruitflymc.server.coordinate.Pos;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.ThreadLocalRandom;

public class BottleOfEnchantingEntity extends ProjectileEntity {

    public BottleOfEnchantingEntity(@Nullable Entity shooter) {
        super(EntityType.XP_BOTTLE, shooter);
    }

    private void burst() {
        if (instance != null) {
            int xp = 3 + ThreadLocalRandom.current().nextInt(9);
            ExperienceOrb orb = new ExperienceOrb(xp);
            orb.setInstance(instance, position);
        }
        remove();
    }

    @Override
    protected void onBlockImpact(@NotNull Pos hitPos) {
        burst();
    }

    @Override
    protected void onEntityImpact(@NotNull LivingEntity target) {
        burst();
    }
}
