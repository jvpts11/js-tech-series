/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.install;

import dev.jstech.computers.os.disk.LinuxDisks;
import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.computers.program.install.voice.DiskVoices;
import dev.jstech.computers.program.install.voice.Ext4Figures;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.jetbrains.annotations.Nullable;

/**
 * The disks of a machine being installed by hand: how they are partitioned, what has a filesystem on it, and
 * what is mounted where.
 *
 * <p>Everything here is refused in the order a real machine refuses it. A disk somebody partitioned is not
 * written over whole, the partition the firmware reads is not given the wrong filesystem, nothing is mounted
 * that has not been made, and the place the bootloader goes hangs inside the new system, so it is mounted
 * after the root is and under it.
 */
@TextHolder
final class LiveDisks {

    /**
     * How each disk is partitioned. A disk with no partition is a disk nobody has partitioned, which a machine of the
     * older firmware can still be installed onto whole.
     */
    private final LiveTables tables = new LiveTables();

    /** The places of the running medium bound into the new system before stepping into it. */
    private final Set<String> binds = new LinkedHashSet<>();

    /**
     * Whether all of the medium's places have been bound into this new system at some time: what was built with them
     * there stays built once they are unmounted, as they are before the machine is restarted.
     */
    private boolean wasBoundIn;

    /** Where the new system's disk is mounted, which is this distribution's own choice of place. */
    private final String root;

    /** The system being put together on the disks. */
    private final INewSystem system;

    /** The devices given a filesystem a system can go on, in the order they were given one. */
    private final Set<String> filesystems = new LinkedHashSet<>();

    /**
     * The device the new system goes on, a whole disk or one partition of it: the one mounted at the root, the one a
     * base system is laid out on, mounted or not, and with neither the last given a filesystem. Empty until one is.
     */
    private String device = "";
    private boolean mounted;

    /** The names given to the filesystems made in this session, by the device each is on. */
    private final Map<String, String> labels = new LinkedHashMap<>();

    /**
     * The folders of the new system that are on a partition of their own ({@code /home}), each with the device mounted
     * there, in the order they were mounted.
     */
    private final Map<String, String> folders = new LinkedHashMap<>();

    /** The partition made ready to hold a bootloader, and where it is mounted; empty when none is. */
    private String espDevice = "";
    private boolean espFormatted;
    private String espMount = "";

    /** The filesystem a system is put on, by the name the tools have for it. */
    private static final String EXT4 = "ext4";

    /** The driver number every disk of this kind answers to, which a device listing prints first. */
    private static final int SCSI_DISK = 8;
    /** The same for the ones on the bus. */
    private static final int NVME_DISK = 259;

    /** How many device numbers one disk takes up, which is what leaves room for its partitions. */
    private static final int MINORS_PER_DISK = 16;

    /** How long a mechanical disk takes to have a filesystem made on it, in ticks; a faster one takes less. */
    private static final int FORMAT_TICKS = 140;

    /** The filesystem types that are the medium's own places rather than a device, which a mount only binds in. */
    private static final Set<String> VIRTUAL_TYPES = Set.of("proc", "sysfs", "devtmpfs", "devpts", "tmpfs", "efivarfs");

    /** The medium's own places a new system is built with, each bound to the same place under its root. */
    private static final List<String> OWN_PLACES = List.of("/proc", "/sys", "/dev", "/run");

    /** Where a partition is found by the name of its filesystem. */
    private static final String BY_LABEL = "/dev/disk/by-label/";

    /** The folders of a system that may be on a partition of their own. */
    static final List<String> OWN_FOLDERS = List.of("/home", "/boot", "/var", "/srv");

    /** What is mounted inside one of those, and comes along when it is bound whole. */
    private static final List<String> MOUNTED_INSIDE = List.of("/dev/pts", "/dev/shm", "/dev/mqueue",
            "/dev/hugepages", "/sys/fs/cgroup", "/sys/kernel/security", "/sys/firmware/efi/efivars");

