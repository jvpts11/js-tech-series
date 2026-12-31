/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.hardware.EraStorage;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.computers.os.FileSystemType;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.KernelDef;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsDisks;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.ShellFamily;
import dev.jstech.computers.os.UnixTree;
import dev.jstech.computers.os.disk.DeviceNames;
import dev.jstech.computers.os.disk.DiskPartitions;
import dev.jstech.computers.os.disk.DiskReport;
import dev.jstech.computers.os.disk.LinuxDisks;
import dev.jstech.computers.os.disk.PartitionEntry;
import dev.jstech.computers.os.fs.DiskFiles;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.fs.FsPaths;
import dev.jstech.computers.os.fs.InstallerLayout;
import dev.jstech.computers.os.fs.ProgramFilesProjection;
import dev.jstech.computers.os.fs.SettingsFiles;
import dev.jstech.computers.os.fs.StoredFile;
import dev.jstech.computers.vm.listing.PackedListing;
import dev.jstech.computers.os.media.FormattedMediaItem;
import dev.jstech.computers.os.media.InstallerProjection;
import dev.jstech.computers.os.media.MediaFormat;
import dev.jstech.computers.os.media.MediaItem;
import dev.jstech.computers.os.media.MediaKind;
import dev.jstech.computers.os.work.MachineActivity;
import dev.jstech.computers.os.work.MachineMeter;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.CliTexts;
import dev.jstech.computers.program.cli.DosPath;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.program.cli.NetPath;
import dev.jstech.computers.program.cli.PosixPath;
import dev.jstech.computers.storage.DriveVolumes;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.EraTable;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * A machine's drives, as the prompt and the programs on it reach them.
 *
 * <p>Both go through here, so a path means the same thing to a program as it does at the prompt, and a file written by
 * one is the file the other opens. A path is read against the folder the caller stands in, which the shell keeps for
 * its window, and a path on another machine of the network is followed on that machine.
 */
@TextHolder
public final class FileService {

    private final BlockEntity machine;
    private final ServerLevel level;
    /** Where a path on another machine of the network leads. */
    private final NetworkPathResolver network;
    /** The folder the caller stands in, asked for at the moment a path is read. */
    private final Supplier<DosPath.Location> where;

    private static final TextKey SHARED_READ_ONLY =
            TextKey.of("jsc.service.file.shared_read_only", "%s: %s is shared read-only");
    private static final TextKey DAT_READ_ONLY = TextKey.of("jsc.service.file.dat_read_only",
            "%s: .dat files are read-only (use the Network Interactor to access items)");
    private static final TextKey NOT_FOUND = TextKey.of("jsc.service.file.not_found", "%s: file not found");
    private static final TextKey NO_MEDIUM = TextKey.of("jsc.service.file.no_medium", "%s: No medium found");
    private static final TextKey BINARY =
            TextKey.of("jsc.service.file.binary", "%s: a binary file, with no text to read");
    private static final TextKey BAD_HOSTNAME = TextKey.of("jsc.service.file.bad_hostname",
            "%s: a hostname is letters, digits and hyphens, with no hyphen at either end");
    /* A Unix's word for a file there is no taking: it is only shown of something installed. */
    private static final TextKey NOT_PERMITTED =
            TextKey.of("jsc.service.file.not_permitted", "%s: Operation not permitted");
    /* How many files one program may hold open at once, by the machine's era (estimates). */
    private static final int VINTAGE_OPEN_FILES = 8;
    private static final int LEGACY_OPEN_FILES = 20;
    private static final int MOST_OPEN_FILES = 64;
    private static final EraTable<Integer> OPEN_FILES = EraTable.of(VINTAGE_OPEN_FILES)
            .from(HardwareEra.LEGACY, LEGACY_OPEN_FILES)
            .from(HardwareEra.TRANSITION, MOST_OPEN_FILES);
    /* The kinds no editor opens that a player's program still leaves of its own: its log, its settings, a script. */
    private static final Set<FileType> LEFT_BY_PROGRAMS = Set.of(FileType.LOG, FileType.INI, FileType.SH);
    private static final TextKey PROGRAM_TOO_LARGE = TextKey.of("jsc.service.file.program_too_large",
            "%s: a program of %s characters packed, and a program's file holds %s");
    private static final TextKey NOT_EDITABLE =
            TextKey.of("jsc.service.file.not_editable", "%s: .%s files cannot be edited");
    private static final TextKey WROTE = TextKey.of("jsc.service.file.wrote", "wrote %s");
    private static final TextKey INVALID_NAME =
            TextKey.of("jsc.service.file.invalid_name", "%s: invalid file name for this filesystem");
    private static final TextKey DISK_FULL =
            TextKey.of("jsc.service.file.disk_full", "%s: not enough free space on the disk");
    private static final TextKey TYPE_READ_ONLY = TextKey.of("jsc.service.file.type_read_only", "%s: .%s is read-only");
    private static final TextKey DAT_UNDELETABLE = TextKey.of("jsc.service.file.dat_undeletable",
            "%s: .dat files cannot be deleted (use the Network Interactor)");
    private static final TextKey DELETED = TextKey.of("jsc.service.file.deleted", "deleted %s");
    private static final TextKey NO_FOLDERS =
            TextKey.of("jsc.service.file.no_folders", "Directories are not supported on this drive.");
    private static final TextKey ALREADY_EXISTS =
            TextKey.of("jsc.service.file.already_exists", "A subdirectory or file %s already exists.");
    private static final TextKey CANNOT_MAKE_FOLDER =
            TextKey.of("jsc.service.file.cannot_make_folder", "%s: unable to create directory");
    private static final TextKey FOLDER_IN_USE = TextKey.of("jsc.service.file.folder_in_use",
            "The process cannot access the directory because it is in use.");
    private static final TextKey FOLDER_NOT_EMPTY =
            TextKey.of("jsc.service.file.folder_not_empty", "The directory is not empty.");
    private static final TextKey COPIED = TextKey.of("jsc.service.file.copied", "        1 file(s) copied.");
    private static final TextKey MOVED = TextKey.of("jsc.service.file.moved", "        1 file(s) moved.");
    private static final TextKey CROSS_COPY_FILES_ONLY = TextKey.of("jsc.service.file.cross_copy_files_only",
            "%s: file not found (cross-drive copy supports files only)");
    private static final TextKey CROSS_MOVE_FILES_ONLY = TextKey.of("jsc.service.file.cross_move_files_only",
            "%s: file not found (cross-drive move supports files only)");
    private static final TextKey DESTINATION_READ_ONLY =
            TextKey.of("jsc.service.file.destination_read_only", "%s: the destination is read-only");
    private static final TextKey TOO_LARGE =
            TextKey.of("jsc.service.file.too_large", "%s: longer than a file holds (%s characters)");
    private static final TextKey NAME_TAKEN =
            TextKey.of("jsc.service.file.name_taken", "%s: a file of that name is already there");
    private static final TextKey NO_NETWORK_MOVE = TextKey.of("jsc.service.file.no_network_move",
            "a file on another machine is copied, not moved: copy it and delete the original");
    private static final TextKey FORMAT_NOT_READY =
            TextKey.of("jsc.service.file.format_not_ready", "format: drive %s: drive not ready");
    private static final TextKey FORMAT_SYSTEM_DRIVE = TextKey.of("jsc.service.file.format_system_drive",
            "format: cannot format drive C: - the running system lives on it");
    private static final TextKey FORMATTED = TextKey.of("jsc.service.file.formatted",
            "Formatting drive %s: ... done\nAll data on the volume was erased.");
    private static final TextKey FORMAT_NO_DRIVE =
            TextKey.of("jsc.service.file.format_no_drive", "format: drive %s: not found");
    private static final TextKey NO_SUCH_FOLDER = TextKey.of("jsc.service.file.no_such_folder", "%s: no such folder");

