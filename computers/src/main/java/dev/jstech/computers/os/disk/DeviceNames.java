/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.disk;

import dev.jstech.computers.os.Platform;

/**
 * What each Unix calls the drives of its machine under {@code /dev}, for whatever shows them: the list of what is
 * mounted, the table of file systems, the swap. One disk goes by one name on one system, whichever tool names it.
 * Names of the systems' own, so data in every language. Pure.
 */
public final class DeviceNames {

    private DeviceNames() {
    }

    /**
     * A partition, its disk counted from 0 and itself from 1: {@code sda1} on Linux, {@code ada0p1} on FreeBSD,
     * {@code wd0a} on OpenBSD and NetBSD, {@code dsk/c0t0d0s0} on Solarix, by controller, target and slice.
     */
    public static String partition(final Platform platform, final int disk, final int part) {
        return switch (platform) {
            case FREEBSD -> "ada" + disk + "p" + part;
            case OPENBSD, NETBSD -> "wd" + disk + (char) ('a' + part - 1);
            case SOLARIX -> "dsk/c0t" + disk + "d0s" + (part - 1);
            case PK_UX -> "vg0" + disk + "/lvol" + part;
            case UNIX -> "dsk/" + disk + "s" + part;
            case QUINCE -> "disk" + disk + "s" + part;
            default -> "sd" + (char) ('a' + disk) + part;
        };
    }

    /** A drive with no partition of its own to name, whole: a disk never partitioned, a flash drive, a floppy. */
    public static String whole(final Platform platform, final int disk) {
        return switch (platform) {
            case FREEBSD -> "da" + disk;
            case OPENBSD, NETBSD -> "sd" + disk;
            // The slice of a Sun disk that is the disk itself is its third.
            case SOLARIX -> "dsk/c0t" + disk + "d0s2";
            case PK_UX -> "dsk/c0t" + disk + "d0";
            case UNIX -> "dsk/" + disk + "s0";
            case QUINCE -> "disk" + disk;
            default -> "sd" + (char) ('a' + disk);
        };
    }

    /** An optical drive, counted from 0. */
    public static String optical(final Platform platform, final int drive) {
        return switch (platform) {
            case FREEBSD -> "cd" + drive;
            case OPENBSD, NETBSD -> "cd" + drive + "a";
            // On the controller after the disks', at the target Sun and Pakard gave their CD drives.
            case SOLARIX -> "dsk/c1t" + (6 + drive) + "d0s0";
            case PK_UX -> "dsk/c1t" + (6 + drive) + "d0";
            case UNIX -> "cdrom/cd" + drive;
            default -> "sr" + drive;
        };
    }
}
