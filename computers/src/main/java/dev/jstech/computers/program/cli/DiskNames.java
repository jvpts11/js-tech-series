/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.os.defrag.DefragState;
import dev.jstech.computers.os.disk.DiskReport;
import dev.jstech.computers.program.cli.tab.Offered;
import dev.jstech.computers.program.cli.tab.WordAt;
import java.util.ArrayList;
import java.util.List;

/**
 * The machine's disks and partitions by the names its tools take, for finishing the name of one half typed. Read from
 * the same report the tools print.
 */
final class DiskNames {

    private static final String DEV = "/dev/";

    private DiskNames() {
    }

    /** The disks as Linux names them. */
    static Offered disks(final WordAt at) {
        return named(at, disksOf(at));
    }

    /** The partitions a tool may write a file system on: none the system is using. */
    static Offered freePartitions(final WordAt at) {
        return named(at, freePartitionsOf(at));
    }

    /** The disks as FreeBSD names them. */
    static Offered freeBsdDisks(final WordAt at) {
        return Offered.words(DiskToolLines.report(at.computer()).disks().stream()
                .map(disk -> DiskToolLines.bsdDisk(disk.index())).toList());
    }

    /** The disks as OpenBSD names them. */
    static Offered openBsdDisks(final WordAt at) {
        return Offered.words(DiskToolLines.report(at.computer()).disks().stream().map(disk -> "sd" + disk.index())
                .toList());
    }

    /**
     * The disks a live medium's session sees, which are named by the slot they are in, and the partitions it has
     * written onto them.
     */
    static Offered live(final WordAt at, final boolean partitions) {
        final List<String> disks = DiskToolLines.report(at.computer()).disks().stream()
                .map(disk -> DiskToolLines.linuxDisk(disk.slot()).substring(DEV.length())).toList();
        return named(at, partitions && at.computer().liveInstall() != null
                ? at.computer().liveInstall().deviceNames(disks) : disks);
    }

    /** The disks a repair can be asked of, as this system's own tool for it names them. */
    static Offered toRepair(final WordAt at) {
        final DefragState state = DefragState.read(at.computer().defrag(DefragState.path(DefragState.LOOK, 0)));
        final List<String> names = new ArrayList<>();
        for (int i = 0; i < state.disks().size(); i++) {
            names.add(state.look().device(i));
        }
        return Offered.words(names);
    }

    private static List<String> disksOf(final WordAt at) {
        return DiskToolLines.report(at.computer()).disks().stream()
                .map(disk -> DiskToolLines.linuxDisk(disk.index()).substring(DEV.length())).toList();
    }

    private static List<String> freePartitionsOf(final WordAt at) {
        final List<String> names = new ArrayList<>();
        for (final DiskReport.Disk disk : DiskToolLines.report(at.computer()).disks()) {
            for (final DiskReport.Part part : disk.parts()) {
                if (!part.mounted()) {
                    names.add(DiskToolLines.linuxDisk(disk.index()).substring(DEV.length()) + part.number());
                }
            }
        }
        return names;
    }

    /* Each under /dev, or by its name alone when that is how it is being typed: the tools take both. */
    private static Offered named(final WordAt at, final List<String> names) {
        final boolean bare = !at.typed().isEmpty() && !at.typed().startsWith("/");
        return Offered.words(bare ? names : names.stream().map(name -> DEV + name).toList());
    }
}