    public FileService(final BlockEntity machine, final ServerLevel level, final NetworkPathResolver network,
                       final Supplier<DosPath.Location> where) {
        this.machine = machine;
        this.level = level;
        this.network = network;
        this.where = where;
    }

    /** A path read against the folder the caller stands in: its drive letter, that drive, and the path on it. */
    private record Resolved(char letter, DriveTable.Drive drive, String path) {
    }

    private Resolved resolve(final String input) {
        final DosPath.Location loc = DosPath.resolve(this.where.get(), input == null ? "" : input);
        return new Resolved(loc.drive(), DriveTable.of(this.machine, this.level).find(loc.drive()),
                inGuest(loc.storagePath()));
    }

    /*
     * A path as the machine's disk holds it: a guest answering as the machine keeps its whole tree under its own
     * folder, so its / is that folder and nothing it names reaches out of it (a path read against / never climbs above
     * it).
     */
    private String inGuest(final String path) {
        final IOsHost host = this.osHost();
        final String root = host == null ? null : host.guestRoot();
        if (root == null) {
            return path;
        }
        // The disk's own paths carry no leading slash, and its root is the empty one.
        final String base = root.startsWith("/") ? root.substring(1) : root;
        return path.isEmpty() ? base : base + "/" + path;
    }

    /** The machine as the thing whose system and programs the system disk shows, or null when it is neither. */
    @Nullable
    private IOsHost osHost() {
        return this.machine instanceof IOsHost host ? host : null;
    }

    /*
     * Reading or writing a hard drive of this machine is heard: its heads seek. A floppy, a disc and a solid-state disk
     * make no such sound, and a machine with no sound of its own is silent. A disk in a drive with a lamp of its own
     * lights it.
     */
    private void heard(final Resolved r) {
        final IOsHost host = this.osHost();
        if (r.drive() != null) {
            MachineActivity.did(host, MachineMeter.Work.DISK_READ,
                    DiskFilesystem.weightOf(r.drive().disk(), r.path()));
        }
        if (r.drive() != null) {
            r.drive().worked().run();
        }
        if (host != null && r.drive() != null
                && HardwareRegistry.disk(r.drive().disk()) instanceof DiskSpec disk && disk.tier() == StorageTier.HDD) {
            host.diskWorked(this.level);
        }
    }

    /** What the drive a path lands on answers when it is not there or has nothing in it, or null when it is ready. */
    @Nullable
    private ICliComputer.FsResult unready(final Resolved r) {
        if (r.drive() == null) {
            return this.noDrive(r.letter());
        }
        if (r.drive().disk().isEmpty()) {
            return this.nothingIn(r.letter());
        }
        return null;
    }

    /* What a drive the machine does not have answers: a Unix has no letters, only a folder that is not there. */
    private ICliComputer.FsResult noDrive(final char letter) {
        return this.posix() && Character.toUpperCase(letter) != 'C'
                ? ICliComputer.FsResult.fail(CliTexts.NO_SUCH_FILE.with(this.mountOf(letter)))
                : DriveTable.missing(letter);
    }

    /* What a drive with nothing in it answers, by its letter at a DOS prompt and by where it is mounted on a Unix. */
    private ICliComputer.FsResult nothingIn(final char letter) {
        return this.posix() ? ICliComputer.FsResult.fail(NO_MEDIUM.with(this.mountOf(letter)))
                : DriveTable.notReady(letter);
    }

    /* Where the running Unix mounts the drive a DOS prompt would call {@code letter}. */
    private String mountOf(final char letter) {
        return PosixPath.render(this.tree(), DosPath.Location.root(Character.toUpperCase(letter)));
    }

    /* The tree the system running here keeps its folders in. */
    private UnixTree tree() {
        final IOsHost host = this.osHost();
        final OsDef system = host == null ? null : host.installedOs();
        return UnixTree.of(this.platform(), system == null ? 0 : system.familyRank());
    }

    /* The family of the system running here; Linux where none is, whose names the tools fall back to. */
    private Platform platform() {
        final IOsHost host = this.osHost();
        final OsDef system = host == null ? null : host.installedOs();
        return system == null ? Platform.LINUX : system.platform();
    }

    /*
     * The file at that path as one of this machine's own drives stores it: none on a share of another machine, and
     * none for a file generated from what a disc or the system holds, which has no stored copy to measure.
     */
    private Optional<StoredFile> stored(final String path) {
        if (NetPath.parse(path) != null) {
            return Optional.empty();
        }
        final Resolved r = this.resolve(path);
        return unready(r) != null ? Optional.empty() : DiskFilesystem.stored(r.drive().disk(), r.path());
    }

    /** What the share a network path lands on answers when it cannot be written to, or null when it can. */
    @Nullable
    private static ICliComputer.FsResult unwritable(final NetPath net, final NetworkPathResolver.Reached reached) {
        if (!reached.ok()) {
            return reached.error();
        }
        if (!reached.share().writable()) {
            return ICliComputer.FsResult.fail(SHARED_READ_ONLY.with(net.display(), net.share()));
        }
        return null;
    }

    /**
     * The program whose installer has its setup at {@code path}, on a disc or stick in one of this machine's drives:
     * what running that file by its path installs. A DOS prompt may leave its extension out. Null for anything else.
     */
    @Nullable
    public ResourceLocation setupAt(final String path) {
        final String named = this.posix() || path.contains(".") ? path : path + ".exe";
        final Resolved r = this.resolve(named);
        if (r.drive() == null || r.path().contains("/")) {
            return null;
        }
        final ItemStack medium = r.drive().disk();
        return MediaItem.kind(medium) == MediaKind.PROGRAM_INSTALL && InstallerProjection.isSetup(medium, r.path())
                ? MediaItem.payload(medium) : null;
    }

