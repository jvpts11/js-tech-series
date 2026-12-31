/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.database;

import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.fs.DatabaseFile;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.program.iql.query.IqlDialect;
import dev.jstech.core.persistence.NetworkRegistry;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * The files a network engine keeps a database in, on its servers' disks (computers/docs/design/databases.md), each
 * engine as its original names and places them: the Midsoft IQL Server's {@code shop.mdf}, a {@code shop_2.ndf} each
 * further server and {@code shop_log.ldf}; NextgreIQL's {@code base/} files and its WAL segment; YourIQL's
 * {@code shop/shop.ibd} and {@code ib_logfile0}; the Prophet Database's {@code shop01.dbf}, {@code redo01.log} and
 * {@code control01.ctl}. A data file weighs its base and its rows and kept files, grown in 64 MB steps; the items stay
 * weighed where they lie, on the servers' volumes.
 */
public final class DatabaseFiles {

    /** What a data file weighs before anything is written into it. */
    public static final long BASE_BYTES = 8L * 1024 * 1024;
    /** The step a data file grows in. */
    public static final long STEP_BYTES = 64L * 1024 * 1024;

    private DatabaseFiles() {
    }

    /** What {@code database}'s data weighs on its disks: its base and its rows and kept files, in 64 MB steps. */
    public static long dataBytes(final Database database) {
        final long used = BASE_BYTES + database.rowBytes() + database.fileBytes();
        return (used + STEP_BYTES - 1) / STEP_BYTES * STEP_BYTES;
    }

    /**
     * Writes {@code database}'s files: a data file on each of {@code servers} (the first its primary one) and its log
     * on {@code log}, in {@code dialect}'s names. Answers the servers whose file did not land, each once, in the order
     * they were tried, and none when all did: a refusal names those, and not every server that was asked.
     */
    public static List<NetworkHosts.Host> unwritten(final ServerLevel level, final Database database,
                                                    final IqlDialect dialect, final List<NetworkHosts.Host> servers,
                                                    final NetworkHosts.Host log) {
        final List<NetworkHosts.Host> failed = new ArrayList<>();
        final long perServer = servers.isEmpty() ? dataBytes(database) : dataBytes(database) / servers.size();
        for (int i = 0; i < servers.size(); i++) {
            final int place = i + 1;
            if (!written(database, servers.get(i), writeOne(level, servers.get(i),
                    pathOf(servers.get(i), dialect, database.name(), place, false),
                    new DatabaseFile(database.id(), database.name(), DatabaseFile.Kind.DATA, perServer)))) {
                failed.add(servers.get(i));
            }
        }
        if (!written(database, log, writeOne(level, log, pathOf(log, dialect, database.name(), 0, true),
                new DatabaseFile(database.id(), database.name(), DatabaseFile.Kind.LOG, BASE_BYTES)))
                && failed.stream().noneMatch(host -> host.node().equals(log.node()))) {
            failed.add(log);
        }
        return failed;
    }

    /* Notes {@code host} among the servers {@code database}'s files lie on when its file was written there. */
    private static boolean written(final Database database, final NetworkHosts.Host host, final boolean done) {
        if (done && !database.fileServers().contains(host.node().value())) {
            database.fileServers().add(host.node().value());
        }
        return done;
    }

    /**
     * Attaches to {@code network} every database whose network is gone and whose files lie on a server that is now
     * {@code network}'s, as a new Mainframe finds the databases on its servers' disks with their definitions and their
     * items; whether any was attached. A network is gone when the server's registry of networks says that nobody runs
     * it any more: one whose Mainframe is off, in a chunk not loaded or in another dimension keeps its databases.
     */
    public static boolean attachFound(final ServerLevel level, final NetworkUuid network) {
        final DatabaseStore store = DatabaseStore.of(level.getServer());
        boolean any = false;
        for (final Database database : store.all()) {
            final UUID was = database.network();
            if (network.value().equals(was)
                    || (was != null && NetworkRegistry.isRun(level.getServer(), new NetworkUuid(was)))
                    || store.named(network.value(), database.name()) != null) {
                continue;
            }
            for (final UUID server : database.fileServers()) {
                if (HostIndex.nodeOf(level, network, new NodeUuid(server)).isPresent()) {
                    database.attach(network.value());
                    any = true;
                    break;
                }
            }
        }
        if (any) {
            store.changed();
        }
        return any;
    }

