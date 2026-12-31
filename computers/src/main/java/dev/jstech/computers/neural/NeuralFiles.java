/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.neural;

import dev.jstech.computers.ai.WeightReading;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.machine.DriveTable;
import dev.jstech.computers.machine.NetworkPathResolver;
import dev.jstech.computers.machine.RemoteComputerService;
import dev.jstech.computers.operation.ItemWork;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.KernelDef;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ShellFamily;
import dev.jstech.computers.os.fs.CopyTiming;
import dev.jstech.computers.os.fs.DiskFiles;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.fs.MachineSeal;
import dev.jstech.computers.os.media.FormattedMediaItem;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.DosPath;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.program.cli.NetPath;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Reads and writes the AI's files (computers/docs/design/ai.md): datasets, models and checkpoints are files on the
 * network's disks, reached as a machine of the network reaches them, through its own shell. A path is the machine's
 * own ({@code C:\models\coal.mdl}, {@code /srv/models/coal.mdl}) or a network path to a share another machine opened
 * ({@code \\data\datasets\iron.ds}), which that machine writes as its own.
 */
public final class NeuralFiles {

    /* The drive a system is on, whose folders a Unix hangs from its root. */
    private static final char SYSTEM_DRIVE = 'C';

    private NeuralFiles() {
    }

    /** The computer of {@code network} that is node {@code node}, when it is loaded. */
    public static Optional<NetworkHosts.Host> host(final ServerLevel level, final NetworkUuid network,
                                                   @Nullable final NodeUuid node) {
        if (node == null) {
            return Optional.empty();
        }
        for (final NetworkHosts.Host host : NetworkHosts.on(level, network)) {
            if (host.node().equals(node)) {
                return Optional.of(host);
            }
        }
        return Optional.empty();
    }

    /** The computer of {@code network} named {@code name} (its hostname), when it is loaded. */
    public static Optional<NetworkHosts.Host> hostNamed(final ServerLevel level, final NetworkUuid network,
                                                        final String name) {
        for (final NetworkHosts.Host host : NetworkHosts.on(level, network)) {
            if (host.hostname().equalsIgnoreCase(name)) {
                return Optional.of(host);
            }
        }
        return Optional.empty();
    }

    /**
     * What the dataset, the model or the checkpoint at {@code path}, as node {@code via} reaches it, holds; empty when
     * it cannot be read, and for anything else, such as a text a player typed to pass for one.
     */
    public static Optional<String> read(final ServerLevel level, final NetworkUuid network, final NodeUuid via,
                                        final String path) {
        return host(level, network, via).flatMap(host -> host.inShell(level, shell -> {
            final String file = onDisk(host, path);
            final ICliComputer.FsResult read = shell.readFile(file);
            // Only what a machine of this world wrote: a text typed under another extension is no dataset or model.
            return read.ok() && MachineSeal.made(FileType.ofPath(file.replace('\\', '/')), read.message().english())
                    ? read.message().english() : null;
        }));
    }

    /**
     * {@code path} as a file of {@code extension}, added when its name has another or none: a dataset or a model is
     * read only from a file of its own kind, so one written under any other name would be lost.
     */
    public static String ofKind(final String path, final String extension) {
        return path.isBlank() || path.toLowerCase(Locale.ROOT).endsWith("." + extension) ? path
                : path + "." + extension;
    }

    /**
     * What the file at {@code path}, as node {@code via} reaches it, weighs, or -1 when there is none there: a look
     * that opens nothing, so the disk it is on is not heard working for it.
     */
    public static long sizeOf(final ServerLevel level, final NetworkUuid network, final NodeUuid via,
                              final String path) {
        return HostIndex.nodeOf(level, network, via).flatMap(host -> host.inShell(level, shell ->
                shell.fileSize(onDisk(host, path)))).orElse(-1L);
    }

