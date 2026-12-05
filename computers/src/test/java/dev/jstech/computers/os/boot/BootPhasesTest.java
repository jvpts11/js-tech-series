/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.boot;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BootPhasesTest {

    private BootPhases phases;

    @BeforeEach
    void setUp() {
        phases = new BootPhases();
    }

    @Test
    void beginDown_forARestartDoesNotSwitchOff() {
        phases.beginDown(100L, 40);
        assertTrue(phases.goingDown());
        assertFalse(phases.poweringOff());
    }

    @Test
    void beginDown_forAShutDownSaysItSwitchesOffUntilItEnds() {
        phases.beginDown(100L, 40, true);
        assertTrue(phases.poweringOff());
        assertFalse(phases.downDone(139L), "still saying goodbye one tick before the end");
        assertTrue(phases.downDone(140L));
        phases.endDown();
        assertFalse(phases.goingDown());
        assertFalse(phases.poweringOff(), "a closing-down that has ended switches nothing off");
    }

    @Test
    void setNeedsPost_endsAShutDownUnderWay() {
        phases.beginDown(0L, 40, true);
        phases.setNeedsPost(true);
        assertFalse(phases.poweringOff(), "a self-test asked for outright takes the machine back to the start");
        assertEquals(0, phases.downTotal());
    }

    @Test
    void holdPost_waitsAtTheEndOfTheSelfTestUntilReleased() {
        phases.powered(true);
        phases.timePost(100L);
        phases.holdPost();
        assertFalse(phases.postDone(500L), "the one-time boot menu open, the self-test waits past its end");
        phases.releasePost();
        assertTrue(phases.postDone(500L), "put away, the self-test ends as it would have");
    }

    @Test
    void holdPost_isLetGoWhenThePowerGoes() {
        phases.powered(true);
        phases.timePost(100L);
        phases.holdPost();
        phases.powered(true);
        phases.timePost(200L);
        assertTrue(phases.postDone(200L), "a new self-test is not held by the last one's menu");
    }
}
