/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.slurry;

/** Where a job stands in Slurry's queue. */
public enum JobState {
    /** In the queue, waiting for its nodes to be free. */
    WAITING,
    /** On its nodes, working. */
    RUNNING,
    /** Held by the player: it neither starts nor goes on until released. */
    HELD,
    /** Finished; what it made is where its kind puts it. */
    DONE,
    /** Cancelled before it finished. */
    CANCELLED,
    /** Stopped for good: its supercomputer went away, or what it worked on did. */
    FAILED;

    /** Whether the job is over, done or not. */
    public boolean over() {
        return this == DONE || this == CANCELLED || this == FAILED;
    }
}
