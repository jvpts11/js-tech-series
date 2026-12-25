/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.crafting;

import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WorkShareTest {

    private static final double EXACT = 1.0e-9;
    private static final UUID FIRST = new UUID(0L, 1L);
    private static final UUID SECOND = new UUID(0L, 2L);
    private static final UUID THIRD = new UUID(0L, 3L);

    private final WorkShare share = new WorkShare();

    @Test
    void of_givesItAllToOneAlone() {
        assertEquals(1.0, share.of(FIRST, 10L), EXACT);
        assertEquals(1.0, share.of(FIRST, 11L), EXACT);
    }

    @Test
    void of_sharesEvenlyAmongAllThatAsk() {
        share.of(FIRST, 10L);
        share.of(SECOND, 10L);
        share.of(THIRD, 10L);
        assertEquals(1.0 / 3.0, share.of(FIRST, 11L), EXACT);
        assertEquals(1.0 / 3.0, share.of(SECOND, 11L), EXACT);
        assertEquals(1.0 / 3.0, share.of(THIRD, 11L), EXACT);
    }

    @Test
    void of_givesTheNewcomerItsPartAtOnce() {
        share.of(FIRST, 10L);
        share.of(FIRST, 11L);
        assertEquals(0.5, share.of(SECOND, 11L), EXACT);
        assertEquals(0.5, share.of(FIRST, 12L), EXACT);
    }

    @Test
    void of_givesTheOthersThePartOfOneThatStoppedAsking() {
        share.of(FIRST, 10L);
        share.of(SECOND, 10L);
        share.of(FIRST, 11L);
        assertEquals(1.0, share.of(FIRST, 12L), EXACT);
    }

    @Test
    void of_forgetsWhoAskedBeforeAPause() {
        share.of(FIRST, 10L);
        share.of(SECOND, 10L);
        assertEquals(1.0, share.of(FIRST, 40L), EXACT);
    }

    @Test
    void of_countsOneOnceHoweverOftenItAsksInATick() {
        share.of(FIRST, 10L);
        share.of(FIRST, 10L);
        assertEquals(1.0, share.of(FIRST, 11L), EXACT);
        assertEquals(1, share.askers(11L));
    }

    @Test
    void askers_isNoneOnceNothingAsksAnyMore() {
        share.of(FIRST, 10L);
        share.of(SECOND, 10L);
        assertEquals(2, share.askers(10L));
        assertEquals(2, share.askers(11L));
        assertEquals(0, share.askers(12L));
    }
}
