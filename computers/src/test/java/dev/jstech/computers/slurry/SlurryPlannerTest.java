/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.slurry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.core.uuid.NodeUuid;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class SlurryPlannerTest {

    private static final List<JobKind> WHOLES = List.of(JobKind.HPL);

    @Test
    void starting_takesJobsInOrderWhileNodesAreFree() {
        final List<SlurryJob> start = SlurryPlanner.starting(List.of(job(1, JobKind.WEATHER, 8, JobState.WAITING),
                job(2, JobKind.SEISMIC, 16, JobState.WAITING)), 20, WHOLES);
        assertEquals(1, start.size());
        assertEquals(1, start.getFirst().id());
    }

    @Test
    void starting_backfillsASmallerJobPastOneThatDoesNotFit() {
        final List<SlurryJob> start = SlurryPlanner.starting(List.of(job(1, JobKind.SEISMIC, 30, JobState.WAITING),
                job(2, JobKind.WEATHER, 8, JobState.WAITING)), 20, WHOLES);
        assertEquals(List.of(2), start.stream().map(SlurryJob::id).toList());
    }

    @Test
    void starting_aWholeJobWaitsForEveryNodeAndHoldsTheRestBack() {
        final List<SlurryJob> queue = List.of(job(1, JobKind.WEATHER, 8, JobState.RUNNING),
                job(2, JobKind.HPL, 48, JobState.WAITING), job(3, JobKind.WEATHER, 4, JobState.WAITING));
        assertTrue(SlurryPlanner.starting(queue, 48, WHOLES).isEmpty());
    }

    @Test
    void starting_aWholeJobTakesAnIdleMachine() {
        final List<SlurryJob> start = SlurryPlanner.starting(List.of(job(1, JobKind.HPL, 48, JobState.WAITING)), 48,
                WHOLES);
        assertEquals(1, start.size());
    }

    @Test
    void free_countsWhatTheRunningJobsLeave() {
        assertEquals(12, SlurryPlanner.free(List.of(job(1, JobKind.WEATHER, 8, JobState.RUNNING),
                job(2, JobKind.SEISMIC, 16, JobState.RUNNING), job(3, JobKind.WEATHER, 4, JobState.HELD)), 36));
        assertEquals(0, SlurryPlanner.free(List.of(job(1, JobKind.WEATHER, 50, JobState.RUNNING)), 36));
    }

    private static SlurryJob job(final int id, final JobKind kind, final int nodes, final JobState state) {
        return new SlurryJob(id, kind, "", new NodeUuid(new UUID(0L, 1L)), nodes, 0, 0, state, 1.0, 0.0, 0L, 0L, 0L,
                "", Optional.empty());
    }
}
