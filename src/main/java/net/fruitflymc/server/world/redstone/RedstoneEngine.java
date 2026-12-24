package net.fruitflymc.server.world.redstone;

import net.fruitflymc.server.coordinate.Pos;
import net.fruitflymc.server.coordinate.Vec;
import net.fruitflymc.server.entity.PrimedTnt;
import net.fruitflymc.server.instance.Instance;
import net.fruitflymc.server.instance.block.Block;
import net.fruitflymc.server.instance.block.BlockFace;
import net.fruitflymc.server.instance.block.Blocks;
import org.jetbrains.annotations.NotNull;

import java.util.*;

/**
 * Redstone circuit evaluation engine supporting strong/weak power conduction,
 * redstone wire attenuation (15..0) with vertical step-up/down, redstone torch inversion
 * and 8-off burnout/recovery, redstone lamps, and TNT priming.
 * <p>
 *.
 */
public final class RedstoneEngine {

    private record PosKey(int x, int y, int z) {
        PosKey offset(BlockFace face) {
            return new PosKey(x + face.modX(), y + face.modY(), z + face.modZ());
        }

        PosKey offset(int dx, int dy, int dz) {
            return new PosKey(x + dx, y + dy, z + dz);
        }
    }

    private static final class TorchBurnout {
        final ArrayDeque<Long> offTicks = new ArrayDeque<>();
        boolean burnedOut = false;
        long burnoutUntilTick = 0;
    }

    private record ScheduledPulse(PosKey pos, long triggerTick, boolean targetLit) {
    }

    private final Instance instance;
    private final Set<PosKey> dirty = new LinkedHashSet<>();
    private final Map<PosKey, Integer> cachedPower = new HashMap<>();
    private final Map<PosKey, TorchBurnout> torchBurnout = new HashMap<>();
    private final Map<PosKey, Long> scheduledReeval = new HashMap<>();
    private final List<ScheduledPulse> scheduledPulses = new ArrayList<>();
    private boolean updating = false;

    public RedstoneEngine(@NotNull Instance instance) {
        this.instance = Objects.requireNonNull(instance, "instance");
    }

    public void onBlockChanged(int x, int y, int z, @NotNull Block before, @NotNull Block after) {
        if (updating) return;
        PosKey origin = new PosKey(x, y, z);
        for (BlockFace face : BlockFace.values()) {
            PosKey nb = origin.offset(face);
            Block adj = getBlock(nb);
            if ("minecraft:observer".equals(adj.name()) && facingDirectionFace(adj) == face) {
                if (!"true".equals(adj.getProperty("powered_bit"))) {
                    setBlockRaw(nb, adj.withProperty("powered_bit", "true"));
                    markDirtyArea(nb);
                }
            }
        }
        if (!isRedstoneRelevant(before) && !isRedstoneRelevant(after)
                && before.isSolid() == after.isSolid()) {
            return;
        }
        markDirtyArea(origin);
    }

    public void notifyNeighborChange(int x, int y, int z) {
        markDirtyArea(new PosKey(x, y, z));
    }

    public int getPower(int x, int y, int z) {
        return computeInputPower(new PosKey(x, y, z));
    }

    public boolean isBurnedOut(int x, int y, int z) {
        TorchBurnout tb = torchBurnout.get(new PosKey(x, y, z));
        return tb != null && tb.burnedOut;
    }

