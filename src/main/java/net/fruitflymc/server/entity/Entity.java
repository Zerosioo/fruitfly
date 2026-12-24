package net.fruitflymc.server.entity;

import net.fruitflymc.server.coordinate.Point;
import net.fruitflymc.server.coordinate.Pos;
import net.fruitflymc.server.coordinate.Vec;
import net.fruitflymc.server.event.EventDispatcher;
import net.fruitflymc.server.event.EventFilter;
import net.fruitflymc.server.event.EventNode;
import net.fruitflymc.server.event.entity.EntityDespawnEvent;
import net.fruitflymc.server.event.entity.EntitySpawnEvent;
import net.fruitflymc.server.event.entity.EntityTeleportEvent;
import net.fruitflymc.server.event.entity.EntityTickEvent;
import net.fruitflymc.server.event.instance.AddEntityToInstanceEvent;
import net.fruitflymc.server.event.instance.RemoveEntityFromInstanceEvent;
import net.fruitflymc.server.event.trait.EntityEvent;
import net.fruitflymc.server.instance.Chunk;
import net.fruitflymc.server.instance.Instance;
import net.fruitflymc.server.tag.Tag;
import net.fruitflymc.server.tag.TagHandler;
import net.fruitflymc.server.text.Component;
import net.fruitflymc.server.timer.Schedulable;
import net.fruitflymc.server.timer.Scheduler;
import org.cloudburstmc.math.vector.Vector2f;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.bedrock.packet.AddEntityPacket;
import org.cloudburstmc.protocol.bedrock.packet.RemoveEntityPacket;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Base world entity.
 */
public class Entity implements Schedulable, TagHandler {

    private static final AtomicLong NEXT_ENTITY_ID = new AtomicLong(1);
    private static final EventFilter<EntityEvent, Entity> ENTITY_FILTER =
            EventFilter.from(EntityEvent.class, Entity.class, EntityEvent::getEntity);

    protected final long entityId;
    protected final UUID uuid;
    protected final EntityType entityType;
    protected final Scheduler scheduler = Scheduler.newScheduler();
    protected final TagHandler tagHandler = TagHandler.newConcurrent();
    protected final EventNode<EntityEvent> eventNode;
    protected final Set<Player> viewers = new CopyOnWriteArraySet<>();

    protected volatile @Nullable Instance instance;
    protected volatile Pos position = Pos.ZERO;
    protected volatile Vec velocity = Vec.ZERO;
    protected volatile boolean onGround = true;
    protected volatile boolean noGravity = false;
    protected volatile boolean invisible = false;
    protected volatile boolean glowing = false;
    protected volatile boolean sneaking = false;
    protected volatile boolean sprinting = false;
    protected volatile @Nullable Component customName;
    protected volatile boolean customNameVisible = false;
    protected volatile boolean removed = false;
    protected volatile long aliveTicks = 0;

    public Entity(@NotNull EntityType entityType, @NotNull UUID uuid) {
        this.entityId = NEXT_ENTITY_ID.getAndIncrement();
        this.entityType = Objects.requireNonNull(entityType, "entityType");
        this.uuid = Objects.requireNonNull(uuid, "uuid");
        this.eventNode = EventNode.value("entity-" + entityId, ENTITY_FILTER, this);
    }

    public Entity(@NotNull EntityType entityType) {
        this(entityType, UUID.randomUUID());
    }

    public long getEntityId() {
        return entityId;
    }

    public @NotNull UUID getUuid() {
        return uuid;
    }

    public @NotNull EntityType getEntityType() {
        return entityType;
    }

    public @Nullable Instance getInstance() {
        return instance;
    }

    public @Nullable Chunk getChunk() {
        Instance inst = this.instance;
        return inst != null ? inst.getChunkAt(position) : null;
    }

    public @NotNull Pos getPosition() {
        return position;
    }

    public @NotNull Vec getVelocity() {
        return velocity;
    }

    public void setVelocity(@NotNull Vec velocity) {
        this.velocity = Objects.requireNonNull(velocity);
    }

    public boolean isOnGround() {
        return onGround;
    }

    public boolean hasNoGravity() {
        return noGravity;
    }

    public void setNoGravity(boolean noGravity) {
        this.noGravity = noGravity;
    }

    public boolean isInvisible() {
        return invisible;
    }

    public void setInvisible(boolean invisible) {
        this.invisible = invisible;
    }

    public boolean isGlowing() {
        return glowing;
    }

    public void setGlowing(boolean glowing) {
        this.glowing = glowing;
    }

    public boolean isSneaking() {
        return sneaking;
    }

    public void setSneaking(boolean sneaking) {
        this.sneaking = sneaking;
    }

    public boolean isSprinting() {
        return sprinting;
    }

    public void setSprinting(boolean sprinting) {
        this.sprinting = sprinting;
    }

    public @Nullable Component getCustomName() {
        return customName;
    }

    public void setCustomName(@Nullable Component customName) {
        this.customName = customName;
    }

    public boolean isCustomNameVisible() {
        return customNameVisible;
    }

    public void setCustomNameVisible(boolean customNameVisible) {
        this.customNameVisible = customNameVisible;
    }

    public boolean isRemoved() {
        return removed;
    }

    public long getAliveTicks() {
        return aliveTicks;
    }

    public @NotNull EventNode<EntityEvent> eventNode() {
        return eventNode;
    }

