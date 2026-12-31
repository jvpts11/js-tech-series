/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ComputerLoadTest {

    private static final double WATTS = 400.0;

    @Test
    void drawn_isTheRestingShareAtRestAndEveryWattAtFullLoad() {
        assertEquals(WATTS * ComputerLoad.IDLE_SHARE, ComputerLoad.drawn(WATTS, 0.0), 1e-9);
        assertEquals(WATTS, ComputerLoad.drawn(WATTS, 1.0));
        assertEquals(WATTS * (ComputerLoad.IDLE_SHARE + (1.0 - ComputerLoad.IDLE_SHARE) / 2),
                ComputerLoad.drawn(WATTS, 0.5), 1e-9);
    }

    @Test
    void drawn_holdsALoadOutsideNothingToAll() {
        assertEquals(ComputerLoad.drawn(WATTS, 0.0), ComputerLoad.drawn(WATTS, -1.0));
        assertEquals(WATTS, ComputerLoad.drawn(WATTS, 3.0));
    }

    @Test
    void turn_takesTheMostSaidInATickAndStartsTheNextAtRest() {
        final ComputerLoad load = new ComputerLoad();
        load.report(0.25);
        load.report(0.75);
        load.report(0.5);
        assertEquals(0.75, load.turn());
        assertEquals(75, load.percent());
        assertEquals(0.0, load.turn(), "a tick nothing worked in is at rest");
    }

    @Test
    void drawing_isTheMachinesLoadUntilToldAnotherAndNoneOfWhatItsProcessorsShow() {
        final ComputerLoad load = new ComputerLoad();
        load.drawing(1_000);
        assertEquals(0.5, load.turn());
        assertEquals(0.5, load.turn(), "the card goes on drawing with nobody saying so again");
        assertEquals(0.0, load.shown(), "the processors did nothing");
        load.report(0.75);
        assertEquals(0.75, load.turn(), "the busier of the two is how hard the machine works");
        load.drawing(0);
        assertEquals(0.0, load.turn());
    }

    @Test
    void report_holdsAShareAboveAllToAll() {
        final ComputerLoad load = new ComputerLoad();
        load.report(2.5);
        assertEquals(1.0, load.turn());
    }
}
