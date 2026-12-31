/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** An amount of memory in the unit a person reads it in. */
class MemorySizeTest {

    @Test
    void ofMegabytes_changesUnitAtEach1024() {
        assertEquals("640 MB", MemorySize.ofMegabytes(640));
        assertEquals("14.8 GB", MemorySize.ofMegabytes(15_104.9));
        assertEquals("64 GB", MemorySize.ofMegabytes(65_536));
        assertEquals("1.5 TB", MemorySize.ofMegabytes(1_572_864));
    }

    @Test
    void ofBytes_countsFromBytes() {
        assertEquals("0.5 MB", MemorySize.ofBytes(524_288L));
        assertEquals("0 MB", MemorySize.ofBytes(0L));
    }
}
