/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.wan;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class LineFlapsTest {

    private static final long APART = 1_000L;

    private final LineFlaps line = new LineFlaps();

    @Test
    void changed_tellsTheFirstFallsAndThenOnceThatItKeepsFalling() {
        assertEquals(LineFlaps.Say.THE_CHANGE, line.changed(true, 0L));
        assertEquals(LineFlaps.Say.THE_CHANGE, line.changed(false, APART));
        assertEquals(LineFlaps.Say.THE_CHANGE, line.changed(true, 2 * APART));
        assertEquals(LineFlaps.Say.THE_CHANGE, line.changed(false, 3 * APART));
        assertEquals(LineFlaps.Say.THE_CHANGE, line.changed(true, 4 * APART));
        assertEquals(LineFlaps.Say.KEEPS_FALLING, line.changed(false, 5 * APART));
        assertEquals(LineFlaps.Say.NOTHING, line.changed(true, 6 * APART));
        assertEquals(LineFlaps.Say.NOTHING, line.changed(false, 7 * APART));
    }

    @Test
    void changed_countsFallsFarApartOneByOne() {
        for (int i = 0; i < 2 * LineFlaps.MOST; i++) {
            final long at = i * 3L * LineFlaps.SETTLES_AFTER;
            assertEquals(LineFlaps.Say.THE_CHANGE, line.changed(false, at));
            assertEquals(LineFlaps.Say.THE_CHANGE, line.changed(true, at + APART));
        }
    }

    @Test
    void settled_isTrueOnceWhenTheLineStoodOneWayForAWhile() {
        for (int i = 0; i < LineFlaps.MOST; i++) {
            line.changed(false, i * APART);
        }
        final long last = (LineFlaps.MOST - 1) * APART;
        assertFalse(line.settled(last + LineFlaps.SETTLES_AFTER - 1));
        assertTrue(line.settled(last + LineFlaps.SETTLES_AFTER));
        assertFalse(line.settled(last + LineFlaps.SETTLES_AFTER + 1));
        assertEquals(LineFlaps.Say.THE_CHANGE, line.changed(true, last + 2L * LineFlaps.SETTLES_AFTER));
    }

    @Test
    void settled_isFalseForALineThatNeverKeptFalling() {
        line.changed(true, 0L);
        assertFalse(line.settled(10L * LineFlaps.SETTLES_AFTER));
    }
}
