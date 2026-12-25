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
import dev.jstech.computers.eventlog.EventLevel;
import dev.jstech.computers.eventlog.NetworkEvents;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.operation.IMachineWork;
import dev.jstech.computers.operation.IndexUpkeep;
import dev.jstech.computers.operation.OperationTypeId;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.operation.payload.network.NetworkLookup;
import dev.jstech.computers.os.disk.ZfsMirrors;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.program.iql.IqlScrub;
import dev.jstech.computers.rack.RaidMode;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.computers.storage.DriveVolumes;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.storage.StorageVolume;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.jstechseries.network.ServerNode;
import dev.jstech.core.jstechseries.operation.OperationFailure;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * A SCRUB (computers/docs/design/operations.md, "Upkeep of the storage"): every disk of the network's servers read at
 * its speed, the servers side by side, each a SubOperation. Once a server's disks are read, what is corrupted on a bay
 * that keeps a copy or parity (RAID 1, RAID 5) or on a ZFS mirror comes back whole; what is not is left to the Defrag
 * and counted. The network's event log says what it mended and what it could not.
 */
@TextHolder
final class ScrubRun implements IMachineWork {

    private final UUID operationId = UUID.randomUUID();
    private final MainframeBlockEntity mainframe;
    private final ServerLevel level;
    private final List<Bay> bays;
    private final String by;
    private OperationPriority priority;
    private boolean paused;
    private boolean cancelled;
    private boolean done;
    private long repaired;
    private long left;

    private static final TextKey NO_SERVERS = TextKey.of("jsc.scrub.no_servers", "this network has no server to scrub");
    private static final TextKey SCRUBBING = TextKey.of("jsc.scrub.scrubbing", "scrubbing the disks of %s servers");
    private static final TextKey SCRUBBED = TextKey.of("jsc.event_log.scrubbed",
            "SCRUB read %s servers: %s items mended from a copy or parity, %s left to the Defrag");
    private static final TextKey FAILING = TextKey.of("jsc.event_log.scrub_failing",
            "SCRUB found a disk of %s past half corrupted: replace it before it dies");
    private static final TextKey DISKS = TextKey.of("jsc.scrub.disks", "every disk");
    private static final int TICKS_PER_SECOND = 20;
    /* What one item weighs, in megabytes, as every disk counts it. */
    private static final long ITEM_MB = 4L;

    private ScrubRun(final MainframeBlockEntity mainframe, final ServerLevel level, final List<Bay> bays,
                     final OperationPriority priority, final String by) {
        this.mainframe = mainframe;
        this.level = level;
        this.bays = bays;
        this.priority = priority;
        this.by = by;
    }

    /**
     * Starts a SCRUB of every server of the network of {@code mainframe}.
     *
     * @param by who asked, as the log shows it
     */
    static ICliComputer.OpResult start(final MainframeBlockEntity mainframe, final IqlScrub asked, final String by) {
        final NetworkUuid network = mainframe.networkUuid();
        if (!(mainframe.getLevel() instanceof ServerLevel level) || network == null) {
            return ICliComputer.OpResult.fail(OperationsService.NO_MAINFRAME);
        }
        final List<Bay> bays = new ArrayList<>();
        for (final ServerNode server : NetworkSystem.get(level).serversOf(network)) {
            NetworkSystem.get(level).locationOf(server.nodeUuid()).ifPresent(at -> {
                if (Loaded.blockEntity(level, BlockPos.of(at.rackPos())) instanceof IServerHost host) {
                    bays.add(new Bay(host, at.slot(), NetworkLookup.serverLabel(level, server.nodeUuid()),
                            readTicks(host.claimedDriveStacks(at.slot()))));
                }
            });
        }
        if (bays.isEmpty()) {
            return ICliComputer.OpResult.fail(NO_SERVERS);
        }
        mainframe.submitNeural((serverLevel, net) -> new ScrubRun(mainframe, serverLevel, bays, asked.priority(),
                by));
        return ICliComputer.OpResult.ok(SCRUBBING.with(bays.size()));
    }

    @Override
    public UUID operationId() {
        return operationId;
    }

