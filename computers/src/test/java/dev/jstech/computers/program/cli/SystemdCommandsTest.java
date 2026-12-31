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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** systemd's tools on a Linux: a unit that is not there is said so, and the computer is named through hostnamectl. */
class SystemdCommandsTest {

    private CliShell shell;
    private Fake computer;

    @BeforeEach
    void setUp() {
        this.shell = new CliShell(SystemdCommands.all(), 100);
        this.computer = new Fake();
    }

    @Test
    void systemctl_enablingAUnitWithNoFileSaysSo() {
        assertEquals("Failed to enable unit: Unit file netdesk-agent.service does not exist.\n",
                this.said("systemctl enable --now netdesk-agent"));
        assertEquals("Failed to disable unit: Unit file netdesk-agent.service does not exist.\n",
                this.said("systemctl disable netdesk-agent"));
    }

    @Test
    void hostnamectl_saysWhatTheComputerIsCalledAndNamesIt() {
        assertTrue(this.said("hostnamectl").startsWith(" Static hostname: test-pc\n"), this.said("hostnamectl"));

        assertEquals("", this.said("hostnamectl set-hostname works-1"));

        assertEquals("works-1\n", this.said("hostnamectl hostname"));
    }

    @Test
    void hostnamectl_refusesANameNoComputerMayHave() {
        assertTrue(this.said("hostnamectl set-hostname -works-").contains("Invalid static hostname '-works-'"));
        assertEquals("test-pc\n", this.said("hostnamectl hostname"));
    }

    private String said(final String line) {
        final StringBuilder text = new StringBuilder();
        for (final CliLine written : this.shell.run(line, this.computer).lines()) {
            text.append(written.text()).append('\n');
        }
        return text.toString();
    }

    /** A Debian computer that has a name and no unit of its player's. */
    private static final class Fake implements ICliComputer {

        private String hostname = "test-pc";

        @Override
        public String name() {
            return "TEST-PC";
        }

        @Override
        public String hostname() {
            return this.hostname;
        }

        @Override
        public boolean setHostname(final String name) {
            this.hostname = name;
            return true;
        }

        @Override
        public Platform platform() {
            return Platform.LINUX;
        }

        @Override
        public PackageManagerKind packageManager() {
            return PackageManagerKind.APT;
        }

        @Override
        public ShellFamily shellFamily() {
            return ShellFamily.POSIX;
        }

        @Override
        public Era era() {
            return HardwareEra.STANDARD;
        }
    }
}
