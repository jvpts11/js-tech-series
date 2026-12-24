/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.video;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** A video's pace comes back up after the writing fell behind, and stays down on a machine that is simply slow. */
class VideoPaceRecoveryTest {

    private static final long SECOND = 1_000_000_000L;

    @Test
    void taken_aHitchPassedGoesBackUpAStep() {
        final VideoPace pace = pace();
        long now = second(pace, 0L, false);
        assertEquals(30, pace.rate(), "a second of pictures left out takes it down");
        for (int i = 0; i < 6; i++) {
            now = second(pace, now, true);
        }
        assertEquals(60, pace.rate(), "and a few written whole take it back");
    }

    @Test
    void taken_aSlowGameDoesNotRaiseWhatTheMachineWrites() {
        final VideoPace pace = pace();
        long now = second(pace, 0L, false);
        pace.drawn(20);
        for (int i = 0; i < 20; i++) {
            now = second(pace, now, true);
        }
        pace.drawn(60);
        assertEquals(30, pace.rate(), "the game was what held it back, so nothing was learnt of the writing");
    }

    @Test
    void taken_aMachineThatKeepsFallingBehindIsTriedLessAndLessOften() {
        final VideoPace pace = pace();
        long now = 0L;
        int tries = 0;
        for (int i = 0; i < 120; i++) {
            final boolean over = pace.rate() == 60;
            tries += over ? 1 : 0;
            now = second(pace, now, !over);
        }
        assertTrue(tries >= 3 && tries <= 8, "over two minutes it was tried at its most " + tries + " times");
    }

    private static VideoPace pace() {
        final VideoPace pace = new VideoPace(60, 30, 24, 15, 10);
        pace.drawn(60);
        return pace;
    }

    /* A second of pictures at the pace it goes at, each written, or every other left out. */
    private static long second(final VideoPace pace, final long from, final boolean written) {
        final int rate = pace.rate();
        for (int n = 1; n <= rate; n++) {
            pace.taken(from + n * SECOND / rate, written || n % 2 == 0);
        }
        return from + SECOND;
    }
}
