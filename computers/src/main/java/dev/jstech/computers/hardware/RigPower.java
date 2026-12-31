/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * How a Mining Computer's power supplies share its work (computers/docs/design/teracoin.md). It has places for four:
 * their watts add up, and its cards are shared among them in order, from the left. The first feeds the board too, with
 * all that sits on it. A supply that was wired as the rig started and is out, has failed or is asked for more than it
 * gives turns off the cards it feeds and no others; the first turns off the whole rig. Pure.
 *
 * @param feeders the place of the supply that feeds each riser's card, or -1 for none
 * @param loads   the watts asked of the supply in each place
 * @param tops    the watts the supply in each place gives, nothing for a place with none that works
 * @param working a bit for each place whose supply is in, works and holds what is asked of it
 */
public record RigPower(List<Integer> feeders, List<Integer> loads, List<Integer> tops, int working) {

    /** How many places for a supply a rig has. */
    public static final int PLACES = 4;
    /** A rig with no supply at all. */
    public static final RigPower NONE = new RigPower(List.of(), nothing(), nothing(), 0);
    private static final int PERCENT = 100;

    public RigPower {
        feeders = List.copyOf(feeders);
        loads = List.copyOf(loads);
        tops = List.copyOf(tops);
    }

    /**
     * The sharing of a rig whose board and what sits on it draw {@code board} watts.
     *
     * @param board    what the board takes, with its processor, its memory and its disk
     * @param cards    the watts of the card on each riser, nothing for a riser with none
     * @param supplies the supply that works in each place, null for a place with none
     * @param wired    a bit for each place whose supply the cards are shared among, in or not
     */
    public static RigPower of(final int board, final List<Integer> cards, final List<PsuSpec> supplies,
                              final int wired) {
        final List<Integer> places = new ArrayList<>();
        for (int place = 0; place < PLACES; place++) {
            if ((wired >> place & 1) != 0) {
                places.add(place);
            }
        }
        final List<Integer> feeders = new ArrayList<>(cards.size());
        final int[] loads = new int[PLACES];
        loads[0] = board;
        for (int riser = 0; riser < cards.size(); riser++) {
            final int feeder = places.isEmpty() ? -1 : places.get(riser * places.size() / cards.size());
            feeders.add(feeder);
            if (feeder >= 0) {
                loads[feeder] += cards.get(riser);
            }
        }
        final List<Integer> asked = new ArrayList<>(PLACES);
        final List<Integer> tops = new ArrayList<>(PLACES);
        int working = 0;
        for (int place = 0; place < PLACES; place++) {
            final PsuSpec supply = supplies.get(place);
            asked.add(loads[place]);
            tops.add(supply == null ? 0 : supply.wattage());
            if (supply != null && (supply.autoScaling() || loads[place] <= supply.wattage())) {
                working |= 1 << place;
            }
        }
        return new RigPower(feeders, asked, tops, working);
    }

    /** The place of the supply that feeds the card on riser {@code riser}, or -1 for none. */
    public int feeder(final int riser) {
        return riser < 0 || riser >= feeders.size() ? -1 : feeders.get(riser);
    }

    /** Whether the supply in {@code place} is in, works and holds what is asked of it. */
    public boolean works(final int place) {
        return place >= 0 && (working >> place & 1) != 0;
    }

    /** Whether the card on riser {@code riser} has its watts. */
    public boolean feeds(final int riser) {
        return works(feeder(riser));
    }

    /**
     * The supplies that work as one: what they give together, and the share of what they take from the line that
     * reaches the parts, each counted by what it gives now. Null when the first gives nothing, with which the rig
     * stops.
     */
    public @Nullable PsuSpec together(final List<PsuSpec> supplies) {
        final PsuSpec first = supplies.getFirst();
        if (first == null) {
            return null;
        }
        if (!works(0)) {
            return first;
        }
        int watts = 0;
        int given = 0;
        double line = 0;
        boolean scales = false;
        for (int place = 0; place < PLACES; place++) {
            final PsuSpec supply = supplies.get(place);
            if (!works(place) || supply == null) {
                continue;
            }
            watts += supply.wattage();
            given += loads.get(place);
            line += loads.get(place) * (double) PERCENT / supply.efficiencyPercent();
            scales |= supply.autoScaling();
        }
        final int efficiency = line <= 0 ? first.efficiencyPercent()
                : (int) Math.clamp(Math.round(given * PERCENT / line), 1, PERCENT);
        return new PsuSpec(watts, efficiency, scales, first.lifeDays(), 1);
    }

    private static List<Integer> nothing() {
        return Collections.nCopies(PLACES, 0);
    }
}
