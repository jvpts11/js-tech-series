/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class TimedQueueTest {

    @Test
    void drain_handsOverWhatIsDueInTheOrderItWasSent() {
        final TimedQueue<String> queue = new TimedQueue<>();
        queue.add("late", 5);
        queue.add("first", 2);
        queue.add("second", 2);
        queue.add("third", 1);
        final List<String> arrived = new ArrayList<>();
        queue.drain(2, arrived::add);
        assertEquals(List.of("third", "first", "second"), arrived);
        arrived.clear();
        queue.drain(4, arrived::add);
        assertTrue(arrived.isEmpty(), "nothing else is due before its tick");
        queue.drain(5, arrived::add);
        assertEquals(List.of("late"), arrived);
    }

    @Test
    void drain_leavesWhatTheHandingSendsForALaterTick() {
        final TimedQueue<String> queue = new TimedQueue<>();
        queue.add("ask", 1);
        final List<String> arrived = new ArrayList<>();
        queue.drain(1, item -> {
            arrived.add(item);
            if (item.equals("ask")) {
                queue.add("answer", Integer.MIN_VALUE);
            }
        });
        assertEquals(List.of("ask"), arrived, "an answer sent while handing over waits for the next drain");
        queue.drain(2, arrived::add);
        assertEquals(List.of("ask", "answer"), arrived);
    }

    @Test
    void clear_dropsEverythingOnItsWay() {
        final TimedQueue<String> queue = new TimedQueue<>();
        queue.add("gone", 1);
        queue.clear();
        final List<String> arrived = new ArrayList<>();
        queue.drain(10, arrived::add);
        assertTrue(arrived.isEmpty());
    }
}
