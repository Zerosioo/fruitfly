package net.fruitflymc.server.event.entity;

import net.fruitflymc.server.entity.DamageType;
import net.fruitflymc.server.entity.LivingEntity;
import net.fruitflymc.server.event.CancellableEvent;
import net.fruitflymc.server.event.trait.EntityInstanceEvent;
import org.jetbrains.annotations.NotNull;

/**
 * Fired when a {@link LivingEntity} takes damage.
 */
public final class EntityDamageEvent implements EntityInstanceEvent, CancellableEvent {

    private final LivingEntity entity;
    private final DamageType damageType;
    private float damage;
    private boolean cancelled;

    public EntityDamageEvent(@NotNull LivingEntity entity, @NotNull DamageType damageType, float damage) {
        this.entity = entity;
        this.damageType = damageType;
        this.damage = damage;
    }

    @Override
    public @NotNull LivingEntity getEntity() {
        return entity;
    }

    public @NotNull DamageType getDamageType() {
        return damageType;
    }

    public float getDamage() {
        return damage;
    }

    public void setDamage(float damage) {
        this.damage = Math.max(0f, damage);
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
    }
}
