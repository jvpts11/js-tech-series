/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.raid;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;

class MdArrayTest {

    /* 500 GB in megabytes. */
    private static final long SIZE = 512_000L;
    private static final MdArray ARRAY = new MdArray("md0", List.of(0, 1), SIZE, -1, 0L, 0L);

    @Test
    void state_isCleanWithBothDisks() {
        assertEquals(MdArray.State.CLEAN, ARRAY.state(Set.of(0, 1), 0L));
    }

    @Test
    void state_isDegradedWithOneDiskGone() {
        assertEquals(MdArray.State.DEGRADED, ARRAY.state(Set.of(0), 0L));
    }

    @Test
    void state_hasFailedWithNoDiskLeft() {
        assertEquals(MdArray.State.FAILED, ARRAY.state(Set.of(), 0L));
    }

    @Test
    void adding_rebuildsTheCopyInPlaceOfTheDiskGone() {
        final MdArray grown = ARRAY.adding(2, Set.of(0, 2), 100L);
        assertEquals(List.of(0, 2), grown.members());
        assertEquals(MdArray.State.REBUILDING, grown.state(Set.of(0, 2), 100L));
        // At 210 MB a second the copy of 512,000 MB takes 2,438 seconds: clean after that.
        assertEquals(MdArray.State.CLEAN, grown.state(Set.of(0, 2), 100L + 2_439L * 20L));
    }

    @Test
    void progressPercent_countsTheCopyMade() {
        final MdArray grown = ARRAY.adding(2, Set.of(0, 2), 0L);
        assertEquals(0, grown.progressPercent(0L));
        assertEquals(49, grown.progressPercent(1_200L * 20L));
        assertEquals(100, ARRAY.progressPercent(0L));
    }

    @Test
    void parse_readsBackWhatItWrote() {
        final MdArray grown = ARRAY.adding(2, Set.of(0, 2), 7L);
        assertEquals(Optional.of(grown), MdArray.parse(grown.serialised()));
    }

    @Test
    void deviceName_followsTheDiskOrder() {
        assertEquals("sda", MdArray.deviceName(0));
        assertEquals("sdc", MdArray.deviceName(2));
    }
}
