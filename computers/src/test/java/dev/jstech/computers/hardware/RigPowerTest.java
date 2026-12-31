/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

class RigPowerTest {

    private static final int BOARD = 100;
    private static final PsuSpec GOLD = new PsuSpec(850, 90);
    private static final PsuSpec PLATINUM = new PsuSpec(1200, 92);

    @Test
    void of_aSingleSupplyFeedsEveryCardAndTheBoard() {
        final RigPower power = RigPower.of(BOARD, cards(100, 6), supplies(GOLD, null, null, null), 0b0001);
        assertEquals(List.of(0, 0, 0, 0, 0, 0), power.feeders());
        assertEquals(700, power.loads().getFirst());
        assertTrue(power.works(0));
    }

    @Test
    void of_sharesTheCardsInOrderFromTheLeft() {
        final RigPower power = RigPower.of(BOARD, cards(200, 8), supplies(GOLD, GOLD, GOLD, GOLD), 0b1111);
        assertEquals(List.of(0, 0, 1, 1, 2, 2, 3, 3), power.feeders());
        assertEquals(List.of(500, 400, 400, 400), power.loads());
    }

    @Test
    void of_sharesTheCardsAmongTheSuppliesThatAreThereWhateverTheirPlaces() {
        final RigPower power = RigPower.of(BOARD, cards(50, 4), supplies(GOLD, null, null, GOLD), 0b1001);
        assertEquals(List.of(0, 0, 3, 3), power.feeders());
    }

    @Test
    void of_aSupplyTakenOutTurnsOffItsCardsAndNoOthers() {
        final RigPower power = RigPower.of(BOARD, cards(100, 6), supplies(GOLD, null, GOLD, null), 0b0111);
        assertTrue(power.feeds(0) && power.feeds(1) && power.feeds(4) && power.feeds(5));
        assertFalse(power.feeds(2) || power.feeds(3), "the cards of the one that is out have no watts");
    }

    @Test
    void of_aSupplyAskedForMoreThanItGivesFeedsNone() {
        final RigPower power = RigPower.of(BOARD, List.of(100, 100, 600, 600), supplies(GOLD, GOLD, null, null), 0b11);
        assertTrue(power.works(0));
        assertFalse(power.works(1));
        assertEquals(1200, power.loads().get(1));
        assertEquals(850, power.tops().get(1));
    }

    @Test
    void together_addsTheWattsOfTheSuppliesThatWork() {
        final List<PsuSpec> supplies = supplies(GOLD, PLATINUM, null, null);
        final PsuSpec together = RigPower.of(BOARD, cards(100, 4), supplies, 0b0111).together(supplies);
        assertEquals(2050, together.wattage());
        assertTrue(together.efficiencyPercent() >= 90 && together.efficiencyPercent() <= 92);
    }

    @Test
    void together_isTheFirstAloneWhenItCannotHoldItsLoad() {
        final List<PsuSpec> supplies = supplies(GOLD, PLATINUM, null, null);
        assertEquals(GOLD, RigPower.of(BOARD, cards(500, 4), supplies, 0b0011).together(supplies));
        assertNull(RigPower.NONE.together(supplies(null, GOLD, null, null)));
    }

    private static List<Integer> cards(final int watts, final int risers) {
        final Integer[] out = new Integer[risers];
        Arrays.fill(out, watts);
        return List.of(out);
    }

    private static List<PsuSpec> supplies(final PsuSpec... places) {
        return Arrays.asList(places);
    }
}