    public void tick(long currentTick) {
        // Recover burned-out torches whose cooldown expired
        Iterator<Map.Entry<PosKey, Long>> schedIt = scheduledReeval.entrySet().iterator();
        while (schedIt.hasNext()) {
            Map.Entry<PosKey, Long> entry = schedIt.next();
            if (currentTick >= entry.getValue()) {
                PosKey p = entry.getKey();
                schedIt.remove();
                TorchBurnout tb = torchBurnout.get(p);
                if (tb != null) {
                    tb.burnedOut = false;
                    tb.offTicks.clear();
                }
                dirty.add(p);
            }
        }

        // Process scheduled repeater/observer pulses
        if (!scheduledPulses.isEmpty()) {
            Iterator<ScheduledPulse> pulseIt = scheduledPulses.iterator();
            while (pulseIt.hasNext()) {
                ScheduledPulse pulse = pulseIt.next();
                if (currentTick >= pulse.triggerTick()) {
                    pulseIt.remove();
                    applyScheduledPulse(pulse.pos(), pulse.targetLit());
                }
            }
        }

        if (dirty.isEmpty()) return;

        updating = true;
        try {
            int maxPasses = 32;
            for (int pass = 0; pass < maxPasses && !dirty.isEmpty(); pass++) {
                List<PosKey> batch = new ArrayList<>(dirty);
                dirty.clear();

                // Update wire signals via BFS relaxation
                relaxRedstoneWires(batch);

                // Update consumers / actions / torches
                for (PosKey p : batch) {
                    evaluateNonWire(p, currentTick);
                }
            }
        } finally {
            updating = false;
        }
    }