    @Override
    public @NotNull Scheduler scheduler() {
        return scheduler;
    }

    public @NotNull CompletableFuture<Void> setInstance(@NotNull Instance instance) {
        return setInstance(instance, this.position);
    }

    public @NotNull CompletableFuture<Void> setInstance(@NotNull Instance newInstance, @NotNull Pos spawnPosition) {
        Objects.requireNonNull(newInstance, "newInstance");
        Objects.requireNonNull(spawnPosition, "spawnPosition");

        AddEntityToInstanceEvent addEvent = new AddEntityToInstanceEvent(newInstance, this);
        EventDispatcher.call(addEvent);
        if (addEvent.isCancelled()) {
            return CompletableFuture.completedFuture(null);
        }

        Instance oldInstance = this.instance;
        if (oldInstance != null && oldInstance != newInstance) {
            for (Player viewer : ListCopy.copy(viewers)) {
                removeViewer(viewer);
            }
            oldInstance.removeEntity(this);
            EventDispatcher.call(new RemoveEntityFromInstanceEvent(oldInstance, this));
        }

        this.instance = newInstance;
        this.position = spawnPosition;
        this.removed = false;

        return newInstance.loadChunk(spawnPosition.chunkX(), spawnPosition.chunkZ()).thenAccept(chunk -> {
            newInstance.addEntity(this);
            onSpawn(newInstance);
            EventDispatcher.call(new EntitySpawnEvent(this, newInstance));
        });
    }

    protected void onSpawn(@NotNull Instance instance) {
        for (Player player : instance.getPlayers()) {
            if (player != this) {
                addViewer(player);
            }
        }
    }

    public @NotNull CompletableFuture<Void> teleport(@NotNull Pos newPosition) {
        Objects.requireNonNull(newPosition, "newPosition");
        Instance current = this.instance;
        if (current != null) {
            EntityTeleportEvent event = new EntityTeleportEvent(this, newPosition);
            EventDispatcher.call(event);
            if (event.isCancelled()) {
                return CompletableFuture.completedFuture(null);
            }
            newPosition = event.getNewPosition();
        }
        this.position = newPosition;
        if (current != null) {
            return current.loadChunk(newPosition.chunkX(), newPosition.chunkZ()).thenRun(() -> {});
        }
        return CompletableFuture.completedFuture(null);
    }

    public void refreshPosition(@NotNull Pos position) {
        this.position = Objects.requireNonNull(position);
    }

    public void remove() {
        if (this.removed) return;
        this.removed = true;
        Instance inst = this.instance;
        if (inst != null) {
            EventDispatcher.call(new EntityDespawnEvent(this));
            for (Player viewer : viewers.toArray(Player[]::new)) {
                removeViewer(viewer);
            }
            inst.removeEntity(this);
            EventDispatcher.call(new RemoveEntityFromInstanceEvent(inst, this));
        }
        scheduler.shutdown();
    }

    public void tick(long time) {
        if (removed) return;
        aliveTicks++;
        scheduler.process();
        if (!noGravity && !onGround) {
            velocity = velocity.add(0, -0.08, 0).mul(0.98);
        }
        if (!velocity.isZero() && instance != null) {
            Pos next = position.add(velocity);
            if (instance.getBlock(next).isSolid()) {
                velocity = Vec.ZERO;
                onGround = true;
            } else {
                position = next;
            }
        }
        EventDispatcher.call(new EntityTickEvent(this));
    }

    public @NotNull Set<Player> getViewers() {
        return Collections.unmodifiableSet(viewers);
    }

    public void addViewer(@NotNull Player player) {
        if (player == this) return;
        if (viewers.add(player)) {
            updateNewViewer(player);
        }
    }

    public void removeViewer(@NotNull Player player) {
        if (viewers.remove(player)) {
            updateOldViewer(player);
        }
    }

    protected void updateNewViewer(@NotNull Player player) {
        AddEntityPacket packet = new AddEntityPacket();
        packet.setUniqueEntityId(entityId);
        packet.setRuntimeEntityId(entityId);
        packet.setIdentifier(entityType.name());
        packet.setPosition(Vector3f.from((float) position.x(), (float) position.y(), (float) position.z()));
        packet.setMotion(Vector3f.from((float) velocity.x(), (float) velocity.y(), (float) velocity.z()));
        packet.setRotation(Vector2f.from(position.pitch(), position.yaw()));
        packet.setHeadRotation(position.yaw());
        packet.setBodyRotation(position.yaw());
        player.sendPacket(packet);
    }

    protected void updateOldViewer(@NotNull Player player) {
        RemoveEntityPacket packet = new RemoveEntityPacket();
        packet.setUniqueEntityId(entityId);
        player.sendPacket(packet);
    }

    public double getDistance(@NotNull Entity other) {
        return position.distance(other.position);
    }

    public double getDistanceSquared(@NotNull Point point) {
        return position.distanceSquared(point);
    }

    @Override
    public <T> @Nullable T getTag(@NotNull Tag<T> tag) {
        return tagHandler.getTag(tag);
    }

    @Override
    public <T> void setTag(@NotNull Tag<T> tag, @Nullable T value) {
        tagHandler.setTag(tag, value);
    }

    @Override
    public @NotNull TagHandler newHandler() {
        return tagHandler.newHandler();
    }

    private static final class ListCopy {
        static Player[] copy(Set<Player> set) {
            return set.toArray(Player[]::new);
        }
    }
}