    private static final TextKey EXT4_USAGE = TextKey.of("jsc.install.live_disks.ext4_usage",
            "Usage: mkfs.ext4 /dev/<device>");
    private static final TextKey NO_DEVICE_SIZE = TextKey.of("jsc.install.live_disks.no_device_size",
            "mke2fs: No such file or directory while trying to determine filesystem size");
    private static final TextKey IS_ESP = TextKey.of("jsc.install.live_disks.is_esp",
            "mke2fs: %s is the EFI System partition.");
    private static final TextKey IS_ESP_HINT = TextKey.of("jsc.install.live_disks.is_esp_hint",
            "       (that one holds the bootloader: mkfs.fat -F 32 /dev/%s)");
    private static final TextKey EXT4_MOUNTED = TextKey.of("jsc.install.live_disks.ext4_mounted",
            "/dev/%s is mounted; will not make a filesystem here!");
    private static final TextKey HAS_TABLE = TextKey.of("jsc.install.live_disks.has_table",
            "/dev/%s contains a gpt partition table.");
    private static final TextKey USE_A_PARTITION = TextKey.of("jsc.install.live_disks.use_a_partition",
            "mke2fs: will not make a filesystem here; use one of its partitions.");
    private static final TextKey FAT_USAGE = TextKey.of("jsc.install.live_disks.fat_usage",
            "Usage: mkfs.fat -F 32 /dev/<partition>");
    private static final TextKey FAT_CANNOT_OPEN = TextKey.of("jsc.install.live_disks.fat_cannot_open",
            "mkfs.fat: unable to open %s: No such file or directory");
    private static final TextKey NOT_ESP = TextKey.of("jsc.install.live_disks.not_esp",
            "mkfs.fat: %s is not an EFI System partition.");
    private static final TextKey NOT_ESP_HINT = TextKey.of("jsc.install.live_disks.not_esp_hint",
            "       (set its type first: fdisk, then t)");
    private static final TextKey FAT_MOUNTED = TextKey.of("jsc.install.live_disks.fat_mounted",
            "mkfs.fat: /dev/%s contains a mounted filesystem.");
    private static final TextKey MOUNT_BAD_USAGE = TextKey.of("jsc.install.live_disks.mount_bad_usage",
            "mount: bad usage");
    private static final TextKey MOUNT_TRY = TextKey.of("jsc.install.live_disks.mount_try",
            "Try 'mount /dev/<device> %s'.");
    private static final TextKey MOUNT_UNKNOWN_OPTION = TextKey.of("jsc.install.live_disks.mount_unknown_option",
            "mount: unrecognized option '%s'");
    private static final TextKey MOUNT_HELP = TextKey.of("jsc.install.live_disks.mount_help",
            "Try 'mount --help' for more information.");
    private static final TextKey NO_MOUNT_POINT = TextKey.of("jsc.install.live_disks.no_mount_point",
            "mount: %s: mount point does not exist.");
    private static final TextKey ROOT_FIRST = TextKey.of("jsc.install.live_disks.root_first",
            "       (mount the root first: mount /dev/<partition> %s)");
    private static final TextKey ESP_WRONG_FS = TextKey.of("jsc.install.live_disks.esp_wrong_fs",
            "mount: %s: wrong fs type on /dev/%s.");
    private static final TextKey ESP_FORMAT_FIRST = TextKey.of("jsc.install.live_disks.esp_format_first",
            "       (make it first: mkfs.fat -F 32 /dev/%s)");
    private static final TextKey WRONG_FS = TextKey.of("jsc.install.live_disks.wrong_fs",
            "mount: %s: wrong fs type, bad option, bad superblock on /dev/%s.");
    private static final TextKey FORMAT_FIRST = TextKey.of("jsc.install.live_disks.format_first",
            "       (format it first: mkfs.ext4 /dev/%s)");
    private static final TextKey MOUNT_BUSY = TextKey.of("jsc.install.live_disks.mount_busy",
            "mount: %s: /dev/%s already mounted or mount point busy.");
    private static final TextKey OTHER_ROOT = TextKey.of("jsc.install.live_disks.other_root",
            "mount: %s: the new system is on /dev/%s, not on /dev/%s.");
    private static final TextKey OTHER_ROOT_HINT = TextKey.of("jsc.install.live_disks.other_root_hint",
            "       (mount that one, or format it to start over: mkfs.ext4 /dev/%s)");
    private static final TextKey UMOUNT_BAD_USAGE = TextKey.of("jsc.install.live_disks.umount_bad_usage",
            "umount: bad usage");
    private static final TextKey UMOUNT_UNKNOWN_OPTION = TextKey.of("jsc.install.live_disks.umount_unknown_option",
            "umount: unrecognized option '%s'");
    private static final TextKey UMOUNT_HELP = TextKey.of("jsc.install.live_disks.umount_help",
            "Try 'umount --help' for more information.");
    private static final TextKey NOT_MOUNTED = TextKey.of("jsc.install.live_disks.not_mounted",
            "umount: %s: not mounted.");
    private static final TextKey NO_PLACE = TextKey.of("jsc.install.live_disks.no_place",
            "umount: %s: no mount point specified.");
    private static final TextKey TARGET_BUSY = TextKey.of("jsc.install.live_disks.target_busy",
            "umount: %s: target is busy.");