    @Override
    public String typeId() {
        return OperationTypeId.SCRUB.registryId();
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
        boolean all = true;
        for (final Bay bay : bays) {
            if (bay.read >= bay.ticks) {
                continue;
            }
            bay.read++;
            if (bay.read >= bay.ticks) {
                mend(bay);
            } else {
                all = false;
            }
        }
        if (all) {
            done = true;
            NetworkEvents.record(level, mainframe.networkUuid(), repaired > 0L || left > 0L ? EventLevel.WARN
                    : EventLevel.INFO, mainframe.nodeUuid(), mainframe.hostname(),
                    SCRUBBED.with(bays.size(), repaired, left));
        }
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
        long total = 0L;
        long read = 0L;
        for (final Bay bay : bays) {
            total += bay.ticks;
            read += Math.min(bay.read, bay.ticks);
            if (subs.size() < OperationRecord.MAX_SUBS) {
                subs.add(new OperationRecord.SubRow(bay.label, bay.ticks, Math.min(bay.read, bay.ticks),
                        bay.read >= bay.ticks ? OperationRecord.SubRow.SUB_COMPLETED
                                : OperationRecord.SubRow.SUB_READING, OperationRecord.TYPE_SCRUB));
            }
        }
        final byte status = !done ? OperationRecord.STATUS_PROCESSING : cancelled ? OperationRecord.STATUS_DISCARDED
                : OperationRecord.STATUS_COMPLETED;
        final OperationRecord record = new OperationRecord(operationId, OperationRecord.TYPE_SCRUB,
                StorageKey.of(IndexUpkeep.icon(Items.BRUSH, GameText.component(DISKS))), total, read, status,
                priority, List.of(), List.copyOf(subs), 0L, 0L, OperationFailure.NONE, "", "", "");
        return paused() ? record.withHold(OperationRecord.HOLD_PAUSED) : record;
    }

    @Override
    public OperationRecord liveRecord() {
        return toRecord();
    }

    /* Mends what a copy or parity can mend on the bay's disks, once they are read, and counts the rest. */
    private void mend(final Bay bay) {
        final List<ItemStack> disks = bay.host.claimedDriveStacks(bay.slot);
        final RaidMode mode = bay.host.raidModeOf(bay.slot);
        final boolean redundant = mode != RaidMode.NONE && mode != RaidMode.RAID0 && !bay.host.raidFailed(bay.slot)
                && bay.host.raidMemberCount(bay.slot) >= 2;
        boolean changed = false;
        for (final ItemStack disk : disks) {
            final StorageVolume volume = DriveVolumes.of(disk);
            if (volume.usedWeight() > 0L && volume.corruptedWeight() * 2L > volume.usedWeight()) {
                NetworkEvents.record(level, mainframe.networkUuid(), EventLevel.ERROR, mainframe.nodeUuid(),
                        mainframe.hostname(), FAILING.with(bay.label));
            }
            for (final Map.Entry<StorageKey, Long> bad : Map.copyOf(volume.corrupted()).entrySet()) {
                final long mended = redundant ? volume.recover(bad.getKey(), bad.getValue())
                        : ZfsMirrors.heal(disk, disks, bad.getKey()) > 0L ? bad.getValue() : 0L;
                repaired += mended;
                left += bad.getValue() - mended;
                changed |= mended > 0L;
            }
            if (changed) {
                DriveVolumes.refreshUsage(disk, volume);
            }
        }
        if (changed) {
            bay.host.markStorageChanged(bay.slot);
        }
    }

    /* How long a bay's disks take to read whole, each at its own speed, at least a second. */
    private static long readTicks(final List<ItemStack> disks) {
        long ticks = TICKS_PER_SECOND;
        for (final ItemStack disk : disks) {
            final DiskSpec spec = HardwareRegistry.disk(disk);
            final long items = DriveVolumes.peek(disk).usedWeight() / ITEM_MB;
            if (spec != null && items > 0L) {
                ticks = Math.max(ticks, items * TICKS_PER_SECOND / Math.max(1, spec.tier().itemsPerSecond()));
            }
        }
        return ticks;
    }

    /** One server's bay being read: where, what it is called, how long its disks take, how far it has got. */
    private static final class Bay {
        private final IServerHost host;
        private final int slot;
        private final String label;
        private final long ticks;
        private long read;

        private Bay(final IServerHost host, final int slot, final String label, final long ticks) {
            this.host = host;
            this.slot = slot;
            this.label = label;
            this.ticks = ticks;
        }
    }
}
