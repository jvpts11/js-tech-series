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
import dev.jstech.computers.os.ShellFamily;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Solarix's pkgadd given a folder for its device: the disc in the drive. */
class PkgaddFromDiscTest {

    private final List<String> added = new ArrayList<>();

    @Test
    void pkgadd_addsTheOnePackageOfADiscWithNoNameAsked() {
        this.said("pkgadd -d /cdrom", "utadm");
        assertEquals(List.of("utadm"), this.added);
    }

    @Test
    void pkgadd_addsTheOneNamedOfSeveral() {
        this.said("pkgadd -d /cdrom/cdrom0 vim", "utadm", "vim");
        assertEquals(List.of("vim"), this.added);
    }

    @Test
    void pkgadd_listsADiscOfSeveralAndAddsNone() {
        final String said = this.said("pkgadd -d /cdrom", "utadm", "vim");
        assertTrue(said.contains("  1  utadm") && said.contains("  2  vim"), said);
        assertEquals(List.of(), this.added);
    }

    @Test
    void pkgadd_saysADriveIsEmpty() {
        assertTrue(this.said("pkgadd -d /cdrom").contains("no packages were found in </cdrom>"));
    }

    private String said(final String line, final String... onDisc) {
        final CliShell shell = new CliShell(List.of(new PackageCommands.PackageManagerCommand(
                PackageManagerKind.PKGADD)), 100);
        final StringBuilder out = new StringBuilder();
        for (final CliLine one : shell.run(line, new Sun(this.added, List.of(onDisc))).lines()) {
            out.append(one.text()).append('\n');
        }
        return out.toString();
    }

    /** A Solarix 9 machine with a disc of those packages in its drive. */
    private record Sun(List<String> added, List<String> onDisc) implements ICliComputer {

        @Override
        public Platform platform() {
            return Platform.SOLARIX;
        }

        @Override
        public PackageManagerKind packageManager() {
            return PackageManagerKind.PKGADD;
        }

        @Override
        public ShellFamily shellFamily() {
            return ShellFamily.POSIX;
        }

        @Override
        public Era era() {
            return HardwareEra.TRANSITION;
        }

        @Override
        public List<ProgramInfo> programsOnMedia() {
            return this.onDisc.stream().map(name -> new ProgramInfo(name, "jsc:" + name)).toList();
        }

        @Override
        public OpResult install(final String programId) {
            this.added.add(programId);
            return OpResult.ok(Text.literal("Setting up " + programId));
        }
    }
}