    /** The disks of a machine nothing has been laid out on yet, the new system's to be mounted at {@code root}. */
    LiveDisks(final String root) {
        this(root, () -> false);
    }

    /** The same, for a system that may be laid out on one of them already. */
    LiveDisks(final String root, final INewSystem system) {
        this.root = root;
        this.system = system;
    }

    /** The system being put together, as far as what is done to a disk matters to it. */
    interface INewSystem {

        /** Whether its base is laid out over its root, which nothing else is then mounted over. */
        boolean laidOut();

        /** The filesystem its base was on was made again, so nothing of it is left. */
        default void rootGone() {
        }

        /** The partition its bootloader was in was made again, so there is no bootloader. */
        default void bootloaderGone() {
        }
    }

    /**
     * A partition written onto a disk.
     *
     * @param number where it sits on the disk, so {@code sda1} is number one
     * @param sizeMb how big it was asked to be, or 0 for one that took whatever was left
     * @param esp    whether it is the partition the firmware looks in for a bootloader
     * @param kind   the row of the table of partition types it is, by the name the tools have for it
     * @param fs     the file system that was on it when the medium started, as the tools name it, or empty
     * @param label  what that file system's volume is called, or empty
     * @param startMb how far into the disk it starts, or {@link #AFTER_THE_LAST} for one that follows the one before it
     */
    record Partition(int number, int sizeMb, boolean esp, String kind, String fs, String label, long startMb) {

        /** Where a partition starts that nobody said: right after the one before it. */
        static final long AFTER_THE_LAST = -1L;

        Partition(final int number, final int sizeMb, final boolean esp, final String kind, final String fs,
                  final String label) {
            this(number, sizeMb, esp, kind, fs, label, AFTER_THE_LAST);
        }

        /** A partition made in this session, with nothing on it. */
        Partition(final int number, final int sizeMb, final boolean esp) {
            this(number, sizeMb, esp, kindOf(esp), "", "");
        }

        /** The same partition as the other of the two kinds the editor gives, what is on it staying. */
        Partition as(final boolean firmwares) {
            return new Partition(this.number, this.sizeMb, firmwares, kindOf(firmwares), this.fs, this.label,
                    this.startMb);
        }

        /** The same partition, starting there. */
        Partition from(final long start) {
            return new Partition(this.number, this.sizeMb, this.esp, this.kind, this.fs, this.label, start);
        }

        /** The device name of this partition on that disk. */
        String on(final String disk) {
            return LinuxDisks.partition(disk, this.number);
        }

        /**
         * What a partition table calls it: the name of a row of the table of partition types, which the editor
         * prints the way it prints the rest of the table, as data.
         */
        Text type() {
            return Text.literal(this.kind);
        }

        private static String kindOf(final boolean esp) {
            return esp ? "EFI System" : "Linux filesystem";
        }
    }

    String rootDevice() {
        return this.device;
    }

    boolean mounted() {
        return this.mounted;
    }

    /** Where the partition the firmware reads is mounted, empty when it is not. */
    String espMount() {
        return this.espMount;
    }

    String espDevice() {
        return this.espDevice;
    }

    /** Whether all four of the medium's own places have been bound into the new system, there still or not. */
    boolean boundIn() {
        return this.wasBoundIn;
    }

    /** Whether something on that disk is mounted, which the partition editor warns of. */
    boolean inUse(final String disk) {
        return this.mounted && diskOf(this.device).equals(disk)
                || !this.espMount.isEmpty() && diskOf(this.espDevice).equals(disk);
    }

    /** Reads what is on the machine's disks already, as they are now. */
    void see(final LiveInstallState.Env env) {
        this.tables.see(env.devices());
    }

    /** The disk the new system goes on, by its name ({@code sda}, {@code nvme0n1}), or empty when none is chosen. */
    String targetDisk() {
        return diskOf(this.device);
    }

    /** The identifier of the filesystem the new system is on, which is what names it everywhere. */
    String rootUuid(final LiveInstallState.Env env) {
        return Ext4Figures.uuid(this.device, sizeOf(this.device, env));
    }

    /** The serial of the filesystem the firmware reads, which is all that kind of filesystem has. */
    String espSerial(final LiveInstallState.Env env) {
        return Ext4Figures.serial(this.espDevice, sizeOf(this.espDevice, env));
    }

    /** The partitions of that disk: those written in this session, or those it had before it. */
    List<Partition> table(final String disk) {
        return this.tables.of(disk);
    }

    /** Whether that disk had a table written on it in this session, with partitions or still without. */
    boolean labelled(final String disk) {
        return this.tables.writtenOn(disk);
    }