    /** What is in the folder at that path, on a drive of this machine or on a share of another. */
    public ICliComputer.FsResult listDisk(final String dir) {
        final NetPath net = NetPath.parse(dir);
        if (net != null) {
            return this.network.list(net);
        }
        final Resolved r = this.resolve(dir == null ? "" : dir);
        final ICliComputer.FsResult unready = unready(r);
        if (unready != null) {
            return unready;
        }
        final DriveTable.Drive drive = r.drive();
        final String target = r.path();
        final List<ICliComputer.FsEntry> entries = new ArrayList<>();
        // Subdirectories first, then files, matching DOS DIR ordering.
        for (final String sub : DiskFilesystem.listDirs(drive.disk(), target, drive.kind())) {
            entries.add(new ICliComputer.FsEntry(FsPaths.fileName(sub), "", 0L, false, true, 0L));
        }
        for (final DiskFilesystem.FileEntry e : DiskFilesystem.list(drive.disk(), target, drive.kind())) {
            entries.add(new ICliComputer.FsEntry(FsPaths.fileName(e.path()), e.type().extension(),
                    e.weight(), e.readOnly(), false, e.modified()));
        }
        /*
         * An install disc stores nothing: its setup, readme and licence are generated from what it
         * installs, and the explorer has always shown them. The prompt showed an empty disc instead,
         * so the same projection is listed here, dirs with the dirs and files with the files.
         */
        for (final InstallerLayout.Entry e : InstallerProjection.list(drive.disk(), target)) {
            entries.add(new ICliComputer.FsEntry(FsPaths.fileName(e.path()),
                    e.directory() ? "" : e.type().extension(), 0L, true, e.directory(), 0L));
        }
        // The system's files and the installed programs' folders, generated the same way, on the system disk.
        final IOsHost host = this.osHost();
        if (host != null && drive.drive() == 'C') {
            final Set<String> seen = new HashSet<>();
            for (final ICliComputer.FsEntry entry : entries) {
                seen.add(entry.name());
            }
            for (final InstallerLayout.Entry e : ProgramFilesProjection.list(host, target)) {
                if (seen.add(FsPaths.fileName(e.path()))) {
                    // A generated folder stays put; a generated file is the player's to delete.
                    entries.add(new ICliComputer.FsEntry(FsPaths.fileName(e.path()),
                            e.directory() ? "" : e.type().extension(),
                            e.directory() ? 0L : ProgramFilesProjection.weightOf(host, e.path()), e.directory(),
                            e.directory(), 0L));
                }
            }
        }
        // Every other drive is mounted under one folder of a Unix, which holds one for each, with a medium or not.
        if (drive.drive() == 'C' && this.posix() && target.equalsIgnoreCase(this.tree().mounts())) {
            for (final DriveTable.Drive mounted : DriveTable.of(this.machine, this.level).all()) {
                if (mounted.drive() != 'C') {
                    entries.add(new ICliComputer.FsEntry(String.valueOf(Character.toLowerCase(mounted.drive())), "",
                            0L, true, true, 0L));
                }
            }
        }
        /*
         * On a Unix, a folder that is not there lists nothing because it is not there, and ls says so. The DOS prompt's
         * dir says it its own way, File Not Found under the folder's heading, from the empty listing.
         */
        if (entries.isEmpty() && !target.isEmpty() && posix() && !DriveTable.dirExists(host, drive, target)
                && !DiskFilesystem.exists(drive.disk(), target)) {
            return ICliComputer.FsResult.fail(CliTexts.NO_SUCH_FILE.with(dir == null ? "" : dir));
        }
        return ICliComputer.FsResult.listing(entries);
    }

    /** What the file at that path holds, or why it could not be read. */
    public ICliComputer.FsResult readFile(final String path) {
        final NetPath net = NetPath.parse(path);
        if (net != null) {
            final NetworkPathResolver.Reached reached = this.network.reach(net);
            return reached.there(ServerCliComputer::readFile);
        }
        final Resolved r = this.resolve(path);
        final ICliComputer.FsResult unready = unready(r);
        if (unready != null) {
            return unready;
        }
        this.heard(r);
        final DriveTable.Drive drive = r.drive();
        final String real = r.path();
        // A file on an install disc has no stored bytes: its text is generated from the disc's stamp.
        final Optional<String> projected = InstallerProjection.text(drive.disk(), real);
        if (projected.isPresent()) {
            return ICliComputer.FsResult.content(projected.get());
        }
        final Optional<String> content = DiskFilesystem.read(drive.disk(), real);
        // So is a file of the system's own, or of an installed program's folder, on the system disk, until a player
        // writes it over, as root edits /etc/pf.conf: then it reads as they wrote it.
        final IOsHost host = this.osHost();
        if (content.isEmpty() && host != null && drive.drive() == 'C') {
            final Optional<String> system = ProgramFilesProjection.text(host, real);
            if (system.isPresent()) {
                return ICliComputer.FsResult.content(system.get());
            }
            if (ProgramFilesProjection.isFile(host, real)) {
                return ICliComputer.FsResult.fail(BINARY.with(path));
            }
        }
        if (content.isEmpty()) {
            // Distinguish a .dat rejection from a plain missing file for a cleaner error.
            final List<DiskFilesystem.FileEntry> all =
                    DiskFilesystem.list(drive.disk(), FsPaths.parentDir(real), drive.kind());
            final boolean isDat = all.stream().anyMatch(e -> e.path().equals(real) && e.readOnly());
            if (isDat) {
                return ICliComputer.FsResult.fail(DAT_READ_ONLY.with(path));
            }
            return this.notThere(path, NOT_FOUND.with(path));
        }
        return ICliComputer.FsResult.content(content.get());
    }

    /** The size of the file at that path in bytes, or -1 when this machine's own drives hold none there. */
    public long sizeOf(final String path) {
        return this.stored(path).map(StoredFile::byteSize).orElse(-1L);
    }

    /**
     * The world's tick the file at that path last changed in, the tick a program reads as {@code Time.Tick}, or -1 when
     * this machine's own drives hold none there.
     */
    public long changedAt(final String path) {
        return this.stored(path).map(StoredFile::changed).orElse(-1L);
    }

    /** Puts that text in the file at that path in place of what it held. */
    public ICliComputer.FsResult writeFile(final String path, final String content) {
        final NetPath net = NetPath.parse(path);
        if (net != null) {
            final NetworkPathResolver.Reached reached = this.network.reach(net);
            final ICliComputer.FsResult refused = unwritable(net, reached);
            return refused != null ? refused : reached.there((remote, at) -> remote.writeFile(at, content));
        }
        // Any extension will do: a kind the machine does not know is kept as text under the name it was given.
        final FileType type = this.writtenAs(path, content);
        if (type == null) {
            return ICliComputer.FsResult.fail(NOT_EDITABLE.with(path, extensionOf(path)));
        }
        return this.store(path, content, type);
    }

    /**
     * Puts a file a package brings, or a build makes, at that path on this machine, whatever its kind: a picture a
     * desktop hangs is no file a player edits, but it is one a package lays down
     * (computers/docs/design/player-systems.md).
     *
     * <p>A name of a kind the machine only ever shows of what is installed (an {@code .exe}, a {@code .bin}, an
     * {@code .inf}) keeps what was made under it as what it holds: a built program, a system's boot sector and its
     * setup's files are real files, the listing they are or text.
     *
     * <p>A network path is written on the machine that shares it, as that machine would make it: a dataset a SAMPLE
     * fills or a model a TRAIN writes goes to {@code \\data\datasets} as well as to a folder of this machine.
     */
    public ICliComputer.FsResult installFile(final String path, final String content) {
        final NetPath net = NetPath.parse(path);
        if (net != null) {
            final NetworkPathResolver.Reached reached = this.network.reach(net);
            final ICliComputer.FsResult refused = unwritable(net, reached);
            return refused != null ? refused : reached.there((remote, at) -> remote.writeMade(at, content));
        }
        return this.store(path, content, FileType.madeAs(path.replace('\\', '/'), content));
    }

    /*
     * The kind a file a player or a program of theirs writes at that path is kept as, or null when none is written
     * there. A log, a settings file and a script are the commonest things a program leaves, so one of its own is let
     * through; the system's own of those names, and those of the programs it was installed with, stay theirs.
     */
    @Nullable
    private FileType writtenAs(final String path, final String content) {
        final FileType type = FileType.of(extensionOf(path));
        if (type.userEditable()) {
            return type;
        }
        if (!LEFT_BY_PROGRAMS.contains(type)) {
            return null;
        }
        final Resolved r = this.resolve(path);
        final IOsHost host = this.osHost();
        if (r.drive() == null || r.letter() == 'C' && host != null
                && (ProgramFilesProjection.weightOf(host, r.path()) > 0
                || ProgramFilesProjection.text(host, r.path()).isPresent())) {
            return null;
        }
        return FileType.madeAs(r.path(), content);
    }

