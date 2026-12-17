/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.virt;

import dev.jstech.core.id.IStableName;
import dev.jstech.core.id.StableNames;

/**
 * One Solarix zone (computers/docs/design/virtual-machines.md): an environment of its own on the same system, with
 * its name and services, its share of the processors when they are busy, and a ceiling on its memory.
 *
 * @param name   the zone's name, which zoneadm and zlogin go by
 * @param number its number while it runs, as zoneadm lists it
 * @param state  how far along it is: configured, installed or running
 * @param shares its CPU shares: when the processors are busy each running zone gets its shares' part of them
 * @param capMb  its memory ceiling in megabytes, 0 for none
 */
public record ZoneDef(String name, int number, State state, int shares, int capMb) {

    /** The memory a running zone holds of its own, for its services, in megabytes. */
    public static final int RUNNING_MB = 128;
    /** The shares a zone has when it is given none, and the global zone's. */
    public static final int DEFAULT_SHARES = 10;

    public ZoneDef {
        name = name == null ? "" : name;
        state = state == null ? State.CONFIGURED : state;
        shares = Math.max(1, shares);
        capMb = Math.max(0, capMb);
    }

    /** The same zone in {@code next}. */
    public ZoneDef in(final State next) {
        return new ZoneDef(name, number, next, shares, capMb);
    }

    /** The same zone with {@code cpuShares} and {@code ceilingMb}. */
    public ZoneDef sized(final int cpuShares, final int ceilingMb) {
        return new ZoneDef(name, number, state, cpuShares, ceilingMb);
    }

    /** How far along a zone is, as zoneadm says it. */
    public enum State implements IStableName {
        CONFIGURED("configured"), INSTALLED("installed"), RUNNING("running");

        private static final StableNames<State> NAMES = StableNames.of(State.class);
        private final String id;

        State(final String id) {
            this.id = id;
        }

        @Override
        public String serializedName() {
            return id;
        }

        /** The state that answers to {@code id}, configured for none. */
        public static State byId(final String id) {
            return NAMES.byName(id, CONFIGURED);
        }
    }
}
