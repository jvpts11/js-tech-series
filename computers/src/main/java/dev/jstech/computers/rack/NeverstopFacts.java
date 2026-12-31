/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.rack;

import dev.jstech.core.id.IStableId;
import java.util.Objects;

/**
 * How a Neverstop server stands with the other one in its rack (computers/docs/design/servers-and-racks.md), as its
 * system and its rack's card say it: where each sits, whether the two run in step, and the last time one went down
 * and the other took over.
 *
 * @param selfU          the rack unit this server's top sits at, counted from 1
 * @param partnerU       the rack unit its partner's top sits at, 0 for none
 * @param state          how the pair stands
 * @param failoverDay    the day of the last failover, -1 for none yet
 * @param failoverMinute the minute of that day it happened
 * @param downU          the rack unit of the server that went down then, 0 for none
 * @param checkpoints    the checkpoints this server has sent its partner since it came up
 */
public record NeverstopFacts(int selfU, int partnerU, State state, long failoverDay, int failoverMinute, int downU,
                             long checkpoints) {

    public NeverstopFacts {
        Objects.requireNonNull(state, "state");
    }

    /** How a pair stands, by an id from 1 that travels to the rack's screen, where 0 is no Neverstop server. */
    public enum State implements IStableId {
        /** The server has no partner in its rack. */
        ALONE(1),
        /** Both run, every process a primary in one and its backup in the other. */
        IN_STEP(2),
        /** Its partner is down, and every process runs here as the primary, with no backup. */
        RUNNING_ALONE(3),
        /** It is down, and its partner runs every process. */
        DOWN(4),
        /** Neither runs. */
        NEITHER_RUNS(5);

        private final int id;

        State(final int id) {
            this.id = id;
        }

        /** How a server with a partner stands, by whether its system is up and whether its partner's is. */
        public static State of(final boolean self, final boolean partner) {
            if (self) {
                return partner ? IN_STEP : RUNNING_ALONE;
            }
            return partner ? DOWN : NEITHER_RUNS;
        }

        @Override
        public int id() {
            return id;
        }
    }

    /** Whether a failover has happened since the pair met. */
    public boolean failedOver() {
        return failoverDay >= 0;
    }

    /** The time of the last failover as the system writes it: {@code Day 291 10:40}. */
    public String failoverTime() {
        return "Day " + failoverDay + " " + twoDigits(failoverMinute / 60) + ":" + twoDigits(failoverMinute % 60);
    }

    private static String twoDigits(final int value) {
        return value < 10 ? "0" + value : String.valueOf(value);
    }
}
