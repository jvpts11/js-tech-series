/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.rescue;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.machine.DiskTools;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsDisks;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.QuinceFamily;
import dev.jstech.computers.os.disk.DiskCommand;
import dev.jstech.computers.os.disk.DiskPartitions;
import dev.jstech.computers.os.disk.DiskReport;
import dev.jstech.computers.os.disk.LinuxDisks;
import dev.jstech.computers.os.disk.PartitionEntry;
import dev.jstech.computers.os.disk.PartitionRole;
import dev.jstech.computers.os.fs.RemovedFiles;
import dev.jstech.computers.os.fs.SystemTree;
import dev.jstech.computers.os.media.IMediaDrive;
import dev.jstech.computers.os.media.LiveMedium;
import dev.jstech.computers.os.media.MachineMedia;
import dev.jstech.computers.os.media.MediaItem;
import dev.jstech.computers.os.media.MediaKind;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.storage.DiskHealth;
import dev.jstech.computers.storage.DriveVolumes;
import dev.jstech.core.id.IStableId;
import dev.jstech.core.id.StableIds;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * The Rescue Stick (computers/docs/design/storage-devices.md): a read-only USB stick with a rescue system on it, found
 * in computer shops, IT offices and LAN houses and never made. A machine of the Standard era on starts from it through
 * its boot menu; it installs nothing, and runs tools that mend what is on the machine's disks: a file system left
 * unclean, the files the start needs, the programs' deleted files, and a disk wiped or read for its health.
 */
@TextHolder
public final class RescueStick {

