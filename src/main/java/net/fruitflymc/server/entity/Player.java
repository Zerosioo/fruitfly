package net.fruitflymc.server.entity;

import net.fruitflymc.server.bossbar.BossBar;
import net.fruitflymc.server.command.CommandSender;
import net.fruitflymc.server.coordinate.Point;
import net.fruitflymc.server.coordinate.Pos;
import net.fruitflymc.server.coordinate.Vec;
import net.fruitflymc.server.entity.effect.EffectType;
import net.fruitflymc.server.entity.effect.PotionEffect;
import net.fruitflymc.server.event.EventDispatcher;
import net.fruitflymc.server.event.inventory.InventoryCloseEvent;
import net.fruitflymc.server.event.inventory.InventoryOpenEvent;
import net.fruitflymc.server.event.player.PlayerGameModeChangeEvent;
import net.fruitflymc.server.event.player.PlayerSpawnEvent;
import net.fruitflymc.server.form.Form;
import net.fruitflymc.server.instance.Chunk;
import net.fruitflymc.server.instance.Instance;
import net.fruitflymc.server.instance.block.Block;
import net.fruitflymc.server.inventory.AbstractInventory;
import net.fruitflymc.server.inventory.Inventory;
import net.fruitflymc.server.inventory.InventoryType;
import net.fruitflymc.server.inventory.PlayerInventory;
import net.fruitflymc.server.item.FoodInfo;
import net.fruitflymc.server.item.ItemStack;
import net.fruitflymc.server.network.PlayerConnection;
import net.fruitflymc.server.particle.Particle;
import net.fruitflymc.server.player.debug.DebugShape;
import net.fruitflymc.server.player.dialogue.Dialogue;
import net.fruitflymc.server.player.hud.HudElement;
import net.fruitflymc.server.sound.Sound;
import net.fruitflymc.server.text.Component;
import net.fruitflymc.server.text.Title;
import net.fruitflymc.server.world.Difficulty;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.bedrock.data.Ability;
import org.cloudburstmc.protocol.bedrock.data.AbilityLayer;
import org.cloudburstmc.protocol.bedrock.data.AttributeData;
import org.cloudburstmc.protocol.bedrock.data.HudVisibility;
import org.cloudburstmc.protocol.bedrock.data.PlayerPermission;
import org.cloudburstmc.protocol.bedrock.data.command.CommandPermission;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.cloudburstmc.protocol.bedrock.packet.*;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Represents a connected Bedrock player
 * while exposing Bedrock-native features such as {@link #sendForm(Form)} and {@link #getXuid()}.
 */
public class Player extends LivingEntity implements CommandSender {

    private static final AtomicInteger NEXT_FORM_ID = new AtomicInteger(1);

    private final PlayerConnection playerConnection;
    private final String username;
    private final String xuid;
    private final PlayerInventory inventory;
    private final Inventory enderChest;
    private final Set<Long> loadedChunks = ConcurrentHashMap.newKeySet();
    private volatile CompletableFuture<Void> pendingChunksFuture = CompletableFuture.completedFuture(null);
    private final Map<Integer, Form> pendingForms = new ConcurrentHashMap<>();
    private final Map<Long, DebugShape> debugShapes = new ConcurrentHashMap<>();

    private volatile PlayerSkin skin;
    private volatile GameMode gameMode = GameMode.SURVIVAL;
    private volatile byte heldSlot = 0;
    private volatile int food = 20;
    private volatile float foodSaturation = 5.0f;
    private volatile float foodExhaustion = 0.0f;
    private volatile int foodTick = 0;
    private volatile int level = 0;
    private volatile float exp = 0.0f;
    private volatile int totalExperience = 0;
    private volatile int airSupply = 300;
    private volatile int maxAirSupply = 300;
    private volatile boolean allowFlying = false;
    private volatile boolean flying = false;
    private volatile float flyingSpeed = 0.05f;
    private volatile int viewDistance = 8;
    private volatile Pos respawnPoint = new Pos(0, 64, 0);
    private volatile @Nullable Vec sleepingPos;
    private volatile @Nullable Dialogue activeDialogue;
    private volatile long activeDialogueNpcId = -1;
    private volatile @Nullable AbstractInventory openInventory;
    private volatile boolean spawned = false;

    public Player(
            @NotNull PlayerConnection playerConnection,
            @NotNull UUID uuid,
            @NotNull String username,
            @NotNull String xuid,
            @NotNull PlayerSkin skin
    ) {
        super(EntityType.PLAYER, uuid);
        this.playerConnection = Objects.requireNonNull(playerConnection);
        this.username = Objects.requireNonNull(username);
        this.xuid = Objects.requireNonNull(xuid);
        this.skin = Objects.requireNonNull(skin);
        this.inventory = new PlayerInventory(this);
        this.enderChest = new Inventory(InventoryType.CHEST_3_ROW, "Ender Chest");
        this.playerConnection.setPlayer(this);
    }

    public Player(@NotNull PlayerConnection playerConnection, @NotNull UUID uuid, @NotNull String username) {
        this(playerConnection, uuid, username, "", PlayerSkin.EMPTY);
    }

    public @NotNull PlayerConnection getPlayerConnection() {
        return playerConnection;
    }

    public @NotNull String getUsername() {
        return username;
    }

    public @NotNull String getXuid() {
        return xuid;
    }

    public @NotNull PlayerSkin getSkin() {
        return skin;
    }

    public void setSkin(@NotNull PlayerSkin skin) {
        this.skin = Objects.requireNonNull(skin);
    }

    public @NotNull GameMode getGameMode() {
        return gameMode;
    }

    public boolean setGameMode(@NotNull GameMode gameMode) {
        Objects.requireNonNull(gameMode);
        if (this.gameMode == gameMode) return true;
        PlayerGameModeChangeEvent event = new PlayerGameModeChangeEvent(this, gameMode);
        EventDispatcher.call(event);
        if (event.isCancelled()) return false;
        this.gameMode = event.getNewGameMode();
        if (this.gameMode == GameMode.CREATIVE || this.gameMode == GameMode.SPECTATOR) {
            this.allowFlying = true;
        } else {
            this.allowFlying = false;
            this.flying = false;
        }
        SetPlayerGameTypePacket packet = new SetPlayerGameTypePacket();
        packet.setGamemode(this.gameMode.id());
        sendPacket(packet);
        sendAbilities();
        return true;
    }

    public @NotNull PlayerInventory getInventory() {
        return inventory;
    }

    public @NotNull ItemStack getItemInMainHand() {
        return inventory.getItemInMainHand();
    }

    public @NotNull ItemStack getItemInOffHand() {
        return inventory.getItemInOffHand();
    }

    public byte getHeldSlot() {
        return heldSlot;
    }

    public void setHeldSlot(byte slot) {
        if (slot < 0 || slot > 8) {
            throw new IllegalArgumentException("Held slot must be 0..8, got " + slot);
        }
        this.heldSlot = slot;
    }

    public int getFood() {
        return food;
    }

    public void setFood(int food) {
        this.food = Math.max(0, Math.min(20, food));
    }

    public float getFoodSaturation() {
        return foodSaturation;
    }

    public void setFoodSaturation(float foodSaturation) {
        this.foodSaturation = Math.max(0f, Math.min(20f, foodSaturation));
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = Math.max(0, level);
    }

    public float getExp() {
        return exp;
    }

    public void setExp(float exp) {
        this.exp = Math.max(0f, Math.min(1f, exp));
    }

    public boolean isAllowFlying() {
        return allowFlying;
    }

    public void setAllowFlying(boolean allowFlying) {
        this.allowFlying = allowFlying;
        if (!allowFlying) {
            this.flying = false;
        }
        sendAbilities();
    }

    public boolean isFlying() {
        return flying;
    }

    public void setFlying(boolean flying) {
        this.flying = flying && allowFlying;
        sendAbilities();
    }

    public float getFlyingSpeed() {
        return flyingSpeed;
    }

    public void setFlyingSpeed(float flyingSpeed) {
        this.flyingSpeed = flyingSpeed;
        sendAbilities();
    }

    public int getViewDistance() {
        return viewDistance;
    }

    public void setViewDistance(int viewDistance) {
        this.viewDistance = Math.max(2, Math.min(32, viewDistance));
    }

    public @NotNull Pos getRespawnPoint() {
        return respawnPoint;
    }

    public void setRespawnPoint(@NotNull Pos respawnPoint) {
        this.respawnPoint = Objects.requireNonNull(respawnPoint);
    }

    public int getLatency() {
        return playerConnection.getLatency();
    }

    public boolean isOnline() {
        return playerConnection.isOnline();
    }

    public void sendPacket(@NotNull BedrockPacket packet) {
        if (playerConnection.isOnline()) {
            playerConnection.sendPacket(packet);
        }
    }

    @Override
    public void sendMessage(@NotNull Component message) {
        TextPacket packet = new TextPacket();
        packet.setType(TextPacket.Type.RAW);
        packet.setNeedsTranslation(false);
        packet.setSourceName("");
        packet.setXuid("");
        packet.setPlatformChatId("");
        packet.setMessage(message.toLegacyString());
        packet.setFilteredMessage("");
        sendPacket(packet);
    }

    public void sendActionBar(@NotNull Component message) {
        SetTitlePacket packet = new SetTitlePacket();
        packet.setType(SetTitlePacket.Type.ACTIONBAR);
        packet.setText(message.toLegacyString());
        packet.setFilteredTitleText("");
        packet.setXuid("");
        packet.setPlatformOnlineId("");
        sendPacket(packet);
    }

    public void sendTitle(@NotNull Title title) {
        SetTitlePacket times = new SetTitlePacket();
        times.setType(SetTitlePacket.Type.TIMES);
        times.setText("");
        times.setFilteredTitleText("");
        times.setFadeInTime(title.fadeInTicks());
        times.setStayTime(title.stayTicks());
        times.setFadeOutTime(title.fadeOutTicks());
        times.setXuid("");
        times.setPlatformOnlineId("");
        sendPacket(times);

        SetTitlePacket sub = new SetTitlePacket();
        sub.setType(SetTitlePacket.Type.SUBTITLE);
        sub.setText(title.subtitle().toLegacyString());
        sub.setFilteredTitleText("");
        sub.setXuid("");
        sub.setPlatformOnlineId("");
        sendPacket(sub);

        SetTitlePacket main = new SetTitlePacket();
        main.setType(SetTitlePacket.Type.TITLE);
        main.setText(title.title().toLegacyString());
        main.setFilteredTitleText("");
        main.setXuid("");
        main.setPlatformOnlineId("");
        sendPacket(main);
    }

    public void showBossBar(@NotNull BossBar bossBar) {
        bossBar.addViewer(this);
    }

    public void hideBossBar(@NotNull BossBar bossBar) {
        bossBar.removeViewer(this);
    }

    public void playSound(@NotNull Sound sound, @NotNull Point position) {
        PlaySoundPacket packet = new PlaySoundPacket();
        packet.setSound(sound.name());
        packet.setPosition(Vector3f.from((float) position.x(), (float) position.y(), (float) position.z()));
        packet.setVolume(sound.volume());
        packet.setPitch(sound.pitch());
        sendPacket(packet);
    }

    public void playSound(@NotNull Sound sound) {
        playSound(sound, this.position);
    }

    public void spawnParticle(@NotNull Particle particle, @NotNull Point position) {
        Instance inst = getInstance();
        SpawnParticleEffectPacket packet = new SpawnParticleEffectPacket();
        packet.setDimensionId(inst != null ? inst.getDimensionType().bedrockDimensionId() : 0);
        packet.setUniqueEntityId(-1);
        packet.setPosition(Vector3f.from((float) position.x(), (float) position.y(), (float) position.z()));
        packet.setIdentifier(particle.identifier());
        packet.setMolangVariablesJson(Optional.empty());
        sendPacket(packet);
    }

    /**
     * Sends a Bedrock UI {@link Form} ({@code SimpleForm}, {@code ModalForm}, or {@code CustomForm})
     * to the player and registers its response handler.
     */
    public int sendForm(@NotNull Form form) {
        int formId = NEXT_FORM_ID.getAndIncrement();
        pendingForms.put(formId, form);
        ModalFormRequestPacket packet = new ModalFormRequestPacket();
        packet.setFormId(formId);
        packet.setFormData(form.toJson());
        sendPacket(packet);
        return formId;
    }

    public @Nullable Form takePendingForm(int formId) {
        return pendingForms.remove(formId);
    }

    public @NotNull Inventory getEnderChest() {
        return enderChest;
    }

    public float getFoodExhaustion() {
        return foodExhaustion;
    }

    public void setFoodExhaustion(float foodExhaustion) {
        this.foodExhaustion = Math.max(0f, foodExhaustion);
    }

    public int getFoodTick() {
        return foodTick;
    }

    public void setFoodTick(int foodTick) {
        this.foodTick = Math.max(0, foodTick);
    }

    public int getTotalExperience() {
        return totalExperience;
    }

    public void setTotalExperience(int totalExperience) {
        this.totalExperience = Math.max(0, totalExperience);
    }

    public void addExperience(int amount) {
        if (amount == 0) return;
        this.totalExperience = Math.max(0, this.totalExperience + amount);
        // Approximate Bedrock level/progress recalculation
        int rem = this.totalExperience;
        int lvl = 0;
        while (true) {
            int toNext = lvl >= 30 ? 112 + (lvl - 30) * 9 : (lvl >= 15 ? 37 + (lvl - 15) * 5 : 7 + lvl * 2);
            if (rem < toNext) {
                this.level = lvl;
                this.exp = toNext > 0 ? (float) rem / toNext : 0f;
                break;
            }
            rem -= toNext;
            lvl++;
        }
    }

    public int getAirSupply() {
        return airSupply;
    }

    public void setAirSupply(int airSupply) {
        this.airSupply = Math.max(0, Math.min(maxAirSupply, airSupply));
    }

    public int getMaxAirSupply() {
        return maxAirSupply;
    }

    public void setMaxAirSupply(int maxAirSupply) {
        this.maxAirSupply = Math.max(1, maxAirSupply);
        if (this.airSupply > this.maxAirSupply) {
            this.airSupply = this.maxAirSupply;
        }
    }

    public void sleep(@NotNull Point bedPosition) {
        this.sleepingPos = Vec.fromPoint(bedPosition);
    }

    public @Nullable Vec getSleepingPosition() {
        return sleepingPos;
    }

    public boolean isSleeping() {
        return sleepingPos != null;
    }

    public void wake() {
        this.sleepingPos = null;
    }

    public void sendDialogue(@NotNull Dialogue dialogue) {
        sendDialogue(this, dialogue);
    }

    public void sendDialogue(@NotNull Entity npc, @NotNull Dialogue dialogue) {
        Objects.requireNonNull(npc, "npc");
        Objects.requireNonNull(dialogue, "dialogue");
        this.activeDialogue = dialogue;
        this.activeDialogueNpcId = npc.getEntityId();

        NpcDialoguePacket packet = new NpcDialoguePacket();
        packet.setUniqueEntityId(npc.getEntityId());
        packet.setAction(NpcDialoguePacket.Action.OPEN);
        packet.setDialogue(dialogue.body());
        packet.setSceneName(dialogue.sceneName());
        packet.setNpcName(dialogue.title());
        packet.setActionJson(dialogue.actionJson());
        sendPacket(packet);
    }

    public void closeDialogue() {
        Dialogue prev = this.activeDialogue;
        long npcId = this.activeDialogueNpcId;
        this.activeDialogue = null;
        this.activeDialogueNpcId = -1;
        if (prev != null) {
            NpcDialoguePacket packet = new NpcDialoguePacket();
            packet.setUniqueEntityId(npcId);
            packet.setAction(NpcDialoguePacket.Action.CLOSE);
            packet.setDialogue("");
            packet.setSceneName(prev.sceneName());
            packet.setNpcName("");
            packet.setActionJson("");
            sendPacket(packet);
        }
    }

    public @Nullable Dialogue getActiveDialogue() {
        return activeDialogue;
    }

    public long getActiveDialogueNpcId() {
        return activeDialogueNpcId;
    }

    public void clearActiveDialogueState() {
        this.activeDialogue = null;
        this.activeDialogueNpcId = -1;
    }

    public void hideHud(@NotNull HudElement... elements) {
        if (elements.length == 0) return;
        SetHudPacket packet = new SetHudPacket();
        packet.setVisibility(HudVisibility.HIDE);
        for (HudElement el : elements) {
            packet.getElements().add(el.toBedrock());
        }
        sendPacket(packet);
    }

    public void showHud(@NotNull HudElement... elements) {
        if (elements.length == 0) return;
        SetHudPacket packet = new SetHudPacket();
        packet.setVisibility(HudVisibility.RESET);
        for (HudElement el : elements) {
            packet.getElements().add(el.toBedrock());
        }
        sendPacket(packet);
    }

    public void resetHud() {
        showHud(HudElement.values());
    }

    public void addDebugShape(@NotNull DebugShape shape) {
        Objects.requireNonNull(shape, "shape");
        debugShapes.put(shape.id(), shape);
        int dim = instance != null ? instance.getDimensionType().bedrockDimensionId() : 0;
        DebugDrawerPacket packet = new DebugDrawerPacket();
        packet.getShapes().add(shape.toBedrock(dim));
        sendPacket(packet);
    }

    public void removeDebugShape(@NotNull DebugShape shape) {
        Objects.requireNonNull(shape, "shape");
        if (debugShapes.remove(shape.id()) != null) {
            int dim = instance != null ? instance.getDimensionType().bedrockDimensionId() : 0;
            DebugDrawerPacket packet = new DebugDrawerPacket();
            packet.getShapes().add(new org.cloudburstmc.protocol.bedrock.data.debugshape.DebugShape(shape.id(), dim));
            sendPacket(packet);
        }
    }

    public void clearDebugShapes() {
        if (debugShapes.isEmpty()) return;
        int dim = instance != null ? instance.getDimensionType().bedrockDimensionId() : 0;
        DebugDrawerPacket packet = new DebugDrawerPacket();
        for (DebugShape shape : debugShapes.values()) {
            packet.getShapes().add(new org.cloudburstmc.protocol.bedrock.data.debugshape.DebugShape(shape.id(), dim));
        }
        debugShapes.clear();
        sendPacket(packet);
    }

    public @NotNull Collection<DebugShape> getDebugShapes() {
        return Collections.unmodifiableCollection(debugShapes.values());
    }

    public @Nullable AbstractInventory getOpenInventory() {
        return openInventory;
    }

    public boolean openInventory(@NotNull AbstractInventory inventory) {
        InventoryOpenEvent event = new InventoryOpenEvent(inventory, this);
        EventDispatcher.call(event);
        if (event.isCancelled()) {
            return false;
        }
        if (this.openInventory != null) {
            closeInventory();
        }
        this.openInventory = inventory;
        inventory.addViewer(this);
        return true;
    }

    public void closeInventory() {
        AbstractInventory inv = this.openInventory;
        if (inv != null) {
            inv.removeViewer(this);
            this.openInventory = null;
            EventDispatcher.call(new InventoryCloseEvent(inv, this));
        }
    }

    public void kick(@NotNull Component reason) {
        playerConnection.disconnect(reason);
    }

    public void kick(@NotNull String reason) {
        kick(Component.text(reason));
    }

    public void respawn() {
        this.dead = false;
        this.health = this.maxHealth;
        this.food = 20;
        this.airSupply = this.maxAirSupply;
        this.fireTicks = 0;
        teleport(respawnPoint);
    }

    @Override
    protected void onSpawn(@NotNull Instance instance) {
        boolean firstSpawn = !this.spawned;
        this.spawned = true;
        refreshVisibleChunks(instance);

        for (Entity entity : instance.getEntities()) {
            if (entity != this) {
                entity.addViewer(this);
                if (entity instanceof Player other) {
                    this.addViewer(other);
                }
            }
        }
        EventDispatcher.call(new PlayerSpawnEvent(this, instance, firstSpawn));
    }

    @Override
    public @NotNull CompletableFuture<Void> teleport(@NotNull Pos newPosition) {
        return super.teleport(newPosition).thenRun(() -> {
            MovePlayerPacket packet = new MovePlayerPacket();
            packet.setRuntimeEntityId(entityId);
            packet.setPosition(Vector3f.from((float) newPosition.x(), (float) (newPosition.y() + 1.62), (float) newPosition.z()));
            packet.setRotation(Vector3f.from(newPosition.pitch(), newPosition.yaw(), newPosition.yaw()));
            packet.setMode(MovePlayerPacket.Mode.TELEPORT);
            packet.setTeleportationCause(MovePlayerPacket.TeleportationCause.COMMAND);
            packet.setOnGround(onGround);
            sendPacket(packet);

            Instance inst = getInstance();
            if (inst != null) {
                refreshVisibleChunks(inst);
            }
        });
    }

    public void refreshVisibleChunks(@NotNull Instance instance) {
        refreshVisibleChunksAsync(instance);
    }

    public @NotNull CompletableFuture<Void> refreshVisibleChunksAsync(@NotNull Instance instance) {
        int centerX = position.chunkX();
        int centerZ = position.chunkZ();
        int effectiveRadius = Math.max(2, Math.min(viewDistance, 8));

        NetworkChunkPublisherUpdatePacket publisher = new NetworkChunkPublisherUpdatePacket();
        publisher.setPosition(org.cloudburstmc.math.vector.Vector3i.from(position.blockX(), position.blockY(), position.blockZ()));
        publisher.setRadius(effectiveRadius << 4);
        sendPacket(publisher);

        List<CompletableFuture<Void>> pending = new ArrayList<>();
        for (int dx = -effectiveRadius; dx <= effectiveRadius; dx++) {
            for (int dz = -effectiveRadius; dz <= effectiveRadius; dz++) {
                int cx = centerX + dx;
                int cz = centerZ + dz;
                long key = Chunk.index(cx, cz);
                if (loadedChunks.add(key)) {
                    pending.add(instance.loadChunk(cx, cz).thenAccept(chunk -> {
                        if (chunk != null && isOnline()) {
                            chunk.addViewer(this);
                        }
                    }));
                }
            }
        }
        CompletableFuture<Void> all = pending.isEmpty()
                ? CompletableFuture.completedFuture(null)
                : CompletableFuture.allOf(pending.toArray(CompletableFuture[]::new));
        this.pendingChunksFuture = all;
        return all;
    }

    public @NotNull CompletableFuture<Void> awaitPendingChunks() {
        return pendingChunksFuture;
    }

    public int getLoadedChunkCount() {
        return loadedChunks.size();
    }

    public void sendAbilities() {
        UpdateAbilitiesPacket packet = new UpdateAbilitiesPacket();
        packet.setUniqueEntityId(entityId);
        packet.setPlayerPermission(PlayerPermission.OPERATOR);
        packet.setCommandPermission(CommandPermission.ADMIN);

        AbilityLayer layer = new AbilityLayer();
        layer.setLayerType(AbilityLayer.Type.BASE);
        layer.getAbilitiesSet().addAll(EnumSet.of(
                Ability.BUILD, Ability.MINE, Ability.DOORS_AND_SWITCHES,
                Ability.OPEN_CONTAINERS, Ability.ATTACK_PLAYERS, Ability.ATTACK_MOBS,
                Ability.INVULNERABLE, Ability.FLYING, Ability.MAY_FLY, Ability.INSTABUILD,
                Ability.FLY_SPEED, Ability.WALK_SPEED, Ability.NO_CLIP, Ability.VERTICAL_FLY_SPEED
        ));
        layer.getAbilityValues().addAll(EnumSet.of(
                Ability.BUILD, Ability.MINE, Ability.DOORS_AND_SWITCHES,
                Ability.OPEN_CONTAINERS, Ability.ATTACK_PLAYERS, Ability.ATTACK_MOBS
        ));
        if (gameMode == GameMode.CREATIVE) {
            layer.getAbilityValues().add(Ability.INVULNERABLE);
            layer.getAbilityValues().add(Ability.INSTABUILD);
        } else if (gameMode == GameMode.SPECTATOR) {
            layer.getAbilityValues().add(Ability.INVULNERABLE);
            layer.getAbilityValues().add(Ability.NO_CLIP);
        }
        if (allowFlying) {
            layer.getAbilityValues().add(Ability.MAY_FLY);
        }
        if (flying) {
            layer.getAbilityValues().add(Ability.FLYING);
        }
        layer.setFlySpeed(flyingSpeed);
        layer.setVerticalFlySpeed(1.0f);
        layer.setWalkSpeed(0.1f);
        packet.getAbilityLayers().add(layer);
        sendPacket(packet);
    }

    public void sendEntityData() {
        SetEntityDataPacket packet = new SetEntityDataPacket();
        packet.setRuntimeEntityId(entityId);
        packet.setTick(instance != null ? instance.getWorldAge() : 0L);
        org.cloudburstmc.protocol.bedrock.data.entity.EntityDataMap metadata = packet.getMetadata();
        EnumMap<org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag, Boolean> flags =
                org.cloudburstmc.protocol.bedrock.data.entity.EntityDataMap.flagsOf(
                        org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag.CAN_CLIMB,
                        org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag.BREATHING,
                        org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag.HAS_COLLISION,
                        org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag.HAS_GRAVITY
                );
        if (sneaking) flags.put(org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag.SNEAKING, true);
        if (sprinting) flags.put(org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag.SPRINTING, true);
        if (invisible) flags.put(org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag.INVISIBLE, true);
        metadata.putFlags(flags);
        metadata.put(org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes.AIR_SUPPLY, (short) Math.max(0, airSupply));
        metadata.put(org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes.AIR_SUPPLY_MAX, (short) Math.max(0, maxAirSupply));
        metadata.put(org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes.SCALE, 1.0f);
        metadata.put(org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes.WIDTH, 0.6f);
        metadata.put(org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes.HEIGHT, 1.8f);
        metadata.put(org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes.NAME, username);
        sendPacket(packet);
    }

    public void exhaust(float points) {
        if (points <= 0f || gameMode == GameMode.CREATIVE || gameMode == GameMode.SPECTATOR) return;
        this.foodExhaustion += points;
        boolean changed = false;
        while (this.foodExhaustion >= 4.0f) {
            this.foodExhaustion -= 4.0f;
            if (this.foodSaturation > 0f) {
                this.foodSaturation = Math.max(0f, this.foodSaturation - 1.0f);
                changed = true;
            } else if (this.food > 0) {
                this.food--;
                changed = true;
            }
        }
        if (changed) {
            sendAttributes();
        }
    }

    public void saturate(int foodPoints, float saturationPoints) {
        this.food = Math.max(0, Math.min(20, this.food + foodPoints));
        this.foodSaturation = Math.max(0f, Math.min((float) this.food, this.foodSaturation + saturationPoints));
        sendAttributes();
    }

    public boolean consumeFood(@NotNull ItemStack stack) {
        FoodInfo info = FoodInfo.forMaterial(stack.material());
        if (info == null) return false;
        if (!info.alwaysEdible() && this.food >= 20 && gameMode != GameMode.CREATIVE) {
            return false;
        }
        saturate(info.foodPoints(), info.saturation());
        String name = stack.material().name();
        if ("minecraft:golden_apple".equals(name)) {
            addEffect(PotionEffect.of(EffectType.REGENERATION, 2, Duration.ofSeconds(5)));
            addEffect(PotionEffect.of(EffectType.ABSORPTION, 1, Duration.ofMinutes(2)));
        } else if ("minecraft:enchanted_golden_apple".equals(name)) {
            addEffect(PotionEffect.of(EffectType.REGENERATION, 2, Duration.ofSeconds(20)));
            addEffect(PotionEffect.of(EffectType.ABSORPTION, 4, Duration.ofMinutes(2)));
            addEffect(PotionEffect.of(EffectType.RESISTANCE, 1, Duration.ofMinutes(5)));
            addEffect(PotionEffect.of(EffectType.FIRE_RESISTANCE, 1, Duration.ofMinutes(5)));
        } else if ("minecraft:rotten_flesh".equals(name)) {
            addEffect(PotionEffect.of(EffectType.HUNGER, 1, Duration.ofSeconds(30)));
        } else if ("minecraft:spider_eye".equals(name)) {
            addEffect(PotionEffect.of(EffectType.POISON, 1, Duration.ofSeconds(4)));
        }
        playSound(Sound.BURP);
        return true;
    }

    public void sendAttributes() {
        UpdateAttributesPacket packet = new UpdateAttributesPacket();
        packet.setRuntimeEntityId(entityId);
        packet.setTick(instance != null ? instance.getWorldAge() : 0L);
        packet.setAttributes(List.of(
                new AttributeData("minecraft:movement", 0f, Float.MAX_VALUE, 0.1f, 0.1f),
                new AttributeData("minecraft:absorption", 0f, 16f, 0f, 0f),
                new AttributeData("minecraft:health", 0f, maxHealth, health, maxHealth),
                new AttributeData("minecraft:player.hunger", 0f, 20f, (float) food, 20f),
                new AttributeData("minecraft:player.saturation", 0f, 20f, foodSaturation, 5f),
                new AttributeData("minecraft:player.exhaustion", 0f, 5f, Math.min(5f, foodExhaustion), 0f),
                new AttributeData("minecraft:player.experience", 0f, 1f, exp, 0f),
                new AttributeData("minecraft:player.level", 0f, 24791f, (float) level, 0f)
        ));
        sendPacket(packet);
    }

    public void applyMovementPhysics(@NotNull Pos previous, @NotNull Pos next, boolean ground) {
        this.onGround = ground;
        if (gameMode == GameMode.CREATIVE || gameMode == GameMode.SPECTATOR || flying) {
            this.fallDistance = 0.0;
            return;
        }
        double dy = next.y() - previous.y();
        if (dy < 0.0 && !ground) {
            this.fallDistance += -dy;
        } else if (ground) {
            if (this.fallDistance > 3.0) {
                float dmg = (float) (this.fallDistance - 3.0);
                if (dmg >= 1.0f) {
                    damage(DamageType.FALL, dmg);
                    sendAttributes();
                }
            }
            this.fallDistance = 0.0;
        }
        double horiz = Math.hypot(next.x() - previous.x(), next.z() - previous.z());
        if (horiz > 0.0 && sprinting) {
            exhaust((float) (0.1 * horiz));
        }
    }

    @Override
    public void tick(long time) {
        super.tick(time);
        Instance inst = this.instance;
        if (inst == null || dead) return;

        // Void damage
        if (position.y() < inst.getDimensionType().minY() - 64) {
            damage(DamageType.VOID, 4.0f);
            sendAttributes();
        }

        // Lava / Fire contact
        Block feetBlock = inst.getBlock(position.blockX(), position.blockY(), position.blockZ());
        if ("minecraft:lava".equals(feetBlock.name()) || "minecraft:flowing_lava".equals(feetBlock.name())) {
            setFireTicks(Math.max(fireTicks, 300));
            if (!hasEffect(EffectType.FIRE_RESISTANCE) && gameMode != GameMode.CREATIVE && gameMode != GameMode.SPECTATOR) {
                damage(DamageType.LAVA, 4.0f);
                sendAttributes();
            }
        } else if ("minecraft:fire".equals(feetBlock.name()) || "minecraft:soul_fire".equals(feetBlock.name())) {
            setFireTicks(Math.max(fireTicks, 160));
        }

        // Drowning / Air supply
        Block headBlock = inst.getBlock(position.blockX(), (int) Math.floor(position.y() + 1.62), position.blockZ());
        boolean inWater = "minecraft:water".equals(headBlock.name()) || "minecraft:flowing_water".equals(headBlock.name());
        if (inWater && !hasEffect(EffectType.WATER_BREATHING)
                && gameMode != GameMode.CREATIVE && gameMode != GameMode.SPECTATOR) {
            if (airSupply > 0) {
                airSupply--;
            } else if (aliveTicks % 20 == 0) {
                damage(DamageType.DROWNING, 2.0f);
                sendAttributes();
            }
        } else if (airSupply < maxAirSupply) {
            airSupply = Math.min(maxAirSupply, airSupply + 4);
        }

        // Hunger & natural regeneration
        if (gameMode == GameMode.SURVIVAL || gameMode == GameMode.ADVENTURE) {
            Difficulty diff = inst.getDifficulty();
            if (food == 20 && foodSaturation > 0f && health < maxHealth) {
                foodTick++;
                if (foodTick >= 10) {
                    foodTick = 0;
                    setHealth(health + 1.0f);
                    exhaust(6.0f);
                    sendAttributes();
                }
            } else if (food >= 18 && health < maxHealth) {
                foodTick++;
                if (foodTick >= 80) {
                    foodTick = 0;
                    setHealth(health + 1.0f);
                    exhaust(6.0f);
                    sendAttributes();
                }
            } else if (food == 0) {
                foodTick++;
                if (foodTick >= 80) {
                    foodTick = 0;
                    boolean canStarve = switch (diff) {
                        case PEACEFUL -> false;
                        case EASY -> health > 10.0f;
                        case NORMAL -> health > 1.0f;
                        case HARD -> true;
                    };
                    if (canStarve) {
                        damage(DamageType.STARVATION, 1.0f);
                        sendAttributes();
                    }
                }
            } else {
                foodTick = 0;
            }
        }
    }

    @Override
    protected void updateNewViewer(@NotNull Player viewer) {
        AddPlayerPacket packet = new AddPlayerPacket();
        packet.setUuid(uuid);
        packet.setUsername(username);
        packet.setUniqueEntityId(entityId);
        packet.setRuntimeEntityId(entityId);
        packet.setPlatformChatId("");
        packet.setDeviceId("");
        packet.setPosition(Vector3f.from((float) position.x(), (float) position.y(), (float) position.z()));
        packet.setMotion(Vector3f.from((float) velocity.x(), (float) velocity.y(), (float) velocity.z()));
        packet.setRotation(Vector3f.from(position.pitch(), position.yaw(), position.yaw()));
        packet.setHand(ItemData.AIR);
        packet.setGameType(gameMode.bedrockGameType());
        packet.setPlayerPermission(PlayerPermission.MEMBER);
        packet.setCommandPermission(CommandPermission.ANY);
        viewer.sendPacket(packet);
    }
}
