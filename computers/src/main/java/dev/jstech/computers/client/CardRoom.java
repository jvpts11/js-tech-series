/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import java.util.Arrays;

/**
 * Where the cards of a board are drawn, so that none passes through the one beside it: a server's board has its slots
 * a card's width apart, and a graphics card is two or three wide. Each card stays on its own slot while nothing else
 * is in its way, goes to the nearest free slot it fits otherwise, and when the board has no room for them all as they
 * are, they are drawn thinner, one after the other from the top. Heights are in pixels of the board's model, a card
 * reaching down from its slot and a little over it.
 */
final class CardRoom {

    /* Two cards as near as this do not touch, for the roundings of their models. */
    private static final double NEAR = 0.02;
    /* What is left between two cards drawn thinner. */
    private static final double GAP = 0.05;

    private CardRoom() {
    }

    /** How far from its own slot a card is drawn, up the board, and how much of its thickness it keeps. */
    record Place(double shift, double keeps) {

        /** On its own slot, as thick as it is. */
        static final Place OWN = new Place(0.0, 1.0);
    }

    /**
     * Where each card goes. {@code slots} are the heights of the slots the cards are in, one each; {@code spare} those
     * of every slot of the board; {@code low} and {@code high} how far each card reaches under its slot, a number
     * under 0, and over it; {@code foot} the lowest a moved card may reach.
     */
    static Place[] places(final double[] slots, final double[] spare, final double[] low, final double[] high,
                          final double foot) {
        final Place[] places = new Place[slots.length];
        Arrays.fill(places, Place.OWN);
        if (!anyMeet(slots, low, high)) {
            return places;
        }
        return onSlots(slots, spare, low, high, foot, places) ? places : thinner(slots, low, high, foot);
    }

    private static boolean anyMeet(final double[] slots, final double[] low, final double[] high) {
        for (int k = 1; k < slots.length; k++) {
            for (int other = 0; other < k; other++) {
                if (meet(slots[k], low[k], high[k], slots[other], low[other], high[other])) {
                    return true;
                }
            }
        }
        return false;
    }

    /* Each card on its own slot or on the nearest one it fits; false when one fits none. */
    private static boolean onSlots(final double[] slots, final double[] spare, final double[] low,
                                   final double[] high, final double foot, final Place[] places) {
        final double[] at = new double[slots.length];
        for (int k = 0; k < slots.length; k++) {
            double best = Double.NaN;
            for (int s = -1; s < spare.length; s++) {
                final double slot = s < 0 ? slots[k] : spare[s];
                final boolean nearer = Double.isNaN(best) || Math.abs(slot - slots[k]) < Math.abs(best - slots[k]);
                if (nearer && (s < 0 || slot + low[k] >= foot) && free(slot, k, at, low, high)) {
                    best = slot;
                }
            }
            if (Double.isNaN(best)) {
                return false;
            }
            at[k] = best;
            places[k] = best == slots[k] ? Place.OWN : new Place(best - slots[k], 1.0);
        }
        return true;
    }

    /* Whether card {@code k} on {@code slot} meets none of the cards placed before it. */
    private static boolean free(final double slot, final int k, final double[] at, final double[] low,
                                final double[] high) {
        for (int other = 0; other < k; other++) {
            if (meet(slot, low[k], high[k], at[other], low[other], high[other])) {
                return false;
            }
        }
        return true;
    }

    /* One under the other from the highest slot taken to the foot, each as much thinner as the room asks. */
    private static Place[] thinner(final double[] slots, final double[] low, final double[] high, final double foot) {
        final Integer[] order = new Integer[slots.length];
        double top = Double.NEGATIVE_INFINITY;
        double thick = 0.0;
        for (int k = 0; k < slots.length; k++) {
            order[k] = k;
            top = Math.max(top, slots[k] + high[k]);
            thick += high[k] - low[k];
        }
        Arrays.sort(order, (a, b) -> Double.compare(slots[b], slots[a]));
        final double room = top - foot - GAP * (slots.length - 1);
        final double keeps = Math.clamp(room / thick, 0.1, 1.0);
        final Place[] places = new Place[slots.length];
        double from = top;
        for (final int k : order) {
            places[k] = new Place(from - high[k] * keeps - slots[k], keeps);
            from -= (high[k] - low[k]) * keeps + GAP;
        }
        return places;
    }

    private static boolean meet(final double slot, final double low, final double high, final double other,
                                final double otherLow, final double otherHigh) {
        return slot + low + NEAR < other + otherHigh && other + otherLow + NEAR < slot + high;
    }
}
