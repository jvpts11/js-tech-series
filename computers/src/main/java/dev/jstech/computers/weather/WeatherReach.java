/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.weather;

/**
 * How far ahead a forecast sees for the compute that works it out (computers/docs/design/servers-and-racks.md): six
 * hours on a computer alone, a day on a server, five days on eight of a supercomputer's nodes and ten on forty-eight,
 * growing evenly between those. A game day is twenty-four thousand ticks, so an hour is a thousand.
 */
public final class WeatherReach {

    public static final int HOUR = 1_000;
    public static final int DAY = 24 * HOUR;
    /** A computer alone, working the weather out itself. */
    public static final int ALONE = 6 * HOUR;
    /** A server working it out. */
    public static final int SERVER = DAY;
    /** Eight nodes of a supercomputer. */
    public static final int EIGHT_NODES = 5 * DAY;
    /** Forty-eight nodes, and the furthest any compute sees. */
    public static final int FORTY_EIGHT_NODES = 10 * DAY;
    public static final int FEW = 8;
    public static final int MANY = 48;

    private WeatherReach() {
    }

    /**
     * How far {@code nodes} of a supercomputer see: from a day on one node to five on eight, then to ten on
     * forty-eight; no further with more.
     */
    public static int ofNodes(final int nodes) {
        if (nodes <= 0) {
            return 0;
        }
        if (nodes >= MANY) {
            return FORTY_EIGHT_NODES;
        }
        if (nodes >= FEW) {
            return EIGHT_NODES + (FORTY_EIGHT_NODES - EIGHT_NODES) * (nodes - FEW) / (MANY - FEW);
        }
        return SERVER + (EIGHT_NODES - SERVER) * (nodes - 1) / (FEW - 1);
    }

    /** The fewest nodes that see as far as {@code ticks}, at most forty-eight. */
    public static int nodesFor(final int ticks) {
        for (int nodes = 1; nodes < MANY; nodes++) {
            if (ofNodes(nodes) >= ticks) {
                return nodes;
            }
        }
        return MANY;
    }

    /** The fewest nodes that see {@code days} whole days ahead, at most the forty-eight that see ten. */
    public static int nodesForDays(final int days) {
        return nodesFor(Math.max(1, Math.min(days, FORTY_EIGHT_NODES / DAY)) * DAY);
    }
}
