/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.slurry;

import java.util.ArrayList;
import java.util.List;

/**
 * Which waiting jobs of one supercomputer start now, as Slurm's scheduler decides with backfill: in the order they were
 * sent, a job starts when enough of the machine's ready nodes are free; one that does not fit waits, and a later job
 * small enough for the free nodes starts past it, unless the waiting one asks for the whole machine, which then
 * waits for the running jobs to end and lets nothing past (LINPACK measures the machine whole). The whole machine is
 * the nodes ready when the job starts: one that broke while it waited does not keep it waiting for ever, and one that
 * came up meanwhile is measured too.
 */
public final class SlurryPlanner {

    private SlurryPlanner() {
    }

    /**
     * The jobs of {@code queue} to start now, in the queue's order, on a machine of {@code ready} ready nodes; one
     * that takes the whole machine comes resized to those nodes.
     *
     * @param queue  one supercomputer's jobs, running, held and waiting, in the order they were sent
     * @param ready  how many of its nodes are ready for work
     * @param wholes the kinds that take the whole machine
     */
    public static List<SlurryJob> starting(final List<SlurryJob> queue, final int ready, final List<JobKind> wholes) {
        int free = free(queue, ready);
        final List<SlurryJob> start = new ArrayList<>();
        for (final SlurryJob job : queue) {
            if (job.state() != JobState.WAITING) {
                continue;
            }
            if (wholes.contains(job.kind())) {
                // The whole machine, every ready node free: nothing that comes after it goes past.
                if (ready > 0 && free == ready) {
                    start.add(job.sized(ready));
                    free = 0;
                }
                break;
            }
            if (job.nodes() <= free) {
                start.add(job);
                free -= job.nodes();
            }
        }
        return List.copyOf(start);
    }

    /** How many of a machine's {@code ready} nodes the running jobs of {@code queue} leave free. */
    public static int free(final List<SlurryJob> queue, final int ready) {
        int free = ready;
        for (final SlurryJob job : queue) {
            if (job.state() == JobState.RUNNING) {
                free -= job.nodes();
            }
        }
        return Math.max(0, free);
    }
}
