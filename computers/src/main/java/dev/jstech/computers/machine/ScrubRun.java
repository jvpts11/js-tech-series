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
import dev.jstech.computers.operation.IPersistentOperation;
import dev.jstech.computers.operation.IndexUpkeep;
import dev.jstech.computers.operation.ItemWork;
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
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * A SCRUB (computers/docs/design/operations.md, "Upkeep of the storage"): every disk of the network's servers read at
 * its speed, the servers side by side, each a SubOperation. Once a server's disks are read, what is corrupted on a bay
 * that keeps a copy or parity (RAID 1, RAID 5) or on a ZFS mirror comes back whole; what is not is left to the Defrag
 * and counted. The network's event log says what it mended and what it could not.
 *
 * <p>Large disks take it an hour, so it is saved with the world and goes on from where each server's disks had got to.
 * A server out of the loaded world is read no further meanwhile, and one taken off the network is left out.
 */
@TextHolder
public final class ScrubRun implements IMachineWork, IPersistentOperation {

    private final UUID operationId;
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
    /** The server it waits for with nothing else left to read, out of reach or in land not loaded; empty for none. */
    private String waitsFor = "";

    /** What the save knows it by. */
    public static final String KIND = "scrub";
    private static final TextKey NO_SERVERS = TextKey.of("jsc.scrub.no_servers", "this network has no server to scrub");
    private static final TextKey SCRUBBING = TextKey.of("jsc.scrub.scrubbing", "scrubbing the disks of %s servers");
    private static final TextKey SCRUBBED = TextKey.of("jsc.event_log.scrubbed",
            "SCRUB read %s servers: %s items mended from a copy or parity, %s left to the Defrag");
    private static final TextKey FAILING = TextKey.of("jsc.event_log.scrub_failing",
            "SCRUB found a disk of %s past half corrupted: replace it before it dies");
    private static final TextKey WAITS_FOR = TextKey.of("jsc.scrub.waits_for",
            "waiting for %s, which does not answer: it reads on once the server is back");
    private static final TextKey DISKS = TextKey.of("jsc.scrub.disks", "every disk");
    private static final int TICKS_PER_SECOND = 20;
    /* How long a server that left the network is waited for, as one does after a reload: two minutes, a boot. */
    private static final int GIVES_UP_AFTER = 2_400;
    /* What one item weighs, in megabytes, as every disk counts it. */
    private static final long ITEM_MB = 4L;

