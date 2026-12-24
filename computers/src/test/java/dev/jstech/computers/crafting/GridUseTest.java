/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.crafting;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** What a bench recipe's runs take of a thing and leave of it. */
class GridUseTest {

    /* Planks, which a run uses up. */
    private static final GridUse USED_UP = new GridUse(2L, 0L);
    /* A mould, which stays in the grid. */
    private static final GridUse STAYS = new GridUse(1L, 1L);
    /* The empty buckets a cake leaves, of which it takes none. */
    private static final GridUse COMES_OUT = new GridUse(0L, 3L);

    @Test
    void need_countsWhatIsUsedUpForEveryRun() {
        assertEquals(20L, USED_UP.need(10L));
        assertEquals(0L, USED_UP.need(0L));
    }

    @Test
    void need_takesWhatStaysOnce() {
        assertEquals(1L, STAYS.need(64L));
        assertEquals(1L, STAYS.after(64L));
    }

    @Test
    void after_addsUpWhatOnlyComesOut() {
        assertEquals(0L, COMES_OUT.need(4L));
        assertEquals(12L, COMES_OUT.after(4L));
        assertEquals(0L, USED_UP.after(4L));
    }

    @Test
    void need_countsAPartThatComesBack() {
        // Three go in and one comes back: two more a run, and the first run's third.
        final GridUse partly = new GridUse(3L, 1L);
        assertEquals(9L, partly.need(4L));
        assertEquals(1L, partly.after(4L));
        assertEquals(4L, partly.covers(9L, 10L));
        assertEquals(3L, partly.covers(8L, 10L));
    }

    @Test
    void covers_saysHowManyRunsAnAmountIsGoodFor() {
        assertEquals(3L, USED_UP.covers(7L, 10L));
        assertEquals(10L, USED_UP.covers(100L, 10L));
        assertEquals(10L, STAYS.covers(1L, 10L));
        assertEquals(0L, STAYS.covers(0L, 10L));
    }
}