    /* Writes the file at that path on this machine's own drives, in the kind its extension says. */
    private ICliComputer.FsResult store(final String path, final String content, final FileType type) {
        final Resolved r = this.resolve(path);
        final ICliComputer.FsResult unready = unready(r);
        if (unready != null) {
            return unready;
        }
        this.heard(r);
        final DriveTable.Drive drive = r.drive();
        final String real = r.path();
        final IOsHost host = this.osHost();
        if (host != null && drive.drive() == 'C' && host.installedOs() != null
                && SettingsFiles.holdsHostname(host.installedOs().platform(), real)) {
            // The file is the machine's name: written over, the machine goes by what it says.
            return MachineHostname.set(host, content.strip().toLowerCase(Locale.ROOT))
                    ? ICliComputer.FsResult.ok("") : ICliComputer.FsResult.fail(BAD_HOSTNAME.with(path));
        }
        // Free space available, crediting back the file being overwritten so a same-size rewrite fits.
        final long oldWeight = DiskFilesystem.weightOf(drive.disk(), real);
        final DiskFilesystem.WriteResult result = DiskFilesystem.write(drive.disk(), real, type, content,
                DriveTable.freeWeightOf(drive.disk()) + oldWeight, drive.kind(), this.level.getDayTime());
        final String packed = result == DiskFilesystem.WriteResult.TOO_LARGE
                ? PackedListing.fitted(content, StoredFile.PART_CHARS) : "";
        if (packed.startsWith(PackedListing.HEAD)) {
            return ICliComputer.FsResult.fail(PROGRAM_TOO_LARGE.with(path, packed.length(),
                    StoredFile.MOST_PROGRAM_CHARS));
        }
        return written(result, drive, path, type);
    }

    /**
     * Adds that text at the end of the file at that path, making the file when there is none, without reading what it
     * already holds.
     */
    public ICliComputer.FsResult appendFile(final String path, final String content) {
        final NetPath net = NetPath.parse(path);
        if (net != null) {
            final NetworkPathResolver.Reached reached = this.network.reach(net);
            final ICliComputer.FsResult refused = unwritable(net, reached);
            return refused != null ? refused : reached.there((remote, at) -> remote.appendFile(at, content));
        }
        final Resolved r = this.resolve(path);
        final ICliComputer.FsResult unready = unready(r);
        if (unready != null) {
            return unready;
        }
        this.heard(r);
        final DriveTable.Drive drive = r.drive();
        final FileType type = this.writtenAs(path, content);
        if (type == null) {
            return ICliComputer.FsResult.fail(NOT_EDITABLE.with(path, extensionOf(path)));
        }
        final DiskFilesystem.WriteResult result = DiskFilesystem.append(drive.disk(), r.path(), type, content,
                DriveTable.freeWeightOf(drive.disk()), drive.kind(), this.level.getDayTime());
        return written(result, drive, path, type);
    }

    /** What a write or an addition answers, and what it keeps when it went through. */
    private ICliComputer.FsResult written(final DiskFilesystem.WriteResult result, final DriveTable.Drive drive,
                                          final String path, final FileType type) {
        return switch (result) {
            case OK -> {
                MachineActivity.did(this.osHost(), MachineMeter.Work.DISK_WRITE,
                        DiskFilesystem.weightOf(drive.disk(), this.resolve(path).path()));
                drive.commit().run();
                ComputerEvents.file(this.osHost(), path, false);
                yield ICliComputer.FsResult.ok(WROTE.with(path));
            }
            case INVALID_PATH, DISK_FULL, TOO_LARGE, READ_ONLY ->
                    writeFailure(result, path, TYPE_READ_ONLY.with(path, type.extension()));
        };
    }

    /** The refusal for a write that did not go through; the read-only wording differs between a write and a copy. */
    private static ICliComputer.FsResult writeFailure(final DiskFilesystem.WriteResult result, final String label,
                                                      final Text readOnlyMessage) {
        return switch (result) {
            case INVALID_PATH -> ICliComputer.FsResult.fail(INVALID_NAME.with(label));
            case DISK_FULL -> ICliComputer.FsResult.fail(DISK_FULL.with(label));
            case TOO_LARGE -> ICliComputer.FsResult.fail(TOO_LARGE.with(label, StoredFile.MOST_CHARS));
            case READ_ONLY -> ICliComputer.FsResult.fail(readOnlyMessage);
            case OK -> ICliComputer.FsResult.ok("");
        };
    }

    /** Deletes the file at that path. */
    public ICliComputer.FsResult deleteFile(final String path) {
        final NetPath net = NetPath.parse(path);
        if (net != null) {
            final NetworkPathResolver.Reached reached = this.network.reach(net);
            final ICliComputer.FsResult refused = unwritable(net, reached);
            return refused != null ? refused : reached.there(ServerCliComputer::deleteFile);
        }
        final Resolved r = this.resolve(path);
        final ICliComputer.FsResult unready = unready(r);
        if (unready != null) {
            return unready;
        }
        this.heard(r);
        final DriveTable.Drive drive = r.drive();
        final String real = r.path();
        // Reject .dat entries before attempting deletion so we surface a clear message; a file kept under such a name
        // is no item's, and goes as any other.
        final List<DiskFilesystem.FileEntry> all =
                DiskFilesystem.list(drive.disk(), FsPaths.parentDir(real), drive.kind());
        final boolean isDat = DiskFilesystem.stored(drive.disk(), real).isEmpty()
                && all.stream().anyMatch(e -> e.path().equals(real) && e.readOnly());
        if (isDat) {
            return ICliComputer.FsResult.fail(DAT_UNDELETABLE.with(path));
        }
        final boolean stored = DiskFilesystem.delete(drive.disk(), real);
        // A file the system or a program generates on the system disk is the player's to delete too.
        final IOsHost host = this.osHost();
        final boolean generated = host != null && drive.drive() == 'C'
                && ProgramFilesProjection.remove(host, drive.disk(), real);
        if (!stored && !generated) {
            return this.notThere(path, NOT_FOUND.with(path));
        }
        // The delete changed what the drive's stack carries; the owner keeps it.
        drive.commit().run();
        ComputerEvents.file(host, path, true);
        return ICliComputer.FsResult.ok(DELETED.with(path));
    }

    /** Makes a folder at that path. */
    public ICliComputer.FsResult makeDir(final String path) {
        if (path == null || path.isBlank()) {
            return ICliComputer.FsResult.fail(CliTexts.BAD_SYNTAX.text());
        }
        final NetPath net = NetPath.parse(path);
        if (net != null) {
            final NetworkPathResolver.Reached reached = this.network.reach(net);
            final ICliComputer.FsResult refused = unwritable(net, reached);
            return refused != null ? refused : reached.there(ServerCliComputer::makeDir);
        }
        final Resolved r = this.resolve(path);
        final ICliComputer.FsResult unready = unready(r);
        if (unready != null) {
            return unready;
        }
        final DriveTable.Drive drive = r.drive();
        final String real = r.path();
        if (drive.kind() != FilesystemKind.HIERARCHICAL) {
            return ICliComputer.FsResult.fail(NO_FOLDERS.text());
        }
        if (real.isEmpty()) {
            return ICliComputer.FsResult.fail(CliTexts.BAD_SYNTAX.text());
        }
        if (DriveTable.dirExists(this.osHost(), drive, real) || DiskFilesystem.exists(drive.disk(), real)) {
            return ICliComputer.FsResult.fail(ALREADY_EXISTS.with(path));
        }
        if (DiskFilesystem.mkdir(drive.disk(), real, drive.kind())) {
            drive.commit().run();
            return ICliComputer.FsResult.ok("");
        }
        return ICliComputer.FsResult.fail(CANNOT_MAKE_FOLDER.with(path));
    }