    /**
     * The server holding a file of {@code database} that is away (off, unplugged, gone), for which the database is
     * Recovery Pending until it is back; null when every one is there. master is never pending: a server of it going
     * down loses only that server's items.
     */
    @Nullable
    public static String awayFileServer(final ServerLevel level, final NetworkUuid network, final Database database) {
        if (RowRunner.MASTER.equalsIgnoreCase(database.name())) {
            return null;
        }
        for (final UUID server : database.fileServers()) {
            final Optional<NetworkHosts.Host> host = HostIndex.nodeOf(level, network, new NodeUuid(server));
            if (host.isEmpty()) {
                return "?";
            }
            if (!host.get().running()) {
                return host.get().hostname();
            }
        }
        return null;
    }

    /** Deletes {@code database}'s files from {@code servers} and {@code log}, as dropping it does. */
    public static void delete(final ServerLevel level, final Database database, final IqlDialect dialect,
                              final List<NetworkHosts.Host> servers, final NetworkHosts.Host log) {
        for (int i = 0; i < servers.size(); i++) {
            final String path = pathOf(servers.get(i), dialect, database.name(), i + 1, false);
            servers.get(i).inShell(level, shell -> shell.deleteFile(path));
        }
        final String logPath = pathOf(log, dialect, database.name(), 0, true);
        log.inShell(level, shell -> shell.deleteFile(logPath));
    }

    /* The path of one file: the {@code place}th data file (1 the primary), or the log, on {@code host}'s system. */
    static String pathOf(final NetworkHosts.Host host, final IqlDialect dialect, final String database,
                         final int place, final boolean log) {
        final OsDef system = host.osHost().map(os -> os.installedOs()).orElse(null);
        final boolean frames = drives(system);
        final String name = database.toLowerCase(Locale.ROOT);
        final String file = switch (dialect) {
            case MIDSOFT -> log ? name + "_log.ldf" : place <= 1 ? name + ".mdf" : name + "_" + place + ".ndf";
            case NEXTGRE -> log ? "nx_wal" + slash(frames) + "000000010000000000000001"
                    : "base" + slash(frames) + name + slash(frames) + "16384." + place;
            case YOURIQL -> log ? "ib_logfile0"
                    : name + slash(frames) + name + (place <= 1 ? "" : "_" + place) + ".ibd";
            case PROPHET -> log ? name + slash(frames) + "redo01.log"
                    : name + slash(frames) + name + String.format(Locale.ROOT, "%02d", place) + ".dbf";
        };
        return dataDir(dialect, system) + slash(frames) + file;
    }

    /** The folder {@code dialect}'s engine keeps its data in on {@code host}, as its system writes paths. */
    public static String folderOn(final NetworkHosts.Host host, final IqlDialect dialect) {
        return dataDir(dialect, host.osHost().map(os -> os.installedOs()).orElse(null));
    }

    /* Whether {@code system} writes its paths from a drive letter: Frames, MC-DOS and MC-NET. */
    private static boolean drives(@Nullable final OsDef system) {
        return system != null && (system.platform() == Platform.FRAMES || system.platform() == Platform.MC_DOS
                || system.platform() == Platform.MC_NET);
    }

    private static String dataDir(final IqlDialect dialect, @Nullable final OsDef system) {
        if (system != null && (system.platform() == Platform.MC_DOS || system.platform() == Platform.MC_NET)) {
            // A short folder at the drive's root, as the programs of MC-DOS and MC-NET kept theirs.
            return switch (dialect) {
                case MIDSOFT -> "C:\\MSIQL\\DATA";
                case NEXTGRE -> "C:\\NEXTGRE\\DATA";
                case YOURIQL -> "C:\\YOURIQL\\DATA";
                case PROPHET -> "C:\\PROPHET\\ORADATA";
            };
        }
        final boolean frames = drives(system);
        return switch (dialect) {
            case MIDSOFT -> frames ? "C:\\Program Files\\Midsoft IQL Server\\MSIQL\\DATA" : "/var/opt/msiql/data";
            case NEXTGRE -> frames ? "C:\\Program Files\\NextgreIQL\\data" : "/var/lib/nextgreiql/data";
            case YOURIQL -> frames ? "C:\\ProgramData\\YourIQL\\Data" : "/var/lib/youriql";
            case PROPHET -> frames ? "C:\\app\\prophet\\oradata" : "/u01/app/prophet/oradata";
        };
    }

    private static String slash(final boolean frames) {
        return frames ? "\\" : "/";
    }

