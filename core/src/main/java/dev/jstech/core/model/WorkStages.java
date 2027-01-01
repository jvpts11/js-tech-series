/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.model;

import dev.jstech.core.id.IStableName;
import java.util.List;
import java.util.Objects;
import org.jetbrains.annotations.ApiStatus;

/**
 * Where a machine is in its work, by the clock its model, its effects and its screen all go by: at rest, then its
 * start once, its working loop round and round while it works, and its finish once as it stops. What one leaves, the
 * next takes up, so nothing jumps; only the loop is left half way, at the seconds it says nothing great is under way,
 * and {@link #blends} then. Pure.
 *
 * <p>Ask {@link #advance} with the time now before reading it; asked twice in a moment it changes nothing, so whoever
 * comes first moves it.</p>
 */
@ApiStatus.Experimental
public final class WorkStages {

    private final Lengths lengths;
    private Stage stage = Stage.REST;
    private double time;
    private double lastAt = Double.NaN;
    private int turn;
    private boolean blends;

    /** How long the start of a stage entered from the middle of the loop takes to blend, in seconds. */
    public static final double BLEND = 0.2;
    /* Not asked for this long, in seconds, it is taken up where a machine seen anew would be. */
    private static final double FORGOTTEN = 2.0;

    public WorkStages(final Lengths lengths) {
        this.lengths = Objects.requireNonNull(lengths, "lengths");
    }

    /**
     * Moves it on to {@code now}, in seconds: a machine {@code working} or not since it was last asked. One first
     * asked about while it works is in the middle of its loop, not at its start: the player has only come upon it.
     */
    public void advance(final boolean working, final double now) {
        final double gone = now - this.lastAt;
        this.lastAt = now;
        if (Double.isNaN(gone) || gone < 0 || gone > FORGOTTEN) {
            final boolean loops = working && this.lengths.working() > 0;
            enter(loops ? Stage.WORKING : Stage.REST, loops ? Math.max(0, now) % this.lengths.working() : 0, false);
            return;
        }
        switch (this.stage) {
            case REST -> {
                if (working) {
                    enter(this.lengths.start() > 0 ? Stage.START : Stage.WORKING, 0, false);
                }
            }
            case START -> {
                this.time += gone;
                if (this.time >= this.lengths.start()) {
                    final double over = this.time - this.lengths.start();
                    enter(working ? Stage.WORKING : afterWork(), over, false);
                }
            }
            case WORKING -> loop(working, gone);
            case FINISH -> {
                this.time += gone;
                if (this.time >= this.lengths.finish()) {
                    final double over = this.time - this.lengths.finish();
                    enter(!working ? Stage.REST : this.lengths.start() > 0 ? Stage.START : Stage.WORKING, over, false);
                }
            }
        }
    }

    /** The stage it is in. */
    public Stage stage() {
        return this.stage;
    }

    /** How far into its stage it is, in seconds; into this round of it for the loop. */
    public double time() {
        return this.time;
    }

    /** A number that changes each time a stage begins, and each time the loop goes round. */
    public int turn() {
        return this.turn;
    }

    /** Whether the stage it is in was entered from the middle of another, so a model blends into it. */
    public boolean blends() {
        return this.blends;
    }

    /** How long its stages are. */
    public Lengths lengths() {
        return this.lengths;
    }

    private void loop(final boolean working, final double gone) {
        final double from = this.time;
        this.time += gone;
        if (!working) {
            final double left = this.lengths.leftBetween(from, this.time);
            if (!Double.isNaN(left)) {
                enter(afterWork(), this.time - left, true);
                return;
            }
        }
        if (this.time >= this.lengths.working()) {
            this.time -= this.lengths.working();
            this.turn++;
            this.blends = false;
        }
    }

    private Stage afterWork() {
        return this.lengths.finish() > 0 ? Stage.FINISH : Stage.REST;
    }

    private void enter(final Stage next, final double into, final boolean blending) {
        this.stage = next;
        this.time = next == Stage.REST ? 0 : into;
        this.blends = blending;
        this.turn++;
    }

    /** What a machine is at. */
    public enum Stage implements IStableName {
        /** Standing still: its model as its start begins. */
        REST("rest"),
        /** Beginning its work, once. */
        START("start"),
        /** Its work, round and round. */
        WORKING("working"),
        /** Ending its work, once. */
        FINISH("finish");

        private final String serializedName;

        Stage(final String serializedName) {
            this.serializedName = serializedName;
        }

        /** Its name, that of its animation in a model and of its frames on a screen. */
        @Override
        public String serializedName() {
            return this.serializedName;
        }
    }

    /**
     * How long each stage is, in seconds, and when the loop may be left.
     *
     * @param start   its start, 0 for none
     * @param working one round of its loop
     * @param finish  its finish, 0 for none
     * @param leaves  the seconds of a round its loop may be left at, from 0 up; none for any whole second
     */
    public record Lengths(double start, double working, double finish, List<Double> leaves) {

        public Lengths {
            if (start < 0 || working < 0 || finish < 0) {
                throw new IllegalArgumentException("a stage lasts a while or none: " + start + ", " + working + ", "
                        + finish);
            }
            leaves = List.copyOf(leaves);
        }

        /*
         * The first moment after {@code from} and up to {@code to}, both counted from a round's beginning, the loop
         * may be left at, or not a number for none.
         */
        private double leftBetween(final double from, final double to) {
            if (this.leaves.isEmpty()) {
                final double whole = Math.floor(from) + 1;
                return whole <= to ? whole : Double.NaN;
            }
            double first = Double.NaN;
            for (final double leave : this.leaves) {
                // The next round's too: a round's beginning is the end of the one before it.
                for (double at = leave; at <= to; at += Math.max(this.working, 1)) {
                    if (at > from && !(at >= first)) {
                        first = at;
                    }
                }
            }
            return first;
        }
    }
}