    /** Removes the folder at that path, which has to be empty and cannot be the one the caller stands in. */
    public ICliComputer.FsResult removeDir(final String path) {
        final NetPath net = NetPath.parse(path);
        if (net != null) {
            // The shared folder itself is its owner's to remove.
            if (!net.isNetwork() && !net.isHost() && net.rest().isEmpty()) {
                return ICliComputer.FsResult.fail(CliTexts.BAD_SYNTAX.text());
            }
            final NetworkPathResolver.Reached reached = this.network.reach(net);
            final ICliComputer.FsResult refused = unwritable(net, reached);
            return refused != null ? refused : reached.there(ServerCliComputer::removeDir);
        }
        final Resolved r = this.resolve(path);
        final ICliComputer.FsResult unready = unready(r);
        if (unready != null) {
            return unready;
        }
        final DriveTable.Drive drive = r.drive();
        final String real = r.path();
        if (drive.kind() != FilesystemKind.HIERARCHICAL) {
            return ICliComputer.FsResult.fail(NO_FOLDERS.text());
        }
        if (real.isEmpty()) {
            return ICliComputer.FsResult.fail(CliTexts.BAD_SYNTAX.text());
        }
        final DosPath.Location cwd = this.where.get();
        if (r.letter() == cwd.drive() && real.equals(cwd.storagePath())) {
            return ICliComputer.FsResult.fail(FOLDER_IN_USE.text());
        }
        if (!DriveTable.dirExists(this.osHost(), drive, real)) {
            return this.notThere(path, CliTexts.PATH_NOT_FOUND.text());
        }
        // DOS 'rd' refuses a non-empty directory; there is no implicit recursive delete.
        final boolean hasChildren = !DiskFilesystem.listDirs(drive.disk(), real, drive.kind()).isEmpty()
                || !DiskFilesystem.list(drive.disk(), real, drive.kind()).isEmpty();
        if (hasChildren) {
            return ICliComputer.FsResult.fail(FOLDER_NOT_EMPTY.text());
        }
        if (DiskFilesystem.rmdir(drive.disk(), real, drive.kind())) {
            drive.commit().run();
            return ICliComputer.FsResult.ok("");
        }
        return this.notThere(path, CliTexts.PATH_NOT_FOUND.text());
    }

    /** Copies a file, or a whole folder on one drive, to where it is told. */
    public ICliComputer.FsResult copyPath(final String src, final String dest) {
        final NetPath fromNet = NetPath.parse(src);
        final NetPath toNet = NetPath.parse(dest);
        if (fromNet != null || toNet != null) {
            return this.copyAcrossNetwork(src, fromNet, dest, toNet);
        }
        final Resolved s = this.resolve(src);
        final ICliComputer.FsResult sourceUnready = unready(s);
        if (sourceUnready != null) {
            return sourceUnready;
        }
        final Resolved d = this.resolve(dest);
        final ICliComputer.FsResult destUnready = unready(d);
        if (destUnready != null) {
            return destUnready;
        }
        this.heard(s);
        this.heard(d);
        MachineActivity.did(this.osHost(), MachineMeter.Work.DISK_WRITE,
                DiskFilesystem.weightOf(s.drive().disk(), s.path()));
        // A destination that is an existing directory means "copy into it", keeping the source name.
        String realDest = d.path();
        if (DriveTable.dirExists(this.osHost(), d.drive(), realDest)) {
            realDest = FsPaths.join(realDest, FsPaths.fileName(s.path()));
        }
        if (s.letter() == d.letter()) {
            final Optional<StoredFile> one = this.stored(src);
            if (one.isPresent()) {
                if (DiskFilesystem.exists(d.drive().disk(), realDest)) {
                    return alreadyThere(dest);
                }
                if (one.get().weight(DiskFilesystem.eraOf(d.drive().disk()))
                        > DriveTable.freeWeightOf(d.drive().disk())) {
                    return ICliComputer.FsResult.fail(DISK_FULL.with(dest));
                }
            }
            // Same drive: DiskFilesystem.copy handles both a single file and a whole directory subtree.
            if (DiskFilesystem.copy(s.drive().disk(), s.path(), realDest,
                    DriveTable.freeWeightOf(d.drive().disk()), s.drive().kind())) {
                s.drive().commit().run();
                ComputerEvents.file(this.osHost(), dest, false);
                return ICliComputer.FsResult.ok(COPIED.text());
            }
            return this.notTaken(s, src, dest);
        }
        // Cross-drive: copy a single file by reading the source and writing it to the destination drive.
        final Optional<String> content = DiskFilesystem.read(s.drive().disk(), s.path());
        if (content.isEmpty()) {
            return this.nothingToCarry(s, src, CROSS_COPY_FILES_ONLY);
        }
        // Writing replaces what is there, so a file already of that name is refused as the same drive refuses it.
        if (DiskFilesystem.exists(d.drive().disk(), realDest)) {
            return alreadyThere(dest);
        }
        final FileType type = keptKind(s.drive(), s.path(), realDest);
        final DiskFilesystem.WriteResult wr = DiskFilesystem.write(d.drive().disk(), realDest, type, content.get(),
                DriveTable.freeWeightOf(d.drive().disk()), d.drive().kind(), this.level.getDayTime());
        return switch (wr) {
            case OK -> {
                d.drive().commit().run();
                ComputerEvents.file(this.osHost(), dest, false);
                yield ICliComputer.FsResult.ok(COPIED.text());
            }
            case INVALID_PATH, DISK_FULL, TOO_LARGE, READ_ONLY ->
                    writeFailure(wr, dest, DESTINATION_READ_ONLY.with(dest));
        };
    }

    /**
     * A copy with a shared folder at either end: the file is read where it is and written where it goes, through each
     * machine's own drives, so a read-only share refuses the write the same way its owner's prompt would. Files only;
     * a folder is copied one file at a time.
     */
    private ICliComputer.FsResult copyAcrossNetwork(final String src, final NetPath fromNet, final String dest,
                                                    final NetPath toNet) {
        final ICliComputer.FsResult content = this.readFile(src);
        if (!content.ok()) {
            return content;
        }
        String target = dest;
        final String name = fromNet != null ? fromNet.name() : FsPaths.fileName(this.resolve(src).path());
        if (toNet != null) {
            if (this.network.dirExists(toNet)) {
                target = toNet.display() + "\\" + name;
            }
        } else {
            final Resolved d = this.resolve(dest);
            if (d.drive() != null && !d.drive().disk().isEmpty()
                    && DriveTable.dirExists(this.osHost(), d.drive(), d.path())) {
                target = d.letter() + ":\\" + FsPaths.join(d.path(), name).replace('/', '\\');
            }
        }
        if (this.exists(target)) {
            return alreadyThere(target);
        }
        /*
         * A program built here goes as it was made, though its .exe is no file a player writes; what is only shown of
         * something installed is no file to take, as on this machine's own drives.
         */
        final boolean made = FileType.of(extensionOf(name)).virtualProjection()
                && (fromNet != null || this.stored(src).isPresent());
        final String text = content.message().english();
        final ICliComputer.FsResult written = made ? this.installFile(target, text) : this.writeFile(target, text);
        return written.ok() ? ICliComputer.FsResult.ok(COPIED.text()) : written;
    }

    /**
     * What a copy or a move says when a file of that name is already where it would go. Copying on one drive has
     * always refused rather than write over it; across drives and across machines the copy is a write, which
     * replaces, so each of those asks first and says the same.
     */
    private static ICliComputer.FsResult alreadyThere(final String where) {
        return ICliComputer.FsResult.fail(NAME_TAKEN.with(where));
    }

