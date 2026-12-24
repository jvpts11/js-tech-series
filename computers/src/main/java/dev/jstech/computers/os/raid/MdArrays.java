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
import dev.jstech.computers.os.disk.DiskPartitions;
import dev.jstech.computers.os.disk.DiskReport;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.ComputerSettings;
import dev.jstech.computers.storage.DataCompression;
import dev.jstech.computers.storage.DriveVolumes;
import dev.jstech.computers.storage.LocalStore;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.storage.StorageVolume;
import dev.jstech.computers.synthetic.SyntheticFlow;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * The md arrays a Linux machine keeps (computers/docs/design/storage.md), made, grown back and stopped with mdadm, and
 * shown with the disks they stand on as the machine has them now.
 *
 * <p>Each disk of an array carries the array's id, as a real one carries md's superblock, so a disk put in the bay of
 * one gone is a new disk to add rather than the old one back. The two count as one disk (see {@link MdMirrors}), so
 * what they keep is brought together on one of them as they are paired, and always fits on either. What a member that
 * leaves or dies kept is on the other one too: it is moved there, as far as there is room, and only what the other took
 * leaves the first, so no item is ever on both.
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
    private static final TextKey NO_ROOM = TextKey.of("jsc.md.no_room",
            "mdadm: what %s and %s hold does not fit on the smaller of them: free some of it first");
    private static final TextKey DAMAGED = TextKey.of("jsc.md.damaged",
            "mdadm: %s holds corrupted data, which no copy is made of: repair it first");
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

    /** What a disk keeps that its array has on another one too: how many of each, and how many of them synthetic. */
    public record Copied(Map<StorageKey, Long> items, Map<StorageKey, Long> synthetic) {

        /** A disk no array has a copy of. */
        public static final Copied NONE = new Copied(Map.of(), Map.of());

        public boolean isEmpty() {
            return items.isEmpty();
        }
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
            final Set<Integer> present = present(machine, array);
            final MdArray.State state = array.state(present, now);
            if (state == MdArray.State.CLEAN) {
                settle(machine, array);
            }
            final List<MemberView> members = new ArrayList<>();
            for (final int bay : array.members()) {
                final DiskReport.Disk disk = present.contains(bay) ? bySlot.get(bay) : null;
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
            if (inArray(machine, all, disk.slot()) || bays.contains(disk.slot())) {
                return new Result(false, IN_USE.with(device));
            }
            if (DriveVolumes.health(machine.diskInSlot(disk.slot())).dead()) {
                return new Result(false, NO_DISK.with(device));
            }
            bays.add(disk.slot());
            size = Math.min(size, disk.sizeMb());
        }
        final Text refused = together(machine.diskInSlot(bays.getFirst()), devices.getFirst(),
                machine.diskInSlot(bays.getLast()), devices.getLast());
        if (refused != null) {
            // What was moved before it was given up is on the machine's other disk, and has to be saved there.
            machine.storageChanged();
            return new Result(false, refused);
        }
        all.add(marking(machine, new MdArray(array, bays, size, -1, 0L, now)));
        save(machine, settings, all);
        machine.storageChanged();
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
        if (disk == null || DriveVolumes.health(machine.diskInSlot(disk.slot())).dead()) {
            return new Result(false, NO_DISK.with(device));
        }
        if (inArray(machine, all, disk.slot())) {
            return new Result(false, IN_USE.with(device));
        }
        final Set<Integer> present = present(machine, array);
        // A disk only takes the place of one gone, and has to hold the whole copy.
        if (present.containsAll(array.members())) {
            return new Result(false, NOT_DEGRADED.with(array.name()));
        }
        if (disk.sizeMb() < array.sizeMb()) {
            return new Result(false, TOO_SMALL.with(device, array.name()));
        }
        // With none of its disks left there is nothing to copy, and what the new one holds stays where it is.
        for (final int bay : present) {
            final DiskReport.Disk staying = report.disks().stream().filter(one -> one.slot() == bay).findFirst()
                    .orElse(null);
            final Text refused = together(machine.diskInSlot(bay),
                    staying == null ? array.name() : MdArray.deviceName(staying.index()),
                    machine.diskInSlot(disk.slot()), device);
            if (refused != null) {
                machine.storageChanged();
                return new Result(false, refused);
            }
        }
        all.set(all.indexOf(array), array.adding(disk.slot(), present, now));
        MdMirrors.mark(machine.diskInSlot(disk.slot()), array.id());
        save(machine, settings, all);
        machine.storageChanged();
        return new Result(true, ADDED.with(device));
    }

    /**
     * Stops the array {@code name}: its disks are free again, each with its own room. What the array kept stays on the
     * one it was on, once, and the other is empty.
     */
    public static Result stop(final IOsHost machine, final String name) {
        final ComputerSettings settings = settings(machine);
        final List<MdArray> all = arrays(machine);
        final MdArray array = find(all, bare(name));
        if (settings == null || array == null) {
            return new Result(false, NO_ARRAY.with(name));
        }
        all.remove(array);
        for (final int bay : array.members()) {
            if (array.id().equals(MdMirrors.arrayOf(machine.diskInSlot(bay)))) {
                MdMirrors.mark(machine.diskInSlot(bay), "");
            }
        }
        save(machine, settings, all);
        machine.storageChanged();
        return new Result(true, STOPPED.with(array.name()));
    }

    /**
     * {@code leaving}, a disk of {@code machine}, is about to come out of its bay for {@code coming}, empty for none.
     * When it is a member of one of the machine's arrays, the items it keeps go to the array's other disk, whose copy
     * the machine runs on with, and it is a member no more: put back, it is added as any new disk is.
     *
     * <p>Told of every disk that moves, so one that is in no array costs nothing. The same disk written back by the
     * system still carries its array's id, and is not leaving.
     */
    public static void diskLeaves(final IOsHost machine, final ItemStack leaving, final ItemStack coming) {
        final String id = MdMirrors.arrayOf(leaving);
        if (id.isEmpty() || id.equals(MdMirrors.arrayOf(coming)) || withId(machine, id) == null) {
            return;
        }
        final ItemStack other = copyOf(machine, leaving, id);
        if (!other.isEmpty()) {
            readOffTheCopy(leaving);
            moveItems(leaving, goingOnFrom(other));
        }
        MdMirrors.mark(leaving, "");
        machine.storageChanged();
    }

    /**
     * Everything {@code disk} keeps, sound and corrupted, when one of the machine's arrays has it on another disk too;
     * nothing for any other disk. Asked before what may kill the disk, for {@link #outlive} after it did.
     */
    public static Copied copied(final IOsHost machine, final ItemStack disk) {
        final String id = MdMirrors.arrayOf(disk);
        if (id.isEmpty() || copyOf(machine, disk, id).isEmpty()) {
            return Copied.NONE;
        }
        final Map<StorageKey, Long> held = new HashMap<>();
        final Map<StorageKey, Long> synthetic = new HashMap<>();
        for (final DiskPartitions.Volume volume : DiskPartitions.storeVolumes(List.of(disk))) {
            final StorageVolume store = DriveVolumes.peek(volume.stack());
            store.items().forEach((key, count) -> held.merge(key, count, Long::sum));
            store.corrupted().forEach((key, count) -> held.merge(key, count, Long::sum));
            store.syntheticItems().forEach((key, count) -> synthetic.merge(key, count, Long::sum));
        }
        return new Copied(held, synthetic);
    }

    /**
     * {@code died}, a disk of one of the machine's arrays, has died with {@code held} on it: the array goes on from its
     * other disk, which has them. Returns what found no room there, which is lost with the disk.
     */
    public static Map<StorageKey, Long> outlive(final IOsHost machine, final ItemStack died, final Copied held) {
        final String id = MdMirrors.arrayOf(died);
        final ItemStack other = id.isEmpty() ? ItemStack.EMPTY : copyOf(machine, died, id);
        if (other.isEmpty()) {
            return held.items();
        }
        final LocalStore rest = goingOnFrom(other);
        final Map<StorageKey, Long> lost = new HashMap<>();
        held.items().forEach((key, count) -> {
            final long kept = rest.insert(key, count);
            // They are the same items, not new ones from outside, so the synthetic ones among them stay synthetic.
            SyntheticFlow.taken(key, kept, Math.min(kept, held.synthetic().getOrDefault(key, 0L)));
            if (kept < count) {
                lost.put(key, count - kept);
            }
        });
        machine.storageChanged();
        return lost;
    }

    /* The arrays of the machine; one kept from before its disks carried its id gives them one now. */
    private static List<MdArray> arrays(final IOsHost machine) {
        final ComputerSettings settings = settings(machine);
        final List<MdArray> out = new ArrayList<>();
        if (settings == null) {
            return out;
        }
        boolean marked = false;
        for (final String line : settings.lines(KEY)) {
            final MdArray array = MdArray.parse(line).orElse(null);
            if (array != null) {
                marked |= array.id().isEmpty();
                out.add(array.id().isEmpty() ? marking(machine, array) : array);
            }
        }
        if (marked) {
            save(machine, settings, out);
        }
        return out;
    }

    /* {@code array} with an id of its own, which the disks in its bays carry from now on. */
    private static MdArray marking(final IOsHost machine, final MdArray array) {
        final MdArray known = array.known(UUID.randomUUID().toString());
        for (final int bay : known.members()) {
            final ItemStack disk = machine.diskInSlot(bay);
            if (DriveVolumes.isDisk(disk)) {
                MdMirrors.mark(disk, known.id());
            }
        }
        return known;
    }

    /* The bays of {@code array} that hold a disk of its own, alive. */
    private static Set<Integer> present(final IOsHost machine, final MdArray array) {
        final Set<Integer> in = new HashSet<>();
        for (final int bay : array.members()) {
            final ItemStack disk = machine.diskInSlot(bay);
            if (array.id().equals(MdMirrors.arrayOf(disk)) && !DriveVolumes.health(disk).dead()) {
                in.add(bay);
            }
        }
        return in;
    }

    private static boolean inArray(final IOsHost machine, final List<MdArray> all, final int bay) {
        for (final MdArray array : all) {
            if (array.members().contains(bay) && present(machine, array).contains(bay)) {
                return true;
            }
        }
        return false;
    }

    @Nullable
    private static MdArray withId(final IOsHost machine, final String id) {
        for (final MdArray array : arrays(machine)) {
            if (array.id().equals(id)) {
                return array;
            }
        }
        return null;
    }

    /* The other disk of the array {@code id}, holding the whole copy; empty when it is gone, dead or not rebuilt. */
    private static ItemStack copyOf(final IOsHost machine, final ItemStack disk, final String id) {
        final MdArray array = withId(machine, id);
        if (array == null) {
            return ItemStack.EMPTY;
        }
        final BlockEntity block = machine.block();
        final long now = block == null || block.getLevel() == null ? 0L : block.getLevel().getGameTime();
        for (final int bay : present(machine, array)) {
            final ItemStack other = machine.diskInSlot(bay);
            if (other != disk && array.inSync(bay, now)) {
                return other;
            }
        }
        return ItemStack.EMPTY;
    }

    /*
     * Brings what two disks about to be mirrored keep together on the first, as the mirror keeps it once, and has them
     * publish the same share of it. A second one that holds alone keeps what it has: it is the first that is the copy
     * then. Why it cannot be done otherwise, or null once it is.
     */
    @Nullable
    private static Text together(final ItemStack first, final String firstName, final ItemStack second,
                                 final String secondName) {
        final List<DiskPartitions.Volume> onFirst = DiskPartitions.storeVolumes(List.of(first));
        final List<DiskPartitions.Volume> onSecond = DiskPartitions.storeVolumes(List.of(second));
        final long firstHeld = MdMirrors.held(onFirst, first);
        final long secondHeld = MdMirrors.held(onSecond, second);
        final long room = Math.min(MdMirrors.capacity(onFirst, first), MdMirrors.capacity(onSecond, second))
                * StorageKey.MB_EQ_PER_ITEM;
        // A disk with no partition that holds data has no room for a copy of anything.
        if (room <= 0L || firstHeld + secondHeld > room) {
            return NO_ROOM.with(firstName, secondName);
        }
        if (firstHeld > 0L && secondHeld > 0L) {
            for (final DiskPartitions.Volume volume : onSecond) {
                if (!DriveVolumes.peek(volume.stack()).corrupted().isEmpty()) {
                    return DAMAGED.with(secondName);
                }
            }
            moveItems(second, new LocalStore(List.of(first), () -> { }));
            // On a disk cut into partitions the last of it may fit in the room of all of them and in none alone.
            if (held(second) > 0L) {
                return NO_ROOM.with(firstName, secondName);
            }
        }
        if (firstHeld <= 0L && secondHeld > 0L) {
            sameShare(second, first);
        } else {
            sameShare(first, second);
        }
        return null;
    }

    /*
     * A mirror made when each of its disks still counted for itself keeps some of its items on each: they come together
     * once the smaller of the two has room for them all, and until then both go on counting, so nothing is lost sight
     * of. A mirror whose items are together is left as it is.
     */
    private static void settle(final IOsHost machine, final MdArray array) {
        if (array.members().size() != 2) {
            return;
        }
        final ItemStack first = machine.diskInSlot(array.members().getFirst());
        final ItemStack second = machine.diskInSlot(array.members().getLast());
        final long apart = held(second);
        if (apart > 0L && held(first) > 0L) {
            together(first, "", second, "");
            if (held(second) != apart) {
                machine.storageChanged();
            }
        }
    }

    /* What the disk keeps, in data weight, over all its volumes. */
    private static long held(final ItemStack disk) {
        return MdMirrors.held(DiskPartitions.storeVolumes(List.of(disk)), disk);
    }

    /* The network reads as much of the disk {@code to} as of {@code from}: they are two copies of the same things. */
    private static void sameShare(final ItemStack from, final ItemStack to) {
        final List<DiskPartitions.Volume> volumes = DiskPartitions.storeVolumes(List.of(from));
        if (volumes.isEmpty()) {
            return;
        }
        final int permille = DriveVolumes.publicPermille(volumes.getFirst().stack());
        for (final DiskPartitions.Volume volume : DiskPartitions.storeVolumes(List.of(to))) {
            if (DriveVolumes.publicPermille(volume.stack()) != permille) {
                DriveVolumes.setPublicPermille(volume.stack(), permille);
                volume.commit();
            }
        }
    }

    /*
     * The disk a mirror goes on from once the other one is gone. An empty one takes what the other kept packed as tight
     * as a compressor may have packed it there: at its plain room the last of it would find no place.
     */
    private static LocalStore goingOnFrom(final ItemStack other) {
        return new LocalStore(List.of(other), () -> { }, false,
                held(other) <= 0L ? DataCompression.ROOM_PERCENT : LocalStore.PLAIN_ROOM);
    }

    /* What is corrupted on {@code from}, a disk of a mirror, is good again: the other one has a sound copy of it. */
    private static void readOffTheCopy(final ItemStack from) {
        for (final DiskPartitions.Volume volume : DiskPartitions.storeVolumes(List.of(from))) {
            final StorageVolume held = DriveVolumes.peek(volume.stack());
            if (!held.corrupted().isEmpty()) {
                Map.copyOf(held.corrupted()).forEach(held::recover);
                DriveVolumes.refreshUsage(volume.stack(), held);
                volume.commit();
            }
        }
    }

    /* Moves what {@code from} keeps to {@code to}, no more than it takes. */
    private static void moveItems(final ItemStack from, final LocalStore to) {
        final LocalStore source = new LocalStore(List.of(from), () -> { });
        source.view().forEach((key, count) -> source.extract(key, to.insert(key, count)));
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
