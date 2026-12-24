/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.quantum;

import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * The problems a quantum processor was handed, one worked at a time (computers/docs/design/quantum.md). They wait in
 * the order they came, but for the search for a wallet's key: it takes minutes where the planners' problems take
 * seconds, so any of those goes ahead of it, and the search goes on after from where it was.
 *
 * @param <T> whoever waits for the answers
 */
public final class QuantumQueue<T> {

    private final List<Entry<T>> entries = new ArrayList<>();

    /** How many problems wait or are worked. */
    public int size() {
        return entries.size();
    }

    /** Whether it holds {@code asker}'s problem. */
    public boolean holds(final T asker) {
        return entryOf(asker) != null;
    }

    /** Takes {@code asker}'s {@code problem} on; whether it did not hold it already. */
    public boolean add(final T asker, final QuantumProblem problem) {
        return add(asker, problem, 0);
    }

    /**
     * Takes {@code asker}'s {@code problem} on where another processor, or this one before, left it: {@code worked}
     * ticks of this processor's in; whether it did not hold it already.
     */
    public boolean add(final T asker, final QuantumProblem problem, final int worked) {
        if (holds(asker)) {
            return false;
        }
        int at = entries.size();
        while (!problem.givesWay() && at > 0 && entries.get(at - 1).problem.givesWay()) {
            at--;
        }
        entries.add(at, new Entry<>(asker, problem, Math.max(0, worked)));
        return true;
    }

    /** Lets go of {@code asker}'s problem, wherever it stands; whether it held it. */
    public boolean remove(final T asker) {
        return entries.removeIf(entry -> entry.asker == asker);
    }

    /** Lets go of every one. */
    public void clear() {
        entries.clear();
    }

    /**
     * A tick of a processor of {@code gateBudget} on the first of them; whose problem it solved with it, which it then
     * lets go of, or null while it has not.
     */
    public @Nullable T work(final long gateBudget) {
        if (entries.isEmpty()) {
            return null;
        }
        final Entry<T> first = entries.getFirst();
        first.worked++;
        if (first.worked < first.problem.ticks(gateBudget)) {
            return null;
        }
        entries.removeFirst();
        return first.asker;
    }

    /** How far on {@code asker}'s problem is on a processor of {@code gateBudget}, from 0 to 1. */
    public double progress(final T asker, final long gateBudget) {
        final Entry<T> entry = entryOf(asker);
        return entry == null ? 0.0 : entry.progress(gateBudget);
    }

    /** The first {@code most} of them, as a console shows them: {@code ready} says whether the processor works. */
    public List<QuantumJob> shown(final int most, final boolean ready, final long gateBudget) {
        final List<QuantumJob> out = new ArrayList<>();
        for (int n = 0; n < Math.min(most, entries.size()); n++) {
            final Entry<T> entry = entries.get(n);
            out.add(new QuantumJob(entry.problem, !ready ? QuantumJob.State.HELD : n == 0 ? QuantumJob.State.RUNNING
                    : QuantumJob.State.QUEUED, (int) Math.floor(entry.progress(gateBudget) * 100.0)));
        }
        return out;
    }

    private @Nullable Entry<T> entryOf(final T asker) {
        for (final Entry<T> entry : entries) {
            if (entry.asker == asker) {
                return entry;
            }
        }
        return null;
    }

    /** One of them, and for how many ticks it has been worked. */
    private static final class Entry<T> {

        private final T asker;
        private final QuantumProblem problem;
        private int worked;

        Entry(final T asker, final QuantumProblem problem, final int worked) {
            this.asker = asker;
            this.problem = problem;
            this.worked = worked;
        }

        double progress(final long gateBudget) {
            return Math.min(1.0, worked / (double) Math.max(1, problem.ticks(gateBudget)));
        }
    }
}
