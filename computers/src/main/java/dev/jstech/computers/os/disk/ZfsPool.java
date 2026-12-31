/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.disk;

import dev.jstech.computers.os.FileSystemType;
import dev.jstech.computers.os.Platform;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.jetbrains.annotations.Nullable;

/**
 * A ZFS pool of a machine, by the disk and the partition it is read from, under the one name every tool gives it: zpool
 * and zfs at the prompt, and ZFS Administration. Pure.
 *
 * @param disk the disk its first member is on
 * @param part that member's partition
 * @param name what it is called: its label, the family's own name for the system's pool, or its first member's device
 */
public record ZfsPool(DiskReport.Disk disk, DiskReport.Part part, String name) {

    /* A name a new pool may have, as zpool takes one: a letter first, and no word its own lines use. */
    private static final Pattern NAME = Pattern.compile("[A-Za-z][A-Za-z0-9_.:-]{0,23}");
    private static final List<String> RESERVED = List.of("mirror", "raidz", "draid", "spare", "log");
    private static final String NAME_JOIN = ":";

    /** Every pool of the machine {@code report} is of, each once by the member it is read from. */
    public static List<ZfsPool> of(final DiskReport report, final Platform platform) {
        final List<ZfsPool> out = new ArrayList<>();
        for (final DiskReport.Disk disk : report.disks()) {
            for (final DiskReport.Part part : disk.parts()) {
                if (part.fileSystem() != FileSystemType.ZFS || part.pool() != null && !part.pool().primary()) {
                    continue;
                }
                final String name = !part.label().isEmpty() ? part.label()
                        : part.mounted() ? systemPool(platform) : device(platform, disk.index(), part.number());
                out.add(new ZfsPool(disk, part, name));
            }
        }
        return out;
    }

    /** What the family's installer names the system's own pool: zroot on FreeBSD, rpool on Solarix. */
    public static String systemPool(final Platform platform) {
        return platform == Platform.SOLARIX ? "rpool" : "zroot";
    }

    /** Whether {@code name} is one a new pool may have. */
    public static boolean nameable(final String name) {
        return NAME.matcher(name).matches() && !name.contains(NAME_JOIN)
                && RESERVED.stream().noneMatch(name::startsWith);
    }

    /** A partition as its system names it, with no folder before it: ada0p2 on FreeBSD, c0t0d0s1 on Solarix. */
    public static String device(final Platform platform, final int disk, final int number) {
        final String name = DeviceNames.partition(platform, disk, number);
        return name.substring(name.lastIndexOf('/') + 1);
    }

    /** A disk as its system names it whole, for a pool made of all of it: ada1 on FreeBSD, c0t1d0 on Solarix. */
    public static String wholeDevice(final Platform platform, final int disk) {
        final String first = device(platform, disk, 1);
        return first.substring(0, Math.max(first.lastIndexOf('p'), first.lastIndexOf('s')));
    }

    /**
     * The member {@code typed} names, a whole disk or a partition, with or without the folder its device is in; null
     * when no disk of {@code report} goes by it.
     */
    @Nullable
    public static Member member(final DiskReport report, final Platform platform, final String typed) {
        final String device = typed.substring(typed.lastIndexOf('/') + 1);
        for (final DiskReport.Disk disk : report.disks()) {
            if (device.equals(wholeDevice(platform, disk.index()))) {
                return new Member(disk.index(), Member.WHOLE);
            }
            for (final DiskReport.Part part : disk.parts()) {
                if (device.equals(device(platform, disk.index(), part.number()))) {
                    return new Member(disk.index(), part.number());
                }
            }
        }
        return null;
    }

    /**
     * A disk or a partition a pool is made of.
     *
     * @param disk   the disk, by its place among the machine's disks
     * @param number the partition, or {@link #WHOLE} for all of the disk
     */
    public record Member(int disk, int number) {

        /** The number of a member that is a whole disk. */
        public static final int WHOLE = -1;
    }
}
