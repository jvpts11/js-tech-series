/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.boot;

import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDisks;
import dev.jstech.computers.os.disk.DiskPartitions;
import dev.jstech.computers.os.disk.DiskSnapshots;
import dev.jstech.computers.os.disk.PartitionEntry;
import dev.jstech.computers.os.disk.ZfsMirrors;
import dev.jstech.computers.storage.DriveVolumes;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.ItemStack;

/**
 * How a machine's disks start as its self-test ends (computers/docs/design/storage-devices.md), the same on a desk
 * computer and on a server in a rack.
 *
 * <p>Each disk opens the partition it starts: on a Master Boot Record the active one, which is how a disk with no boot
 * manager chooses between two systems; else the one it has open when that carries a system, and the first that does
 * otherwise. Then each partition starts as its file system does: btrfs mounts the snapshot set as its default, and a
 * ZFS mirror repairs the system files it reads from its other disk.
 */
public final class BootPartitions {

    /** For a machine with no disk whose partition was chosen for this start alone. */
    public static final int NONE_CHOSEN = -1;

    private BootPartitions() {
    }

    /**
     * Starts the disks of {@code machine}. The one in slot {@code chosen}, or none for {@link #NONE_CHOSEN}, keeps the
     * partition its player chose for this start alone.
     */
    public static void open(final IOsHost machine, final int chosen) {
        // The system open until now keeps what its console holds: written back before another partition may open.
        machine.setChanged();
        boolean changed = false;
        final List<ItemStack> disks = new ArrayList<>();
        for (int slot = 0; slot < machine.diskSlots(); slot++) {
            final ItemStack disk = machine.diskInSlot(slot);
            if (!DriveVolumes.isDisk(disk)) {
                continue;
            }
            disks.add(disk);
            if (slot != chosen && OsDisks.openForBoot(disk)) {
                machine.setChanged();
                changed = true;
            }
        }
        for (final ItemStack disk : disks) {
            for (final PartitionEntry partition : DiskPartitions.layout(disk).partitions()) {
                if (!partition.holdsData()) {
                    continue;
                }
                final ItemStack volume = DiskPartitions.view(disk, partition.number());
                final boolean rolledBack = DiskSnapshots.atStart(volume);
                final boolean repaired = ZfsMirrors.healFiles(volume, disks) > 0L;
                if (rolledBack || repaired) {
                    DiskPartitions.commit(disk, volume);
                    machine.setChanged();
                    changed = true;
                }
            }
        }
        if (changed) {
            // Another partition or an older snapshot holds other items, which the network's index has to read again.
            machine.storageChanged();
        }
    }
}
