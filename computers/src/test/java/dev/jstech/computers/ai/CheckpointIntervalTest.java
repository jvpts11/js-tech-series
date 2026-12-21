/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CheckpointIntervalTest {

    @Test
    void clamp_holdsTheIntervalBetweenAMinuteAndTwoHours() {
        assertEquals(1_200L, CheckpointInterval.clamp(20L), "a second is raised to a minute");
        assertEquals(144_000L, CheckpointInterval.clamp(1_000_000L), "a day is cut to two hours");
        assertEquals(36_000L, CheckpointInterval.clamp(36_000L), "half an hour is kept");
    }

    @Test
    void clamp_givesTenMinutesToATrainThatChoseNone() {
        assertEquals(12_000L, CheckpointInterval.clamp(0L));
        assertEquals(CheckpointInterval.DEFAULT_TICKS, CheckpointInterval.clamp(-1L));
    }

    @Test
    void inRange_isTrueOnlyInsideTheRange() {
        assertTrue(CheckpointInterval.inRange(1_200L));
        assertFalse(CheckpointInterval.inRange(1_199L));
        assertFalse(CheckpointInterval.inRange(144_001L));
    }
}
