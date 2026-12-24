/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli.tab;

import dev.jstech.computers.machine.MachineListing;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.program.cli.ByNameProgram;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.program.cli.MegashellLine;
import dev.jstech.computers.program.cli.PosixPath;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The files and folders a half-typed path can go on to: those of the folder typed so far, wherever it is, the folder
 * the prompt stands in when none is typed. One folder is listed, as the command that lists it would, and no more.
 */
final class FileChoices {

    /* The folder above, and the player's home as a Unix writes it: neither is in any listing. */
    private static final String UP = "..";
    private static final String HOME = "~";
    /*
     * The most files opened to see whether they are programs. A Unix tells a program by what is in it and not by its
     * name, and a folder full of files with no ending is not worth reading whole for one word.
     */
    private static final int MOST_READ = 64;
    /* What a DOS prompt runs by name: a batch file, a built program and a listing. */
    private static final List<String> DOS_RUNS = List.of(".bat", ".cmd", "." + MachineListing.EXECUTABLE,
            "." + MachineListing.EXTENSION);

    private FileChoices() {
    }

    /** The ways {@code typed}, what is typed after {@link Offered.Files#lead}, goes on to a file {@code wanted}. */
    static List<LineChoice> of(final ICliComputer computer, final LineRules rules, final String typed,
                               final Offered.Files wanted) {
        if (rules.lettered() && typed.startsWith("/")) {
            // On this family what begins with a stroke is a switch.
            return List.of();
        }
        if (!rules.lettered() && typed.equals(HOME) && computer.liveInstall() == null) {
            return List.of(new LineChoice(wanted.lead() + HOME + rules.separator(), true, HOME + rules.separator()));
        }
        final int cut = cut(typed, rules);
        final String folder = typed.substring(0, cut);
        final String name = typed.substring(cut);
        final List<LineChoice> out = new ArrayList<>();
        int read = 0;
        for (final String each : names(computer, rules, folder)) {
            final boolean isFolder = each.endsWith("/");
            final String bare = isFolder ? each.substring(0, each.length() - 1) : each;
            if (bare.isEmpty() || !rules.begins(bare, name) || bare.startsWith(".") && !name.startsWith(".")) {
                continue;
            }
            if (isFolder) {
                out.add(folder(wanted, folder, bare, rules));
            } else if (wanted.kind() == Offered.Kind.FILES && wanted.takes(bare)
                    || wanted.kind() == Offered.Kind.PROGRAMS && read++ < MOST_READ && runs(computer, folder, bare)) {
                out.add(new LineChoice(wanted.lead() + folder + bare, false, bare));
            }
        }
        if (name.equals(UP)) {
            out.add(folder(wanted, folder, UP, rules));
        }
        return out;
    }

    private static LineChoice folder(final Offered.Files wanted, final String folder, final String name,
                                     final LineRules rules) {
        return new LineChoice(wanted.lead() + folder + name + rules.separator(), true, name + rules.separator());
    }

    /* Where the last name of a path begins: past its last stroke, or past a drive's letter with none after it. */
    private static int cut(final String typed, final LineRules rules) {
        for (int i = typed.length() - 1; i >= 0; i--) {
            if (rules.divides(typed.charAt(i)) || rules.lettered() && i == 1 && typed.charAt(i) == ':') {
                return i + 1;
            }
        }
        return 0;
    }

    /* What is in that folder, each folder in it with a stroke at its end. */
    private static List<String> names(final ICliComputer computer, final LineRules rules, final String folder) {
        if (computer.liveInstall() != null) {
            return computer.liveInstall().namesIn(folder);
        }
        if (rules.lettered()) {
            return computer.fileNames(folder);
        }
        final List<String> names = new ArrayList<>(computer.fileNames(PosixPath.typed(computer, folder)));
        if (folder.equals("/" + computer.tree().mounts() + "/")) {
            // The other drives stand there by their letters, and are no folders of the disk they stand on.
            for (final ICliComputer.MountInfo mount : computer.mounts()) {
                if (mount.ready() && mount.drive() != PosixPath.SYSTEM_DRIVE) {
                    names.add(String.valueOf(mount.drive()).toLowerCase(Locale.ROOT) + "/");
                }
            }
        }
        return names;
    }

    /* Whether the prompt runs the file by that name. */
    private static boolean runs(final ICliComputer computer, final String folder, final String name) {
        final String lower = name.toLowerCase(Locale.ROOT);
        if (computer.platform() == Platform.MC_DOS || computer.platform() == Platform.FRAMES
                || computer.platform() == Platform.MC_NET) {
            return DOS_RUNS.stream().anyMatch(lower::endsWith)
                    || computer.megashell() && lower.endsWith(MegashellLine.SCRIPT_EXTENSION);
        }
        return ByNameProgram.runsAt(computer, folder + name);
    }
}
