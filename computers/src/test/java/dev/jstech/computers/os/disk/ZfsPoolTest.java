/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.disk;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.os.Platform;
import java.util.List;
import org.junit.jupiter.api.Test;

/** The one name each tool gives a ZFS pool, and the disks a new one is asked of. */
class ZfsPoolTest {

    private static final DiskReport REPORT = new DiskReport(List.of(
            disk(0, part(1, "zfs", "", true)), disk(1, part(1, "zfs", "tank", false)),
            disk(2, part(1, "zfs", "", false)), disk(3, part(1, "ufs", "", false))), "");

    @Test
    void of_namesEachPoolByItsLabelItsFamilyOrItsDevice() {
        assertEquals(List.of("rpool", "tank", "c0t2d0s0"), names(Platform.SOLARIX));
        assertEquals(List.of("zroot", "tank", "ada2p1"), names(Platform.FREEBSD));
    }

    @Test
    void member_readsAWholeDiskAndAPartitionByTheSystemsOwnNames() {
        assertEquals(new ZfsPool.Member(1, ZfsPool.Member.WHOLE), ZfsPool.member(REPORT, Platform.SOLARIX, "c0t1d0"));
        assertEquals(new ZfsPool.Member(1, 1), ZfsPool.member(REPORT, Platform.SOLARIX, "/dev/dsk/c0t1d0s0"));
        assertEquals(new ZfsPool.Member(2, ZfsPool.Member.WHOLE), ZfsPool.member(REPORT, Platform.FREEBSD, "ada2"));
        assertEquals(new ZfsPool.Member(2, 1), ZfsPool.member(REPORT, Platform.FREEBSD, "/dev/ada2p1"));
        assertNull(ZfsPool.member(REPORT, Platform.FREEBSD, "ada9"));
    }

    @Test
    void nameable_refusesWhatZpoolReadsAsAWordOfItsOwn() {
        assertTrue(ZfsPool.nameable("tank"));
        assertTrue(ZfsPool.nameable("ores_2"));
        assertFalse(ZfsPool.nameable("mirror"));
        assertFalse(ZfsPool.nameable("2tank"));
        assertFalse(ZfsPool.nameable("a:b"));
        assertFalse(ZfsPool.nameable(""));
    }

    @Test
    void pool_travelsWithItsNameAndItsMirror() {
        final ZfsPool.Member first = new ZfsPool.Member(1, ZfsPool.Member.WHOLE);
        final DiskCommand alone = DiskCommand.parse(DiskCommand.pool("tank", first, null));
        assertEquals("tank", alone.poolName());
        assertEquals(-1L, alone.number());
        assertNull(alone.poolMirror());

        final ZfsPool.Member second = new ZfsPool.Member(2, 3);
        final DiskCommand mirrored = DiskCommand.parse(DiskCommand.pool("tank", first, second));
        assertEquals("tank", mirrored.poolName());
        assertEquals(second, mirrored.poolMirror());
    }

    private static List<String> names(final Platform platform) {
        return ZfsPool.of(REPORT, platform).stream().map(ZfsPool::name).toList();
    }

    private static DiskReport.Disk disk(final int index, final DiskReport.Part part) {
        return new DiskReport.Disk(index, index, "Seegate", 80_000L, PartitionScheme.GPT, List.of(part));
    }

    private static DiskReport.Part part(final int number, final String fs, final String label, final boolean mounted) {
        return new DiskReport.Part(number, 1L, 79_000L, 0L, fs, label, PartitionRole.DATA, false, mounted, "");
    }
}
