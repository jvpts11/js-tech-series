/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.os.OsDisks;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.os.FileSystemType;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.KernelDef;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.disk.DiskPartitions;
import dev.jstech.computers.os.disk.DiskSnapshots;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FsPaths;
import dev.jstech.computers.os.fs.InstallerLayout;
import dev.jstech.computers.os.fs.MountedFolders;
import dev.jstech.computers.os.fs.ProgramFilesProjection;
import dev.jstech.computers.os.media.FormattedMediaItem;
import dev.jstech.computers.os.media.IMediaDrive;
import dev.jstech.computers.os.media.InstallerProjection;
import dev.jstech.computers.os.media.MachineMedia;
import dev.jstech.computers.os.media.MediaDriveType;
import dev.jstech.computers.os.media.MediaFormat;
import dev.jstech.computers.program.ComputerSettings;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.computers.storage.DriveVolumes;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * The drives a machine's shell and programs see, lettered the way the machine letters them: {@code C:} is the system
 * disk, then {@code D:}, {@code E:} and on are the other disks in slot order, then the media readers linked to the
 * machine in position order, so a letter stays with its drive. A reader with no medium in it keeps its letter as a
 * drive that is not ready.
 *
 * <p>A table is made for one operation and let go of: a disk can be pulled or a medium swapped between any two, and
 * making one costs a short list and a look at each linked reader.
 */
@TextHolder
public final class DriveTable {

    /**
     * One drive.
     *
     * @param drive  its letter
     * @param disk   the disk or medium in it, empty for a reader with nothing in it
     * @param kind   the filesystem it keeps
     * @param commit how a change to what it holds is kept, which for a reader includes showing it to players
     * @param worked told each time its files are read or written, for a drive with a lamp of its own
     */
    public record Drive(char drive, ItemStack disk, FilesystemKind kind, Runnable commit, Runnable worked) {
    }

    private static final DriveTable NONE = new DriveTable(List.of());
    /* What a disk of the machine's own does as it is worked: nothing more than the machine's own lamp and sound. */
    private static final Runnable NO_LAMP = () -> { };
    /* What starts the name a removable drive's letter is remembered by, apart from the disks' volumes. */
    private static final String READER = "reader:";
    /* The two letters below the system's, which are the floppy drives' and nothing else's. */
    private static final char FIRST_FLOPPY = 'A';
    private static final char SECOND_FLOPPY = 'B';

    private static final TextKey DRIVE_MISSING =
            TextKey.of("jsc.service.drive.missing", "%s:\\ The system cannot find the drive specified.");
    private static final TextKey NOT_READY =
            TextKey.of("jsc.service.drive.not_ready", "%s:\\ The device is not ready.");

    private final List<Drive> drives;

    private DriveTable(final List<Drive> drives) {
        this.drives = drives;
    }