    /** The label of the table on that disk, {@code gpt} or {@code dos}, and empty when it has none. */
    String label(final String disk) {
        return this.tables.label(disk);
    }

    /**
     * What writing a new table on that disk would wipe, by the name the tools have for it: the table it has, or the
     * filesystem made over all of it. Empty for a disk with neither.
     */
    String signature(final String disk) {
        final String label = this.tables.label(disk);
        return label.isEmpty() && this.filesystems.contains(disk) ? EXT4 : label;
    }

    /** Writes the table onto the disk, and the label with it when {@code gpt}, though it holds no partition yet. */
    void writeTable(final String disk, final List<Partition> table, final boolean gpt) {
        this.tables.write(disk, table, gpt);
    }

    /** The folders of the new system on a partition of their own, each with its device. */
    Map<String, String> folders() {
        return Collections.unmodifiableMap(this.folders);
    }

    /** The name of the filesystem on that device: the one given here, or the one it was found with. */
    String labelOf(final String dev) {
        final Partition part = this.tables.named(dev);
        return this.labels.getOrDefault(dev, part == null ? "" : part.label());
    }

    /** The path that device is best named by: its filesystem's name, where somebody gave it one, or its own. */
    String pathOf(final String dev) {
        return this.labels.getOrDefault(dev, "").isEmpty() ? "/dev/" + dev : BY_LABEL + this.labels.get(dev);
    }

    /** The partitions of that disk with where each starts and how big it is told, the last taking what is left. */
    List<Partition> placed(final String disk, final long diskMb) {
        final List<Partition> out = new ArrayList<>();
        long at = 0L;
        for (final Partition part : this.table(disk)) {
            final long start = part.startMb() >= 0L ? part.startMb() : at;
            final long size = part.sizeMb() > 0 ? part.sizeMb() : Math.max(0L, diskMb - start);
            out.add(new Partition(part.number(), (int) Math.min(Integer.MAX_VALUE, size), part.esp(), part.kind(),
                    part.fs(), part.label(), start));
            at = start + size;
        }
        return out;
    }

    /** Whether a filesystem was made on that device in this session. */
    boolean made(final String dev) {
        return this.filesystems.contains(dev) || this.espFormatted && dev.equals(this.espDevice);
    }

    /** The device that names: by its own path, or by the name of its filesystem; what was typed when none answers. */
    String named(final String arg) {
        if (!arg.startsWith(BY_LABEL)) {
            return deviceName(arg);
        }
        final String label = arg.substring(BY_LABEL.length());
        for (final Map.Entry<String, String> each : this.labels.entrySet()) {
            if (each.getValue().equals(label)) {
                return each.getKey();
            }
        }
        return arg;
    }

    /** Makes the filesystem the new system goes on, which takes the disk a while. */
    LiveTurn mkfsExt4(final List<String> words, final LiveInstallState.Env env) {
        final String label = after(words, "-L");
        final String arg = operand(words, List.of("-L", "-t", "-b", "-m", "-O", "-E"));
        final String dev = deviceName(arg);
        if (dev.isEmpty()) {
            return LiveTurn.refused(EXT4_USAGE.text());
        }
        final Partition part = this.tables.named(dev);
        if (part == null && !env.has(dev)) {
            return LiveTurn.refused(NO_DEVICE_SIZE.text());
        }
        if (part != null && part.esp()) {
            return LiveTurn.refused(IS_ESP.with(dev), IS_ESP_HINT.with(dev));
        }
        // The real tool will not make a filesystem under a system that is mounted and in use.
        if (this.mounted && dev.equals(this.device)) {
            return LiveTurn.refused(EXT4_MOUNTED.with(dev));
        }
        /*
         * A disk somebody partitioned is not a disk to write a filesystem straight onto: the real tool refuses
         * rather than quietly wiping the table somebody just made. A label written with no partitions on it yet
         * is a table all the same.
         */
        if (part == null && this.labelled(dev)) {
            return LiveTurn.refused(HAS_TABLE.with(dev), USE_A_PARTITION.text());
        }
        final long sizeMb = this.sizeOf(dev, env);
        return LiveTurn.running(DiskVoices.mke2fs(dev, sizeMb, sizeMb, formatTicks(dev, env), () -> {
            this.filesystems.add(dev);
            this.label(dev, label);
            if (part == null) {
                // Made over the whole disk, over the table it had too, whose partitions are gone with it.
                this.tables.write(dev, List.of(), false);
            }
            // A second filesystem made while the root is mounted leaves the root where it is.
            if (this.mounted) {
                return;
            }
            if (this.system.laidOut() && dev.equals(this.device)) {
                this.wasBoundIn = false;
                this.system.rootGone();
            }
            // And one made beside a base laid out on a disk that is not mounted now leaves that base its disk.
            if (!this.system.laidOut()) {
                this.device = dev;
            }
        }));
    }

