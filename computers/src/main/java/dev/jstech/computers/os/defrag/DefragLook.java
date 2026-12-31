/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.defrag;

import dev.jstech.computers.os.Platform;
import dev.jstech.core.id.IStableName;
import dev.jstech.core.id.StableNames;
import java.util.List;
import java.util.stream.IntStream;

/**
 * How a system shows its Defrag, the program every computer comes with (computers/docs/design/storage.md): DEFRAG's
 * map of clusters on MC-DOS, the Disk Defragmenter of each Frames up to 7, Optimize Drives on 10 and later, fsck on
 * the Unix systems, which is what repairs a disk there, and Disk Utility's First Aid on Quince's.
 *
 * <p>Each look carries what it is (a window, fsck, scheduled) and how it names a disk, so nothing that asks has to
 * keep a list of looks of its own. Pure: no game types.
 */
public enum DefragLook implements IStableName {

    /** MC-DOS's DEFRAG, the blue screen with the map of the disk's clusters; MC-NET runs the same. */
    DOS("dos", Kind.PROGRAM, false, index -> letter(index), ""),
    /** Frames 95's Disk Defragmenter: the grid of coloured blocks. */
    FRAMES_95("frames_95", Kind.WINDOW, false, index -> letter(index), ""),
    /** Frames XP's Disk Defragmenter: the volumes and the two bars, before and after. */
    FRAMES_XP("frames_xp", Kind.WINDOW, false, index -> letter(index), ""),
    /** Frames 7's Disk Defragmenter: the schedule and the state of each disk. */
    FRAMES_7("frames_7", Kind.WINDOW, true, index -> letter(index), ""),
    /** Frames 10's Optimize Drives. */
    FRAMES_10("frames_10", Kind.WINDOW, true, index -> letter(index), ""),
    /** Frames 11's Optimize Drives, and Frames 12's after it. */
    FRAMES_11("frames_11", Kind.WINDOW, true, index -> letter(index), ""),
    /** fsck on Linux. */
    LINUX("linux", Kind.FSCK, false, index -> "sd" + (char) ('a' + index) + "1", "/dev/"),
    /** fsck on FreeBSD. */
    FREEBSD("freebsd", Kind.FSCK, false, index -> "ada" + index + "p1", "/dev/"),
    /** fsck on OpenBSD. */
    OPENBSD("openbsd", Kind.FSCK, false, index -> "wd" + index + "a", "/dev/"),
    /** fsck of FFS on NetBSD, which names its disks as OpenBSD does. */
    NETBSD("netbsd", Kind.FSCK, false, index -> "wd" + index + "a", "/dev/"),
    /** fsck on UNIX System V. */
    UNIX("unix", Kind.FSCK, false, index -> index + "s1", "/dev/dsk/"),
    /** fsck of UFS on Solarix, pointed at the raw slice of each disk by controller, target and slice. */
    SOLARIX("solarix", Kind.FSCK, false, index -> "c0t" + index + "d0s0", "/dev/rdsk/"),
    /** fsck of VxFS on PK-UX, each disk by its controller and target. */
    PK_UX("pk_ux", Kind.FSCK, false, index -> "c0t" + index + "d0", "/dev/dsk/"),
    /** Disk Utility's First Aid on Quince's systems, which prints what fsck_hfs says (computers/docs/design/quince.md). */
    QUINCE("quince", Kind.FSCK_QUINCE, false, index -> "disk" + index + "s2", "/dev/");

    private final String serializedName;
    private final Kind kind;
    private final boolean scheduled;
    private final IDriveName driveName;
    private final String devicePrefix;

    private static final StableNames<DefragLook> NAMES = StableNames.of(DefragLook.class);

    DefragLook(final String serializedName, final Kind kind, final boolean scheduled, final IDriveName driveName,
               final String devicePrefix) {
        this.serializedName = serializedName;
        this.kind = kind;
        this.scheduled = scheduled;
        this.driveName = driveName;
        this.devicePrefix = devicePrefix;
    }

