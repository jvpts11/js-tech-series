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

import dev.jstech.computers.os.PackageManagerKind;
import dev.jstech.computers.os.Platform;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** A package manager told only to say what it would do, and one given its options before the package. */
class PackageDryRunTest {

    private CliShell shell;
    private Fake computer;

    @BeforeEach
    void setUp() {
        // The two managers alone: the whole Unix list has commands that need the game loaded.
        this.shell = new CliShell(List.of(new PackageCommands.PackageManagerCommand(PackageManagerKind.APT),
                new PackageCommands.PackageManagerCommand(PackageManagerKind.EMERGE)), 80);
        this.computer = new Fake();
    }

    @Test
    void install_withAptsSimulateBringsNothing() {
        final String said = this.said("apt install -s paint");

        assertTrue(said.contains("paint would be installed"), said);
        assertEquals(List.of(), this.computer.asked);
    }

    @Test
    void install_withEmergesPretendBringsNothing() {
        this.computer.manager = PackageManagerKind.EMERGE;

        final String said = this.said("emerge -pv paint");

        assertTrue(said.contains("paint would be installed"), said);
        assertEquals(List.of(), this.computer.asked);
    }

    @Test
    void remove_withAptsDryRunTakesNothing() {
        final String said = this.said("apt remove --dry-run vim");

        assertTrue(said.contains("vim would be removed"), said);
        assertEquals(List.of(), this.computer.asked);
    }

    @Test
    void upgrade_withAptsSimulateBringsNothing() {
        this.said("apt upgrade -s");
        assertEquals(List.of(), this.computer.asked);

        this.said("apt upgrade -y");
        assertEquals(List.of("upgrade"), this.computer.asked);
    }

    @Test
    void remove_takesThePackageNamedAfterItsOptions() {
        this.said("apt remove -y vim");

        assertEquals(List.of("remove vim"), this.computer.asked);
    }

    @Test
    void install_withAnOptionThatIsNoDryRunBringsThePackage() {
        this.said("apt install -y paint");

        assertEquals(List.of("install paint"), this.computer.asked);
    }

    private String said(final String line) {
        final StringBuilder text = new StringBuilder();
        for (final CliLine written : this.shell.run(line, this.computer).lines()) {
            text.append(written.text()).append('\n');
        }
        return text.toString();
    }

    /** A Linux computer whose Mirror has one program it lacks, and a note of what its manager was asked. */
    private static final class Fake implements ICliComputer {

        private final List<String> asked = new ArrayList<>();
        private PackageManagerKind manager = PackageManagerKind.APT;

        @Override
        public Platform platform() {
            return Platform.LINUX;
        }

        @Override
        public PackageManagerKind packageManager() {
            return this.manager;
        }

        @Override
        public boolean mirrorReachable() {
            return true;
        }

        @Override
        public List<PackageInfo> packagesAvailable() {
            return List.of(new PackageInfo("paint", "Pictures", false), new PackageInfo("vim", "An editor", true));
        }

        @Override
        public List<PackageInfo> packagesInstalled() {
            return List.of(new PackageInfo("vim", "An editor", true));
        }

        @Override
        public Installing packageInstall(final String name, final boolean ask) {
            this.asked.add("install " + name);
            return Installing.said(OpResult.ok("installed " + name));
        }

        @Override
        public OpResult packageUpdate() {
            this.asked.add("upgrade");
            return OpResult.ok("everything is up to date");
        }

        @Override
        public OpResult packageRemove(final String name) {
            this.asked.add("remove " + name);
            return OpResult.ok("removed " + name);
        }
    }
}
