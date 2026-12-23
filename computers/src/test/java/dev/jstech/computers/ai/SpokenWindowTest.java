/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;
import org.junit.jupiter.api.Test;

class SpokenWindowTest {

    private static final long GB = 1L << 30;
    private static final long LONGEST = 200_000L;

    @Test
    void fitted_isTheWholeWindowWhereThereIsRoomForIt() {
        assertEquals(LONGEST, SpokenWindow.fitted(model(LONGEST), 1_000L * GB, 0L));
    }

    @Test
    void fitted_growsIntoTheVideoMemoryTheWeightsLeave() {
        final ModelFile model = model(LONGEST);
        final long window = SpokenWindow.fitted(model, 24L * GB, 512L * GB);

        assertTrue(window > SpokenWindow.LEAST && window < LONGEST, "a part of it: " + window);
        assertTrue(SpokenWindow.bytes(model, window) <= 24L * GB, "none of it spills");
        assertTrue(SpokenWindow.bytes(model, window + 1L) > 24L * GB, "and one token more would");
    }

    @Test
    void fitted_takesHalfOfTheMemoryLeftWhereTheWeightsSpill() {
        final ModelFile model = model(LONGEST);
        final long least = SpokenWindow.bytes(model, SpokenWindow.LEAST);
        final long window = SpokenWindow.fitted(model, 0L, 64L * GB);

        final long taken = SpokenWindow.bytes(model, window);
        assertTrue(taken <= least + (64L * GB - least) / 2L, "half of what is left stays free: " + taken);
        assertTrue(SpokenWindow.bytes(model, window + 1L) > least + (64L * GB - least) / 2L);
    }

    @Test
    void fitted_isNoneWhereNotEvenTheShortestFits() {
        assertEquals(0L, SpokenWindow.fitted(model(LONGEST), 8L * GB, 4L * GB));
    }

    @Test
    void fitted_leavesAShortWindowAsItIs() {
        assertEquals(1_000L, SpokenWindow.fitted(model(1_000L), 24L * GB, 0L));
    }

    private static ModelFile model(final long window) {
        return ModelFile.speaking(new UUID(0L, 1L), "Babble", "symbol:mind", "cyan", 8_000_000_000L, window,
                "test:babble");
    }
}