    /**
     * Whether node {@code via} can say now what is at {@code path}: it is on the network, running, and the file is on
     * a disk of its own that is in it. One it reaches on another machine's share, or on a disk taken out for a while,
     * may only be out of reach, and says nothing.
     */
    public static boolean answers(final ServerLevel level, final NetworkUuid network, final NodeUuid via,
                                  final String path) {
        return !path.startsWith("\\\\") && HostIndex.nodeOf(level, network, via)
                .filter(host -> host.running() && host.osHost().filter(IOsHost::hasOs).isPresent()
                        && hasDriveOf(level, host, path)).isPresent();
    }

    /**
     * Writes {@code text}, a model, a dataset or a checkpoint the network's machines made, to the file at {@code path},
     * as node {@code via} reaches it, its folders made first, under the seal that says a machine wrote it.
     */
    public static boolean write(final ServerLevel level, final NetworkUuid network, final NodeUuid via,
                                final String path, final String text) {
        return host(level, network, via).flatMap(host -> host.inShell(level, shell -> {
            final String file = onDisk(host, path);
            makeFolders(shell, file);
            return shell.writeMade(file, MachineSeal.sealed(FileType.ofPath(file.replace('\\', '/')), text)).ok();
        })).orElse(false);
    }

    /**
     * How fast the file at {@code path}, as node {@code via} reaches it, reads from end to end, in megabytes a second:
     * at the pace of the drive it is on ({@link WeightReading}), wherever in its machine that drive sits, scaled as the
     * server's settings scale every drive; off a medium in a drive, at the medium's. Where nothing answers for the
     * file now, at a hard disk's.
     */
    public static double readingMbPerSecond(final ServerLevel level, final NetworkUuid network, final NodeUuid via,
                                            final String path) {
        final ItemStack drive = driveAt(level, network, via, path);
        if (HardwareRegistry.disk(drive) instanceof DiskSpec disk) {
            return WeightReading.mbPerSecond(disk.tier(), disk.era()) * ItemWork.diskScale();
        }
        return drive.getItem() instanceof FormattedMediaItem medium ? CopyTiming.mediaRate(medium.format())
                : WeightReading.mbPerSecond(StorageTier.HDD, HardwareEra.STANDARD) * ItemWork.diskScale();
    }

    /**
     * The kind of drive the file at {@code path}, as node {@code via} reaches it, is written on; a hard disk for a
     * medium, and where nothing answers for the file now.
     */
    public static StorageTier tierOf(final ServerLevel level, final NetworkUuid network, final NodeUuid via,
                                     final String path) {
        return HardwareRegistry.disk(driveAt(level, network, via, path)) instanceof DiskSpec disk ? disk.tier()
                : StorageTier.HDD;
    }

    /** Deletes the file at {@code path}, as node {@code via} reaches it. */
    public static boolean delete(final ServerLevel level, final NetworkUuid network, final NodeUuid via,
                                 final String path) {
        return host(level, network, via).flatMap(host -> host.inShell(level, shell ->
                shell.deleteFile(onDisk(host, path)).ok())).orElse(false);
    }

    /**
     * Every file ending in {@code .extension} the running computers of {@code network} hold on their own drives, in
     * whatever folder: a search for the models and datasets a player copied by hand, which nothing has seen yet. It
     * reads what each drive keeps, not its listings, so a folder of thousands of other files costs a glance each.
     */
    public static List<Found> search(final ServerLevel level, final NetworkUuid network, final String extension) {
        final List<Found> out = new ArrayList<>();
        final String wanted = "." + extension.toLowerCase(Locale.ROOT);
        for (final NetworkHosts.Host host : NetworkHosts.on(level, network)) {
            if (!host.running() || host.osHost().filter(IOsHost::hasOs).isEmpty()) {
                continue;
            }
            final boolean dos = ServerCliComputer.shellFamilyOf(host.osHost().orElse(null)) == ShellFamily.DOS;
            host.inShell(level, shell -> {
                for (final DriveTable.Drive drive : DriveTable.of(host.block(), level).all()) {
                    searchDrive(drive, host, dos, wanted, out);
                }
                return null;
            });
        }
        return out;
    }

