/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class TrainWorkTest {

    @Test
    void work_isSamplesTimesTokensTimesThree() {
        assertEquals(4_096L * 3_000_000L * 3L, TrainWork.work(4_096L, 3_000_000L), "4,096 diamonds");
        assertEquals(0L, TrainWork.work(0L, 3_000L));
        assertEquals(Long.MAX_VALUE, TrainWork.work(Long.MAX_VALUE / 2L, 3L), "held at the most, never wrapped");
    }

    @Test
    void ticks_isTheWorkOverTheTokensRoundedUp() {
        assertEquals(10L, TrainWork.ticks(1_000L, 100L));
        assertEquals(11L, TrainWork.ticks(1_001L, 100L));
        assertEquals(0L, TrainWork.ticks(0L, 100L));
        assertEquals(Long.MAX_VALUE, TrainWork.ticks(1_000L, 0L), "no cards that train: never");
    }
}
