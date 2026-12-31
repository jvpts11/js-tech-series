/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

import java.util.ArrayList;
import java.util.List;

/**
 * What a driver says of a machine's graphics cards: each one's heat, watts, memory and work, and what is on them
 * (computers/docs/design/ai.md). Plain figures, so the command that prints them is tested on its own.
 *
 * @param cards  the cards, the first first
 * @param joined whether their memory is one, as a server's baseboard makes it
 * @param tokens the tokens they generate a second now
 * @param held   what is on them
 */
public record CardReport(List<Card> cards, boolean joined, long tokens, List<Held> held) {

    /** A machine with no card of this driver's. */
    public static final CardReport NONE = new CardReport(List.of(), false, 0L, List.of());
    private static final int IDLE_PERCENT = 15;
    private static final int SPREAD = 5;

    public CardReport {
        cards = List.copyOf(cards);
        held = List.copyOf(held);
    }

    /** The memory taken of all the cards, in megabytes. */
    public long usedMb() {
        return cards.stream().mapToLong(Card::usedMb).sum();
    }

    /** The memory of all the cards, in megabytes. */
    public long totalMb() {
        return cards.stream().mapToLong(Card::totalMb).sum();
    }

    /** What all the cards draw now, in watts. */
    public int watts() {
        return cards.stream().mapToInt(Card::watts).sum();
    }

    /**
     * How hard the card {@code card} works in a machine at {@code load} percent, in the second {@code second}: the
     * cards of a machine never work quite alike, so each is a little off the machine's own figure.
     */
    public static int workOf(final int load, final int card, final long second) {
        return load <= 0 ? 0 : Math.clamp(load - SPREAD + Math.floorMod(card * 7L + second * 3L, 5L) * 3L, 1, 100);
    }

    /** What a card rated at {@code rated} watts draws at {@code work} percent. */
    public static int wattsAt(final int rated, final int work) {
        return rated * IDLE_PERCENT / 100 + (rated - rated * IDLE_PERCENT / 100) * Math.clamp(work, 0, 100) / 100;
    }

    /**
     * Which of cards with {@code roomsMb} of memory each, filled one after another, hold what goes from {@code from}
     * to {@code to}, in megabytes; the first of them counted from 0.
     */
    public static List<Integer> cardsOf(final List<Long> roomsMb, final long from, final long to) {
        long at = 0L;
        final List<Integer> out = new ArrayList<>();
        for (int i = 0; i < roomsMb.size(); i++) {
            if (to > at && from < at + roomsMb.get(i)) {
                out.add(i);
            }
            at += roomsMb.get(i);
        }
        return out;
    }

    /** One card: its name, its heat, its watts now and at most, its memory taken and whole, and its work. */
    public record Card(String name, int celsius, int watts, int rated, long usedMb, long totalMb, int percent) {
    }

    /**
     * One thing on the cards.
     *
     * @param cards  the cards it is on
     * @param kind   what it is
     * @param name   the model's name, or the conversation's title
     * @param who    whose conversation it is
     * @param tokens how long a conversation is
     * @param mb     what it takes, in megabytes
     */
    public record Held(List<Integer> cards, Kind kind, String name, String who, long tokens, long mb) {

        public Held {
            cards = List.copyOf(cards);
        }
    }

    /** What a thing on the cards is. */
    public enum Kind {
        MODEL,
        LOADING,
        TALK,
        SCREEN
    }
}
