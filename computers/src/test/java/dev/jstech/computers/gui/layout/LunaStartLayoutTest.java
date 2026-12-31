/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class LunaStartLayoutTest {

    /* The system's places on a computer that has every one: its own, the settings and the help. */
    private static final List<Integer> GROUPS = List.of(6, 3, 3);

    @Test
    void over_aTallDesktopOpensAtItsFullSize() {
        final LunaStartLayout at = LunaStartLayout.over(319, 12, 2, 2);

        assertEquals(LunaStartLayout.MOST_USED, at.used());
        assertEquals(284, at.height());
        assertEverythingFits(at);
    }

    @Test
    void over_aLowDesktopClosesUpAndNeverRunsOffTheTop() {
        for (int taskbar = 215; taskbar < 320; taskbar++) {
            final LunaStartLayout at = LunaStartLayout.over(taskbar, 12, 2, 2);
            assertTrue(at.y() >= 0, "its head is on a desktop " + taskbar + " tall: " + at.y());
            assertEquals(taskbar, at.bottom());
            assertEverythingFits(at);
        }
    }

    @Test
    void placeRules_standBetweenTheGroups() {
        final LunaStartLayout at = LunaStartLayout.over(319, 12, 2, 2);
        final List<Integer> tops = at.places(GROUPS);
        final List<Integer> rules = at.placeRules(GROUPS);

        assertEquals(2, rules.size());
        assertTrue(rules.get(0) >= tops.get(5) + at.pitch() && rules.get(0) < tops.get(6));
        assertTrue(rules.get(1) >= tops.get(8) + at.pitch() && rules.get(1) < tops.get(9));
    }

    private static void assertEverythingFits(final LunaStartLayout at) {
        final List<Integer> tops = at.places(GROUPS);
        assertTrue(tops.getLast() + at.pitch() <= at.foot(), "the last place clears the foot");
        assertTrue(at.used(2, at.used()) <= at.all() + 1, "the most used clear All Programs");
        assertTrue(at.all() + LunaStartLayout.ALL_H <= at.foot(), "All Programs clears the foot");
    }
}