    /** Moves a file, or a whole folder on one drive, into the folder it is told. */
    public ICliComputer.FsResult movePath(final String src, final String destDir) {
        if (NetPath.looksLike(src) || NetPath.looksLike(destDir)) {
            return ICliComputer.FsResult.fail(NO_NETWORK_MOVE.text());
        }
        final Resolved s = this.resolve(src);
        final ICliComputer.FsResult sourceUnready = unready(s);
        if (sourceUnready != null) {
            return sourceUnready;
        }
        final Resolved d = this.resolve(destDir);
        final ICliComputer.FsResult destUnready = unready(d);
        if (destUnready != null) {
            return destUnready;
        }
        this.heard(s);
        this.heard(d);
        if (!d.path().isEmpty() && !DriveTable.dirExists(this.osHost(), d.drive(), d.path())) {
            return this.notThere(destDir, CliTexts.PATH_NOT_FOUND.text());
        }
        if (s.letter() == d.letter()) {
            if (DiskFilesystem.move(s.drive().disk(), s.path(), d.path(), s.drive().kind())) {
                s.drive().commit().run();
                this.moved(src, FsPaths.join(destDir, FsPaths.fileName(s.path())));
                return ICliComputer.FsResult.ok(MOVED.text());
            }
            return this.notTaken(s, src, destDir);
        }
        // Cross-drive move = copy the file onto the destination drive, then delete the source.
        final Optional<String> content = DiskFilesystem.read(s.drive().disk(), s.path());
        if (content.isEmpty()) {
            return this.nothingToCarry(s, src, CROSS_MOVE_FILES_ONLY);
        }
        final String destPath = FsPaths.join(d.path(), FsPaths.fileName(s.path()));
        if (DiskFilesystem.exists(d.drive().disk(), destPath)) {
            return alreadyThere(destDir);
        }
        final FileType type = keptKind(s.drive(), s.path(), destPath);
        final DiskFilesystem.WriteResult wr = DiskFilesystem.write(d.drive().disk(), destPath, type, content.get(),
                DriveTable.freeWeightOf(d.drive().disk()), d.drive().kind(), this.level.getDayTime());
        if (wr != DiskFilesystem.WriteResult.OK) {
            return writeFailure(wr, destDir, DESTINATION_READ_ONLY.with(destDir));
        }
        if (!DiskFilesystem.delete(s.drive().disk(), s.path())) {
            // All or nothing: without this the file would sit on both drives while the player is told it moved.
            DiskFilesystem.delete(d.drive().disk(), destPath);
            return this.notTaken(s, src, destDir);
        }
        s.drive().commit().run();
        d.drive().commit().run();
        this.moved(src, FsPaths.join(destDir, FsPaths.fileName(s.path())));
        return ICliComputer.FsResult.ok(MOVED.text());
    }

    /**
     * Moves a file or folder the way {@code mv} does. A destination that is an existing folder takes the source
     * in under its own name; any other destination is the full new path, so the source ends up exactly there,
     * renamed on the way if its name differs. A bare name is read against the current folder, not the source's.
     */
    public ICliComputer.FsResult moveTo(final String src, final String dest) {
        if (NetPath.looksLike(src) || NetPath.looksLike(dest)) {
            return ICliComputer.FsResult.fail(NO_NETWORK_MOVE.text());
        }
        final Resolved s = this.resolve(src);
        final ICliComputer.FsResult sourceUnready = unready(s);
        if (sourceUnready != null) {
            return sourceUnready;
        }
        final Resolved d = this.resolve(dest);
        final ICliComputer.FsResult destUnready = unready(d);
        if (destUnready != null) {
            return destUnready;
        }
        if (d.path().isEmpty() || DriveTable.dirExists(this.osHost(), d.drive(), d.path())) {
            return this.movePath(src, dest);
        }
        final String parent = FsPaths.parentDir(d.path());
        final boolean parentThere = parent.isEmpty() || DriveTable.dirExists(this.osHost(), d.drive(), parent);
        if (s.letter() != d.letter() || !parentThere) {
            return this.notThere(dest, CliTexts.PATH_NOT_FOUND.text());
        }
        if (DiskFilesystem.exists(d.drive().disk(), d.path())) {
            return alreadyThere(dest);
        }
        this.heard(s);
        if (DiskFilesystem.rename(s.drive().disk(), s.path(), d.path(), s.drive().kind())) {
            s.drive().commit().run();
            this.moved(src, dest);
            return ICliComputer.FsResult.ok(MOVED.text());
        }
        return this.notTaken(s, src, dest);
    }

    /** Renames a file or folder, which stays where it is. */
    public ICliComputer.FsResult renamePath(final String src, final String newName) {
        if (newName == null || newName.isBlank() || newName.contains("/") || newName.contains("\\")) {
            return ICliComputer.FsResult.fail(CliTexts.BAD_SYNTAX.text());
        }
        final NetPath net = NetPath.parse(src);
        if (net != null) {
            // The shared folder itself keeps its name, which is its owner's to change.
            if (!net.isNetwork() && !net.isHost() && net.rest().isEmpty()) {
                return ICliComputer.FsResult.fail(CliTexts.BAD_SYNTAX.text());
            }
            final NetworkPathResolver.Reached reached = this.network.reach(net);
            final ICliComputer.FsResult refused = unwritable(net, reached);
            return refused != null ? refused : reached.there((remote, at) -> remote.renamePath(at, newName));
        }
        final Resolved s = this.resolve(src);
        final ICliComputer.FsResult unready = unready(s);
        if (unready != null) {
            return unready;
        }
        final DriveTable.Drive drive = s.drive();
        final String dest = FsPaths.join(FsPaths.parentDir(s.path()), newName);
        if (DiskFilesystem.rename(drive.disk(), s.path(), dest, drive.kind())) {
            drive.commit().run();
            this.moved(src, FsPaths.join(FsPaths.parentDir(src.replace('\\', '/')), newName));
            return ICliComputer.FsResult.ok("");
        }
        return this.notTaken(s, src, newName);
    }

    /** Whether the drive with that letter carries an installed system, which formatting it would erase. */
    public boolean holdsSystem(final char letterRaw) {
        final char letter = Character.toUpperCase(letterRaw);
        for (final DriveTable.Drive drive : DriveTable.of(this.machine, this.level).all()) {
            if (drive.drive() == letter) {
                return !OsDisks.systemsOn(drive.disk()).ids().isEmpty();
            }
        }
        return false;
    }

    /**
     * Erases a drive: the system on it, its files, the items it stores and, on a medium, the installer it was stamped
     * as. The drive the running system lives on is refused.
     */
    public ICliComputer.OpResult formatDrive(final char letterRaw) {
        final char letter = Character.toUpperCase(letterRaw);
        final IOsHost holder = this.osHost();
        if (holder != null && holder.guestRoot() != null) {
            // A guest has its folder and nothing else: the drives under it are its machine's.
            return ICliComputer.OpResult.fail(FORMAT_NO_DRIVE.with(String.valueOf(letter)));
        }
        for (final DriveTable.Drive drive : DriveTable.of(this.machine, this.level).all()) {
            if (drive.drive() != letter) {
                continue;
            }
            final ItemStack target = drive.disk();
            if (target.isEmpty()) {
                return ICliComputer.OpResult.fail(FORMAT_NOT_READY.with(String.valueOf(letter)));
            }
            final IOsHost host = this.osHost();
            if (letter == 'C' && host != null && host.hasOs()) {
                return ICliComputer.OpResult.fail(FORMAT_SYSTEM_DRIVE);
            }
            target.remove(ComputingComponents.DISK_SYSTEMS.get());
            target.remove(ComputingComponents.DISK_CONSOLE.get());
            DiskFiles.clear(target);
            DriveVolumes.erase(target);
            target.remove(ComputingComponents.DISK_PUBLIC_PERMILLE.get());
            target.remove(ComputingComponents.MEDIA_KIND.get());
            target.remove(ComputingComponents.MEDIA_PAYLOAD.get());
            target.remove(ComputingComponents.MEDIA_DATA.get());
            drive.commit().run();
            return ICliComputer.OpResult.ok(FORMATTED.with(String.valueOf(letter)));
        }
        return ICliComputer.OpResult.fail(FORMAT_NO_DRIVE.with(String.valueOf(letter)));
    }

