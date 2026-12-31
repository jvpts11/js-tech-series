/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.storage;

import dev.jstech.computers.blockentity.IServerHost;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.rack.RaidMode;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A live, capacity-bounded view of one server's storage: the union of the bay drives its chassis
 * claims from its host's front-panel hotswap slots, a rack's or a Floor Server's. The data lives on each drive's own
 * disk components (exactly like a computer's local disks) so pulling a drive takes its data with it,
 * and pulling the server leaves both drives and data in its host for the next chassis.
 */
public final class ServerStore implements IWeightedStore {

    private final IServerHost host;
    private final int serverSlot;

    public ServerStore(final IServerHost host, final int serverSlot) {
        this.host = host;
        this.serverSlot = serverSlot;
    }

    /** Whether the host behind this store is still in the world; a removed one must read as empty. */
    public boolean isLive() {
        return !host.isRemoved();
    }

    private LocalStore drives() {
        /*
         * A host that left the world this tick still sits in shared per-tick views; it reads as empty
         * rather than serving drives that have already dropped as items.
         */
        final List<ItemStack> claimed = host.isRemoved() ? List.of() : host.claimedDriveStacks(serverSlot);
        /*
         * With the Load Balancer running, writes spread across the bay's drives instead of filling
         * them in order, the service's whole point.
         */
        return new LocalStore(claimed, () -> {
            /*
             * Component writes on the drive stacks never pass through the item handler, so bump the
             * bay's change counter here, which is what lets the NetworkIndex re-read only changed bays.
             */
            host.markStorageChanged(serverSlot);
            host.setChanged();
        }, host.serviceUp(serverSlot, Programs.LOAD_BALANCER), DataCompression.roomPercent(host, serverSlot),
                /*
                 * The volume the server's own system runs from keeps a share of itself: the network never fills it
                 * to where the server can write nothing more.
                 */
                true);
    }

    public long capacity() {
        return capacity(drives());
    }

    public long capacityWeight() {
        return capacity() * StorageKey.MB_EQ_PER_ITEM;
    }

    private long capacity(final LocalStore drives) {
        // An array's size is read off the host, not off its drives, so a host gone this tick says none too.
        if (!isLive()) {
            return 0L;
        }
        final RaidMode mode = host.raidModeOf(serverSlot);
        if (mode == RaidMode.NONE) {
            return drives.capacity();
        }
        if (host.raidFailed(serverSlot)) {
            return 0L; // the array lost more members than its mode tolerates
        }
        /*
         * A configured array presents ONE logical volume whose size its mode decides; the drives
         * behind it are members, not separate disks.
         */
        final List<Long> sizes = host.raidDriveSizes(serverSlot);
        /*
         * A degraded array still presents the volume it promised, so the size is charged against the
         * member count and the size it was formed with rather than what is left in the bay right now. A compressed
         * array holds a share more on that volume, as a compressed drive does.
         */
        return mode.volumeOf(sizes, host.raidMemberCount(serverSlot), host.raidPromisedVolume(serverSlot))
                * DataCompression.roomPercent(host, serverSlot) / LocalStore.PLAIN_ROOM;
    }

    /**
     * The nameplate size of this server's volume in megabytes.
     *
     * <p>An array presents one logical volume, so its size is the items that volume holds at what an
     * item costs on the drives behind it, not the sum of the drives: a mirror's second copy is
     * redundancy and was never room to fill.
     */
    public long capacityMb() {
        final LocalStore drives = drives();
        // With no array it is the drives' own: what a system keeps of its volume is still on the drive's label.
        return host.raidModeOf(serverSlot) == RaidMode.NONE ? drives.capacityMb()
                : drives.megabytesFor(capacity(drives));
    }

    /** How many of those megabytes are spoken for. */
    public long usedMb() {
        return drives().usedMb();
    }

    public long usedWeight() {
        return drives().usedWeight();
    }

    public long freeWeight() {
        return freeWeight(drives());
    }

    public long used() {
        return drives().used();
    }

    public long free() {
        return keeps() ? drives().free() : 0L;
    }

    public Map<StorageKey, Long> view() {
        return drives().view();
    }

    /** How many of each of the bay's items are synthetic, made by models (computers/docs/design/ai.md). */
    public Map<StorageKey, Long> synthetic() {
        final Map<StorageKey, Long> out = new LinkedHashMap<>();
        for (final ItemStack drive : drives().disks()) {
            DriveVolumes.of(drive).syntheticItems().forEach((key, count) -> out.merge(key, count, Long::sum));
        }
        return out;
    }

    public long count(final StorageKey key) {
        return drives().count(key);
    }

    public long count(final Item item) {
        /*
         * Counting by Item aggregates every stored variant of it (named, enchanted, ...), while
         * counting by StorageKey stays variant-exact, and callers rely on both behaviors.
         */
        final Item kept = StorageKey.kept(item);
        long total = 0L;
        for (final Map.Entry<StorageKey, Long> entry : view().entrySet()) {
            if (entry.getKey().item() == kept) {
                total += entry.getValue();
            }
        }
        return total;
    }

    public long insert(final StorageKey key, final long amount) {
        if (amount <= 0L) {
            return 0L;
        }
        /*
         * Never write past the logical volume: with an array configured the usable size is the
         * mode's, so the surplus physical room stays reserved for redundancy.
         */
        final LocalStore drives = drives();
        final long roomNative = freeWeight(drives) / key.weight(1L);
        return roomNative <= 0L ? 0L : drives.insert(key, Math.min(amount, roomNative));
    }

    public long insert(final Item item, final long amount) {
        return insert(StorageKey.of(item), amount);
    }

    public long extract(final StorageKey key, final long amount) {
        return drives().extract(key, amount);
    }

    public long extract(final Item item, final long amount) {
        return extract(StorageKey.of(item), amount);
    }

    /**
     * Whether this server takes anything new: one with no system has nothing to say where a thing goes, so what its
     * drives hold already can be read and taken out, and nothing is put on them.
     */
    public boolean keeps() {
        if (!isLive()) {
            return false;
        }
        final IOsHost server = host.unitHost(serverSlot);
        return server != null && server.hasOs();
    }

    private long freeWeight(final LocalStore drives) {
        if (!keeps()) {
            return 0L;
        }
        /*
         * Bounded by the logical volume, not by the raw drives: a mirror's spare members are
         * redundancy, never extra room.
         */
        return Math.max(0L, Math.min(capacity(drives) * StorageKey.MB_EQ_PER_ITEM - drives.usedWeight(),
                drives.freeWeight()));
    }
}
