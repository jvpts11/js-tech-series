/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Where a service stands in this run of its machine (computers/docs/design/internet.md): running as a process, waiting
 * to be started again, stopped, or given up on; and the decisions systemd makes about it. A service that falls is
 * started again after its wait, but one started five times in ten seconds is left failed, as systemd's start limit
 * leaves it, so a program that falls the moment it starts does not take the machine with it.
 *
 * @param state   where it stands
 * @param pid     its process while it runs, 0 when it does not
 * @param since   the tick it came to stand there
 * @param due     the tick it is started again, while it waits to be
 * @param starts  the ticks of its latest starts, for the start limit
 * @param restarts how many times it was started again since it was last started by hand
 */
public record ServiceRun(State state, int pid, long since, long due, List<Long> starts, int restarts) {

    /** A service never started in this run. */
    public static final ServiceRun DOWN = new ServiceRun(State.INACTIVE, 0, 0L, 0L, List.of(), 0);
    /** How many starts the start limit lets through in its window, as systemd's StartLimitBurst. */
    public static final int START_LIMIT_BURST = 5;
    /** The start limit's window, ten seconds, as systemd's StartLimitIntervalSec. */
    public static final long START_LIMIT_TICKS = 200L;

    public ServiceRun {
        state = state == null ? State.INACTIVE : state;
        starts = starts == null ? List.of() : List.copyOf(starts);
    }

    /** Whether its process is running. */
    public boolean active() {
        return state == State.ACTIVE;
    }

    /** Started as process {@code process} at {@code now}, by hand or by the system: the restart count starts over. */
    public ServiceRun startedByHand(final int process, final long now) {
        return new ServiceRun(State.ACTIVE, process, now, 0L, recent(now, true), 0);
    }

    /** Started again as process {@code process} at {@code now}, after it fell. */
    public ServiceRun startedAgain(final int process, final long now) {
        return new ServiceRun(State.ACTIVE, process, now, 0L, recent(now, true), restarts);
    }

    /** Stopped by hand at {@code now}: it stays down whatever its policy says. */
    public ServiceRun stopped(final long now) {
        return new ServiceRun(State.INACTIVE, 0, now, 0L, starts, restarts);
    }

    /** Could not be started at {@code now}: its program is missing, or does not run. */
    public ServiceRun couldNotStart(final long now) {
        return new ServiceRun(State.FAILED, 0, now, 0L, starts, restarts);
    }

    /**
     * Its process ended at {@code now}, failed or not: started again after the unit's wait when its policy says so and
     * the start limit lets it, failed when it fell and is not, down when it ended well.
     */
    public ServiceRun ended(final ServiceUnit unit, final boolean failed, final long now) {
        if (unit.restart().after(failed)) {
            if (recent(now, false).size() >= START_LIMIT_BURST) {
                return new ServiceRun(State.FAILED, 0, now, 0L, starts, restarts);
            }
            return new ServiceRun(State.WAITING, 0, now, now + unit.restartTicks(), starts, restarts + 1);
        }
        return new ServiceRun(failed ? State.FAILED : State.INACTIVE, 0, now, 0L, starts, restarts);
    }

    /** Whether it waits to be started again and its wait is over at {@code now}. */
    public boolean dueAt(final long now) {
        return state == State.WAITING && now >= due;
    }

    /* Its starts within the limit's window at now, with now among them when it starts now. */
    private List<Long> recent(final long now, final boolean starting) {
        final List<Long> out = new ArrayList<>();
        for (final long tick : starts) {
            if (now - tick < START_LIMIT_TICKS) {
                out.add(tick);
            }
        }
        if (starting) {
            out.add(now);
        }
        return out;
    }

    /** Where a service stands, with the words systemd shows for it. */
    public enum State {
        /** Its process runs. */
        ACTIVE("active", "running", "active (running)"),
        /** It fell and waits to be started again. */
        WAITING("activating", "auto-restart", "activating (auto-restart)"),
        /** Stopped, or ended well with nothing to start it again. */
        INACTIVE("inactive", "dead", "inactive (dead)"),
        /** It fell and is not started again, or could not start. */
        FAILED("failed", "failed", "failed");

        private final String id;
        private final String sub;
        private final String shown;

        State(final String id, final String sub, final String shown) {
            this.id = id;
            this.sub = sub;
            this.shown = shown;
        }

        /** What {@code systemctl is-active} answers for it. */
        public String id() {
            return id;
        }

        /** What {@code systemctl list-units} shows under SUB for it. */
        public String sub() {
            return sub;
        }

        /** What {@code systemctl status} shows on its Active line. */
        public String shown() {
            return shown;
        }

        /** The state of that word, as a save wrote it. */
        public static Optional<State> byId(final String typed) {
            for (final State one : values()) {
                if (one.id.equals(typed)) {
                    return Optional.of(one);
                }
            }
            return Optional.empty();
        }
    }
}