    /**
     * Where the file at {@code path}, as node {@code via} reaches it, lies, followed over a share to the machine that
     * opened it; empty where nothing answers for it now.
     */
    public static Optional<Place> placeOf(final ServerLevel level, final NetworkUuid network, final NodeUuid via,
                                          final String path) {
        return HostIndex.nodeOf(level, network, via).flatMap(host -> host.inShell(level, shell ->
                placeUnder(level, host, shell, path)));
    }

    /** Whether any file is at {@code path}, as node {@code via} reaches it: one written there would wipe it. */
    public static boolean taken(final ServerLevel level, final NetworkUuid network, final NodeUuid via,
                                final String path) {
        return sizeOf(level, network, via, path) >= 0L || read(level, network, via, path).isPresent();
    }

    /** {@code path}, or the first of {@code path-2}, {@code path-3} and on that no file is at yet. */
    public static String free(final ServerLevel level, final NetworkUuid network, final NodeUuid via,
                              final String path) {
        final int dot = path.lastIndexOf('.');
        final boolean ending = dot > Math.max(path.lastIndexOf('/'), path.lastIndexOf('\\'));
        final String before = ending ? path.substring(0, dot) : path;
        final String after = ending ? path.substring(dot) : "";
        String at = path;
        for (int i = 2; taken(level, network, via, at); i++) {
            at = before + "-" + i + after;
        }
        return at;
    }

    /** The name a path's file goes by, without its folders and its extension. */
    public static String stem(final String path) {
        final int slash = Math.max(path.lastIndexOf('/'), path.lastIndexOf('\\'));
        final String name = path.substring(slash + 1);
        final int dot = name.lastIndexOf('.');
        return dot > 0 ? name.substring(0, dot) : name;
    }

    /** {@code path}'s folder with {@code name} in it in place of its file. */
    public static String beside(final String path, final String name) {
        final int slash = Math.max(path.lastIndexOf('/'), path.lastIndexOf('\\'));
        return slash < 0 ? name : path.substring(0, slash + 1) + name;
    }

    /*
     * Adds the files of one drive ending in {@code wanted} to {@code out}, each by the path its own computer reaches
     * it by. A guest keeps its whole tree under a folder of its machine's disk, and has only what is in there.
     */
    private static void searchDrive(final DriveTable.Drive drive, final NetworkHosts.Host host, final boolean dos,
                                    final String wanted, final List<Found> out) {
        final String root = host.block() instanceof IOsHost machine ? machine.guestRoot() : null;
        final String under = root == null ? "" : (root.startsWith("/") ? root.substring(1) : root) + "/";
        for (final String stored : DiskFiles.of(drive.disk()).files().keySet()) {
            if (!stored.toLowerCase(Locale.ROOT).endsWith(wanted) || !stored.startsWith(under)) {
                continue;
            }
            final String text = DiskFilesystem.read(drive.disk(), stored).orElse("");
            if (!MachineSeal.made(FileType.ofPath(stored), text)) {
                continue;
            }
            final DosPath.Location at = new DosPath.Location(drive.drive(),
                    List.of(stored.substring(under.length()).split("/")));
            final String path = drive.kind() != FilesystemKind.HIERARCHICAL ? stored
                    : dos || at.drive() != SYSTEM_DRIVE ? at.dosPath() : "/" + at.storagePath();
            out.add(new Found(host.node(), path, text, at));
        }
    }

    /** The disk or medium the file at {@code path}, as node {@code via} reaches it, is on; empty for no answer. */
    public static ItemStack driveAt(final ServerLevel level, final NetworkUuid network, final NodeUuid via,
                                    final String path) {
        return placeOf(level, network, via, path).map(Place::drive).orElse(ItemStack.EMPTY);
    }

