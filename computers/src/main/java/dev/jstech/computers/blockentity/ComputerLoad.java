/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

/**
 * How hard a machine works (computers/docs/design/temperature.md), a computer or a server in a rack: the share of what
 * it can do that it did in its last tick, from nothing to all of it. Whatever works it says how much, its programs the
 * instructions they spent of what its processors are worth, a Mainframe the queues it gave out, a craft the bench work
 * it did there; the most said in a tick is the machine's load. Its parts draw, and heat it, by that load: a share of
 * their watts at rest, all of them at full load, as a real processor and its card draw little idle.
 */
final class ComputerLoad {

    /* The load the last whole tick ended with. */
    private double now;
    /* The most this tick has been said to work so far. */
    private double ticking;

    /** The share of its parts' watts a machine draws at rest. */
    static final double IDLE_SHARE = 0.3;

    /** Says the machine worked {@code share} of what it can this tick; the most said is what counts. */
    void report(final double share) {
        if (share > this.ticking) {
            this.ticking = Math.min(1.0, share);
        }
    }

    /** Ends a tick: what it was said to work becomes its load, and the next tick starts at rest. */
    double turn() {
        this.now = this.ticking;
        this.ticking = 0.0;
        return this.now;
    }

    /** The load the last whole tick ended with. */
    double now() {
        return this.now;
    }

    /** The load as a whole percent, as a system monitor shows it. */
    int percent() {
        return (int) Math.round(this.now * 100.0);
    }

    /**
     * What parts rated at {@code watts} draw at {@code load}: their resting share, and the rest as they work; at full
     * load exactly their watts.
     */
    static double drawn(final double watts, final double load) {
        return watts - watts * (1.0 - IDLE_SHARE) * (1.0 - Math.max(0.0, Math.min(1.0, load)));
    }
}
