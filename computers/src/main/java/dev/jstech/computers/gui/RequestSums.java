/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntPredicate;

/** The sums of a request for items: what each place gives of it, how long it takes, and the statement that asks it. */
public final class RequestSums {

    private static final double TICKS_PER_SECOND = 20.0;

    private RequestSums() {
    }

    /**
     * How many of {@code wanted} each place gives, the first places first, as the network takes them.
     *
     * @param held what each place has, and {@code from} whether it may give any
     */
    public static List<Long> shares(final List<Long> held, final IntPredicate from, final long wanted) {
        final List<Long> out = new ArrayList<>();
        long left = wanted;
        for (int i = 0; i < held.size(); i++) {
            final long given = from.test(i) ? Math.min(left, held.get(i)) : 0L;
            out.add(given);
            left -= given;
        }
        return out;
    }

    /**
     * Seconds until {@code amount} is all there, never less than one.
     *
     * @param speed items a tick the way carries, and {@code busy} how many of those others use now
     * @param away  ticks something takes to cross, on top
     */
    public static long seconds(final long amount, final long speed, final long busy, final int away) {
        final double each = Math.max(1L, speed - busy);
        return Math.max(1L, (long) Math.ceil((amount / each + away) / TICKS_PER_SECOND));
    }

    /**
     * The statement that brings items to the computer that asks.
     *
     * @param from  the server it takes from, by its name; empty for any
     * @param level the word of the level it is queued at, or empty for the usual one
     */
    public static String take(final long amount, final String item, final String from, final String level) {
        return "SELECT " + amount + " " + item + (from.isEmpty() ? "" : " FROM " + from) + level(level) + ";";
    }

    /** The statement that brings items from a federated network; from any of them for no name. */
    public static String receive(final long amount, final String item, final String network, final String level) {
        return "RECEIVE " + amount + " " + item + " FROM " + network(network) + level(level) + ";";
    }

    /** The statement that sends items of this network's to a federated one. */
    public static String send(final long amount, final String item, final String network, final String level) {
        return "SEND " + amount + " " + item + " TO " + network(network) + level(level) + ";";
    }

    /** The statement that holds items by hand. */
    public static String lock(final long amount, final String item) {
        return "LOCK " + amount + " " + item + ";";
    }

    private static String network(final String name) {
        return name.isEmpty() ? "ANY NETWORK" : "NETWORK '" + name.replace("'", "''") + "'";
    }

    private static String level(final String level) {
        return level.isEmpty() ? "" : " PRIORITY " + level;
    }
}
