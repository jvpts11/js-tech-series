/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.program;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PackedPlacesTest {

    @Test
    void arr_startsAsItsTypeDoes() {
        assertEquals(0, new Values.Arr("int", 2).get(1, 1));
        assertEquals(0L, new Values.Arr("long", 2).get(1, 1));
        assertEquals(0.0f, new Values.Arr("float", 2).get(1, 1));
        assertEquals(0.0, new Values.Arr("double", 2).get(1, 1));
        assertEquals(0, new Values.Arr("byte", 2).get(1, 1));
        assertEquals(false, new Values.Arr("bool", 2).get(1, 1));
        assertNull(new Values.Arr("string", 2).get(1, 1));
    }

    @Test
    void arr_givesBackEachValueAsItWasPut() {
        final Values.Arr letters = new Values.Arr("char", 2);
        letters.set(0, 'x', 1);
        letters.set(1, 120, 1);
        assertEquals('x', letters.get(0, 1));
        assertEquals(120, letters.get(1, 1));

        final Values.Arr bytes = new Values.Arr("byte", 1);
        bytes.set(0, 200, 1);
        assertEquals(200, bytes.get(0, 1));

        final Values.Arr reals = new Values.Arr("double", 1);
        reals.set(0, -2.5, 1);
        assertEquals(-2.5, reals.get(0, 1));
    }

    @Test
    void arr_keepsAValueItsPackedPlacesHaveNoRoomFor() {
        final Values.Arr bytes = new Values.Arr("byte", 3);
        bytes.set(0, 7, 1);
        assertNotNull(bytes.packed());
        assertFalse(bytes.fits(300));

        bytes.set(1, 300, 1);

        assertNull(bytes.packed(), "its places are references now");
        assertEquals(7, bytes.get(0, 1));
        assertEquals(300, bytes.get(1, 1));
        assertEquals(0, bytes.get(2, 1));
    }

    @Test
    void copy_isNotReachedByLaterWrites() {
        final Values.Arr whole = new Values.Arr("int", 2);
        whole.set(0, 5, 1);
        final PackedPlaces kept = whole.packed().copy();

        whole.set(0, 6, 1);

        assertEquals(5, kept.get(0));
        assertFalse(kept.equals(whole.packed()));
        assertTrue(kept.equals(PackedPlaces.read("int", new byte[0], new int[] {5, 0}, new long[0])));
    }
}