    /** The medium's name, which drives and boot menus read it by. */
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
            "rescue_stick");
    /** What it calls itself. */
    public static final String NAME = "Rescue Stick 11.0";
    /** The oldest machines it starts. */
    public static final Era MIN_ERA = HardwareEra.STANDARD;

    static final TextKey REPAIRED = TextKey.of("jsc.rescue.repaired",
            "%s: %s file systems checked and marked clean.");
    static final TextKey NOTHING_TO_REPAIR = TextKey.of("jsc.rescue.nothing_to_repair",
            "%s: every file system on it is clean.");
    static final TextKey RECOVERED = TextKey.of("jsc.rescue.recovered", "%s: %s deleted files recovered.");
    static final TextKey NOTHING_DELETED = TextKey.of("jsc.rescue.nothing_deleted",
            "%s: no deleted file is left to recover.");
    static final TextKey MENDED = TextKey.of("jsc.rescue.mended",
            "%s: %s files the start-up needs put back; the machine starts %s from it.");
    static final TextKey STARTUP_WHOLE = TextKey.of("jsc.rescue.startup_whole",
            "%s: the start-up is whole; the machine starts %s from it.");
    static final TextKey NO_SYSTEM = TextKey.of("jsc.rescue.no_system", "%s: no system found on it to start.");
    static final TextKey HEALTH_SOUND = TextKey.of("jsc.rescue.health_sound", "%s: healthy, no bad sectors.");
    static final TextKey HEALTH_WORN = TextKey.of("jsc.rescue.health_worn",
            "%s: %s bad sectors, %s damaged; copy what matters off it.");
    static final TextKey HEALTH_DEAD = TextKey.of("jsc.rescue.health_dead", "%s: the disk is dead.");
    static final TextKey WIPED = TextKey.of("jsc.rescue.wiped", "%s: wiped, every partition and file gone.");
    static final TextKey WIPE_REFUSED = TextKey.of("jsc.rescue.wipe_refused", "%s: could not be wiped.");
    static final TextKey NO_DISK = TextKey.of("jsc.rescue.no_disk", "No disk in that place.");

    private RescueStick() {
    }

    /**
     * What the tools list offers; a tool this version cannot run is shown and not chosen. Each travels by its id, the
     * chosen tool's from the screen to the server.
     */
    public enum Tool implements IStableId {
        REPAIR_FS(0, true),
        RECOVER_FILES(1, true),
        MEND_STARTUP(2, true),
        RESET_PASSWORD(3, false),
        COPY_DISK(4, false),
        COPY_TO_NETWORK(5, false),
        HEALTH(6, true),
        WIPE(7, true),
        SHELL(8, false);

        private final int id;
        private final boolean runs;

        /** The tools as the list shows them, top to bottom. */
        public static final List<Tool> LISTED = List.of(REPAIR_FS, RECOVER_FILES, MEND_STARTUP, RESET_PASSWORD,
                COPY_DISK, COPY_TO_NETWORK, HEALTH, WIPE, SHELL);
        private static final StableIds<Tool> IDS = StableIds.of(Tool.class);

        Tool(final int id, final boolean runs) {
            this.id = id;
            this.runs = runs;
        }

        @Override
        public int id() {
            return id;
        }

        /** Whether this version runs it. */
        public boolean runs() {
            return runs;
        }

        /** The tool of id {@code id}, or the start-up's mending for one no tool has. */
        public static Tool byId(final int id) {
            return IDS.byId(id, MEND_STARTUP);
        }
    }

    /**
     * One partition of a disk as the tools' panel lists it.
     *
     * @param name   its device name, {@code sda1}
     * @param type   its kind: EFI, or its file system's name
     * @param sizeMb its size
     * @param clean  whether its file system was left clean
     */
    public record Part(String name, String type, long sizeMb, boolean clean) {
    }

    /**
     * One disk as the tools' panel lists it.
     *
     * @param slot           the machine's disk slot it is in
     * @param device         its device name, {@code /dev/sda}
     * @param sizeMb         its size
     * @param parts          its partitions
     * @param startupMissing whether a file the start of the system on it needs is gone
     */
    public record Found(int slot, String device, long sizeMb, List<Part> parts, boolean startupMissing) {

        public Found {
            parts = List.copyOf(parts);
        }
    }

    /** A Rescue Stick, as found in the world. */
    public static ItemStack stick() {
        final ItemStack stick = new ItemStack(ComputingModule.USB_FLASH_DRIVE.get());
        MediaItem.setKind(stick, MediaKind.OS_INSTALL);
        MediaItem.setPayload(stick, ID);
        return stick;
    }

    /** Whether {@code stack} is a Rescue Stick. */
    public static boolean isStick(final ItemStack stack) {
        return !stack.isEmpty() && MediaItem.kind(stack) == MediaKind.OS_INSTALL
                && ID.equals(MediaItem.payload(stack));
    }

    /** Whether {@code drive} holds a Rescue Stick. */
    public static boolean holds(final IMediaDrive drive) {
        return drive.installs(MediaKind.OS_INSTALL) && ID.equals(drive.payload());
    }

    /** Whether a drive {@code machine} reaches still holds the stick, as a live medium is asked after. */
    public static LiveMedium.Answer present(@Nullable final Level level, final IOsHost machine) {
        if (level == null) {
            return LiveMedium.Answer.UNKNOWN;
        }
        final MachineMedia media = MachineMedia.of(machine, level);
        for (final IMediaDrive drive : media.drives()) {
            if (holds(drive)) {
                return LiveMedium.Answer.PRESENT;
            }
        }
        return media.complete() ? LiveMedium.Answer.GONE : LiveMedium.Answer.UNKNOWN;
    }

    /** Whether {@code machine} starts from the stick: one of the Standard era on. */
    public static boolean startsOn(final IOsHost machine) {
        final Era era = machine.installedEra();
        return era != null && era.isAtLeast(MIN_ERA);
    }

    /** The machine's disks as the tools' panel lists them. */
    public static List<Found> found(final IOsHost machine) {
        final List<Found> out = new ArrayList<>();
        final LinuxDisks linux = DiskTools.linuxDisks(machine);
        int index = 0;
        for (int slot = 0; slot < machine.diskSlots(); slot++) {
            final ItemStack disk = machine.diskInSlot(slot);
            if (!DriveVolumes.isDisk(disk)) {
                continue;
            }
            final String name = linux.name(index++);
            final List<Part> parts = new ArrayList<>();
            for (final PartitionEntry partition : DiskPartitions.layout(disk).partitions()) {
                final ItemStack view = DiskPartitions.view(disk, partition.number());
                parts.add(new Part(LinuxDisks.partition(name, partition.number()),
                        partition.role() == PartitionRole.EFI ? "EFI" : partition.fs() == null ? "--"
                                : partition.fs().displayName(), partition.sizeMb(),
                        !Boolean.TRUE.equals(view.get(ComputingComponents.DISK_UNCLEAN.get()))));
            }
            out.add(new Found(slot, "/dev/" + name, DiskPartitions.layout(disk).diskMb(), parts,
                    startupMissing(disk)));
        }
        return out;
    }

    /** Runs {@code tool} on the disk in {@code slot}: what it did, in its own words; the disks changed as it says. */
    public static Text run(final IOsHost machine, final Level level, final Tool tool, final int slot) {
        final ItemStack disk = slot >= 0 && slot < machine.diskSlots() ? machine.diskInSlot(slot) : ItemStack.EMPTY;
        if (!DriveVolumes.isDisk(disk) || !tool.runs()) {
            return NO_DISK.text();
        }
        final String device = deviceOf(machine, slot);
        return switch (tool) {
            case REPAIR_FS -> repair(disk, device);
            case RECOVER_FILES -> recover(disk, device);
            case MEND_STARTUP -> mend(machine, disk, slot, device);
            case HEALTH -> health(disk, device);
            case WIPE -> wipe(machine, level, slot, device);
            default -> NO_DISK.text();
        };
    }

    /* The file systems of the disk left unclean, marked clean, as a check of each one leaves them. */
    private static Text repair(final ItemStack disk, final String device) {
        int repaired = 0;
        for (final DiskPartitions.Volume volume : DiskPartitions.volumes(disk)) {
            if (Boolean.TRUE.equals(volume.stack().get(ComputingComponents.DISK_UNCLEAN.get()))) {
                volume.stack().remove(ComputingComponents.DISK_UNCLEAN.get());
                volume.commit();
                repaired++;
            }
        }
        return repaired == 0 ? NOTHING_TO_REPAIR.with(device) : REPAIRED.with(device, repaired);
    }

    /* The programs' files deleted from the disk, put back: everything deleted that is not the system's own. */
    private static Text recover(final ItemStack disk, final String device) {
        int recovered = 0;
        final Set<String> system = systemKeys(disk);
        for (final DiskPartitions.Volume volume : DiskPartitions.volumes(disk)) {
            final int before = RemovedFiles.of(volume.stack()).size();
            if (RemovedFiles.restoreWhere(volume.stack(), key -> !system.contains(key))) {
                recovered += before - RemovedFiles.of(volume.stack()).size();
                volume.commit();
            }
        }
        return recovered == 0 ? NOTHING_DELETED.with(device) : RECOVERED.with(device, recovered);
    }

    /* The system's own files deleted from the disk, put back, and the machine set to start from it. */
    private static Text mend(final IOsHost machine, final ItemStack disk, final int slot, final String device) {
        if (OsDisks.systemOn(disk) == null) {
            return NO_SYSTEM.with(device);
        }
        final Set<String> system = systemKeys(disk);
        int mended = 0;
        for (final DiskPartitions.Volume volume : DiskPartitions.volumes(disk)) {
            final int before = RemovedFiles.of(volume.stack()).size();
            if (RemovedFiles.restoreWhere(volume.stack(), system::contains)) {
                mended += before - RemovedFiles.of(volume.stack()).size();
                volume.commit();
            }
        }
        machine.setBootDiskSlot(slot);
        return mended == 0 ? STARTUP_WHOLE.with(device, device) : MENDED.with(device, mended, device);
    }

    private static Text health(final ItemStack disk, final String device) {
        final DiskHealth health = DriveVolumes.health(disk);
        if (health.dead()) {
            return HEALTH_DEAD.with(device);
        }
        return health.sound() ? HEALTH_SOUND.with(device)
                : HEALTH_WORN.with(device, health.badSectors(), health.damage() + "%");
    }

    /* The disk erased through the machine's own disk tools, as a disk is bought: no table, nothing on it. */
    private static Text wipe(final IOsHost machine, final Level level, final int slot, final String device) {
        final DiskReport answer = DiskReport.read(DiskTools.reply(machine, level, DiskCommand.erase(slot)));
        return answer.error().isEmpty() ? WIPED.with(device) : WIPE_REFUSED.with(device);
    }

    /* Whether a file the start of the system on {@code disk} needs is gone. */
    private static boolean startupMissing(final ItemStack disk) {
        final ResourceLocation osId = OsDisks.systemOn(disk);
        final OsDef os = osId == null ? null : OsRegistry.getOs(osId);
        if (os == null) {
            return false;
        }
        for (final DiskPartitions.Volume volume : DiskPartitions.volumes(disk)) {
            if (RemovedFiles.firstEssentialGone(volume.stack(), os.platform(), classic(os)) != null) {
                return true;
            }
        }
        return false;
    }

    /* The keys of the files of the system on {@code disk}, as deleted files are written down; none for no system. */
    private static Set<String> systemKeys(final ItemStack disk) {
        final ResourceLocation osId = OsDisks.systemOn(disk);
        final OsDef os = osId == null ? null : OsRegistry.getOs(osId);
        final Set<String> keys = new HashSet<>();
        if (os != null) {
            for (final SystemTree.SystemFile file : SystemTree.files(os.platform(), classic(os))) {
                keys.add(SystemTree.key(file.path()));
            }
        }
        return keys;
    }

    private static boolean classic(final OsDef os) {
        return QuinceFamily.classic(os.familyRank());
    }

    /* The device name of the disk in {@code slot}, as the panel names it: the disks counted in order. */
    private static String deviceOf(final IOsHost machine, final int slot) {
        int before = 0;
        for (int at = 0; at < slot; at++) {
            if (DriveVolumes.isDisk(machine.diskInSlot(at))) {
                before++;
            }
        }
        return "/dev/" + DiskTools.linuxDisks(machine).name(before);
    }
}
