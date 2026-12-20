/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.seismic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class SeismicViewFileTest {

    @Test
    void read_takesBackWhatWriteWrote() {
        final SeismicViewFile view = new SeismicViewFile("East mesa station", 7, "", 1,
                "32.000,70.000,32.000,35.00,30.00,140.000,50.0;0,0,0,0,0", -54, -300,
                List.of("minecraft:coal_ore", "minecraft:iron_ore"), "slice y -54, diamond and gold only");
        assertEquals(view, SeismicViewFile.read(view.write()).orElseThrow());
    }

    @Test
    void read_refusesATextWithoutItsSurvey() {
        assertTrue(SeismicViewFile.read("station=mesa\ntab=1\n").isEmpty());
    }

    @Test
    void read_keepsTheTabWithinTheFour() {
        assertEquals(3, SeismicViewFile.read("station=a\nsurvey=1\ntab=9\n").orElseThrow().tab());
    }
}
