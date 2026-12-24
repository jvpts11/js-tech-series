/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.raid;

import dev.jstech.computers.os.disk.DiskMarks;
import dev.jstech.computers.os.disk.DiskPartitions;
import dev.jstech.computers.storage.DriveVolumes;
import dev.jstech.computers.storage.StorageVolume;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.ItemStack;

/**
 * The md mirrors among a machine's disks (computers/docs/design/storage.md), told from the disks alone: each member
 * carries its array's id, as a real one carries md's superblock. What a mirror keeps is kept once, on the member that
 * holds something, or on the first while neither does; the other is its copy, room spoken for and no disk of its own.
 *
 * <p>Two members that both hold something are not a mirror yet: neither is ever passed over, so nothing a disk keeps
 * can go out of sight.
 */
public final class MdMirrors {

    /* Where a disk carries the id of the array it is a member of. */
    private static final String SUPERBLOCK = "JscMdArray";

    private MdMirrors() {
    }

    /**
     * Two disks that count as one.
     *
     * @param original the one what the mirror keeps is on
     * @param copy     the other one, which holds nothing of its own
     * @param capacity what the mirror has room for, in items: what the smaller of the two does
     */
    public record Mirror(ItemStack original, ItemStack copy, long capacity) {
    }

    /** The mirrors whose two members are both among {@code volumes}, a machine's volumes, on disks still alive. */
    public static List<Mirror> among(final List<DiskPartitions.Volume> volumes) {
        final List<ItemStack> members = members(volumes);
        if (members.size() < 2) {
            return List.of();
        }
        final List<Mirror> mirrors = new ArrayList<>();
        for (int i = 0; i < members.size(); i++) {
            final ItemStack first = members.get(i);
            for (int j = i + 1; j < members.size(); j++) {
                final ItemStack second = members.get(j);
                if (!arrayOf(first).equals(arrayOf(second))) {
                    continue;
                }
                final boolean secondHolds = held(volumes, second) > 0L;
                if (!secondHolds || held(volumes, first) <= 0L) {
                    mirrors.add(new Mirror(secondHolds ? second : first, secondHolds ? first : second,
                            Math.min(capacity(volumes, first), capacity(volumes, second))));
                }
                break;
            }
        }
        return mirrors;
    }

    /** The id of the array the disk is a member of, empty for none. */
    static String arrayOf(final ItemStack disk) {
        return DiskMarks.read(disk, SUPERBLOCK);
    }

    /** Writes {@code id} on the disk as the array it is a member of, or takes it off with an empty one. */
    static void mark(final ItemStack disk, final String id) {
        DiskMarks.write(disk, SUPERBLOCK, id);
    }

    /** What {@code disk} keeps, in data weight, over the ones of {@code volumes} that are on it. */
    static long held(final List<DiskPartitions.Volume> volumes, final ItemStack disk) {
        long weight = 0L;
        for (final DiskPartitions.Volume volume : volumes) {
            if (volume.disk() == disk) {
                final StorageVolume store = DriveVolumes.peek(volume.stack());
                // Away from the server a volume reads blank, and the disk's own summary of it does not.
                weight += store == StorageVolume.EMPTY ? DriveVolumes.usedWeight(volume.stack()) : store.usedWeight();
            }
        }
        return weight;
    }

    /** What {@code disk} has room for when empty, in items, over the ones of {@code volumes} that are on it. */
    static long capacity(final List<DiskPartitions.Volume> volumes, final ItemStack disk) {
        long items = 0L;
        for (final DiskPartitions.Volume volume : volumes) {
            if (volume.disk() == disk) {
                items += DriveVolumes.usableCapacity(volume.stack(), DiskPartitions.capacityItems(volume.stack()));
            }
        }
        return items;
    }

    /* The disks of {@code volumes} that are members of an array and alive, each once and in order. */
    private static List<ItemStack> members(final List<DiskPartitions.Volume> volumes) {
        List<ItemStack> members = List.of();
        ItemStack last = ItemStack.EMPTY;
        for (final DiskPartitions.Volume volume : volumes) {
            final ItemStack disk = volume.disk();
            // The volumes of one disk come one after another.
            if (disk == last) {
                continue;
            }
            last = disk;
            if (!disk.isEmpty() && !arrayOf(disk).isEmpty() && !DriveVolumes.health(disk).dead()) {
                if (members.isEmpty()) {
                    members = new ArrayList<>();
                }
                members.add(disk);
            }
        }
        return members;
    }
}
