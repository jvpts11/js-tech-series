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
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.os.PackageManagerKind;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.ShellFamily;
import dev.jstech.computers.wan.FederatedNetwork;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** net's words about the networks federated with the computer's own. */
class NetCommandTest {

    private CliShell shell;
    private Fake computer;

    private static final FederatedNetwork OLD_IRON = new FederatedNetwork("Old Iron", "old-iron.com", "203.0.113.4",
            1, 512, 0, 7, List.of("see", "take"));
    private static final FederatedNetwork ATTIC = new FederatedNetwork("Attic", "attic.com", "", 2, 0.2, 150,
            FederatedNetwork.UNSEEN, List.of());

    @BeforeEach
    void setUp() {
        this.shell = new CliShell(BuiltinCommands.all(), 60);
        this.computer = new Fake();
    }

    @Test
    void list_givesEachNetworkALineInColumns() {
        this.computer.networks.add(OLD_IRON);
        this.computer.networks.add(ATTIC);
        assertEquals("Old Iron  old-iron.com  512 it/t\nAttic     attic.com     0.2 it/t\n", this.said("net list"));
    }

    @Test
    void list_ofNoneSaysSo() {
        assertTrue(this.said("net list").contains("federated with no other"), this.said("net list"));
    }

    @Test
    void show_answersForTheNetworkNamedByItsNameOrItsDomain() {
        this.computer.networks.add(OLD_IRON);
        for (final String line : List.of("net show \"Old Iron\"", "net show old-iron.com", "net \"Old Iron\"")) {
            final String said = this.said(line);
            assertTrue(said.contains("203.0.113.4") && said.contains("see, take"), line + ": " + said);
            assertFalse(said.contains("mainframe"), line + " is not this network's own summary: " + said);
        }
    }

    @Test
    void show_ofANetworkThatShowsNothingSaysSo() {
        this.computer.networks.add(ATTIC);
        final String said = this.said("net show Attic");
        assertTrue(said.contains("not shown to this network") && said.contains("150 ms"), said);
    }

    @Test
    void show_ofAStrangerNamesNoOther() {
        this.computer.networks.add(OLD_IRON);
        assertTrue(this.said("net show Nowhere").contains("no network called Nowhere"), this.said("net show Nowhere"));
    }

    private String said(final String line) {
        final StringBuilder text = new StringBuilder();
        for (final CliLine written : this.shell.run(line, this.computer).lines()) {
            text.append(written.text()).append('\n');
        }
        return text.toString();
    }

    /** A Debian computer on a network of its own. */
    private static final class Fake implements ICliComputer {

        private final List<FederatedNetwork> networks = new ArrayList<>();

        @Override
        public String name() {
            return "LAB";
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

        @Override
        public boolean onNetwork() {
            return true;
        }

        @Override
        public NetSummary network() {
            return new NetSummary(true, 1, 1, 0, 0, true);
        }

        @Override
        public List<FederatedNetwork> federatedNetworks() {
            return this.networks;
        }
    }
}
