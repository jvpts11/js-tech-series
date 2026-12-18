/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class ServiceRunTest {

    @Test
    void ended_failedWithOnFailure_waitsItsTicksAndCountsARestart() {
        final ServiceRun run = ServiceRun.DOWN.startedByHand(1000, 100L).ended(unit(ServiceUnit.Restart.ON_FAILURE),
                true, 140L);

        assertEquals(ServiceRun.State.WAITING, run.state());
        assertEquals(1, run.restarts());
        assertFalse(run.dueAt(159L));
        assertTrue(run.dueAt(160L));
    }

    @Test
    void ended_wellWithOnFailure_staysDown() {
        final ServiceRun run = ServiceRun.DOWN.startedByHand(1000, 100L).ended(unit(ServiceUnit.Restart.ON_FAILURE),
                false, 140L);

        assertEquals(ServiceRun.State.INACTIVE, run.state());
    }

    @Test
    void ended_failedWithNoRestart_isFailed() {
        final ServiceRun run = ServiceRun.DOWN.startedByHand(1000, 100L).ended(unit(ServiceUnit.Restart.NO), true,
                140L);

        assertEquals(ServiceRun.State.FAILED, run.state());
    }

    @Test
    void ended_wellWithAlways_isStartedAgain() {
        final ServiceRun run = ServiceRun.DOWN.startedByHand(1000, 100L).ended(unit(ServiceUnit.Restart.ALWAYS),
                false, 140L);

        assertEquals(ServiceRun.State.WAITING, run.state());
    }

    @Test
    void ended_afterFiveStartsInTenSeconds_isLeftFailed() {
        final ServiceUnit unit = unit(ServiceUnit.Restart.ALWAYS);
        ServiceRun run = ServiceRun.DOWN.startedByHand(1000, 0L);
        for (int i = 1; i < ServiceRun.START_LIMIT_BURST; i++) {
            run = run.ended(unit, true, i * 20L).startedAgain(1000 + i, i * 20L + 20L);
        }

        final ServiceRun fell = run.ended(unit, true, 120L);

        assertEquals(ServiceRun.State.FAILED, fell.state());
    }

    @Test
    void ended_forgetsStartsOlderThanTheLimitsWindow() {
        final ServiceUnit unit = unit(ServiceUnit.Restart.ALWAYS);
        ServiceRun run = ServiceRun.DOWN.startedByHand(1000, 0L);
        for (int i = 1; i < ServiceRun.START_LIMIT_BURST; i++) {
            run = run.ended(unit, true, i * 20L).startedAgain(1000 + i, i * 20L + 20L);
        }

        final ServiceRun fell = run.ended(unit, true, 1000L);

        assertEquals(ServiceRun.State.WAITING, fell.state());
    }

    @Test
    void startedByHand_startsTheRestartCountOver() {
        final ServiceRun run = new ServiceRun(ServiceRun.State.WAITING, 0, 10L, 30L, List.of(5L), 3)
                .startedByHand(1200, 40L);

        assertEquals(0, run.restarts());
        assertEquals(1200, run.pid());
        assertTrue(run.active());
    }

    private static ServiceUnit unit(final ServiceUnit.Restart restart) {
        return new ServiceUnit("ores-status", "Ores status", "/srv/status.sx", List.of(), restart, 20,
                ServiceUnit.Startup.AUTOMATIC);
    }
}
