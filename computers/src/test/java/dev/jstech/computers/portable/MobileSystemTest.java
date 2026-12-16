/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class MobileSystemTest {

    @Test
    void lockDefault_isOneOfItsOwnTimes() {
        for (final MobileSystem system : MobileSystem.values()) {
            assertTrue(system.lockTimes().contains(system.lockDefault()), system.name());
        }
    }

    @Test
    void lockTimes_ofQos_runFromAMinuteToFiveOrNever_withHalfAMinuteFrom2017() {
        assertEquals(List.of(60, 120, 180, 240, 300, MobileSystem.NEVER), MobileSystem.QOS_2013.lockTimes());
        assertEquals(60, MobileSystem.QOS_2013.lockDefault());
        assertEquals(List.of(30, 60, 120, 180, 240, 300, MobileSystem.NEVER), MobileSystem.QOS_2017.lockTimes());
        assertEquals(30, MobileSystem.QOS_2017.lockDefault());
    }

    @Test
    void lockTimes_ofDroidix_runFromFifteenSecondsToHalfAnHour_neverNever() {
        assertEquals(List.of(15, 30, 60, 120, 300, 600, 1_800), MobileSystem.DROIDIX_2019.lockTimes());
        assertEquals(30, MobileSystem.DROIDIX_2019.lockDefault());
        assertFalse(MobileSystem.DROIDIX_2009.lockTimes().contains(MobileSystem.NEVER));
    }

    @Test
    void lockDefault_ofFramesPocket_isThreeMinutes() {
        assertEquals(180, MobileSystem.FRAMES_POCKET_2002.lockDefault());
        assertEquals(180, MobileSystem.FRAMES_POCKET_2007.lockDefault());
    }
}
