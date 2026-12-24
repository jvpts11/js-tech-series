/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.weather;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class WeatherReachTest {

    @Test
    void ofNodes_eightNodesSeeFiveDays() {
        assertEquals(WeatherReach.EIGHT_NODES, WeatherReach.ofNodes(WeatherReach.FEW));
        assertEquals(5 * WeatherReach.DAY, WeatherReach.ofNodes(8));
    }

    @Test
    void ofNodes_fortyEightNodesSeeTenDaysAndNoMoreBeyond() {
        assertEquals(10 * WeatherReach.DAY, WeatherReach.ofNodes(48));
        assertEquals(10 * WeatherReach.DAY, WeatherReach.ofNodes(200));
    }

    @Test
    void ofNodes_growsBetweenTheMarks() {
        final int between = WeatherReach.ofNodes(28);
        assertTrue(between > WeatherReach.EIGHT_NODES && between < WeatherReach.FORTY_EIGHT_NODES);
    }

    @Test
    void ofNodes_noNodesSeeNothing() {
        assertEquals(0, WeatherReach.ofNodes(0));
    }

    @Test
    void nodesFor_isTheFewestThatSeeThatFar() {
        assertEquals(8, WeatherReach.nodesFor(WeatherReach.EIGHT_NODES));
        assertEquals(1, WeatherReach.nodesFor(WeatherReach.SERVER));
        assertEquals(48, WeatherReach.nodesFor(WeatherReach.FORTY_EIGHT_NODES * 2));
    }

    @Test
    void nodesForDays_isTheFewestThatSeeThoseDaysAndNeverMoreThanTheMost() {
        assertEquals(1, WeatherReach.nodesForDays(1));
        assertEquals(8, WeatherReach.nodesForDays(5));
        assertEquals(48, WeatherReach.nodesForDays(10));
        assertEquals(48, WeatherReach.nodesForDays(Integer.MAX_VALUE));
        for (int days = 1; days <= 10; days++) {
            assertTrue(WeatherReach.ofNodes(WeatherReach.nodesForDays(days)) >= days * WeatherReach.DAY);
        }
    }
}