    /**
     * The drives that block has as they are now; none when it is not a computer. Every partition is a volume of its own
     * (computers/docs/design/storage-devices.md): the system's is C:, then come the other partitions of its disk and of
     * the other disks, each in a file system the running system reads; one it cannot read gets no letter, as a Linux
     * partition gets none from Frames.
     */
    public static DriveTable of(final BlockEntity block, final ServerLevel level) {
        if (!(block instanceof IOsHost computer)) {
            return NONE;
        }
        final List<Drive> table = new ArrayList<>();
        final ItemStack system = computer.systemDisk();
        final OsDef os = computer.installedOs();
        // C: is the system's, with a system disk or without: a data disk is never read as the system.
        if (!system.isEmpty()) {
            final KernelDef kernel = os != null ? OsRegistry.kernelOf(os) : null;
            final FilesystemKind kind = kernel != null ? kernel.filesystem() : FilesystemKind.NONE;
            table.add(new Drive('C', system, kind, computer::setChanged, NO_LAMP));
        }
        // Then every other volume the running system reads, each at the letter it keeps (volumeLetters).
        final Map<String, Character> letters = volumeLetters(computer);
        final Set<Character> taken = new HashSet<>(letters.values());
        taken.add('C');
        for (int i = 0; i < computer.diskSlots(); i++) {
            final ItemStack disk = computer.diskInSlot(i);
            if (disk.isEmpty() || !DriveVolumes.isDisk(disk)) {
                continue;
            }
            for (final DiskPartitions.Volume volume : DiskPartitions.volumes(disk)) {
                final Character letter = letters.get(placeOf(i, volume));
                if (letter != null) {
                    table.add(new Drive(letter, volume.stack(), FilesystemKind.HIERARCHICAL, () -> {
                        volume.commit();
                        computer.setChanged();
                    }, NO_LAMP));
                }
            }
        }
        // Then the removable drives, each at the letter it keeps, in the order the machine keeps them.
        final List<IMediaDrive> media = MachineMedia.of(computer, level).drives();
        final List<Character> mediaLetters = mediaLetters(computer, media, taken);
        for (int i = 0; i < mediaLetters.size(); i++) {
            final IMediaDrive drive = media.get(i);
            table.add(new Drive(mediaLetters.get(i), drive.medium(), FilesystemKind.HIERARCHICAL, drive::commit,
                    drive::worked));
        }
        table.sort(Comparator.comparing(Drive::drive));
        return new DriveTable(table);
    }

    /**
     * The letters the machine's removable drives go by, in the order the machine keeps its drives: the ones Explorer
     * and the prompt show them at, so a program that names a drive names it as they do.
     */
    public static List<Character> mediaLetters(final IOsHost computer, final ServerLevel level) {
        return mediaLetters(computer, MachineMedia.of(computer, level).drives(),
                new HashSet<>(volumeLetters(computer).values()));
    }

    /** The letters the machine's optical drives go by, whether there is a disc in them or not. */
    public static Set<Character> opticalLetters(final IOsHost computer, final ServerLevel level) {
        final List<IMediaDrive> media = MachineMedia.of(computer, level).drives();
        final List<Character> letters = mediaLetters(computer, media,
                new HashSet<>(volumeLetters(computer).values()));
        final Set<Character> out = new HashSet<>();
        for (int i = 0; i < letters.size(); i++) {
            // Every optical drive reads CDs, and nothing else does.
            if (media.get(i).type().accepts(MediaFormat.CD)) {
                out.add(letters.get(i));
            }
        }
        return out;
    }

    /**
     * The letter of each of {@code media}, in its order: the letter the drive was given before, while no volume of the
     * machine's disks has it, else A: and B: for the first two floppy drives, as the letters were first given out, and
     * the lowest free one from D: for any other, remembered by the drive from then on. A volume made on a disk
     * afterwards takes a letter no drive keeps, so the DVD drive at D: stays at D:, as on Frames.
     */
    public static List<Character> mediaLetters(final IOsHost computer, final List<IMediaDrive> media,
                                               final Set<Character> volumes) {
        final Set<Character> taken = new HashSet<>(volumes);
        taken.add('C');
        final ComputerSettings settings = computer.console() == null ? null : computer.console().settings();
        final Character[] letters = new Character[media.size()];
        if (settings != null) {
            for (int i = 0; i < letters.length; i++) {
                final char kept = settings.driveLetter(readerId(media.get(i)));
                if (kept >= FIRST_FLOPPY && kept <= 'Z' && taken.add(kept)) {
                    letters[i] = kept;
                }
            }
        }
        char next = 'D';
        boolean given = false;
        for (int i = 0; i < letters.length; i++) {
            if (letters[i] != null) {
                continue;
            }
            if (media.get(i).type() == MediaDriveType.FLOPPY_DRIVE) {
                final char floppy = taken.add(FIRST_FLOPPY) ? FIRST_FLOPPY : taken.add(SECOND_FLOPPY) ? SECOND_FLOPPY
                        : ' ';
                if (floppy != ' ') {
                    letters[i] = floppy;
                    if (settings != null) {
                        settings.rememberDriveLetter(readerId(media.get(i)), floppy);
                        given = true;
                    }
                    continue;
                }
            }
            while (next <= 'Z' && taken.contains(next)) {
                next++;
            }
            if (next > 'Z') {
                break;
            }
            taken.add(next);
            letters[i] = next;
            if (settings != null) {
                settings.rememberDriveLetter(readerId(media.get(i)), next);
                given = true;
            }
        }
        if (given) {
            computer.markChanged();
        }
        final List<Character> out = new ArrayList<>(letters.length);
        for (final Character letter : letters) {
            if (letter == null) {
                break;
            }
            out.add(letter);
        }
        return out;
    }