    private void markDirtyArea(PosKey center) {
        dirty.add(center);
        for (int dx = -2; dx <= 2; dx++) {
            for (int dy = -2; dy <= 2; dy++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if (Math.abs(dx) + Math.abs(dy) + Math.abs(dz) <= 2) {
                        dirty.add(center.offset(dx, dy, dz));
                    }
                }
            }
        }
    }

    private void relaxRedstoneWires(List<PosKey> seed) {
        Set<PosKey> wires = new LinkedHashSet<>();
        for (PosKey p : seed) {
            if (isWire(getBlock(p))) {
                wires.add(p);
            }
        }
        if (wires.isEmpty()) return;

        // Expand connected wire component
        ArrayDeque<PosKey> q = new ArrayDeque<>(wires);
        while (!q.isEmpty() && wires.size() < 2048) {
            PosKey cur = q.poll();
            for (PosKey nb : getWireNeighbours(cur)) {
                if (isWire(getBlock(nb)) && wires.add(nb)) {
                    q.add(nb);
                }
            }
        }

        // Compute direct (non-wire) input power for each wire in component
        Map<PosKey, Integer> wirePower = new HashMap<>(wires.size() * 2);
        PriorityQueue<PosKey> pq = new PriorityQueue<>((a, b) -> Integer.compare(
                wirePower.getOrDefault(b, 0),
                wirePower.getOrDefault(a, 0)
        ));

        for (PosKey w : wires) {
            int direct = computeDirectInputForWire(w);
            wirePower.put(w, direct);
            if (direct > 0) {
                pq.add(w);
            }
        }

        while (!pq.isEmpty()) {
            PosKey cur = pq.poll();
            int curP = wirePower.getOrDefault(cur, 0);
            if (curP <= 1) continue;
            int propagated = curP - 1;
            for (PosKey nb : getWireNeighbours(cur)) {
                if (wires.contains(nb) && propagated > wirePower.getOrDefault(nb, 0)) {
                    wirePower.put(nb, propagated);
                    pq.add(nb);
                }
            }
        }

        for (PosKey w : wires) {
            Block b = getBlock(w);
            int nextSig = wirePower.getOrDefault(w, 0);
            int curSig = parseWirePower(b);
            if (nextSig != curSig) {
                setBlockRaw(w, Blocks.redstoneWire(nextSig));
                cachedPower.put(w, nextSig);
                markDirtyNeighborsForConsumer(w);
            }
        }
    }

    private void evaluateNonWire(PosKey p, long currentTick) {
        Block b = getBlock(p);
        String n = b.name();
        if (isWire(b)) return;

        int newPower = computeInputPower(p);
        int oldPower = cachedPower.getOrDefault(p, 0);
        cachedPower.put(p, newPower);

        if ("minecraft:redstone_torch".equals(n) || "minecraft:unlit_redstone_torch".equals(n)) {
            BlockFace facing = torchAttachedBlockDirection(b);
            PosKey supportPos = p.offset(facing);
            int supportPower = computeInputPower(supportPos);
            boolean shouldBeLit = supportPower == 0;

            TorchBurnout tb = torchBurnout.computeIfAbsent(p, k -> new TorchBurnout());
            if (tb.burnedOut && currentTick < tb.burnoutUntilTick) {
                shouldBeLit = false;
            } else if (tb.burnedOut) {
                tb.burnedOut = false;
                tb.offTicks.clear();
            }

            boolean currentlyLit = "minecraft:redstone_torch".equals(n);
            if (currentlyLit != shouldBeLit) {
                if (!shouldBeLit) {
                    tb.offTicks.addLast(currentTick);
                    while (!tb.offTicks.isEmpty() && currentTick - tb.offTicks.peekFirst() > 60) {
                        tb.offTicks.removeFirst();
                    }
                    if (tb.offTicks.size() >= 8) {
                        tb.burnedOut = true;
                        tb.burnoutUntilTick = currentTick + 60;
                        scheduledReeval.put(p, tb.burnoutUntilTick);
                    }
                }
                Block replacement = (shouldBeLit ? Block.REDSTONE_TORCH : Block.UNLIT_REDSTONE_TORCH);
                String dirProp = b.getProperty("torch_facing_direction");
                if (dirProp != null) {
                    replacement = replacement.withProperty("torch_facing_direction", dirProp);
                }
                setBlockRaw(p, replacement);
                markDirtyArea(p);
            }
        } else if ("minecraft:redstone_lamp".equals(n) || "minecraft:lit_redstone_lamp".equals(n)) {
            boolean currentlyLit = "minecraft:lit_redstone_lamp".equals(n);
            boolean shouldBeLit = newPower > 0;
            if (currentlyLit != shouldBeLit) {
                setBlockRaw(p, Blocks.redstoneLamp(shouldBeLit));
            }
        } else if ("minecraft:tnt".equals(n) && newPower > 0 && oldPower == 0) {
            setBlockRaw(p, Block.AIR);
            PrimedTnt tnt = new PrimedTnt();
            tnt.setInstance(instance, new Pos(p.x() + 0.5, p.y(), p.z() + 0.5));
            markDirtyArea(p);
        } else if ("minecraft:unpowered_repeater".equals(n) || "minecraft:powered_repeater".equals(n)) {
            BlockFace outFace = cardinalDirectionFace(b);
            BlockFace inFace = outFace.getOppositeFace();
            if (!isRepeaterLocked(p, outFace)) {
                int inPower = directEmittedPower(p.offset(inFace), getBlock(p.offset(inFace)), outFace);
                if (inPower == 0 && isConductive(getBlock(p.offset(inFace)))) {
                    inPower = computeStrongPowerInto(p.offset(inFace));
                }
                boolean shouldPower = inPower > 0;
                boolean currentlyPowered = "minecraft:powered_repeater".equals(n);
                if (shouldPower != currentlyPowered) {
                    int delay = Math.max(1, parseIntProp(b, "repeater_delay", 0) + 1) * 2;
                    scheduledPulses.add(new ScheduledPulse(p, currentTick + delay, shouldPower));
                }
            }
        } else if ("minecraft:unpowered_comparator".equals(n) || "minecraft:powered_comparator".equals(n)) {
            BlockFace outFace = cardinalDirectionFace(b);
            BlockFace inFace = outFace.getOppositeFace();
            int backPower = directEmittedPower(p.offset(inFace), getBlock(p.offset(inFace)), outFace);
            if (backPower == 0 && isConductive(getBlock(p.offset(inFace)))) {
                backPower = computeStrongPowerInto(p.offset(inFace));
            }
            int sideMax = Math.max(
                    sideInputPower(p, rotateLeft(outFace)),
                    sideInputPower(p, rotateRight(outFace))
            );
            boolean subtract = "true".equals(b.getProperty("output_subtract_bit"));
            int outPower = subtract ? Math.max(0, backPower - sideMax) : (backPower >= sideMax ? backPower : 0);
            boolean shouldPower = outPower > 0;
            boolean currentlyPowered = "minecraft:powered_comparator".equals(n);
            if (shouldPower != currentlyPowered) {
                Block next = Block.fromNamespaceIdOrRegister(
                        shouldPower ? "minecraft:powered_comparator" : "minecraft:unpowered_comparator"
                ).withProperties(b.properties()).withProperty("output_lit_bit", shouldPower ? "true" : "false");
                setBlockRaw(p, next);
                cachedPower.put(p, outPower);
                markDirtyArea(p);
            } else {
                cachedPower.put(p, outPower);
            }
        } else if ("minecraft:observer".equals(n)) {
            if ("true".equals(b.getProperty("powered_bit"))) {
                // Pulse ends after 2 ticks
                scheduledPulses.add(new ScheduledPulse(p, currentTick + 2, false));
            }
        } else if (isOpenableByRedstone(n)) {
            boolean shouldOpen = newPower > 0;
            boolean isOpen = "true".equals(b.getProperty("open_bit"));
            if (shouldOpen != isOpen) {
                setBlockRaw(p, b.withProperty("open_bit", shouldOpen ? "true" : "false"));
            }
        } else if (("minecraft:piston".equals(n) || "minecraft:sticky_piston".equals(n)) && newPower > 0 && oldPower == 0) {
            tryExtendPiston(p, b);
        }
    }

    private void applyScheduledPulse(PosKey p, boolean targetLit) {
        updating = true;
        try {
            Block b = getBlock(p);
            String n = b.name();
            if ("minecraft:unpowered_repeater".equals(n) || "minecraft:powered_repeater".equals(n)) {
                Block next = Block.fromNamespaceIdOrRegister(
                        targetLit ? "minecraft:powered_repeater" : "minecraft:unpowered_repeater"
                ).withProperties(b.properties());
                setBlockRaw(p, next);
                markDirtyArea(p);
            } else if ("minecraft:observer".equals(n)) {
                setBlockRaw(p, b.withProperty("powered_bit", targetLit ? "true" : "false"));
                markDirtyArea(p);
            }
        } finally {
            updating = false;
        }
    }

    private void tryExtendPiston(PosKey p, Block piston) {
        BlockFace pushDir = facingDirectionFace(piston);
        List<PosKey> toPush = new ArrayList<>(12);
        PosKey cursor = p.offset(pushDir);
        while (toPush.size() <= 12) {
            Block target = getBlock(cursor);
            if (target.isAir()) {
                for (int i = toPush.size() - 1; i >= 0; i--) {
                    PosKey from = toPush.get(i);
                    PosKey to = from.offset(pushDir);
                    setBlockRaw(to, getBlock(from));
                    setBlockRaw(from, Block.AIR);
                    markDirtyArea(to);
                }
                return;
            }
            if ("minecraft:bedrock".equals(target.name()) || "minecraft:obsidian".equals(target.name())
                    || "minecraft:barrier".equals(target.name()) || toPush.size() == 12) {
                return;
            }
            toPush.add(cursor);
            cursor = cursor.offset(pushDir);
        }
    }

    private void markDirtyNeighborsForConsumer(PosKey p) {
        for (BlockFace f : BlockFace.values()) {
            dirty.add(p.offset(f));
        }
    }

    private int computeInputPower(PosKey p) {
        int max = 0;
        for (BlockFace f : BlockFace.values()) {
            PosKey nb = p.offset(f);
            Block src = getBlock(nb);
            int emitted = directEmittedPower(nb, src, f.getOppositeFace());
            max = Math.max(max, emitted);
            if (isConductive(src)) {
                max = Math.max(max, computeStrongPowerInto(nb));
            }
        }
        return max;
    }

    private int computeDirectInputForWire(PosKey w) {
        int max = 0;
        for (BlockFace f : BlockFace.values()) {
            PosKey nb = w.offset(f);
            Block src = getBlock(nb);
            if (!isWire(src)) {
                max = Math.max(max, directEmittedPower(nb, src, f.getOppositeFace()));
                if (isConductive(src)) {
                    max = Math.max(max, computeStrongPowerInto(nb));
                }
            }
        }
        return max;
    }

    private int computeStrongPowerInto(PosKey blockPos) {
        int max = 0;
        for (BlockFace f : BlockFace.values()) {
            PosKey nb = blockPos.offset(f);
            Block src = getBlock(nb);
            max = Math.max(max, strongEmittedPower(nb, src, f.getOppositeFace()));
        }
        return max;
    }

    private int directEmittedPower(PosKey srcPos, Block src, BlockFace towardConsumer) {
        String n = src.name();
        if ("minecraft:redstone_block".equals(n)) return 15;
        if ("minecraft:redstone_torch".equals(n)) {
            BlockFace attachedTo = torchAttachedBlockDirection(src);
            return towardConsumer == attachedTo ? 0 : 15;
        }
        if ("minecraft:lever".equals(n) && "true".equals(src.getProperty("open_bit"))) return 15;
        if (n.endsWith("_button") && "true".equals(src.getProperty("button_pressed_bit"))) return 15;
        if (n.endsWith("_pressure_plate")) {
            try {
                return Integer.parseInt(src.getProperty("redstone_signal"));
            } catch (Exception ignored) {
            }
        }
        if (isWire(src)) {
            return parseWirePower(src);
        }
        if ("minecraft:powered_repeater".equals(n) && towardConsumer == cardinalDirectionFace(src).getOppositeFace()) {
            return 15;
        }
        if ("minecraft:powered_comparator".equals(n) && towardConsumer == cardinalDirectionFace(src).getOppositeFace()) {
            return cachedPower.getOrDefault(srcPos, 15);
        }
        if ("minecraft:observer".equals(n) && "true".equals(src.getProperty("powered_bit"))
                && towardConsumer == facingDirectionFace(src)) {
            return 15;
        }
        return 0;
    }

    private int strongEmittedPower(PosKey srcPos, Block src, BlockFace towardConsumer) {
        String n = src.name();
        if ("minecraft:redstone_torch".equals(n)) {
            return towardConsumer == BlockFace.TOP ? 15 : 0;
        }
        if ("minecraft:lever".equals(n) && "true".equals(src.getProperty("open_bit"))) return 15;
        if (n.endsWith("_button") && "true".equals(src.getProperty("button_pressed_bit"))) return 15;
        if ("minecraft:powered_repeater".equals(n) && towardConsumer == cardinalDirectionFace(src).getOppositeFace()) {
            return 15;
        }
        if ("minecraft:powered_comparator".equals(n) && towardConsumer == cardinalDirectionFace(src).getOppositeFace()) {
            return cachedPower.getOrDefault(srcPos, 15);
        }
        if ("minecraft:observer".equals(n) && "true".equals(src.getProperty("powered_bit"))
                && towardConsumer == facingDirectionFace(src)) {
            return 15;
        }
        return 0;
    }

    private List<PosKey> getWireNeighbours(PosKey w) {
        List<PosKey> out = new ArrayList<>(12);
        boolean solidAbove = getBlock(w.offset(BlockFace.TOP)).isSolid();
        for (BlockFace f : List.of(BlockFace.NORTH, BlockFace.SOUTH, BlockFace.WEST, BlockFace.EAST)) {
            PosKey side = w.offset(f);
            out.add(side);
            if (!solidAbove && getBlock(side).isSolid()) {
                out.add(side.offset(BlockFace.TOP));
            }
            if (!getBlock(side).isSolid()) {
                out.add(side.offset(BlockFace.BOTTOM));
            }
        }
        return out;
    }

    private Block getBlock(PosKey p) {
        return instance.getBlock(p.x(), p.y(), p.z());
    }

    private void setBlockRaw(PosKey p, Block block) {
        instance.setBlock(p.x(), p.y(), p.z(), block);
    }

    private static boolean isWire(Block b) {
        return "minecraft:redstone_wire".equals(b.name());
    }

    private static int parseWirePower(Block b) {
        String s = b.getProperty("redstone_signal");
        if (s == null) return 0;
        try {
            return Math.max(0, Math.min(15, Integer.parseInt(s)));
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    private static boolean isConductive(Block b) {
        return b.isSolid() && !"minecraft:redstone_block".equals(b.name()) && !"minecraft:glass".equals(b.name());
    }

    private static boolean isRedstoneRelevant(Block b) {
        String n = b.name();
        return n.contains("redstone") || "minecraft:lever".equals(n) || "minecraft:tnt".equals(n)
                || n.endsWith("_button") || n.endsWith("_pressure_plate") || "minecraft:observer".equals(n)
                || n.endsWith("_repeater") || n.endsWith("_comparator")
                || isOpenableByRedstone(n) || "minecraft:piston".equals(n) || "minecraft:sticky_piston".equals(n);
    }

    private static boolean isOpenableByRedstone(String name) {
        return name.endsWith("_door") || name.endsWith("_trapdoor") || name.endsWith("_fence_gate");
    }

    private boolean isRepeaterLocked(PosKey p, BlockFace outFace) {
        return isPoweredDiodeSide(p, rotateLeft(outFace)) || isPoweredDiodeSide(p, rotateRight(outFace));
    }

    private boolean isPoweredDiodeSide(PosKey p, BlockFace sideFace) {
        Block side = getBlock(p.offset(sideFace));
        String n = side.name();
        return ("minecraft:powered_repeater".equals(n) || "minecraft:powered_comparator".equals(n))
                && cardinalDirectionFace(side) == sideFace.getOppositeFace();
    }

    private int sideInputPower(PosKey p, BlockFace sideFace) {
        PosKey sidePos = p.offset(sideFace);
        Block side = getBlock(sidePos);
        String n = side.name();
        if (isWire(side)) return parseWirePower(side);
        if ("minecraft:redstone_block".equals(n)) return 15;
        if (("minecraft:powered_repeater".equals(n) || "minecraft:powered_comparator".equals(n))
                && cardinalDirectionFace(side) == sideFace.getOppositeFace()) {
            return cachedPower.getOrDefault(sidePos, 15);
        }
        return 0;
    }

    private static int parseIntProp(Block b, String key, int fallback) {
        String v = b.getProperty(key);
        if (v == null) return fallback;
        try {
            return Integer.parseInt(v);
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static BlockFace cardinalDirectionFace(Block b) {
        String dir = b.getProperty("minecraft:cardinal_direction");
        if (dir == null) {
            return switch (parseIntProp(b, "direction", 0)) {
                case 0 -> BlockFace.SOUTH;
                case 1 -> BlockFace.WEST;
                case 2 -> BlockFace.NORTH;
                default -> BlockFace.EAST;
            };
        }
        return switch (dir) {
            case "north" -> BlockFace.NORTH;
            case "south" -> BlockFace.SOUTH;
            case "west" -> BlockFace.WEST;
            default -> BlockFace.EAST;
        };
    }

    private static BlockFace facingDirectionFace(Block b) {
        return switch (parseIntProp(b, "facing_direction", 0)) {
            case 0 -> BlockFace.BOTTOM;
            case 1 -> BlockFace.TOP;
            case 2 -> BlockFace.NORTH;
            case 3 -> BlockFace.SOUTH;
            case 4 -> BlockFace.WEST;
            default -> BlockFace.EAST;
        };
    }

    private static BlockFace rotateLeft(BlockFace face) {
        return switch (face) {
            case NORTH -> BlockFace.WEST;
            case WEST -> BlockFace.SOUTH;
            case SOUTH -> BlockFace.EAST;
            default -> BlockFace.NORTH;
        };
    }

    private static BlockFace rotateRight(BlockFace face) {
        return switch (face) {
            case NORTH -> BlockFace.EAST;
            case EAST -> BlockFace.SOUTH;
            case SOUTH -> BlockFace.WEST;
            default -> BlockFace.NORTH;
        };
    }

    private static BlockFace torchAttachedBlockDirection(Block torch) {
        String d = torch.getProperty("torch_facing_direction");
        if (d == null) return BlockFace.BOTTOM;
        return switch (d) {
            case "north" -> BlockFace.SOUTH;
            case "south" -> BlockFace.NORTH;
            case "west" -> BlockFace.EAST;
            case "east" -> BlockFace.WEST;
            default -> BlockFace.BOTTOM;
        };
    }
}