    /** Makes the filesystem the firmware reads a bootloader out of, which only the modern one needs. */
    LiveTurn mkfsFat(final List<String> words, final LiveInstallState.Env env) {
        final String label = after(words, "-n");
        final String arg = operand(words, List.of("-n", "-F", "-S", "-s"));
        final String dev = deviceName(arg);
        if (dev.isEmpty()) {
            return LiveTurn.refused(FAT_USAGE.text());
        }
        final Partition part = this.tables.named(dev);
        if (part == null) {
            return LiveTurn.refused(FAT_CANNOT_OPEN.with(dev));
        }
        if (!part.esp()) {
            return LiveTurn.refused(NOT_ESP.with(dev), NOT_ESP_HINT.text());
        }
        if (!this.espMount.isEmpty() && dev.equals(this.espDevice)) {
            return LiveTurn.refused(FAT_MOUNTED.with(dev));
        }
        return LiveTurn.running(DiskVoices.mkfsFat(Math.max(8, formatTicks(dev, env) / 8), () -> {
            if (env.uefi() && dev.equals(this.espDevice)) {
                this.system.bootloaderGone();
            }
            this.espDevice = dev;
            this.espFormatted = true;
            this.label(dev, label);
            this.espMount = "";
        }));
    }

    /**
     * Mounts something, without a word when it works, which is how the real one says yes.
     *
     * <p>The flags that bind the running medium's own places into the new system are taken as they are and
     * remembered; the one that makes the mount point first is taken too, since the handbooks use it.
     */
    LiveTurn mount(final String[] parts, final LiveFiles files) {
        final List<String> words = new ArrayList<>();
        boolean binding = false;
        for (int i = 1; i < parts.length; i++) {
            final String word = parts[i];
            if (word.equals("--rbind") || word.equals("--bind") || word.startsWith("--make-")) {
                binding = true;
            } else if (word.equals("-t") || word.equals("--types")) {
                // The type is the flag's own argument, not a device; only a virtual one makes the mount a bind.
                final String type = i + 1 < parts.length ? parts[++i] : "";
                binding |= VIRTUAL_TYPES.contains(type);
            } else if (word.equals("-o") || word.equals("--options")) {
                // Mount options such as rw or noatime are the flag's argument too, and never a device or a point.
                i++;
            } else if (word.startsWith("--") && !word.equals("--mkdir")) {
                // An option it does not know, such as --rbind/sys run into its path, is refused, as the real one does.
                return LiveTurn.refused(MOUNT_UNKNOWN_OPTION.with(word), MOUNT_HELP.text());
            } else if (!word.startsWith("-")) {
                words.add(word);
            }
        }
        if (binding) {
            return this.bind(words);
        }
        if (words.size() < 2) {
            return LiveTurn.refused(MOUNT_BAD_USAGE.text(), MOUNT_TRY.with(this.root));
        }
        final String dev = this.named(words.get(0));
        final String point = words.get(1);
        /*
         * The three places the firmware's partition is mounted in practice; /boot/efi is also where grub-install
         * looks when it is not told.
         */
        final String folder = point.startsWith(this.root + "/") ? point.substring(this.root.length()) : "";
        if (this.mounted && OWN_FOLDERS.contains(folder) && this.filesystems.contains(dev)
                && !dev.equals(this.device)) {
            this.folders.put(folder, dev);
            files.makeDir(point);
            return LiveTurn.silent();
        }
        if (point.equals(this.root + "/boot") || point.equals(this.root + "/boot/efi")
                || point.equals(this.root + "/efi")) {
            if (!this.mounted) {
                return LiveTurn.refused(NO_MOUNT_POINT.with(point), ROOT_FIRST.with(this.root));
            }
            if (!this.espFormatted || !dev.equals(this.espDevice)) {
                return LiveTurn.refused(ESP_WRONG_FS.with(point, dev), ESP_FORMAT_FIRST.with(dev));
            }
            this.espMount = point;
            files.makeDir(point);
            return LiveTurn.silent();
        }
        if (!point.equals(this.root)) {
            return LiveTurn.refused(NO_MOUNT_POINT.with(point));
        }
        if (!this.filesystems.contains(dev)) {
            return LiveTurn.refused(WRONG_FS.with(this.root, dev), FORMAT_FIRST.with(dev));
        }
        if (!dev.equals(this.device)) {
            if (this.system.laidOut()) {
                return this.mounted ? LiveTurn.refused(MOUNT_BUSY.with(this.root, dev))
                        : LiveTurn.refused(OTHER_ROOT.with(this.root, this.device, dev),
                                OTHER_ROOT_HINT.with(this.device));
            }
            // Another disk over a root nothing is on yet: what hung inside the first one is under it now.
            this.espMount = "";
            this.folders.clear();
            this.binds.clear();
            this.wasBoundIn = false;
        }
        this.device = dev;
        this.mounted = true;
        return LiveTurn.silent();
    }

