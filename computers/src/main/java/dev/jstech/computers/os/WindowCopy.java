/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import java.util.List;
import java.util.Map;

/**
 * What one desktop knows of what the machine has a window show, beside what its player has done in the window since:
 * the one tells what to send, and lets what somebody else does in the same window come in under the player's hands.
 */
public final class WindowCopy {

    private Map<String, String> known;
    private int revision;
    /* Whether changes are on their way to the machine: one lot goes at a time, and what is done meanwhile waits. */
    private boolean waiting;
    /* What the window showed when those were sent. */
    private Map<String, String> sent = Map.of();

    /**
     * @param known   what the machine has the window show
     * @param revision how many changes it had taken by then
     */
    public WindowCopy(final Map<String, String> known, final int revision) {
        this.known = Map.copyOf(known);
        this.revision = revision;
    }

    /** The revision what is sent next was made on. */
    public int revision() {
        return this.revision;
    }

    /** What to tell the machine now that the window shows {@code now}; nothing when it knows, or while it is told. */
    public List<WindowChange> toTell(final Map<String, String> now) {
        if (this.waiting) {
            return List.of();
        }
        final List<WindowChange> changes = WindowChange.between(this.known, now);
        this.waiting = !changes.isEmpty();
        this.sent = now;
        return changes;
    }

    /**
     * What is left to tell as the desktop closes, whatever is on its way: made on the revision
     * {@link #lastRevision()} says.
     */
    public List<WindowChange> lastToTell(final Map<String, String> now) {
        return WindowChange.between(this.waiting ? this.sent : this.known, now);
    }

    /** The revision {@link #lastToTell} is made on: the next one while something is on its way. */
    public int lastRevision() {
        return this.waiting ? this.revision + 1 : this.revision;
    }

    /** The machine took what was sent, as {@code changes}. */
    public void taken(final List<WindowChange> changes) {
        this.known = WindowChange.applied(this.known, changes);
        this.revision++;
        this.waiting = false;
    }

    /**
     * Somebody else made {@code changes} in the window, which shows {@code now} here: what it is to show, with their
     * changes and what was done here and not told yet.
     */
    public Map<String, String> followed(final List<WindowChange> changes, final Map<String, String> now) {
        final List<WindowChange> mine = WindowChange.between(this.known, now);
        this.known = WindowChange.applied(this.known, changes);
        this.revision++;
        return WindowChange.applied(this.known, WindowChange.carriedOver(mine, changes));
    }

    /** The machine tells the whole of it anew, {@code fields} as of {@code at}: whatever was sent is not awaited. */
    public void told(final Map<String, String> fields, final int at) {
        this.known = Map.copyOf(fields);
        this.revision = at;
        this.waiting = false;
    }
}
