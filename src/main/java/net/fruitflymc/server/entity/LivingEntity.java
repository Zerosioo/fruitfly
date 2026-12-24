package net.fruitflymc.server.entity;

import net.fruitflymc.server.entity.effect.EffectType;
import net.fruitflymc.server.entity.effect.PotionEffect;
import net.fruitflymc.server.event.EventDispatcher;
import net.fruitflymc.server.event.entity.EntityDamageEvent;
import net.fruitflymc.server.event.entity.EntityDeathEvent;
import org.cloudburstmc.protocol.bedrock.packet.MobEffectPacket;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Living entity with health, damage handling, potion effects, fire/fall state, and death lifecycle.
 */
public class LivingEntity extends Entity {

    protected volatile float maxHealth = 20.0f;
    protected volatile float health = 20.0f;
    protected volatile boolean dead = false;
    protected volatile int invulnerableTicks = 0;
    protected volatile int fireTicks = 0;
    protected volatile double fallDistance = 0.0;
    protected final Map<EffectType, PotionEffect> effects = new ConcurrentHashMap<>();

    public LivingEntity(@NotNull EntityType entityType, @NotNull UUID uuid) {
        super(entityType, uuid);
    }

    public LivingEntity(@NotNull EntityType entityType) {
        super(entityType);
    }

    public float getMaxHealth() {
        return maxHealth;
    }

    public void setMaxHealth(float maxHealth) {
        this.maxHealth = Math.max(1.0f, maxHealth);
        if (this.health > this.maxHealth) {
            this.health = this.maxHealth;
        }
    }

    public float getHealth() {
        return health;
    }

    public void setHealth(float health) {
        this.health = Math.max(0f, Math.min(maxHealth, health));
        if (this.health <= 0f && !dead) {
            kill();
        }
    }

    public void heal() {
        setHealth(maxHealth);
    }

    public boolean isDead() {
        return dead;
    }

    public int getFireTicks() {
        return fireTicks;
    }

    public void setFireTicks(int fireTicks) {
        this.fireTicks = Math.max(0, fireTicks);
    }

    public boolean isOnFire() {
        return fireTicks > 0;
    }

    public double getFallDistance() {
        return fallDistance;
    }

    public void setFallDistance(double fallDistance) {
        this.fallDistance = Math.max(0.0, fallDistance);
    }

    public void addEffect(@NotNull PotionEffect effect) {
        Objects.requireNonNull(effect, "effect");
        EffectType type = effect.type();
        if (type.instant()) {
            if (type == EffectType.INSTANT_HEALTH) {
                setHealth(health + 4.0f * effect.level());
            } else if (type == EffectType.INSTANT_DAMAGE) {
                damage(DamageType.MAGIC, 6.0f * effect.level());
            }
            return;
        }
        PotionEffect previous = effects.put(type, effect);
        onEffectChanged(effect, previous == null ? MobEffectPacket.Event.ADD : MobEffectPacket.Event.MODIFY);
    }

    public void removeEffect(@NotNull EffectType type) {
        PotionEffect removed = effects.remove(type);
        if (removed != null) {
            onEffectChanged(removed, MobEffectPacket.Event.REMOVE);
        }
    }

    public void clearEffects() {
        for (EffectType type : new ArrayList<>(effects.keySet())) {
            removeEffect(type);
        }
    }

    public @Nullable PotionEffect getEffect(@NotNull EffectType type) {
        return effects.get(type);
    }

    public boolean hasEffect(@NotNull EffectType type) {
        return effects.containsKey(type);
    }

    public @NotNull Collection<PotionEffect> getEffects() {
        return Collections.unmodifiableCollection(effects.values());
    }

    protected void onEffectChanged(@NotNull PotionEffect effect, @NotNull MobEffectPacket.Event event) {
        if (this instanceof Player player) {
            MobEffectPacket packet = new MobEffectPacket();
            packet.setRuntimeEntityId(entityId);
            packet.setEvent(event);
            packet.setEffectId(effect.type().id());
            packet.setAmplifier(effect.amplifier());
            packet.setParticles(!effect.particlesHidden());
            packet.setDuration(effect.infinite() ? -1 : effect.durationTicks());
            packet.setAmbient(effect.ambient());
            packet.setTick(instance != null ? instance.getWorldAge() : 0L);
            player.sendPacket(packet);
        }
    }

    public boolean damage(@NotNull DamageType type, float amount) {
        if (dead || invulnerableTicks > 0 || amount <= 0f) {
            return false;
        }
        EntityDamageEvent event = new EntityDamageEvent(this, type, amount);
        EventDispatcher.call(event);
        if (event.isCancelled() || event.getDamage() <= 0f) {
            return false;
        }
        float next = Math.max(0f, this.health - event.getDamage());
        this.health = next;
        this.invulnerableTicks = 10;
        if (next <= 0f) {
            onDeath(type);
        }
        return true;
    }

    public void kill() {
        if (dead) return;
        this.health = 0f;
        onDeath(DamageType.GENERIC);
    }

    protected void onDeath(@NotNull DamageType cause) {
        this.dead = true;
        clearEffects();
        EventDispatcher.call(new EntityDeathEvent(this, cause));
    }

    @Override
    public void tick(long time) {
        super.tick(time);
        if (invulnerableTicks > 0) {
            invulnerableTicks--;
        }
        if (fireTicks > 0) {
            fireTicks--;
            if (fireTicks % 20 == 0 && !hasEffect(EffectType.FIRE_RESISTANCE)) {
                damage(DamageType.ON_FIRE, 1.0f);
            }
        }
        if (!effects.isEmpty()) {
            for (Map.Entry<EffectType, PotionEffect> entry : new ArrayList<>(effects.entrySet())) {
                PotionEffect eff = entry.getValue();
                EffectType type = eff.type();
                if (!eff.infinite()) {
                    if (eff.durationTicks() <= 1) {
                        removeEffect(type);
                        continue;
                    }
                    effects.put(type, eff.withDuration(eff.durationTicks() - 1));
                }
                if (type == EffectType.REGENERATION && aliveTicks % Math.max(1, 50 >> eff.amplifier()) == 0) {
                    if (health > 0f && health < maxHealth) {
                        setHealth(health + 1.0f);
                    }
                } else if (type == EffectType.POISON && aliveTicks % Math.max(1, 25 >> eff.amplifier()) == 0) {
                    if (health > 1.0f) {
                        damage(DamageType.MAGIC, Math.min(1.0f, health - 1.0f));
                    }
                } else if (type == EffectType.FATAL_POISON && aliveTicks % Math.max(1, 25 >> eff.amplifier()) == 0) {
                    damage(DamageType.MAGIC, 1.0f);
                } else if (type == EffectType.WITHER && aliveTicks % Math.max(1, 40 >> eff.amplifier()) == 0) {
                    damage(DamageType.WITHER, 1.0f);
                }
            }
        }
    }
}