    /**
     * Unmounts what is named, by the place it is on or by its device, without a word for each it does: the way back
     * from a mount made in the wrong place, and what the handbooks end with before the restart.
     *
     * <p>What was built on a disk stays on it. A root goes on being the one the new system is on, and is mounted
     * again by naming it again.
     */
    LiveTurn umount(final String[] parts, final LiveFiles files) {
        boolean recursive = false;
        boolean lazy = false;
        final List<String> targets = new ArrayList<>();
        for (int i = 1; i < parts.length; i++) {
            final String word = parts[i];
            if (word.equals("--recursive")) {
                recursive = true;
            } else if (word.equals("--lazy")) {
                lazy = true;
            } else if (word.startsWith("--") && !word.equals("--force")) {
                return LiveTurn.refused(UMOUNT_UNKNOWN_OPTION.with(word), UMOUNT_HELP.text());
            } else if (word.startsWith("-") && !word.startsWith("--")) {
                recursive |= word.indexOf('R') > 0;
                lazy |= word.indexOf('l') > 0;
            } else if (!word.startsWith("-")) {
                targets.add(word);
            }
        }
        if (targets.isEmpty()) {
            return LiveTurn.refused(UMOUNT_BAD_USAGE.text(), UMOUNT_HELP.text());
        }
        final List<Text> refused = new ArrayList<>();
        for (final String target : targets) {
            final TextKey why = this.unmounted(target, recursive, lazy, files);
            if (why != null) {
                refused.add(why.with(target));
            }
        }
        return refused.isEmpty() ? LiveTurn.silent() : LiveTurn.refused(refused.toArray(Text[]::new));
    }

    /** Lists the machine's block devices in the real tool's seven columns, the live medium among them. */
    LiveTurn lsblk(final LiveInstallState.Env env, final long mediumMb, final String mediumMount) {
        final List<CliLine> out = new ArrayList<>();
        out.add(DiskVoices.lsblkHeader());
        out.add(DiskVoices.lsblkRow("loop0", 7, 0, false, mediumMb, true, "loop", mediumMount));
        int index = 0;
        for (final LiveInstallState.Device disk : env.devices()) {
            final int major = disk.name().startsWith("nvme") ? NVME_DISK : SCSI_DISK;
            out.add(DiskVoices.lsblkRow(disk.name(), major, index * MINORS_PER_DISK, false, disk.sizeMb(),
                    false, "disk", this.mountOf(disk.name())));
            final List<Partition> parts = this.table(disk.name());
            for (int i = 0; i < parts.size(); i++) {
                final Partition part = parts.get(i);
                final String name = part.on(disk.name());
                /* The plain branch drawing, which is what the real tool falls back to on a plain terminal. */
                out.add(DiskVoices.lsblkRow((i == parts.size() - 1 ? "`-" : "|-") + name, major,
                        index * MINORS_PER_DISK + part.number(), false, this.sizeOf(name, env), false, "part",
                        this.mountOf(name)));
            }
            index++;
        }
        return LiveTurn.said(out);
    }

    /** Names the filesystems by their identifiers, which is what a table written by hand is copied from. */
    LiveTurn blkid(final LiveInstallState.Env env) {
        final List<CliLine> out = new ArrayList<>();
        if (this.espFormatted) {
            out.add(this.identified(this.espDevice, this.espSerial(env), true));
        }
        for (final String made : this.filesystems) {
            out.add(this.identified(made, Ext4Figures.uuid(made, this.sizeOf(made, env)), false));
        }
        for (final LiveInstallState.Device disk : env.devices()) {
            for (final Partition part : this.table(disk.name())) {
                final String name = part.on(disk.name());
                // One made again in this session is above, as what it is now.
                if (!part.fs().isEmpty() && !this.filesystems.contains(name)
                        && !(this.espFormatted && name.equals(this.espDevice))) {
                    out.add(DiskVoices.blkid(name, part.label(), uuidOf(name, part.fs(), this.sizeOf(name, env)),
                            part.fs(), partUuid(name)));
                }
            }
        }
        return LiveTurn.said(out);
    }

