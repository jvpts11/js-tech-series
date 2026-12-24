/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.power;

import dev.jstech.core.id.IStableId;
import dev.jstech.core.id.StableIds;

/**
 * A UPS's test of its battery, as a real one runs at the press of a button: for a few seconds the battery carries the
 * load with the line still there, and it passes when it held to the end. Pure, so it is tested without the game.
 */
public final class UpsSelfTest {

    private int left;
    private State state = State.NEVER;

    /** How long a test runs, in ticks. */
    public static final int TICKS = 100;

    /** Starts a test, unless one is running; whether it did. */
    public boolean start() {
        if (left > 0) {
            return false;
        }
        left = TICKS;
        state = State.RUNNING;
        return true;
    }

    /** Whether a test is running, the battery carrying the load. */
    public boolean running() {
        return left > 0;
    }

    /**
     * A tick of the UPS: {@code held} is whether its battery still has something to give. A battery that runs out ends
     * the test failed, and the line takes the load back at once.
     */
    public void tick(final boolean held) {
        if (left <= 0) {
            return;
        }
        if (!held) {
            left = 0;
            state = State.FAILED;
        } else if (--left == 0) {
            state = State.PASSED;
        }
    }

    /** The line went while the test ran: it ends there, the battery carrying the load in earnest. */
    public void cutShort() {
        if (left > 0) {
            left = 0;
            state = State.NEVER;
        }
    }

    public State state() {
        return state;
    }

    /** How the test stands, or how the last one went; sent by its id. */
    public enum State implements IStableId {
        /** None was run since the world was loaded. */
        NEVER(0),
        RUNNING(1),
        PASSED(2),
        FAILED(3);

        private final int id;

        private static final StableIds<State> IDS = StableIds.of(State.class);

        State(final int id) {
            this.id = id;
        }

        /** The state that declares {@code id}; an id none declares reads as no test. */
        public static State byId(final int id) {
            return IDS.byId(id, NEVER);
        }

        @Override
        public int id() {
            return id;
        }
    }
}
