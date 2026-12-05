/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.files;

import dev.jstech.computers.machine.DriveTable;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.disk.DiskPartitions;
import dev.jstech.computers.os.media.MediaVolume;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * The computer's own volumes besides its system's, as the file windows reach them: the other partitions of its disks,
 * lettered D: and on, each named by a {@link MediaVolume#internal media key} so every path that reaches a removable
 * volume reaches these too.
 *
 * <p>A partition is read through a view of its disk, and what is written goes back to the disk when the view is
 * committed. The view a request writes to is the one committed: each is kept for the tick it was opened in, so a write
 * and its commit in the same handler meet the same view, and the next tick reads the disk afresh.
 */
final class InternalVolumes {

    /* The views opened this tick, by the computer and the volume's key. */
    private static final Map<String, DiskPartitions.Volume> OPEN = new HashMap<>();
    private static long openedAt = Long.MIN_VALUE;

    private InternalVolumes() {
    }

    /** Whether {@code path} names a volume on one of the computer's own disks. */
    static boolean names(final String path) {
        final MediaVolume volume = MediaVolume.parse(path);
        return volume != null && volume.internal();
    }

    /** What the volume {@code path} is on holds, or empty when the computer has no such volume it reads. */
    static ItemStack stack(final ServerLevel level, final IOsHost computer, final String path) {
        final DiskPartitions.Volume volume = open(level, computer, path);
        return volume == null ? ItemStack.EMPTY : volume.stack();
    }

    /** Writes what was changed on the volume {@code path} is on back to its disk. */
    static void commit(final ServerLevel level, final IOsHost computer, final String path) {
        final DiskPartitions.Volume volume = open(level, computer, path);
        if (volume != null) {
            volume.commit();
            computer.markChanged();
        }
    }

    @Nullable
    private static DiskPartitions.Volume open(final ServerLevel level, final IOsHost computer, final String path) {
        final MediaVolume key = MediaVolume.parse(path);
        if (key == null || !key.internal() || !(computer instanceof BlockEntity block)
                || key.readerPos() != block.getBlockPos().asLong()) {
            return null;
        }
        if (level.getGameTime() != openedAt) {
            OPEN.clear();
            openedAt = level.getGameTime();
        }
        final String at = key.readerPos() + "|" + key.key();
        final DiskPartitions.Volume kept = OPEN.get(at);
        if (kept != null) {
            return kept;
        }
        final ItemStack disk = computer.diskInSlot(key.diskSlot());
        // Only a volume the running system reads and letters is reached, as a drive letter reaches it.
        if (disk.isEmpty() || !DriveTable.volumeLetters(computer).containsKey(DriveTable.placeOf(key.diskSlot(),
                key.partition()))) {
            return null;
        }
        for (final DiskPartitions.Volume volume : DiskPartitions.volumes(disk)) {
            final int number = volume.partition() == null ? 0 : volume.partition().number();
            if (number == key.partition() && volume.stack() != computer.systemDisk()) {
                OPEN.put(at, volume);
                return volume;
            }
        }
        return null;
    }
}
