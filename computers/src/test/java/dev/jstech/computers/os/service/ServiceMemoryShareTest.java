/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** What a unit's MemoryMax holds a service to, however its size is written. */
class ServiceMemoryShareTest {

    private static final int MACHINE_MB = 4_096;

    @Test
    void megabytesOf_readsAShareOfTheMachinesMemory() {
        assertEquals(2_048, ServiceFiles.megabytesOf("50%", MACHINE_MB));
        assertEquals(410, ServiceFiles.megabytesOf("10%", MACHINE_MB));
    }

    @Test
    void megabytesOf_readsBytesWithTheirLetterAndWithout() {
        assertEquals(64, ServiceFiles.megabytesOf("67108864B", MACHINE_MB));
        assertEquals(64, ServiceFiles.megabytesOf("67108864", MACHINE_MB));
    }

    @Test
    void megabytesOf_aLimitUnderAMegabyteIsStillALimit() {
        assertEquals(1, ServiceFiles.megabytesOf("4096B", MACHINE_MB));
    }

    @Test
    void megabytesOf_infinityHoldsNothing() {
        assertEquals(0, ServiceFiles.megabytesOf("infinity", MACHINE_MB));
    }

    @Test
    void systemd_putsTheShareInTheService() {
        final ServiceFiles.Read read = ServiceFiles.systemd("shop",
                "[Service]\nExecStart=/usr/local/bin/shop\nMemoryMax=25%\n", MACHINE_MB);

        assertTrue(read.ok());
        assertEquals(1_024, read.unit().memoryMaxMb());
    }
}
