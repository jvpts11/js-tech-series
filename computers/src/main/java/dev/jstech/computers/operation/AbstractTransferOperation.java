/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation;

import dev.jstech.computers.block.part.ExternalStorageBusPart;
import dev.jstech.computers.blockentity.IServerHost;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.datacenter.RackTraffic;
import dev.jstech.computers.engine.INetworkEngine;
import dev.jstech.computers.engine.NetworkEngines;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.operation.payload.network.NetworkLookup;
import dev.jstech.computers.os.defrag.DefragRunner;
import dev.jstech.computers.storage.DataCompression;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.jstechseries.operation.ILatencyScheduler;
import dev.jstech.core.jstechseries.operation.OperationFailure;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.jstechseries.operation.exec.EqualShare;
import dev.jstech.core.jstechseries.operation.exec.OperationProgress;
import dev.jstech.core.jstechseries.operation.exec.TransferState;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Shared engine for the timed transfer Operations (SELECT and INSERT). Both split a demand into one SubOperation per server, model each disk's read/write latency as a virtual thread that flips the SubOperation ready, then stream the item over time within the Mainframe's orchestration budget and each server's hardware cap.
 *
 * <p>Subclasses supply only how a single server is moved ({@link #moveFromSource}) and how the provenance record reads ({@link #toRecord()}/{@link #liveRecord()}); the latency build, the per-tick share-and-stall loop, the SubOperation rows and the settle bookkeeping live here so the two operations cannot drift apart.
 */
public abstract class AbstractTransferOperation implements INetworkOperation {

    protected static final int STALL_LIMIT = 40;
    /* How often the count of what runs on each server forgets the servers gone quiet, in ticks. */
    private static final long FORGET_LANES_EVERY = 200L;

    protected final ServerLevel level;
    protected final NetworkUuid network;
    protected final StorageKey key;
    protected final long demand;

    protected final List<Source> sources = new ArrayList<>();
    protected final Map<NodeUuid, Long> movedPerServer = new HashMap<>();
    private OperationProgress progress;

    protected long movedTotal;
    private int stalledTicks;
    private boolean done;
    private byte status = OperationRecord.STATUS_PARTIAL;
    private OperationPriority priority = OperationPriority.DEFAULT;
    private boolean cancelled;
    /*
     * Paused by a player: it moves nothing, keeping what it holds, until resumed (computers/docs/design/operations.md).
     */
    private boolean paused;
    private OperationFailure cause = OperationFailure.NONE;
    @Nullable
    private Runnable onSettle;
    /* Whether the network's engine holds the kind moved in memory, asked once for the whole Operation. */
    @Nullable
    private Boolean inMemory;
    /* What its network counts its traffic in, asked of the Mainframe as the first items move. */
    @Nullable
    private NetworkPulse pulse;

    /**
     * One SubOperation: a server's timed transfer. Two virtual-thread gates guard the start of
     * the stream: {@code diskReady} flips when the disk seek latency elapses, and {@code ramReady}
     * flips when the RAM staging latency elapses. Both must be true before any data moves,
     * mirroring real hardware where a seek completes and then data is buffered through RAM.
     * The two VTs run in parallel, so each latency is paid concurrently.
     */
    protected static final class Source {
        final NodeUuid server;
        final TransferState state;
        final long hardwareCap;
        volatile boolean diskReady;
        volatile boolean ramReady;
        /* The tally of the block the server stands in, which its section's diagnostics read; null for no server. */
        @Nullable
        final RackTraffic traffic;
        /* When the server was asked, and whether it has answered yet: the wait its section's latency counts. */
        final long askedAt;
        boolean answered;
        /* The server's short id, by which the network's pulse counts what goes through it; worked out as it moves. */
        @Nullable
        String pulseId;
        /* How many SubOperations the server runs at once at its full pace, a SPARC T more and each slower. */
        ServerLanes lanes = ServerLanes.WHOLE;

        Source(final NodeUuid server, final TransferState state, final long hardwareCap,
               final boolean diskReady, final boolean ramReady, @Nullable final RackTraffic traffic,
               final long askedAt) {
            this.server = server;
            this.state = state;
            this.hardwareCap = hardwareCap;
            this.diskReady = diskReady;
            this.ramReady = ramReady;
            this.traffic = traffic;
            this.askedAt = askedAt;
        }

        /* The server's cap this tick: its hardware's, at the pace its lanes give with what else runs on it. */
        long capNow(final long tick) {
            if (hardwareCap == Long.MAX_VALUE) {
                return hardwareCap;
            }
            return Math.max(1L, (long) (hardwareCap * lanes.paceOf(ServerLanes.runningBefore(server, tick))));
        }
    }

    protected AbstractTransferOperation(final ServerLevel level, final NetworkUuid network,
                                        final StorageKey key, final long demand) {
        this.level = level;
        this.network = network;
        this.key = key;
        this.demand = demand;
    }

    /**
     * Adds one SubOperation for a server. With a scheduler, each latency (disk seek and RAM
     * staging) parks its own virtual thread that flips the corresponding gate once it elapses;
     * both gates must open before data moves, and the two VTs run concurrently so neither adds
     * to the other's wall-clock cost. Without a scheduler both latencies are counted on the main
     * thread through {@link TransferState} (the directly-driven fallback path used in tests).
     */
    protected final void addSource(final NodeUuid server, final long quantity, final StorageTier tier,
                                   final int ramLatencyTicks,
                                   @Nullable final ILatencyScheduler scheduler) {
        /*
         * A disk the Defrag is going over answers twice as slowly while it does (computers/docs/design/storage.md), and
         * a bay whose server compresses what it keeps waits for the unpacking on every read.
         */
        final int diskLatency = heldInMemory() ? 0
                : tier.latencyTicks() * DefragRunner.waitFactor(server, level.getGameTime())
                + DataCompression.readWait(level, server);
        /*
         * A server's share moves no faster than its own hardware, nor than the slowest cable between it and the
         * Mainframe, which is worked out from the network as it stands when the Operation starts.
         */
        final long cap = Math.min(NetworkIndex.serverThroughputCap(level, server),
                NetworkIndex.serverLinkCap(level, network, server));
        final RackTraffic traffic = NetworkSystem.get(level).locationOf(server)
                .map(at -> Loaded.blockEntity(level, BlockPos.of(at.rackPos())) instanceof IServerHost host
                        ? host.traffic() : null)
                .orElse(null);
        final long now = level.getGameTime();
        final Source source;
        if (scheduler != null) {
            source = new Source(server, new TransferState(quantity, 0), cap, false, ramLatencyTicks <= 0, traffic,
                    now);
            scheduler.afterTicks(diskLatency, () -> source.diskReady = true);
            if (ramLatencyTicks > 0) {
                scheduler.afterTicks(ramLatencyTicks, () -> source.ramReady = true);
            }
        } else {
            // No VT scheduler: absorb the disk latency through TransferState; RAM gate opens immediately.
            source = new Source(server, new TransferState(quantity, diskLatency), cap, true, true, traffic, now);
        }
        source.lanes = NetworkIndex.serverLanes(level, server);
        sources.add(source);
    }

    /** Builds the progress aggregate over the SubOperations; call once after the sources are added. */
    protected final void buildProgress() {
        this.progress = new OperationProgress(sources.stream().map(s -> s.state).toList());
    }

    protected final boolean sourcesEmpty() {
        return sources.isEmpty();
    }

    protected final boolean settled() {
        return done;
    }

    /**
     * Advances every ready SubOperation by its equal share of the budget, capped by the server's hardware, then settles when the transfer completes or stalls with nothing left to wait for. Subclasses move a single server through {@link #moveFromSource}.
     */
    protected final void runTransferTick(final long throughputBudget) {
        if (paused) {
            return; // a paused transfer moves nothing and keeps what it holds; nor does it count as stalled
        }
        onTickStart();
        final long[] shares = EqualShare.split(throughputBudget, sources.size());
        boolean movedAny = false;
        boolean waitingOnLatency = false;
        final long tick = level.getGameTime();
        if (tick % FORGET_LANES_EVERY == 0L) {
            ServerLanes.forgetIdle(tick);
        }

        for (int i = 0; i < sources.size(); i++) {
            final Source source = sources.get(i);
            if (!source.diskReady || !source.ramReady) {
                waitingOnLatency = true; // waiting for disk seek or RAM staging, parked on VTs
                continue;
            }
            // Every SubOperation on a server counts towards its lanes, which the next tick's pace reads.
            ServerLanes.count(source.server, tick);
            final boolean wasWaiting = source.state.waitingOnLatency();
            final long planned = source.state.planTick(Math.min(shares[i], source.capNow(tick)));
            if (wasWaiting && planned == 0L) {
                waitingOnLatency = true; // no progress this tick only because of read/write latency
            }
            if (planned <= 0L) {
                continue;
            }
            final long moved = moveFromSource(source.server, planned);
            source.state.commit(moved);
            if (moved > 0L) {
                movedTotal += moved;
                movedPerServer.merge(source.server, moved, Long::sum);
                movedAny = true;
                counted(source, moved);
            }
        }

        if (progress.isComplete()) {
            finish();
        } else if (!movedAny && !waitingOnLatency && ++stalledTicks >= STALL_LIMIT) {
            finish();
        } else if (movedAny) {
            stalledTicks = 0;
        }
    }

    /** Hook run once at the start of each transfer tick, before the sources are advanced. */
    protected void onTickStart() {
    }

    /*
     * Whether the network's engine holds the kind moved in memory (computers/docs/design/databases.md), so no server's
     * disk is waited for: asked of the engine once, the first time a source is added.
     */
    private boolean heldInMemory() {
        if (inMemory == null) {
            final MainframeBlockEntity mainframe = NetworkLookup.resolveMainframe(level, network);
            final ResourceLocation running = mainframe == null ? null : mainframe.activeEngine();
            final INetworkEngine engine = running == null ? null : NetworkEngines.get(running);
            // Or it was handed its items from a lock that keeps them hot in a machine's memory.
            inMemory = engine != null && engine.heldInMemory(mainframe, key)
                    || mainframe != null && mainframe.networkIndex().handLocks().copies().hotFor(operationId());
        }
        return inMemory;
    }

    /*
     * Counts what a server moved on its host's tally, which its section's diagnostics read: its first items are its
     * answer, as long after it was asked as it took.
     */
    private void counted(final Source source, final long moved) {
        if (pulse == null) {
            final MainframeBlockEntity mainframe = NetworkLookup.resolveMainframe(level, network);
            pulse = mainframe == null ? new NetworkPulse() : mainframe.pulse();
        }
        pulse.passed(NetworkPulse.Flow.ITEMS, moved);
        if (source.pulseId == null) {
            source.pulseId = ShortId.of(source.server.asString());
        }
        pulse.through(source.pulseId, moved);
        if (fillsServers()) {
            pulse.into(source.pulseId, moved);
        }
        if (source.traffic == null) {
            return;
        }
        final long now = level.getGameTime();
        if (!source.answered) {
            source.answered = true;
            source.traffic.answered(now, now - source.askedAt);
        }
        source.traffic.moved(now, moved);
    }

    /** Moves up to {@code planned} of the key through a single server, returning the amount moved. */
    protected abstract long moveFromSource(NodeUuid server, long planned);

    /** Whether what it moves goes into its servers, whose disks write it, or comes out of them, which read it. */
    protected abstract boolean fillsServers();

    /** Settles the Operation; subclasses do their own cleanup, then call {@link #markSettled}. */
    protected abstract void finish();

    @Override
    public void abandon() {
        finish();
    }

    /* A transfer still streaming moves its items through the servers its SubOperations read or write. */
    @Override
    public boolean reaches(final NodeUuid node) {
        if (done) {
            return false;
        }
        for (final Source source : sources) {
            if (source.server.equals(node) && !source.state.isComplete()) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void cancel() {
        cancelled = true;
        finish();
    }

    /**
     * Records the final status, marks the Operation done and runs the settle callback exactly once. A
     * cancelled Operation that did not get all the way settles as DISCARDED whatever it would have reported.
     */
    protected final void markSettled(final byte finalStatus) {
        markSettled(finalStatus, OperationFailure.NONE);
    }

    /**
     * Settles with the reason it did not go as asked, which is what a row shows in place of the bare word.
     *
     * <p>A reason is kept only where it explains something: an Operation that did everything asked of it has
     * nothing to explain, and one stopped by a player is explained by the word discarded on its own.
     */
    protected final void markSettled(final byte finalStatus, final OperationFailure why) {
        if (done) {
            return;
        }
        done = true;
        this.status = cancelled && finalStatus != OperationRecord.STATUS_COMPLETED
                ? OperationRecord.STATUS_DISCARDED : finalStatus;
        this.cause = this.status == OperationRecord.STATUS_COMPLETED
                || this.status == OperationRecord.STATUS_DISCARDED ? OperationFailure.NONE : why;
        if (onSettle != null) {
            onSettle.run();
        }
    }

    /** Why it did not go as asked, or {@link OperationFailure#NONE} where there is nothing to say. */
    public final OperationFailure cause() {
        return cause;
    }

    /** Installs the settle callback, firing it immediately if the Operation has already settled. */
    protected final void setOnSettle(@Nullable final Runnable callback) {
        this.onSettle = callback;
        if (done && callback != null) {
            callback.run();
        }
    }

    @Override
    public boolean pause(final boolean pause) {
        if (done) {
            return false;
        }
        this.paused = pause;
        return true;
    }

    @Override
    public boolean paused() {
        return paused && !done;
    }

    /** {@code live} as a paused transfer shows it: waiting, held as paused; as it is otherwise. */
    protected final OperationRecord pausedAs(final OperationRecord live) {
        return paused() ? live.withStatus(OperationRecord.STATUS_WAITING).withHold(OperationRecord.HOLD_PAUSED) : live;
    }

    @Override
    public boolean isDone() {
        return done;
    }

    /** How much the transfer has moved so far, all of it once it is done. */
    public long moved() {
        return movedTotal;
    }

    /** How much went through each node so far, the node that moved the most first. */
    public final List<Map.Entry<NodeUuid, Long>> perNode() {
        final List<Map.Entry<NodeUuid, Long>> out = new ArrayList<>(Map.copyOf(movedPerServer).entrySet());
        out.sort(Map.Entry.<NodeUuid, Long>comparingByValue().reversed());
        return out;
    }

    @Override
    public OperationPriority priority() {
        return priority;
    }

    @Override
    public void setPriority(final OperationPriority priority) {
        this.priority = Objects.requireNonNull(priority, "priority");
    }

    public byte status() {
        return status;
    }

    public int percent() {
        return progress == null ? 0 : progress.percent();
    }

    /** The SubOperation rows for the live record: one per server, with its read/stream/done state. */
    protected final List<OperationRecord.SubRow> subRows() {
        final List<OperationRecord.SubRow> subs = new ArrayList<>(Math.min(sources.size(),
                OperationRecord.MAX_SUBS));
        for (final Source source : sources) {
            if (subs.size() >= OperationRecord.MAX_SUBS) {
                break;
            }
            final byte state = source.state.isComplete() ? OperationRecord.SubRow.SUB_COMPLETED
                    : (!source.diskReady || !source.ramReady || source.state.waitingOnLatency())
                            ? OperationRecord.SubRow.SUB_READING
                    : OperationRecord.SubRow.SUB_STREAMING;
            subs.add(new OperationRecord.SubRow(nodeLabel(source.server), source.state.total(), source.state.moved(),
                    state));
        }
        return subs;
    }

    protected static String shortId(final String uuid) {
        return ShortId.of(uuid);
    }

    /**
     * How a node a move went through is written on its row: a server by its short id, an External Storage Bus by
     * its name, or its short id when it has none.
     */
    protected final String nodeLabel(final NodeUuid node) {
        final ExternalStorageBusPart external = ExternalStores.find(level, node);
        if (external == null) {
            return "SRV-" + shortId(node.asString());
        }
        return external.name().isEmpty() ? "EXT-" + shortId(node.asString()) : external.name();
    }
}
