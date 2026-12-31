/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.ShellFamily;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The Unix systems' tools for folders: making one with those on the way to it, and counting what a tree holds. */
class PosixFileCommandsTest {

    private CliShell shell;
    private Fake computer;

    @BeforeEach
    void setUp() {
        this.shell = new CliShell(List.of(new PosixFileCommands.Mkdir(), new MachineToolCommands.Du(),
                new MachineToolCommands.Which()), 80);
        this.computer = new Fake();
    }

    @Test
    void mkdir_withParentsMakesEveryFolderOnTheWay() {
        assertEquals("", this.said("mkdir -p /srv/models/ode"));

        assertTrue(this.computer.folders.containsAll(List.of("srv", "srv/models", "srv/models/ode")),
                this.computer.folders.toString());
    }

    @Test
    void mkdir_withParentsSaysNothingOfOneAlreadyThere() {
        this.said("mkdir -p /srv/models");

        assertEquals("", this.said("mkdir -p /srv/models"));
        assertTrue(this.said("mkdir /srv/models").contains("already there"));
    }

    @Test
    void mkdir_makesEachFolderNamed() {
        this.said("mkdir /one /two");

        assertTrue(this.computer.folders.containsAll(List.of("one", "two")), this.computer.folders.toString());
    }

    @Test
    void du_countsTheFolderItIsGivenAndThoseInsideIt() {
        this.computer.folders.addAll(List.of("srv", "srv/models"));
        this.computer.files.putAll(Map.of("srv/notes.txt", 2_048L, "srv/models/ode.mdl", 4_096L, "other.txt", 9_216L));

        assertEquals("4       /srv/models\n6       /srv\n", this.said("du /srv"));
        assertEquals("6.0K    /srv\n", this.said("du -sh /srv"));
        assertTrue(this.said("du -a /srv").contains("2       /srv/notes.txt"));
    }

    @Test
    void du_ofAPathThatIsNotThereSaysSo() {
        assertTrue(this.said("du /nowhere").contains("du: /nowhere"), this.said("du /nowhere"));
    }

    @Test
    void which_saysTheFileOfACommandAndOfAnInstalledProgram() {
        assertEquals("/usr/bin/mkdir\n", this.said("which mkdir"));
        assertEquals("/usr/bin/framer\n", this.said("which framer"));
        assertEquals("notepad not found\n", this.said("which notepad"));
    }

    private String said(final String line) {
        final StringBuilder text = new StringBuilder();
        for (final CliLine written : this.shell.run(line, this.computer).lines()) {
            text.append(written.text().stripTrailing()).append('\n');
        }
        return text.toString();
    }

    /** A Linux computer with one disk, whose folders and files are kept by their paths from its root. */
    private static final class Fake implements ICliComputer {

        private final List<String> folders = new ArrayList<>();
        private final Map<String, Long> files = new TreeMap<>();

        @Override
        public String name() {
            return "TEST-PC";
        }

        @Override
        public Platform platform() {
            return Platform.LINUX;
        }

        @Override
        public ShellFamily shellFamily() {
            return ShellFamily.POSIX;
        }

        @Override
        public Era era() {
            return HardwareEra.STANDARD;
        }

        @Override
        public boolean hasFiles() {
            return true;
        }

        @Override
        public List<ProgramInfo> programs() {
            return List.of(new ProgramInfo("framer", "jsc:framer"));
        }

        @Override
        public FsResult makeDir(final String path) {
            final String at = key(path);
            if (this.folders.contains(at)) {
                return FsResult.fail(path + ": already there");
            }
            this.folders.add(at);
            return FsResult.ok("");
        }

        @Override
        public long fileSize(final String path) {
            return this.files.getOrDefault(key(path), -1L);
        }

        @Override
        public FsResult listDisk(final String path) {
            final String at = key(path);
            if (!at.isEmpty() && !this.folders.contains(at)) {
                return FsResult.fail("nothing there");
            }
            final List<FsEntry> entries = new ArrayList<>();
            for (final String folder : this.folders) {
                if (isIn(folder, at)) {
                    entries.add(new FsEntry(leaf(folder), "", 0L, false, true, 0L));
                }
            }
            for (final String file : this.files.keySet()) {
                if (isIn(file, at)) {
                    entries.add(new FsEntry(leaf(file), "", 0L, false, false, 0L));
                }
            }
            return FsResult.listing(entries);
        }

        private static boolean isIn(final String path, final String folder) {
            final int cut = path.lastIndexOf('/');
            return (cut < 0 ? "" : path.substring(0, cut)).equals(folder);
        }

        private static String leaf(final String path) {
            return path.substring(path.lastIndexOf('/') + 1);
        }

        /* A path as the drives take it, C:\\srv\\x, as srv/x. */
        private static String key(final String path) {
            return path.replace('\\', '/').replaceFirst("^[A-Za-z]:", "").replaceAll("^/+|/+$", "");
        }
    }
}
