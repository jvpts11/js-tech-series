/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.blockentity.IServerHost;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.neural.NeuralFiles;
import dev.jstech.computers.operation.HandLocks;
import dev.jstech.computers.operation.IMachineWork;
import dev.jstech.computers.operation.MemoryCopies;
import dev.jstech.computers.operation.OperationTypeId;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.operation.payload.network.NetworkLookup;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.jstechseries.operation.OperationFailure;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;

/**
 * A LOCK IN MEMORY warming its copy (computers/docs/design/operations.md, "Concurrency"): the items it holds are read
 * from their servers' disks at the disks' speed, the servers side by side, each a SubOperation, into the memory of the
 * machine named, 4 MB an item, as far as that memory has room. The hold is taken already; what warming leaves cold is
 * read from the disks as any other item is. Taken again after a boot, a hold kept in memory warms again.
 */
@TextHolder
public final class LockWarming implements IMachineWork {

    private final UUID operationId = UUID.randomUUID();
    private final MainframeBlockEntity mainframe;
    private final HandLocks.HandLock lock;
    private final Machine machine;
    private final List<Bay> bays;
    private final String by;
    private OperationPriority priority = OperationPriority.DEFAULT;
    /* The items the machine's memory has room for, read as warming begins; -1 before. */
    private long room = -1L;
    private long warm;
    private boolean paused;
    private boolean cancelled;
    private boolean full;
    private boolean done;

    /** What a LOCK IN MEMORY answers as it starts warming. */
    static final TextKey WARMING = TextKey.of("jsc.lock.warming",
            "holding %s of %s, warming a copy in the memory of %s");
    /** A LOCK IN MEMORY ON a machine this network does not have. */
    static final TextKey NO_MACHINE = TextKey.of("jsc.lock.no_machine",
            "this network has no machine called %s to keep the copy in its memory");
    /** What the network's event log says as a Mainframe going dark empties the copies its locks kept in memory. */
    public static final TextKey COPIES_EMPTIED = TextKey.of("jsc.event_log.lock_copies_emptied",
            "the power went: the copies the locks kept in memory are empty, and warm again after the boot");
    private static final TextKey FULL = TextKey.of("jsc.lock.memory_full",
            "the memory of %s filled up: %s of %s are kept warm, the rest is read from the disks");
    private static final int TICKS_PER_SECOND = 20;

    private LockWarming(final MainframeBlockEntity mainframe, final HandLocks.HandLock lock, final Machine machine,
                        final List<Bay> bays, final String by) {
        this.mainframe = mainframe;
        this.lock = lock;
        this.machine = machine;
        this.bays = bays;
        this.by = by;
    }

    /** The machine of this network called {@code name}, or the Mainframe for {@link HandLocks#MAINFRAME}. */
    static Optional<Machine> machine(final MainframeBlockEntity mainframe, final ServerLevel level,
                                     final String name) {
        if (HandLocks.MAINFRAME.equals(name) || name.isBlank()) {
            return Optional.of(new Machine(mainframe, mainframe.nodeUuid(), mainframe.hostname()));
        }
        final NetworkUuid network = mainframe.networkUuid();
        if (network == null) {
            return Optional.empty();
        }
        return NeuralFiles.hostNamed(level, network, name).flatMap(found -> osHostOf(found)
                .map(os -> new Machine(os, found.node(), found.hostname())));
    }

    /**
     * Starts warming the copy of {@code taken}'s hold, kept IN MEMORY, from the servers it holds on.
     *
     * @param by who asked for the LOCK, as the log shows it
     * @return what the LOCK answers
     */
    static ICliComputer.OpResult start(final MainframeBlockEntity mainframe, final HandLocks.Taken taken,
                                       final String by) {
        final HandLocks.HandLock held = taken.lock();
        if (held == null || !(mainframe.getLevel() instanceof ServerLevel level)) {
            return ICliComputer.OpResult.fail(OperationsService.NO_MAINFRAME);
        }
        final Optional<Machine> machine = machine(mainframe, level, held.memoryOn());
        if (machine.isEmpty()) {
            return ICliComputer.OpResult.fail(NO_MACHINE.with(held.memoryOn()));
        }
        warm(mainframe, level, held, taken.perServer(), machine.get(), by);
        return ICliComputer.OpResult.ok(WARMING.with(held.amount(), held.key().displayName().getString(),
                machine.get().name()));
    }

    /** Warms again, after a boot, the copies of every hold kept IN MEMORY on the network of {@code mainframe}. */
    public static void again(final MainframeBlockEntity mainframe) {
        if (!(mainframe.getLevel() instanceof ServerLevel level)) {
            return;
        }
        for (final HandLocks.HandLock held : mainframe.networkIndex().handLocks().all()) {
            if (held.inMemory()) {
                // Nobody asked this time: the machine warms them by itself as it comes up.
                machine(mainframe, level, held.memoryOn()).ifPresent(machine -> warm(mainframe, level, held,
                        mainframe.networkIndex().heldOn(held.id(), held.key()), machine, ""));
            }
        }
    }

    @Override
    public UUID operationId() {
        return operationId;
    }

    @Override
    public String typeId() {
        return OperationTypeId.LOCK.registryId();
    }

    @Override
    public String askedBy() {
        return by;
    }