    /* The file system a medium of that format is written in, as a Unix names it mounting one. */
    private static String mediaFileSystem(final MediaFormat format) {
        return switch (format) {
            case FLOPPY, USB -> "vfat";
            case CD -> "iso9660";
            case DVD, BLU_RAY -> "udf";
        };
    }

    /** Every drive the machine can see, the system disk first, as {@code df} shows them. */
    public List<ICliComputer.MountInfo> mounts() {
        final List<ICliComputer.MountInfo> out = new ArrayList<>();
        final Platform platform = this.platform();
        final IOsHost host = this.osHost();
        final Set<Character> opticals = host == null ? Set.of() : DriveTable.opticalLetters(host, this.level);
        // Each volume of the machine's own disks as a Linux names it, and the letter its next disk would have.
        final Map<Character, String> volumes = new HashMap<>();
        int cabled = 0;
        if (host != null && platform != null && DeviceNames.onLinux(platform)) {
            cabled = DiskTools.linuxDisks(host).nextCabled();
            for (final DiskReport.Disk disk : DiskTools.report(host, null).disks()) {
                disk.parts().stream().filter(part -> !part.letter().isEmpty())
                        .forEach(part -> volumes.put(part.letter().charAt(0), disk.linux(part.number())));
            }
        }
        int index = 0;
        int optical = 0;
        for (final DriveTable.Drive drive : DriveTable.of(this.machine, this.level).all()) {
            final ItemStack stack = drive.disk();
            final boolean ready = !stack.isEmpty();
            final long capacity;
            String type = "";
            // What an item of it takes in bytes, by the era of the disk or of the medium's format.
            long bytesPerItem = 0L;
            if (HardwareRegistry.disk(stack) instanceof DiskSpec spec) {
                capacity = DriveVolumes.usableCapacity(stack, DiskPartitions.capacityItems(stack))
                        * StorageKey.MB_EQ_PER_ITEM;
                final FileSystemType fs = DiskPartitions.fileSystemOf(stack);
                type = fs == null ? "" : fs.serializedName();
                bytesPerItem = EraStorage.bytesPerItem(spec.era());
            } else if (stack.getItem() instanceof FormattedMediaItem mediaItem) {
                capacity = mediaItem.capacityWeight();
                type = mediaFileSystem(mediaItem.format());
                bytesPerItem = EraStorage.bytesPerItem(mediaItem.era());
            } else {
                capacity = 0L;
            }
            /*
             * As the system's other tools name them: a Linux's by the disk and the partition they are, the drives in
             * its readers by the letters after its disks'; on the others the root partition by its number on the
             * first disk, an optical drive by its own, with a disc in it or not, and any other by its place.
             */
            final String device;
            if (volumes.containsKey(drive.drive())) {
                device = volumes.get(drive.drive());
            } else if (drive.drive() == 'C') {
                final PartitionEntry root = DiskPartitions.partitionOf(stack);
                device = DeviceNames.partition(platform, 0, root == null ? 1 : Math.max(1, root.number()));
            } else if (opticals.contains(drive.drive())) {
                device = DeviceNames.optical(platform, optical++);
            } else if (!volumes.isEmpty()) {
                device = LinuxDisks.cabled(cabled++);
            } else {
                device = DeviceNames.whole(platform, index);
            }
            out.add(new ICliComputer.MountInfo(drive.drive(), device, capacity,
                    ready ? DriveTable.freeWeightOf(stack) : 0L, ready, type, bytesPerItem));
            index++;
        }
        return out;
    }

    /**
     * Moves the caller to another folder: the path is read against where it stands, the folder has to be there, and
     * {@code moveTo} is handed where it landed, since where a caller stands is the caller's to keep.
     */
    public ICliComputer.FsResult changeDir(final String input, final Consumer<DosPath.Location> moveTo) {
        final DosPath.Location target = DosPath.resolve(this.where.get(), input);
        final DriveTable.Drive drive = DriveTable.of(this.machine, this.level).find(target.drive());
        if (drive == null) {
            return this.noDrive(target.drive());
        }
        if (drive.disk().isEmpty()) {
            return this.nothingIn(target.drive());
        }
        if (!DriveTable.dirExists(this.osHost(), drive, target.storagePath())) {
            return this.notThere(input, CliTexts.PATH_NOT_FOUND.text());
        }
        moveTo.accept(target);
        return ICliComputer.FsResult.ok("");
    }

    /*
     * What is answered for a path with nothing at it. Each family says it in its own words: a Unix names the path, as
     * every one of its commands does, and the others say it as {@code otherwise}.
     */
    private ICliComputer.FsResult notThere(final String path, final Text otherwise) {
        return ICliComputer.FsResult.fail(posix() ? CliTexts.NO_SUCH_FILE.with(path) : otherwise);
    }

    /*
     * Why nothing was taken from {@code src} to {@code dest} on one drive. The DOS prompt says of all of it that the
     * file is not there; a Unix says so only when it is not, and else what stood in the way: a file only shown of
     * something installed, which is nobody's to take, or a place that would not have what was brought to it.
     */
    private ICliComputer.FsResult notTaken(final Resolved from, final String src, final String dest) {
        final boolean folder = DiskFilesystem.isFolder(from.drive().disk(), from.path());
        if (!posix() || !folder && !DiskFilesystem.exists(from.drive().disk(), from.path())) {
            return posix() && this.exists(src) ? ICliComputer.FsResult.fail(NOT_PERMITTED.with(src))
                    : this.notThere(src, CliTexts.FILE_NOT_FOUND.text());
        }
        return ICliComputer.FsResult.fail((folder ? CANNOT_MAKE_FOLDER : INVALID_NAME).with(dest));
    }

    /* Why no file was read at {@code src} to be written on another drive: a folder is not carried across. */
    private ICliComputer.FsResult nothingToCarry(final Resolved from, final String src, final TextKey filesOnly) {
        final boolean folder = DiskFilesystem.isFolder(from.drive().disk(), from.path());
        return folder || !posix() ? ICliComputer.FsResult.fail(filesOnly.with(src))
                : this.exists(src) ? ICliComputer.FsResult.fail(NOT_PERMITTED.with(src))
                : this.notThere(src, filesOnly.with(src));
    }

    /* Whether the machine's system speaks as a Unix shell does, rather than as the DOS prompt. */
    private boolean posix() {
        final IOsHost host = this.osHost();
        final OsDef os = host == null ? null : host.installedOs();
        final KernelDef kernel = os == null ? null : OsRegistry.kernelOf(os);
        return kernel != null && kernel.shellFamily() == ShellFamily.POSIX;
    }

    /**
     * Moves the caller to another drive; {@code moveTo} is handed the letter it landed on, as {@link #changeDir} is
     * handed the folder.
     */
    public ICliComputer.FsResult changeDrive(final char letter, final Consumer<Character> moveTo) {
        final DriveTable.Drive drive = DriveTable.of(this.machine, this.level).find(letter);
        if (drive == null) {
            return DriveTable.missing(letter);
        }
        if (drive.disk().isEmpty()) {
            return DriveTable.notReady(letter);
        }
        moveTo.accept(Character.toUpperCase(letter));
        return ICliComputer.FsResult.ok("");
    }

