/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.raid;

import dev.jstech.computers.machine.DiskTools;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.disk.DiskReport;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.ComputerSettings;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.jetbrains.annotations.Nullable;

/**
 * The md arrays a Linux machine keeps (computers/docs/design/storage.md), made, grown back and stopped with mdadm, and
 * shown with the disks they stand on as the machine has them now.
 */
@TextHolder
public final class MdArrays {

    private static final String KEY = "md.arrays";
    private static final int MOST = 4;

    private static final TextKey NO_MACHINE = TextKey.of("jsc.md.no_machine", "mdadm: no disks to work on.");
    private static final TextKey NEEDS_TWO = TextKey.of("jsc.md.needs_two",
            "mdadm: RAID 1 needs two disks: mdadm --create /dev/md0 --level=1 --raid-devices=2 /dev/sda /dev/sdb");
    private static final TextKey NO_DISK = TextKey.of("jsc.md.no_disk", "mdadm: cannot open %s: No such device");
    private static final TextKey EXISTS = TextKey.of("jsc.md.exists", "mdadm: %s already exists");
    private static final TextKey IN_USE = TextKey.of("jsc.md.in_use", "mdadm: %s is already in an array");
    private static final TextKey CREATED = TextKey.of("jsc.md.created", "mdadm: array /dev/%s started.");
    private static final TextKey NO_ARRAY = TextKey.of("jsc.md.no_array", "mdadm: no array %s");
    private static final TextKey ADDED = TextKey.of("jsc.md.added", "mdadm: added %s, rebuilding the copy");
    private static final TextKey NOT_DEGRADED = TextKey.of("jsc.md.not_degraded",
            "mdadm: /dev/%s has both its disks: no member to replace");
    private static final TextKey TOO_SMALL = TextKey.of("jsc.md.too_small", "mdadm: %s is too small for /dev/%s");
    private static final TextKey STOPPED = TextKey.of("jsc.md.stopped", "mdadm: stopped /dev/%s");
    private static final TextKey TOO_MANY = TextKey.of("jsc.md.too_many", "mdadm: at most %s arrays");

    private MdArrays() {
    }

    /** One disk of an array as it stands: its device, model and size, whether it is in sync, rebuilding or gone. */
    public record MemberView(String device, String model, long sizeMb, String status) {
    }

    /** An array as it stands now, with its disks. */
    public record View(String name, long sizeMb, MdArray.State state, int progress, long minutesLeft,
                       List<MemberView> members) {
    }

    /** What became of an mdadm command. */
    public record Result(boolean ok, Text message) {
    }

    /** The machine's arrays as they stand at {@code now}. */
    public static List<View> views(final IOsHost machine, final long now) {
        final DiskReport report = DiskTools.report(machine, null);
        final Map<Integer, DiskReport.Disk> bySlot = new HashMap<>();
        for (final DiskReport.Disk disk : report.disks()) {
            bySlot.put(disk.slot(), disk);
        }
        final List<View> out = new ArrayList<>();
        for (final MdArray array : arrays(machine)) {
            final MdArray.State state = array.state(bySlot.keySet(), now);
            final List<MemberView> members = new ArrayList<>();
            for (final int bay : array.members()) {
                final DiskReport.Disk disk = bySlot.get(bay);
                final String status = disk == null ? "gone" : state == MdArray.State.REBUILDING
                        && bay == array.rebuilding() ? "rebuilding" : "in_sync";
                members.add(new MemberView(disk == null ? "-" : MdArray.deviceName(disk.index()) + "1",
                        disk == null ? "" : disk.model(), disk == null ? 0L : disk.sizeMb(), status));
            }
            out.add(new View(array.name(), array.sizeMb(), state, array.progressPercent(now),
                    array.minutesLeft(now), members));
        }
        return out;
    }

