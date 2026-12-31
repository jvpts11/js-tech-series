/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CardRoomTest {

    /* A server's board: six slots a card's width apart, its foot at 5.5. */
    private static final double[] SERVER = {9.12, 8.53, 7.92, 7.33, 6.72, 6.12};
    private static final double SERVER_FOOT = 5.2;
    private static final double LOW = -1.75;
    private static final double HIGH = 0.25;

    @Test
    void places_leavesCardsThatDoNotMeetOnTheirOwnSlots() {
        final double[] slots = {4.0, 6.75, 9.5};
        for (final CardRoom.Place place : CardRoom.places(slots, slots, thick(3, LOW), thick(3, HIGH), 0.0)) {
            assertEquals(CardRoom.Place.OWN, place);
        }
    }

    @Test
    void places_movesTheSecondCardToTheNearestSlotItFits() {
        final double[] slots = {9.0, 8.5};
        final double[] board = {9.0, 8.5, 8.0, 7.5, 7.0, 6.5, 6.0, 5.5};
        final CardRoom.Place[] places = CardRoom.places(slots, board, thick(2, LOW), thick(2, HIGH), 3.0);
        assertEquals(CardRoom.Place.OWN, places[0]);
        assertEquals(-1.5, places[1].shift(), 1.0e-9);
        assertEquals(1.0, places[1].keeps(), 1.0e-9);
    }

    @Test
    void places_neverPutsOneCardThroughAnotherOnAServersBoard() {
        for (int cards = 2; cards <= SERVER.length; cards++) {
            final double[] slots = new double[cards];
            System.arraycopy(SERVER, 0, slots, 0, cards);
            final CardRoom.Place[] places =
                    CardRoom.places(slots, SERVER, thick(cards, LOW), thick(cards, HIGH), SERVER_FOOT);
            for (int a = 0; a < cards; a++) {
                assertTrue(foot(slots, places, a) >= SERVER_FOOT - 1.0e-6, cards + " cards, the " + a + "th low");
                for (int b = 0; b < a; b++) {
                    assertTrue(foot(slots, places, a) >= head(slots, places, b)
                            || foot(slots, places, b) >= head(slots, places, a), cards + " cards: " + a + ", " + b);
                }
            }
        }
    }

    @Test
    void places_drawsTheCardsThinnerOnlyWhenTheBoardHasNoRoom() {
        final double[] two = {SERVER[0], SERVER[1]};
        final double[] four = {SERVER[0], SERVER[1], SERVER[2], SERVER[3]};
        assertEquals(1.0, CardRoom.places(two, SERVER, thick(2, LOW), thick(2, HIGH), SERVER_FOOT)[1].keeps(), 0.01);
        assertTrue(CardRoom.places(four, SERVER, thick(4, LOW), thick(4, HIGH), SERVER_FOOT)[1].keeps() < 0.6);
    }

    private static double[] thick(final int cards, final double reach) {
        final double[] out = new double[cards];
        java.util.Arrays.fill(out, reach);
        return out;
    }

    private static double foot(final double[] slots, final CardRoom.Place[] places, final int card) {
        return slots[card] + places[card].shift() + LOW * places[card].keeps();
    }

    private static double head(final double[] slots, final CardRoom.Place[] places, final int card) {
        return slots[card] + places[card].shift() + HIGH * places[card].keeps();
    }
}
