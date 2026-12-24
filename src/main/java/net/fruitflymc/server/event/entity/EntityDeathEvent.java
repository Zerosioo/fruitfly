package net.fruitflymc.server.event.entity;

import net.fruitflymc.server.entity.DamageType;
import net.fruitflymc.server.entity.LivingEntity;
import net.fruitflymc.server.event.trait.EntityInstanceEvent;
import org.jetbrains.annotations.NotNull;

/**
 * Fired when a {@link LivingEntity} dies.
 */
public record EntityDeathEvent(@NotNull LivingEntity entity, @NotNull DamageType damageType)
        implements EntityInstanceEvent {

    @Override
    public @NotNull LivingEntity getEntity() {
        return entity;
    }
}
