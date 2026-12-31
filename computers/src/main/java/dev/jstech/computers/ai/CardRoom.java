/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Where what a machine's models take sits (computers/docs/design/ai.md): the weights first, in the order they were
 * loaded, in video memory while it lasts and past it in system memory; then the conversations, the ones being answered
 * before the rest and the last spoken in first. One being answered is on the cards as far as there is room. One left
 * alone waits whole in system memory when the cards are full, and is let go of when that is full too: it is read in
 * again when it is answered, so nothing said in it is lost.
 *
 * <p>Pure arithmetic: worked out anew at every change, so one figure is behind every screen that shows it. Machines
 * whose cards an interconnect joins share one video memory and keep each its own system memory.
 *
 * @param weights where each model's weights sit, in the order they were given
 * @param talks   where each conversation sits, in the order they were given
 */
public record CardRoom(List<Offload> weights, List<Seat> talks) {

    public CardRoom {
        weights = List.copyOf(weights);
        talks = List.copyOf(talks);
    }

    /**
     * Where all of it sits with {@code vram} bytes of video memory between the machines and {@code memory}, each one's
     * own system memory.
     */
    public static CardRoom of(final long vram, final long[] memory, final List<Weights> weights,
                              final List<Talk> talks) {
        final long[] free = memory.clone();
        long cards = Math.max(0L, vram);
        final List<Offload> placed = new ArrayList<>(weights.size());
        for (final Weights each : weights) {
            // What fits in neither, as when a window opened on the card since, is held in system memory all the same.
            final long here = Math.min(cards, each.bytes());
            placed.add(new Offload(here, each.bytes() - here));
            cards -= here;
            free[each.machine()] = Math.max(0L, free[each.machine()] - (each.bytes() - here));
        }
        final List<Integer> order = new ArrayList<>(talks.size());
        for (int i = 0; i < talks.size(); i++) {
            order.add(i);
        }
        order.sort(Comparator.comparing((Integer at) -> !talks.get(at).answering())
                .thenComparing(at -> -talks.get(at).spokenAt()));
        final Seat[] seats = new Seat[talks.size()];
        for (final int at : order) {
            final Talk talk = talks.get(at);
            final Seat seat = seat(talk, cards, free[talk.machine()]);
            seats[at] = seat;
            cards -= seat.offload().vramBytes();
            free[talk.machine()] = Math.max(0L, free[talk.machine()] - seat.offload().memoryBytes());
        }
        return new CardRoom(placed, List.of(seats));
    }

    private static Seat seat(final Talk talk, final long cards, final long memory) {
        if (talk.bytes() <= cards) {
            return new Seat(Place.CARDS, new Offload(talk.bytes(), 0L));
        }
        if (talk.answering()) {
            return new Seat(Place.CARDS, new Offload(cards, talk.bytes() - cards));
        }
        return talk.bytes() <= memory ? new Seat(Place.MEMORY, new Offload(0L, talk.bytes()))
                : new Seat(Place.LET_GO, Offload.NONE);
    }

    /** Where a conversation sits: on the cards, waiting in system memory, or nowhere until it is answered again. */
    public enum Place {
        CARDS,
        MEMORY,
        LET_GO
    }

    /** A model's weights on the machine of that index, and any window it keeps ready beside them. */
    public record Weights(int machine, long bytes) {
    }

    /** A conversation on the machine of that index: what it takes, whether it is being answered, when it last was. */
    public record Talk(int machine, long bytes, boolean answering, long spokenAt) {
    }

    /** Where one conversation sits, and how much of it is in which memory. */
    public record Seat(Place place, Offload offload) {
    }
}
