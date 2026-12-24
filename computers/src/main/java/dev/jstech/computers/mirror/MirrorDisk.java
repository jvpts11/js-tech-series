/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mirror;

import dev.jstech.computers.os.ShellFamily;
import dev.jstech.computers.os.fs.StoredFile;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.ICliComputer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/**
 * A Mirror Server's folder on its computer's disk (computers/docs/design/internet.md): {@code /srv/mirror} on Linux
 * and the BSDs, {@code C:\Mirror} on the Frames, a folder in it for each repository it holds with that repository's
 * {@link MirrorIndex}, and a line saying the last change made. The disk is the mirror: a backup keeps it, a format
 * takes it away, a restore brings it back.
 */
public final class MirrorDisk {

    /** The file at the mirror's top that says its last change. */
    public static final String LAST_CHANGE = "LastChange";
    /** The file in a repository's folder that says where it last took packages from. */
    public static final String FROM = "From";
    /** The file at the mirror's top naming the mirror it syncs from. */
    public static final String UPSTREAM = "Upstream";
    /** The folder the players' repositories are in. */
    public static final String PLAYERS = "ppa";
    /** The file in a player's repository saying who may publish to it and whether others may sync it. */
    public static final String RELEASE = "Release";
    /** A player's package file, as Virtual Studio and sgpack build one. */
    public static final String PACKAGE_SUFFIX = ".sgpack";
    private static final String UNIX_ROOT = "/srv/mirror";
    private static final String FRAMES_ROOT = "C:\\Mirror";

    private MirrorDisk() {
    }

    /** The mirror's folder on {@code shell}'s computer, as its shell writes a path. */
    public static String root(final ServerCliComputer shell) {
        return shell.shellFamily() == ShellFamily.DOS ? FRAMES_ROOT : UNIX_ROOT;
    }

    /** The folder of {@code repository} on {@code shell}'s computer; a player's under {@code ppa}. */
    public static String folder(final ServerCliComputer shell, final MirrorRepository repository) {
        return root(shell) + separator(shell) + repository.id().replace("/", separator(shell));
    }

    /** The players' repositories of the mirror on {@code shell}'s computer, in the order their folders list. */
    public static List<MirrorRepository> players(final ServerCliComputer shell) {
        final List<MirrorRepository> out = new ArrayList<>();
        for (final String name : shell.fileNames(root(shell) + separator(shell) + PLAYERS)) {
            if (name.endsWith("/")) {
                out.add(MirrorRepositories.player(name.substring(0, name.length() - 1)));
            }
        }
        return out;
    }

    /** Makes a player's repository on {@code shell}'s computer; whether it was made (false when it is there). */
    public static boolean makePlayer(final ServerCliComputer shell, final MirrorRepository repository,
                                     final Release release) {
        final String folder = folder(shell, repository);
        if (!shell.fileNames(folder).isEmpty() || shell.readFile(folder + separator(shell) + RELEASE).ok()) {
            return false;
        }
        shell.makeDir(root(shell));
        shell.makeDir(root(shell) + separator(shell) + PLAYERS);
        shell.makeDir(folder);
        return shell.writeFile(folder + separator(shell) + RELEASE, release.write()).ok();
    }

    /** Who may publish to a player's repository on {@code shell}'s computer, and whether others may sync it. */
    public static Release release(final ServerCliComputer shell, final MirrorRepository repository) {
        final ICliComputer.FsResult read = shell.readFile(folder(shell, repository) + separator(shell) + RELEASE);
        return read.ok() ? Release.read(read.message().english()) : Release.OPEN;
    }

    /**
     * Puts a player's package into {@code repository} on {@code shell}'s computer, its file beside the index; whether
     * it was written. A package longer than a file holds, as a system of many files is, takes as many files as it
     * needs, the second on numbered after the first.
     */
    public static boolean publish(final ServerCliComputer shell, final MirrorRepository repository,
                                  final MirrorIndex.Entry entry, final String packed, final MirrorChange change) {
        if (!MirrorIndex.isName(entry.name())) {
            return false;
        }
        final String file = packageFile(shell, repository, entry.name());
        int part = 0;
        int from = 0;
        do {
            final int to = endOfPart(packed, from);
            if (!shell.writeFile(partOf(file, part++), packed.substring(from, to)).ok()) {
                return false;
            }
            from = to;
        } while (from < packed.length());
        // A shorter build leaves none of the longer one's last parts behind it.
        deleteParts(shell, file, part);
        return add(shell, repository, List.of(entry), change);
    }