    /** How big that device is: a partition's own size, what is left of its disk, or the whole disk. */
    long sizeOf(final String dev, final LiveInstallState.Env env) {
        for (final LiveInstallState.Device disk : env.devices()) {
            if (!dev.startsWith(disk.name())) {
                continue;
            }
            final Partition part = this.tables.named(dev);
            if (part == null) {
                return disk.sizeMb();
            }
            if (part.sizeMb() > 0) {
                return part.sizeMb();
            }
            if (part.startMb() >= 0L) {
                return Math.max(0L, disk.sizeMb() - part.startMb());
            }
            long left = disk.sizeMb();
            for (final Partition other : this.table(disk.name())) {
                left -= Math.max(0, other.sizeMb());
            }
            return Math.max(0, left);
        }
        return 0;
    }

    /** The disk a device name sits on: {@code sda2} is on {@code sda}, and {@code sda} is its own. */
    static String diskOf(final String name) {
        final String disk = LinuxDisks.diskOf(name);
        return disk.isEmpty() ? name : disk;
    }

    static String deviceName(final String arg) {
        return LinuxDisks.bare(arg);
    }

    void save(final LiveSaved out) {
        out.put("device", this.device);
        out.put("formatted", !this.filesystems.isEmpty());
        out.put("filesystems", String.join(" ", this.filesystems));
        out.put("mounted", this.mounted);
        out.put("esp_device", this.espDevice);
        out.put("esp_formatted", this.espFormatted);
        out.put("esp_mount", this.espMount);
        out.put("binds", String.join(" ", this.binds));
        out.put("bound_in", this.wasBoundIn);
        out.put("labels", joined(this.labels));
        out.put("folders", joined(this.folders));
        this.tables.save(out);
    }

    void load(final LiveSaved saved) {
        this.device = saved.value("device", "");
        for (final String made : saved.value("filesystems", "").split(" ")) {
            if (!made.isEmpty()) {
                this.filesystems.add(made);
            }
        }
        // A session saved while it remembered one filesystem alone says only that its device has one.
        if (saved.flag("formatted") && !this.device.isEmpty()) {
            this.filesystems.add(this.device);
        }
        this.mounted = saved.flag("mounted");
        this.espDevice = saved.value("esp_device", "");
        this.espFormatted = saved.flag("esp_formatted");
        this.espMount = saved.value("esp_mount", "");
        for (final String bind : saved.value("binds", "").split(" ")) {
            if (!bind.isEmpty()) {
                this.binds.add(bind);
            }
        }
        // A session saved while nothing could be unmounted says it by its binds alone.
        this.wasBoundIn = saved.flag("bound_in") || this.binds.containsAll(OWN_PLACES);
        split(saved.value("labels", ""), this.labels);
        split(saved.value("folders", ""), this.folders);
        this.tables.load(saved);
    }

    /* A filesystem made in this session, as the identifier lister names it: with its own name where it has one. */
    private CliLine identified(final String dev, final String id, final boolean fat) {
        final String label = this.labels.getOrDefault(dev, "");
        return label.isEmpty() ? DiskVoices.blkid(dev, id, fat, partUuid(dev))
                : DiskVoices.blkid(dev, label, id, fat ? "vfat" : EXT4, partUuid(dev));
    }

    /* Names the filesystem just made on a device; one made with no name takes the old one away. */
    private void label(final String dev, final String label) {
        this.labels.values().remove(label);
        if (label.isEmpty()) {
            this.labels.remove(dev);
        } else {
            this.labels.put(dev, label);
        }
    }

    /* What is typed after that option, or nothing. */
    private static String after(final List<String> words, final String option) {
        final int at = words.indexOf(option);
        return at < 0 || at + 1 >= words.size() ? "" : words.get(at + 1).replaceAll("[^A-Za-z0-9_.-]", "");
    }

    /* The last word that is neither an option nor what one of {@code taking} takes. */
    private static String operand(final List<String> words, final List<String> taking) {
        String found = "";
        for (int i = 0; i < words.size(); i++) {
            if (taking.contains(words.get(i))) {
                i++;
            } else if (!words.get(i).startsWith("-")) {
                found = words.get(i);
            }
        }
        return found;
    }

    private static String joined(final Map<String, String> of) {
        final List<String> out = new ArrayList<>();
        of.forEach((key, value) -> out.add(key + "=" + value));
        return String.join(" ", out);
    }

    private static void split(final String line, final Map<String, String> into) {
        for (final String one : line.split(" ")) {
            final int equals = one.indexOf('=');
            if (equals > 0) {
                into.put(one.substring(0, equals), one.substring(equals + 1));
            }
        }
    }

