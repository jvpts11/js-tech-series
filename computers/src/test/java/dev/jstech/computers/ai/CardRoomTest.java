/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class CardRoomTest {

    @Test
    void of_putsTheWeightsOnTheCardsInTheOrderTheyWereLoaded() {
        final CardRoom room = one(48L, 64L, List.of(16L, 40L), List.of());
        assertEquals(List.of(new Offload(16L, 0L), new Offload(32L, 8L)), room.weights());
    }

    @Test
    void of_holdsInMemoryWhatFitsInNeither() {
        final CardRoom room = one(10L, 4L, List.of(20L), List.of());
        assertEquals(new Offload(10L, 10L), room.weights().getFirst());
    }

    @Test
    void of_letsTheConversationLeftAloneTheLongestWait() {
        final CardRoom room = one(48L, 64L, List.of(16L), List.of(talk(15L, false, 1L), talk(13L, true, 0L),
                talk(8L, false, 9L), talk(4L, false, 5L)));
        assertEquals(CardRoom.Place.MEMORY, room.talks().getFirst().place(), "the oldest waits");
        assertEquals(new Offload(0L, 15L), room.talks().getFirst().offload());
        for (int i = 1; i < 4; i++) {
            assertEquals(CardRoom.Place.CARDS, room.talks().get(i).place(), "conversation " + i);
        }
    }

    @Test
    void of_keepsTheOneBeingAnsweredOnTheCardsAsFarAsThereIsRoom() {
        final CardRoom room = one(20L, 64L, List.of(16L), List.of(talk(10L, true, 0L), talk(3L, false, 9L)));
        assertEquals(new CardRoom.Seat(CardRoom.Place.CARDS, new Offload(4L, 6L)), room.talks().getFirst());
        assertEquals(CardRoom.Place.MEMORY, room.talks().get(1).place());
    }

    @Test
    void of_letsGoOfWhatNeitherMemoryHolds() {
        final CardRoom room = one(16L, 5L, List.of(16L), List.of(talk(4L, false, 9L), talk(4L, false, 1L)));
        assertEquals(CardRoom.Place.MEMORY, room.talks().getFirst().place());
        assertEquals(new CardRoom.Seat(CardRoom.Place.LET_GO, Offload.NONE), room.talks().get(1));
    }

    @Test
    void of_sharesOneVideoMemoryBetweenMachinesThatKeepTheirOwnMemory() {
        final CardRoom room = CardRoom.of(30L, new long[] {0L, 50L}, List.of(new CardRoom.Weights(0, 20L),
                new CardRoom.Weights(1, 20L)), List.of(new CardRoom.Talk(0, 5L, false, 2L),
                new CardRoom.Talk(1, 5L, false, 1L)));
        assertEquals(List.of(new Offload(20L, 0L), new Offload(10L, 10L)), room.weights());
        assertEquals(CardRoom.Place.LET_GO, room.talks().getFirst().place(), "its machine has no memory of its own");
        assertEquals(CardRoom.Place.MEMORY, room.talks().get(1).place());
    }

    private static CardRoom one(final long vram, final long memory, final List<Long> weights,
                                final List<CardRoom.Talk> talks) {
        return CardRoom.of(vram, new long[] {memory}, weights.stream().map(bytes -> new CardRoom.Weights(0, bytes))
                .toList(), talks);
    }

    private static CardRoom.Talk talk(final long bytes, final boolean answering, final long spokenAt) {
        return new CardRoom.Talk(0, bytes, answering, spokenAt);
    }
}