    /**
     * Writes a file the engine makes beside its data (a backup set, an unplugged catalogue) on {@code host}, through
     * its own shell with its folders made first; whether it was written. A text longer than a file holds goes on in
     * the files after it ({@link FileParts}); when it does not all fit, what was there before stays.
     */
    public static boolean writeText(final ServerLevel level, final NetworkHosts.Host host, final String path,
                                    final String text) {
        final List<String> parts = FileParts.of(text);
        if (parts.size() > FileParts.MOST) {
            return false;
        }
        return host.inShell(level, shell -> {
            makeFolders(shell, path);
            final String before = parts.size() > 1 ? readParts(shell, path) : null;
            final int written = writeParts(shell, path, parts);
            if (written == parts.size()) {
                // What a longer text left after this one's last file is no part of it.
                deleteParts(shell, path, written);
                return true;
            }
            if (before == null) {
                for (int part = 0; part < written; part++) {
                    shell.deleteFile(FileParts.pathOf(path, part));
                }
            } else {
                deleteParts(shell, path, writeParts(shell, path, FileParts.of(before)));
            }
            return false;
        }).orElse(false);
    }

    /** What the file at {@code path} on {@code host} holds, with the files it goes on in, or null when unreadable. */
    @Nullable
    public static String readText(final ServerLevel level, final NetworkHosts.Host host, final String path) {
        return host.inShell(level, shell -> readParts(shell, path)).orElse(null);
    }

    /** A path in the folder {@code dialect}'s engine keeps its data in on {@code host}, with {@code name} last. */
    public static String inDataFolder(final NetworkHosts.Host host, final IqlDialect dialect, final String name) {
        final String folder = folderOn(host, dialect);
        return folder + (folder.contains("\\") ? "\\" : "/") + name;
    }

    /* Writes one file through its server's own shell, its folders made first; whether it was written. */
    private static boolean writeOne(final ServerLevel level, final NetworkHosts.Host host, final String path,
                                    final DatabaseFile file) {
        return host.inShell(level, shell -> {
            makeFolders(shell, path);
            return shell.writeMade(path, file.write()).ok();
        }).orElse(false);
    }

    /* Writes {@code parts} one after another from {@code path}; how many were written before one was refused. */
    private static int writeParts(final ServerCliComputer shell, final String path, final List<String> parts) {
        int written = 0;
        while (written < parts.size()
                && shell.writeMade(FileParts.pathOf(path, written), parts.get(written)).ok()) {
            written++;
        }
        return written;
    }

    /*
     * The text kept from {@code path} on, each full file going on in the next; null when the first cannot be read. One
     * whose later files are gone comes back cut short, which whoever reads it finds is no whole set.
     */
    @Nullable
    private static String readParts(final ServerCliComputer shell, final String path) {
        final StringBuilder text = new StringBuilder();
        for (int part = 0; part < FileParts.MOST; part++) {
            final ICliComputer.FsResult read = shell.readFile(FileParts.pathOf(path, part));
            if (!read.ok()) {
                // A text that just fills its last file has none after it.
                return part == 0 ? null : text.toString();
            }
            final String held = read.message().english();
            text.append(held);
            if (!FileParts.full(held)) {
                break;
            }
        }
        return text.toString();
    }

    /* Deletes the files a text went on in from the one number {@code first}, counted from 0, never its first. */
    private static void deleteParts(final ServerCliComputer shell, final String path, final int first) {
        for (int part = Math.max(1, first); part < FileParts.MOST; part++) {
            final String at = FileParts.pathOf(path, part);
            if (!shell.readFile(at).ok() || !shell.deleteFile(at).ok()) {
                return;
            }
        }
    }

    /** Makes every folder on the way to {@code path} through {@code shell}, a drive letter left as it is. */
    public static void makeFolders(final ServerCliComputer shell, final String path) {
        final String separator = path.contains("\\") ? "\\" : "/";
        final String[] parts = path.split(separator.equals("\\") ? "\\\\" : "/");
        final StringBuilder folder = new StringBuilder();
        for (int i = 0; i < parts.length - 1; i++) {
            if (i > 0 || !parts[i].isEmpty()) {
                folder.append(i == 0 && parts[i].endsWith(":") ? parts[i] : separator + parts[i]);
                if (i == 0 && parts[i].endsWith(":")) {
                    continue;
                }
                shell.makeDir(folder.toString());
            }
        }
    }
}