    /* What a removable drive's letter is remembered by: the reader it is, wherever its medium comes from. */
    private static String readerId(final IMediaDrive drive) {
        return READER + drive.volume().key();
    }

    /**
     * The letter of each volume the running system reads besides its own C:, by {@code "slot:partition"} (see
     * {@link #placeOf}): the letter the machine gave the volume before, while no other volume has it, else the lowest
     * free from D:, remembered by the volume from then on, as Frames remembers its mounted devices. A partition made
     * or a disk put in leaves every other volume its letter.
     */
    public static Map<String, Character> volumeLetters(final IOsHost computer) {
        final ItemStack system = computer.systemDisk();
        final OsDef os = computer.installedOs();
        final Map<String, String> volumes = new LinkedHashMap<>();
        for (int i = 0; i < computer.diskSlots(); i++) {
            final ItemStack disk = computer.diskInSlot(i);
            if (disk.isEmpty() || !DriveVolumes.isDisk(disk)) {
                continue;
            }
            for (final DiskPartitions.Volume volume : DiskPartitions.volumes(disk)) {
                // One that is a folder of the system's is reached there, and has no place of its own.
                final boolean folder = disk == system && volume.partition() != null
                        && MountedFolders.of(system).containsValue(volume.partition().number());
                if (volume.stack() != system && !folder && reads(os, computer.installedEra(), volume)) {
                    final UUID id = volume.stack().get(ComputingComponents.DISK_VOLUME.get());
                    volumes.put(placeOf(i, volume), id == null ? placeOf(i, volume) : id.toString());
                }
            }
        }
        final ComputerSettings settings = computer.console() == null ? null : computer.console().settings();
        final Map<String, Character> out = new LinkedHashMap<>();
        final Set<Character> taken = new HashSet<>(Set.of('C'));
        if (settings != null) {
            volumes.forEach((place, id) -> {
                final char kept = settings.driveLetter(id);
                if (kept >= 'D' && kept <= 'Z' && taken.add(kept)) {
                    out.put(place, kept);
                }
            });
            // A letter a removable drive keeps is never given to a volume made after it.
            settings.driveLetters().forEach((id, letter) -> {
                if (id.startsWith(READER) && letter.length() == 1) {
                    taken.add(letter.charAt(0));
                }
            });
        }
        char next = 'D';
        boolean given = false;
        for (final Map.Entry<String, String> volume : volumes.entrySet()) {
            if (out.containsKey(volume.getKey())) {
                continue;
            }
            while (next <= 'Z' && taken.contains(next)) {
                next++;
            }
            if (next > 'Z') {
                break;
            }
            taken.add(next);
            out.put(volume.getKey(), next);
            if (settings != null) {
                settings.rememberDriveLetter(volume.getValue(), next);
                given = true;
            }
        }
        if (given) {
            computer.markChanged();
        }
        return out;
    }

    /** Where a volume is among a machine's disks: its disk's slot and its partition's number, 0 for a whole disk. */
    public static String placeOf(final int slot, final DiskPartitions.Volume volume) {
        return placeOf(slot, volume.partition() == null ? 0 : volume.partition().number());
    }

    /** The same, from the disk's slot and the partition's number. */
    public static String placeOf(final int slot, final int partition) {
        return slot + ":" + partition;
    }

    /** Every drive, in letter order. */
    public List<Drive> all() {
        return this.drives;
    }

