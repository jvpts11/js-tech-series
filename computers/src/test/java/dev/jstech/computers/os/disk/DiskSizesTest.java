/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.disk;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

final class DiskSizesTest {

    @Test
    void even_keepsOneFigureAfterThePointPastMegabytes() {
        assertEquals("512 MB", DiskSizes.even(512L));
        assertEquals("32.0 GB", DiskSizes.even(32_768L));
        assertEquals("136.7 GB", DiskSizes.even(140_000L));
        assertEquals("2.0 PB", DiskSizes.even(2_147_483_648L));
    }

    @Test
    void said_leavesOutAPointThatSaysNothing() {
        assertEquals("0 MB", DiskSizes.said(0L));
        assertEquals("16 GB", DiskSizes.said(16_384L));
        assertEquals("1.5 TB", DiskSizes.said(1_572_864L));
        assertEquals("2 PB", DiskSizes.said(2_147_483_648L));
    }
}
