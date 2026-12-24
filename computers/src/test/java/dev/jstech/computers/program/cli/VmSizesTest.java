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
import dev.jstech.computers.os.virt.GuestVm;
import dev.jstech.computers.os.virt.Hypervisor;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** What KVM's commands make of a size or a count typed wrong: a refusal, never the smallest there is. */
class VmSizesTest {

    private CliShell shell;
    private Fake computer;

    @BeforeEach
    void setUp() {
        this.shell = new CliShell(BuiltinCommands.all(), 60);
        this.computer = new Fake();
    }

    @Test
    void setmem_refusesAWordThatIsNoSize() {
        assertTrue(this.said("virsh setmem web lots").contains("not a size or a count: lots"));
        assertEquals(List.of(), this.computer.asked);
    }

    @Test
    void setvcpus_refusesAWordThatIsNoCount() {
        assertTrue(this.said("virsh setvcpus web two").contains("not a size or a count: two"));
        assertEquals(List.of(), this.computer.asked);
    }

    @Test
    void setmem_givesWhatWasAskedAndKeepsTheProcessors() {
        this.said("virsh setmem web 4G");
        assertEquals(List.of("RESIZE web 2 4096"), this.computer.asked);
    }

    @Test
    void virtInstall_refusesASizeItCannotRead() {
        assertTrue(this.said("virt-install --name mail --memory 2x --os-variant debian")
                .contains("not a size or a count: 2x"));
        assertEquals(List.of(), this.computer.asked);
    }

    private String said(final String line) {
        final StringBuilder text = new StringBuilder();
        for (final CliLine written : this.shell.run(line, this.computer).lines()) {
            text.append(written.text()).append('\n');
        }
        return text.toString();
    }

    /** A Linux server running KVM with one guest, and a note of what its hypervisor was asked. */
    private static final class Fake implements ICliComputer {

        private final List<String> asked = new ArrayList<>();

        @Override
        public Platform platform() {
            return Platform.LINUX;
        }

        @Override
        public Hypervisor hypervisor() {
            return Hypervisor.KVM;
        }

        @Override
        public VmView virtualMachines() {
            return new VmView("KVM", "host", 8, 16_384, 1, 1_024, 5, 13_312, 6, List.of(new GuestRow(
                    new GuestVm("web", 1, "jsc:debian", 2, 2_048, false, 0L), "Debian", "LINUX")));
        }

        @Override
        public OpResult virtual(final VmVerb verb, final String name, final String system, final int vcpus,
                                final int mb) {
            this.asked.add(verb + " " + name + " " + vcpus + " " + mb);
            return OpResult.ok("done");
        }
    }
}
