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
import dev.jstech.computers.os.devices.DeviceMap;
import dev.jstech.computers.os.proc.LiveProcess;
import dev.jstech.computers.os.proc.ProcessDef;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.text.Text;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** PK-UX's own tools for the machine under it, and the columns of its glance. */
class PkuxCommandsTest {

    private CliShell shell;
    private Fake computer;

    @BeforeEach
    void setUp() {
        this.shell = new CliShell(BuiltinCommands.all(), 110);
        this.computer = new Fake();
    }

    @Test
    void machinfo_countsTheProcessorsOfAKind() {
        final String said = this.said("machinfo");
        assertTrue(said.contains("  2 Itanic 9500\n"), said);
        assertTrue(said.contains("Memory: 16384 MB (16.00 GB)"), said);
        assertTrue(said.contains("Model:    \"NS16200 board\""), said);
        assertTrue(said.contains("Nodename: works-hp"), said);
    }

    @Test
    void bdf_saysEachFileSystemInKilobytes() {
        assertTrue(this.said("bdf").contains("/dev/vg00"), this.said("bdf"));
        assertTrue(this.said("bdf").contains(" 25% /"), this.said("bdf"));
    }

    @Test
    void ioscan_listsOneClassWhenAskedForIt() {
        final String disks = this.said("ioscan -fnC disk");
        assertTrue(disks.contains("0/1/1/0.0") && disks.contains("300 GB SAS"), disks);
        assertFalse(disks.contains("processor"), disks);
        assertTrue(this.said("ioscan").contains("processor"), this.said("ioscan"));
    }

    @Test
    void kctune_listsTheTunablesAndRefusesToSetOne() {
        assertTrue(this.said("kctune").contains("maxfiles"), this.said("kctune"));
        assertEquals("ERROR: There is no tunable named 'nosuch'.\n", this.said("kctune nosuch"));
        assertTrue(this.said("kctune nproc=9000").contains("not set by hand"), this.said("kctune nproc=9000"));
    }

    @Test
    void glance_keepsItsColumnsApartWhateverTheNames() {
        final String[] lines = this.said("glance").split("\n");
        assertTrue(lines[0].startsWith("GlancePlus "), lines[0]);
        final int pid = lines[5].indexOf("PID") + "PID".length();
        assertEquals("77", lines[6].substring(0, pid).trim().replaceAll(".*\\s", ""), lines[6]);
        assertEquals("4001", lines[7].substring(0, pid).trim().replaceAll(".*\\s", ""), lines[7]);
        assertFalse(lines[7].contains("jsc:"), lines[7]);
    }

    private String said(final String line) {
        final StringBuilder text = new StringBuilder();
        for (final CliLine written : this.shell.run(line, this.computer).lines()) {
            text.append(written.text()).append('\n');
        }
        return text.toString();
    }

    /** An Itanic server on PK-UX with two processors and a disk a quarter full. */
    private static final class Fake implements ICliComputer {

        @Override
        public String name() {
            return "WORKS-HP";
        }

        @Override
        public String hostname() {
            return "works-hp";
        }

        @Override
        public Platform platform() {
            return Platform.PK_UX;
        }

        @Override
        public PackageManagerKind packageManager() {
            return PackageManagerKind.SWINSTALL;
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
        public MemoryUse memory() {
            return new MemoryUse(16_384, 4_096, 0L);
        }

        @Override
        public SystemInfo systemInfo() {
            return new SystemInfo("pk_ux_11i_v3", "PK-UX 11i v3", "PK-UX B.11.31", "works-hp", "sh", "", "console", "",
                    16_384, 0L, 0L, 0, 0L);
        }

        @Override
        public List<MountInfo> mounts() {
            return List.of(new MountInfo('C', "vg00", 1_000_000L, 750_000L, true));
        }

        @Override
        public List<LiveProcess> liveProcesses() {
            return List.of(process(77, "/sbin/init", 9), process(4_001, "jsc:integrity_vm_manager", 5));
        }

        @Override
        public DeviceMap devices() {
            final Text cpu = Text.literal("Itanic 9500");
            return new DeviceMap("works-hp", Text.literal("NS16200 board"), List.of(cpu, cpu), List.of(),
                    List.of(Text.literal("300 GB SAS")), List.of(), List.of(), DeviceMap.PortFamily.USB, List.of(),
                    List.of(Text.literal("Gigabit Ethernet")), List.of());
        }

        private static LiveProcess process(final int pid, final String image, final int cpu) {
            return new LiveProcess(pid, 0, image, image, "root", "", ProcessDef.Group.SYSTEM, cpu, 2_048L, 0, 0, 0, "",
                    0, ProcessDef.Role.NONE);
        }
    }
}