    /** How a system of {@code platform} at {@code familyRank} in its family shows its Defrag. */
    public static DefragLook of(final Platform platform, final int familyRank) {
        return switch (platform) {
            case MC_DOS, MC_NET -> DOS;
            case FRAMES -> switch (familyRank) {
                case 1 -> FRAMES_95;
                case 2 -> FRAMES_XP;
                case 3 -> FRAMES_7;
                case 4 -> FRAMES_10;
                default -> FRAMES_11;
            };
            // Droidix's Linux kernel checks its ext4 as any Linux does.
            case LINUX, DROIDIX -> LINUX;
            case FREEBSD -> FREEBSD;
            case OPENBSD -> OPENBSD;
            case NETBSD -> NETBSD;
            // NonStop's open-systems side keeps a UFS tree and checks it as System V's.
            case UNIX, NONSTOP -> UNIX;
            case SOLARIX -> SOLARIX;
            case PK_UX -> PK_UX;
            case QUINCE -> QUINCE;
        };
    }

    /** The look called {@code name}; an unknown one is DEFRAG's. */
    public static DefragLook byName(final String name) {
        return NAMES.byName(name, DOS);
    }

    @Override
    public String serializedName() {
        return this.serializedName;
    }

    /** Whether it is a window on a Frames desktop. */
    public boolean window() {
        return this.kind == Kind.WINDOW;
    }

    /** Whether it is fsck at a Unix prompt. */
    public boolean fsck() {
        return this.kind == Kind.FSCK;
    }

    /** Whether it runs on a schedule of its own, as Frames 7, 10 and 11 do once a week. */
    public boolean scheduled() {
        return this.scheduled;
    }

    /**
     * What the system calls its {@code index}-th disk, the system disk first: a drive letter on MC-DOS and Frames, the
     * first partition's device on the Unix systems ({@code sdb1}, {@code ada1p1}, {@code wd1a}, {@code 1s1},
     * {@code c0t1d0s0}).
     */
    public String drive(final int index) {
        return this.driveName.of(index);
    }

    /** The device a Unix's fsck is pointed at for that disk, as its own tree names it. */
    public String device(final int index) {
        return device(drive(index));
    }

    /** The same of a disk by the name the system gives it, for one whose name says what kind of disk it is. */
    public String device(final String drive) {
        return this.devicePrefix + drive;
    }

    /** The same among the first {@code disks}, each by the name its place gives it. */
    public int diskNamed(final String name, final int disks) {
        return diskNamed(name, IntStream.range(0, disks).mapToObj(this::drive).toList());
    }

    /**
     * Which disk a name stands for, the way the system would read it ({@code C:}, {@code d}, {@code /dev/sdb1},
     * {@code ada1p1}, {@code /dev/dsk/1s1}); -1 when it names none of {@code drives}, the disks in their order.
     */
    public int diskNamed(final String name, final List<String> drives) {
        final String wanted = name == null ? "" : name.trim();
        for (int i = 0; i < drives.size(); i++) {
            final String drive = drives.get(i);
            if (wanted.equalsIgnoreCase(drive) || wanted.equalsIgnoreCase(device(drive))
                    || !fsck() && wanted.length() == 1 && Character.toUpperCase(wanted.charAt(0)) == drive.charAt(0)) {
                return i;
            }
        }
        return -1;
    }

    private static String letter(final int index) {
        return (char) ('C' + index) + ":";
    }

    /** What a look is: a program of its own, a Frames window, fsck at a Unix prompt, or Quince's First Aid. */
    private enum Kind {
        PROGRAM, WINDOW, FSCK, FSCK_QUINCE
    }

    /** How a look names a disk by its place, the system disk first. */
    @FunctionalInterface
    private interface IDriveName {
        String of(int index);
    }
}
