/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.raid;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** What an array's disks know it by, kept in its settings line, and which of them holds the whole copy. */
class MdArrayIdentityTest {

    private static final String ID = "3b1f6a52-0000-4000-8000-0000000000a1";
    private static final MdArray ARRAY = new MdArray("md0", List.of(0, 1), 210L, -1, 0L, 5L);

    @Test
    void parse_readsBackTheId() {
        final MdArray known = ARRAY.known(ID);
        assertEquals(Optional.of(known), MdArray.parse(known.serialised()));
        assertEquals(ID, MdArray.parse(known.serialised()).orElseThrow().id());
    }

    @Test
    void parse_readsALineFromBeforeArraysHadAnId() {
        final String before = String.join("\u001F", "md0", "0,1", "210", "-1", "0", "5");
        assertEquals(Optional.of(ARRAY), MdArray.parse(before));
        assertEquals("", MdArray.parse(before).orElseThrow().id());
    }

    @Test
    void adding_keepsTheId() {
        assertEquals(ID, ARRAY.known(ID).adding(2, Set.of(0, 2), 0L).id());
    }

    @Test
    void inSync_isOnlyTrueOfARebuiltDiskOnceItsCopyIsMade() {
        final MdArray grown = ARRAY.adding(2, Set.of(0, 2), 100L);
        assertTrue(grown.inSync(0, 100L), "the disk copied from holds it all");
        assertFalse(grown.inSync(2, 100L), "the one copied to does not yet");
        // 210 MB at 210 MB a second: a second of the world.
        assertTrue(grown.inSync(2, 120L));
    }
}
