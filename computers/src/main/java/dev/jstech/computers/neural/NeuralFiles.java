/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.neural;

import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.KernelDef;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ShellFamily;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.fs.MachineSeal;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * Reads and writes the AI's files (computers/docs/design/ai.md): datasets, models and checkpoints are files on the
 * network's disks, reached as a machine of the network reaches them, through its own shell. A path is the machine's
 * own ({@code C:\models\coal.mdl}, {@code /srv/models/coal.mdl}) or a network path to a share another machine opened
 * ({@code \\data\datasets\iron.ds}), which that machine writes as its own.
 */
public final class NeuralFiles {

    /* How deep a search for models goes below each disk's top folder. */
    private static final int SEARCH_DEPTH = 4;
    /* The most files a search reads on one machine, so a disk full of folders cannot stall a tick. */
    private static final int SEARCH_LIMIT = 256;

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

    /** Deletes the file at {@code path}, as node {@code via} reaches it. */
    public static boolean delete(final ServerLevel level, final NetworkUuid network, final NodeUuid via,
                                 final String path) {
        return host(level, network, via).flatMap(host -> host.inShell(level, shell ->
                shell.deleteFile(onDisk(host, path)).ok())).orElse(false);
    }

    /**
     * Every file ending in {@code .extension} the running computers of {@code network} hold on their own disks, a few
     * folders deep: a search for the models and datasets a player copied by hand, which nothing has seen yet.
     */
    public static List<Found> search(final ServerLevel level, final NetworkUuid network, final String extension) {
        final List<Found> out = new ArrayList<>();
        final String wanted = "." + extension.toLowerCase(Locale.ROOT);
        for (final NetworkHosts.Host host : NetworkHosts.on(level, network)) {
            if (!host.running()) {
                continue;
            }
            final String separator = ServerCliComputer.shellFamilyOf(host.osHost().orElse(null)) == ShellFamily.DOS
                    ? "\\" : "/";
            host.inShell(level, shell -> {
                walk(shell, "", separator, wanted, 0, out, host.node(), new int[] {0});
                return null;
            });
        }
        return out;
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

    private static void walk(final ServerCliComputer shell, final String folder, final String separator,
                             final String wanted, final int depth, final List<Found> out, final NodeUuid node,
                             final int[] read) {
        if (depth > SEARCH_DEPTH || read[0] >= SEARCH_LIMIT) {
            return;
        }
        for (final String name : shell.fileNames(folder)) {
            if (read[0]++ >= SEARCH_LIMIT) {
                return;
            }
            final String path = folder.isEmpty() ? name : folder + separator + name;
            if (name.endsWith("/")) {
                walk(shell, path.substring(0, path.length() - 1), separator, wanted, depth + 1, out, node, read);
            } else if (name.toLowerCase(Locale.ROOT).endsWith(wanted)) {
                final ICliComputer.FsResult text = shell.readFile(path);
                if (text.ok()) {
                    out.add(new Found(node, path, text.message().english()));
                }
            }
        }
    }

    /* Whether the drive {@code path} names by its letter is in {@code host} now; one that names none is its own. */
    private static boolean hasDriveOf(final ServerLevel level, final NetworkHosts.Host host, final String path) {
        return path.length() < 2 || path.charAt(1) != ':'
                || host.inShell(level, shell -> shell.listDisk(path.substring(0, 2) + "\\").ok()).orElse(false);
    }

    /*
     * Where {@code path} lies on {@code host}'s disk: as written, or by its name alone on a system that keeps files
     * without folders, MC-NET's flat store (computers/docs/design/operating-systems.md).
     */
    private static String onDisk(final NetworkHosts.Host host, final String path) {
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
     * @param via  the computer whose disk holds it
     * @param path its path there
     * @param text what it holds
     */
    public record Found(NodeUuid via, String path, String text) {
    }
}
