/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * The last changes to what one window shows, in the order the machine took them, so one made on what the window
 * showed a moment ago is carried over all that came since.
 */
public final class WindowLog {

    private final Deque<List<WindowChange>> recent = new ArrayDeque<>();
    private int revision;

    /* How many changes back one may have been made and still be carried to now. */
    private static final int MOST_RECENT = 64;

    /** How many changes the machine has taken; what a desktop says its own were made on. */
    public int revision() {
        return this.revision;
    }

    /**
     * Takes {@code changes}, made on revision {@code madeOn}, as the next revision.
     *
     * @return them as they are to be made now; null when they were made on what this knows no way from
     */
    @Nullable
    public List<WindowChange> take(final int madeOn, final List<WindowChange> changes) {
        final int missed = this.revision - madeOn;
        if (missed < 0 || missed > this.recent.size()) {
            return null;
        }
        List<WindowChange> carried = changes;
        int skipped = this.recent.size() - missed;
        for (final List<WindowChange> since : this.recent) {
            if (skipped-- <= 0) {
                carried = WindowChange.carriedOver(carried, since);
            }
        }
        this.recent.addLast(List.copyOf(carried));
        if (this.recent.size() > MOST_RECENT) {
            this.recent.removeFirst();
        }
        this.revision++;
        return carried;
    }
}