    /** The package file {@code name} of a player's repository on {@code shell}'s computer, or null. */
    @Nullable
    public static String readPackage(final ServerCliComputer shell, final MirrorRepository repository,
                                     final String name) {
        final String file = packageFile(shell, repository, name);
        final StringBuilder out = new StringBuilder();
        ICliComputer.FsResult read = shell.readFile(file);
        if (!read.ok()) {
            return null;
        }
        for (int part = 1; read.ok(); part++) {
            out.append(read.message().english());
            read = shell.readFile(partOf(file, part));
        }
        return out.toString();
    }

    /** Every package in the players' repositories on {@code shell}'s computer, by name; the first of a name wins. */
    public static Map<String, String> playerPackages(final ServerCliComputer shell) {
        final Map<String, String> out = new LinkedHashMap<>();
        for (final MirrorRepository player : players(shell)) {
            for (final String name : held(shell, player).keySet()) {
                final String packed = out.containsKey(name) ? null : readPackage(shell, player, name);
                if (packed != null) {
                    out.put(name, packed);
                }
            }
        }
        return out;
    }

    /** Takes the package {@code name} out of a player's repository on {@code shell}'s computer; whether it was. */
    public static boolean unpublish(final ServerCliComputer shell, final MirrorRepository repository,
                                    final String name) {
        final Map<String, MirrorIndex.Entry> held = held(shell, repository);
        if (held.remove(name) == null) {
            return false;
        }
        deleteParts(shell, packageFile(shell, repository, name), 0);
        return shell.writeFile(folder(shell, repository) + separator(shell) + MirrorIndex.FILE,
                MirrorIndex.write(held.values())).ok();
    }

    /** What the mirror on {@code shell}'s computer holds of {@code repository}, by name; empty when it holds none. */
    public static Map<String, MirrorIndex.Entry> held(final ServerCliComputer shell,
                                                      final MirrorRepository repository) {
        final ICliComputer.FsResult read = shell.readFile(folder(shell, repository) + separator(shell)
                + MirrorIndex.FILE);
        return read.ok() ? MirrorIndex.read(read.message().english()) : new LinkedHashMap<>();
    }

    /**
     * Every repository the mirror on {@code shell}'s computer holds anything of, with what it holds, then its players'
     * repositories, an empty one too, made to be published to.
     */
    public static Map<MirrorRepository, Map<String, MirrorIndex.Entry>> holdings(final ServerCliComputer shell) {
        final Map<MirrorRepository, Map<String, MirrorIndex.Entry>> out = new LinkedHashMap<>();
        for (final MirrorRepository repository : MirrorRepositories.ALL) {
            final Map<String, MirrorIndex.Entry> held = held(shell, repository);
            if (!held.isEmpty()) {
                out.put(repository, held);
            }
        }
        for (final MirrorRepository player : players(shell)) {
            out.put(player, held(shell, player));
        }
        return out;
    }

    /**
     * Puts {@code added} into {@code repository} on {@code shell}'s computer and writes {@code change} as the mirror's
     * last change; whether it was written.
     */
    public static boolean add(final ServerCliComputer shell, final MirrorRepository repository,
                              final List<MirrorIndex.Entry> added, final MirrorChange change) {
        final String folder = folder(shell, repository);
        shell.makeDir(root(shell));
        shell.makeDir(folder);
        final String path = folder + separator(shell) + MirrorIndex.FILE;
        final ICliComputer.FsResult was = shell.readFile(path);
        final String index = MirrorIndex.with(was.ok() ? was.message().english() : "", added);
        if (!shell.writeFile(path, index).ok()) {
            return false;
        }
        shell.writeFile(root(shell) + separator(shell) + LAST_CHANGE, change.write());
        shell.writeFile(folder + separator(shell) + FROM, change.write());
        return true;
    }

