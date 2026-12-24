/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.audio.media;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class UploadPaceTest {

    private static final long SECOND = 1_000_000_000L;
    private static final int PIECE = 1000;
    private static final long PACE = 10_000L;

    @Test
    void open_letsInACoupleOfSecondsAtOnceAndNoMore() {
        assertEquals(UploadPace.MOST_SAVED_SECONDS * PACE / PIECE, takenAt(new UploadPace(), 0L), 1.0);
    }

    @Test
    void open_holdsThePaceHoweverMuchComes() {
        final UploadPace pace = new UploadPace();
        takenAt(pace, 0L);
        int taken = 0;
        for (int tick = 1; tick <= 200; tick++) {
            taken += takenAt(pace, tick * SECOND / 20);
        }
        assertEquals(10 * PACE / PIECE, taken, 1.0, "ten seconds of it, a twentieth of a second at a time");
    }

    @Test
    void open_doesNotSaveUpForever() {
        final UploadPace pace = new UploadPace();
        takenAt(pace, 0L);
        assertEquals(UploadPace.MOST_SAVED_SECONDS * PACE / PIECE, takenAt(pace, 3600 * SECOND), 1.0);
    }

    @Test
    void took_aPieceOverTheAllowanceIsPaidBackFirst() {
        final UploadPace pace = new UploadPace();
        assertTrue(pace.open(0L, PACE));
        pace.took((int) (3 * PACE));
        assertFalse(pace.open(SECOND / 2, PACE), "a second over is still owed half of it");
        assertTrue(pace.open(2 * SECOND, PACE));
    }

    /* How many pieces are taken at that moment, one after the other for as long as the pace lets them. */
    private static int takenAt(final UploadPace pace, final long nanos) {
        int taken = 0;
        while (pace.open(nanos, PACE)) {
            pace.took(PIECE);
            taken++;
        }
        return taken;
    }
}