    /** Binds one of the running medium's own places into the new system, or takes a flag that goes with one. */
    private LiveTurn bind(final List<String> words) {
        if (!this.mounted) {
            return LiveTurn.refused(NO_MOUNT_POINT.with(this.root));
        }
        /*
         * A place counts as bound in only when it is bound to its own place under the new system's root: the
         * same place bound anywhere else is a mount the new system never sees.
         */
        if (words.size() > 1) {
            final String place = words.get(0);
            final String onto = words.get(1).endsWith("/") ? words.get(1).substring(0, words.get(1).length() - 1)
                    : words.get(1);
            if (OWN_PLACES.contains(place) && onto.equals(this.root + place)) {
                this.binds.add(place);
                this.wasBoundIn |= this.binds.containsAll(OWN_PLACES);
            }
        }
        return LiveTurn.silent();
    }

    /** Unmounts one place or device; why it would not go, or null once it has. */
    @Nullable
    private TextKey unmounted(final String target, final boolean recursive, final boolean lazy,
                              final LiveFiles files) {
        String place = files.resolve(target);
        if (target.startsWith("/dev/") && !files.isDir(place)) {
            place = this.mountOf(deviceName(target));
            if (place.isEmpty()) {
                return NOT_MOUNTED;
            }
        }
        // A place somebody stands in, or that something else is mounted inside, is in use until it is let go anyway.
        final String standing = files.resolve("");
        final boolean stoodIn = standing.equals(place) || standing.startsWith(place + "/");
        if (this.mounted && place.equals(this.root)) {
            final boolean holdsOthers = !this.espMount.isEmpty() || !this.binds.isEmpty() || !this.folders.isEmpty();
            if (!lazy && (stoodIn || holdsOthers && !recursive)) {
                return TARGET_BUSY;
            }
            this.mounted = false;
            this.espMount = "";
            this.folders.clear();
            this.binds.clear();
            return null;
        }
        if (!this.espMount.isEmpty() && place.equals(this.espMount)) {
            if (stoodIn && !lazy) {
                return TARGET_BUSY;
            }
            this.espMount = "";
            return null;
        }
        if (place.startsWith(this.root + "/")) {
            final String inside = place.substring(this.root.length());
            if (this.folders.containsKey(inside)) {
                if (stoodIn && !lazy) {
                    return TARGET_BUSY;
                }
                this.folders.remove(inside);
                return null;
            }
            if (this.binds.remove(inside) || this.boundWith(inside)) {
                return null;
            }
        }
        if (files.isMediums(place)) {
            return TARGET_BUSY;
        }
        return files.isDir(place) || files.isFile(place) ? NOT_MOUNTED : NO_PLACE;
    }

    /** Whether that place is mounted inside one that was bound into the new system whole, and so came with it. */
    private boolean boundWith(final String inside) {
        for (final String place : MOUNTED_INSIDE) {
            if (place.equals(inside)) {
                return this.binds.contains(place.substring(0, place.indexOf('/', 1)));
            }
        }
        return false;
    }

    /** Where that device is mounted right now, which is what the listing's last column says. */
    private String mountOf(final String name) {
        if (this.mounted && name.equals(this.device)) {
            return this.root;
        }
        for (final Map.Entry<String, String> folder : this.folders.entrySet()) {
            if (folder.getValue().equals(name)) {
                return this.root + folder.getKey();
            }
        }
        return !this.espMount.isEmpty() && name.equals(this.espDevice) ? this.espMount : "";
    }

    /** How long this machine's disk takes to have a filesystem made on it. */
    private static int formatTicks(final String dev, final LiveInstallState.Env env) {
        final LiveInstallState.Device disk = env.find(diskOf(dev));
        return Math.max(24, FORMAT_TICKS / Math.max(1, disk == null ? 1 : disk.speed()));
    }

    /** A partition's own identifier on its table, short and steady, which the identifier lister prints last. */
    private static String partUuid(final String dev) {
        final String number = dev.substring(diskOf(dev).length());
        return Ext4Figures.serial(diskOf(dev), 1).toLowerCase(Locale.ROOT).replace("-", "")
                + "-" + (number.isEmpty() ? "00" : String.format(Locale.ROOT, "%02d", Integer.parseInt(number)));
    }

    /**
     * The identifier of a file system found on a disk, in the shape that kind has: a FAT's serial, NTFS' sixteen
     * digits, the long one of every other.
     */
    private static String uuidOf(final String dev, final String fs, final long sizeMb) {
        return switch (fs) {
            case "vfat", "exfat" -> Ext4Figures.serial(dev, sizeMb);
            case "ntfs" -> (Ext4Figures.serial(dev, sizeMb) + Ext4Figures.serial(dev, sizeMb + 1)).replace("-", "");
            default -> Ext4Figures.uuid(dev, sizeMb);
        };
    }
}
