/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.quantum;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

final class CryostatTest {

    private Cryostat cryostat;

    @BeforeEach
    void setUp() {
        cryostat = new Cryostat();
    }

    @Test
    void second_coolsInFiveMinutesThenCalibratesInOne() {
        run(Cryostat.COOL_SECONDS - 2);
        assertEquals(Cryostat.Phase.COOLING, cryostat.phase(true));
        run(3);
        assertEquals(Cryostat.Phase.CALIBRATING, cryostat.phase(true));
        run(Cryostat.CALIBRATE_SECONDS);
        assertEquals(Cryostat.Phase.READY, cryostat.phase(true));
    }

    @Test
    void second_withoutPowerLosesItsColdAndItsCalibration() {
        ready();
        for (int n = 0; n < 60; n++) {
            cryostat.second(false);
        }
        assertEquals(Cryostat.Phase.WARM, cryostat.phase(false));
        assertEquals(0.9, cryostat.cold(), 1e-6);
        assertEquals(0.0, cryostat.calibrated());
        assertEquals(Cryostat.Phase.COOLING, cryostat.phase(true));
        // A minute's loss is won back in half of one, and then it is calibrated all over again.
        run(31);
        assertEquals(Cryostat.Phase.CALIBRATING, cryostat.phase(true));
    }

    @Test
    void second_leftWithoutPowerWarmsAllTheWayAndNoFurther() {
        ready();
        for (int n = 0; n < Cryostat.WARM_SECONDS + 50; n++) {
            cryostat.second(false);
        }
        assertEquals(0.0, cryostat.cold());
    }

    @Test
    void recalibrate_startsItsCalibrationOver() {
        ready();
        cryostat.recalibrate();
        assertEquals(Cryostat.Phase.CALIBRATING, cryostat.phase(true));
        assertEquals(1.0, cryostat.cold());
    }

    @Test
    void restore_neverKeepsAWarmProcessorCalibrated() {
        cryostat.restore(0.5, 1.0);
        assertEquals(0.0, cryostat.calibrated());
        cryostat.restore(3.0, Double.NaN);
        assertEquals(1.0, cryostat.cold());
        assertEquals(0.0, cryostat.calibrated());
    }

    @Test
    void kelvin_goesFromTheRoomToEachPlatesOwn() {
        for (final Cryostat.Stage stage : Cryostat.Stage.values()) {
            assertEquals(Cryostat.ROOM, stage.kelvin(0.0), 1e-9);
            assertEquals(stage.base(), stage.kelvin(1.0), stage.base() * 1e-6);
        }
    }

    @Test
    void kelvin_isNeverColderAbove() {
        for (double cold = 0.0; cold <= 1.0; cold += 0.01) {
            double above = Double.MAX_VALUE;
            for (final Cryostat.Stage stage : Cryostat.Stage.values()) {
                final double here = stage.kelvin(cold);
                assertTrue(here <= above + 1e-9, stage + " at " + cold);
                above = here;
            }
        }
    }

    @Test
    void draw_isTheProcessorsWattsOnlyWhileItSolves() {
        assertEquals(60_000, Cryostat.draw(60_000, Cryostat.Phase.READY, true));
        assertEquals(36_000, Cryostat.draw(60_000, Cryostat.Phase.READY, false));
        assertEquals(57_000, Cryostat.draw(60_000, Cryostat.Phase.COOLING, false));
    }

    @Test
    void written_readsAsAConsoleDoes() {
        assertEquals("293 K", Cryostat.written(293.0));
        assertEquals("50 K", Cryostat.written(50.0));
        assertEquals("4 K", Cryostat.written(4.0));
        assertEquals("2.4 K", Cryostat.written(2.4));
        assertEquals("10 K", Cryostat.written(9.96));
        assertEquals("800 mK", Cryostat.written(0.8));
        assertEquals("10 mK", Cryostat.written(0.01));
    }

    private void ready() {
        run(Cryostat.COOL_SECONDS + Cryostat.CALIBRATE_SECONDS + 5);
        assertEquals(Cryostat.Phase.READY, cryostat.phase(true));
    }

    private void run(final int seconds) {
        for (int n = 0; n < seconds; n++) {
            cryostat.second(true);
        }
    }
}
