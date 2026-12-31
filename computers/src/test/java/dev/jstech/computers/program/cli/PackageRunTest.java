/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.os.PackageManagerKind;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.program.tty.ITtyProcess;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Several packages named on one line: each begins once the one before it is set up. */
class PackageRunTest {

    private CliShell shell;
    private Fake computer;

    @BeforeEach
    void setUp() {
        this.shell = new CliShell(List.of(new PackageCommands.PackageManagerCommand(PackageManagerKind.APT),
                new PackageCommands.PackageManagerCommand(PackageManagerKind.NIX)), 80);
        this.computer = new Fake();
    }

    @Test
    void install_ofSeveralSetsUpOneAfterTheOther() {
        final ITtyProcess run = this.shell.run("apt install -y paint vim paint", this.computer).started();

        assertNotNull(run);
        run.begin(0);
        run.advance(1, null);
        assertEquals(List.of("install paint"), this.computer.asked);
        run.advance(2, null);
        assertEquals(List.of("install paint"), this.computer.asked);
        assertFalse(run.over());

        this.computer.busy = false;
        run.advance(3, null);
        assertEquals(List.of("install paint", "install vim"), this.computer.asked);
        // The manager holds the terminal until the last package is set up, not only until it has begun.
        assertFalse(run.over());

        this.computer.busy = false;
        assertTrue(run.over());
    }

    @Test
    void install_ofSeveralBringsNoneWhenOneIsNoPackage() {
        final CliShell.Response said = this.shell.run("apt install paint nothing", this.computer);

        assertNull(said.started());
        assertEquals(1, said.lines().size());
        assertTrue(said.lines().getFirst().text().contains("nothing"), said.lines().getFirst().text());
        assertEquals(List.of(), this.computer.asked);
    }

    @Test
    void install_ofSeveralReadsEachOfNixsAttributes() {
        this.computer.manager = PackageManagerKind.NIX;
        final ITtyProcess run = this.shell.run("nix-env -iA nixos.paint nixos.vim", this.computer).started();

        assertNotNull(run);
        run.advance(1, null);
        this.computer.busy = false;
        run.advance(2, null);
        assertEquals(List.of("install paint", "install vim"), this.computer.asked);
    }

    @Test
    void interrupt_letsGoOfTheOnesThatHaveNotBegun() {
        final ITtyProcess run = this.shell.run("apt remove paint vim", this.computer).started();

        assertNotNull(run);
        run.advance(1, null);
        run.interrupt(2, null);
        this.computer.busy = false;
        run.advance(3, null);
        assertTrue(run.over());
        assertEquals(List.of("remove paint"), this.computer.asked);
    }

    /** A computer that stays busy with whatever it was last asked to set up, until it is told otherwise. */
    private static final class Fake implements ICliComputer {

        private final List<String> asked = new ArrayList<>();
        private PackageManagerKind manager = PackageManagerKind.APT;
        private boolean busy;

        private static final Set<String> SERVED = Set.of("paint", "vim");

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
        public boolean packageServed(final String name) {
            return SERVED.contains(name);
        }

        @Override
        public boolean settingUp() {
            return this.busy;
        }

        @Override
        public Installing packageInstall(final String name, final boolean ask) {
            this.asked.add("install " + name);
            this.busy = true;
            return Installing.said(OpResult.ok("installing " + name));
        }

        @Override
        public OpResult packageRemove(final String name) {
            this.asked.add("remove " + name);
            this.busy = true;
            return OpResult.ok("removing " + name);
        }
    }
}
