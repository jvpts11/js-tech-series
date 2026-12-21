/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SyntheticCeilingTest {

    @Test
    void ceilingBp_isAboutEightyFivePercentOfTheCeilingAtAQuarter() {
        assertEquals(8_075, SyntheticCeiling.ceilingBp(9_500, 2_500), "a GAN's 95% to about 81%");
        assertEquals(9_900, SyntheticCeiling.ceilingBp(9_900, 0), "nothing synthetic, nothing lost");
    }

    @Test
    void collapsed_isFromHalfOn() {
        assertFalse(SyntheticCeiling.collapsed(4_999));
        assertTrue(SyntheticCeiling.collapsed(5_000));
        assertTrue(SyntheticCeiling.collapsed(10_000));
    }

    @Test
    void shareBp_isThePartOfTheWholeAndNothingOfNothing() {
        assertEquals(2_500, SyntheticCeiling.shareBp(256L, 1_024L));
        assertEquals(0, SyntheticCeiling.shareBp(5L, 0L));
        assertEquals(10_000, SyntheticCeiling.shareBp(9L, 4L), "never past the whole");
    }
}