    /** Where {@code repository} on {@code shell}'s computer last took packages from. */
    public static MirrorChange from(final ServerCliComputer shell, final MirrorRepository repository) {
        final ICliComputer.FsResult read = shell.readFile(folder(shell, repository) + separator(shell) + FROM);
        return read.ok() ? MirrorChange.read(read.message().english()) : MirrorChange.NONE;
    }

    /** The mirror {@code shell}'s computer syncs from when told Sync now, empty when none was chosen. */
    public static String upstream(final ServerCliComputer shell) {
        final ICliComputer.FsResult read = shell.readFile(root(shell) + separator(shell) + UPSTREAM);
        return read.ok() ? read.message().english().trim() : "";
    }

    /** Makes {@code address} the mirror {@code shell}'s computer syncs from. */
    public static void setUpstream(final ServerCliComputer shell, final String address) {
        shell.makeDir(root(shell));
        shell.writeFile(root(shell) + separator(shell) + UPSTREAM, address.trim());
    }

    /** The mirror's last change, or none when nothing was ever put in it. */
    public static MirrorChange lastChange(final ServerCliComputer shell) {
        final ICliComputer.FsResult read = shell.readFile(root(shell) + separator(shell) + LAST_CHANGE);
        return read.ok() ? MirrorChange.read(read.message().english()) : MirrorChange.NONE;
    }

    /* The first file of the package {@code name} in a player's repository, or the only one of most. */
    private static String packageFile(final ServerCliComputer shell, final MirrorRepository repository,
                                      final String name) {
        return folder(shell, repository) + separator(shell) + name + PACKAGE_SUFFIX;
    }

    /* The file of a package's part {@code part}, counted from 0: its own name, then its name with .2, .3 and on. */
    private static String partOf(final String file, final int part) {
        return part == 0 ? file : file + "." + (part + 1);
    }

    /* Where the part of {@code packed} beginning at {@code from} ends: what a file holds, never inside a character. */
    private static int endOfPart(final String packed, final int from) {
        final int to = Math.min(packed.length(), from + StoredFile.MOST_CHARS);
        return to < packed.length() && Character.isHighSurrogate(packed.charAt(to - 1)) ? to - 1 : to;
    }

    /* Deletes the files of a package from part {@code first} on. */
    private static void deleteParts(final ServerCliComputer shell, final String file, final int first) {
        for (int part = first; shell.readFile(partOf(file, part)).ok(); part++) {
            if (!shell.deleteFile(partOf(file, part)).ok()) {
                return;
            }
        }
    }

    private static String separator(final ServerCliComputer shell) {
        return shell.shellFamily() == ShellFamily.DOS ? "\\" : "/";
    }

    /**
     * A player's repository's Release: who may publish to it (anyone when nobody is named) and whether other mirrors,
     * the federation's too, may sync it.
     *
     * @param publishers the names that may publish, as their packages' author is written
     * @param syncable   whether others may sync it
     */
    public record Release(List<String> publishers, boolean syncable) {

        /** A repository anyone may publish to and sync. */
        public static final Release OPEN = new Release(List.of(), true);
        private static final String PUBLISHERS = "Publishers:";
        private static final String SYNCABLE = "Syncable:";

        public Release {
            publishers = List.copyOf(publishers);
        }

        /** The Release {@code text} keeps. */
        public static Release read(final String text) {
            final List<String> names = new ArrayList<>();
            boolean syncable = true;
            for (final String line : text.split("\n")) {
                if (line.startsWith(PUBLISHERS)) {
                    for (final String name : line.substring(PUBLISHERS.length()).split(",")) {
                        if (!name.isBlank()) {
                            names.add(name.trim());
                        }
                    }
                } else if (line.startsWith(SYNCABLE)) {
                    syncable = !line.substring(SYNCABLE.length()).trim().equalsIgnoreCase("no");
                }
            }
            return new Release(names, syncable);
        }

        /** The file it is written as. */
        public String write() {
            return PUBLISHERS + " " + String.join(", ", publishers) + "\n" + SYNCABLE + " " + (syncable ? "yes" : "no")
                    + "\n";
        }

        /** Whether {@code author} may publish here. */
        public boolean admits(final String author) {
            return publishers.isEmpty() || publishers.stream().anyMatch(name -> name.equalsIgnoreCase(author));
        }
    }
}
