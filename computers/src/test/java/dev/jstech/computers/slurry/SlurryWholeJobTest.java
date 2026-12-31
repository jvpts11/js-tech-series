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

class SlurryWholeJobTest {

    private static final List<JobKind> WHOLES = List.of(JobKind.HPL);
    private static final double EXACT = 1.0e-9;

    @Test
    void starting_aWholeJobTakesTheNodesThatAreReady() {
        final List<SlurryJob> start = SlurryPlanner.starting(List.of(waiting(1, JobKind.HPL, 48, 96.0)), 47, WHOLES);
        assertEquals(1, start.size());
        assertEquals(47, start.getFirst().nodes());
        assertEquals(94.0, start.getFirst().work(), EXACT);
    }

    @Test
    void starting_aWholeJobGrowsToTheNodesThatCameUpWhileItWaited() {
        final List<SlurryJob> start = SlurryPlanner.starting(List.of(waiting(1, JobKind.HPL, 1, 2.0)), 48, WHOLES);
        assertEquals(48, start.getFirst().nodes());
        assertEquals(96.0, start.getFirst().work(), EXACT);
    }

    @Test
    void starting_aWholeJobWaitsWithNoNodeReady() {
        assertTrue(SlurryPlanner.starting(List.of(waiting(1, JobKind.HPL, 48, 96.0)), 0, WHOLES).isEmpty());
    }

    @Test
    void starting_nothingStartsBesideAWholeJob() {
        final List<SlurryJob> start = SlurryPlanner.starting(List.of(waiting(1, JobKind.HPL, 48, 96.0),
                waiting(2, JobKind.WEATHER, 4, 1.0)), 47, WHOLES);
        assertEquals(List.of(1), start.stream().map(SlurryJob::id).toList());
    }

    @Test
    void sized_keepsTheShareOfTheWorkThatIsDone() {
        final SlurryJob half = waiting(1, JobKind.HPL, 40, 80.0).worked(40.0).sized(20);
        assertEquals(0.5, half.progress(), EXACT);
        assertEquals(40.0, half.work(), EXACT);
    }

    private static SlurryJob waiting(final int id, final JobKind kind, final int nodes, final double work) {
        return new SlurryJob(id, kind, "", new NodeUuid(new UUID(0L, 1L)), nodes, 0, 0, JobState.WAITING, work, 0.0,
                0L, 0L, 0L, "", Optional.empty());
    }
}