    /**
     * A folder of this machine named the way a share names it, or the reason it cannot be.
     *
     * <p>The path is read against where the caller stands, so {@code pub} and {@code C:\pub} both work, and the
     * answer carries the DOS spelling because that is what a share is stored and shown as. A drive that is not
     * there, a drive with no disk and a folder that does not exist are three different answers, since they are
     * three different things to fix.
     *
     * @return the folder in DOS form, or a failure saying why it is not one
     */
    public ICliComputer.OpResult folderForShare(final String path) {
        final Resolved r = this.resolve(path);
        final ICliComputer.FsResult unready = unready(r);
        if (unready != null) {
            return ICliComputer.OpResult.fail(unready.message());
        }
        if (!r.path().isEmpty() && !DriveTable.dirExists(this.osHost(), r.drive(), r.path())) {
            return ICliComputer.OpResult.fail(NO_SUCH_FOLDER.with(path));
        }
        return ICliComputer.OpResult.ok(r.letter() + ":\\" + r.path().replace('/', '\\'));
    }

    /**
     * {@code path} written as {@code host}'s system writes paths: C:\Users\... or /home/player/...; a path inside the
     * system's drive with no drive of its own (Users/Public/...) is on C:, and on a Unix starts at the root.
     */
    public static String shown(final IOsHost host, final String path) {
        final OsDef os = host.installedOs();
        // The system's own kernel when a player's system brings one, which no registry of the mod's holds.
        final KernelDef kernel = os == null ? null : OsRegistry.kernelOf(os);
        final boolean unix = kernel != null && kernel.shellFamily() == ShellFamily.POSIX;
        final String forward = path.replace('\\', '/');
        final boolean lettered = forward.length() >= 2 && forward.charAt(1) == ':';
        if (unix) {
            final String rooted = forward.regionMatches(true, 0, "C:/", 0, 3) ? forward.substring(2) : forward;
            return rooted.startsWith("/") ? rooted : "/" + rooted;
        }
        if (lettered) {
            return forward.replace('/', '\\');
        }
        int from = 0;
        while (from < forward.length() && forward.charAt(from) == '/') {
            from++;
        }
        return "C:\\" + forward.substring(from).replace('/', '\\');
    }

    /**
     * The file of this machine that the program numbered {@code program} means by {@code path}: the one in its
     * container, for a program that runs in one.
     */
    String pathFor(final int program, final String path) {
        final IOsHost host = this.osHost();
        final MachinePrograms programs = host == null ? null : host.programs();
        return programs == null ? path : programs.pathFor(program, path);
    }

    /** Whether there is a file to read at that path. */
    public boolean exists(final String path) {
        return this.readFile(path).ok();
    }

    /** Whether there is a folder at that path on one of this machine's own drives. */
    public boolean folderExists(final String path) {
        final Resolved r = this.resolve(path);
        return unready(r) == null && DriveTable.dirExists(this.osHost(), r.drive(), r.path());
    }

    /** What the file at that path holds, or why it could not be read. */
    public ICliComputer.FsResult read(final String path) {
        return this.readFile(path);
    }

    /** Puts that text in the file at that path in place of what it held; false when it could not be written. */
    public boolean write(final String path, final String text) {
        return this.writeFile(path, text).ok();
    }

    /**
     * Adds that text at the end of the file at that path, making the file when there is none, without reading what it
     * already holds; false when it could not be written.
     */
    public boolean append(final String path, final String text) {
        return this.appendFile(path, text).ok();
    }

    /** Deletes the file at that path; false when it could not be deleted. */
    public boolean delete(final String path) {
        return this.deleteFile(path).ok();
    }

    /**
     * How many files one program may hold open at once on this machine, by its era: the older machines kept a small
     * table of open files, and later ones a larger one (estimates, to be tuned in play).
     */
    public int openFileLimit() {
        final Era era = this.machine instanceof IComputerTerminalHost host ? host.displayEra() : null;
        return era == null ? MOST_OPEN_FILES : OPEN_FILES.get(era);
    }

    /**
     * Moves the file at {@code from} to the path {@code to}, as C's rename does: renamed where it is when the folder is
     * the same, moved into the other folder and renamed there otherwise; false when it could not be.
     */
    public boolean move(final String from, final String to) {
        final String source = from.replace('\\', '/');
        final String target = to.replace('\\', '/');
        final String name = FsPaths.fileName(target);
        if (name.isBlank()) {
            return false;
        }
        final String folder = FsPaths.parentDir(target);
        if (folder.equalsIgnoreCase(FsPaths.parentDir(source))) {
            return this.renamePath(from, name).ok();
        }
        if (!this.movePath(from, folder).ok()) {
            return false;
        }
        final String moved = FsPaths.join(folder, FsPaths.fileName(source));
        return name.equals(FsPaths.fileName(source)) || this.renamePath(moved, name).ok();
    }

    /** Makes a folder at that path; false when it could not be made. */
    public boolean makeFolder(final String path) {
        return this.makeDir(path).ok();
    }

    /**
     * The names in the folder at that path, or none when it cannot be read.
     *
     * <p>A name is the whole last segment of its path, extension included, so a name handed back is one that can be
     * opened as it is. A folder's ends in a slash, because whatever walks a tree has to tell which is which, and trying
     * to open each one to find out would be a poor answer.
     */
    public List<String> list(final String path) {
        final ICliComputer.FsResult listing = this.listDisk(path);
        final List<String> names = new ArrayList<>();
        if (listing.ok()) {
            for (final ICliComputer.FsEntry entry : listing.entries()) {
                names.add(entry.isDir() ? entry.name() + "/" : entry.name());
            }
        }
        return names;
    }

    /* Told as two changes, the one gone and the one there now, so whoever keeps count of files needs only the two. */
    private void moved(final String from, final String to) {
        ComputerEvents.file(this.osHost(), from, true);
        ComputerEvents.file(this.osHost(), to, false);
    }

    /** The lowercase extension of a file path (after the last dot), or {@code ""} when it has none. */
    private static String extensionOf(final String path) {
        final int dot = path.lastIndexOf('.');
        return dot >= 0 && dot < path.length() - 1 ? path.substring(dot + 1).toLowerCase(Locale.ROOT) : "";
    }

    /*
     * The kind a file taken from {@code from} is kept as at {@code to}: its new name's, or what it is stored as when
     * both names are of a kind the machine only shows (a built program's .exe), which nothing else may write.
     */
    private static FileType keptKind(final DriveTable.Drive drive, final String from, final String to) {
        final FileType named = FileType.of(extensionOf(to));
        return named.virtualProjection() && named == FileType.of(extensionOf(from))
                ? DiskFilesystem.stored(drive.disk(), from).map(StoredFile::type).orElse(named) : named;
    }

    /**
     * How many bytes a text takes on a disk, which is what reading and writing it are priced by: counted the way the
     * disk stores it, in UTF-8, without making the bytes to count them.
     */
    static long bytesOf(final String text) {
        long bytes = 0;
        final int length = text.length();
        for (int i = 0; i < length; i++) {
            final char c = text.charAt(i);
            if (c < 0x80) {
                bytes++;
            } else if (c < 0x800) {
                bytes += 2;
            } else if (!Character.isSurrogate(c)) {
                bytes += 3;
            } else if (Character.isHighSurrogate(c) && i + 1 < length && Character.isLowSurrogate(text.charAt(i + 1))) {
                bytes += 4;
                i++;
            } else {
                // A half of a pair without its other half is written as a single replacement byte.
                bytes++;
            }
        }
        return bytes;
    }
}
