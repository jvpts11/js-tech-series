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
    /* What its graphics card works at, drawing its programs' windows, as a share of all the machine can do. */
    private double drawing;
    /*
     * The load as a system monitor shows it: about the last second's, as a real one shows the share of its sampling
     * time the processor was busy. Read once a second, the last tick alone was nearly always a tick between the steps
     * of a craft or the moves of a transfer, and showed nothing.
     */
    private double shown;

    /** The share of its parts' watts a machine draws at rest. */
    static final double IDLE_SHARE = 0.3;
    /* How much of a machine at full work a card drawing at full is: a first estimate, to tune in play. */
    private static final double CARD_SHARE = 0.5;
    /*
     * How much of the shown load each tick replaces: a twentieth, a running average over about the last second, as a
     * task manager's graph smooths what it samples. A second of full work shows about two thirds, two seconds nine
     * tenths, and a single tick's burst a twentieth.
     */
    private static final double SHOWN_STEP = 1.0 / 20.0;

    /** Says the machine worked {@code share} of what it can this tick; the most said is what counts. */
    void report(final double share) {
        if (share > this.ticking) {
            this.ticking = Math.min(1.0, share);
        }
    }

    /**
     * Says the graphics card draws at {@code permille} of all it can, until told another: work of the card's own,
     * which draws watts and heats the machine beside its processors' and is no part of the load shown as theirs.
     */
    void drawing(final int permille) {
        this.drawing = Math.max(0.0, Math.min(1.0, permille / 1_000.0)) * CARD_SHARE;
    }

    /** Ends a tick: what it was said to work becomes its load, and the next tick starts at rest. */
    double turn() {
        this.shown += (this.ticking - this.shown) * SHOWN_STEP;
        this.now = Math.max(this.ticking, this.drawing);
        this.ticking = 0.0;
        return this.now;
    }

    /** The load the last whole tick ended with. */
    double now() {
        return this.now;
    }

    /** The load as a whole percent, as its parts draw and heat by it. */
    int percent() {
        return (int) Math.round(this.now * 100.0);
    }

    /** The load as a system monitor shows it, about the last second's, from nothing to all. */
    double shown() {
        return this.shown;
    }

    /** That load as a whole percent. */
    int shownPercent() {
        return (int) Math.round(this.shown * 100.0);
    }

    /**
     * What parts rated at {@code watts} draw at {@code load}: their resting share, and the rest as they work; at full
     * load exactly their watts.
     */
    static double drawn(final double watts, final double load) {
        return watts - watts * (1.0 - IDLE_SHARE) * (1.0 - Math.max(0.0, Math.min(1.0, load)));
    }
}
