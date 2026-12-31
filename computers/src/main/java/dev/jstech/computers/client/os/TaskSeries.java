/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

/**
 * A figure of the machine's kept a second at a time, as the graphs of a task manager draw it: the last minute, the
 * oldest first.
 */
final class TaskSeries {

    private final int[] values = new int[KEPT];
    private int count;

    /** How many seconds are kept. */
    static final int KEPT = 60;

    /** A history of another length read as this one's, its first and last where they were. */
    static TaskSeries of(final int[] history) {
        final TaskSeries out = new TaskSeries();
        for (int i = 0; i < KEPT && history.length > 0; i++) {
            out.add(history[(int) ((long) i * (history.length - 1) / (KEPT - 1))]);
        }
        return out;
    }

    void add(final int value) {
        this.values[this.count % KEPT] = Math.max(0, value);
        this.count++;
    }

    /** How many samples there are, up to {@link #KEPT}. */
    int size() {
        return Math.min(this.count, KEPT);
    }

    /** Sample {@code i} of those kept, the oldest at nought. */
    int at(final int i) {
        final int first = this.count <= KEPT ? 0 : this.count % KEPT;
        return this.values[(first + i) % KEPT];
    }

    /** The last sample, or nought before the first. */
    int last() {
        return this.count == 0 ? 0 : this.values[(this.count - 1) % KEPT];
    }

    /** The largest of them, and at least {@code least}: what a graph with no fixed scale is drawn against. */
    int most(final int least) {
        int out = least;
        for (int i = 0; i < size(); i++) {
            out = Math.max(out, at(i));
        }
        return out;
    }
}