    /** Makes the array {@code name} of the disks {@code devices} ("sda", "/dev/sdb"). */
    public static Result create(final IOsHost machine, final String name, final List<String> devices, final long now) {
        final ComputerSettings settings = settings(machine);
        if (settings == null) {
            return new Result(false, NO_MACHINE.text());
        }
        // An array here mirrors exactly two disks, as its detail says.
        if (devices.size() != 2) {
            return new Result(false, NEEDS_TWO.text());
        }
        final List<MdArray> all = arrays(machine);
        if (all.size() >= MOST) {
            return new Result(false, TOO_MANY.with(MOST));
        }
        final String array = bare(name);
        for (final MdArray other : all) {
            if (other.name().equals(array)) {
                return new Result(false, EXISTS.with(array));
            }
        }
        final DiskReport report = DiskTools.report(machine, null);
        final List<Integer> bays = new ArrayList<>();
        long size = Long.MAX_VALUE;
        for (final String device : devices) {
            final DiskReport.Disk disk = disk(report, device);
            if (disk == null) {
                return new Result(false, NO_DISK.with(device));
            }
            // The same disk twice, by two of its names, would be a mirror of one disk.
            if (inArray(all, disk.slot()) || bays.contains(disk.slot())) {
                return new Result(false, IN_USE.with(device));
            }
            bays.add(disk.slot());
            size = Math.min(size, disk.sizeMb());
        }
        all.add(new MdArray(array, bays, size, -1, 0L, now));
        save(machine, settings, all);
        return new Result(true, CREATED.with(array));
    }

    /** Adds the disk {@code device} to the array {@code name} in place of one gone; its copy rebuilds from now. */
    public static Result add(final IOsHost machine, final String name, final String device, final long now) {
        final ComputerSettings settings = settings(machine);
        final List<MdArray> all = arrays(machine);
        final MdArray array = find(all, bare(name));
        if (settings == null || array == null) {
            return new Result(false, NO_ARRAY.with(name));
        }
        final DiskReport report = DiskTools.report(machine, null);
        final DiskReport.Disk disk = disk(report, device);
        if (disk == null) {
            return new Result(false, NO_DISK.with(device));
        }
        if (inArray(all, disk.slot())) {
            return new Result(false, IN_USE.with(device));
        }
        final Set<Integer> present = new HashSet<>();
        for (final DiskReport.Disk d : report.disks()) {
            present.add(d.slot());
        }
        // A disk only takes the place of one gone, and has to hold the whole copy.
        if (present.containsAll(array.members())) {
            return new Result(false, NOT_DEGRADED.with(array.name()));
        }
        if (disk.sizeMb() < array.sizeMb()) {
            return new Result(false, TOO_SMALL.with(device, array.name()));
        }
        all.set(all.indexOf(array), array.adding(disk.slot(), present, now));
        save(machine, settings, all);
        return new Result(true, ADDED.with(device));
    }

    /** Stops the array {@code name}: its disks are free again, what they hold untouched. */
    public static Result stop(final IOsHost machine, final String name) {
        final ComputerSettings settings = settings(machine);
        final List<MdArray> all = arrays(machine);
        final MdArray array = find(all, bare(name));
        if (settings == null || array == null) {
            return new Result(false, NO_ARRAY.with(name));
        }
        all.remove(array);
        save(machine, settings, all);
        return new Result(true, STOPPED.with(array.name()));
    }

    private static List<MdArray> arrays(final IOsHost machine) {
        final ComputerSettings settings = settings(machine);
        final List<MdArray> out = new ArrayList<>();
        if (settings != null) {
            for (final String line : settings.lines(KEY)) {
                MdArray.parse(line).ifPresent(out::add);
            }
        }
        return out;
    }

    private static boolean inArray(final List<MdArray> all, final int bay) {
        for (final MdArray array : all) {
            if (array.members().contains(bay)) {
                return true;
            }
        }
        return false;
    }

    @Nullable
    private static MdArray find(final List<MdArray> all, final String name) {
        for (final MdArray array : all) {
            if (array.name().equals(name)) {
                return array;
            }
        }
        return null;
    }

    /* The disk a device name ("sda", "/dev/sdb1") is, the partition number left aside. */
    @Nullable
    private static DiskReport.Disk disk(final DiskReport report, final String device) {
        final String name = bare(device).replaceAll("\\d+$", "");
        for (final DiskReport.Disk disk : report.disks()) {
            if (MdArray.deviceName(disk.index()).equals(name)) {
                return disk;
            }
        }
        return null;
    }

    private static String bare(final String device) {
        return device.startsWith("/dev/") ? device.substring(5) : device;
    }

    private static void save(final IOsHost machine, final ComputerSettings settings, final List<MdArray> all) {
        final List<String> lines = new ArrayList<>();
        for (final MdArray array : all) {
            lines.add(array.serialised());
        }
        settings.setLines(KEY, lines);
        machine.setChanged();
    }

    @Nullable
    private static ComputerSettings settings(final IOsHost machine) {
        final ComputerConsoleState console = machine.console();
        return console == null ? null : console.settings();
    }
}