    @Override
    public void tick(final long throughputBudget) {
        if (done || paused) {
            return;
        }
        final HandLocks.HandLock now = mainframe.networkIndex().handLocks().byId(lock.id());
        if (now == null) {
            // Let go of, or spent to nothing, while it warmed: there is nothing left to keep.
            done = true;
            return;
        }
        // Each item takes 4 MB of the machine's memory, out of what it has free as warming begins.
        if (room < 0L) {
            room = Math.max(0L, machine.host().ramLedger().freeMb() / MemoryCopies.ITEM_MB);
        }
        boolean all = true;
        long warm = 0L;
        for (final Bay bay : bays) {
            if (bay.read < bay.ticks) {
                bay.read++;
            }
            all &= bay.read >= bay.ticks;
            warm += bay.warm();
        }
        // What does not fit stays cold, on its disks.
        if (warm >= room && warm < lock.amount()) {
            warm = room;
            full = true;
        }
        this.warm = warm;
        mainframe.networkIndex().handLocks().copies().warmed(now, warm);
        done = all || full;
    }

    @Override
    public boolean isDone() {
        return done;
    }

    @Override
    public void abandon() {
        cancel();
    }

    @Override
    public void cancel() {
        cancelled = true;
        done = true;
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

    @Override
    public OperationPriority priority() {
        return priority;
    }

    @Override
    public void setPriority(final OperationPriority priority) {
        this.priority = priority;
    }

    @Override
    public OperationRecord toRecord() {
        final List<OperationRecord.SubRow> subs = new ArrayList<>();
        for (final Bay bay : bays) {
            if (subs.size() < OperationRecord.MAX_SUBS) {
                subs.add(new OperationRecord.SubRow(bay.label, bay.amount, bay.warm(),
                        bay.read >= bay.ticks ? OperationRecord.SubRow.SUB_COMPLETED
                                : OperationRecord.SubRow.SUB_READING, OperationRecord.TYPE_LOCK));
            }
        }
        final byte status = !done ? OperationRecord.STATUS_PROCESSING : cancelled ? OperationRecord.STATUS_DISCARDED
                : full ? OperationRecord.STATUS_PARTIAL : OperationRecord.STATUS_COMPLETED;
        final OperationFailure cause = full ? OperationFailure.of(FULL, machine.name(), String.valueOf(warm),
                String.valueOf(lock.amount())) : OperationFailure.NONE;
        final OperationRecord record = new OperationRecord(operationId, OperationRecord.TYPE_LOCK, lock.key(),
                lock.amount(), warm, status, priority, List.of(), List.copyOf(subs), 0L, 0L, cause, "",
                lock.name(), "");
        return paused() ? record.withHold(OperationRecord.HOLD_PAUSED) : record;
    }

    @Override
    public OperationRecord liveRecord() {
        return toRecord();
    }

    private static void warm(final MainframeBlockEntity mainframe, final ServerLevel level,
                             final HandLocks.HandLock held, final Map<NodeUuid, Long> perServer,
                             final Machine machine, final String by) {
        mainframe.networkIndex().handLocks().copies().begin(held, machine.node(), machine.name());
        final List<Bay> bays = new ArrayList<>();
        perServer.forEach((server, amount) -> bays.add(new Bay(NetworkLookup.serverLabel(level, server), amount,
                readTicks(level, server, amount))));
        mainframe.submitNeural((serverLevel, network) -> new LockWarming(mainframe, held, machine, bays, by));
    }

    /* How long the server takes to read {@code amount} items off its disks, at its slowest disk's speed. */
    private static long readTicks(final ServerLevel level, final NodeUuid server, final long amount) {
        final int perSecond = NetworkSystem.get(level).locationOf(server)
                .map(at -> Loaded.blockEntity(level, BlockPos.of(at.rackPos())) instanceof IServerHost rack
                        ? slowestDisk(rack.claimedDriveStacks(at.slot())) : 0)
                .orElse(0);
        return perSecond <= 0 ? 1L : Math.max(1L, amount * TICKS_PER_SECOND / perSecond);
    }

    /* The items a second the slowest of {@code disks} reads; 0 for none. */
    private static int slowestDisk(final List<ItemStack> disks) {
        int perSecond = 0;
        for (final ItemStack disk : disks) {
            final DiskSpec spec = HardwareRegistry.disk(disk);
            if (spec != null) {
                final int speed = Math.max(1, spec.tier().itemsPerSecond());
                perSecond = perSecond == 0 ? speed : Math.min(perSecond, speed);
            }
        }
        return perSecond;
    }

    private static Optional<IOsHost> osHostOf(final NetworkHosts.Host found) {
        if (found.block() instanceof IServerHost rack) {
            return Optional.of(rack.unitHost(found.slot()));
        }
        return found.block() instanceof IOsHost os ? Optional.of(os) : Optional.empty();
    }

    /**
     * A machine whose memory keeps a copy.
     *
     * @param host its system, whose memory ledger counts the copy
     * @param node its node on the network
     * @param name what the network calls it
     */
    record Machine(IOsHost host, NodeUuid node, String name) {
    }

    /** One server's disks being read into the copy. */
    private static final class Bay {
        private final String label;
        private final long amount;
        private final long ticks;
        private long read;

        private Bay(final String label, final long amount, final long ticks) {
            this.label = label;
            this.amount = amount;
            this.ticks = ticks;
        }

        private long warm() {
            return read >= ticks ? amount : amount * read / Math.max(1L, ticks);
        }
    }
}
