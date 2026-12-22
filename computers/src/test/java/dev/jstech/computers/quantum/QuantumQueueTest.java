/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.quantum;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

final class QuantumQueueTest {

    private QuantumQueue<String> queue;

    private static final long PEREGRINE = 3_000_000_000L;
    private static final QuantumProblem PLAN = new QuantumProblem(QuantumProblem.Kind.CRAFT_PLAN, 5);
    private static final QuantumProblem ROUTES = new QuantumProblem(QuantumProblem.Kind.ROUTES, 8);
    private static final QuantumProblem KEY = QuantumProblem.walletKey();

    @BeforeEach
    void setUp() {
        queue = new QuantumQueue<>();
    }

    @Test
    void work_solvesTheFirstInItsTicksAndGoesOnToTheNext() {
        queue.add("plan", PLAN);
        queue.add("routes", ROUTES);

        assertEquals("plan", solvedAfter(PLAN.ticks(PEREGRINE)));
        assertEquals("routes", solvedAfter(ROUTES.ticks(PEREGRINE)));
        assertEquals(0, queue.size());
        assertNull(queue.work(PEREGRINE));
    }

    @Test
    void add_goesAheadOfASearchForAKeyWhichGoesOnFromWhereItWas() {
        queue.add("key", KEY);
        for (int n = 0; n < 3_000; n++) {
            assertNull(queue.work(PEREGRINE));
        }
        final double before = queue.progress("key", PEREGRINE);

        queue.add("plan", PLAN);
        queue.add("routes", ROUTES);

        assertEquals("plan", solvedAfter(PLAN.ticks(PEREGRINE)));
        assertEquals("routes", solvedAfter(ROUTES.ticks(PEREGRINE)));
        assertEquals(before, queue.progress("key", PEREGRINE));
        assertEquals("key", solvedAfter(KEY.ticks(PEREGRINE) - 3_000));
    }

    @Test
    void add_takesEachProblemOnce() {
        assertTrue(queue.add("plan", PLAN));
        assertFalse(queue.add("plan", PLAN));
        assertEquals(1, queue.size());
    }

    @Test
    void remove_letsGoOfOneWhereverItStands() {
        queue.add("plan", PLAN);
        queue.add("routes", ROUTES);

        assertTrue(queue.remove("plan"));
        assertFalse(queue.remove("plan"));

        assertTrue(queue.holds("routes"));
        assertFalse(queue.holds("plan"));
        assertEquals("routes", solvedAfter(ROUTES.ticks(PEREGRINE)));
    }

    @Test
    void shown_saysWhichRunsAndHoldsThemAllWhileItIsNotReady() {
        queue.add("plan", PLAN);
        queue.add("routes", ROUTES);

        assertEquals(List.of(QuantumJob.State.RUNNING, QuantumJob.State.QUEUED),
                queue.shown(3, true, PEREGRINE).stream().map(QuantumJob::state).toList());
        assertEquals(List.of(QuantumJob.State.HELD), queue.shown(1, false, PEREGRINE).stream()
                .map(QuantumJob::state).toList());
    }

    @Test
    void shown_readsBackAsItWasWritten() {
        queue.add("routes", ROUTES);
        queue.add("key", KEY);

        final List<QuantumJob> shown = queue.shown(3, true, PEREGRINE);

        assertEquals(shown, QuantumJob.read(QuantumJob.written(shown)));
    }

    /* Whose problem is solved with the last of {@code ticks} ticks, none being solved before. */
    private String solvedAfter(final int ticks) {
        for (int n = 1; n < ticks; n++) {
            assertNull(queue.work(PEREGRINE), "solved early, at tick " + n);
        }
        return queue.work(PEREGRINE);
    }
}
