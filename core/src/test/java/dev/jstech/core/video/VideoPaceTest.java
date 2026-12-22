/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.video;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class VideoPaceTest {

    private static final long SECOND = 1_000_000_000L;
    private static final int[] STEPS = {60, 30, 24, 15, 10};

    @Test
    void step_isTheMostTheGameGives() {
        assertEquals(60, VideoPace.step(144, STEPS));
        assertEquals(60, VideoPace.step(60, STEPS));
        assertEquals(30, VideoPace.step(59, STEPS));
        assertEquals(24, VideoPace.step(29, STEPS));
        assertEquals(10, VideoPace.step(3, STEPS));
    }

    @Test
    void due_takesAsManyPicturesASecondAsItsStep() {
        assertEquals(60, taken(new VideoPace(STEPS), 60, true), 1);
        assertEquals(30, taken(new VideoPace(30, 24, 15), 60, true), 1);
        assertEquals(30, taken(new VideoPace(STEPS), 45, true), 1);
        assertEquals(15, taken(new VideoPace(STEPS), 20, true), 1);
    }

    @Test
    void due_afterAStandstill_doesNotMakeUpForIt() {
        final VideoPace pace = new VideoPace(30);

        assertTrue(pace.due(0L));
        assertTrue(pace.due(5 * SECOND));
        assertFalse(pace.due(5 * SECOND + SECOND / 120));
    }

    @Test
    void taken_leftOutTooOften_goesDownAStep() {
        final VideoPace pace = new VideoPace(STEPS);
        pace.drawn(60);

        assertEquals(60, pace.rate());
        for (int n = 0; n <= 61; n++) {
            pace.taken(n * SECOND / 60, n % 3 != 0);
        }
        assertEquals(30, pace.rate());
    }

    @Test
    void shape_neverPassesWhatItIsTakenFrom() {
        assertEquals(new VideoShape(1920, 1080, 60), VideoShape.within(1920, 1080, 16, 9, 2160, 60));
        assertEquals(new VideoShape(848, 480, 30), VideoShape.within(1920, 1080, 16, 9, 480, 30));
        assertThrows(IllegalArgumentException.class, () -> new VideoShape(33, 20, 30));
        assertThrows(IllegalArgumentException.class, () -> new VideoShape(8_192, 2_160, 30));
    }

    /* How many pictures of a second a game drawing {@code drawn} a second gives it. */
    private static int taken(final VideoPace pace, final int drawn, final boolean kept) {
        pace.drawn(drawn);
        int count = 0;
        for (int n = 0; n < drawn; n++) {
            final long now = n * SECOND / drawn;
            if (pace.due(now)) {
                pace.taken(now, kept);
                count++;
            }
        }
        return count;
    }
}