    /*
     * Where {@code path} leads from {@code host}'s own shell: on the drive behind its letter, or, for a path to a
     * share, on the one behind the share, at the machine that opened it; null when it leads nowhere.
     */
    @Nullable
    private static Place placeUnder(final ServerLevel level, final NetworkHosts.Host host,
                                    final ServerCliComputer shell, final String path) {
        final NetPath net = NetPath.parse(path);
        if (net == null) {
            final DosPath.Location at = DosPath.resolve(shell.currentLocation(), onDisk(host, path));
            final DriveTable.Drive drive = DriveTable.of(host.block(), level).find(at.drive());
            return drive == null ? null : new Place(host.node(), at, drive.disk());
        }
        if (!(host.block() instanceof IComputerTerminalHost terminal)) {
            return null;
        }
        final NetworkPathResolver.Reached reached = new RemoteComputerService(terminal, level).paths().reach(net);
        return !reached.ok() ? null : reached.host().inShell(reached.level(), there ->
                placeUnder(reached.level(), reached.host(), there, reached.path())).orElse(null);
    }

    /* Whether the drive {@code path} names by its letter is in {@code host} now; one that names none is its own. */
    private static boolean hasDriveOf(final ServerLevel level, final NetworkHosts.Host host, final String path) {
        return path.length() < 2 || path.charAt(1) != ':'
                || host.inShell(level, shell -> shell.listDisk(path.substring(0, 2) + "\\").ok()).orElse(false);
    }

    /*
     * Where {@code path} lies on {@code host}'s disk: as written, or by its name alone on a system that keeps files
     * without folders, MC-NET's flat store (computers/docs/design/operating-systems.md). A path to a share is on
     * another machine's disk, so it keeps its folders whatever this one's system.
     */
    private static String onDisk(final NetworkHosts.Host host, final String path) {
        if (NetPath.looksLike(path)) {
            return path;
        }
        final OsDef system = host.osHost().map(IOsHost::installedOs).orElse(null);
        final KernelDef kernel = system == null ? null : OsRegistry.kernelOf(system);
        if (kernel == null || kernel.filesystem() == FilesystemKind.HIERARCHICAL) {
            return path;
        }
        return path.substring(Math.max(path.lastIndexOf('/'), path.lastIndexOf('\\')) + 1);
    }

    private static void makeFolders(final ServerCliComputer shell, final String path) {
        if (path.startsWith("\\\\")) {
            return; // the machine that shares the folder makes what is below it
        }
        final String separator = path.contains("\\") ? "\\" : "/";
        final String[] parts = path.split(separator.equals("\\") ? "\\\\" : "/");
        final StringBuilder folder = new StringBuilder();
        for (int i = 0; i < parts.length - 1; i++) {
            if (parts[i].isEmpty()) {
                continue;
            }
            if (i == 0 && parts[i].endsWith(":")) {
                folder.append(parts[i]);
                continue;
            }
            folder.append(folder.isEmpty() && !path.startsWith(separator) ? "" : separator).append(parts[i]);
            shell.makeDir(folder.toString());
        }
    }

    /**
     * A file a search found.
     *
     * @param via  the computer whose drive holds it
     * @param path its path there, from its drive's root
     * @param text what it holds
     * @param at   where that is, its drive and the folders down to it
     */
    public record Found(NodeUuid via, String path, String text, DosPath.Location at) {

        /** Whether {@code place}, which some path led to, is this file's. */
        public boolean isAt(final Place place) {
            return place.node().equals(via) && place.at().drive() == at.drive()
                    && place.at().storagePath().equalsIgnoreCase(at.storagePath());
        }
    }

    /**
     * Where a path leads, however it is written: from a drive's root, from the folder a shell stands in, or over a
     * share.
     *
     * @param node  the computer whose drive it is on
     * @param at    where on it, its drive and the folders down to it
     * @param drive that drive's disk or medium
     */
    public record Place(NodeUuid node, DosPath.Location at, ItemStack drive) {
    }
}