    private ScrubRun(final UUID operationId, final MainframeBlockEntity mainframe, final ServerLevel level,
                     final List<Bay> bays, final OperationPriority priority, final String by) {
        this.operationId = operationId;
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
                    bays.add(new Bay(server.nodeUuid(), NetworkLookup.serverLabel(level, server.nodeUuid()),
                            readTicks(host.claimedDriveStacks(at.slot())), 0L));
                }
            });
        }
        if (bays.isEmpty()) {
            return ICliComputer.OpResult.fail(NO_SERVERS);
        }
        mainframe.submitNeural((serverLevel, net) -> new ScrubRun(UUID.randomUUID(), mainframe, serverLevel, bays,
                asked.priority(), by));
        return ICliComputer.OpResult.ok(SCRUBBING.with(bays.size()));
    }

    /** A SCRUB saved by {@link #saveState}, which goes on on the network of {@code mainframe}. */
    public static ScrubRun restore(final CompoundTag tag, final MainframeBlockEntity mainframe,
                                   final ServerLevel level) {
        final List<Bay> bays = new ArrayList<>();
        for (final Tag one : tag.getList("Bays", Tag.TAG_COMPOUND)) {
            if (one instanceof CompoundTag bay && bay.hasUUID("Node")) {
                bays.add(new Bay(new NodeUuid(bay.getUUID("Node")), bay.getString("Label"),
                        Math.max(1L, bay.getLong("Ticks")), Math.max(0L, bay.getLong("Read"))));
            }
        }
        final ScrubRun run = new ScrubRun(tag.hasUUID(ID_KEY) ? tag.getUUID(ID_KEY) : UUID.randomUUID(), mainframe,
                level, bays, OperationPriority.byId(tag.getByte("Priority")), tag.getString("By"));
        run.paused = tag.getBoolean("Paused");
        run.repaired = Math.max(0L, tag.getLong("Repaired"));
        run.left = Math.max(0L, tag.getLong("Left"));
        return run;
    }

    @Override
    public CompoundTag saveState(final HolderLookup.Provider registries) {
        final CompoundTag tag = new CompoundTag();
        tag.putString(KIND_KEY, KIND);
        tag.putUUID(ID_KEY, operationId);
        tag.putByte("Priority", (byte) priority.id());
        tag.putString("By", by);
        tag.putBoolean("Paused", paused);
        tag.putLong("Repaired", repaired);
        tag.putLong("Left", left);
        final ListTag saved = new ListTag();
        for (final Bay bay : bays) {
            final CompoundTag one = new CompoundTag();
            one.putUUID("Node", bay.node.value());
            one.putString("Label", bay.label);
            one.putLong("Ticks", bay.ticks);
            one.putLong("Read", bay.read);
            saved.add(one);
        }
        tag.put("Bays", saved);
        return tag;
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
        boolean read = false;
        String waited = "";
        for (final Bay bay : bays) {
            if (bay.read >= bay.ticks) {
                continue;
            }
            // Found again each tick by who it is: its rack may have come back as another block, or it to another rack.
            final Optional<NetworkSystem.ServerLocation> at = NetworkSystem.get(level).locationOf(bay.node);
            if (at.isEmpty() && ++bay.missing > GIVES_UP_AFTER) {
                bay.read = bay.ticks;
                continue;
            }
            if (at.isEmpty()
                    || !(Loaded.blockEntity(level, BlockPos.of(at.get().rackPos())) instanceof IServerHost host)) {
                all = false;
                waited = bay.label;
                continue;
            }
            bay.missing = 0;
            bay.read++;
            read = true;
            if (bay.read >= bay.ticks) {
                mend(host, at.get().slot(), bay.label);
            } else {
                all = false;
            }
        }
        waitsFor = read ? "" : waited;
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
        final boolean waits = !done && !waitsFor.isEmpty();
        final byte status = waits ? OperationRecord.STATUS_WAITING : !done ? OperationRecord.STATUS_PROCESSING
                : cancelled ? OperationRecord.STATUS_DISCARDED : OperationRecord.STATUS_COMPLETED;
        final OperationRecord record = new OperationRecord(operationId, OperationRecord.TYPE_SCRUB,
                StorageKey.of(IndexUpkeep.icon(Items.BRUSH, GameText.component(DISKS))), total, read, status,
                priority, List.of(), List.copyOf(subs), 0L, 0L, waits ? OperationFailure.of(WAITS_FOR, waitsFor)
                : OperationFailure.NONE, "", "", "");
        return paused() ? record.withHold(OperationRecord.HOLD_PAUSED) : record;
    }

    @Override
    public OperationRecord liveRecord() {
        return toRecord();
    }

    /* Mends what a copy or parity can mend on the bay's disks, once they are read, and counts the rest. */
    private void mend(final IServerHost host, final int slot, final String label) {
        final List<ItemStack> disks = host.claimedDriveStacks(slot);
        final RaidMode mode = host.raidModeOf(slot);
        final boolean redundant = mode != RaidMode.NONE && mode != RaidMode.RAID0 && !host.raidFailed(slot)
                && host.raidMemberCount(slot) >= 2;
        boolean changed = false;
        for (final ItemStack disk : disks) {
            final StorageVolume volume = DriveVolumes.of(disk);
            if (volume.usedWeight() > 0L && volume.corruptedWeight() * 2L > volume.usedWeight()) {
                NetworkEvents.record(level, mainframe.networkUuid(), EventLevel.ERROR, mainframe.nodeUuid(),
                        mainframe.hostname(), FAILING.with(label));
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
            host.markStorageChanged(slot);
        }
    }

    /*
     * How long a bay's disks take to read whole, each at its own speed, at least a second. The speed is the one every
     * other Operation moves items at, the drive's as the server's balance scales it: read at the drive's raw speed, a
     * scrub of a full disk took hours where a move of the same items took minutes.
     */
    private static long readTicks(final List<ItemStack> disks) {
        long ticks = TICKS_PER_SECOND;
        for (final ItemStack disk : disks) {
            final DiskSpec spec = HardwareRegistry.disk(disk);
            final long items = DriveVolumes.peek(disk).usedWeight() / ITEM_MB;
            if (spec != null && items > 0L) {
                final double perSecond = Math.max(1.0, spec.tier().itemsPerSecond() * ItemWork.diskScale());
                ticks = Math.max(ticks, (long) Math.ceil(items * TICKS_PER_SECOND / perSecond));
            }
        }
        return ticks;
    }

    /** One server's disks being read: which, what it is called, how long its disks take, how far it has got. */
    private static final class Bay {
        private final NodeUuid node;
        private final String label;
        private final long ticks;
        private long read;
        /* For how long it has not been on the network. */
        private int missing;

        private Bay(final NodeUuid node, final String label, final long ticks, final long read) {
            this.node = node;
            this.label = label;
            this.ticks = ticks;
            this.read = read;
        }
    }
}
