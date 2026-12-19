/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.autodeck;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class AutodeckFaceTest {

    @Test
    void of_wearsEachFramesItsTimesFace() {
        assertEquals(AutodeckFace.LEGACY, AutodeckFace.of("frames_xp"));
        assertEquals(AutodeckFace.TRANSITION, AutodeckFace.of("frames_7"));
        assertEquals(AutodeckFace.STANDARD, AutodeckFace.of("frames_10"));
        assertEquals(AutodeckFace.ADVANCED, AutodeckFace.of("frames_11"));
        assertEquals(AutodeckFace.EXA, AutodeckFace.of("frames_12"));
        assertEquals(AutodeckFace.STANDARD, AutodeckFace.of("gnome"));
    }

    @Test
    void ribbon_isWornFrom2010On() {
        assertFalse(AutodeckFace.LEGACY.ribbon());
        assertTrue(AutodeckFace.TRANSITION.ribbon());
        assertTrue(AutodeckFace.ADVANCED.ribbon());
        assertFalse(AutodeckFace.EXA.ribbon());
    }

    @Test
    void look_isTheSystemEachFaceWasMadeFor() {
        for (final AutodeckFace face : AutodeckFace.values()) {
            assertEquals(face, AutodeckFace.of(face.look()));
        }
        assertEquals("frames_xp", AutodeckFace.LEGACY.look());
    }
}
