/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.disk;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class LinuxDisksTest {

    @Test
    void of_countsEachKindByItself() {
        final LinuxDisks disks = LinuxDisks.of(List.of(false, true, false, true));
        assertEquals(List.of("sda", "nvme0n1", "sdb", "nvme1n1"), disks.names());
        assertEquals("sdc", disks.name(4));
    }

    @Test
    void partition_ofADiskNamedWithANumberHasALetterBetween() {
        assertEquals("sda1", LinuxDisks.partition("sda", 1));
        assertEquals("nvme0n1p2", LinuxDisks.partition("nvme0n1", 2));
    }

    @Test
    void diskOf_readsADiskAndItsPartition() {
        assertEquals("sdb", LinuxDisks.diskOf("/dev/sdb1"));
        assertEquals("nvme0n1", LinuxDisks.diskOf("nvme0n1p12"));
        assertEquals("nvme0n1", LinuxDisks.diskOf("/dev/nvme0n1"));
        assertEquals("", LinuxDisks.diskOf("/dev/tty1"));
        assertEquals("", LinuxDisks.diskOf("-l"));
    }

    @Test
    void numberOf_isThePartitionAloneAndNotTheDisks() {
        assertEquals(1, LinuxDisks.numberOf("sdb1"));
        assertEquals(12, LinuxDisks.numberOf("/dev/nvme0n1p12"));
        assertEquals(-1, LinuxDisks.numberOf("nvme0n1"));
        assertEquals(-1, LinuxDisks.numberOf("sda99999"));
    }

    @Test
    void indexOf_findsTheDiskInTheMachinesOrder() {
        final LinuxDisks disks = LinuxDisks.of(List.of(false, true));
        assertEquals(1, disks.indexOf("/dev/nvme0n1p1"));
        assertEquals(0, disks.indexOf("sda"));
        assertEquals(-1, disks.indexOf("sdb"));
    }
}
