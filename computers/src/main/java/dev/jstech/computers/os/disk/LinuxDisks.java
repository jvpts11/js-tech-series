/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.disk;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The names a Linux gives a machine's disks (computers/docs/design/storage-devices.md): {@code sda}, {@code sdb} for
 * the ones on a cable, {@code nvme0n1}, {@code nvme1n1} for the ones on the bus, each kind counted by itself, in the
 * order of the machine's disks. A partition is the disk's name and its number, with a {@code p} between them after a
 * name that ends in a digit. Pure.
 *
 * @param names the machine's disks by those names, in their order
 */
public record LinuxDisks(List<String> names) {

    private static final String DEV = "/dev/";
    /* A disk's name, and the number of the partition named after it if one is. */
    private static final Pattern NAME = Pattern.compile("(sd[a-z])(\\d+)?|(nvme\\d+n\\d+)(?:p(\\d+))?");
    private static final int LETTERS = 26;

    public LinuxDisks {
        names = List.copyOf(names);
    }

    /** The names of disks told apart by whether each is an NVMe one, in the machine's order. */
    public static LinuxDisks of(final List<Boolean> nvme) {
        final List<String> names = new ArrayList<>();
        int cabled = 0;
        int onBus = 0;
        for (final boolean one : nvme) {
            names.add(one ? "nvme" + onBus++ + "n1" : cabled(cabled++));
        }
        return new LinuxDisks(names);
    }

    /** The {@code index}th disk on a cable, or a drive that is named as one: {@code sda} for the first. */
    public static String cabled(final int index) {
        return "sd" + (char) ('a' + Math.clamp(index, 0, LETTERS - 1));
    }

    /** Partition {@code number} of the disk of that name. */
    public static String partition(final String disk, final int number) {
        return disk + (!disk.isEmpty() && Character.isDigit(disk.charAt(disk.length() - 1)) ? "p" : "") + number;
    }

    /** The disk a device is, or is a partition of, with {@code /dev/} before it or not; empty for no disk's name. */
    public static String diskOf(final String device) {
        final Matcher name = NAME.matcher(bare(device));
        return !name.matches() ? "" : name.group(1) != null ? name.group(1) : name.group(3);
    }

    /** The number of the partition a device is; -1 for a whole disk and for no disk's name. */
    public static int numberOf(final String device) {
        final Matcher name = NAME.matcher(bare(device));
        if (!name.matches()) {
            return -1;
        }
        final String number = name.group(2) != null ? name.group(2) : name.group(4);
        // A number longer than any partition's is no partition of anything.
        return number == null || number.length() > 4 ? -1 : Integer.parseInt(number);
    }

    /** A device by its short name, {@code sda1} for {@code /dev/sda1}. */
    public static String bare(final String device) {
        return device.startsWith(DEV) ? device.substring(DEV.length()) : device;
    }

    /** The disk at {@code index}; past the last, the name the next one on a cable would have. */
    public String name(final int index) {
        return index >= 0 && index < this.names.size() ? this.names.get(index) : cabled(this.nextCabled());
    }

    /** The place of the disk a device names among the machine's, or -1 when it names none of them. */
    public int indexOf(final String device) {
        final String disk = diskOf(device);
        return disk.isEmpty() ? -1 : this.names.indexOf(disk);
    }

    /** How many of the machine's disks are on a cable, which is the number the next one takes. */
    public int nextCabled() {
        return (int) this.names.stream().filter(name -> name.startsWith("sd")).count();
    }
}
