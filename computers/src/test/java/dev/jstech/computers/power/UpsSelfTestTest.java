/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.power;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** A UPS's test of its battery: how long it runs, and what ends it. */
class UpsSelfTestTest {

    private UpsSelfTest test;

    @BeforeEach
    void setUp() {
        this.test = new UpsSelfTest();
    }

    @Test
    void start_runsOnceAtATime() {
        assertEquals(UpsSelfTest.State.NEVER, test.state());
        assertTrue(test.start());
        assertFalse(test.start());
        assertTrue(test.running());
        assertEquals(UpsSelfTest.State.RUNNING, test.state());
    }

    @Test
    void tick_passesWhenTheBatteryHeldToTheEnd() {
        test.start();
        for (int i = 0; i < UpsSelfTest.TICKS; i++) {
            assertTrue(test.running());
            test.tick(true);
        }
        assertFalse(test.running());
        assertEquals(UpsSelfTest.State.PASSED, test.state());
    }

    @Test
    void tick_failsAtOnceWhenTheBatteryRunsOut() {
        test.start();
        test.tick(true);
        test.tick(false);
        assertFalse(test.running());
        assertEquals(UpsSelfTest.State.FAILED, test.state());
    }

    @Test
    void cutShort_saysNothingOfTheBattery() {
        test.start();
        test.cutShort();
        assertFalse(test.running());
        assertEquals(UpsSelfTest.State.NEVER, test.state());
    }

    @Test
    void tick_withNoTestChangesNothing() {
        test.tick(false);
        assertEquals(UpsSelfTest.State.NEVER, test.state());
    }
}
