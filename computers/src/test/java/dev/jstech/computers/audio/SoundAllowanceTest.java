/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.audio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SoundAllowanceTest {

    @Test
    void beep_isPlayedOnceATick() {
        final SoundAllowance allowance = new SoundAllowance();
        assertTrue(allowance.beep(100L), "the first of the tick");
        assertFalse(allowance.beep(100L), "another in the same tick is never heard");
        assertTrue(allowance.beep(101L), "a tick on, the next one is");
    }

    @Test
    void tune_ofShortTunesInALoopIsHeldToWhatComesBack() {
        final SoundAllowance allowance = new SoundAllowance();
        int played = 0;
        for (long tick = 1L; tick <= 200L; tick++) {
            for (int call = 0; call < 50; call++) {
                played += allowance.tune(tick, 1, 1) ? 1 : 0;
            }
        }
        final long most = (SoundAllowance.MOST_NOTES + 200L * SoundAllowance.NOTES_A_TICK)
                / SoundAllowance.LEAST_A_PART + 1L;
        assertTrue(played <= most, played + " played of 10,000 asked for, no more than " + most);
    }

    @Test
    void tune_ofTheLongestChordsPlaysWholeAndHoldsBackTheNext() {
        final SoundAllowance allowance = new SoundAllowance();
        final int notes = ToneNotation.MAX_CHORD * ToneNotation.MAX_ITEMS;
        assertTrue(allowance.tune(1_000L, ToneNotation.MAX_CHORD, notes), "however long, a tune plays");
        assertFalse(allowance.tune(1_001L, 1, 8), "the next one waits for its notes to come back");
        final long back = (notes - SoundAllowance.MOST_NOTES) / SoundAllowance.NOTES_A_TICK + 2L;
        assertTrue(allowance.tune(1_001L + back, 1, 8), "and plays once they have");
    }

    @Test
    void tune_aSongPlayedNoteByNoteIsNeverHeldBack() {
        final SoundAllowance allowance = new SoundAllowance();
        int played = 0;
        for (long tick = 0L; tick < 2_000L; tick += 2L) {
            played += allowance.tune(tick, 3, 3) ? 1 : 0;
        }
        assertEquals(1_000, played, "a chord of three notes ten times a second");
    }
}