    /** The drive with that letter, whatever its case, or null when the machine has none. */
    @Nullable
    public Drive find(final char letter) {
        final char upper = Character.toUpperCase(letter);
        for (final Drive drive : this.drives) {
            if (drive.drive() == upper) {
                return drive;
            }
        }
        return null;
    }

    /**
     * Whether a path on that drive is its root or a folder: one the disk keeps, one an install disc shows, or, on the
     * system disk, the system's own folder or an installed program's.
     *
     * @param machine the machine whose system and programs the system disk shows, or null for none
     */
    public static boolean dirExists(@Nullable final IOsHost machine, final Drive drive, final String storagePath) {
        if (storagePath.isEmpty()) {
            return true;
        }
        if (drive.kind() != FilesystemKind.HIERARCHICAL) {
            return false;
        }
        final String parent = FsPaths.parentDir(storagePath);
        if (DiskFilesystem.listDirs(drive.disk(), parent, drive.kind()).contains(storagePath)) {
            return true;
        }
        // A folder on an install disc is projected, not stored, and can still be entered.
        for (final InstallerLayout.Entry e : InstallerProjection.list(drive.disk(), parent)) {
            if (e.directory() && e.path().equals(storagePath)) {
                return true;
            }
        }
        // And so is the system's own folder, and an installed program's.
        return machine != null && drive.drive() == 'C' && ProgramFilesProjection.isDir(machine, storagePath);
    }

    /** What a drive letter the machine does not have answers: the no-system message for C:, the DOS one otherwise. */
    public static ICliComputer.FsResult missing(final char drive) {
        if (Character.toUpperCase(drive) == 'C') {
            return ICliComputer.FsResult.noOs();
        }
        return ICliComputer.FsResult.fail(DRIVE_MISSING.with(String.valueOf(Character.toUpperCase(drive))));
    }

    /** What a drive with nothing in it answers: a media reader with no medium inserted. */
    public static ICliComputer.FsResult notReady(final char drive) {
        return ICliComputer.FsResult.fail(NOT_READY.with(String.valueOf(Character.toUpperCase(drive))));
    }

    /**
     * Free space in mB-equivalents on a volume or medium: its capacity (a partition's, or a whole disk's) less the
     * items, files and system it holds.
     */
    public static long freeWeightOf(final ItemStack stack) {
        final long capacity;
        if (HardwareRegistry.disk(stack) instanceof DiskSpec) {
            // Bad sectors take their share of the room, and a dead disk has none.
            capacity = DriveVolumes.usableCapacity(stack, DiskPartitions.capacityItems(stack))
                    * StorageKey.MB_EQ_PER_ITEM;
        } else if (stack.getItem() instanceof FormattedMediaItem mediaItem) {
            // A pressed disc is full: it holds what it was pressed with and takes nothing more.
            if (!mediaItem.writable()) {
                return 0L;
            }
            capacity = mediaItem.capacityWeight();
        } else {
            return 0L;
        }
        final long storageUsed = DriveVolumes.usedWeight(stack);
        final long fsUsed = DiskFilesystem.filesWeight(stack) + DiskSnapshots.filesWeight(stack);
        final ResourceLocation osId = OsDisks.systemOn(stack);
        final OsDef os = osId != null ? OsRegistry.getOs(osId) : null;
        final long osReserved = os != null
                ? (OsDisks.footprintItemsOn(stack, os, DiskFilesystem.eraOf(stack))
                + OsDisks.pageItemsOn(stack, osId, DiskFilesystem.eraOf(stack))
                + OsDisks.programItemsOn(stack, osId, DiskFilesystem.eraOf(stack))) * StorageKey.MB_EQ_PER_ITEM : 0L;
        return Math.max(0L, capacity - storageUsed - fsUsed - osReserved);
    }

    /* Whether the running system reads that volume's file system; a machine with no system letters them all. */
    private static boolean reads(@Nullable final OsDef os, @Nullable final Era era,
                                 final DiskPartitions.Volume volume) {
        final FileSystemType fs = volume.partition() == null ? null : volume.partition().fs();
        return os == null || fs != null && fs.readBy(os.platform(), era);
    }
}
